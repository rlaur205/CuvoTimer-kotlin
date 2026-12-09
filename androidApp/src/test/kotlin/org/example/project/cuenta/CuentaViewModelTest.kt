package org.example.project.cuenta

import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class CuentaViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @Before fun configurarMain() = Dispatchers.setMain(dispatcher)
    @After fun restaurarMain() = Dispatchers.resetMain()

    @Test fun usaElNonceDelBackendYPuedeCompletarUnNombreNuevo() = runTest(dispatcher) {
        val api = CuentaApiFalsa()
        val sesiones = SesionFalsa()
        val cuenta = CuentaViewModel(api, sesiones)
        advanceUntilIdle()

        cuenta.iniciarGoogle { nonce ->
            assertEquals("nonce del backend", nonce)
            "token de Google"
        }
        advanceUntilIdle()

        assertEquals("desafío" to "token de Google", api.intercambio)
        assertEquals("token Cuvo", sesiones.token)
        assertNull(assertNotNull(cuenta.uiState.value.usuario).username)
        cuenta.guardarNombre("  Cubera 😀  ")
        advanceUntilIdle()

        assertEquals("token Cuvo" to "Cubera 😀", api.nombreGuardado)
        assertEquals("Cubera 😀", cuenta.uiState.value.usuario?.username)
    }

    @Test fun cancelarGoogleNoIntercambiaNiGuardaNada() = runTest(dispatcher) {
        val api = CuentaApiFalsa()
        val sesiones = SesionFalsa()
        val cuenta = CuentaViewModel(api, sesiones)
        advanceUntilIdle()

        cuenta.iniciarGoogle { null }
        advanceUntilIdle()

        assertNull(api.intercambio)
        assertNull(sesiones.token)
        assertNull(cuenta.uiState.value.usuario)
        assertEquals("Google no completó el acceso. Puedes volver a intentarlo.", cuenta.uiState.value.aviso)
        assertFalse(cuenta.uiState.value.ocupada)
    }

    @Test fun sinRedElInicioMuestraUnAvisoYNoAbreGoogle() = runTest(dispatcher) {
        val api = CuentaApiFalsa().apply { errorDesafio = IOException("Sin red") }
        val sesiones = SesionFalsa()
        val cuenta = CuentaViewModel(api, sesiones)
        advanceUntilIdle()

        cuenta.iniciarGoogle { error("El desafío debe obtenerse antes de abrir Google") }
        advanceUntilIdle()

        assertNotNull(cuenta.uiState.value.aviso)
        assertFalse(cuenta.uiState.value.ocupada)
        assertNull(api.intercambio)
        assertNull(sesiones.token)
    }

    @Test fun rechazoDeIdentidadMuestraAvisoYDiagnosticoLimitado() = runTest(dispatcher) {
        val api = CuentaApiFalsa().apply { errorIntercambio = CuentaApiException(401, "invalid_identity") }
        val mensajes = mutableListOf<String>()
        val cuenta = CuentaViewModel(api, SesionFalsa(), mensajes::add)
        advanceUntilIdle()

        cuenta.iniciarGoogle { "token de Google" }
        advanceUntilIdle()

        assertEquals("Google no pudo validar el acceso. Vuelve a intentarlo.", cuenta.uiState.value.aviso)
        assertTrue(mensajes.contains("intercambio: rechazado HTTP 401 (invalid_identity)"))
        assertTrue(mensajes.none { it.contains("token de Google") || it.contains("nonce del backend") })
    }

    @Test fun reabrirSinRedRetieneElTokenYReintentarRestauraElPerfil() = runTest(dispatcher) {
        val api = CuentaApiFalsa().apply {
            errorSesion = IOException("Sin red")
            usuario = CuentaUsuario("cuenta-de-prueba", username = "Nombre público")
        }
        val sesiones = SesionFalsa("token anterior")
        val cuenta = CuentaViewModel(api, sesiones)
        advanceUntilIdle()

        assertEquals("token anterior", sesiones.token)
        assertTrue(cuenta.uiState.value.permiteReintentar)
        assertNull(cuenta.uiState.value.usuario)
        cuenta.iniciarGoogle { error("Debe continuar la restauración primero") }
        advanceUntilIdle()

        api.errorSesion = null
        cuenta.reintentarRestauracion()
        advanceUntilIdle()

        assertEquals("token anterior", api.tokenConsultado)
        assertEquals(api.usuario, cuenta.uiState.value.usuario)
        assertFalse(cuenta.uiState.value.permiteReintentar)
    }

    @Test fun tokenRevocadoSeDescartaAlReabrir() = runTest(dispatcher) {
        val api = CuentaApiFalsa().apply { errorSesion = CuentaApiException(401, "unauthorized") }
        val sesiones = SesionFalsa("token anterior")
        val cuenta = CuentaViewModel(api, sesiones)
        advanceUntilIdle()

        assertNull(sesiones.token)
        assertNull(cuenta.uiState.value.usuario)
        assertNotNull(cuenta.uiState.value.aviso)
        assertFalse(cuenta.uiState.value.permiteReintentar)
    }

    @Test fun siFallaElGuardadoDelTokenNoSeMuestraUnaSesionActiva() = runTest(dispatcher) {
        val sesiones = SesionFalsa().apply { fallarAlGuardar = true }
        val cuenta = CuentaViewModel(CuentaApiFalsa(), sesiones)
        advanceUntilIdle()

        cuenta.iniciarGoogle { "token de Google" }
        advanceUntilIdle()

        assertNull(sesiones.token)
        assertNull(cuenta.uiState.value.usuario)
        assertNotNull(cuenta.uiState.value.aviso)
    }

    @Test fun editarNombreSeConservaAlVolverAAbrir() = runTest(dispatcher) {
        val api = CuentaApiFalsa().apply { usuario = CuentaUsuario("cuenta-de-prueba", username = "Anterior") }
        val sesiones = SesionFalsa("sesión actual")
        val cuenta = CuentaViewModel(api, sesiones)
        advanceUntilIdle()

        cuenta.guardarNombre("  Nombre nuevo  ")
        advanceUntilIdle()

        assertEquals("sesión actual" to "Nombre nuevo", api.nombreGuardado)
        assertEquals("Nombre nuevo", cuenta.uiState.value.usuario?.username)
        assertEquals(1L, cuenta.uiState.value.nombreGuardadoVersion)

        val reabierta = CuentaViewModel(api, sesiones)
        advanceUntilIdle()
        assertEquals("Nombre nuevo", reabierta.uiState.value.usuario?.username)
    }

    @Test fun falloAlEditarConservaElNombreYPermiteReintentar() = runTest(dispatcher) {
        val api = CuentaApiFalsa().apply {
            usuario = CuentaUsuario("cuenta-de-prueba", username = "Anterior")
            errorNombre = IOException("Sin red")
        }
        val cuenta = CuentaViewModel(api, SesionFalsa("sesión actual"))
        advanceUntilIdle()

        cuenta.guardarNombre("Nombre nuevo")
        advanceUntilIdle()

        assertEquals("Anterior", cuenta.uiState.value.usuario?.username)
        assertEquals(0L, cuenta.uiState.value.nombreGuardadoVersion)
        assertNotNull(cuenta.uiState.value.aviso)

        api.errorNombre = null
        cuenta.guardarNombre("Nombre nuevo")
        advanceUntilIdle()
        assertEquals("Nombre nuevo", cuenta.uiState.value.usuario?.username)
    }

    @Test fun cierraSoloLaSesionActualYAlReabrirOtraSesionSigueActiva() = runTest(dispatcher) {
        val api = CuentaApiFalsa().apply { usuario = CuentaUsuario("misma-cuenta", username = "Pruebas") }
        val sesiones = SesionFalsa("primera sesión")
        val otraSesion = SesionFalsa("segunda sesión")
        var limpiezas = 0
        val cuenta = CuentaViewModel(api, sesiones, limpiarCredencial = { limpiezas++ })
        advanceUntilIdle()

        cuenta.cerrarSesion()
        advanceUntilIdle()

        assertEquals(setOf("primera sesión"), api.revocadas)
        assertNull(sesiones.token)
        assertEquals(1, limpiezas)
        assertNull(cuenta.uiState.value.usuario)

        val reabierta = CuentaViewModel(api, sesiones)
        val otraCuenta = CuentaViewModel(api, otraSesion)
        advanceUntilIdle()

        assertNull(reabierta.uiState.value.usuario)
        assertEquals("misma-cuenta", otraCuenta.uiState.value.usuario?.id)
        assertEquals("segunda sesión", otraSesion.token)
    }

    @Test fun cierreSinRespuestaConservaSesionHastaConfirmarQueFueRevocada() = runTest(dispatcher) {
        val api = CuentaApiFalsa().apply { errorCierre = IOException("Sin red") }
        val sesiones = SesionFalsa("sesión actual")
        var limpiezas = 0
        val cuenta = CuentaViewModel(api, sesiones, limpiarCredencial = { limpiezas++ })
        advanceUntilIdle()

        cuenta.cerrarSesion()
        advanceUntilIdle()

        assertEquals("sesión actual", sesiones.token)
        assertEquals(api.usuario, cuenta.uiState.value.usuario)
        assertNotNull(cuenta.uiState.value.aviso)
        assertEquals(0, limpiezas)

        api.errorCierre = CuentaApiException(401, "unauthorized")
        cuenta.cerrarSesion()
        advanceUntilIdle()

        assertNull(cuenta.uiState.value.usuario)
        assertNull(sesiones.token)
        assertEquals(1, limpiezas)
    }

    @Test fun siFallaElBorradoNoRestauraUnTokenYaRevocado() = runTest(dispatcher) {
        val api = CuentaApiFalsa()
        val sesiones = SesionFalsa("sesión actual").apply { fallarAlBorrar = true }
        val cuenta = CuentaViewModel(api, sesiones)
        advanceUntilIdle()

        cuenta.cerrarSesion()
        advanceUntilIdle()

        assertTrue(cuenta.uiState.value.permiteReintentar)
        assertNull(cuenta.uiState.value.usuario)
        assertEquals("sesión actual", sesiones.token)

        api.tokenConsultado = null
        sesiones.fallarAlBorrar = false
        cuenta.reintentarRestauracion()
        advanceUntilIdle()

        assertNull(api.tokenConsultado)
        assertNull(sesiones.token)
        assertFalse(cuenta.uiState.value.permiteReintentar)
    }

    @Test fun vincularGoogleUsaElDesafioYLaSesionActual() = runTest(dispatcher) {
        val api = CuentaApiFalsa()
        val sesiones = SesionFalsa("sesión actual")
        val cuenta = CuentaViewModel(api, sesiones)
        advanceUntilIdle()

        cuenta.vincularGoogle { nonce ->
            assertEquals("nonce de vinculación", nonce)
            "credencial Google de prueba"
        }
        advanceUntilIdle()

        assertEquals("sesión actual", api.sesionDesafioVinculacion)
        assertEquals(Triple("sesión actual", "desafío de vinculación", "credencial Google de prueba"), api.vinculacion)
        assertEquals("sesión actual", sesiones.token)
        assertEquals(api.usuario.id, cuenta.uiState.value.usuario?.id)
        assertEquals("Google se vinculó a tu cuenta.", cuenta.uiState.value.aviso)
    }

    @Test fun cancelarVinculacionConservaLaCuentaYSuSesion() = runTest(dispatcher) {
        val api = CuentaApiFalsa()
        val sesiones = SesionFalsa("sesión actual")
        val cuenta = CuentaViewModel(api, sesiones)
        advanceUntilIdle()

        cuenta.vincularGoogle { null }
        advanceUntilIdle()

        assertNull(api.vinculacion)
        assertEquals(api.usuario, cuenta.uiState.value.usuario)
        assertEquals("sesión actual", sesiones.token)
        assertNotNull(cuenta.uiState.value.aviso)
    }

    @Test fun desafioVencidoEIdentidadEnUsoConservanLaSesion() = runTest(dispatcher) {
        val api = CuentaApiFalsa()
        val sesiones = SesionFalsa("sesión actual")
        val cuenta = CuentaViewModel(api, sesiones)
        advanceUntilIdle()

        api.errorVinculacion = CuentaApiException(401, "invalid_challenge")
        cuenta.vincularGoogle { "credencial Google de prueba" }
        advanceUntilIdle()
        assertEquals("sesión actual", sesiones.token)
        assertEquals(api.usuario, cuenta.uiState.value.usuario)
        assertEquals("El intento de vinculación ha caducado. Inténtalo de nuevo.", cuenta.uiState.value.aviso)

        api.errorVinculacion = CuentaApiException(409, "identity_in_use")
        cuenta.vincularGoogle { "credencial Google de prueba" }
        advanceUntilIdle()
        assertEquals("sesión actual", sesiones.token)
        assertEquals(api.usuario, cuenta.uiState.value.usuario)
        assertEquals("Esta cuenta de Google ya está vinculada a otra cuenta.", cuenta.uiState.value.aviso)
    }

    private class CuentaApiFalsa : CuentaApi {
        var usuario = CuentaUsuario("cuenta-de-prueba")
        var errorDesafio: Exception? = null
        var errorSesion: Exception? = null
        var errorIntercambio: Exception? = null
        var intercambio: Pair<String, String>? = null
        var nombreGuardado: Pair<String, String>? = null
        var tokenConsultado: String? = null
        var errorNombre: Exception? = null
        var errorCierre: Exception? = null
        val revocadas = mutableSetOf<String>()
        var sesionDesafioVinculacion: String? = null
        var vinculacion: Triple<String, String, String>? = null
        var errorVinculacion: Exception? = null

        override suspend fun desafioGoogle(): CuentaDesafio {
            errorDesafio?.let { throw it }
            return CuentaDesafio("desafío", "nonce del backend")
        }

        override suspend fun iniciarGoogle(challengeId: String, idToken: String): CuentaSesion {
            intercambio = challengeId to idToken
            errorIntercambio?.let { throw it }
            return CuentaSesion("token Cuvo", usuario)
        }

        override suspend fun desafioVincularGoogle(token: String): CuentaDesafio {
            sesionDesafioVinculacion = token
            return CuentaDesafio("desafío de vinculación", "nonce de vinculación")
        }

        override suspend fun vincularGoogle(token: String, challengeId: String, idToken: String): CuentaUsuario {
            vinculacion = Triple(token, challengeId, idToken)
            errorVinculacion?.let { throw it }
            return usuario
        }

        override suspend fun consultarSesion(token: String): CuentaUsuario {
            tokenConsultado = token
            errorSesion?.let { throw it }
            if (token in revocadas) throw CuentaApiException(401, "unauthorized")
            return usuario
        }

        override suspend fun guardarNombre(token: String, username: String): CuentaUsuario {
            errorNombre?.let { throw it }
            nombreGuardado = token to username
            usuario = usuario.copy(username = username)
            return usuario
        }

        override suspend fun cerrarSesion(token: String) {
            errorCierre?.let { throw it }
            revocadas += token
        }
    }

    private class SesionFalsa(var token: String? = null) : CuentaSessionStore {
        var fallarAlGuardar = false
        var fallarAlBorrar = false

        override suspend fun leer(): String? = token

        override suspend fun guardar(token: String) {
            if (fallarAlGuardar) throw CuentaSessionStoreException("Escritura de prueba fallida")
            this.token = token
        }

        override suspend fun borrar() {
            if (fallarAlBorrar) throw CuentaSessionStoreException("Borrado de prueba fallido")
            token = null
        }
    }
}
