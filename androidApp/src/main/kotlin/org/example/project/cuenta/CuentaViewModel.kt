package org.example.project.cuenta

import org.example.project.R
import org.example.project.platform.textoApp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal data class CuentaUiState(
    val configurada: Boolean,
    val ocupada: Boolean = false,
    val usuario: CuentaUsuario? = null,
    val aviso: String? = null,
    val permiteReintentar: Boolean = false,
    val nombreGuardadoVersion: Long = 0,
)

internal class CuentaViewModel(
    private val api: CuentaApi?,
    private val sesiones: CuentaSessionStore?,
    private val diagnostico: (String) -> Unit = {},
    private val limpiarCredencial: suspend () -> Unit = {},
) : ViewModel() {
    private val _uiState = MutableStateFlow(CuentaUiState(configurada = api != null && sesiones != null))
    val uiState = _uiState.asStateFlow()
    private var token: String? = null
    private var restauracionPendiente = api != null && sesiones != null
    private var borradoPendiente = false

    init {
        if (restauracionPendiente) reintentarRestauracion()
    }

    fun reintentarRestauracion() {
        val servicio = api ?: return
        val almacen = sesiones ?: return
        if (!restauracionPendiente || !comenzarOperacion()) return
        viewModelScope.launch {
            try {
                if (borradoPendiente) {
                    borrarSesionLocal(almacen)
                    return@launch
                }
                val guardado = almacen.leer()
                if (guardado == null) {
                    token = null
                    restauracionPendiente = false
                    _uiState.update { it.copy(usuario = null) }
                } else {
                    val usuario = servicio.consultarSesion(guardado)
                    token = guardado
                    restauracionPendiente = false
                    _uiState.update { it.copy(usuario = usuario) }
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: CuentaSesionIlegibleException) {
                token = null
                restauracionPendiente = false
                _uiState.update {
                    it.copy(usuario = null, aviso = textoApp(R.string.base_bc1300b8cd, "No se pudo recuperar la sesión. Inicia sesión de nuevo."))
                }
            } catch (error: CuentaSessionStoreException) {
                falloRestauracion(textoApp(R.string.base_b7934de1e2, "No se pudo acceder a la sesión guardada. Inténtalo de nuevo."))
            } catch (error: CuentaApiException) {
                if (error.status == 401) invalidarSesion(almacen)
                else falloRestauracion(textoApp(R.string.base_9b586702a8, "No se pudo verificar la sesión. Inténtalo de nuevo."))
            } catch (error: CuentaRespuestaInvalidaException) {
                falloRestauracion(textoApp(R.string.base_f218c07a7a, "El servicio devolvió una respuesta no válida. Inténtalo de nuevo."))
            } catch (error: IOException) {
                falloRestauracion(textoApp(R.string.base_901bd75416, "No hay conexión para verificar la sesión. Inténtalo de nuevo."))
            } catch (error: Exception) {
                falloRestauracion(textoApp(R.string.base_9b586702a8, "No se pudo verificar la sesión. Inténtalo de nuevo."))
            } finally {
                terminarOperacion()
            }
        }
    }

    fun iniciarGoogle(obtenerIdToken: suspend (nonce: String) -> String?) {
        val servicio = api ?: return
        val almacen = sesiones ?: return
        if (restauracionPendiente || _uiState.value.usuario != null || !comenzarOperacion()) return
        viewModelScope.launch {
            var intercambioIniciado = false
            try {
                diagnostico("desafío: solicitado")
                val desafio = servicio.desafioGoogle()
                diagnostico("desafío: recibido")
                val idToken = obtenerIdToken(desafio.nonce)
                if (idToken == null) {
                    diagnostico("selector: no completado")
                    avisar(textoApp(R.string.base_06403ad611, "Google no completó el acceso. Puedes volver a intentarlo."))
                    return@launch
                }
                diagnostico("selector: token entregado")
                intercambioIniciado = true
                diagnostico("intercambio: iniciado")
                val sesion = servicio.iniciarGoogle(desafio.challengeId, idToken)
                diagnostico("intercambio: aceptado")
                almacen.guardar(sesion.token)
                diagnostico("almacenamiento: correcto")
                token = sesion.token
                _uiState.update { it.copy(usuario = sesion.user) }
            } catch (error: CancellationException) {
                throw error
            } catch (error: CuentaSessionStoreException) {
                diagnostico("almacenamiento: fallido")
                restauracionPendiente = true
                falloRestauracion(textoApp(R.string.base_52ad54a7cf, "No se pudo guardar la sesión. Inténtalo de nuevo."))
            } catch (error: CuentaGoogleException) {
                avisar(error.message ?: textoApp(R.string.base_938411b7e0, "No se pudo iniciar sesión con Google."))
            } catch (error: CuentaApiException) {
                val codigo = when (error.code) {
                    "invalid_identity", "invalid_challenge" -> error.code
                    else -> null
                }
                val etapa = if (intercambioIniciado) "intercambio" else "desafío"
                diagnostico("$etapa: rechazado HTTP ${error.status}" + (codigo?.let { " ($it)" } ?: ""))
                val mensaje = when {
                    codigo == "invalid_identity" -> textoApp(R.string.base_fa6693eacd, "Google no pudo validar el acceso. Vuelve a intentarlo.")
                    codigo == "invalid_challenge" -> textoApp(R.string.base_9cab7b6d09, "El intento de acceso ha caducado. Vuelve a intentarlo.")
                    error.status == 429 -> "Demasiados intentos. Espera un momento y vuelve a intentarlo."
                    else -> textoApp(R.string.base_cf3440fa5f, "No se pudo iniciar sesión. Inténtalo de nuevo.")
                }
                avisar(mensaje)
            } catch (error: CuentaRespuestaInvalidaException) {
                diagnostico(if (intercambioIniciado) "intercambio: respuesta no válida" else "desafío: respuesta no válida")
                avisar(textoApp(R.string.base_f218c07a7a, "El servicio devolvió una respuesta no válida. Inténtalo de nuevo."))
            } catch (error: IOException) {
                diagnostico(if (intercambioIniciado) "intercambio: error de red" else "desafío: error de red")
                avisar(textoApp(R.string.base_4d4f8f0daf, "No hay conexión para iniciar sesión. Inténtalo de nuevo."))
            } catch (error: Exception) {
                diagnostico("acceso: error inesperado")
                avisar(textoApp(R.string.base_cf3440fa5f, "No se pudo iniciar sesión. Inténtalo de nuevo."))
            } finally {
                terminarOperacion()
            }
        }
    }

    fun guardarNombre(nombre: String) {
        val servicio = api ?: return
        val almacen = sesiones ?: return
        val sesion = token ?: return
        if (_uiState.value.usuario == null || _uiState.value.ocupada) return
        val limpio = nombre.trim()
        if (limpio.isEmpty() || limpio.codePointCount(0, limpio.length) > 30 ||
            limpio.any { it <= '\u001f' || it == '\u007f' }
        ) {
            avisar(textoApp(R.string.base_006418c500, "Introduce un nombre válido de hasta 30 caracteres."))
            return
        }
        if (!comenzarOperacion()) return
        viewModelScope.launch {
            try {
                val usuario = servicio.guardarNombre(sesion, limpio)
                _uiState.update { it.copy(usuario = usuario, nombreGuardadoVersion = it.nombreGuardadoVersion + 1) }
            } catch (error: CancellationException) {
                throw error
            } catch (error: CuentaApiException) {
                if (error.status == 401) invalidarSesion(almacen)
                else avisar(textoApp(R.string.base_8212eb4e85, "No se pudo guardar el nombre. Inténtalo de nuevo."))
            } catch (error: CuentaRespuestaInvalidaException) {
                avisar(textoApp(R.string.base_f218c07a7a, "El servicio devolvió una respuesta no válida. Inténtalo de nuevo."))
            } catch (error: IOException) {
                avisar(textoApp(R.string.base_fee57f47f4, "No hay conexión para guardar el nombre. Inténtalo de nuevo."))
            } catch (error: Exception) {
                avisar(textoApp(R.string.base_8212eb4e85, "No se pudo guardar el nombre. Inténtalo de nuevo."))
            } finally {
                terminarOperacion()
            }
        }
    }

    fun vincularGoogle(obtenerIdToken: suspend (String) -> String?) {
        val servicio = api ?: return
        val almacen = sesiones ?: return
        val sesion = token ?: return
        val usuarioActual = _uiState.value.usuario ?: return
        if (!comenzarOperacion()) return
        viewModelScope.launch {
            try {
                val desafio = servicio.desafioVincularGoogle(sesion)
                val idToken = obtenerIdToken(desafio.nonce)
                if (idToken == null) {
                    avisar(textoApp(R.string.base_c99cd3ed1c, "No se completó la vinculación con Google."))
                    return@launch
                }
                val usuario = servicio.vincularGoogle(sesion, desafio.challengeId, idToken)
                if (usuario.id != usuarioActual.id) throw CuentaRespuestaInvalidaException()
                _uiState.update { it.copy(usuario = usuario) }
                avisar(textoApp(R.string.base_1b79c45a9e, "Google se vinculó a tu cuenta."))
            } catch (error: CancellationException) {
                throw error
            } catch (error: CuentaGoogleException) {
                avisar(error.message ?: textoApp(R.string.base_cfa04dc2c7, "No se pudo vincular Google. Inténtalo de nuevo."))
            } catch (error: CuentaApiException) {
                when {
                    error.status == 401 && error.code == "unauthorized" -> invalidarSesion(almacen)
                    error.status == 409 && error.code == "identity_in_use" ->
                        avisar(textoApp(R.string.base_3c5df4383d, "Esta cuenta de Google ya está vinculada a otra cuenta."))
                    error.code == "invalid_challenge" -> avisar(textoApp(R.string.base_0c938e5883, "El intento de vinculación ha caducado. Inténtalo de nuevo."))
                    error.code == "invalid_identity" -> avisar(textoApp(R.string.base_d6498c9c86, "Google no pudo validar el acceso. Inténtalo de nuevo."))
                    else -> avisar(textoApp(R.string.base_cfa04dc2c7, "No se pudo vincular Google. Inténtalo de nuevo."))
                }
            } catch (error: CuentaRespuestaInvalidaException) {
                avisar(textoApp(R.string.base_f218c07a7a, "El servicio devolvió una respuesta no válida. Inténtalo de nuevo."))
            } catch (error: IOException) {
                avisar(textoApp(R.string.base_d5c8c698e6, "No hay conexión para vincular Google. Inténtalo de nuevo."))
            } catch (error: Exception) {
                avisar(textoApp(R.string.base_cfa04dc2c7, "No se pudo vincular Google. Inténtalo de nuevo."))
            } finally {
                terminarOperacion()
            }
        }
    }

    fun cerrarSesion() {
        val servicio = api ?: return
        val almacen = sesiones ?: return
        val sesion = token ?: return
        if (_uiState.value.usuario == null || !comenzarOperacion()) return
        viewModelScope.launch {
            try {
                try {
                    servicio.cerrarSesion(sesion)
                } catch (error: CuentaApiException) {
                    if (error.status != 401) throw error
                }
                withContext(NonCancellable) {
                    token = null
                    borradoPendiente = true
                    restauracionPendiente = true
                    _uiState.update { it.copy(usuario = null) }
                    try {
                        borrarSesionLocal(almacen)
                    } finally {
                        try {
                            limpiarCredencial()
                        } catch (_: Exception) {
                            // La limpieza del proveedor no afecta el cierre en el servidor.
                        }
                    }
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: IOException) {
                avisar(textoApp(R.string.base_26277652a1, "No hay conexión para cerrar sesión. Inténtalo de nuevo."))
            } catch (error: Exception) {
                avisar(textoApp(R.string.base_e4ca12d07b, "No se pudo cerrar sesión. Inténtalo de nuevo."))
            } finally {
                terminarOperacion()
            }
        }
    }

    private suspend fun invalidarSesion(almacen: CuentaSessionStore) {
        token = null
        borradoPendiente = true
        restauracionPendiente = true
        _uiState.update { it.copy(usuario = null) }
        borrarSesionLocal(almacen)
    }

    private suspend fun borrarSesionLocal(almacen: CuentaSessionStore) {
        try {
            almacen.borrar()
            borradoPendiente = false
            restauracionPendiente = false
            avisar(textoApp(R.string.base_00c7a9ccd1, "Tu sesión se cerró. Puedes iniciar sesión de nuevo."))
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            restauracionPendiente = true
            falloRestauracion(textoApp(R.string.base_e0c03e6bb9, "No se pudo eliminar la sesión guardada. Inténtalo de nuevo."))
        }
    }

    private fun comenzarOperacion(): Boolean {
        if (_uiState.value.ocupada) return false
        _uiState.update { it.copy(ocupada = true, aviso = null, permiteReintentar = false) }
        return true
    }

    private fun terminarOperacion() {
        _uiState.update { it.copy(ocupada = false) }
    }

    private fun falloRestauracion(mensaje: String) {
        _uiState.update { it.copy(usuario = null, aviso = mensaje, permiteReintentar = true) }
    }

    private fun avisar(mensaje: String) {
        _uiState.update { it.copy(aviso = mensaje, permiteReintentar = false) }
    }
}
