package org.example.project.ui.ajustes

import org.example.project.R
import org.example.project.platform.textoApp
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import org.example.project.theme.LocalMonoFont
import org.example.project.theme.LocalTemaApp
import org.example.project.ui.arcade.arcadeCian
import org.example.project.ui.arcade.arcadeSuperficieProfunda
import org.example.project.ui.diario.DiarioDragHandle
import org.example.project.ui.icons.AppIcons
import org.example.project.ui.terminal.TerminalToolbarTextButton
import org.example.project.ui.terminal.terminalDivisorSuave
import org.example.project.ui.terminal.terminalOro
import org.example.project.ui.ticket.ticketBorde
import org.example.project.ui.plano.planoBorde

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
                        onSuccess = { if (it) textoApp(R.string.base_327f9e04ae, "Archivo exportado.") else null },
                        onFailure = { textoApp(R.string.base_fmt_guardar_archivo_error, "No se pudo guardar el archivo. %1\$s", it.message.orEmpty()) },
                    )
                }
            } catch (cancelado: CancellationException) {
                throw cancelado
            } catch (error: Exception) {
                ocupado = false
                mensaje = textoApp(R.string.base_fmt_preparar_archivo_error, "No se pudo preparar el archivo. %1\$s", error.message.orEmpty())
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = RoundedCornerShape(if (tema.esTerminal || tema.esArcade) 0.dp else if (tema.esPlano) 8.dp else if (tema.esDiario) 12.dp else if (tema.esTicket) 16.dp else 28.dp),
        containerColor = if (tema.esTerminal || tema.esDiario || tema.esTicket || tema.esArcade || tema.esPlano) tema.fondo else tema.superficie,
        contentColor = tema.texto,
        dragHandle = {
            if (tema.esTerminal || tema.esArcade) {
                Box(
                    Modifier.fillMaxWidth().background(if (tema.esArcade) tema.arcadeSuperficieProfunda else tema.superficie).padding(vertical = 10.dp),
                    contentAlignment = androidx.compose.ui.Alignment.Center,
                ) {
                    Box(Modifier.size(40.dp, 4.dp).background(if (tema.esArcade) tema.arcadeCian else tema.linea))
                }
            } else if (tema.esTicket || tema.esPlano) {
                Box(
                    Modifier.fillMaxWidth().background(tema.fondo).padding(vertical = 10.dp),
                    contentAlignment = androidx.compose.ui.Alignment.Center,
                ) {
                    Box(Modifier.size(40.dp, 4.dp).background(if (tema.esPlano) tema.planoBorde else tema.ticketBorde, RoundedCornerShape(2.dp)))
                }
            } else if (tema.esDiario) {
                DiarioDragHandle()
            } else {
                BottomSheetDefaults.DragHandle()
            }
        },
    ) {
        if (tema.esTerminal) {
            val mono = LocalMonoFont.current
            Column(
                Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).background(tema.fondo).padding(bottom = 24.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().height(46.dp).background(tema.superficie),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                ) {
                    Text(
                        textoApp(R.string.base_8c1e61c21a, "Exportar tiempos"),
                        fontFamily = mono,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = tema.texto,
                        modifier = Modifier.weight(1f).padding(horizontal = 14.dp),
                    )
                    Box(Modifier.size(1.dp, 46.dp).background(tema.linea))
                    TerminalToolbarTextButton(textoApp(R.string.base_92eb39a140, "Cerrar"), onDismiss, tint = tema.acento)
                }
                HorizontalDivider(color = tema.linea)
                Text(
                    text = if (total == 0) textoApp(R.string.base_9d48637cc1, "No hay tiempos para exportar.") else textoApp(R.string.base_fmt_historial_completo, "Historial completo de %1\$s tiempos", total),
                    fontFamily = mono,
                    fontSize = 12.sp,
                    color = tema.textoSecundario,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                )
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp).border(1.dp, tema.linea).background(tema.superficie),
                ) {
                    val opciones = listOf(
                        Triple(textoApp(R.string.base_e69f3863aa, "csTimer · JSON (.txt)"), total > 0 && !ocupado) {
                            exportar(FormatoExportacion.CS_TIMER, "CuvoTimer-csTimer.txt", "text/plain")
                        },
                        Triple(textoApp(R.string.base_bae01aa1e3, "Hoja de cálculo · CSV"), total > 0 && !ocupado) {
                            exportar(FormatoExportacion.CSV, "CuvoTimer-tiempos.csv", "text/csv")
                        },
                        Triple(textoApp(R.string.base_f0f6df0db8, "Respaldo Twisty Timer · CSV (.txt)"), total > omitidos && !ocupado) {
                            exportar(FormatoExportacion.TWISTY_TIMER, "CuvoTimer-TwistyTimer.txt", "text/plain")
                        },
                    )
                    opciones.forEachIndexed { idx, (label, habilitado, accion) ->
                        if (idx > 0) HorizontalDivider(color = tema.terminalDivisorSuave)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = habilitado, onClick = accion)
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = label,
                                fontFamily = mono,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (habilitado) tema.texto else tema.textoTerciario,
                                modifier = Modifier.weight(1f),
                            )
                            Icon(
                                imageVector = AppIcons.ChevronRight,
                                contentDescription = null,
                                tint = if (habilitado) tema.acento else tema.textoTerciario,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
                if (omitidos > 0) {
                    Text(
                        text = textoApp(R.string.base_fmt_tiempos_omitidos, "El respaldo de Twisty Timer omite %1\$s tiempos de puzzles incompatibles.", omitidos),
                        fontFamily = mono,
                        fontSize = 11.5.sp,
                        color = tema.terminalOro,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    )
                }
                mensaje?.let {
                    Text(
                        text = it,
                        fontFamily = mono,
                        fontSize = 12.sp,
                        color = tema.acento,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    )
                }
            }
            return@ModalBottomSheet
        }
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(textoApp(R.string.base_8c1e61c21a, "Exportar tiempos"), fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(if (total == 0) textoApp(R.string.base_9d48637cc1, "No hay tiempos para exportar.") else textoApp(R.string.base_fmt_historial_completo, "Historial completo de %1\$s tiempos", total))
            TextButton(
                enabled = total > 0 && !ocupado,
                onClick = { exportar(FormatoExportacion.CS_TIMER, "CuvoTimer-csTimer.txt", "text/plain") },
            ) { Text(textoApp(R.string.base_e69f3863aa, "csTimer · JSON (.txt)")) }
            TextButton(
                enabled = total > 0 && !ocupado,
                onClick = { exportar(FormatoExportacion.CSV, "CuvoTimer-tiempos.csv", "text/csv") },
            ) { Text(textoApp(R.string.base_bae01aa1e3, "Hoja de cálculo · CSV")) }
            TextButton(
                enabled = total > omitidos && !ocupado,
                onClick = { exportar(FormatoExportacion.TWISTY_TIMER, "CuvoTimer-TwistyTimer.txt", "text/plain") },
            ) { Text(textoApp(R.string.base_f0f6df0db8, "Respaldo Twisty Timer · CSV (.txt)")) }
            if (omitidos > 0) Text(textoApp(R.string.base_fmt_tiempos_omitidos, "El respaldo de Twisty Timer omite %1\$s tiempos de puzzles incompatibles.", omitidos))
            mensaje?.let { Text(it, color = tema.textoSecundario) }
            TextButton(onClick = onDismiss) { Text(textoApp(R.string.base_92eb39a140, "Cerrar")) }
        }
    }
}
