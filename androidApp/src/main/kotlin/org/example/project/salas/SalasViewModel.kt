package org.example.project.salas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToLong
import kotlin.time.TimeMark
import kotlin.time.TimeSource
import org.example.project.domain.ScrambleGenerator
import org.example.project.model.PenalizacionTiempo
import org.example.project.model.Tiempo
import org.example.project.model.TimerState
import org.example.project.platform.currentEpochMillis

internal data class DetalleJugadorSala(
    val jugador: JugadorRondaSala,
    val resultados: List<ResultadoHistorialSala> = emptyList(),
    val cargando: Boolean = false,
    val completo: Boolean = false,
    val aviso: String? = null,
    val categoria: String = "3x3",
) {
    val mejorMilliseconds: Long? get() = resultados.filter { (it.categoria ?: "3x3") == categoria }.mapNotNull { it.milisegundos }.minOrNull()
    val peorMilliseconds: Long? get() = resultados.filter { (it.categoria ?: "3x3") == categoria }.mapNotNull { it.milisegundos }.maxOrNull()
}

internal enum class ConexionSala { DESCONECTADA, CONECTANDO, CONECTADA, RECONECTANDO }

internal data class SalasUiState(
    val configurada: Boolean,
    val ocupada: Boolean = false,
    val conexion: ConexionSala = ConexionSala.DESCONECTADA,
    val codigo: String? = null,
    val categoria: String? = null,
    val categoriaSolicitada: String? = null,
    val participantes: List<ParticipanteSala> = emptyList(),
    val esAnfitrion: Boolean = false,
    val ronda: RondaSala? = null,
    val aviso: String? = null,
    val jugadorLocalId: String? = null,
    val timerState: TimerState = TimerState(),
    val marcaInspeccion: TimeMark? = null,
    val marcaResolucion: TimeMark? = null,
    val resultadoLocal: Tiempo? = null,
    val iniciandoRonda: Boolean = false,
    val resultadoPendiente: Boolean = false,
    val enviandoResultado: Boolean = false,
    val confirmarSiguienteRonda: Boolean = false,
    val inspeccionSiguiente: Boolean? = null,
    val inspeccionBloqueada: Boolean = false,
    val detalle: DetalleJugadorSala? = null,
) {
    val puedeIniciarRonda: Boolean
        get() = conexion == ConexionSala.CONECTADA && esAnfitrion && ronda == null &&
            !iniciandoRonda && (categoria != null || categoriaSolicitada != null)
    val puedeResolver: Boolean
        get() = !resultadoPendiente && resultadoLocal == null && ronda?.jugadores?.any {
            it.id == jugadorLocalId && it.estado != "finished"
        } == true && (conexion == ConexionSala.CONECTADA || timerState.enCurso)
    val puedeIniciarSiguienteRonda: Boolean
        get() = conexion == ConexionSala.CONECTADA && esAnfitrion && ronda?.jugadores?.isNotEmpty() == true &&
            !iniciandoRonda && !resultadoPendiente && !enviandoResultado
}

internal class SalasViewModel(
    private val api: SalasApi?,
    private val reloj: TimeSource = TimeSource.Monotonic,
    private val dispatcherScramble: CoroutineDispatcher = Dispatchers.Default,
) : ViewModel() {
    private data class Conexion(
        val codigo: String,
        val nombre: String,
        val jugador: String,
        val anfitrion: String?,
        val categoriaSolicitada: String?,
    )

    private val _uiState = MutableStateFlow(SalasUiState(configurada = api != null))
    val uiState = _uiState.asStateFlow()
    private var conexion: Conexion? = null
    private var socket: ConexionSocketSala? = null
    private var tarea: Job? = null
    private var esperaInstantanea: Job? = null
    private var tareaRonda: Job? = null
    private var tareaResultado: Job? = null
    private var tareaInspeccion: Job? = null
    private var tareaHistorial: Job? = null
    private var revisionHistorial = 0L
    private var cursorHistorial: Int? = null
    private var historialRondaId: String? = null
    private data class ResultadoPendiente(val rondaId: String, val milisegundos: Long?)
    private data class AvancePreparado(val rondaId: String, val categoria: String, val inspeccion: Boolean, val scramble: String)
    private var pendiente: ResultadoPendiente? = null
    private var avancePreparado: AvancePreparado? = null
    private var rondaAConfirmar: String? = null
    private var revision = 0L
    private var yaConectado = false
    private var reintentos = 0

    fun crearSala(nombre: String, categoria: String) {
        val servicio = api ?: return
        if (_uiState.value.ocupada || conexion != null) return
        val limpio = validarNombre(nombre) ?: return
        if (categoria.isBlank()) {
            avisar("Elige una categoría.")
            return
        }
        val actual = ++revision
        _uiState.update { it.copy(ocupada = true, aviso = null) }
        tarea = viewModelScope.launch {
            try {
                val sala = servicio.crear(categoria)
                if (actual != revision) return@launch
                conexion = Conexion(sala.code, limpio, tokenAleatorio(), sala.hostToken, categoria)
                conectar(actual, false)
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                if (actual == revision) _uiState.update { it.copy(ocupada = false, aviso = "No se pudo crear la sala. Inténtalo de nuevo.") }
            }
        }
    }

    fun unirse(codigo: String, nombre: String) {
        val servicio = api ?: return
        if (_uiState.value.ocupada || conexion != null) return
        val limpio = validarNombre(nombre) ?: return
        val codigoLimpio = codigo.trim().uppercase(Locale.ROOT)
        if (!codigoSalaValido(codigoLimpio)) {
            avisar("Introduce un código de sala válido.")
            return
        }
        val actual = ++revision
        _uiState.update { it.copy(ocupada = true, aviso = null) }
        tarea = viewModelScope.launch {
            try {
                val codigoConfirmado = servicio.comprobar(codigoLimpio)
                if (actual != revision) return@launch
                conexion = Conexion(codigoConfirmado, limpio, tokenAleatorio(), null, null)
                conectar(actual, false)
            } catch (error: CancellationException) {
                throw error
            } catch (error: SalasApiException) {
                if (actual == revision) _uiState.update { it.copy(ocupada = false, aviso = if (error.status == 404) "No se encontró la sala." else "No se pudo abrir la sala. Inténtalo de nuevo.") }
            } catch (_: Exception) {
                if (actual == revision) _uiState.update { it.copy(ocupada = false, aviso = "No se pudo abrir la sala. Inténtalo de nuevo.") }
            }
        }
    }

    fun reintentar() {
        if (conexion == null || _uiState.value.ocupada) return
        tarea?.cancel()
        reintentos = 0
        conectar(++revision, false)
    }

    fun salir() {
        revision++
        tarea?.cancel()
        tarea = null
        tareaRonda?.cancel()
        tareaRonda = null
        tareaResultado?.cancel()
        tareaResultado = null
        tareaInspeccion?.cancel()
        tareaInspeccion = null
        tareaHistorial?.cancel()
        tareaHistorial = null
        revisionHistorial++
        cursorHistorial = null
        historialRondaId = null
        pendiente = null
        avancePreparado = null
        rondaAConfirmar = null
        esperaInstantanea?.cancel()
        esperaInstantanea = null
        socket?.cerrar()
        socket = null
        conexion = null
        yaConectado = false
        reintentos = 0
        _uiState.value = SalasUiState(configurada = api != null)
    }

    private fun conectar(actual: Long, reconectando: Boolean) {
        val servicio = api ?: return
        val datos = conexion ?: return
        esperaInstantanea?.cancel()
        socket?.cerrar()
        _uiState.update {
            it.copy(ocupada = true, codigo = datos.codigo, categoriaSolicitada = datos.categoriaSolicitada, participantes = emptyList(), esAnfitrion = false,
                conexion = if (reconectando) ConexionSala.RECONECTANDO else ConexionSala.CONECTANDO, aviso = null)
        }
        val idJugador = hash(datos.jugador)
        socket = servicio.conectar(datos.codigo, datos.nombre, datos.jugador, datos.anfitrion, object : SalasSocketListener {
            override fun estado(estado: EstadoSalaRemoto) {
                viewModelScope.launch {
                    if (actual != revision) return@launch
                    esperaInstantanea?.cancel()
                    esperaInstantanea = null
                    val seReconecto = _uiState.value.conexion != ConexionSala.CONECTADA
                    yaConectado = true
                    reintentos = 0
                    val categoria = estado.category ?: estado.round?.categoria
                    val aviso = when {
                        categoria == null -> "Esta versión del servidor todavía no confirma la categoría de la sala."
                        datos.categoriaSolicitada != null && datos.categoriaSolicitada != categoria -> "La categoría de la sala es $categoria, distinta de la seleccionada."
                        else -> null
                    }
                    val propio = estado.participants.firstOrNull { it.id == idJugador }
                    _uiState.update { it.copy(ocupada = false, conexion = ConexionSala.CONECTADA, categoria = categoria,
                        participantes = estado.participants, esAnfitrion = propio?.esAnfitrion == true && datos.anfitrion != null,
                        jugadorLocalId = idJugador, aviso = aviso) }
                    aplicarRonda(datos, estado.round)
                    if (seReconecto && pendiente != null && tareaResultado?.isActive != true) reintentarResultado()
                    else if (seReconecto && pendiente == null) {
                        when {
                            _uiState.value.timerState.estaCorriendo -> enviarEstado("solving")
                            _uiState.value.timerState.enInspeccion -> enviarEstado("inspecting")
                        }
                    }
                }
            }

            override fun desconectado() {
                viewModelScope.launch {
                    desconectar(actual)
                }
            }
        })
        if (actual == revision && _uiState.value.conexion != ConexionSala.CONECTADA) {
            esperaInstantanea = viewModelScope.launch {
                delay(18_000)
                desconectar(actual)
            }
        }
    }

    private fun desconectar(actual: Long) {
        if (actual != revision) return
        val siguienteRevision = ++revision
        esperaInstantanea?.cancel()
        esperaInstantanea = null
        socket?.cerrar()
        socket = null
        if (yaConectado && reintentos < 3) {
            reintentos++
            _uiState.update { it.copy(ocupada = true, conexion = ConexionSala.RECONECTANDO, participantes = emptyList(), esAnfitrion = false) }
            tarea = viewModelScope.launch {
                delay(reintentos * 1000L)
                if (siguienteRevision == revision) conectar(siguienteRevision, true)
            }
        } else {
            _uiState.update { it.copy(ocupada = false, conexion = ConexionSala.DESCONECTADA,
                participantes = emptyList(), esAnfitrion = false, aviso = "Se perdió la conexión. Puedes volver a intentarlo.") }
        }
    }

    private fun validarNombre(nombre: String): String? {
        val limpio = nombre.trim()
        if (limpio.isEmpty() || limpio.codePointCount(0, limpio.length) > 30 || limpio.any { it <= '\u001f' || it == '\u007f' }) {
            avisar("Introduce un nombre válido de hasta 30 caracteres.")
            return null
        }
        return limpio
    }

    fun iniciarRonda() {
        val servicio = api ?: return
        val datos = conexion ?: return
        val estado = _uiState.value
        val categoria = estado.categoria ?: estado.categoriaSolicitada ?: return
        val host = datos.anfitrion ?: return
        if (!estado.puedeIniciarRonda) return
        _uiState.update { it.copy(iniciandoRonda = true, aviso = null) }
        tareaRonda = viewModelScope.launch {
            try {
                val scramble = withContext(dispatcherScramble) {
                    ScrambleGenerator.generar(categoria)
                }
                if (conexion !== datos || _uiState.value.ronda != null || _uiState.value.conexion != ConexionSala.CONECTADA) return@launch
                val ronda = servicio.iniciarRonda(datos.codigo, host, categoria, scramble)
                if (conexion === datos) aplicarRonda(datos, ronda)
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                if (conexion === datos && _uiState.value.ronda == null) avisar("No se pudo iniciar la ronda. Inténtalo de nuevo.")
            } finally {
                if (conexion === datos) _uiState.update { it.copy(iniciandoRonda = false) }
            }
        }
    }

    fun solicitarSiguienteRonda() {
        val estado = _uiState.value
        val ronda = estado.ronda ?: return
        if (!estado.puedeIniciarSiguienteRonda) return
        if (ronda.jugadores.any { it.estado != "finished" }) {
            rondaAConfirmar = ronda.id
            _uiState.update { it.copy(confirmarSiguienteRonda = true) }
        } else {
            avanzarRonda(ronda.id, false)
        }
    }

    fun configurarInspeccionSiguiente(activa: Boolean) {
        val estado = _uiState.value
        if (!estado.esAnfitrion || estado.ronda == null || estado.iniciandoRonda || estado.inspeccionBloqueada) return
        _uiState.update { it.copy(inspeccionSiguiente = activa) }
    }

    fun confirmarSiguienteRonda() {
        val rondaId = rondaAConfirmar ?: return
        val estado = _uiState.value
        if (!estado.confirmarSiguienteRonda || !estado.puedeIniciarSiguienteRonda) return
        rondaAConfirmar = null
        _uiState.update { it.copy(confirmarSiguienteRonda = false) }
        avanzarRonda(rondaId, true)
    }

    fun cancelarSiguienteRonda() {
        rondaAConfirmar = null
        _uiState.update { it.copy(confirmarSiguienteRonda = false) }
    }

    private fun avanzarRonda(rondaId: String, forzar: Boolean) {
        val servicio = api ?: return
        val datos = conexion ?: return
        val estado = _uiState.value
        val ronda = estado.ronda?.takeIf { it.id == rondaId } ?: return
        val host = datos.anfitrion ?: return
        if (!estado.puedeIniciarSiguienteRonda) return
        val categoria = estado.categoria ?: ronda.categoria ?: "3x3"
        val inspeccion = estado.inspeccionSiguiente ?: ronda.inspeccion
        _uiState.update { it.copy(iniciandoRonda = true, aviso = null) }
        tareaRonda = viewModelScope.launch {
            try {
                val preparado = avancePreparado?.takeIf { it.rondaId == rondaId } ?: run {
                    val scramble = withContext(dispatcherScramble) {
                        ScrambleGenerator.generar(categoria)
                    }
                    AvancePreparado(rondaId, categoria, inspeccion, scramble)
                }
                if (conexion !== datos || _uiState.value.ronda?.id != rondaId ||
                    _uiState.value.conexion != ConexionSala.CONECTADA || _uiState.value.resultadoPendiente ||
                    _uiState.value.enviandoResultado) return@launch
                avancePreparado = preparado
                _uiState.update { it.copy(inspeccionBloqueada = true) }
                val siguiente = servicio.siguienteRonda(datos.codigo, host, preparado.categoria, preparado.scramble,
                    preparado.inspeccion, preparado.rondaId, forzar)
                if (conexion === datos) {
                    aplicarRonda(datos, siguiente)
                    if (siguiente.id == rondaId && _uiState.value.ronda?.id == rondaId) {
                        avisar("El servidor no confirmó la siguiente ronda. Inténtalo de nuevo.")
                    }
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: SalasApiException) {
                if (conexion === datos && _uiState.value.ronda?.id == rondaId) {
                    if (error.status == 409 && error.code == "round_incomplete") {
                        rondaAConfirmar = rondaId
                        _uiState.update { it.copy(confirmarSiguienteRonda = true) }
                    } else avisar("No se pudo iniciar la siguiente ronda. Inténtalo de nuevo.")
                }
            } catch (_: Exception) {
                if (conexion === datos && _uiState.value.ronda?.id == rondaId) {
                    avisar("No se pudo iniciar la siguiente ronda. Inténtalo de nuevo.")
                }
            } finally {
                if (conexion === datos) _uiState.update { it.copy(iniciandoRonda = false) }
            }
        }
    }

    fun iniciarInspeccion() {
        val estado = _uiState.value
        if (!estado.puedeResolver || estado.timerState.enCurso || estado.ronda?.inspeccion != true) return
        _uiState.update { it.copy(timerState = TimerState(enInspeccion = true), marcaInspeccion = reloj.markNow()) }
        tareaInspeccion?.cancel()
        tareaInspeccion = viewModelScope.launch {
            while (_uiState.value.timerState.enInspeccion) {
                val elapsed = _uiState.value.marcaInspeccion?.elapsedNow()?.inWholeMilliseconds ?: return@launch
                if (elapsed >= 17_000L) {
                    registrarDnfPorInspeccion()
                    return@launch
                }
                delay((17_000L - elapsed).coerceAtLeast(1L))
            }
        }
        enviarEstado("inspecting")
    }

    fun iniciarCronometro(penalizacion: PenalizacionTiempo) {
        val estado = _uiState.value
        if (!estado.puedeResolver || estado.timerState.estaCorriendo || penalizacion == PenalizacionTiempo.DNF ||
            (estado.ronda?.inspeccion == true && !estado.timerState.enInspeccion)) return
        val inspeccionMs = estado.marcaInspeccion?.elapsedNow()?.inWholeMilliseconds
        if (inspeccionMs != null && inspeccionMs >= 17_000L) {
            registrarDnfPorInspeccion()
            return
        }
        val aplicada = if (inspeccionMs != null) {
            if (inspeccionMs >= 15_000L) PenalizacionTiempo.MAS_DOS else PenalizacionTiempo.NINGUNA
        } else penalizacion
        tareaInspeccion?.cancel()
        tareaInspeccion = null
        _uiState.update { it.copy(timerState = TimerState(estaCorriendo = true, penalizacionInspeccion = aplicada),
            marcaInspeccion = null, marcaResolucion = reloj.markNow()) }
        enviarEstado("solving")
    }

    fun registrarDnfPorInspeccion() {
        if (!_uiState.value.timerState.enInspeccion) return
        registrarResultado(0.0, PenalizacionTiempo.DNF)
    }

    fun detenerYRegistrarTiempo(segundos: Double) {
        val estado = _uiState.value
        if (!estado.timerState.estaCorriendo) return
        val medido = estado.marcaResolucion?.elapsedNow()?.inWholeNanoseconds?.div(1_000_000_000.0) ?: segundos
        if (!medido.isFinite() || medido < 0.01) return
        registrarResultado(medido, estado.timerState.penalizacionInspeccion)
    }

    private fun registrarResultado(segundos: Double, penalizacion: PenalizacionTiempo) {
        val estado = _uiState.value
        val ronda = estado.ronda ?: return
        if (pendiente != null || estado.resultadoLocal != null) return
        tareaInspeccion?.cancel()
        tareaInspeccion = null
        val tiempo = Tiempo(tiempo = segundos, scramble = ronda.scramble, fechaEpochMillis = currentEpochMillis(), categoria = ronda.categoria)
            .conPenalizacion(penalizacion)
        pendiente = ResultadoPendiente(ronda.id, tiempo.segundosValidos?.let { (it * 1000.0).roundToLong() })
        _uiState.update { it.copy(timerState = TimerState(tiempoTranscurrido = segundos), marcaInspeccion = null,
            marcaResolucion = null, resultadoLocal = tiempo, resultadoPendiente = true) }
        reintentarResultado()
    }

    fun reintentarResultado() {
        val servicio = api ?: return
        val datos = conexion ?: return
        val resultado = pendiente ?: return
        if (tareaResultado?.isActive == true || _uiState.value.ronda?.id != resultado.rondaId) return
        _uiState.update { it.copy(enviandoResultado = true, aviso = null) }
        tareaResultado = viewModelScope.launch {
            try {
                val ronda = servicio.enviarResultado(datos.codigo, datos.jugador, resultado.rondaId, resultado.milisegundos)
                if (conexion === datos && _uiState.value.ronda?.id == resultado.rondaId) aplicarRonda(datos, ronda)
                if (conexion === datos && pendiente == resultado) avisar("No se confirmó tu tiempo. Puedes reintentarlo.")
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                if (conexion === datos && pendiente == resultado) avisar("No se pudo enviar tu tiempo. Puedes reintentarlo.")
            } finally {
                if (conexion === datos && _uiState.value.ronda?.id == resultado.rondaId) {
                    _uiState.update { it.copy(enviandoResultado = false) }
                }
            }
        }
    }

    fun abrirDetalle(jugadorId: String) {
        val ronda = _uiState.value.ronda ?: return
        val jugador = ronda.jugadores.firstOrNull { it.id == jugadorId } ?: return
        tareaHistorial?.cancel()
        revisionHistorial++
        cursorHistorial = null
        historialRondaId = ronda.id
        _uiState.update { it.copy(detalle = DetalleJugadorSala(jugador = jugador, categoria = ronda.categoria ?: "3x3")) }
        reintentarHistorial()
    }

    fun cerrarDetalle() {
        tareaHistorial?.cancel()
        tareaHistorial = null
        revisionHistorial++
        cursorHistorial = null
        historialRondaId = null
        _uiState.update { it.copy(detalle = null) }
    }

    fun reintentarHistorial() {
        val servicio = api ?: return
        val datos = conexion ?: return
        val detalle = _uiState.value.detalle ?: return
        if (detalle.cargando || detalle.completo) return
        val rondaId = historialRondaId ?: return
        val revisionActual = revisionHistorial
        val jugadorId = detalle.jugador.id
        _uiState.update { it.copy(detalle = it.detalle?.copy(cargando = true, aviso = null)) }
        tareaHistorial = viewModelScope.launch {
            try {
                do {
                    val cursorAnterior = cursorHistorial
                    val pagina = servicio.historial(datos.codigo, datos.jugador, jugadorId, cursorAnterior)
                    if (conexion !== datos || revisionActual != revisionHistorial || historialRondaId != rondaId) return@launch
                    if (pagina.version != 1 || pagina.nextBefore != null &&
                        (pagina.nextBefore <= 0 || cursorAnterior != null && pagina.nextBefore >= cursorAnterior)) {
                        throw SalaRespuestaInvalidaException()
                    }
                    cursorHistorial = pagina.nextBefore
                    _uiState.update { state ->
                        val actual = state.detalle ?: return@update state
                        val resultados = (actual.resultados + pagina.resultados)
                            .distinctBy { it.numeroRonda }
                            .sortedByDescending { it.numeroRonda }
                        state.copy(detalle = actual.copy(resultados = resultados, completo = pagina.nextBefore == null))
                    }
                } while (cursorHistorial != null)
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                if (conexion === datos && revisionActual == revisionHistorial) {
                    _uiState.update { it.copy(detalle = it.detalle?.copy(aviso = "No se pudo cargar el historial. Inténtalo de nuevo.")) }
                }
            } finally {
                if (conexion === datos && revisionActual == revisionHistorial) {
                    _uiState.update { it.copy(detalle = it.detalle?.copy(cargando = false)) }
                }
            }
        }
    }

    private fun enviarEstado(estado: String) {
        val servicio = api ?: return
        val datos = conexion ?: return
        val rondaId = _uiState.value.ronda?.id ?: return
        viewModelScope.launch {
            try {
                val ronda = servicio.avisarEstado(datos.codigo, datos.jugador, rondaId, estado)
                if (conexion === datos && _uiState.value.ronda?.id == rondaId) aplicarRonda(datos, ronda)
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                // El resultado se puede enviar aunque falle este aviso.
            }
        }
    }

    private fun aplicarRonda(datos: Conexion, nueva: RondaSala?) {
        if (conexion !== datos || nueva == null) return
        val normalizada = nueva.copy(jugadores = nueva.jugadores.map { jugador ->
            if (jugador.estado == "finished" && jugador.solveCount == 0) {
                jugador.copy(solveCount = 1, averageMilliseconds = jugador.milisegundos,
                    lastMilliseconds = jugador.milisegundos, lastIsDnf = jugador.milisegundos == null)
            } else jugador
        })
        val anterior = _uiState.value.ronda
        if (anterior != null && normalizada.id != anterior.id && normalizada.numero <= anterior.numero) return
        if (anterior != null && normalizada.id != anterior.id) {
            tareaInspeccion?.cancel()
            tareaInspeccion = null
            val resultadoAnterior = pendiente
            val idJugador = hash(datos.jugador)
            val jugadorAnterior = anterior.jugadores.firstOrNull { it.id == idJugador }
            val jugadorNuevo = normalizada.jugadores.firstOrNull { it.id == idJugador }
            val resultadoActualizado = resultadoAnterior != null && normalizada.numero == anterior.numero + 1 &&
                jugadorAnterior != null && jugadorNuevo != null && jugadorNuevo.solveCount > jugadorAnterior.solveCount
            val avisoAvance = when {
                resultadoAnterior == null -> null
                !resultadoActualizado -> "La ronda cambió antes de confirmar tu tiempo."
                jugadorNuevo?.lastIsDnf == true && resultadoAnterior.milisegundos != null ->
                    "Tu tiempo pendiente se confirmó como DNF al cambiar la ronda."
                jugadorNuevo?.lastIsDnf == true && resultadoAnterior.milisegundos == null -> null
                jugadorNuevo?.lastMilliseconds != null && jugadorNuevo.lastMilliseconds == resultadoAnterior.milisegundos -> null
                else -> "La ronda cambió antes de confirmar tu tiempo."
            }
            tareaResultado?.cancel()
            tareaResultado = null
            pendiente = null
            avancePreparado = null
            rondaAConfirmar = null
            _uiState.update { it.copy(timerState = TimerState(), marcaInspeccion = null, marcaResolucion = null,
                resultadoLocal = null, resultadoPendiente = false, enviandoResultado = false, confirmarSiguienteRonda = false,
                inspeccionBloqueada = false,
                aviso = if (resultadoAnterior != null) avisoAvance else it.aviso) }
        }
        val fusionada = if (anterior?.id == normalizada.id) {
            val previos = anterior.jugadores.associateBy { it.id }
            val jugadores = normalizada.jugadores.map { jugador ->
                val previo = previos[jugador.id]
                if (previo == null) jugador else {
                    val base = if (ordenEstado(previo.estado) > ordenEstado(jugador.estado)) previo else jugador
                    if (previo.solveCount > base.solveCount) base.copy(solveCount = previo.solveCount,
                        averageMilliseconds = previo.averageMilliseconds, lastMilliseconds = previo.lastMilliseconds,
                        lastIsDnf = previo.lastIsDnf)
                    else if (previo.solveCount == base.solveCount) base.copy(
                        averageMilliseconds = base.averageMilliseconds ?: previo.averageMilliseconds,
                        lastMilliseconds = base.lastMilliseconds ?: previo.lastMilliseconds,
                        lastIsDnf = base.lastIsDnf || previo.lastIsDnf,
                    ) else base
                }
            }
            normalizada.copy(jugadores = jugadores + anterior.jugadores.filter { previo -> jugadores.none { it.id == previo.id } })
        } else normalizada
        val previos = anterior?.jugadores?.associateBy { it.id }.orEmpty()
        val ronda = fusionada.copy(
            lastScoredRound = listOfNotNull(anterior?.lastScoredRound, fusionada.lastScoredRound).maxOrNull(),
            jugadores = fusionada.jugadores.map { jugador ->
                val previo = previos[jugador.id]
                if (previo == null) jugador else {
                    val mismaCategoria = anterior?.categoria == fusionada.categoria
                    val base = when {
                        mismaCategoria && previo.solveCount > jugador.solveCount -> jugador.copy(
                            solveCount = previo.solveCount,
                            averageMilliseconds = previo.averageMilliseconds,
                            lastMilliseconds = previo.lastMilliseconds,
                            lastIsDnf = previo.lastIsDnf,
                        )
                        mismaCategoria && previo.solveCount == jugador.solveCount -> jugador.copy(
                            averageMilliseconds = jugador.averageMilliseconds ?: previo.averageMilliseconds,
                            lastMilliseconds = if (jugador.lastIsDnf) null else jugador.lastMilliseconds ?: previo.lastMilliseconds,
                            lastIsDnf = jugador.lastIsDnf || (jugador.lastMilliseconds == null && previo.lastIsDnf),
                        )
                        else -> jugador
                    }
                    val resultadosPrevios = previo.recentResults
                    val resultadosActuales = base.recentResults
                    val conservarPrevios = mismaCategoria &&
                        previo.solveCount >= jugador.solveCount &&
                        ((resultadosPrevios.firstOrNull()?.roundNumber ?: 0) > (resultadosActuales.firstOrNull()?.roundNumber ?: 0) ||
                            (resultadosPrevios.firstOrNull()?.roundNumber == resultadosActuales.firstOrNull()?.roundNumber &&
                                resultadosPrevios.size > resultadosActuales.size))
                    base.copy(
                        points = maxOf(previo.points, base.points),
                        lastWinRound = listOfNotNull(previo.lastWinRound, base.lastWinRound).maxOrNull(),
                        recentResults = if (conservarPrevios) resultadosPrevios else resultadosActuales,
                    )
                }
            },
        )
        val propio = ronda.jugadores.firstOrNull { it.id == hash(datos.jugador) }
        val resultado = pendiente
        if (resultado != null && ronda.id == resultado.rondaId && propio?.estado == "finished") {
            pendiente = null
            val diferente = propio.milisegundos != resultado.milisegundos
            val confirmado = if (diferente) Tiempo(
                tiempo = (propio.milisegundos ?: 0L) / 1000.0,
                scramble = ronda.scramble,
                fechaEpochMillis = currentEpochMillis(),
                categoria = ronda.categoria,
            ).conPenalizacion(if (propio.milisegundos == null) PenalizacionTiempo.DNF else PenalizacionTiempo.NINGUNA) else null
            _uiState.update { it.copy(resultadoPendiente = false,
                resultadoLocal = confirmado ?: it.resultadoLocal,
                aviso = if (diferente) "El servidor confirmó un resultado diferente." else null) }
        }
        _uiState.update { it.copy(ronda = ronda) }
        val detalle = _uiState.value.detalle
        if (detalle != null) {
            val jugador = ronda.jugadores.firstOrNull { it.id == detalle.jugador.id }
            if (jugador == null) {
                tareaHistorial?.cancel()
                revisionHistorial++
                historialRondaId = null
                _uiState.update { it.copy(detalle = it.detalle?.copy(cargando = false, completo = false,
                    aviso = "El jugador ya no participa en esta ronda.")) }
            } else if (historialRondaId != ronda.id || jugador.solveCount != detalle.jugador.solveCount ||
                detalle.categoria != (ronda.categoria ?: "3x3")) {
                abrirDetalle(jugador.id)
            } else {
                _uiState.update { it.copy(detalle = it.detalle?.copy(jugador = jugador)) }
            }
        }
    }

    private fun ordenEstado(estado: String): Int = when (estado) {
        "ready" -> 0
        "inspecting" -> 1
        "solving" -> 2
        "finished" -> 3
        else -> -1
    }

    private fun avisar(mensaje: String) { _uiState.update { it.copy(aviso = mensaje) } }

    override fun onCleared() {
        salir()
    }

    private fun tokenAleatorio(): String = ByteArray(32).also { SecureRandom().nextBytes(it) }.hex()
    private fun hash(token: String): String = MessageDigest.getInstance("SHA-256").digest(token.toByteArray(Charsets.UTF_8)).hex()
    private fun ByteArray.hex(): String = joinToString("") { "%02x".format(it.toInt() and 0xff) }
}
