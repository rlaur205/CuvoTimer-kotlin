package org.example.project.platform

import android.app.Activity
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class GuardadoTextoViewModel : ViewModel() {
    internal var pendiente: Pair<TextoExportable, (Result<Boolean>) -> Unit>? = null
}

@Composable
fun rememberGuardarTextoExportable(): GuardarTextoExportable {
    val resolver = LocalContext.current.contentResolver
    val scope = rememberCoroutineScope()
    val estado = viewModel { GuardadoTextoViewModel() }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { resultado ->
        val (archivo, responder) = estado.pendiente ?: return@rememberLauncherForActivityResult
        estado.pendiente = null
        val uri = resultado.data?.data
        if (resultado.resultCode != Activity.RESULT_OK || uri == null) {
            responder(Result.success(false))
        } else {
            scope.launch {
                try {
                    withContext(Dispatchers.IO) {
                        val salida = resolver.openOutputStream(uri, "wt")
                            ?: error("No se pudo abrir el archivo de destino.")
                        salida.bufferedWriter(Charsets.UTF_8).use { it.write(archivo.contenido) }
                    }
                    responder(Result.success(true))
                } catch (cancelado: CancellationException) {
                    throw cancelado
                } catch (error: Exception) {
                    responder(Result.failure(error))
                }
            }
        }
    }
    return remember(launcher, estado) {
        { archivo, responder ->
            if (estado.pendiente != null) {
                responder(Result.failure(IllegalStateException("Ya hay un archivo pendiente de guardar.")))
            } else {
                estado.pendiente = archivo to responder
                try {
                    launcher.launch(Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                        addCategory(Intent.CATEGORY_OPENABLE)
                        type = archivo.mime
                        putExtra(Intent.EXTRA_TITLE, archivo.nombre)
                    })
                } catch (error: Exception) {
                    estado.pendiente = null
                    responder(Result.failure(error))
                }
            }
        }
    }
}
