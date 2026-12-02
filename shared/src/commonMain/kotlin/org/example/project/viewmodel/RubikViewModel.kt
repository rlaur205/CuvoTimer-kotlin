package org.example.project.viewmodel

import androidx.lifecycle.ViewModel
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
import org.example.project.model.Sesion
import org.example.project.model.TamanoScramble
import org.example.project.model.TemaRetro
import org.example.project.model.Tiempo
import org.example.project.model.TimerState
import org.example.project.platform.KeyValueStorage
import org.example.project.platform.currentEpochMillis
import org.example.project.platform.platformStorage
import org.example.project.theme.TemaApp

data class RubikUiState(
    val sesiones: List<Sesion> = emptyList(),
    val idSesionActual: String = "",
    val scrambleActual: String = "",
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
) : ViewModel() {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = false
    }

    private val _uiState = MutableStateFlow(cargarEstadoInicial())
    val uiState: StateFlow<RubikUiState> = _uiState.asStateFlow()

    init {
        val cat = _uiState.value.sesionActual.categoria
        scrambleService.iniciar(cat)
        if (_uiState.value.scrambleActual.isEmpty()) {
            _uiState.update { it.copy(scrambleActual = scrambleService.siguiente(cat)) }
        }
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
            idioma = IdiomaAjuste.entries.firstOrNull { it.id == storage.getString(AjustesConfig.KEY_IDIOMA) } ?: IdiomaAjuste.SISTEMA,
            modoRetro = storage.getBoolean(AjustesConfig.KEY_MODO_RETRO, true),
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
            inspeccion15s = storage.getBoolean(AjustesConfig.KEY_INSPECCION_15S, true),
            avisosInspeccion = storage.getBoolean(AjustesConfig.KEY_AVISOS_INSPECCION, false),
            ocultarTiempoCorriendo = storage.getBoolean(AjustesConfig.KEY_OCULTAR_TIEMPO, false),
        )

        return RubikUiState(
            sesiones = sesiones,
            idSesionActual = sesionActiva.id,
            scrambleActual = scrambleService.siguiente(sesionActiva.categoria),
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
                // Fallback to defaults if corrupted
            }
        }
        val fecha = currentEpochMillis()
        val iniciales = PuzzleCatalog.sesionesIniciales().map { it.copy(fechaCreacionEpochMillis = fecha) }
        if (raw.isNullOrBlank()) persistirSesiones(iniciales)
        return iniciales
    }

    private fun persistirSesiones(sesiones: List<Sesion>) {
        try {
            storage.writeLargeText(KEY_SAVED_SESIONES, json.encodeToString(sesiones))
        } catch (_: Exception) {
            // Ignore serialization errors gracefully
        }
    }

    private fun persistirSeleccion(sesion: Sesion) {
        storage.putString(KEY_SESION_ID, sesion.id)
        storage.putString(KEY_CATEGORIA, sesion.categoria)
        storage.putString(KEY_NOMBRE, sesion.nombre)
    }

    // MARK: - Cronómetro

    fun iniciarInspeccion() {
        _uiState.update { state ->
            state.copy(
                idTiempoMostrado = null,
                timerState = TimerState(
                    estaCorriendo = false,
                    tiempoTranscurrido = 0.0,
                    enInspeccion = true,
                    penalizacionInspeccion = PenalizacionTiempo.NINGUNA,
                ),
            )
        }
    }

    fun iniciarCronometro(penalizacionInspeccion: PenalizacionTiempo = PenalizacionTiempo.NINGUNA) {
        _uiState.update { state ->
            state.copy(
                idTiempoMostrado = null,
                timerState = TimerState(
                    estaCorriendo = true,
                    tiempoTranscurrido = 0.0,
                    enInspeccion = false,
                    penalizacionInspeccion = penalizacionInspeccion,
                ),
            )
        }
    }

    fun registrarDnfPorInspeccion() {
        val current = _uiState.value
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

        val siguienteScramble = scrambleService.siguiente(sesion.categoria)
        _uiState.update { state ->
            state.copy(
                sesiones = nuevasSesiones,
                idTiempoMostrado = nuevoTiempo.id,
                timerState = TimerState(estaCorriendo = false, tiempoTranscurrido = 0.0),
                scrambleActual = siguienteScramble,
            )
        }
    }

    fun detenerYRegistrarTiempo(duracionSegundos: Double) {
        if (duracionSegundos < 0.01) {
            _uiState.update { state ->
                state.copy(
                    idTiempoMostrado = null,
                    timerState = TimerState(estaCorriendo = false, tiempoTranscurrido = 0.0),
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

        val siguienteScramble = scrambleService.siguiente(sesion.categoria)
        _uiState.update { state ->
            state.copy(
                sesiones = nuevasSesiones,
                idTiempoMostrado = nuevoTiempo.id,
                timerState = TimerState(estaCorriendo = false, tiempoTranscurrido = duracionSegundos),
                scrambleActual = siguienteScramble,
            )
        }
    }

    fun nuevoScramble() {
        val cat = _uiState.value.sesionActual.categoria
        _uiState.update { it.copy(scrambleActual = scrambleService.siguiente(cat)) }
    }

    fun borrarUltimoTiempo() {
        val current = _uiState.value
        val sesion = current.sesionActual
        if (sesion.tiempos.isEmpty()) return

        val nuevasSesiones = current.sesiones.map { s ->
            if (s.id == sesion.id) s.copy(tiempos = s.tiempos.dropLast(1)) else s
        }
        persistirSesiones(nuevasSesiones)
        val siguienteScramble = scrambleService.siguiente(sesion.categoria)

        _uiState.update { state ->
            state.copy(
                sesiones = nuevasSesiones,
                idTiempoMostrado = null,
                timerState = TimerState(estaCorriendo = false, tiempoTranscurrido = 0.0),
                scrambleActual = siguienteScramble,
            )
        }
    }

    // MARK: - Gestión de Tiempos

    fun establecerPenalizacion(penalizacion: PenalizacionTiempo, tiempoId: String) {
        val current = _uiState.value
        val sesion = current.sesionActual
        val objetivo = sesion.tiempos.firstOrNull { it.id == tiempoId } ?: return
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

    fun eliminarTiempoSeleccionado(tiempoId: String) {
        val current = _uiState.value
        val sesion = current.sesionActual
        val nuevasSesiones = current.sesiones.map { s ->
            if (s.id == sesion.id) s.copy(tiempos = s.tiempos.filterNot { it.id == tiempoId }) else s
        }
        persistirSesiones(nuevasSesiones)
        _uiState.update { state ->
            state.copy(
                sesiones = nuevasSesiones,
                idTiempoMostrado = if (state.idTiempoMostrado == tiempoId) null else state.idTiempoMostrado,
                timerState = if (state.idTiempoMostrado == tiempoId) TimerState() else state.timerState,
            )
        }
    }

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
                timerState = TimerState(),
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

    fun seleccionarSesion(sesion: Sesion) {
        if (_uiState.value.idSesionActual == sesion.id) return
        persistirSeleccion(sesion)
        scrambleService.precargar(sesion.categoria)
        val nuevoScramble = scrambleService.siguiente(sesion.categoria)
        _uiState.update { state ->
            state.copy(
                idSesionActual = sesion.id,
                idTiempoMostrado = null,
                timerState = TimerState(),
                scrambleActual = nuevoScramble,
            )
        }
    }

    fun crearSesion(nombre: String, categoria: String): Boolean {
        val limpio = nombre.trim()
        if (limpio.isEmpty() || limpio.length > 10) return false
        val nueva = Sesion(nombre = limpio, categoria = categoria, fechaCreacionEpochMillis = currentEpochMillis())
        val nuevasSesiones = _uiState.value.sesiones + nueva
        persistirSesiones(nuevasSesiones)
        _uiState.update { it.copy(sesiones = nuevasSesiones) }
        return true
    }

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
        storage.writeLargeText(KEY_SAVED_SESIONES, json.encodeToString(historial))
        _uiState.update { it.copy(sesiones = historial) }
        return nuevas.size
    }

    fun borrarSesion(sesion: Sesion) {
        val current = _uiState.value
        if (current.sesiones.size <= 1) return
        val restantes = current.sesiones.filterNot { it.id == sesion.id }
        if (restantes.isEmpty()) return

        persistirSesiones(restantes)
        val eraActual = current.idSesionActual == sesion.id
        val nuevaActiva = if (eraActual) restantes.first() else current.sesionActual
        if (eraActual) persistirSeleccion(nuevaActiva)

        _uiState.update { state ->
            state.copy(
                sesiones = restantes,
                idSesionActual = nuevaActiva.id,
                idTiempoMostrado = if (eraActual) null else state.idTiempoMostrado,
                timerState = if (eraActual) TimerState() else state.timerState,
                scrambleActual = if (eraActual) scrambleService.siguiente(nuevaActiva.categoria) else state.scrambleActual,
            )
        }
    }

    // MARK: - Ajustes

    fun setModoRetro(activo: Boolean) {
        storage.putBoolean(AjustesConfig.KEY_MODO_RETRO, activo)
        _uiState.update { it.copy(ajustes = it.ajustes.copy(modoRetro = activo)) }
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

    fun setPrecision(precision: PrecisionAjuste) {
        _uiState.update { it.copy(ajustes = it.ajustes.copy(precision = precision)) }
    }

    fun setVibracion(activo: Boolean) {
        _uiState.update { it.copy(ajustes = it.ajustes.copy(vibracion = activo)) }
    }

    fun setSincronizarNube(activo: Boolean) {
        _uiState.update { it.copy(ajustes = it.ajustes.copy(sincronizarNube = activo)) }
    }

    fun restablecerAjustes() {
        val actual = _uiState.value.ajustes
        val defaults = AjustesConfig(
            modoRetro = actual.modoRetro,
            temaRetro = actual.temaRetro,
            temaDelSistema = actual.temaDelSistema,
            temaElegido = actual.temaElegido,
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
        _uiState.update { it.copy(ajustes = defaults) }
    }

    companion object {
        private const val KEY_SAVED_SESIONES = "savedSesiones"
        private const val KEY_SESION_ID = "sesionSeleccionadaId"
        private const val KEY_CATEGORIA = "categoriaSeleccionada"
        private const val KEY_NOMBRE = "nombreSeleccionada"
    }
}
