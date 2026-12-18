package org.example.project.salas

import java.io.IOException
import java.net.URI
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener

@Serializable
internal data class ParticipanteSala(
    val id: String,
    @SerialName("name") val nombre: String,
    @SerialName("role") private val rol: String = "guest",
) {
    val esAnfitrion: Boolean get() = rol == "host"
}

@Serializable
internal data class ResultadoRecienteSala(
    val roundNumber: Int,
    val milliseconds: Long? = null,
    val category: String? = null,
    val inspectionPlusTwo: Boolean = false,
)

@Serializable
internal data class ResultadoHistorialSala(
    @SerialName("roundNumber") val numeroRonda: Int,
    @SerialName("milliseconds") val milisegundos: Long? = null,
    @SerialName("category") val categoria: String? = null,
    @SerialName("dnfReason") val motivoDnf: String? = null,
    @SerialName("inspectionPlusTwo") val penalizacionInspeccionMasDos: Boolean = false,
)

@Serializable
internal data class PaginaHistorialSala(
    val version: Int,
    @SerialName("results") val resultados: List<ResultadoHistorialSala>,
    val nextBefore: Int? = null,
)

@Serializable
internal data class JugadorRondaSala(
    val id: String,
    @SerialName("name") val nombre: String,
    @SerialName("status") val estado: String,
    @SerialName("milliseconds") val milisegundos: Long? = null,
    @SerialName("role") private val rol: String = "guest",
    val solveCount: Int = 0,
    val averageMilliseconds: Long? = null,
    val lastMilliseconds: Long? = null,
    val lastIsDnf: Boolean = false,
    val points: Int = 0,
    val lastWinRound: Int? = null,
    val recentResults: List<ResultadoRecienteSala> = emptyList(),
    val inspectionPlusTwo: Boolean = false,
) {
    val esAnfitrion: Boolean get() = rol == "host"
}

@Serializable
internal data class RondaSala(
    val id: String,
    val scramble: String,
    @SerialName("category") val categoria: String? = null,
    @SerialName("inspection") val inspeccion: Boolean = false,
    @SerialName("number") val numero: Int = 1,
    @SerialName("players") val jugadores: List<JugadorRondaSala> = emptyList(),
    val lastScoredRound: Int? = null,
    @SerialName("nonRoundPlayers") val jugadoresNoConvocados: List<JugadorRondaSala> = emptyList(),
) {
    val clasificacion: List<JugadorRondaSala> get() = (jugadores + jugadoresNoConvocados).distinctBy { it.id }
}

internal fun RondaSala.jugadoresPorMedia(incluirNoConvocados: Boolean = false): List<JugadorRondaSala> =
    (if (incluirNoConvocados) clasificacion else jugadores).sortedWith(
        compareBy<JugadorRondaSala> { it.averageMilliseconds == null }
            .thenBy { it.averageMilliseconds }
            .thenBy(String.CASE_INSENSITIVE_ORDER) { it.nombre }
            .thenBy { it.id },
)

internal fun RondaSala.jugadoresPorPuntos(incluirNoConvocados: Boolean = false): List<JugadorRondaSala> =
    (if (incluirNoConvocados) clasificacion else jugadores).sortedWith(
        compareByDescending<JugadorRondaSala> { it.points }
            .thenBy { it.averageMilliseconds == null }
            .thenBy { it.averageMilliseconds }
            .thenBy(String.CASE_INSENSITIVE_ORDER) { it.nombre }
            .thenBy { it.id },
)

internal fun RondaSala.esUltimoGanador(jugador: JugadorRondaSala): Boolean {
        val ganada = jugador.lastWinRound ?: return false
        if (ganada != lastScoredRound || jugador.lastIsDnf || jugador.lastMilliseconds == null) return false
        val ultimo = jugador.recentResults.firstOrNull()
        return if (ultimo != null) ultimo.roundNumber == ganada
        else if (jugador.estado == "finished") ganada == numero else ganada + 1 == numero
}

@Serializable
internal data class EstadoSalaRemoto(
    val version: Int,
    val type: String,
    val participants: List<ParticipanteSala>,
    val category: String? = null,
    val round: RondaSala? = null,
    val managedHost: Boolean = false,
    val presence: Map<String, String>? = null,
    val hostReconnecting: Boolean = false,
    val aliasTags: Map<String, Int> = emptyMap(),
)

@Serializable
internal data class SalaCreada(val version: Int, val code: String, val hostToken: String)

@Serializable
private data class SalaEncontrada(val version: Int, val code: String)

@Serializable
private data class CrearSalaSolicitud(val category: String)

@Serializable
private data class RondaRespuesta(val version: Int, val round: RondaSala)

@Serializable
private data class CrearRondaSolicitud(
    val scramble: String,
    val category: String,
    val inspection: Boolean = false,
    val previousRoundId: String? = null,
    val force: Boolean = false,
)

@Serializable
private data class ErrorSalaRespuesta(val error: String? = null, val expiresAt: Long? = null)

@Serializable
private data class EstadoRondaSolicitud(val roundId: String, val status: String, val attemptId: String)

@Serializable
private data class ResultadoRondaSolicitud(
    val roundId: String,
    val milliseconds: Long? = null,
    val dnf: Boolean = false,
    val dnfReason: String? = null,
    val attemptId: String? = null,
    val inspectionPlusTwo: Boolean? = null,
)

internal class SalasApiException(val status: Int, val code: String? = null, val expiresAt: Long? = null) :
    IOException("Error de sala HTTP $status")
internal class SalaRespuestaInvalidaException : IOException("Respuesta de sala inválida")

internal interface ConexionSocketSala {
    fun cerrar()
    fun abandonar() = cerrar()
    fun latido() {}
}

internal interface SalasApi {
    suspend fun crear(categoria: String): SalaCreada
    suspend fun comprobar(codigo: String, jugador: String? = null, anfitrion: String? = null): String
    suspend fun iniciarRonda(codigo: String, anfitrion: String, categoria: String, scramble: String): RondaSala
    suspend fun siguienteRonda(codigo: String, anfitrion: String, categoria: String, scramble: String,
        inspeccion: Boolean, rondaAnterior: String, forzar: Boolean): RondaSala
    suspend fun avisarEstado(codigo: String, jugador: String, rondaId: String, estado: String, intentoId: String): RondaSala
    suspend fun enviarResultado(codigo: String, jugador: String, rondaId: String, milisegundos: Long?,
        motivoDnf: String? = null, intentoId: String? = null, penalizacionInspeccionMasDos: Boolean = false): RondaSala
    suspend fun historial(codigo: String, jugador: String, jugadorId: String, antesDe: Int?): PaginaHistorialSala
    fun conectar(codigo: String, nombre: String, jugador: String, anfitrion: String?, listener: SalasSocketListener): ConexionSocketSala
}

internal interface SalasSocketListener {
    fun estado(estado: EstadoSalaRemoto)
    fun desconectado()
    fun accesoRechazado(error: SalasApiException) { desconectado() }
}

internal interface GestionAnfitrionSala {
    suspend fun iniciarRondaComoJugador(codigo: String, jugador: String, categoria: String, scramble: String): RondaSala
    suspend fun siguienteRondaComoJugador(codigo: String, jugador: String, categoria: String, scramble: String,
        inspeccion: Boolean, rondaAnterior: String, forzar: Boolean): RondaSala
    suspend fun cederAnfitrion(codigo: String, jugador: String, destino: String)
}

internal class SalasHttpApi(baseUrl: String) : SalasApi, GestionAnfitrionSala {
    private val base = URI.create(baseUrl.trim()).let {
        require(it.scheme.equals("https", true) && !it.host.isNullOrBlank() && it.userInfo == null &&
            it.query == null && it.fragment == null && (it.path.isNullOrEmpty() || it.path == "/"))
        it.toString().trimEnd('/')
    }
    private val json = Json { ignoreUnknownKeys = true }
    private val client = OkHttpClient.Builder().connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS).writeTimeout(15, TimeUnit.SECONDS).pingInterval(20, TimeUnit.SECONDS)
        .followRedirects(false).followSslRedirects(false).retryOnConnectionFailure(false).build()

    override suspend fun crear(categoria: String): SalaCreada {
        val body = json.encodeToString(CrearSalaSolicitud(categoria)).toRequestBody("application/json".toMediaType())
        val texto = solicitar(Request.Builder().url("$base/v1/rooms").post(body).build())
        val sala = decode<SalaCreada>(texto)
        if (sala.version != 1 || !codigoSalaValido(sala.code) || !TOKEN_PATTERN.matches(sala.hostToken)) throw SalaRespuestaInvalidaException()
        return sala
    }

    override suspend fun comprobar(codigo: String, jugador: String?, anfitrion: String?): String {
        val solicitud = Request.Builder().url("$base/v1/rooms/$codigo").apply {
            if (jugador != null) header("X-Cuvo-Player-Token", jugador)
            if (anfitrion != null) header("X-Cuvo-Host-Token", anfitrion)
        }.get().build()
        val texto = solicitar(solicitud)
        val sala = decode<SalaEncontrada>(texto)
        if (sala.version != 1 || !codigoSalaValido(sala.code) || !sala.code.equals(codigo, ignoreCase = true)) throw SalaRespuestaInvalidaException()
        return sala.code
    }

    override suspend fun iniciarRonda(codigo: String, anfitrion: String, categoria: String, scramble: String): RondaSala =
        postRonda(codigo, "round", "X-Cuvo-Host-Token", anfitrion, json.encodeToString(CrearRondaSolicitud(scramble.replace('\n', ' '), categoria)))

    override suspend fun siguienteRonda(codigo: String, anfitrion: String, categoria: String, scramble: String,
        inspeccion: Boolean, rondaAnterior: String, forzar: Boolean): RondaSala =
        postRonda(codigo, "round", "X-Cuvo-Host-Token", anfitrion,
            json.encodeToString(CrearRondaSolicitud(scramble.replace('\n', ' '), categoria, inspeccion, rondaAnterior, forzar)))

    override suspend fun iniciarRondaComoJugador(codigo: String, jugador: String, categoria: String, scramble: String): RondaSala =
        postRonda(codigo, "round", "X-Cuvo-Player-Token", jugador, json.encodeToString(CrearRondaSolicitud(scramble.replace('\n', ' '), categoria)))

    override suspend fun siguienteRondaComoJugador(codigo: String, jugador: String, categoria: String, scramble: String,
        inspeccion: Boolean, rondaAnterior: String, forzar: Boolean): RondaSala =
        postRonda(codigo, "round", "X-Cuvo-Player-Token", jugador,
            json.encodeToString(CrearRondaSolicitud(scramble.replace('\n', ' '), categoria, inspeccion, rondaAnterior, forzar)))

    override suspend fun cederAnfitrion(codigo: String, jugador: String, destino: String) {
        val body = json.encodeToString(mapOf("playerId" to destino)).toRequestBody("application/json".toMediaType())
        solicitar(Request.Builder().url("$base/v1/rooms/$codigo/host")
            .header("X-Cuvo-Player-Token", jugador).post(body).build())
    }

    override suspend fun avisarEstado(codigo: String, jugador: String, rondaId: String, estado: String, intentoId: String): RondaSala =
        postRonda(codigo, "round/status", "X-Cuvo-Player-Token", jugador, json.encodeToString(EstadoRondaSolicitud(rondaId, estado, intentoId)))

    override suspend fun enviarResultado(codigo: String, jugador: String, rondaId: String, milisegundos: Long?,
        motivoDnf: String?, intentoId: String?, penalizacionInspeccionMasDos: Boolean): RondaSala =
        postRonda(codigo, "round/result", "X-Cuvo-Player-Token", jugador,
            json.encodeToString(ResultadoRondaSolicitud(rondaId, milisegundos, milisegundos == null, motivoDnf, intentoId,
                inspectionPlusTwo = true.takeIf { penalizacionInspeccionMasDos })))

    override suspend fun historial(codigo: String, jugador: String, jugadorId: String, antesDe: Int?): PaginaHistorialSala {
        require(TOKEN_PATTERN.matches(jugadorId))
        val url = "$base/v1/rooms/$codigo/history/$jugadorId".toHttpUrl().newBuilder().apply {
            if (antesDe != null) addQueryParameter("before", antesDe.toString())
        }.build()
        val request = Request.Builder().url(url).header("X-Cuvo-Player-Token", jugador).get().build()
        val pagina = decode<PaginaHistorialSala>(solicitar(request))
        if (pagina.version != 1 || pagina.resultados.any { it.numeroRonda <= 0 || (it.milisegundos != null && it.milisegundos < 0) } ||
            (pagina.nextBefore != null && (pagina.nextBefore <= 0 || (antesDe != null && pagina.nextBefore >= antesDe)))) {
            throw SalaRespuestaInvalidaException()
        }
        return pagina
    }

    private suspend fun postRonda(codigo: String, ruta: String, cabecera: String, token: String, cuerpo: String): RondaSala {
        val request = Request.Builder().url("$base/v1/rooms/$codigo/$ruta").header(cabecera, token)
            .post(cuerpo.toRequestBody("application/json".toMediaType())).build()
        val respuesta = decode<RondaRespuesta>(solicitar(request))
        if (respuesta.version != 1 || respuesta.round.id.isBlank() || respuesta.round.scramble.isBlank()) throw SalaRespuestaInvalidaException()
        return respuesta.round.copy(categoria = respuesta.round.categoria ?: "3x3")
    }

    private suspend fun solicitar(request: Request): String = withContext(Dispatchers.IO) {
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw errorSala(response)
            response.body?.string() ?: throw SalaRespuestaInvalidaException()
        }
    }

    private fun errorSala(response: Response): SalasApiException {
        val remoto = runCatching { response.body?.string()?.let { json.decodeFromString<ErrorSalaRespuesta>(it) } }.getOrNull()
        return SalasApiException(response.code, remoto?.error, remoto?.expiresAt)
    }

    override fun conectar(codigo: String, nombre: String, jugador: String, anfitrion: String?, listener: SalasSocketListener): ConexionSocketSala {
        val url = "$base/v1/rooms/$codigo/connect".toHttpUrl().newBuilder()
            .addQueryParameter("name", nombre).addQueryParameter("presence", "1").build()
        val request = Request.Builder().url(url).header("X-Cuvo-Player-Token", jugador).apply {
            if (anfitrion != null) header("X-Cuvo-Host-Token", anfitrion)
        }.build()
        val abierto = AtomicBoolean(false)
        val socket = client.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) { abierto.set(true) }
            override fun onMessage(webSocket: WebSocket, text: String) {
                val estado = try { decode<EstadoSalaRemoto>(text) } catch (_: SalaRespuestaInvalidaException) { return }
                if (estado.version == 1 && estado.type == "room_state") {
                    val ronda = estado.round?.let { it.copy(categoria = it.categoria ?: "3x3") }
                    listener.estado(estado.copy(round = ronda))
                }
            }
            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                val error = response?.use { errorSala(it) }
                if (error?.status == 410 || error?.status == 423) listener.accesoRechazado(error)
                else listener.desconectado()
            }
            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) = listener.desconectado()
            override fun onClosing(webSocket: WebSocket, code: Int, reason: String) { webSocket.close(1000, null) }
        })
        return object : ConexionSocketSala {
            override fun cerrar() = socket.cancel()
            override fun abandonar() {
                if (!abierto.get() || !socket.close(1000, "leave")) socket.cancel()
            }
            override fun latido() { socket.send("cuvo-ping") }
        }
    }

    private inline fun <reified T> decode(texto: String): T = try {
        json.decodeFromString<T>(texto)
    } catch (_: IllegalArgumentException) {
        throw SalaRespuestaInvalidaException()
    }
}

internal val TOKEN_PATTERN = Regex("[0-9a-f]{64}")
internal fun codigoSalaValido(codigo: String): Boolean =
    Regex("[ABCDEFGHJKLMNPQRSTUVWXYZ23456789]{6}").matches(codigo) ||
        Regex("[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-4[0-9a-fA-F]{3}-[89abAB][0-9a-fA-F]{3}-[0-9a-fA-F]{12}").matches(codigo)
