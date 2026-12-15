package org.example.project.ui.ajustes

import org.example.project.R
import org.example.project.platform.textoApp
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.BottomSheetDefaults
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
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
) {
    val tema = LocalTemaApp.current
    val retro = LocalModoRetro.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        modifier = if (retro || tema.esTerminal || tema.esDiario || tema.esTicket || tema.esArcade || tema.esPlano) Modifier else Modifier.padding(horizontal = 8.dp),
        shape = when {
            tema.esTerminal || tema.esArcade -> RoundedCornerShape(0.dp)
            tema.esPlano -> RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)
            tema.esDiario -> RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)
            tema.esTicket -> RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
            retro -> BottomSheetDefaults.ExpandedShape
            else -> RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp)
        },
        containerColor = if (tema.esTerminal || tema.esDiario || tema.esTicket || tema.esArcade || tema.esPlano) tema.fondo else tema.superficie,
        contentColor = tema.texto,
    ) {
        TemaSelectorContent(
            temaElegido = temaElegido,
            onSelect = onSelect,
            onDismiss = onDismiss,
        )
    }
}

@Composable
fun TemaSelectorContent(
    temaElegido: TemaApp?,
    onSelect: (TemaApp?) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    val retro = LocalModoRetro.current
    val opciones: List<TemaApp?> = if (retro || tema.esHorizonte || tema.esTicket || tema.esArcade || tema.esPlano) {
        listOf(null, TemaApp.CLARO, TemaApp.OSCURO)
    } else {
        listOf(null) + TemaApp.entries
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(if (!retro && LocalDensity.current.fontScale < 1.3f) Modifier.heightIn(max = 585.dp) else Modifier)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Text(
                text = textoApp(R.string.base_tema_app, "Tema de la app"),
                color = tema.texto,
                fontSize = if (retro) 19.sp else 17.sp,
                fontWeight = FontWeight.Bold,
                modifier = if (retro) Modifier.align(Alignment.CenterStart) else Modifier,
            )
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.align(Alignment.CenterEnd).then(
                    if (retro) Modifier else Modifier.border(0.5.dp, tema.linea, RoundedCornerShape(50)),
                ),
            ) {
                Text(
                    text = textoApp(R.string.base_8ddd8d8839, "Listo"),
                    color = if (retro) tema.acento else tema.texto,
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            val columnas = if (retro) 3 else if (LocalDensity.current.fontScale >= 1.3f) 2 else 4
            opciones.chunked(columnas).forEach { fila ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    fila.forEach { opcion ->
                        TarjetaTema(
                            tema = opcion,
                            nombre = nombreTema(opcion),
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
            .semantics { selected = seleccionado }
            .then(if (actual.esRetro) Modifier.padding(2.dp) else Modifier),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp)
                .padding(horizontal = if (actual.esRetro) 0.dp else 4.dp)
                .clip(RoundedCornerShape(9.dp))
                .then(if (actual.esRetro) Modifier.border(borderWidth, borderColor, RoundedCornerShape(9.dp)) else Modifier),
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
                modifier = Modifier.align(Alignment.BottomEnd).padding(if (actual.esRetro) 5.dp else 4.dp),
            ) {
                Box(
                    modifier = Modifier.size(if (actual.esRetro) 18.dp else 16.dp).clip(CircleShape).background(if (actual.esRetro) actual.acento else actual.estilo(BloqueTema.RESUMEN).acento),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(AppIcons.Check, null, tint = if (actual.esRetro) actual.textoSobreAcento else if (actual.esOscuro) androidx.compose.ui.graphics.Color.Black else androidx.compose.ui.graphics.Color.White, modifier = Modifier.size(if (actual.esRetro) 11.dp else 10.dp))
                }
            }
        }

        Text(
            text = nombre,
            color = if (seleccionado) actual.texto else actual.texto.copy(alpha = 0.65f),
            fontSize = if (seleccionado && !actual.esRetro) 13.sp else 11.sp,
            fontWeight = if (seleccionado) FontWeight.Bold else if (actual.esRetro) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = if (actual.esRetro) 1 else 2,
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
    val retro = LocalModoRetro.current
    Column(
        modifier = modifier.background(tema.fondoMiniatura).then(
            if (retro) Modifier.padding(7.dp) else Modifier.padding(horizontal = 7.dp),
        ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = if (retro) Arrangement.spacedBy(4.dp) else Arrangement.Center,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().height(if (retro) 36.dp else 42.dp)
                .clip(RoundedCornerShape(if (retro) 5.dp else 4.dp))
                .background(tema.superficieMiniatura).padding(if (retro) 5.dp else 6.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Box(Modifier.fillMaxWidth().height(3.dp).clip(CircleShape).background(tema.estilo(BloqueTema.RESUMEN).acento))
            Box(Modifier.fillMaxWidth().height(3.dp).clip(CircleShape).background(tema.estilo(BloqueTema.PROMEDIOS).acento))
            Box(Modifier.fillMaxWidth(0.7f).height(3.dp).clip(CircleShape).background(tema.estilo(BloqueTema.RECORDS).acento))
        }
        if (!retro) Spacer(Modifier.height(4.dp))
        Box(Modifier.fillMaxWidth().padding(horizontal = if (retro) 0.dp else 4.dp).height(if (retro) 3.dp else 4.dp).clip(CircleShape).background(tema.linea))
        if (!retro) Spacer(Modifier.height(4.dp))
        Box(Modifier.fillMaxWidth(if (retro) 0.8f else 1f).padding(horizontal = if (retro) 0.dp else 4.dp).height(if (retro) 3.dp else 4.dp).clip(CircleShape).background(tema.linea))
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
            TemaSelectorContent(TemaApp.AZUL_NOCHE, {}, {})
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
            TemaSelectorContent(null, {}, {})
        }
    }
}
