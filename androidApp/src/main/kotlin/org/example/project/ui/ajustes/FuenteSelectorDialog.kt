package org.example.project.ui.ajustes

import org.example.project.R
import org.example.project.platform.textoApp
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.model.FuenteAjuste
import org.example.project.model.FuenteScrambleAjuste
import org.example.project.model.FuenteTimerAjuste
import org.example.project.theme.FuenteArcade
import org.example.project.theme.FuenteTicket
import org.example.project.theme.LocalModoRetro
import org.example.project.theme.LocalMonoFont
import org.example.project.theme.LocalTemaApp
import org.example.project.ui.ticket.TicketDivisorPunteado
import org.example.project.ui.ticket.ticketBorde
import org.example.project.ui.ticket.ticketIndigoFondo
import org.example.project.ui.arcade.ArcadeDivisorPellets
import org.example.project.ui.arcade.arcadeCian
import org.example.project.ui.arcade.arcadeCianFondo
import org.example.project.ui.arcade.arcadeSuperficieProfunda
import org.example.project.ui.diario.DiarioDragHandle
import org.example.project.ui.diario.diarioCobaltoFondo
import org.example.project.ui.diario.diarioReglaSuave
import org.example.project.theme.TemaVisual
import org.example.project.theme.estiloCronometro
import org.example.project.theme.familiaTitulos
import org.example.project.ui.components.AdaptiveCard
import org.example.project.ui.components.BrutalPillTag
import org.example.project.ui.components.TimeCuberTheme
import org.example.project.ui.icons.AppIcons
import org.example.project.ui.terminal.terminalDivisorSuave
import org.example.project.ui.terminal.terminalElevado
import org.example.project.ui.plano.PlanoDivisorTecnico
import org.example.project.ui.plano.planoBorde
import org.example.project.ui.plano.planoCapaFondo
import org.example.project.ui.plano.planoCian
import org.example.project.theme.FuentePlano

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <F : FuenteAjuste> FuenteSelectorSheet(
    titulo: String,
    opciones: List<F>,
    seleccion: F,
    ejemplo: String,
    onSelect: (F) -> Unit,
    onDismiss: () -> Unit,
) {
    val tema = LocalTemaApp.current
    val retro = LocalModoRetro.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = RoundedCornerShape(if (tema.esTerminal || tema.esArcade) 0.dp else if (tema.esPlano) 8.dp else if (tema.esDiario) 12.dp else if (tema.esTicket) 16.dp else 28.dp),
        containerColor = if (retro || tema.esTerminal || tema.esDiario || tema.esTicket || tema.esArcade || tema.esPlano) tema.fondo else tema.superficie,
        contentColor = tema.texto,
        dragHandle = {
            if (tema.esTerminal || tema.esArcade) {
                Box(
                    Modifier.fillMaxWidth().background(if (tema.esArcade) tema.arcadeSuperficieProfunda else tema.superficie).padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(Modifier.size(40.dp, 4.dp).background(if (tema.esArcade) tema.arcadeCian else tema.linea))
                }
            } else if (tema.esTicket || tema.esPlano) {
                Box(
                    Modifier.fillMaxWidth().background(tema.fondo).padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center,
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
        FuenteSelectorContent(
            titulo = titulo,
            opciones = opciones,
            seleccion = seleccion,
            ejemplo = ejemplo,
            onSelect = {
                onSelect(it)
                onDismiss()
            },
            onDismiss = onDismiss,
        )
    }
}

@Composable
fun <F : FuenteAjuste> FuenteSelectorContent(
    titulo: String,
    opciones: List<F>,
    seleccion: F,
    ejemplo: String,
    onSelect: (F) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    val retro = LocalModoRetro.current

    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = 18.dp).padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            if (retro) {
                BrutalPillTag(texto = titulo)
                Spacer(Modifier.weight(1f))
            } else {
                Text(
                    if (tema.esArcade || tema.esTicket || tema.esPlano) titulo.uppercase() else titulo,
                    Modifier.weight(1f),
                    color = tema.texto,
                    fontSize = if (tema.esArcade) 19.sp else 22.sp,
                    fontFamily = when {
                        tema.esArcade -> FuenteArcade
                        tema.esTicket -> FuenteTicket
                        tema.esPlano -> FuentePlano
                        else -> tema.familiaTitulos
                    },
                    fontWeight = FontWeight.Bold,
                )
            }
            TextButton(onClick = onDismiss) {
                Text(if (retro) textoApp(R.string.base_73a3ed0d9b, "CERRAR") else textoApp(R.string.base_92eb39a140, "Cerrar"), color = tema.acento, fontWeight = FontWeight.Bold)
            }
        }

        AdaptiveCard(radius = 16.dp) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp),
                contentPadding = PaddingValues(vertical = 4.dp),
            ) {
                itemsIndexed(opciones, key = { _, o -> o.id }) { idx, opcion ->
                    val active = opcion == seleccion
                    val rowBg = when {
                        active && retro -> tema.rellenoInvertido
                        active && tema.esTerminal -> tema.terminalElevado
                        active && tema.esDiario -> tema.diarioCobaltoFondo
                        active && tema.esTicket -> tema.ticketIndigoFondo
                        active && tema.esArcade -> tema.arcadeCianFondo
                        active && tema.esPlano -> tema.planoCapaFondo(tema.planoCian)
                        active -> tema.acento.copy(alpha = .10f)
                        else -> tema.superficie
                    }
                    val titleFg = if (active && retro) tema.textoInvertido else tema.texto
                    val sampleFg = if (active && retro) tema.textoInvertido.copy(alpha = 0.85f) else tema.textoSecundario

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(rowBg)
                            .clickable { onSelect(opcion) }
                            .padding(horizontal = 16.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        val monoFont = LocalMonoFont.current
                        val estiloMuestra = if (opcion is FuenteTimerAjuste) {
                            opcion.estiloCronometro(tema, 20f, monoFont)
                        } else opcion.textStyle(sizeSp = 14f, monoFontOverride = monoFont)
                        Text(
                            text = nombreFuente(opcion),
                            style = opcion.textStyle(sizeSp = 15f, monoFontOverride = monoFont),
                            color = titleFg,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Text(ejemplo, style = estiloMuestra, color = sampleFg, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        if (active) {
                            Icon(
                                imageVector = AppIcons.Check,
                                contentDescription = textoApp(R.string.base_e553553741, "Seleccionado"),
                                tint = if (retro) tema.textoInvertido else tema.acento,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                    if (idx < opciones.lastIndex) {
                        if (tema.esTicket) {
                            TicketDivisorPunteado()
                        } else if (tema.esArcade) {
                            ArcadeDivisorPellets()
                        } else if (tema.esPlano) {
                            PlanoDivisorTecnico()
                        } else {
                            HorizontalDivider(
                                color = if (tema.esTerminal) tema.terminalDivisorSuave else if (tema.esDiario) tema.diarioReglaSuave else tema.linea.copy(alpha = if (retro) 0.16f else 0.45f),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun FuenteSelectorPreview() {
    TimeCuberTheme(TemaVisual.RetroClaro) {
        Column(modifier = Modifier.background(TemaVisual.RetroClaro.fondo).padding(top = 12.dp)) {
            FuenteSelectorContent(textoApp(R.string.base_2354b5dc51, "Fuente del scramble"), FuenteScrambleAjuste.entries, FuenteScrambleAjuste.PREDETERMINADO, "R U2 F′", {}, {})
        }
    }
}
