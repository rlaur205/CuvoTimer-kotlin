package org.example.project.salas

import android.content.SharedPreferences
import java.text.DateFormat
import java.util.Date

import org.example.project.R
import org.example.project.platform.textoApp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.async
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.example.project.cuenta.CuentaSessionStore
import kotlin.math.nextUp
import kotlin.time.TimeMark
import kotlin.time.TimeSource
import org.example.project.domain.Generadores5x5Megaminx
import org.example.project.domain.ScrambleGenerator
import org.example.project.model.PenalizacionTiempo
import org.example.project.model.Tiempo
import org.example.project.model.TimerState
import org.example.project.platform.currentEpochMillis
import org.example.project.viewmodel.RelojCronometro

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

internal data class FirmaRecientesSala(
    val categoria: String,
    val solveCount: Int,
    val recientes: List<ResultadoRecienteSala>,
    val ultimo: Long?,
    val ultimoDnf: Boolean,
)

internal fun firmaRecientesSala(ronda: RondaSala, jugador: JugadorRondaSala) = FirmaRecientesSala(
    categoria = ronda.categoria ?: "3x3",
    solveCount = jugador.solveCount,
    recientes = jugador.recentResults,
    ultimo = jugador.lastMilliseconds,
    ultimoDnf = jugador.lastIsDnf,
)

internal data class RecientesRecuperadosSala(
    val firma: FirmaRecientesSala,
    val resultados: List<ResultadoRecienteSala>,
)

private fun validarPaginaHistorial(pagina: PaginaHistorialSala, cursor: Int?) {
    val siguiente = pagina.nextBefore
    if (pagina.version != 1 || siguiente != null &&
        (siguiente <= 0 || cursor != null && siguiente >= cursor)) throw SalaRespuestaInvalidaException()
}

internal data class SalasUiState(
    val configurada: Boolean,
    val ocupada: Boolean = false,
    val conexion: ConexionSala = ConexionSala.DESCONECTADA,
    val codigo: String? = null,
    val categoria: String? = null,
    val categoriaSolicitada: String? = null,
    val participantes: List<ParticipanteSala> = emptyList(),
    val esAnfitrion: Boolean = false,
    val gestionAnfitrion: Boolean = false,
    val cediendoAnfitrion: Boolean = false,
    val codigoParaVolver: String? = null,
    val ronda: RondaSala? = null,
    val rondaListaTrasEspectar: String? = null,
    val aviso: String? = null,
    val jugadorLocalId: String? = null,
    val timerState: TimerState = TimerState(),
    val marcaInspeccion: TimeMark? = null,
    val marcaResolucion: TimeMark? = null,
    val intentoInterrumpido: Boolean = false,
    val intentoRechazado: Boolean = false,
    val resultadoLocal: Tiempo? = null,
    val iniciandoRonda: Boolean = false,
    val resultadoPendiente: Boolean = false,
    val rondaResultadoPendiente: String? = null,
    val avisoResultado: String? = null,
    val presencia: Map<String, String> = emptyMap(),
    val aliasTags: Map<String, Int> = emptyMap(),
    val relevoPendiente: Boolean = false,
    val enviandoResultado: Boolean = false,
    val tocandoCronometro: Boolean = false,
    val inspeccionSiguiente: Boolean? = null,
    val inspeccionBloqueada: Boolean = false,
    val detalle: DetalleJugadorSala? = null,
    val recientesRecuperados: Map<String, RecientesRecuperadosSala> = emptyMap(),
) {
    val candidatosAnfitrion: List<ParticipanteSala>
        get() = if (gestionAnfitrion && esAnfitrion && conexion == ConexionSala.CONECTADA)
            participantes.filter { it.id != jugadorLocalId } else emptyList()

    fun nombreVisible(nombre: String, id: String): String = aliasTags[id]?.let { "#$it $nombre" } ?: nombre

    val esEspectador: Boolean
        get() = jugadorLocalId != null && ronda?.jugadores?.none { it.id == jugadorLocalId } == true

    val vistaCronometroActiva: Boolean get() = tocandoCronometro || timerState.enCurso

    val categoriaProvisional: String?
        get() = categoriaSolicitada.takeIf { esAnfitrion && categoria == null }

    val puedeIniciarRonda: Boolean
        get() = conexion == ConexionSala.CONECTADA && esAnfitrion && ronda == null &&
            !iniciandoRonda && (categoria != null || categoriaProvisional != null)
    private val tieneIntentoDisponible: Boolean
        get() = !iniciandoRonda && !intentoRechazado && !resultadoPendiente && resultadoLocal == null && ronda?.jugadores?.any {
            it.id == jugadorLocalId && (it.estado == "ready" || timerState.enCurso && it.estado != "finished")
        } == true
    val puedeResolver: Boolean
        get() = tieneIntentoDisponible && (conexion == ConexionSala.CONECTADA || timerState.enCurso)
    val esperaConexionParaIniciar: Boolean
        get() = tieneIntentoDisponible && conexion != ConexionSala.CONECTADA && !timerState.enCurso

    val puedeIniciarSiguienteRonda: Boolean
        get() = conexion == ConexionSala.CONECTADA && esAnfitrion && ronda?.jugadores?.isNotEmpty() == true &&
            !vistaCronometroActiva && !iniciandoRonda && !resultadoPendiente && !enviandoResultado
}

internal class SalasViewModel(
    private val api: SalasApi?,
    private val reloj: TimeSource = RelojCronometro,
    private val dispatcherScramble: CoroutineDispatcher = Dispatchers.Default,
    private val generarScramble: suspend (String) -> String = ScrambleGenerator::generar,
    private val almacenSala: CuentaSessionStore? = null,
    private val almacenResultados: CuentaSessionStore? = null,
    private val intentos: SharedPreferences? = null,
) : ViewModel() {
    @Serializable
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
    private var fueraDePrimerPlanoDesde: TimeMark? = null
    private var tareaHistorial: Job? = null
    private val tareasRecientes = mutableMapOf<String, Pair<FirmaRecientesSala, Job>>()
    private var revisionHistorial = 0L
    private var cursorHistorial: Int? = null
    private var historialRondaId: String? = null
    @Serializable
    private data class ResultadoPendiente(
        val rondaId: String,
        val milisegundos: Long?,
        val motivoDnf: String? = null,
        val intentoId: String? = null,
        val penalizacionInspeccionMasDos: Boolean = false,
    )
    private var intentoId: String? = null
    private companion object {
        val bloqueoResultados = Mutex()
    }
    private var latido: Job? = null

    @Serializable
    private data class ResultadoGuardado(val conexion: Conexion, val resultado: ResultadoPendiente)

    private suspend fun resultadosGuardados(): Map<String, ResultadoGuardado> =
        almacenResultados?.leer()?.let { Json.decodeFromString(it) } ?: emptyMap()

    private suspend fun guardarResultado(datos: Conexion, resultado: ResultadoPendiente) = bloqueoResultados.withLock {
        val almacen = almacenResultados ?: return@withLock
        val anteriores = resultadosGuardados()
        val registro = ResultadoGuardado(datos, resultado)
        if (anteriores[datos.codigo] != registro) {
            almacen.guardar(Json.encodeToString(anteriores + (datos.codigo to registro)))
        }
    }

    private fun borrarResultado(datos: Conexion, resultado: ResultadoPendiente) {
        val almacen = almacenResultados ?: return
        viewModelScope.launch {
            try {
                bloqueoResultados.withLock {
                    val anteriores = resultadosGuardados()
                    val guardado = anteriores[datos.codigo]
                    if (guardado?.conexion?.jugador == datos.jugador && guardado.resultado == resultado) {
                        almacen.guardar(Json.encodeToString(anteriores - datos.codigo))
                    }
                }
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                if (conexion === datos) _uiState.update {
                    it.copy(avisoResultado = textoApp(R.string.salas_error_registro, "No se pudo actualizar el registro local."))
                }
            }
        }
    }

    private suspend fun buscarResultado(codigo: String): ResultadoGuardado? = bloqueoResultados.withLock {
        resultadosGuardados()[codigo]
    }
    private var pendiente: ResultadoPendiente? = null
    private data class AvancePreparado(val rondaId: String, val categoria: String, val inspeccion: Boolean, val scramble: String)
    private var avancePreparado: AvancePreparado? = null
    private var revision = 0L
    private var yaConectado = false
    private var reintentos = 0
    private var reintentoConexion: Job? = null
    private var enPrimerPlano = true
    private var reenviarTrasEnvio = false

    @Serializable
    private data class SalaGuardada(
        val datos: Conexion,
        val ofrecerVolver: Boolean,
        val membresias: Map<String, Conexion> = emptyMap(),
    )

    private val bloqueoSalaGuardada = Mutex()
    private var guardada: SalaGuardada? = null
    private var leida = false

    init {
        if (almacenSala != null) viewModelScope.launch { cargarSalaGuardada() }
    }

    private suspend fun cargarSalaGuardada(): SalaGuardada? = bloqueoSalaGuardada.withLock {
        if (!leida) {
            guardada = try {
                almacenSala?.leer()?.let { Json.decodeFromString<SalaGuardada>(it) }
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                null
            }
            leida = true
            _uiState.update { it.copy(codigoParaVolver = guardada?.takeIf { sala -> sala.ofrecerVolver }?.datos?.codigo) }
        }
        guardada
    }

    private suspend fun guardarSala(datos: Conexion, ofrecerVolver: Boolean) = bloqueoSalaGuardada.withLock {
        val anteriores = guardada?.membresias.orEmpty()
        val anterior = guardada?.datos?.takeUnless { it.codigo == datos.codigo }
        val membresias = if (anterior == null) anteriores else anteriores + (anterior.codigo to anterior)
        val registro = SalaGuardada(datos, ofrecerVolver, membresias - datos.codigo)
        almacenSala?.guardar(Json.encodeToString(registro))
        guardada = registro
        leida = true
        _uiState.update { it.copy(codigoParaVolver = datos.codigo.takeIf { ofrecerVolver }) }
    }

    fun volverSalaGuardada() {
        if (api == null || _uiState.value.ocupada || conexion != null) return
        val datos = guardada?.datos ?: return
        conexion = datos
        conectar(++revision, false)
    }

    fun cederAnfitrion(id: String) {
        val servicio = api as? GestionAnfitrionSala ?: return
        val datos = conexion ?: return
        if (_uiState.value.cediendoAnfitrion || _uiState.value.candidatosAnfitrion.none { it.id == id }) return
        _uiState.update { it.copy(cediendoAnfitrion = true, aviso = null) }
        viewModelScope.launch {
            try {
                servicio.cederAnfitrion(datos.codigo, datos.jugador, id)
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                if (conexion === datos) avisar(textoApp(R.string.salas_error_ceder, "No se pudo ceder el rol de anfitrión."))
            } finally {
                if (conexion === datos) _uiState.update { it.copy(cediendoAnfitrion = false) }
            }
        }
    }

    fun crearSala(nombre: String, categoria: String) {
        val servicio = api ?: return
        if (_uiState.value.ocupada || conexion != null) return
        val limpio = validarNombre(nombre) ?: return
        if (categoria.isBlank()) {
            avisar(textoApp(R.string.competir_32e12464e0, "Elige una categoría."))
            return
        }
        val actual = ++revision
        _uiState.update { it.copy(ocupada = true, aviso = null) }
        tarea = viewModelScope.launch {
            try {
                val sala = servicio.crear(categoria)
                if (actual != revision) return@launch
                val datos = Conexion(sala.code, limpio, tokenAleatorio(), sala.hostToken, categoria)
                guardarSala(datos, true)
                if (actual != revision) return@launch
                conexion = datos
                conectar(actual, false)
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                if (actual == revision) _uiState.update { it.copy(ocupada = false, aviso = textoApp(R.string.competir_9c4c45092a, "No se pudo crear la sala. Inténtalo de nuevo.")) }
            }
        }
    }

    fun unirse(codigo: String, nombre: String) {
        val servicio = api ?: return
        if (_uiState.value.ocupada || conexion != null) return
        val limpio = validarNombre(nombre) ?: return
        val codigoLimpio = codigo.trim().let {
            if (it.length == 36) it.lowercase(Locale.ROOT) else it.uppercase(Locale.ROOT)
        }
        if (!codigoSalaValido(codigoLimpio)) {
            avisar(textoApp(R.string.competir_71e272fd6c, "Introduce un código de sala válido."))
            return
        }
        val actual = ++revision
        _uiState.update { it.copy(ocupada = true, aviso = null) }
        tarea = viewModelScope.launch {
            try {
                val registros = cargarSalaGuardada()
                val previa = registros?.datos?.takeIf { it.codigo.equals(codigoLimpio, ignoreCase = true) }
                    ?: registros?.membresias?.get(codigoLimpio)
                    ?: buscarResultado(codigoLimpio)?.conexion
                if (actual != revision) return@launch
                val codigoConfirmado = servicio.comprobar(codigoLimpio, previa?.jugador, previa?.anfitrion)
                if (actual != revision) return@launch
                val datos = previa?.copy(nombre = limpio) ?: Conexion(codigoConfirmado, limpio, tokenAleatorio(), null, null)
                guardarSala(datos, true)
                if (actual != revision) return@launch
                conexion = datos
                conectar(actual, false)
            } catch (error: CancellationException) {
                throw error
            } catch (error: SalasApiException) {
                if (actual != revision) return@launch
                if (error.status == 410) {
                    val caducada = guardada?.datos?.takeIf { it.codigo.equals(codigoLimpio, ignoreCase = true) }
                    if (caducada != null) {
                        try {
                            guardarSala(caducada, false)
                        } catch (error: CancellationException) {
                            throw error
                        } catch (_: Exception) {
                            guardada = guardada?.copy(ofrecerVolver = false)
                        }
                    }
                }
                if (actual == revision) _uiState.update { estado ->
                    estado.copy(ocupada = false, aviso = avisoAcceso(error), codigoParaVolver = estado.codigoParaVolver
                        ?.takeUnless { error.status == 410 && it.equals(codigoLimpio, ignoreCase = true) })
                }
            } catch (_: Exception) {
                if (actual == revision) _uiState.update { it.copy(ocupada = false, aviso = textoApp(R.string.competir_53af8a9d1b, "No se pudo abrir la sala. Inténtalo de nuevo.")) }
            }
        }
    }

    private fun avisoAcceso(error: SalasApiException): String = when (error.status) {
        410 -> textoApp(R.string.salas_caducada, "Sala caducada. Crea una sala o introduce otro código.")
        423 -> {
            val limite = error.expiresAt?.let { DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(it)) }
            if (limite == null) textoApp(R.string.salas_en_pausa, "Sala en pausa. Solo puede reabrirla un participante anterior.")
            else textoApp(R.string.salas_en_pausa_hasta, "Sala en pausa. Un participante anterior puede reabrirla hasta el %1\$s", limite)
        }
        404 -> textoApp(R.string.competir_0b5f4ba414, "No se encontró la sala.")
        else -> textoApp(R.string.competir_53af8a9d1b, "No se pudo abrir la sala. Inténtalo de nuevo.")
    }

    fun reintentar() {
        val estado = _uiState.value
        if (conexion == null || estado.ocupada || estado.conexion == ConexionSala.CONECTADA) return
        reintentoConexion?.cancel()
        reintentoConexion = null
        conectar(++revision, yaConectado)
    }

    fun conexionRecuperada() {
        viewModelScope.launch {
            if (enPrimerPlano && yaConectado) reintentar()
        }
    }

    fun salir() {
        val anterior = conexion
        revision++
        tarea?.cancel()
        tarea = null
        reintentoConexion?.cancel()
        reintentoConexion = null
        reenviarTrasEnvio = false
        tareaRonda?.cancel()
        tareaRonda = null
        tareaResultado?.cancel()
        tareaResultado = null
        tareaInspeccion?.cancel()
        tareaInspeccion = null
        tareaHistorial?.cancel()
        tareaHistorial = null
        detenerCargaRecientes()
        revisionHistorial++
        cursorHistorial = null
        historialRondaId = null
        pendiente = null
        intentoId = null
        avancePreparado = null
        esperaInstantanea?.cancel()
        esperaInstantanea = null
        latido?.cancel()
        latido = null
        socket?.abandonar()
        socket = null
        conexion = null
        yaConectado = false
        reintentos = 0
        _uiState.value = SalasUiState(configurada = api != null,
            codigoParaVolver = _uiState.value.codigoParaVolver.takeUnless { it == anterior?.codigo })
        if (anterior != null) viewModelScope.launch {
            try {
                guardarSala(anterior, false)
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                avisar(textoApp(R.string.salas_error_guardar, "No se pudo guardar el acceso a la sala."))
            }
        }
    }

    private fun conectar(actual: Long, reconectando: Boolean) {
        val servicio = api ?: return
        val datos = conexion ?: return
        detenerCargaRecientes()
        esperaInstantanea?.cancel()
        latido?.cancel()
        latido = null
        socket?.cerrar()
        _uiState.update {
            it.copy(ocupada = true, codigo = datos.codigo, categoriaSolicitada = datos.categoriaSolicitada, participantes = emptyList(), esAnfitrion = false,
                conexion = if (reconectando) ConexionSala.RECONECTANDO else ConexionSala.CONECTANDO, aviso = null)
        }
        val idJugador = hash(datos.jugador)
        val recuperacion = almacenResultados?.takeIf { pendiente == null }?.let {
            viewModelScope.async {
                try {
                    buscarResultado(datos.codigo)?.takeIf { guardado -> guardado.conexion.jugador == datos.jugador }?.resultado
                } catch (error: CancellationException) {
                    throw error
                } catch (_: Exception) {
                    if (actual == revision) _uiState.update {
                        it.copy(avisoResultado = textoApp(R.string.salas_error_lectura, "No se pudo leer el tiempo pendiente guardado."))
                    }
                    null
                }
            }
        }
        var restaurado = false
        socket = servicio.conectar(datos.codigo, datos.nombre, datos.jugador, datos.anfitrion, object : SalasSocketListener {
            override fun estado(estado: EstadoSalaRemoto) {
                viewModelScope.launch {
                    if (actual != revision) return@launch
                    esperaInstantanea?.cancel()
                    esperaInstantanea = null
                    if (!restaurado) {
                        val guardado = recuperacion?.await()
                        if (actual != revision) return@launch
                        if (!restaurado && pendiente == null && guardado != null) {
                            pendiente = guardado
                            _uiState.update { it.copy(resultadoPendiente = true, rondaResultadoPendiente = guardado.rondaId) }
                        }
                        restaurado = true
                    }
                    val seReconecto = _uiState.value.conexion != ConexionSala.CONECTADA
                    if (estado.presence != null && latido == null) {
                        latido = viewModelScope.launch {
                            while (actual == revision) {
                                socket?.latido()
                                delay(15_000)
                            }
                        }
                    }
                    yaConectado = true
                    reintentos = 0
                    val categoria = estado.round?.categoria ?: estado.category ?: _uiState.value.categoria
                    val aviso = if (categoria != null && datos.categoriaSolicitada != null && datos.categoriaSolicitada != categoria)
                        textoApp(R.string.competir_categoria_diferente, "La categoría de la sala es %1\$s, distinta de la seleccionada.", categoria)
                    else null
                    val propio = estado.participants.firstOrNull { it.id == idJugador }
                    val gestionAnfitrion = estado.managedHost && servicio is GestionAnfitrionSala
                    val anfitrion = propio?.esAnfitrion == true && (gestionAnfitrion || datos.anfitrion != null)
                    _uiState.update { it.copy(ocupada = false, conexion = ConexionSala.CONECTADA, categoria = categoria,
                        participantes = estado.participants, esAnfitrion = anfitrion, gestionAnfitrion = gestionAnfitrion,
                        inspeccionSiguiente = it.inspeccionSiguiente.takeIf { _ -> anfitrion && it.esAnfitrion },
                        jugadorLocalId = idJugador, aviso = aviso, presencia = estado.presence.orEmpty(),
                        aliasTags = it.aliasTags + estado.aliasTags, relevoPendiente = estado.hostReconnecting) }
                    val rondaAnterior = _uiState.value.ronda?.id
                    aplicarRonda(datos, estado.round)
                    if ((seReconecto || rondaAnterior != _uiState.value.ronda?.id) && pendiente != null) {
                        if (_uiState.value.enviandoResultado) reenviarTrasEnvio = true
                        else reintentarResultado()
                    } else if (seReconecto && pendiente == null) {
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

            override fun accesoRechazado(error: SalasApiException) {
                viewModelScope.launch {
                    if (actual != revision) return@launch
                    salir()
                    avisar(avisoAcceso(error))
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
        detenerCargaRecientes()
        val siguienteRevision = ++revision
        esperaInstantanea?.cancel()
        esperaInstantanea = null
        latido?.cancel()
        latido = null
        socket?.cerrar()
        socket = null
        val esperaBreve = yaConectado && reintentos < 3 && enPrimerPlano
        _uiState.update {
            it.copy(ocupada = false, conexion = if (esperaBreve) ConexionSala.RECONECTANDO else ConexionSala.DESCONECTADA,
                participantes = emptyList(), esAnfitrion = false,
                aviso = if (esperaBreve) null else textoApp(R.string.competir_7c88bc7a0c, "Se perdió la conexión. Puedes volver a intentarlo."))
        }
        if (yaConectado && enPrimerPlano) programarReconexion(siguienteRevision)
    }

    private fun programarReconexion(actual: Long) {
        val demoras = listOf(1L, 2L, 4L, 8L, 16L, 30L)
        val demora = demoras[reintentos]
        reintentos = (reintentos + 1).coerceAtMost(demoras.lastIndex)
        reintentoConexion?.cancel()
        reintentoConexion = viewModelScope.launch {
            delay(demora * 1000L)
            if (actual != revision || !enPrimerPlano) return@launch
            reintentoConexion = null
            conectar(actual, true)
        }
    }

    private fun validarNombre(nombre: String): String? {
        val limpio = nombre.trim()
        if (limpio.isEmpty() || limpio.codePointCount(0, limpio.length) > 30 || limpio.any { it <= '\u001f' || it == '\u007f' }) {
            avisar(textoApp(R.string.competir_006418c500, "Introduce un nombre válido de hasta 30 caracteres."))
            return null
        }
        return limpio
    }

    fun iniciarRonda() {
        val servicio = api ?: return
        val datos = conexion ?: return
        val estado = _uiState.value
        val categoria = estado.categoria ?: estado.categoriaProvisional ?: return
        val gestion = (servicio as? GestionAnfitrionSala).takeIf { estado.gestionAnfitrion }
        if (gestion == null && datos.anfitrion == null) return
        if (!estado.puedeIniciarRonda) return
        _uiState.update { it.copy(iniciandoRonda = true, aviso = null) }
        tareaRonda = viewModelScope.launch {
            try {
                val scramble = withContext(dispatcherScramble) {
                    generarScramble(categoria)
                }
                if (conexion !== datos || _uiState.value.ronda != null || _uiState.value.conexion != ConexionSala.CONECTADA) return@launch
                val ronda = gestion?.iniciarRondaComoJugador(datos.codigo, datos.jugador, categoria, scramble)
                    ?: servicio.iniciarRonda(datos.codigo, requireNotNull(datos.anfitrion), categoria, scramble)
                if (conexion === datos) aplicarRonda(datos, ronda)
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                if (conexion === datos && _uiState.value.ronda == null) avisar(textoApp(R.string.competir_d3f9c69218, "No se pudo iniciar la ronda. Inténtalo de nuevo."))
            } finally {
                if (conexion === datos) _uiState.update { it.copy(iniciandoRonda = false) }
            }
        }
    }

    fun solicitarSiguienteRonda(rondaId: String, cierreConfirmado: Boolean = false) {
        val estado = _uiState.value
        val ronda = estado.ronda?.takeIf { it.id == rondaId } ?: return
        val hayPendientes = ronda.jugadores.any { it.estado != "finished" }
        if (!estado.puedeIniciarSiguienteRonda || (hayPendientes && !cierreConfirmado)) return
        avanzarRonda(ronda.id, forzar = hayPendientes)
    }

    fun actualizarContactoCronometro(rondaId: String, activo: Boolean) {
        _uiState.update { estado ->
            if (estado.ronda?.id == rondaId && (!activo || estado.puedeResolver)) {
                estado.copy(tocandoCronometro = activo)
            } else estado
        }
    }

    fun configurarInspeccionSiguiente(activa: Boolean) {
        val estado = _uiState.value
        if (!estado.esAnfitrion || estado.ronda == null || estado.iniciandoRonda || estado.inspeccionBloqueada) return
        _uiState.update { it.copy(inspeccionSiguiente = activa) }
    }

    private fun avanzarRonda(rondaId: String, forzar: Boolean) {
        val servicio = api ?: return
        val datos = conexion ?: return
        val estado = _uiState.value
        val ronda = estado.ronda?.takeIf { it.id == rondaId } ?: return
        val gestion = (servicio as? GestionAnfitrionSala).takeIf { estado.gestionAnfitrion }
        if (gestion == null && datos.anfitrion == null) return
        if (!estado.puedeIniciarSiguienteRonda) return
        val categoria = estado.categoria ?: ronda.categoria ?: "3x3"
        val inspeccion = estado.inspeccionSiguiente ?: ronda.inspeccion
        _uiState.update { it.copy(iniciandoRonda = true, aviso = null) }
        tareaRonda = viewModelScope.launch {
            try {
                val preparado = avancePreparado?.takeIf { it.rondaId == rondaId } ?: run {
                    val scramble = withContext(dispatcherScramble) {
                        generarScramble(categoria)
                    }
                    AvancePreparado(rondaId, categoria, inspeccion, scramble)
                }
                if (conexion !== datos || _uiState.value.ronda?.id != rondaId ||
                    _uiState.value.conexion != ConexionSala.CONECTADA || _uiState.value.resultadoPendiente ||
                    _uiState.value.enviandoResultado || _uiState.value.vistaCronometroActiva) return@launch
                avancePreparado = preparado
                _uiState.update { it.copy(inspeccionBloqueada = true) }
                val siguiente = gestion?.siguienteRondaComoJugador(datos.codigo, datos.jugador, preparado.categoria,
                    preparado.scramble, preparado.inspeccion, preparado.rondaId, forzar)
                    ?: servicio.siguienteRonda(datos.codigo, requireNotNull(datos.anfitrion), preparado.categoria, preparado.scramble,
                        preparado.inspeccion, preparado.rondaId, forzar)
                if (conexion === datos) {
                    aplicarRonda(datos, siguiente)
                    if (siguiente.id == rondaId && _uiState.value.ronda?.id == rondaId) {
                        avisar(textoApp(R.string.competir_17c93d25c9, "El servidor no confirmó la siguiente ronda. Inténtalo de nuevo."))
                    }
                }
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                if (conexion === datos && _uiState.value.ronda?.id == rondaId) {
                    avisar(textoApp(R.string.competir_eec3919c85, "No se pudo iniciar la siguiente ronda. Inténtalo de nuevo."))
                }
            } finally {
                if (conexion === datos) _uiState.update { it.copy(iniciandoRonda = false) }
            }
        }
    }

    fun iniciarInspeccion() {
        val estado = _uiState.value
        if (!estado.puedeResolver || estado.timerState.enCurso || estado.ronda?.inspeccion != true ||
            fueraDePrimerPlanoDesde != null) return
        val inicio = reloj.markNow()
        if (!guardarIntento()) return
        _uiState.update { it.copy(timerState = TimerState(enInspeccion = true), marcaInspeccion = inicio) }
        tareaInspeccion?.cancel()
        tareaInspeccion = viewModelScope.launch {
            while (_uiState.value.timerState.enInspeccion) {
                val elapsed = _uiState.value.marcaInspeccion?.elapsedNow()?.inWholeMilliseconds ?: return@launch
                if (elapsed >= 17_000L) {
                    if (fueraDePrimerPlanoDesde == null) registrarDnfPorInspeccion()
                    return@launch
                }
                delay((17_000L - elapsed).coerceAtLeast(1L))
            }
        }
        enviarEstado("inspecting")
    }

    fun iniciarCronometro(penalizacion: PenalizacionTiempo = PenalizacionTiempo.NINGUNA) {
        val estado = _uiState.value
        if (!estado.puedeResolver || estado.timerState.estaCorriendo || fueraDePrimerPlanoDesde != null || penalizacion == PenalizacionTiempo.DNF ||
            (estado.ronda?.inspeccion == true && !estado.timerState.enInspeccion)) return
        val inspeccionMs = estado.marcaInspeccion?.elapsedNow()?.inWholeMilliseconds
        if (inspeccionMs != null && inspeccionMs >= 17_000L) {
            registrarDnfPorInspeccion()
            return
        }
        val aplicada = if (inspeccionMs != null) {
            if (inspeccionMs >= 15_000L) PenalizacionTiempo.MAS_DOS else PenalizacionTiempo.NINGUNA
        } else penalizacion
        val inicio = reloj.markNow()
        if (inspeccionMs == null && !guardarIntento()) return
        tareaInspeccion?.cancel()
        tareaInspeccion = null
        _uiState.update { it.copy(timerState = TimerState(estaCorriendo = true, penalizacionInspeccion = aplicada),
            marcaInspeccion = null, marcaResolucion = inicio) }
        enviarEstado("solving")
    }

    fun registrarDnfPorInspeccion() {
        if (!_uiState.value.timerState.enInspeccion) return
        registrarResultado(0.0, PenalizacionTiempo.DNF, "inspection_timeout")
    }

    private fun guardarIntento(): Boolean {
        val estado = _uiState.value
        val rondaId = estado.ronda?.id ?: return false
        val jugadorId = estado.jugadorLocalId ?: return false
        if (intentoId != null) return false
        val nuevo = UUID.randomUUID().toString()
        if (intentos?.edit()?.putString("intento", "$jugadorId|$rondaId|$nuevo")?.commit() != false) {
            intentoId = nuevo
            return true
        }
        _uiState.update {
            it.copy(avisoResultado = textoApp(R.string.salas_error_guardar_intento, "No se pudo guardar el intento. Vuelve a tocar para reintentar."))
        }
        return false
    }

    fun actualizarPrimerPlano(activo: Boolean) {
        val volvio = activo && !enPrimerPlano
        enPrimerPlano = activo
        if (!activo) {
            reintentoConexion?.cancel()
            reintentoConexion = null
            if (fueraDePrimerPlanoDesde == null) fueraDePrimerPlanoDesde = reloj.markNow()
            _uiState.update { it.copy(tocandoCronometro = false) }
            return
        }
        if (volvio && yaConectado) reintentar()
        val salida = fueraDePrimerPlanoDesde ?: return
        fueraDePrimerPlanoDesde = null
        val estado = _uiState.value
        if (!estado.timerState.enCurso) return
        if (salida.elapsedNow().inWholeMilliseconds >= 5_000L) {
            interrumpirIntento()
        } else if ((estado.marcaInspeccion?.elapsedNow()?.inWholeMilliseconds ?: 0L) >= 17_000L) {
            registrarDnfPorInspeccion()
        }
    }

    private fun interrumpirIntento() {
        _uiState.update { it.copy(intentoInterrumpido = true, tocandoCronometro = false) }
        registrarResultado(0.0, PenalizacionTiempo.DNF, "interrupted")
    }

    fun detenerYRegistrarTiempo() {
        val marca = _uiState.value.marcaResolucion ?: return
        detenerYRegistrarTiempo(marca.elapsedNow().inWholeNanoseconds / 1_000_000_000.0)
    }

    internal fun detenerYRegistrarTiempo(segundos: Double) {
        val estado = _uiState.value
        if (!estado.timerState.estaCorriendo || fueraDePrimerPlanoDesde != null) return
        val medido = estado.marcaResolucion?.elapsedNow()?.inWholeNanoseconds?.div(1_000_000_000.0) ?: segundos
        if (!medido.isFinite() || medido < 0.01) return
        registrarResultado(medido, estado.timerState.penalizacionInspeccion)
    }

    private fun registrarResultado(segundos: Double, penalizacion: PenalizacionTiempo, motivoDnf: String? = null) {
        val estado = _uiState.value
        val ronda = estado.ronda ?: return
        if (pendiente != null || estado.intentoRechazado || estado.resultadoLocal != null) return
        tareaInspeccion?.cancel()
        tareaInspeccion = null
        val tiempo = Tiempo(tiempo = segundos, scramble = ronda.scramble, fechaEpochMillis = currentEpochMillis(), categoria = ronda.categoria)
            .conPenalizacion(penalizacion)
        pendiente = ResultadoPendiente(ronda.id, tiempo.segundosValidos?.let { (it * 1000.0).nextUp().toLong() },
            motivoDnf, intentoId, penalizacionInspeccionMasDos = penalizacion == PenalizacionTiempo.MAS_DOS)
        _uiState.update { it.copy(timerState = TimerState(tiempoTranscurrido = segundos), marcaInspeccion = null,
            marcaResolucion = null, resultadoLocal = tiempo, resultadoPendiente = true, rondaResultadoPendiente = ronda.id,
            avisoResultado = null) }
        reintentarResultado()
    }

    fun reintentarResultado() {
        val servicio = api ?: return
        val datos = conexion ?: return
        val resultado = pendiente ?: return
        if (_uiState.value.enviandoResultado || _uiState.value.ronda == null) return
        _uiState.update { it.copy(enviandoResultado = true, aviso = null, avisoResultado = null) }
        tareaResultado = viewModelScope.launch(start = CoroutineStart.UNDISPATCHED) {
            try {
                withContext(NonCancellable) { guardarResultado(datos, resultado) }
                coroutineContext.ensureActive()
                if (conexion !== datos || pendiente !== resultado) return@launch
                val ronda = servicio.enviarResultado(datos.codigo, datos.jugador, resultado.rondaId, resultado.milisegundos,
                    resultado.motivoDnf, resultado.intentoId, resultado.penalizacionInspeccionMasDos)
                if (conexion !== datos || pendiente !== resultado) return@launch
                if (ronda.id != resultado.rondaId) {
                    finalizarPendiente(datos, resultado)
                } else if (_uiState.value.ronda?.id == resultado.rondaId) {
                    aplicarRonda(datos, ronda)
                } else {
                    val jugador = ronda.jugadores.firstOrNull { it.id == hash(datos.jugador) && it.estado == "finished" }
                    if (jugador != null) finalizarPendiente(datos, resultado, if (jugador.milisegundos != resultado.milisegundos)
                        textoApp(R.string.competir_666a4fe610, "El servidor confirmó un resultado diferente.") else null)
                }
                if (pendiente === resultado) avisoPendiente(textoApp(R.string.competir_988a37c28f, "No se confirmó tu tiempo. Puedes reintentarlo."))
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                if (conexion === datos && pendiente === resultado) {
                    when ((error as? SalasApiException)?.code) {
                        "round_closed" -> finalizarPendiente(datos, resultado,
                            textoApp(R.string.salas_ronda_cerrada, "La ronda se cerró antes de recibir tu tiempo."))
                        "attempt_conflict", "attempt_required" -> {
                            finalizarPendiente(datos, resultado)
                            rechazarIntento(resultado.rondaId)
                        }
                        else -> avisoPendiente(textoApp(R.string.competir_22f7735582, "No se pudo enviar tu tiempo. Puedes reintentarlo."))
                    }
                }
            } finally {
                if (conexion === datos && (pendiente === resultado || pendiente == null)) {
                    _uiState.update { it.copy(enviandoResultado = false) }
                    val repetir = reenviarTrasEnvio
                    reenviarTrasEnvio = false
                    if (repetir && pendiente === resultado && _uiState.value.conexion == ConexionSala.CONECTADA) {
                        reintentarResultado()
                    }
                }
            }
        }
    }

    private fun avisoPendiente(mensaje: String) {
        _uiState.update { it.copy(avisoResultado = mensaje, aviso = mensaje) }
    }

    private fun finalizarPendiente(datos: Conexion, resultado: ResultadoPendiente, aviso: String? = null) {
        if (pendiente !== resultado) return
        pendiente = null
        reenviarTrasEnvio = false
        borrarResultado(datos, resultado)
        _uiState.update { it.copy(resultadoPendiente = false, rondaResultadoPendiente = null,
            enviandoResultado = false, avisoResultado = aviso, aviso = aviso) }
    }

    fun abrirDetalle(jugadorId: String) {
        val ronda = _uiState.value.ronda ?: return
        val jugador = ronda.clasificacion.firstOrNull { it.id == jugadorId } ?: return
        tareaHistorial?.cancel()
        revisionHistorial++
        cursorHistorial = null
        historialRondaId = ronda.id
        _uiState.update { it.copy(detalle = DetalleJugadorSala(jugador = jugador, categoria = ronda.categoria ?: "3x3")) }
        reintentarHistorial()
    }

    fun cargarRecientes(jugadorId: String) {
        val servicio = api ?: return
        val datos = conexion ?: return
        val state = _uiState.value
        if (state.conexion != ConexionSala.CONECTADA) return
        val ronda = state.ronda ?: return
        val jugador = ronda.clasificacion.firstOrNull { it.id == jugadorId } ?: return
        val firma = firmaRecientesSala(ronda, jugador)
        val objetivo = minOf(5, jugador.solveCount)
        val snapshot = jugador.recentResults.filter { (it.category ?: "3x3") == firma.categoria }
        if (objetivo <= snapshot.distinctBy { it.roundNumber }.size) return
        if (state.recientesRecuperados[jugadorId]?.firma == firma) return
        val existente = tareasRecientes[jugadorId]
        if (existente?.first == firma && existente.second.isActive) return
        existente?.second?.cancel()
        val revisionConexion = revision
        val tarea = viewModelScope.launch(start = kotlinx.coroutines.CoroutineStart.LAZY) {
            try {
                val resultados = snapshot.associateBy { it.roundNumber }.toMutableMap()
                var cursor: Int? = null
                do {
                    val pagina = servicio.historial(datos.codigo, datos.jugador, jugadorId, cursor)
                    coroutineContext.ensureActive()
                    val actual = _uiState.value.ronda
                    val jugadorActual = actual?.clasificacion?.firstOrNull { it.id == jugadorId }
                    if (conexion !== datos || revision != revisionConexion || actual == null || jugadorActual == null ||
                        firmaRecientesSala(actual, jugadorActual) != firma) return@launch
                    validarPaginaHistorial(pagina, cursor)
                    pagina.resultados.filter { (it.categoria ?: "3x3") == firma.categoria }.forEach {
                        resultados.putIfAbsent(it.numeroRonda, ResultadoRecienteSala(
                            it.numeroRonda, it.milisegundos, it.categoria, it.penalizacionInspeccionMasDos))
                    }
                    cursor = pagina.nextBefore
                } while (resultados.size < objetivo && cursor != null)
                val recientes = resultados.values.sortedByDescending { it.roundNumber }.take(5)
                _uiState.update { stateActual ->
                    stateActual.copy(recientesRecuperados = stateActual.recientesRecuperados +
                        (jugadorId to RecientesRecuperadosSala(firma, recientes)))
                }
            } catch (cancelada: CancellationException) {
                throw cancelada
            } catch (_: Exception) {
                // La tabla conserva los resultados del snapshot y puede reintentar al volver a abrirse.
            } finally {
                if (tareasRecientes[jugadorId]?.second === coroutineContext[Job]) tareasRecientes.remove(jugadorId)
            }
        }
        tareasRecientes[jugadorId] = firma to tarea
        tarea.start()
    }

    fun detenerCargaRecientes() {
        val tareas = tareasRecientes.values.map { it.second }
        tareasRecientes.clear()
        tareas.forEach { it.cancel() }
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
                    validarPaginaHistorial(pagina, cursorAnterior)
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
                    _uiState.update { it.copy(detalle = it.detalle?.copy(aviso = textoApp(R.string.competir_0fc1f4647d, "No se pudo cargar el historial. Inténtalo de nuevo."))) }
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
        val intento = intentoId ?: return
        viewModelScope.launch {
            try {
                val ronda = servicio.avisarEstado(datos.codigo, datos.jugador, rondaId, estado, intento)
                if (conexion === datos && _uiState.value.ronda?.id == rondaId) aplicarRonda(datos, ronda)
            } catch (error: CancellationException) {
                throw error
            } catch (error: SalasApiException) {
                if (error.code == "attempt_conflict" && conexion === datos && intentoId == intento) rechazarIntento(rondaId)
            } catch (_: Exception) {
                // El resultado se puede enviar aunque falle este aviso.
            }
        }
    }

    private fun rechazarIntento(rondaId: String) {
        if (_uiState.value.ronda?.id != rondaId) return
        tareaInspeccion?.cancel()
        tareaInspeccion = null
        intentoId = null
        _uiState.update { it.copy(timerState = TimerState(), marcaInspeccion = null, marcaResolucion = null,
            intentoRechazado = true, intentoInterrumpido = true, tocandoCronometro = false, resultadoLocal = null) }
    }

    private fun aplicarRonda(datos: Conexion, nueva: RondaSala?) {
        if (conexion !== datos || nueva == null) return
        val mezcla = if (nueva.categoria == "Megaminx") Generadores5x5Megaminx.filasMegaminx(nueva.scramble)
            else nueva.scramble
        val normalizada = nueva.copy(scramble = mezcla, jugadores = nueva.jugadores.map { jugador ->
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
            val resultadoAnterior = pendiente.takeIf { almacenResultados == null }
            val idJugador = hash(datos.jugador)
            val jugadorAnterior = anterior.jugadores.firstOrNull { it.id == idJugador }
            val jugadorNuevo = normalizada.jugadores.firstOrNull { it.id == idJugador }
            val resultadoActualizado = resultadoAnterior != null && normalizada.numero == anterior.numero + 1 &&
                jugadorAnterior != null && jugadorNuevo != null && jugadorNuevo.solveCount > jugadorAnterior.solveCount
            val avisoAvance = when {
                resultadoAnterior == null -> null
                !resultadoActualizado -> textoApp(R.string.competir_0a878432e2, "La ronda cambió antes de confirmar tu tiempo.")
                jugadorNuevo?.lastIsDnf == true && resultadoAnterior.milisegundos != null ->
                    textoApp(R.string.competir_f863491e51, "Tu tiempo pendiente se confirmó como DNF al cambiar la ronda.")
                jugadorNuevo?.lastIsDnf == true && resultadoAnterior.milisegundos == null -> null
                jugadorNuevo?.lastMilliseconds != null && jugadorNuevo.lastMilliseconds == resultadoAnterior.milisegundos -> null
                else -> textoApp(R.string.competir_0a878432e2, "La ronda cambió antes de confirmar tu tiempo.")
            }
            if (almacenResultados == null) {
                tareaResultado?.cancel()
                tareaResultado = null
                pendiente = null
            }
            avancePreparado = null
            intentoId = null
            _uiState.update { it.copy(timerState = TimerState(), marcaInspeccion = null, marcaResolucion = null,
                resultadoLocal = null, intentoInterrumpido = false, intentoRechazado = false, resultadoPendiente = pendiente != null,
                rondaResultadoPendiente = pendiente?.rondaId,
                enviandoResultado = tareaResultado?.isActive == true, tocandoCronometro = false,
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
        val pendienteDeEstaRonda = resultado?.takeIf { it.rondaId == ronda.id }
        val estadoCronometro = _uiState.value
        val tiempoRecuperado = if (propio?.estado == "finished") {
            val penalizacion = penalizacionResultadoSala(propio.milisegundos, propio.inspectionPlusTwo)
            val diferente = pendienteDeEstaRonda != null && propio.milisegundos != pendienteDeEstaRonda.milisegundos
            if (pendienteDeEstaRonda != null) {
                finalizarPendiente(datos, pendienteDeEstaRonda,
                    if (diferente) textoApp(R.string.competir_666a4fe610, "El servidor confirmó un resultado diferente.") else null)
            }
            if ((!estadoCronometro.timerState.enCurso || pendienteDeEstaRonda != null) &&
                (diferente || estadoCronometro.resultadoLocal?.penalizacion != penalizacion)) {
                reconstruirTiempoSala(ronda, propio.milisegundos, penalizacion)
            } else null
        } else if (pendienteDeEstaRonda != null && estadoCronometro.resultadoLocal == null) {
            val total = pendienteDeEstaRonda.milisegundos
            val penalizacion = penalizacionResultadoSala(total, pendienteDeEstaRonda.penalizacionInspeccionMasDos)
            reconstruirTiempoSala(ronda, total, penalizacion)
        } else null
        _uiState.update { estado ->
            val listaTrasEspectar = when {
                anterior?.id == ronda.id -> estado.rondaListaTrasEspectar
                estado.esEspectador && propio?.estado == "ready" -> ronda.id
                else -> null
            }
            estado.copy(
                ronda = ronda,
                categoria = ronda.categoria ?: estado.categoria,
                rondaListaTrasEspectar = listaTrasEspectar,
                resultadoLocal = tiempoRecuperado ?: estado.resultadoLocal,
                timerState = tiempoRecuperado?.let { TimerState(tiempoTranscurrido = it.tiempo) } ?: estado.timerState,
            )
        }
        if (anterior == null && resultado == null && propio != null && propio.estado != "finished") {
            val clave = "${propio.id}|${ronda.id}"
            val marca = intentos?.getString("intento", null)
            intentoId = marca?.removePrefix("$clave|")?.takeIf { it != marca }
            if (propio.estado != "ready" || marca == clave || intentoId != null) interrumpirIntento()
        }
        val detalle = _uiState.value.detalle
        if (detalle != null) {
            val jugador = ronda.clasificacion.firstOrNull { it.id == detalle.jugador.id }
            if (jugador == null) {
                tareaHistorial?.cancel()
                revisionHistorial++
                historialRondaId = null
                _uiState.update { it.copy(detalle = it.detalle?.copy(cargando = false, completo = false,
                    aviso = textoApp(R.string.competir_2b387d7759, "El jugador ya no participa en esta ronda."))) }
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

private fun penalizacionResultadoSala(milisegundos: Long?, masDos: Boolean): PenalizacionTiempo = when {
    milisegundos == null -> PenalizacionTiempo.DNF
    masDos && milisegundos >= 2_010 -> PenalizacionTiempo.MAS_DOS
    else -> PenalizacionTiempo.NINGUNA
}

private fun reconstruirTiempoSala(ronda: RondaSala, total: Long?, penalizacion: PenalizacionTiempo): Tiempo {
    val base = (total ?: 0L) - if (penalizacion == PenalizacionTiempo.MAS_DOS) 2_000L else 0L
    return Tiempo(
        tiempo = base / 1000.0,
        scramble = ronda.scramble,
        fechaEpochMillis = currentEpochMillis(),
        categoria = ronda.categoria ?: "3x3",
    ).conPenalizacion(penalizacion)
}
