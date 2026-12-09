package org.example.project.ui.tiempos

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.model.PenalizacionTiempo
import org.example.project.model.Tiempo
import org.example.project.platform.formatDateDdMmYyHhMm
import org.example.project.theme.LocalModoRetro
import org.example.project.theme.LocalMonoFont
import org.example.project.theme.LocalTemaApp
import org.example.project.theme.TemaApp
import org.example.project.theme.TemaVisual
import org.example.project.ui.components.AdaptiveCard
import org.example.project.ui.components.AdaptiveSectionHeader
import org.example.project.ui.components.AdaptiveSegmentedControl
import org.example.project.ui.components.BrutalCard
import org.example.project.ui.components.BrutalPillTag
import org.example.project.ui.components.MotionSpecs
import org.example.project.ui.components.PreviewSampleData
import org.example.project.ui.components.TimeCuberTheme
import org.example.project.ui.components.rememberBrutalPressOffset
import org.example.project.ui.components.tactilePressScale
import org.example.project.ui.icons.AppIcons
import org.example.project.ui.icons.ScrambleDiagramaCanvas

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TiempoDetalleSheet(
    tiempo: Tiempo,
    categoria: String,
    onAplicarPenalizacion: (PenalizacionTiempo) -> Unit = {},
    onEliminar: () -> Unit = {},
    onDismiss: () -> Unit,
    soloLectura: Boolean = false,
) {
    val tema = LocalTemaApp.current
    val retro = LocalModoRetro.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = if (retro) tema.fondo else tema.superficie,
        contentColor = tema.texto,
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
        dragHandle = {
            BottomSheetDefaults.DragHandle(
                color = if (retro) tema.bordeBrutal.copy(alpha = 0.45f) else tema.textoSecundario.copy(alpha = 0.35f),
            )
        },
    ) {
        TiempoDetalleContent(
            tiempo = tiempo,
            categoria = categoria,
            onAplicarPenalizacion = onAplicarPenalizacion,
            onEliminar = onEliminar,
            soloLectura = soloLectura,
        )
    }
}

@Composable
fun TiempoDetalleContent(
    tiempo: Tiempo,
    categoria: String,
    onAplicarPenalizacion: (PenalizacionTiempo) -> Unit = {},
    onEliminar: () -> Unit = {},
    soloLectura: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    val retro = LocalModoRetro.current

    if (retro) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(top = 2.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            val heroBg by animateColorAsState(
                targetValue = when (tiempo.penalizacion) {
                    PenalizacionTiempo.DNF -> tema.retroCoral
                    PenalizacionTiempo.MAS_DOS -> tema.retroAmarillo
                    PenalizacionTiempo.NINGUNA -> tema.retroAmarillo
                },
                animationSpec = MotionSpecs.colorTween(),
            )
            BrutalCard(radius = 20.dp, containerColor = heroBg) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    AnimatedContent(
                        targetState = tiempo.texto(largo = true),
                        transitionSpec = {
                            (fadeIn(tween(180)) + scaleIn(initialScale = 0.9f, animationSpec = MotionSpecs.bouncySpring()))
                                .togetherWith(fadeOut(tween(120)) + scaleOut(targetScale = 0.94f))
                        },
                        label = "detalleTimeTextRetro",
                    ) { formatted ->
                        Text(
                            text = formatted,
                            style = TextStyle(
                                fontFamily = LocalMonoFont.current,
                                fontSize = 36.sp,
                                fontWeight = FontWeight.Black,
                                fontFeatureSettings = "tnum",
                            ),
                            color = tema.retroTintaOscura,
                        )
                    }
                    Text(
                        text = formatDateDdMmYyHhMm(tiempo.fechaEpochMillis),
                        fontFamily = LocalMonoFont.current,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = tema.retroTintaOscura.copy(alpha = 0.85f),
                    )
                }
            }

            if (tiempo.scramble.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    BrutalPillTag(
                        texto = "SCRAMBLE",
                        containerColor = tema.retroLila,
                        textColor = tema.retroTintaOscura,
                    )
                    BrutalCard(radius = 20.dp, containerColor = tema.superficie) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            SelectionContainer {
                                Text(
                                    text = tiempo.scramble,
                                    fontFamily = LocalMonoFont.current,
                                    fontSize = 16.2.sp,
                                    fontWeight = FontWeight.Bold,
                                    lineHeight = 24.sp,
                                    color = tema.texto,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                            ScrambleDiagramaCanvas(
                                scramble = tiempo.scramble,
                                categoria = categoria,
                                modifier = Modifier.fillMaxWidth().height(190.dp),
                            )
                        }
                    }
                }
            }

            if (!soloLectura) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    BrutalPillTag(
                        texto = "PENALIZACIÓN",
                        containerColor = tema.retroMenta,
                        textColor = tema.retroTintaOscura,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        BrutalCard(
                            radius = 20.dp,
                            containerColor = tema.superficie,
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                listOf(
                                    PenalizacionTiempo.DNF,
                                    PenalizacionTiempo.MAS_DOS,
                                    PenalizacionTiempo.NINGUNA,
                                ).forEach { pen ->
                                    val selected = tiempo.penalizacion == pen
                                    val btnBg by animateColorAsState(
                                        targetValue = when {
                                            selected && pen == PenalizacionTiempo.DNF -> tema.retroCoral
                                            selected && pen == PenalizacionTiempo.MAS_DOS -> tema.retroAmarillo
                                            selected -> tema.retroLima
                                            else -> tema.superficie
                                        },
                                        animationSpec = MotionSpecs.colorTween(),
                                    )
                                    val btnFg = if (selected) tema.retroTintaOscura else tema.texto
                                    val shape = RoundedCornerShape(13.dp)
                                    val src = remember { MutableInteractionSource() }
                                    val (px, py) = rememberBrutalPressOffset(src, 1.5.dp, 2.dp)
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(end = 1.5.dp, bottom = 2.dp)
                                            .drawBehind {
                                                val r = 13.dp.toPx()
                                                drawRoundRect(
                                                    color = tema.sombraBrutal,
                                                    topLeft = Offset(1.5.dp.toPx(), 2.dp.toPx()),
                                                    size = size,
                                                    cornerRadius = CornerRadius(r, r),
                                                )
                                            },
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .offset(x = px, y = py)
                                                .height(46.dp)
                                                .clip(shape)
                                                .background(btnBg)
                                                .border(1.6.dp, tema.bordeBrutal, shape)
                                                .clickable(interactionSource = src, indication = null) {
                                                    onAplicarPenalizacion(pen)
                                                },
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            when (pen) {
                                                PenalizacionTiempo.DNF -> Text("DNF", fontFamily = LocalMonoFont.current, color = btnFg, fontSize = 14.sp, fontWeight = FontWeight.Black)
                                                PenalizacionTiempo.MAS_DOS -> Text("+2", fontFamily = LocalMonoFont.current, color = btnFg, fontSize = 14.sp, fontWeight = FontWeight.Black)
                                                PenalizacionTiempo.NINGUNA -> Icon(AppIcons.Check, "Sin penalización", tint = btnFg, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Botón de papelera fuera del marco de penalización, alineado arriba y abajo con él
                        val delSrc = remember { MutableInteractionSource() }
                        val (dx, dy) = rememberBrutalPressOffset(delSrc, 2.dp, 3.5.dp)
                        val delShape = RoundedCornerShape(20.dp)
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .width(66.dp)
                                .padding(end = 2.dp, bottom = 3.5.dp)
                                .drawBehind {
                                    val r = 20.dp.toPx()
                                    drawRoundRect(
                                        color = tema.sombraBrutal,
                                        topLeft = Offset(2.dp.toPx(), 3.5.dp.toPx()),
                                        size = size,
                                        cornerRadius = CornerRadius(r, r),
                                    )
                                },
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .fillMaxHeight()
                                    .offset(x = dx, y = dy)
                                    .clip(delShape)
                                    .background(tema.retroCoral)
                                    .border(1.7.dp, tema.bordeBrutal, delShape)
                                    .clickable(interactionSource = delSrc, indication = null, onClick = onEliminar),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = AppIcons.Trash,
                                    contentDescription = "Eliminar tiempo",
                                    tint = tema.retroTintaOscura,
                                    modifier = Modifier.size(31.5.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
        return
    }

    // Modo Clásico
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 2.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            val valorColor by animateColorAsState(
                targetValue = when (tiempo.penalizacion) {
                    PenalizacionTiempo.DNF -> tema.colorPeligro
                    PenalizacionTiempo.MAS_DOS -> tema.acento
                    PenalizacionTiempo.NINGUNA -> tema.texto
                },
                animationSpec = MotionSpecs.colorTween(),
            )
            AnimatedContent(
                targetState = tiempo.texto(largo = true),
                transitionSpec = {
                    (fadeIn(tween(180)) + scaleIn(initialScale = 0.9f, animationSpec = MotionSpecs.bouncySpring()))
                        .togetherWith(fadeOut(tween(120)) + scaleOut(targetScale = 0.94f))
                },
                label = "detalleTimeText",
            ) { formatted ->
                Text(
                    text = formatted,
                    style = TextStyle(
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum",
                        letterSpacing = (-1).sp,
                    ),
                    color = valorColor,
                )
            }
            Text(
                text = "${formatDateDdMmYyHhMm(tiempo.fechaEpochMillis)} · $categoria",
                color = tema.textoSecundario,
                fontSize = 12.sp,
            )
        }

        if (tiempo.scramble.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AdaptiveSectionHeader("Scramble")
                AdaptiveCard(
                    radius = 14.dp,
                    containerColor = tema.fondo.copy(alpha = 0.65f),
                ) {
                    SelectionContainer {
                        Text(
                            text = tiempo.scramble,
                            fontFamily = LocalMonoFont.current,
                            fontSize = 16.8.sp,
                            fontWeight = FontWeight.SemiBold,
                            lineHeight = 25.sp,
                            color = tema.texto,
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                        )
                    }
                }
            }

            ScrambleDiagramaCanvas(
                scramble = tiempo.scramble,
                categoria = categoria,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(185.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(tema.fondo.copy(alpha = 0.65f))
                    .padding(12.dp),
            )
        }

        if (!soloLectura) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                AdaptiveSegmentedControl(
                    items = listOf(PenalizacionTiempo.DNF, PenalizacionTiempo.MAS_DOS, PenalizacionTiempo.NINGUNA),
                    selected = tiempo.penalizacion,
                    onSelect = onAplicarPenalizacion,
                    modifier = Modifier.weight(1f),
                ) { pen, selected ->
                    val tint = if (selected) tema.textoSobreAcento else tema.texto
                    when (pen) {
                        PenalizacionTiempo.DNF -> Text("DNF", color = tint, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        PenalizacionTiempo.MAS_DOS -> Text("+2", color = tint, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        PenalizacionTiempo.NINGUNA -> Icon(AppIcons.Check, "Sin penalización", tint = tint, modifier = Modifier.size(15.dp))
                    }
                }

                val delSrc = remember { MutableInteractionSource() }
                val delShape = RoundedCornerShape(12.dp)
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .tactilePressScale(0.92f, delSrc)
                        .clip(delShape)
                        .background(tema.colorPeligroFondoSuave)
                        .border(1.dp, tema.colorPeligro.copy(alpha = 0.3f), delShape)
                        .clickable(interactionSource = delSrc, indication = null, onClick = onEliminar),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = AppIcons.Trash,
                        contentDescription = "Eliminar tiempo",
                        tint = tema.colorPeligro,
                        modifier = Modifier.size(19.dp),
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TiempoDetalleRetroPreview() {
    TimeCuberTheme(TemaVisual.RetroClaro) {
        Column(modifier = Modifier.background(TemaVisual.RetroClaro.fondo).padding(top = 16.dp)) {
            TiempoDetalleContent(PreviewSampleData.tiemposDemo[4], "3x3", {}, {})
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TiempoDetalleNormalPreview() {
    TimeCuberTheme(TemaApp.AZUL_NOCHE) {
        Column(modifier = Modifier.background(TemaApp.AZUL_NOCHE.superficie).padding(top = 16.dp)) {
            TiempoDetalleContent(PreviewSampleData.tiemposDemo[4], "3x3", {}, {})
        }
    }
}
