package org.example.project.ui.sesiones

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.model.CriterioSesiones
import org.example.project.model.OrdenLista
import org.example.project.model.Sesion
import org.example.project.theme.LocalModoRetro
import org.example.project.theme.LocalMonoFont
import org.example.project.theme.LocalTemaApp
import org.example.project.theme.TemaApp
import org.example.project.theme.TemaVisual
import org.example.project.ui.components.AdaptiveIconButton
import org.example.project.ui.components.BrutalIconButton
import org.example.project.ui.components.BrutalPillTag
import org.example.project.ui.components.MenuOrden
import org.example.project.ui.components.MotionSpecs
import org.example.project.ui.components.PreviewSampleData
import org.example.project.ui.components.TimeCuberTheme
import org.example.project.ui.components.rememberBrutalPressOffset
import org.example.project.ui.icons.AppIcons
import org.example.project.ui.icons.IconoPuzzle

@Composable
fun SesionesScreen(
    sesiones: List<Sesion>,
    idSesionActual: String,
    onSeleccionar: (Sesion) -> Unit,
    onCrear: (String, String) -> Boolean,
    onEliminar: (Sesion) -> Unit,
    modifier: Modifier = Modifier,
    ordenActual: OrdenLista<CriterioSesiones> = OrdenLista(CriterioSesiones.FECHA, true),
    onCambiarOrden: (CriterioSesiones) -> Unit = {},
) {
    val tema = LocalTemaApp.current
    val retro = LocalModoRetro.current
    var mostrarCrear by remember { mutableStateOf(false) }
    var sesionAEliminar by remember { mutableStateOf<Sesion?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(tema.fondo),
    ) {
        if (retro) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "Sesiones",
                        color = tema.texto,
                        fontSize = 33.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = (-0.8).sp,
                    )
                    BrutalPillTag(
                        texto = "${sesiones.size}",
                        containerColor = tema.retroAmarillo,
                        textColor = tema.retroTintaOscura,
                        shadowX = 1.8.dp,
                        shadowY = 2.5.dp,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MenuOrden(
                        criterios = CriterioSesiones.entries,
                        ordenActual = ordenActual,
                        tituloCriterio = { it.titulo },
                        onCambiarOrden = onCambiarOrden,
                        descripcionBoton = "Ordenar sesiones",
                    )
                    BrutalIconButton(
                        icon = AppIcons.Plus,
                        contentDescription = "Nueva sesión",
                        onClick = { mostrarCrear = true },
                        containerColor = tema.retroLima,
                        tint = tema.retroTintaOscura,
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth().statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Sesiones",
                    modifier = Modifier.weight(1f),
                    color = tema.texto,
                    fontSize = 33.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.8).sp,
                )
                MenuOrden(
                    criterios = CriterioSesiones.entries,
                    ordenActual = ordenActual,
                    tituloCriterio = { it.titulo },
                    onCambiarOrden = onCambiarOrden,
                    descripcionBoton = "Ordenar sesiones",
                )
                AdaptiveIconButton(
                    icon = AppIcons.Plus,
                    contentDescription = "Nueva sesión",
                    onClick = { mostrarCrear = true },
                    tint = tema.acento,
                )
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(if (retro) 12.dp else 0.dp),
        ) {
            itemsIndexed(sesiones, key = { _, s -> s.id }) { index, sesion ->
                val seleccionada = sesion.id == idSesionActual
                val itemAnim = Modifier.animateItem(
                    fadeInSpec = tween(220),
                    placementSpec = MotionSpecs.smoothSpring(),
                    fadeOutSpec = tween(180),
                )
                if (retro) {
                    SesionRowRetroCard(
                        sesion = sesion,
                        seleccionada = seleccionada,
                        onClick = { onSeleccionar(sesion) },
                        onLongClick = { sesionAEliminar = sesion },
                        modifier = itemAnim,
                    )
                } else {
                    SesionRowNormalCard(
                        sesion = sesion,
                        seleccionada = seleccionada,
                        onClick = { onSeleccionar(sesion) },
                        onLongClick = { sesionAEliminar = sesion },
                        modifier = itemAnim,
                        primera = index == 0,
                        ultima = index == sesiones.lastIndex,
                    )
                }
            }
        }
    }

    if (mostrarCrear) {
        CrearSesionSheet(onCrear = onCrear, onDismiss = { mostrarCrear = false })
    }

    val objetivoEliminar = sesionAEliminar
    if (objetivoEliminar != null) {
        if (sesiones.size <= 1) {
            AlertDialog(
                onDismissRequest = { sesionAEliminar = null },
                containerColor = tema.superficie,
                titleContentColor = tema.texto,
                textContentColor = tema.textoSecundario,
                title = { Text(if (retro) "NO SE PUEDE ELIMINAR" else "No se puede eliminar", fontWeight = FontWeight.Bold) },
                text = { Text("Debe quedar al menos una sesión en la lista.") },
                confirmButton = {
                    TextButton(onClick = { sesionAEliminar = null }) {
                        Text(if (retro) "ACEPTAR" else "Aceptar", color = tema.acento, fontWeight = FontWeight.Bold)
                    }
                },
            )
        } else {
            AlertDialog(
                onDismissRequest = { sesionAEliminar = null },
                containerColor = tema.superficie,
                titleContentColor = tema.texto,
                textContentColor = tema.textoSecundario,
                title = { Text(if (retro) "ELIMINAR SESIÓN" else "Eliminar sesión", fontWeight = FontWeight.Bold) },
                text = { Text("¿Seguro que deseas eliminar «${objetivoEliminar.nombre}» (${objetivoEliminar.categoria})?") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            onEliminar(objetivoEliminar)
                            sesionAEliminar = null
                        },
                    ) {
                        Text(if (retro) "ELIMINAR" else "Eliminar", color = tema.colorPeligro, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { sesionAEliminar = null }) {
                        Text(if (retro) "CANCELAR" else "Cancelar", color = tema.textoSecundario)
                    }
                },
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SesionRowRetroCard(
    sesion: Sesion,
    seleccionada: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    val shape = RoundedCornerShape(22.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val (pressX, pressY) = rememberBrutalPressOffset(interactionSource, 2.dp, 3.5.dp)
    val animatedBadgeColor by animateColorAsState(
        targetValue = if (seleccionada) tema.retroCoral else tema.retroLila,
        animationSpec = MotionSpecs.colorTween(),
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(end = 2.dp, bottom = 3.5.dp)
            .drawBehind {
                val r = 22.dp.toPx()
                drawRoundRect(
                    color = tema.sombraBrutal,
                    topLeft = Offset(2.dp.toPx(), 3.5.dp.toPx()),
                    size = size,
                    cornerRadius = CornerRadius(r, r),
                )
            },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .offset(x = pressX, y = pressY)
                .clip(shape)
                .background(tema.superficie)
                .border(1.7.dp, tema.bordeBrutal, shape)
                .combinedClickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick,
                    onLongClick = onLongClick,
                )
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            val badgeShape = RoundedCornerShape(14.dp)
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(badgeShape)
                    .background(animatedBadgeColor)
                    .border(1.6.dp, tema.bordeBrutal, badgeShape),
                contentAlignment = Alignment.Center,
            ) {
                IconoPuzzle(
                    categoria = sesion.categoria,
                    size = 30.dp,
                    tint = tema.retroTintaOscura,
                    multiplicadorTrazo = 1.35f,
                )
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = sesion.nombre,
                    color = tema.texto,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-0.3).sp,
                )
                Text(
                    text = "${sesion.categoria} · ${sesion.tiempos.size} solves",
                    fontFamily = LocalMonoFont.current,
                    color = tema.texto.copy(alpha = 0.85f),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                )
            }

            AnimatedVisibility(
                visible = seleccionada,
                enter = scaleIn(MotionSpecs.bouncySpring()) + fadeIn(tween(150)),
                exit = scaleOut(tween(120)) + fadeOut(tween(120)),
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(9.dp))
                        .background(tema.retroCoral)
                        .border(1.5.dp, tema.bordeBrutal, RoundedCornerShape(9.dp))
                        .padding(horizontal = 9.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = "ACTIVA",
                        fontFamily = LocalMonoFont.current,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = tema.retroTintaOscura,
                        letterSpacing = 0.6.sp,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SesionRowNormalCard(
    sesion: Sesion,
    seleccionada: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
    primera: Boolean,
    ultima: Boolean,
) {
    val tema = LocalTemaApp.current
    val interactionSource = remember { MutableInteractionSource() }
    val iconTint by animateColorAsState(
        targetValue = if (seleccionada) tema.acento else tema.texto.copy(alpha = 0.85f),
        animationSpec = MotionSpecs.colorTween(),
    )
    val shape = RoundedCornerShape(
        topStart = if (primera) 22.dp else 0.dp,
        topEnd = if (primera) 22.dp else 0.dp,
        bottomStart = if (ultima) 22.dp else 0.dp,
        bottomEnd = if (ultima) 22.dp else 0.dp,
    )

    Row(
        modifier = modifier.fillMaxWidth()
            .clip(shape)
            .background(tema.superficie)
            .drawBehind {
                if (!ultima) {
                    drawLine(
                        color = tema.linea,
                        start = Offset(64.dp.toPx(), size.height - 0.5.dp.toPx()),
                        end = Offset(size.width - 16.dp.toPx(), size.height - 0.5.dp.toPx()),
                        strokeWidth = 1.dp.toPx(),
                    )
                }
            }
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .padding(horizontal = 16.dp, vertical = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        IconoPuzzle(
            categoria = sesion.categoria,
            size = 34.dp,
            tint = iconTint,
            multiplicadorTrazo = 1.35f,
        )
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(sesion.nombre, color = tema.texto, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
            val cantidad = sesion.tiempos.size
            Text(
                "${sesion.categoria} · $cantidad ${if (cantidad == 1) "resolución" else "resoluciones"}",
                color = tema.textoSecundario,
                fontSize = 16.sp,
            )
        }
        AnimatedVisibility(
            visible = seleccionada,
            enter = scaleIn(MotionSpecs.bouncySpring()) + fadeIn(tween(150)),
            exit = scaleOut(tween(120)) + fadeOut(tween(120)),
        ) {
            Box(
                modifier = Modifier.size(24.dp).clip(CircleShape).background(tema.acento),
                contentAlignment = Alignment.Center,
            ) {
                Icon(AppIcons.Check, "Sesión actual", tint = tema.textoSobreAcento, modifier = Modifier.size(14.dp))
            }
        }
    }
}

@Preview(showBackground = true, heightDp = 740)
@Composable
private fun SesionesRetroPreview() {
    TimeCuberTheme(TemaVisual.RetroClaro) {
        SesionesScreen(PreviewSampleData.sesionesDemo, PreviewSampleData.sesionesDemo.first().id, {}, { _, _ -> true }, {})
    }
}

@Preview(showBackground = true, heightDp = 740)
@Composable
private fun SesionesNormalPreview() {
    TimeCuberTheme(TemaApp.AZUL_NOCHE) {
        SesionesScreen(PreviewSampleData.sesionesDemo, PreviewSampleData.sesionesDemo.first().id, {}, { _, _ -> true }, {})
    }
}
