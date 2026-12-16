package org.example.project.ui.cronometro

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.R
import org.example.project.model.FuenteScrambleAjuste
import org.example.project.platform.textoApp
import org.example.project.ui.arcade.colorearScrambleArcade
import org.example.project.theme.LocalMonoFont
import org.example.project.theme.LocalTemaApp
import org.example.project.ui.diario.colorearScrambleDiario
import org.example.project.ui.ticket.colorearScrambleTicket
import org.example.project.ui.ticket.ticketBorde
import org.example.project.ui.plano.colorearScramblePlano
import org.example.project.ui.plano.planoBorde
import org.example.project.ui.icons.ScrambleDiagramaCanvas
import org.example.project.ui.plumon.marcoPlumon
import org.example.project.viewmodel.EstadoScramble
import org.example.project.viewmodel.RubikUiState

@Composable
internal fun MezclaDiseno(state: RubikUiState, onReintentar: () -> Unit) {
    val tema = LocalTemaApp.current
    when (state.estadoScramble) {
        EstadoScramble.LISTO -> {
            MezclaCronometroDesplazable(state.scrambleActual) {
                TextoMezclaDiseno(state)
            }
        }
        EstadoScramble.ERROR -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(textoApp(R.string.practica_no_se_pudo_generar_la_mezcla_92453, "No se pudo generar la mezcla."), color = tema.texto)
            TextButton(onClick = onReintentar) {
                Text(textoApp(R.string.practica_reintentar_17965, "Reintentar"), color = tema.acento)
            }
        }
        EstadoScramble.PREPARANDO -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp, color = tema.acento)
            Text(textoApp(R.string.practica_preparando_mezcla_e8da3, "Preparando mezcla…"), color = tema.textoSecundario, fontSize = 13.sp)
        }
    }
}

@Composable
internal fun MezclaCronometroDesplazable(scramble: String, contenido: @Composable () -> Unit) {
    key(scramble) {
        SelectionContainer(
            modifier = Modifier.heightIn(max = 116.dp).verticalScroll(rememberScrollState()),
            content = contenido,
        )
    }
}

@Composable
internal fun TextoMezclaDiseno(state: RubikUiState) {
    val tema = LocalTemaApp.current
    val ajustes = state.ajustes
    val tamano = ajustes.tamanoScramble.tamanoFuenteAjustado(state.sesionActual.categoria)
    if (tema.esDiario) {
        Text(
            colorearScrambleDiario(state.scrambleActual, tema),
            textAlign = TextAlign.Center,
            style = ajustes.fuenteScramble.textStyle(
                sizeSp = tamano,
                weightOverride = FontWeight.Bold,
                monoFontOverride = LocalMonoFont.current,
            ).copy(lineHeight = (tamano * 1.35).sp),
        )
        return
    }
    if (tema.esArcade) {
        Text(
            colorearScrambleArcade(state.scrambleActual, tema),
            textAlign = TextAlign.Center,
            style = ajustes.fuenteScramble.textStyle(
                sizeSp = tamano,
                weightOverride = FontWeight.Bold,
                monoFontOverride = LocalMonoFont.current,
            ).copy(lineHeight = (tamano * 1.35).sp),
        )
        return
    }
    if (tema.esTicket) {
        Text(
            colorearScrambleTicket(state.scrambleActual, tema),
            textAlign = TextAlign.Center,
            style = ajustes.fuenteScramble.textStyle(
                sizeSp = tamano,
                weightOverride = FontWeight.Bold,
                monoFontOverride = LocalMonoFont.current,
            ).copy(lineHeight = (tamano * 1.35).sp),
        )
        return
    }
    if (tema.esPlano) {
        Text(
            colorearScramblePlano(state.scrambleActual, tema),
            textAlign = TextAlign.Center,
            style = ajustes.fuenteScramble.textStyle(
                sizeSp = tamano,
                weightOverride = FontWeight.Bold,
                monoFontOverride = LocalMonoFont.current,
            ).copy(lineHeight = (tamano * 1.35).sp),
        )
        return
    }
    Text(
        state.scrambleActual,
        textAlign = TextAlign.Center,
        color = tema.texto,
        style = ajustes.fuenteScramble.textStyle(
            sizeSp = tamano,
            weightOverride = if (ajustes.fuenteScramble == FuenteScrambleAjuste.PREDETERMINADO) {
                if (tema.esPlumon) FontWeight.SemiBold else FontWeight.Medium
            } else null,
            monoFontOverride = LocalMonoFont.current,
        ).copy(lineHeight = (tamano * 1.35).sp),
    )
}

@Composable
internal fun DiagramaAnclado(
    state: RubikUiState,
    habilitado: Boolean,
    boton: @Composable (abrir: () -> Unit) -> Unit,
) {
    val tema = LocalTemaApp.current
    var abierto by remember { mutableStateOf(false) }
    LaunchedEffect(habilitado, state.scrambleActual) {
        if (!habilitado) abierto = false
    }
    val forma = RoundedCornerShape(
        when {
            tema.esRetro -> 14.dp
            tema.esTerminal || tema.esArcade -> 0.dp
            tema.esDiario -> 8.dp
            tema.esTicket -> 14.dp
            tema.esPlano -> 4.dp
            else -> 18.dp
        },
    )
    Box {
        boton { if (habilitado) abierto = true }
        DropdownMenu(
            expanded = abierto && habilitado,
            onDismissRequest = { abierto = false },
            modifier = Modifier.widthIn(min = 276.dp, max = 320.dp)
                .then(if (tema.esPlumon) Modifier.marcoPlumon(tema.texto, 2.5.dp, 18.dp) else Modifier),
            shape = forma,
            containerColor = tema.superficie,
            tonalElevation = 0.dp,
            shadowElevation = if (tema.esRetro) 3.dp else if (tema.esTerminal || tema.esDiario || tema.esArcade || tema.esPlano) 0.dp else if (tema.esTicket) 4.dp else 7.dp,
            border = when {
                tema.esRetro -> BorderStroke(1.6.dp, tema.bordeBrutal)
                tema.esTerminal -> BorderStroke(1.dp, tema.linea)
                tema.esDiario -> BorderStroke(1.5.dp, tema.linea.copy(alpha = 0.72f))
                tema.esArcade -> BorderStroke(2.dp, tema.linea)
                tema.esTicket -> BorderStroke(1.2.dp, tema.ticketBorde)
                tema.esPlano -> BorderStroke(1.3.dp, tema.planoBorde)
                tema.esPlumon -> null
                else -> BorderStroke(1.dp, tema.linea)
            },
        ) {
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (!state.ajustes.mostrarScramble) {
                    SelectionContainer {
                        TextoMezclaDiseno(state)
                    }
                }
                ScrambleDiagramaCanvas(state.scrambleActual, state.sesionActual.categoria,
                    Modifier.widthIn(min = 246.dp).fillMaxWidth().height(176.dp))
            }
        }
    }
}
