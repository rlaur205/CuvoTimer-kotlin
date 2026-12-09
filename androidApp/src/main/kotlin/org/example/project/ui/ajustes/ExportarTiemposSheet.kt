package org.example.project.ui.ajustes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.example.project.domain.exportacion.ExportadorTiempos
import org.example.project.domain.exportacion.FormatoExportacion
import org.example.project.model.Sesion
import org.example.project.platform.GuardarTextoExportable
import org.example.project.platform.TextoExportable
import org.example.project.theme.LocalTemaApp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportarTiemposSheet(
    sesiones: List<Sesion>,
    guardar: GuardarTextoExportable,
    onDismiss: () -> Unit,
) {
    val tema = LocalTemaApp.current
    val scope = rememberCoroutineScope()
    val total = sesiones.sumOf { it.tiempos.size }
    val omitidos = ExportadorTiempos.cantidadOmitidaTwistyTimer(sesiones)
    var ocupado by remember { mutableStateOf(false) }
    var mensaje by remember { mutableStateOf<String?>(null) }

    fun exportar(formato: FormatoExportacion, nombre: String, mime: String) {
        ocupado = true
        mensaje = null
        scope.launch {
            try {
                val contenido = withContext(Dispatchers.Default) { ExportadorTiempos.generar(formato, sesiones) }
                guardar(TextoExportable(nombre, mime, contenido)) { resultado ->
                    ocupado = false
                    mensaje = resultado.fold(
                        onSuccess = { if (it) "Archivo exportado." else null },
                        onFailure = { "No se pudo guardar el archivo. ${it.message.orEmpty()}" },
                    )
                }
            } catch (cancelado: CancellationException) {
                throw cancelado
            } catch (error: Exception) {
                ocupado = false
                mensaje = "No se pudo preparar el archivo. ${error.message.orEmpty()}"
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = tema.superficie,
        contentColor = tema.texto,
    ) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text("Exportar tiempos", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(if (total == 0) "No hay tiempos para exportar." else "Historial completo de $total tiempos")
            TextButton(
                enabled = total > 0 && !ocupado,
                onClick = { exportar(FormatoExportacion.CS_TIMER, "CuvoTimer-csTimer.txt", "text/plain") },
            ) { Text("csTimer · JSON (.txt)") }
            TextButton(
                enabled = total > 0 && !ocupado,
                onClick = { exportar(FormatoExportacion.CSV, "CuvoTimer-tiempos.csv", "text/csv") },
            ) { Text("Hoja de cálculo · CSV") }
            TextButton(
                enabled = total > omitidos && !ocupado,
                onClick = { exportar(FormatoExportacion.TWISTY_TIMER, "CuvoTimer-TwistyTimer.txt", "text/plain") },
            ) { Text("Respaldo Twisty Timer · CSV (.txt)") }
            if (omitidos > 0) Text("El respaldo de Twisty Timer omite $omitidos tiempos de puzzles incompatibles.")
            mensaje?.let { Text(it, color = tema.textoSecundario) }
            TextButton(onClick = onDismiss) { Text("Cerrar") }
        }
    }
}
