package org.example.project.cuenta

import java.net.URI
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

@Serializable
internal data class CuentaUsuario(val id: String, val email: String? = null, val username: String? = null)

@Serializable
internal data class CuentaSesion(val token: String, val user: CuentaUsuario)

@Serializable
internal data class CuentaDesafio(val challengeId: String, val nonce: String)

internal interface CuentaApi {
    suspend fun desafioGoogle(): CuentaDesafio
    suspend fun iniciarGoogle(challengeId: String, idToken: String): CuentaSesion
    suspend fun consultarSesion(token: String): CuentaUsuario
    suspend fun guardarNombre(token: String, username: String): CuentaUsuario
    suspend fun cerrarSesion(token: String)
    suspend fun desafioVincularGoogle(token: String): CuentaDesafio
    suspend fun vincularGoogle(token: String, challengeId: String, idToken: String): CuentaUsuario
}

internal class CuentaApiException(val status: Int, val code: String?) : Exception("Error de cuenta HTTP $status")
internal class CuentaRespuestaInvalidaException : Exception("Respuesta de cuenta inválida.")

@Serializable
private data class SolicitudDesafio(val provider: String = "google", val purpose: String = "signin")

@Serializable
private data class SolicitudGoogle(val provider: String = "google", val challengeId: String, val idToken: String)

@Serializable
private data class SolicitudNombre(val username: String)

@Serializable
private data class RespuestaUsuario(val user: CuentaUsuario)

@Serializable
private data class RespuestaError(val error: String? = null)

internal class CuentaHttpApi(baseUrl: String) : CuentaApi {
    private val urlBase = URI.create(baseUrl.trim()).let { uri ->
        require(uri.scheme.equals("https", ignoreCase = true) && !uri.host.isNullOrBlank() &&
            uri.userInfo == null && uri.query == null && uri.fragment == null &&
            (uri.path.isNullOrEmpty() || uri.path == "/")) { "La URL de cuentas debe ser un origen HTTPS." }
        uri.toString().trimEnd('/')
    }
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .callTimeout(30, TimeUnit.SECONDS)
        .followRedirects(false)
        .followSslRedirects(false)
        .retryOnConnectionFailure(false)
        .build()

    override suspend fun desafioGoogle(): CuentaDesafio {
        return desafio(json.encodeToString(SolicitudDesafio()))
    }

    override suspend fun desafioVincularGoogle(token: String): CuentaDesafio =
        desafio(json.encodeToString(SolicitudDesafio(purpose = "link")), token)

    private suspend fun desafio(cuerpo: String, token: String? = null): CuentaDesafio {
        val respuesta = ejecutar("POST", "/v1/auth/challenge", cuerpo, token)
        val desafio = decodificar<CuentaDesafio>(respuesta)
        if (desafio.challengeId.isBlank() || desafio.nonce.isBlank()) throw CuentaRespuestaInvalidaException()
        return desafio
    }

    override suspend fun iniciarGoogle(challengeId: String, idToken: String): CuentaSesion {
        val cuerpo = json.encodeToString(SolicitudGoogle(challengeId = challengeId, idToken = idToken))
        val sesion = decodificar<CuentaSesion>(ejecutar("POST", "/v1/auth/provider", cuerpo))
        if (sesion.token.isBlank() || sesion.user.id.isBlank()) throw CuentaRespuestaInvalidaException()
        return sesion
    }

    override suspend fun consultarSesion(token: String): CuentaUsuario =
        usuario(ejecutar("GET", "/v1/auth/me", token = token))

    override suspend fun guardarNombre(token: String, username: String): CuentaUsuario =
        usuario(ejecutar("PATCH", "/v1/auth/profile", json.encodeToString(SolicitudNombre(username)), token))

    override suspend fun cerrarSesion(token: String) {
        ejecutar("POST", "/v1/auth/logout", cuerpo = "", token = token, statusEsperado = 204)
    }

    override suspend fun vincularGoogle(token: String, challengeId: String, idToken: String): CuentaUsuario {
        val cuerpo = json.encodeToString(SolicitudGoogle(challengeId = challengeId, idToken = idToken))
        return usuario(ejecutar("POST", "/v1/auth/link", cuerpo, token))
    }

    private fun usuario(respuesta: String): CuentaUsuario {
        val user = decodificar<RespuestaUsuario>(respuesta).user
        if (user.id.isBlank()) throw CuentaRespuestaInvalidaException()
        return user
    }

    private suspend fun ejecutar(
        metodo: String,
        ruta: String,
        cuerpo: String? = null,
        token: String? = null,
        statusEsperado: Int? = null,
    ): String =
        withContext(Dispatchers.IO) {
            val request = Request.Builder().url(urlBase + ruta).header("Accept", "application/json")
            if (token != null) request.header("Authorization", "Bearer $token")
            val body = cuerpo?.toRequestBody("application/json; charset=utf-8".toMediaType())
            request.method(metodo, body)
            client.newCall(request.build()).execute().use { response ->
                val texto = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val code = try { json.decodeFromString<RespuestaError>(texto).error } catch (_: SerializationException) { null }
                    throw CuentaApiException(response.code, code)
                }
                if (statusEsperado != null && response.code != statusEsperado) throw CuentaRespuestaInvalidaException()
                texto
            }
        }

    private inline fun <reified T> decodificar(texto: String): T = try {
        json.decodeFromString<T>(texto)
    } catch (_: IllegalArgumentException) {
        throw CuentaRespuestaInvalidaException()
    }
}
