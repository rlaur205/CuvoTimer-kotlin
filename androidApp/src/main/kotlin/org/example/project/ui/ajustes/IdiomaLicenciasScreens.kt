package org.example.project.ui.ajustes

import org.example.project.platform.textoApp
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.R
import org.example.project.model.IdiomaAjuste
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
fun IdiomaSelectorSheet(
    idiomaActual: IdiomaAjuste,
    onSelect: (IdiomaAjuste) -> Unit,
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
                androidx.compose.material3.BottomSheetDefaults.DragHandle()
            }
        },
    ) {
        IdiomaSelectorContent(idiomaActual, onSelect, onDismiss)
    }
}

@Composable
fun IdiomaSelectorContent(
    idiomaActual: IdiomaAjuste,
    onSelect: (IdiomaAjuste) -> Unit,
    onDismiss: () -> Unit,
) {
    val tema = LocalTemaApp.current
    val retro = LocalModoRetro.current

    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            if (retro) BrutalPillTag(texto = textoApp(R.string.base_5c3e641b77, "IDIOMA")) else Text(
                if (tema.esTicket || tema.esPlano) textoApp(R.string.base_d62a3259ec, "Idioma").uppercase() else textoApp(R.string.base_d62a3259ec, "Idioma"),
                color = tema.texto,
                fontFamily = if (tema.esTicket) FuenteTicket else if (tema.esPlano) FuentePlano else FontFamily.Default,
                fontSize = if (tema.esTicket || tema.esPlano) 22.sp else 18.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.weight(1f))
            TextButton(onClick = onDismiss) {
                Text(if (retro) textoApp(R.string.base_81c3320691, "LISTO") else textoApp(R.string.base_8ddd8d8839, "Listo"), color = tema.acento, fontWeight = FontWeight.Bold)
            }
        }

        AdaptiveCard(radius = 16.dp) {
            IdiomaAjuste.entries.forEachIndexed { idx, idioma ->
                val selected = idioma == idiomaActual
                val rowBg = when {
                    selected && retro -> tema.rellenoInvertido
                    selected && tema.esTerminal -> tema.terminalElevado
                    selected && tema.esDiario -> tema.diarioCobaltoFondo
                    selected && tema.esTicket -> tema.ticketIndigoFondo
                    selected && tema.esArcade -> tema.arcadeCianFondo
                    selected && tema.esPlano -> tema.planoCapaFondo(tema.planoCian)
                    else -> tema.superficie
                }
                val fg = if (selected && retro) tema.textoInvertido else tema.texto
                val subFg = if (selected && retro) tema.textoInvertido.copy(alpha = 0.78f) else tema.textoSecundario

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(rowBg)
                        .clickable { onSelect(idioma) }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(nombreIdioma(idioma), color = fg, fontSize = 15.sp, fontWeight = if (retro) FontWeight.ExtraBold else FontWeight.SemiBold)
                        if (idioma == IdiomaAjuste.SISTEMA) Text(textoApp(R.string.base_idioma_sistema_detalle, "Usa el idioma del dispositivo"), color = subFg, fontSize = 12.sp)
                    }
                    if (selected) {
                        Icon(AppIcons.Check, textoApp(R.string.base_e553553741, "Seleccionado"), tint = if (retro) tema.textoInvertido else tema.acento, modifier = Modifier.size(16.dp))
                    }
                }
                if (idx < IdiomaAjuste.entries.lastIndex) {
                    if (tema.esTicket) {
                        TicketDivisorPunteado()
                    } else if (tema.esArcade) {
                        ArcadeDivisorPellets()
                    } else if (tema.esPlano) {
                        PlanoDivisorTecnico()
                    } else {
                        HorizontalDivider(color = if (tema.esTerminal) tema.terminalDivisorSuave else if (tema.esDiario) tema.diarioReglaSuave else tema.linea.copy(alpha = if (retro) 0.18f else 0.45f))
                    }
                }
            }
        }

    }
}

internal fun nombreIdioma(idioma: IdiomaAjuste): String =
    if (idioma == IdiomaAjuste.SISTEMA) textoApp(R.string.base_idioma_sistema, "Sistema") else idioma.nombre

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LicenciasSheet(onDismiss: () -> Unit) {
    val tema = LocalTemaApp.current
    val retro = LocalModoRetro.current
    val context = LocalContext.current
    val licencias = remember(context) {
        listOf(R.raw.cubing_mpl2, R.raw.nunito_ofl, R.raw.jost_ofl, R.raw.barlow_ofl).map { recurso ->
            context.resources.openRawResource(recurso).bufferedReader().use { it.readText() }
        }
    }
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
                androidx.compose.material3.BottomSheetDefaults.DragHandle()
            }
        },
    ) {
        Column(modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
                if (retro) BrutalPillTag(texto = textoApp(R.string.base_7b10c717e6, "LICENCIAS DE TERCEROS")) else Text(
                    if (tema.esArcade || tema.esTicket || tema.esPlano) textoApp(R.string.base_361116e169, "Licencias de terceros").uppercase() else textoApp(R.string.base_361116e169, "Licencias de terceros"),
                    color = tema.texto,
                    fontFamily = when {
                        tema.esArcade -> FuenteArcade
                        tema.esTicket -> FuenteTicket
                        tema.esPlano -> FuentePlano
                        else -> FontFamily.Default
                    },
                    fontSize = if (tema.esTicket || tema.esPlano) 22.sp else 18.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.weight(1f))
                TextButton(onClick = onDismiss) {
                    Text(if (retro) textoApp(R.string.base_81c3320691, "LISTO") else textoApp(R.string.base_8ddd8d8839, "Listo"), color = tema.acento, fontWeight = FontWeight.Bold)
                }
            }
            licencias.forEach { licencia ->
                Text(licencia, color = tema.texto, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 20.dp))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun IdiomaPreview() {
    TimeCuberTheme(TemaVisual.RetroClaro) {
        Column(modifier = Modifier.background(TemaVisual.RetroClaro.fondo).padding(top = 12.dp)) {
            IdiomaSelectorContent(IdiomaAjuste.SISTEMA, {}, {})
        }
    }
}
