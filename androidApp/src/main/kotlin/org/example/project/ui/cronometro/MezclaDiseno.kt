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
import org.example.project.theme.LocalMonoFont
import org.example.project.theme.LocalTemaApp
import org.example.project.ui.icons.ScrambleDiagramaCanvas
import org.example.project.ui.plumon.marcoPlumon
import org.example.project.viewmodel.EstadoScramble
import org.example.project.viewmodel.RubikUiState

@Composable
internal fun MezclaDiseno(state: RubikUiState, onReintentar: () -> Unit) {
    val tema = LocalTemaApp.current
    when (state.estadoScramble) {
        EstadoScramble.LISTO -> {
            SelectionContainer(Modifier.heightIn(max = 116.dp).verticalScroll(rememberScrollState())) {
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
internal fun TextoMezclaDiseno(state: RubikUiState) {
    val tema = LocalTemaApp.current
    val ajustes = state.ajustes
    val tamano = ajustes.tamanoScramble.tamanoFuenteAjustado(state.sesionActual.categoria)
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
    onNuevaMezcla: (() -> Unit)? = null,
    boton: @Composable (abrir: () -> Unit) -> Unit,
) {
    val tema = LocalTemaApp.current
    var abierto by remember { mutableStateOf(false) }
    LaunchedEffect(habilitado, state.scrambleActual) {
        if (!habilitado) abierto = false
    }
    val forma = RoundedCornerShape(if (tema.esRetro) 14.dp else 18.dp)
    Box {
        boton { if (habilitado) abierto = true }
        DropdownMenu(
            expanded = abierto && habilitado,
            onDismissRequest = { abierto = false },
            modifier = Modifier.widthIn(max = 320.dp)
                .then(if (tema.esPlumon) Modifier.marcoPlumon(tema.texto, 2.5.dp, 18.dp) else Modifier),
            shape = forma,
            containerColor = tema.superficie,
            tonalElevation = 0.dp,
            shadowElevation = if (tema.esRetro) 3.dp else 7.dp,
            border = when {
                tema.esRetro -> BorderStroke(1.6.dp, tema.bordeBrutal)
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
                    Modifier.fillMaxWidth().height(176.dp))
                if (onNuevaMezcla != null) {
                    TextButton(onClick = { abierto = false; onNuevaMezcla() }) {
                        Text(textoApp(R.string.practica_nuevo_scramble_f8984, "Nuevo scramble"), color = tema.texto)
                    }
                }
            }
        }
    }
}
