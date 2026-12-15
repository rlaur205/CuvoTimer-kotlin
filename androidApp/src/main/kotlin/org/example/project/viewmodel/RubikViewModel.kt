package org.example.project.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.os.SystemClock
import kotlin.time.AbstractLongTimeSource
import kotlin.time.DurationUnit
import kotlin.time.TimeMark
import kotlin.time.TimeSource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.example.project.domain.ScrambleService
import org.example.project.domain.importacion.SesionImportada
import org.example.project.domain.sesionesOrdenadas
import org.example.project.domain.tiemposOrdenados
import org.example.project.model.AjustesConfig
import org.example.project.model.ColorListoAjuste
import org.example.project.model.FuenteScrambleAjuste
import org.example.project.model.FuenteTimerAjuste
import org.example.project.model.IdiomaAjuste
import org.example.project.model.CriterioSesiones
import org.example.project.model.CriterioTiempos
import org.example.project.model.OrdenLista
import org.example.project.model.PenalizacionTiempo
import org.example.project.model.PrecisionAjuste
import org.example.project.model.PuzzleCatalog
import org.example.project.model.limitarNombreSesion
import org.example.project.model.Sesion
import org.example.project.model.TamanoScramble
import org.example.project.model.TemaRetro
import org.example.project.model.Tiempo
import org.example.project.model.TimerState
import org.example.project.platform.KeyValueStorage
import org.example.project.platform.currentEpochMillis
import org.example.project.platform.platformStorage
import org.example.project.theme.TemaApp

internal object RelojCronometro : AbstractLongTimeSource(DurationUnit.NANOSECONDS) {
    override fun read(): Long = SystemClock.elapsedRealtimeNanos()
}

enum class EstadoScramble { PREPARANDO, LISTO, ERROR }

data class RubikUiState(
    val sesiones: List<Sesion> = emptyList(),
    val idSesionActual: String = "",
    val scrambleActual: String = "",
    val estadoScramble: EstadoScramble = EstadoScramble.LISTO,
    val marcaInspeccion: TimeMark? = null,
    val marcaResolucion: TimeMark? = null,
    val ordenActual: OrdenLista<CriterioTiempos> = OrdenLista(CriterioTiempos.FECHA, false),
    val ordenSesiones: OrdenLista<CriterioSesiones> = OrdenLista(CriterioSesiones.FECHA, true),
    val idTiempoMostrado: String? = null,
    val timerState: TimerState = TimerState(),
    val ajustes: AjustesConfig = AjustesConfig(),
) {
    val sesionActual: Sesion
        get() = sesiones.firstOrNull { it.id == idSesionActual }
            ?: sesiones.firstOrNull()
            ?: Sesion(nombre = "Standard", categoria = "3x3")

    val tiemposRecorrer: List<Tiempo>
        get() = tiemposOrdenados(sesionActual.tiempos, ordenActual)

    val sesionesRecorrer: List<Sesion>
        get() = sesionesOrdenadas(sesiones, ordenSesiones)

    val resultadoCronometro: Tiempo?
        get() {
            val ultimo = sesionActual.tiempos.lastOrNull() ?: return null
            return if (ultimo.id == idTiempoMostrado) ultimo else null
        }
}

class RubikViewModel(
    private val storage: KeyValueStorage = platformStorage(),
    private val scrambleService: ScrambleService = ScrambleService(),
    private val scope: CoroutineScope? = null,
    private val reloj: TimeSource = RelojCronometro,
    private val dispatcherPersistencia: CoroutineDispatcher? = if (scope == null) Dispatchers.IO.limitedParallelism(1) else null,
) : ViewModel() {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = false
    }

    private val colaPersistencia = if (dispatcherPersistencia != null) Channel<List<Sesion>>(Channel.CONFLATED) else null
    private val _uiState = MutableStateFlow(cargarEstadoInicial())
    val uiState: StateFlow<RubikUiState> = _uiState.asStateFlow()

    private val trabajo: CoroutineScope get() = scope ?: viewModelScope
    private var solicitudScramble: Job? = null
    private var vencimientoInspeccion: Job? = null
    private var revisionScramble = 0L

    init {
        if (colaPersistencia != null && dispatcherPersistencia != null) {
            trabajo.launch(dispatcherPersistencia) {
                for (sesiones in colaPersistencia) {
                    withContext(NonCancellable) {
                        escribirSesiones(sesiones)
                    }
                }
            }
        }
        val categoria = _uiState.value.sesionActual.categoria
        scrambleService.iniciar(categoria)
        solicitarScramble()
    }

    @Synchronized
    private fun solicitarScramble(reintentar: Boolean = false) {
        val sesion = _uiState.value.sesionActual
        val revision = ++revisionScramble
        solicitudScramble?.cancel()
        _uiState.update { it.copy(scrambleActual = "", estadoScramble = EstadoScramble.PREPARANDO) }
        scrambleService.activar(sesion.categoria)
        if (reintentar) scrambleService.reintentar(sesion.categoria)
        solicitudScramble = trabajo.launch {
            try {
                val mezcla = scrambleService.siguiente(sesion.categoria)
                synchronized(this@RubikViewModel) {
                    if (revision == revisionScramble && _uiState.value.idSesionActual == sesion.id) {
                        _uiState.update { it.copy(scrambleActual = mezcla, estadoScramble = EstadoScramble.LISTO) }
                    }
                }
            } catch (cancelada: CancellationException) {
                throw cancelada
            } catch (_: Exception) {
                synchronized(this@RubikViewModel) {
                    if (revision == revisionScramble && _uiState.value.idSesionActual == sesion.id) {
                        _uiState.update { it.copy(estadoScramble = EstadoScramble.ERROR) }
                    }
                }
            }
        }
    }

    override fun onCleared() {
        colaPersistencia?.close()
        scope?.cancel()
        scrambleService.cerrar()
        super.onCleared()
    }

    private fun cargarEstadoInicial(): RubikUiState {
        val sesiones = cargarSesiones()
        val savedId = storage.getString(KEY_SESION_ID)
        val savedCat = storage.getString(KEY_CATEGORIA) ?: "3x3"
        val savedNombre = storage.getString(KEY_NOMBRE) ?: "Standard"

        val sesionActiva = sesiones.firstOrNull { it.id == savedId }
            ?: sesiones.firstOrNull { it.nombre == savedNombre && it.categoria == savedCat }
            ?: sesiones.first()

        val ajustes = AjustesConfig(
            idioma = IdiomaAjuste.fromId(storage.getString(AjustesConfig.KEY_IDIOMA)),
            modoRetro = storage.getBoolean(AjustesConfig.KEY_MODO_RETRO, false),
            modoPlumon = storage.getBoolean(AjustesConfig.KEY_MODO_PLUMON, false),
            temaPlumon = TemaRetro.fromId(storage.getString(AjustesConfig.KEY_TEMA_PLUMON)),
            modoHorizonte = storage.getBoolean(AjustesConfig.KEY_MODO_HORIZONTE, false),
            temaHorizonte = TemaRetro.fromId(storage.getString(AjustesConfig.KEY_TEMA_HORIZONTE)),
            modoTerminal = storage.getBoolean(AjustesConfig.KEY_MODO_TERMINAL, false),
            temaTerminal = TemaRetro.fromId(storage.getString(AjustesConfig.KEY_TEMA_TERMINAL)),
            modoDiario = storage.getBoolean(AjustesConfig.KEY_MODO_DIARIO, false),
            temaDiario = TemaRetro.fromId(storage.getString(AjustesConfig.KEY_TEMA_DIARIO)),
            modoArcade = storage.getBoolean(AjustesConfig.KEY_MODO_ARCADE, false),
            temaArcade = TemaRetro.fromId(storage.getString(AjustesConfig.KEY_TEMA_ARCADE)),
            modoTicket = storage.getBoolean(AjustesConfig.KEY_MODO_TICKET, false),
            temaTicket = TemaRetro.fromId(storage.getString(AjustesConfig.KEY_TEMA_TICKET)),
            modoPlano = storage.getBoolean(AjustesConfig.KEY_MODO_PLANO, false),
            temaPlano = TemaRetro.fromId(storage.getString(AjustesConfig.KEY_TEMA_PLANO)),
            temaRetro = TemaRetro.fromId(storage.getString(AjustesConfig.KEY_TEMA_RETRO)),
            temaDelSistema = storage.getBoolean(AjustesConfig.KEY_TEMA_SISTEMA, true),
            temaElegido = TemaApp.fromId(storage.getString(AjustesConfig.KEY_TEMA_APP)),
            mostrarScramble = storage.getBoolean(AjustesConfig.KEY_MOSTRAR_SCRAMBLE, AjustesConfig().mostrarScramble),
            tamanoScramble = TamanoScramble.fromIndex(storage.getInt(AjustesConfig.KEY_TAMANO_SCRAMBLE, TamanoScramble.MEDIANO.indice)),
            fuenteScramble = FuenteScrambleAjuste.fromId(storage.getString(AjustesConfig.KEY_FUENTE_SCRAMBLE)),
            tamanoTimer = AjustesConfig.tamanoTimerValido(storage.getDouble(AjustesConfig.KEY_TAMANO_TIMER, 70.0)),
            fuenteTimer = FuenteTimerAjuste.fromId(storage.getString(AjustesConfig.KEY_FUENTE_TIMER)),
            mantenerParaIniciar = storage.getBoolean(AjustesConfig.KEY_MANTENER, true),
            tiempoEspera = AjustesConfig.esperaValida(storage.getDouble(AjustesConfig.KEY_TIEMPO_ESPERA, 0.5)),
            colorListo = ColorListoAjuste.fromId(storage.getString(AjustesConfig.KEY_COLOR_LISTO)),
            inspeccion15s = storage.getBoolean(AjustesConfig.KEY_INSPECCION_15S, false),
            avisosInspeccion = storage.getBoolean(AjustesConfig.KEY_AVISOS_INSPECCION, false),
            ocultarTiempoCorriendo = storage.getBoolean(AjustesConfig.KEY_OCULTAR_TIEMPO, false),
            precision = PrecisionAjuste.CENTESIMAS,
            vibracion = storage.getBoolean(AjustesConfig.KEY_VIBRACION, true),
            mostrarTiemposEnCuadricula = storage.getBoolean(AjustesConfig.KEY_TIEMPOS_CUADRICULA, false),
        )

        return RubikUiState(
            sesiones = sesiones,
            idSesionActual = sesionActiva.id,
            estadoScramble = EstadoScramble.PREPARANDO,
            ajustes = ajustes,
        )
    }

    private fun cargarSesiones(): List<Sesion> {
        val raw = storage.readLargeText(KEY_SAVED_SESIONES)
        if (!raw.isNullOrBlank()) {
            try {
                val decoded = json.decodeFromString<List<Sesion>>(raw)
                if (decoded.isNotEmpty()) return decoded
            } catch (_: Exception) {
                // Respaldar archivo corrupto antes de inicializar sesiones por defecto.
            }
            storage.backupCorruptLargeText(KEY_SAVED_SESIONES)
        }
        val fecha = currentEpochMillis()
        val iniciales = PuzzleCatalog.sesionesIniciales().map { it.copy(fechaCreacionEpochMillis = fecha) }
        persistirSesiones(iniciales)
        return iniciales
    }

    private fun escribirSesiones(sesiones: List<Sesion>) {
        try {
            storage.writeLargeText(KEY_SAVED_SESIONES, json.encodeToString(sesiones))
        } catch (_: Exception) {
            // Ignore serialization errors gracefully
        }
    }

    private fun persistirSesiones(sesiones: List<Sesion>) {
        if (colaPersistencia != null) {
            colaPersistencia.trySend(sesiones)
        } else {
            escribirSesiones(sesiones)
        }
    }

    private fun persistirSeleccion(sesion: Sesion) {
        storage.putString(KEY_SESION_ID, sesion.id)
        storage.putString(KEY_CATEGORIA, sesion.categoria)
        storage.putString(KEY_NOMBRE, sesion.nombre)
    }

    // MARK: - Cronómetro

    @Synchronized
    fun iniciarInspeccion() {
        val actual = _uiState.value
        if (actual.estadoScramble != EstadoScramble.LISTO || actual.timerState.enCurso) return
        val marca = reloj.markNow()
        _uiState.update { state ->
            state.copy(
                idTiempoMostrado = null,
                marcaInspeccion = marca,
                timerState = TimerState(enInspeccion = true),
            )
        }
        vencimientoInspeccion?.cancel()
        vencimientoInspeccion = trabajo.launch {
            var restante = 17_000L - marca.elapsedNow().inWholeMilliseconds
            while (restante > 0) {
                delay(restante)
                restante = 17_000L - marca.elapsedNow().inWholeMilliseconds
            }
            synchronized(this@RubikViewModel) {
                if (_uiState.value.marcaInspeccion == marca) registrarDnfPorInspeccion()
            }
        }
    }

    @Synchronized
    fun iniciarCronometro(penalizacionInspeccion: PenalizacionTiempo = PenalizacionTiempo.NINGUNA) {
        val actual = _uiState.value
        if (actual.estadoScramble != EstadoScramble.LISTO || actual.timerState.estaCorriendo) return
        val marca = actual.marcaInspeccion
        val transcurrido = marca?.elapsedNow()?.inWholeMilliseconds
        if (actual.timerState.enInspeccion && transcurrido == null) return
        if (transcurrido != null && transcurrido >= 17_000) {
            registrarDnfPorInspeccion()
            return
        }
        val penalizacion = if (transcurrido != null) {
            if (transcurrido >= 15_000) PenalizacionTiempo.MAS_DOS else PenalizacionTiempo.NINGUNA
        } else penalizacionInspeccion
        vencimientoInspeccion?.cancel()
        vencimientoInspeccion = null
        _uiState.update { state ->
            state.copy(
                idTiempoMostrado = null,
                marcaInspeccion = null,
                marcaResolucion = reloj.markNow(),
                timerState = TimerState(estaCorriendo = true, penalizacionInspeccion = penalizacion),
            )
        }
    }

    @Synchronized
    fun registrarDnfPorInspeccion() {
        val current = _uiState.value
        if (!current.timerState.enInspeccion || current.estadoScramble != EstadoScramble.LISTO) return
        if ((current.marcaInspeccion?.elapsedNow()?.inWholeMilliseconds ?: 0) < 17_000) return
        vencimientoInspeccion?.cancel()
        vencimientoInspeccion = null
        val sesion = current.sesionActual
        val nuevoTiempo = Tiempo(
            tiempo = 0.0,
            scramble = current.scrambleActual,
            fechaEpochMillis = currentEpochMillis(),
            categoria = sesion.categoria,
        ).conPenalizacion(PenalizacionTiempo.DNF)

        val nuevasSesiones = current.sesiones.map { s ->
            if (s.id == sesion.id) s.copy(tiempos = s.tiempos + nuevoTiempo) else s
        }
        persistirSesiones(nuevasSesiones)

        _uiState.update { state ->
            state.copy(
                sesiones = nuevasSesiones,
                idTiempoMostrado = nuevoTiempo.id,
                marcaResolucion = null,
                timerState = TimerState(estaCorriendo = false, tiempoTranscurrido = 0.0),
                marcaInspeccion = null,
            )
        }
        solicitarScramble()
    }

    @Synchronized
    fun detenerYRegistrarTiempo() {
        val marca = _uiState.value.marcaResolucion ?: return
        detenerYRegistrarTiempo(marca.elapsedNow().inWholeNanoseconds / 1_000_000_000.0)
    }

    @Synchronized
    internal fun detenerYRegistrarTiempo(duracionSegundos: Double) {
        if (!_uiState.value.timerState.estaCorriendo || _uiState.value.estadoScramble != EstadoScramble.LISTO) return
        if (!duracionSegundos.isFinite() || duracionSegundos < 0) return
        if (duracionSegundos < 0.01) {
            _uiState.update { state ->
                state.copy(
                    idTiempoMostrado = null,
                    timerState = TimerState(tiempoTranscurrido = duracionSegundos),
                    marcaResolucion = null,
                )
            }
            return
        }

        val current = _uiState.value
        val sesion = current.sesionActual
        val penalizacionInspeccion = current.timerState.penalizacionInspeccion
        val nuevoTiempo = Tiempo(
            tiempo = duracionSegundos,
            scramble = current.scrambleActual,
            fechaEpochMillis = currentEpochMillis(),
            categoria = sesion.categoria,
        ).conPenalizacion(penalizacionInspeccion)

        val nuevasSesiones = current.sesiones.map { s ->
            if (s.id == sesion.id) s.copy(tiempos = s.tiempos + nuevoTiempo) else s
        }
        persistirSesiones(nuevasSesiones)

        _uiState.update { state ->
            state.copy(
                sesiones = nuevasSesiones,
                idTiempoMostrado = nuevoTiempo.id,
                marcaResolucion = null,
                timerState = TimerState(estaCorriendo = false, tiempoTranscurrido = duracionSegundos),
                marcaInspeccion = null,
            )
        }
        solicitarScramble()
    }

    @Synchronized
    fun nuevoScramble() {
        if (_uiState.value.timerState.enCurso) return
        solicitarScramble(reintentar = true)
    }

    @Synchronized
    fun borrarUltimoTiempo(id: String) {
        val current = _uiState.value
        val sesion = current.sesionActual
        if (current.timerState.enCurso || sesion.tiempos.lastOrNull()?.id != id) return

        val nuevasSesiones = current.sesiones.map { s ->
            if (s.id == sesion.id) s.copy(tiempos = s.tiempos.dropLast(1)) else s
        }
        persistirSesiones(nuevasSesiones)

        _uiState.update { state ->
            state.copy(
                sesiones = nuevasSesiones,
                idTiempoMostrado = null,
                timerState = TimerState(estaCorriendo = false, tiempoTranscurrido = 0.0),
                marcaInspeccion = null,
            )
        }
        solicitarScramble()
    }

    // MARK: - Gestión de Tiempos

    @Synchronized
    fun establecerPenalizacion(penalizacion: PenalizacionTiempo, tiempoId: String) {
        val current = _uiState.value
        val sesion = current.sesionActual
        val objetivo = sesion.tiempos.firstOrNull { it.id == tiempoId } ?: return
        if (objetivo.esDnfDeInspeccion) return
        val esUltimo = sesion.tiempos.lastOrNull()?.id == tiempoId

        val nuevoIdMostrado = if (esUltimo) tiempoId else current.idTiempoMostrado
        if (objetivo.penalizacion == penalizacion) {
            if (nuevoIdMostrado != current.idTiempoMostrado) {
                _uiState.update { it.copy(idTiempoMostrado = nuevoIdMostrado) }
            }
            return
        }

        val nuevasSesiones = current.sesiones.map { s ->
            if (s.id == sesion.id) {
                s.copy(
                    tiempos = s.tiempos.map { t ->
                        if (t.id == tiempoId) t.conPenalizacion(penalizacion) else t
                    },
                )
            } else {
                s
            }
        }
        persistirSesiones(nuevasSesiones)
        _uiState.update { state ->
            state.copy(
                sesiones = nuevasSesiones,
                idTiempoMostrado = nuevoIdMostrado,
            )
        }
    }

    @Synchronized
    fun eliminarTiempoSeleccionado(tiempoId: String) {
        val current = _uiState.value
        val sesion = current.sesionActual
        if (sesion.tiempos.none { it.id == tiempoId }) return
        val nuevasSesiones = current.sesiones.map { s ->
            if (s.id == sesion.id) s.copy(tiempos = s.tiempos.filterNot { it.id == tiempoId }) else s
        }
        persistirSesiones(nuevasSesiones)
        _uiState.update { state ->
            state.copy(
                sesiones = nuevasSesiones,
                idTiempoMostrado = if (state.idTiempoMostrado == tiempoId) null else state.idTiempoMostrado,
                timerState = if (!state.timerState.enCurso && state.idTiempoMostrado == tiempoId) TimerState() else state.timerState,
            )
        }
    }

    @Synchronized
    fun eliminarTodosTiempos() {
        val current = _uiState.value
        val sesion = current.sesionActual
        val nuevasSesiones = current.sesiones.map { s ->
            if (s.id == sesion.id) s.copy(tiempos = emptyList()) else s
        }
        persistirSesiones(nuevasSesiones)
        _uiState.update { state ->
            state.copy(
                sesiones = nuevasSesiones,
                idTiempoMostrado = null,
                timerState = if (state.timerState.enCurso) state.timerState else TimerState(),
            )
        }
    }

    fun cambiarOrden(criterio: CriterioTiempos) {
        _uiState.update { it.copy(ordenActual = it.ordenActual.seleccionar(criterio)) }
    }

    fun cambiarOrdenSesiones(criterio: CriterioSesiones) {
        _uiState.update { it.copy(ordenSesiones = it.ordenSesiones.seleccionar(criterio)) }
    }

    // MARK: - Sesiones

    @Synchronized
    fun seleccionarSesion(sesion: Sesion) {
        val actual = _uiState.value
        if (actual.timerState.enCurso || actual.idSesionActual == sesion.id) return
        val guardada = actual.sesiones.firstOrNull { it.id == sesion.id } ?: return
        persistirSeleccion(guardada)
        vencimientoInspeccion?.cancel()
        vencimientoInspeccion = null
        _uiState.update { state ->
            state.copy(
                idSesionActual = sesion.id,
                idTiempoMostrado = null,
                timerState = TimerState(),
                marcaInspeccion = null,
            )
        }
        solicitarScramble()
    }

    @Synchronized
    fun crearSesion(nombre: String, categoria: String): Boolean {
        val limpio = nombre.trim()
        if (limpio.isEmpty() || limpio != limitarNombreSesion(limpio)) return false
        val nueva = Sesion(nombre = limpio, categoria = categoria, fechaCreacionEpochMillis = currentEpochMillis())
        val nuevasSesiones = _uiState.value.sesiones + nueva
        persistirSesiones(nuevasSesiones)
        _uiState.update { it.copy(sesiones = nuevasSesiones) }
        return true
    }

    @Synchronized
    fun importarSesiones(sesionesImportadas: List<SesionImportada>): Int {
        val existentes = _uiState.value.sesiones
        val ids = existentes.map { it.id }.toMutableSet()
        val nuevas = sesionesImportadas
            .filter { ids.add(it.id) }
            .map { sesion ->
                val tiempos = sesion.tiempos.map { reg ->
                    Tiempo(
                        tiempo = reg.milisegundos / 1000.0,
                        scramble = reg.scramble,
                        fechaEpochMillis = reg.fechaEpochMillis,
                        categoria = sesion.categoria,
                    ).conPenalizacion(reg.penalizacion)
                }
                Sesion(
                    id = sesion.id,
                    tiempos = tiempos,
                    nombre = sesion.nombre,
                    categoria = sesion.categoria,
                    fechaCreacionEpochMillis = currentEpochMillis(),
                )
            }
        if (nuevas.isEmpty()) return 0
        val historial = existentes + nuevas
        persistirSesiones(historial)
        _uiState.update { it.copy(sesiones = historial) }
        return nuevas.size
    }

    @Synchronized
    fun borrarSesion(sesion: Sesion) {
        val current = _uiState.value
        if (current.timerState.enCurso || current.sesiones.size <= 1 || current.sesiones.none { it.id == sesion.id }) return
        val restantes = current.sesiones.filterNot { it.id == sesion.id }
        if (restantes.isEmpty()) return

        persistirSesiones(restantes)
        val eraActual = current.idSesionActual == sesion.id
        val nuevaActiva = if (eraActual) restantes.first() else current.sesionActual
        if (eraActual) {
            persistirSeleccion(nuevaActiva)
            vencimientoInspeccion?.cancel()
            vencimientoInspeccion = null
        }

        _uiState.update { state ->
            state.copy(
                sesiones = restantes,
                idSesionActual = nuevaActiva.id,
                idTiempoMostrado = if (eraActual) null else state.idTiempoMostrado,
                timerState = if (eraActual) TimerState() else state.timerState,
                marcaInspeccion = if (eraActual) null else state.marcaInspeccion,
            )
        }
        if (eraActual) solicitarScramble()
    }

    // MARK: - Ajustes

    fun setModoRetro(activo: Boolean) {
        storage.putBoolean(AjustesConfig.KEY_MODO_PLUMON, false)
        storage.putBoolean(AjustesConfig.KEY_MODO_RETRO, activo)
        storage.putBoolean(AjustesConfig.KEY_MODO_HORIZONTE, false)
        storage.putBoolean(AjustesConfig.KEY_MODO_TERMINAL, false)
        storage.putBoolean(AjustesConfig.KEY_MODO_DIARIO, false)
        storage.putBoolean(AjustesConfig.KEY_MODO_ARCADE, false)
        storage.putBoolean(AjustesConfig.KEY_MODO_TICKET, false)
        storage.putBoolean(AjustesConfig.KEY_MODO_PLANO, false)
        _uiState.update { it.copy(ajustes = it.ajustes.copy(modoRetro = activo, modoHorizonte = false, modoPlumon = false, modoTerminal = false, modoDiario = false, modoArcade = false, modoTicket = false, modoPlano = false)) }
    }

    fun setModoHorizonte() {
        storage.putBoolean(AjustesConfig.KEY_MODO_PLUMON, false)
        storage.putBoolean(AjustesConfig.KEY_MODO_HORIZONTE, true)
        storage.putBoolean(AjustesConfig.KEY_MODO_RETRO, false)
        storage.putBoolean(AjustesConfig.KEY_MODO_TERMINAL, false)
        storage.putBoolean(AjustesConfig.KEY_MODO_DIARIO, false)
        storage.putBoolean(AjustesConfig.KEY_MODO_ARCADE, false)
        storage.putBoolean(AjustesConfig.KEY_MODO_TICKET, false)
        storage.putBoolean(AjustesConfig.KEY_MODO_PLANO, false)
        _uiState.update { it.copy(ajustes = it.ajustes.copy(modoHorizonte = true, modoRetro = false, modoPlumon = false, modoTerminal = false, modoDiario = false, modoArcade = false, modoTicket = false, modoPlano = false)) }
    }

    fun setModoPlumon() {
        storage.putBoolean(AjustesConfig.KEY_MODO_PLUMON, true)
        storage.putBoolean(AjustesConfig.KEY_MODO_HORIZONTE, false)
        storage.putBoolean(AjustesConfig.KEY_MODO_RETRO, false)
        storage.putBoolean(AjustesConfig.KEY_MODO_TERMINAL, false)
        storage.putBoolean(AjustesConfig.KEY_MODO_DIARIO, false)
        storage.putBoolean(AjustesConfig.KEY_MODO_ARCADE, false)
        storage.putBoolean(AjustesConfig.KEY_MODO_TICKET, false)
        storage.putBoolean(AjustesConfig.KEY_MODO_PLANO, false)
        _uiState.update { it.copy(ajustes = it.ajustes.copy(modoPlumon = true, modoHorizonte = false, modoRetro = false, modoTerminal = false, modoDiario = false, modoArcade = false, modoTicket = false, modoPlano = false)) }
    }

    fun setModoTerminal() {
        storage.putBoolean(AjustesConfig.KEY_MODO_PLUMON, false)
        storage.putBoolean(AjustesConfig.KEY_MODO_HORIZONTE, false)
        storage.putBoolean(AjustesConfig.KEY_MODO_RETRO, false)
        storage.putBoolean(AjustesConfig.KEY_MODO_TERMINAL, true)
        storage.putBoolean(AjustesConfig.KEY_MODO_DIARIO, false)
        storage.putBoolean(AjustesConfig.KEY_MODO_ARCADE, false)
        storage.putBoolean(AjustesConfig.KEY_MODO_TICKET, false)
        storage.putBoolean(AjustesConfig.KEY_MODO_PLANO, false)
        _uiState.update { it.copy(ajustes = it.ajustes.copy(modoTerminal = true, modoHorizonte = false, modoRetro = false, modoPlumon = false, modoDiario = false, modoArcade = false, modoTicket = false, modoPlano = false)) }
    }

    fun setModoDiario() {
        storage.putBoolean(AjustesConfig.KEY_MODO_PLUMON, false)
        storage.putBoolean(AjustesConfig.KEY_MODO_HORIZONTE, false)
        storage.putBoolean(AjustesConfig.KEY_MODO_RETRO, false)
        storage.putBoolean(AjustesConfig.KEY_MODO_TERMINAL, false)
        storage.putBoolean(AjustesConfig.KEY_MODO_DIARIO, true)
        storage.putBoolean(AjustesConfig.KEY_MODO_ARCADE, false)
        storage.putBoolean(AjustesConfig.KEY_MODO_TICKET, false)
        storage.putBoolean(AjustesConfig.KEY_MODO_PLANO, false)
        _uiState.update { it.copy(ajustes = it.ajustes.copy(modoDiario = true, modoHorizonte = false, modoRetro = false, modoPlumon = false, modoTerminal = false, modoArcade = false, modoTicket = false, modoPlano = false)) }
    }

    fun setModoArcade() {
        storage.putBoolean(AjustesConfig.KEY_MODO_PLUMON, false)
        storage.putBoolean(AjustesConfig.KEY_MODO_HORIZONTE, false)
        storage.putBoolean(AjustesConfig.KEY_MODO_RETRO, false)
        storage.putBoolean(AjustesConfig.KEY_MODO_TERMINAL, false)
        storage.putBoolean(AjustesConfig.KEY_MODO_DIARIO, false)
        storage.putBoolean(AjustesConfig.KEY_MODO_ARCADE, true)
        storage.putBoolean(AjustesConfig.KEY_MODO_TICKET, false)
        storage.putBoolean(AjustesConfig.KEY_MODO_PLANO, false)
        _uiState.update { it.copy(ajustes = it.ajustes.copy(modoArcade = true, modoHorizonte = false, modoRetro = false, modoPlumon = false, modoTerminal = false, modoDiario = false, modoTicket = false, modoPlano = false)) }
    }

    fun setModoTicket() {
        storage.putBoolean(AjustesConfig.KEY_MODO_PLUMON, false)
        storage.putBoolean(AjustesConfig.KEY_MODO_HORIZONTE, false)
        storage.putBoolean(AjustesConfig.KEY_MODO_RETRO, false)
        storage.putBoolean(AjustesConfig.KEY_MODO_TERMINAL, false)
        storage.putBoolean(AjustesConfig.KEY_MODO_DIARIO, false)
        storage.putBoolean(AjustesConfig.KEY_MODO_ARCADE, false)
        storage.putBoolean(AjustesConfig.KEY_MODO_TICKET, true)
        storage.putBoolean(AjustesConfig.KEY_MODO_PLANO, false)
        _uiState.update { it.copy(ajustes = it.ajustes.copy(modoTicket = true, modoHorizonte = false, modoRetro = false, modoPlumon = false, modoTerminal = false, modoDiario = false, modoArcade = false, modoPlano = false)) }
    }

    fun setModoPlano() {
        storage.putBoolean(AjustesConfig.KEY_MODO_PLUMON, false)
        storage.putBoolean(AjustesConfig.KEY_MODO_HORIZONTE, false)
        storage.putBoolean(AjustesConfig.KEY_MODO_RETRO, false)
        storage.putBoolean(AjustesConfig.KEY_MODO_TERMINAL, false)
        storage.putBoolean(AjustesConfig.KEY_MODO_DIARIO, false)
        storage.putBoolean(AjustesConfig.KEY_MODO_ARCADE, false)
        storage.putBoolean(AjustesConfig.KEY_MODO_TICKET, false)
        storage.putBoolean(AjustesConfig.KEY_MODO_PLANO, true)
        _uiState.update { it.copy(ajustes = it.ajustes.copy(modoPlano = true, modoHorizonte = false, modoRetro = false, modoPlumon = false, modoTerminal = false, modoDiario = false, modoArcade = false, modoTicket = false)) }
    }

    fun setTemaPlano(tema: TemaRetro) {
        storage.putString(AjustesConfig.KEY_TEMA_PLANO, tema.id)
        _uiState.update { it.copy(ajustes = it.ajustes.copy(temaPlano = tema)) }
    }

    fun setTemaTicket(tema: TemaRetro) {
        storage.putString(AjustesConfig.KEY_TEMA_TICKET, tema.id)
        _uiState.update { it.copy(ajustes = it.ajustes.copy(temaTicket = tema)) }
    }

    fun setTemaArcade(tema: TemaRetro) {
        storage.putString(AjustesConfig.KEY_TEMA_ARCADE, tema.id)
        _uiState.update { it.copy(ajustes = it.ajustes.copy(temaArcade = tema)) }
    }

    fun setTemaDiario(tema: TemaRetro) {
        storage.putString(AjustesConfig.KEY_TEMA_DIARIO, tema.id)
        _uiState.update { it.copy(ajustes = it.ajustes.copy(temaDiario = tema)) }
    }

    fun setTemaTerminal(tema: TemaRetro) {
        storage.putString(AjustesConfig.KEY_TEMA_TERMINAL, tema.id)
        _uiState.update { it.copy(ajustes = it.ajustes.copy(temaTerminal = tema)) }
    }

    fun setTemaPlumon(tema: TemaRetro) {
        storage.putString(AjustesConfig.KEY_TEMA_PLUMON, tema.id)
        _uiState.update { it.copy(ajustes = it.ajustes.copy(temaPlumon = tema)) }
    }

    fun setTemaHorizonte(tema: TemaRetro) {
        storage.putString(AjustesConfig.KEY_TEMA_HORIZONTE, tema.id)
        _uiState.update { it.copy(ajustes = it.ajustes.copy(temaHorizonte = tema)) }
    }

    fun setTemaRetro(tema: TemaRetro) {
        storage.putString(AjustesConfig.KEY_TEMA_RETRO, tema.id)
        _uiState.update { it.copy(ajustes = it.ajustes.copy(temaRetro = tema)) }
    }

    fun setTemaDelSistema(activo: Boolean) {
        storage.putBoolean(AjustesConfig.KEY_TEMA_SISTEMA, activo)
        _uiState.update { it.copy(ajustes = it.ajustes.copy(temaDelSistema = activo)) }
    }

    fun setTemaElegido(tema: TemaApp) {
        storage.putString(AjustesConfig.KEY_TEMA_APP, tema.id)
        _uiState.update { it.copy(ajustes = it.ajustes.copy(temaElegido = tema)) }
    }

    fun setMostrarScramble(mostrar: Boolean) {
        storage.putBoolean(AjustesConfig.KEY_MOSTRAR_SCRAMBLE, mostrar)
        _uiState.update { it.copy(ajustes = it.ajustes.copy(mostrarScramble = mostrar)) }
    }

    fun setMostrarTiemposEnCuadricula(mostrar: Boolean) {
        storage.putBoolean(AjustesConfig.KEY_TIEMPOS_CUADRICULA, mostrar)
        _uiState.update { it.copy(ajustes = it.ajustes.copy(mostrarTiemposEnCuadricula = mostrar)) }
    }

    fun setTamanoScramble(tamano: TamanoScramble) {
        storage.putInt(AjustesConfig.KEY_TAMANO_SCRAMBLE, tamano.indice)
        _uiState.update { it.copy(ajustes = it.ajustes.copy(tamanoScramble = tamano)) }
    }

    fun setFuenteScramble(fuente: FuenteScrambleAjuste) {
        storage.putString(AjustesConfig.KEY_FUENTE_SCRAMBLE, fuente.id)
        _uiState.update { it.copy(ajustes = it.ajustes.copy(fuenteScramble = fuente)) }
    }

    fun setTamanoTimer(tamano: Double) {
        val valido = AjustesConfig.tamanoTimerValido(tamano)
        storage.putDouble(AjustesConfig.KEY_TAMANO_TIMER, valido)
        _uiState.update { it.copy(ajustes = it.ajustes.copy(tamanoTimer = valido)) }
    }

    fun setFuenteTimer(fuente: FuenteTimerAjuste) {
        storage.putString(AjustesConfig.KEY_FUENTE_TIMER, fuente.id)
        _uiState.update { it.copy(ajustes = it.ajustes.copy(fuenteTimer = fuente)) }
    }

    fun setMantenerParaIniciar(activo: Boolean) {
        storage.putBoolean(AjustesConfig.KEY_MANTENER, activo)
        _uiState.update { it.copy(ajustes = it.ajustes.copy(mantenerParaIniciar = activo)) }
    }

    fun setTiempoEspera(segundos: Double) {
        val valido = AjustesConfig.esperaValida(segundos)
        storage.putDouble(AjustesConfig.KEY_TIEMPO_ESPERA, valido)
        _uiState.update { it.copy(ajustes = it.ajustes.copy(tiempoEspera = valido)) }
    }

    fun setColorListo(color: ColorListoAjuste) {
        storage.putString(AjustesConfig.KEY_COLOR_LISTO, color.id)
        _uiState.update { it.copy(ajustes = it.ajustes.copy(colorListo = color)) }
    }

    fun setIdioma(idioma: IdiomaAjuste) {
        storage.putString(AjustesConfig.KEY_IDIOMA, idioma.id)
        _uiState.update { it.copy(ajustes = it.ajustes.copy(idioma = idioma)) }
    }

    fun setInspeccion15s(activo: Boolean) {
        storage.putBoolean(AjustesConfig.KEY_INSPECCION_15S, activo)
        _uiState.update { it.copy(ajustes = it.ajustes.copy(inspeccion15s = activo)) }
    }

    fun setAvisosInspeccion(activo: Boolean) {
        storage.putBoolean(AjustesConfig.KEY_AVISOS_INSPECCION, activo)
        _uiState.update { it.copy(ajustes = it.ajustes.copy(avisosInspeccion = activo)) }
    }

    fun setOcultarTiempoCorriendo(activo: Boolean) {
        storage.putBoolean(AjustesConfig.KEY_OCULTAR_TIEMPO, activo)
        _uiState.update { it.copy(ajustes = it.ajustes.copy(ocultarTiempoCorriendo = activo)) }
    }

    fun setVibracion(activo: Boolean) {
        storage.putBoolean(AjustesConfig.KEY_VIBRACION, activo)
        _uiState.update { it.copy(ajustes = it.ajustes.copy(vibracion = activo)) }
    }

    fun setSincronizarNube(activo: Boolean) {
        _uiState.update { it.copy(ajustes = it.ajustes.copy(sincronizarNube = activo)) }
    }

    fun restablecerAjustes() {
        val actual = _uiState.value.ajustes
        val defaults = AjustesConfig(
            idioma = actual.idioma,
            modoRetro = actual.modoRetro,
            modoPlumon = actual.modoPlumon,
            temaPlumon = actual.temaPlumon,
            modoHorizonte = actual.modoHorizonte,
            temaHorizonte = actual.temaHorizonte,
            modoTerminal = actual.modoTerminal,
            temaTerminal = actual.temaTerminal,
            modoDiario = actual.modoDiario,
            temaDiario = actual.temaDiario,
            modoArcade = actual.modoArcade,
            temaArcade = actual.temaArcade,
            modoTicket = actual.modoTicket,
            temaTicket = actual.temaTicket,
            modoPlano = actual.modoPlano,
            temaPlano = actual.temaPlano,
            temaRetro = actual.temaRetro,
            temaDelSistema = actual.temaDelSistema,
            temaElegido = actual.temaElegido,
            mostrarTiemposEnCuadricula = actual.mostrarTiemposEnCuadricula,
        )
        storage.putString(AjustesConfig.KEY_IDIOMA, defaults.idioma.id)
        storage.putBoolean(AjustesConfig.KEY_MOSTRAR_SCRAMBLE, defaults.mostrarScramble)
        storage.putInt(AjustesConfig.KEY_TAMANO_SCRAMBLE, defaults.tamanoScramble.indice)
        storage.putString(AjustesConfig.KEY_FUENTE_SCRAMBLE, defaults.fuenteScramble.id)
        storage.putDouble(AjustesConfig.KEY_TAMANO_TIMER, defaults.tamanoTimer)
        storage.putString(AjustesConfig.KEY_FUENTE_TIMER, defaults.fuenteTimer.id)
        storage.putBoolean(AjustesConfig.KEY_MANTENER, defaults.mantenerParaIniciar)
        storage.putDouble(AjustesConfig.KEY_TIEMPO_ESPERA, defaults.tiempoEspera)
        storage.putString(AjustesConfig.KEY_COLOR_LISTO, defaults.colorListo.id)
        storage.putBoolean(AjustesConfig.KEY_INSPECCION_15S, defaults.inspeccion15s)
        storage.putBoolean(AjustesConfig.KEY_AVISOS_INSPECCION, defaults.avisosInspeccion)
        storage.putBoolean(AjustesConfig.KEY_OCULTAR_TIEMPO, defaults.ocultarTiempoCorriendo)
        storage.putString(AjustesConfig.KEY_PRECISION, defaults.precision.id)
        storage.putBoolean(AjustesConfig.KEY_VIBRACION, defaults.vibracion)
        _uiState.update { it.copy(ajustes = defaults) }
    }

    companion object {
        private const val KEY_SAVED_SESIONES = "savedSesiones"
        private const val KEY_SESION_ID = "sesionSeleccionadaId"
        private const val KEY_CATEGORIA = "categoriaSeleccionada"
        private const val KEY_NOMBRE = "nombreSeleccionada"
    }
}
