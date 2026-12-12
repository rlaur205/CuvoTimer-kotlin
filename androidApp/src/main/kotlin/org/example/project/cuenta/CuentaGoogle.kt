package org.example.project.cuenta

import android.content.Context
import android.content.MutableContextWrapper
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.ClearCredentialException
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import kotlinx.coroutines.withTimeoutOrNull
import org.example.project.BuildConfig
import org.example.project.R
import org.example.project.platform.textoApp

internal class CuentaGoogleException(message: String, cause: Throwable? = null) : Exception(message, cause)

internal fun diagnosticarCuenta(mensaje: String) {
    if (BuildConfig.DEBUG) Log.d("CuvoCuenta", mensaje)
}

internal suspend fun limpiarCredencialGoogle(context: Context) {
    try {
        withTimeoutOrNull(3_000L) {
            CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
        }
    } catch (_: ClearCredentialException) {
        diagnosticarCuenta("cierre: el selector no pudo limpiar su estado")
    }
}

internal suspend fun obtenerTokenGoogle(context: Context, webClientId: String, nonce: String): String? {
    if (webClientId.isBlank()) {
        throw CuentaGoogleException(textoApp(R.string.base_google_sin_configurar, "El inicio de sesión con Google aún no está configurado."))
    }
    if (nonce.isBlank()) {
        throw CuentaGoogleException(textoApp(R.string.base_google_preparar_error, "No se pudo preparar el inicio de sesión con Google."))
    }

    val option = GetSignInWithGoogleOption.Builder(webClientId)
        .setNonce(nonce)
        .build()
    val request = GetCredentialRequest.Builder().addCredentialOption(option).build()
    diagnosticarCuenta("selector: iniciado")
    val credential = try {
        CredentialManager.create(context.applicationContext)
            .getCredential(MutableContextWrapper(context), request).credential
    } catch (_: GetCredentialCancellationException) {
        diagnosticarCuenta("selector: cancelado")
        return null
    } catch (error: NoCredentialException) {
        diagnosticarCuenta("selector: sin credenciales")
        throw CuentaGoogleException(textoApp(R.string.base_google_sin_cuenta, "Añade una cuenta de Google en el dispositivo y vuelve a intentarlo."), error)
    } catch (error: GetCredentialException) {
        diagnosticarCuenta("selector: error de credenciales")
        throw CuentaGoogleException(textoApp(R.string.base_google_inicio_error, "No se pudo iniciar sesión con Google. Inténtalo de nuevo."), error)
    }

    if (credential !is CustomCredential || credential.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
        diagnosticarCuenta("selector: credencial no válida")
        throw CuentaGoogleException(textoApp(R.string.base_google_credencial_invalida, "Google devolvió una credencial no válida."))
    }
    return try {
        GoogleIdTokenCredential.createFrom(credential.data).idToken.takeIf { it.isNotBlank() }
            ?: throw CuentaGoogleException(textoApp(R.string.base_google_credencial_invalida, "Google devolvió una credencial no válida."))
    } catch (error: GoogleIdTokenParsingException) {
        diagnosticarCuenta("selector: respuesta no válida")
        throw CuentaGoogleException(textoApp(R.string.base_google_credencial_invalida, "Google devolvió una credencial no válida."), error)
    }
}
