package org.example.project.viewmodel

import org.example.project.R
import org.example.project.platform.textoApp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlin.time.TimeMark
import kotlin.time.TimeSource
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.example.project.domain.ScrambleGenerator
import org.example.project.model.CompetenciaSimulada
import org.example.project.model.ConfiguracionCompetencia
import org.example.project.model.PenalizacionTiempo
import org.example.project.model.RondaCompetencia
import org.example.project.model.Tiempo
import org.example.project.model.TimerState
import org.example.project.platform.KeyValueStorage
import org.example.project.platform.currentEpochMillis
import org.example.project.platform.platformStorage

@Serializable
private data class ArchivoCompetencias(
    val activa: CompetenciaSimulada? = null,
    val historial: List<CompetenciaSimulada> = emptyList(),
) {
    val esValido: Boolean
        get() = (activa?.let { it.esValida && it.resultado == null } ?: true) &&
            historial.all { it.esValida && it.resultado != null }
}

data class CompetenciaUiState(
    val activa: CompetenciaSimulada? = null,
    val historial: List<CompetenciaSimulada> = emptyList(),
    val resumen: CompetenciaSimulada? = null,
    val timerState: TimerState = TimerState(),
    val marcaInspeccion: TimeMark? = null,
    val marcaResolucion: TimeMark? = null,
    val generandoScramble: Boolean = false,
    val scrambleError: Boolean = false,
    val intentoPendiente: Tiempo? = null,
    val aviso: String? = null,
) {
    val scrambleListo: Boolean
        get() = activa?.scramblePendiente != null && intentoPendiente == null

    val resultadoCronometro: Tiempo?
        get() = intentoPendiente ?: activa?.rondaActual?.intentos?.lastOrNull()
}

class CompetenciaViewModel(
    private val storage: KeyValueStorage = platformStorage(),
    private val generarMezcla: suspend (String) -> String = ScrambleGenerator::generar,
    private val reloj: TimeSource = RelojCronometro,
    private val dispatcherMezcla: CoroutineDispatcher = Dispatchers.Default,
    private val dispatcherPersistencia: CoroutineDispatcher =
        if (dispatcherMezcla == Dispatchers.Default) Dispatchers.IO.limitedParallelism(1) else dispatcherMezcla,
) : ViewModel() {
    private val json = Json { ignoreUnknownKeys = true }
    private var tareaMezcla: Job? = null
    private var vencimientoInspeccion: Job? = null
    private val _uiState = MutableStateFlow(cargar())
    val uiState = _uiState.asStateFlow()

    init {
        prepararScramble()
    }

    fun iniciar(configuracion: ConfiguracionCompetencia): Boolean {
        val estado = _uiState.value
        if (estado.activa != null) {
            avisar(textoApp(R.string.competir_046d54b3bc, "Ya tienes una competencia en curso."))
            return false
        }
        if (!configuracion.esValida) return false
        if (!guardar(ArchivoCompetencias(CompetenciaSimulada(configuracion = configuracion), estado.historial))) return false
        _uiState.update { it.copy(timerState = TimerState(), resumen = null, scrambleError = false) }
        prepararScramble()
        return true
    }

    fun descartarActiva(): Boolean {
        val estado = _uiState.value
        if (estado.activa == null) return true
        if (!guardar(ArchivoCompetencias(historial = estado.historial))) return false
        tareaMezcla?.cancel()
        tareaMezcla = null
        cancelarIntentoEnCurso()
        _uiState.update {
            it.copy(
                generandoScramble = false,
                scrambleError = false,
                intentoPendiente = null,
            )
        }
        return true
    }

    fun borrarHistorial(id: String) {
        val estado = _uiState.value
        if (estado.historial.none { it.id == id }) return
        guardar(ArchivoCompetencias(estado.activa, estado.historial.filterNot { it.id == id }))
    }

    fun iniciarInspeccion() {
        val estado = _uiState.value
        if (!estado.scrambleListo || estado.timerState.enCurso) return
        val marca = reloj.markNow()
        _uiState.update { it.copy(timerState = TimerState(enInspeccion = true), marcaInspeccion = marca) }
        vencimientoInspeccion = viewModelScope.launch {
            var restante = 17_000L - marca.elapsedNow().inWholeMilliseconds
            while (restante > 0) {
                delay(restante)
                restante = 17_000L - marca.elapsedNow().inWholeMilliseconds
            }
            if (_uiState.value.marcaInspeccion == marca) registrarDnfPorInspeccion()
        }
    }

    fun iniciarCronometro() {
        val estado = _uiState.value
        if (!estado.scrambleListo || !estado.timerState.enInspeccion) return
        val transcurrido = estado.marcaInspeccion?.elapsedNow()?.inWholeMilliseconds ?: return
        if (transcurrido >= 17_000L) {
            registrarDnfPorInspeccion()
            return
        }
        vencimientoInspeccion?.cancel()
        vencimientoInspeccion = null
        val penalizacion = if (transcurrido >= 15_000L) PenalizacionTiempo.MAS_DOS else PenalizacionTiempo.NINGUNA
        _uiState.update {
            it.copy(
                timerState = TimerState(estaCorriendo = true, penalizacionInspeccion = penalizacion),
                marcaInspeccion = null,
                marcaResolucion = reloj.markNow(),
            )
        }
    }

    private fun registrarDnfPorInspeccion() {
        vencimientoInspeccion?.cancel()
        vencimientoInspeccion = null
        registrar(0.0, PenalizacionTiempo.DNF)
    }

    fun detenerYRegistrarTiempo() {
        val estado = _uiState.value
        val timer = estado.timerState
        val marca = estado.marcaResolucion ?: return
        val segundos = marca.elapsedNow().inWholeNanoseconds / 1_000_000_000.0
        if (!timer.estaCorriendo || segundos < 0.01) return
        registrar(segundos, timer.penalizacionInspeccion)
    }

    fun cancelarIntentoEnCurso() {
        vencimientoInspeccion?.cancel()
        vencimientoInspeccion = null
        _uiState.update { it.copy(timerState = TimerState(), marcaInspeccion = null, marcaResolucion = null) }
    }

    private fun registrar(segundos: Double, penalizacion: PenalizacionTiempo) {
        val estado = _uiState.value
        val activa = estado.activa ?: return
        val mezcla = activa.scramblePendiente ?: return
        if (estado.intentoPendiente != null || activa.listaParaConfirmar) return

        val intento = Tiempo(
            tiempo = segundos,
            scramble = mezcla,
            fechaEpochMillis = currentEpochMillis(),
            categoria = activa.configuracion.categoria,
        ).conPenalizacion(penalizacion)
        _uiState.update { it.copy(timerState = TimerState(tiempoTranscurrido = segundos), marcaInspeccion = null, marcaResolucion = null, intentoPendiente = intento) }
        reintentarGuardado()
    }

    fun reintentarGuardado() {
        val estado = _uiState.value
        val intento = estado.intentoPendiente ?: return
        val activa = estado.activa ?: return
        val ronda = activa.rondaActual ?: return
        if (activa.listaParaConfirmar || activa.scramblePendiente != intento.scramble) return

        val nueva = activa.reemplazarUltimaRonda(ronda.copy(intentos = ronda.intentos + intento))
            .copy(scramblePendiente = null)
        if (guardar(ArchivoCompetencias(nueva, estado.historial))) {
            _uiState.update { it.copy(intentoPendiente = null) }
            prepararScramble()
        }
    }

    fun penalizar(id: String, penalizacion: PenalizacionTiempo) {
        val estado = _uiState.value
        val activa = estado.activa ?: return
        val ronda = activa.rondaActual ?: return
        if (!activa.listaParaConfirmar) return
        val intento = ronda.intentos.firstOrNull { it.id == id } ?: return
        if (intento.esDnfDeInspeccion ||
            intento.penalizacion == penalizacion
        ) return

        val intentos = ronda.intentos.map { if (it.id == id) it.conPenalizacion(penalizacion) else it }
        guardar(ArchivoCompetencias(activa.reemplazarUltimaRonda(ronda.copy(intentos = intentos)), estado.historial))
    }

    fun confirmarRonda() {
        val estado = _uiState.value
        val activa = estado.activa ?: return
        val ronda = activa.rondaActual ?: return
        if (!activa.listaParaConfirmar) return
        var siguiente = activa.reemplazarUltimaRonda(ronda.copy(confirmada = true))
        if (activa.clasifica(ronda) && ronda.indice + 1 < activa.configuracion.metas.size) {
            siguiente = siguiente.copy(rondas = siguiente.rondas + RondaCompetencia(indice = ronda.indice + 1))
        }
        val termino = siguiente.resultado != null
        val archivo = if (termino) ArchivoCompetencias(historial = listOf(siguiente) + estado.historial)
        else ArchivoCompetencias(siguiente, estado.historial)
        if (guardar(archivo)) {
            _uiState.update { it.copy(timerState = TimerState(), resumen = siguiente.takeIf { termino }) }
            prepararScramble()
        }
    }

    fun cerrarResumen() {
        _uiState.update { it.copy(resumen = null) }
    }

    fun limpiarAviso() = avisar(null)

    fun reintentarScramble() = prepararScramble()

    private fun prepararScramble() {
        val estado = _uiState.value
        val activa = estado.activa ?: return
        if (activa.scramblePendiente != null || activa.listaParaConfirmar || estado.generandoScramble) return
        _uiState.update { it.copy(generandoScramble = true, scrambleError = false) }

        tareaMezcla = viewModelScope.launch {
            try {
                val mezcla = withContext(dispatcherMezcla) { generarMezcla(activa.configuracion.categoria) }
                check(mezcla.isNotBlank())
                val actual = _uiState.value
                val torneo = actual.activa?.takeIf { it.id == activa.id } ?: return@launch
                if (!guardarEnSegundoPlano(ArchivoCompetencias(torneo.copy(scramblePendiente = mezcla), actual.historial))) {
                    _uiState.update { it.copy(scrambleError = true) }
                }
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                _uiState.update { if (it.activa?.id == activa.id) it.copy(scrambleError = true) else it }
            } finally {
                _uiState.update { if (it.activa?.id == activa.id) it.copy(generandoScramble = false) else it }
            }
        }
    }

    private fun cargar(): CompetenciaUiState {
        return try {
            val raw = storage.readLargeText(CLAVE_ARCHIVO) ?: return CompetenciaUiState()
            val archivo = json.decodeFromString<ArchivoCompetencias>(raw)
            check(archivo.esValido)
            CompetenciaUiState(activa = archivo.activa, historial = archivo.historial)
        } catch (_: Exception) {
            storage.backupCorruptLargeText(CLAVE_ARCHIVO)
            CompetenciaUiState(aviso = ERROR_LECTURA)
        }
    }

    private suspend fun guardarEnSegundoPlano(archivo: ArchivoCompetencias): Boolean {
        return try {
            val serializado = withContext(dispatcherPersistencia) {
                val contenido = json.encodeToString(ArchivoCompetencias.serializer(), archivo)
                storage.writeLargeText(CLAVE_ARCHIVO, contenido)
            }
            _uiState.update { it.copy(activa = archivo.activa, historial = archivo.historial, aviso = null) }
            true
        } catch (_: Exception) {
            avisar(textoApp(R.string.competir_5c82397c0a, "No se pudo guardar la competencia. Vuelve a intentarlo."))
            false
        }
    }

    private fun guardar(archivo: ArchivoCompetencias): Boolean {
        return try {
            storage.writeLargeText(CLAVE_ARCHIVO, json.encodeToString(ArchivoCompetencias.serializer(), archivo))
            _uiState.update { it.copy(activa = archivo.activa, historial = archivo.historial, aviso = null) }
            true
        } catch (_: Exception) {
            avisar(textoApp(R.string.competir_5c82397c0a, "No se pudo guardar la competencia. Vuelve a intentarlo."))
            false
        }
    }

    private fun avisar(mensaje: String?) {
        _uiState.update { it.copy(aviso = mensaje) }
    }

    private fun CompetenciaSimulada.reemplazarUltimaRonda(ronda: RondaCompetencia): CompetenciaSimulada =
        copy(rondas = rondas.dropLast(1) + ronda)

    private companion object {
        const val CLAVE_ARCHIVO = "competencias_simuladas_v1"
        val ERROR_LECTURA get() = textoApp(R.string.competir_defcd92234, "No se pudo abrir el historial de competencias.")
    }
}
