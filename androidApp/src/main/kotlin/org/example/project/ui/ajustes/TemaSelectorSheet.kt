package org.example.project.ui.ajustes

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.theme.BloqueTema
import org.example.project.theme.LocalModoRetro
import org.example.project.theme.LocalTemaApp
import org.example.project.theme.TemaApp
import org.example.project.ui.components.MotionSpecs
import org.example.project.ui.components.TimeCuberTheme
import org.example.project.ui.components.tactilePressScale
import org.example.project.ui.icons.AppIcons

/**
 * Selector de temas del Modo Normal y de las 3 opciones del Modo Retro.
 * `null` significa "Sistema".
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TemaSelectorSheet(
    temaElegido: TemaApp?,
    onSelect: (TemaApp?) -> Unit,
    onDismiss: () -> Unit,
    enIngles: Boolean = Locale.current.language == "en",
) {
    val tema = LocalTemaApp.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = tema.superficie,
        contentColor = tema.texto,
    ) {
        TemaSelectorContent(
            temaElegido = temaElegido,
            onSelect = onSelect,
            onDismiss = onDismiss,
            enIngles = enIngles,
        )
    }
}

@Composable
fun TemaSelectorContent(
    temaElegido: TemaApp?,
    onSelect: (TemaApp?) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    enIngles: Boolean = Locale.current.language == "en",
) {
    val tema = LocalTemaApp.current
    val retro = LocalModoRetro.current
    val opciones: List<TemaApp?> = if (retro) {
        listOf(null, TemaApp.CLARO, TemaApp.OSCURO)
    } else {
        listOf(null) + TemaApp.entries
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (enIngles) "App Theme" else "Tema de la app",
                color = tema.texto,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = onDismiss) {
                Text(
                    text = if (enIngles) "Done" else "Listo",
                    color = tema.acento,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            val columnas = if (retro) 3 else 4
            opciones.chunked(columnas).forEach { fila ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    fila.forEach { opcion ->
                        TarjetaTema(
                            tema = opcion,
                            nombre = nombreTema(opcion, enIngles),
                            seleccionado = opcion == temaElegido,
                            onClick = { onSelect(opcion) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    repeat(columnas - fila.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
private fun TarjetaTema(
    tema: TemaApp?,
    nombre: String,
    seleccionado: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val actual = LocalTemaApp.current
    val interactionSource = remember { MutableInteractionSource() }
    val borderWidth by animateDpAsState(
        targetValue = if (seleccionado) 2.2.dp else 1.dp,
        animationSpec = MotionSpecs.snappySpring(),
    )
    val borderColor by animateColorAsState(
        targetValue = if (seleccionado) actual.acento else (tema?.linea ?: actual.linea).copy(alpha = 0.7f),
        animationSpec = MotionSpecs.colorTween(),
    )

    Column(
        modifier = modifier
            .tactilePressScale(0.94f, interactionSource)
            .clip(RoundedCornerShape(12.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .padding(2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp)
                .clip(RoundedCornerShape(10.dp))
                .border(borderWidth, borderColor, RoundedCornerShape(10.dp)),
        ) {
            if (tema == null) {
                MiniaturaTema(TemaApp.CLARO, Modifier.matchParentSize())
                MiniaturaTema(TemaApp.OSCURO, Modifier.matchParentSize().clip(MitadOscuraSistema))
            } else {
                MiniaturaTema(tema, Modifier.matchParentSize())
            }
            androidx.compose.animation.AnimatedVisibility(
                visible = seleccionado,
                enter = scaleIn(MotionSpecs.bouncySpring()) + fadeIn(tween(150)),
                exit = scaleOut(tween(120)) + fadeOut(tween(120)),
                modifier = Modifier.align(Alignment.BottomEnd).padding(5.dp),
            ) {
                Box(
                    modifier = Modifier.size(18.dp).clip(CircleShape).background(actual.acento),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(AppIcons.Check, null, tint = actual.textoSobreAcento, modifier = Modifier.size(11.dp))
                }
            }
        }

        Text(
            text = nombre,
            color = if (seleccionado) actual.texto else actual.textoSecundario,
            fontSize = 11.sp,
            fontWeight = if (seleccionado) FontWeight.Bold else FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

private val MitadOscuraSistema = GenericShape { size, _ ->
    moveTo(size.width * 0.57f, 0f)
    lineTo(size.width, 0f)
    lineTo(size.width, size.height)
    lineTo(size.width * 0.43f, size.height)
    close()
}

@Composable
private fun MiniaturaTema(tema: TemaApp, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.background(tema.fondoMiniatura).padding(7.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().height(36.dp)
                .clip(RoundedCornerShape(5.dp)).background(tema.superficieMiniatura).padding(5.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Box(Modifier.fillMaxWidth().height(3.dp).clip(CircleShape).background(tema.estilo(BloqueTema.RESUMEN).acento))
            Box(Modifier.fillMaxWidth().height(3.dp).clip(CircleShape).background(tema.estilo(BloqueTema.PROMEDIOS).acento))
            Box(Modifier.fillMaxWidth(0.7f).height(3.dp).clip(CircleShape).background(tema.estilo(BloqueTema.RECORDS).acento))
        }
        Box(Modifier.fillMaxWidth().height(3.dp).clip(CircleShape).background(tema.linea))
        Box(Modifier.fillMaxWidth(0.8f).height(3.dp).clip(CircleShape).background(tema.linea))
    }
}

@Preview(showBackground = true)
@Composable
private fun TemaSelectorNormalPreview() {
    TimeCuberTheme(TemaApp.AZUL_NOCHE) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(TemaApp.AZUL_NOCHE.superficie)
                .padding(top = 12.dp),
        ) {
            TemaSelectorContent(TemaApp.AZUL_NOCHE, {}, {}, enIngles = false)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TemaSelectorNormalEnglishPreview() {
    TimeCuberTheme(TemaApp.CLARO) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(TemaApp.CLARO.superficie)
                .padding(top = 12.dp),
        ) {
            TemaSelectorContent(null, {}, {}, enIngles = true)
        }
    }
}
