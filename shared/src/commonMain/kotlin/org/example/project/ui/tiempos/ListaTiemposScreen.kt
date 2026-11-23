package org.example.project.ui.tiempos

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.model.Orden
import org.example.project.model.PenalizacionTiempo
import org.example.project.model.Tiempo
import org.example.project.platform.formatDateDdMmYyHhMm
import org.example.project.theme.LocalModoRetro
import org.example.project.theme.LocalMonoFont
import org.example.project.theme.LocalTemaApp
import org.example.project.theme.TemaApp
import org.example.project.theme.TemaVisual
import org.example.project.ui.components.AdaptiveEmptyState
import org.example.project.ui.components.AdaptiveIconButton
import org.example.project.ui.components.AdaptiveTopBar
import org.example.project.ui.components.BrutalCard
import org.example.project.ui.components.BrutalIconButton
import org.example.project.ui.components.BrutalPillTag
import org.example.project.ui.components.MinimalCard
import org.example.project.ui.components.MotionSpecs
import org.example.project.ui.components.PreviewSampleData
import org.example.project.ui.components.TimeCuberTheme
import org.example.project.ui.components.rememberBrutalPressOffset
import org.example.project.ui.components.tactilePressScale
import org.example.project.ui.icons.AppIcons

@Composable
fun ListaTiemposScreen(
    tiempos: List<Tiempo>,
    categoriaSesion: String,
    ordenActual: Orden,
    onCambiarOrden: (Orden) -> Unit,
    onPenalizar: (PenalizacionTiempo, String) -> Unit,
    onEliminarUno: (String) -> Unit,
    onEliminarTodos: () -> Unit,
    modifier: Modifier = Modifier,
    nombreSesion: String = "",
) {
    val tema = LocalTemaApp.current
    val retro = LocalModoRetro.current
    var mostrarOrden by remember { mutableStateOf(false) }
    var confirmarEliminarTodos by remember { mutableStateOf(false) }
    var detalleId by remember { mutableStateOf<String?>(null) }
    var vistaCuadricula by remember { mutableStateOf(false) }

    val tiempoDetalle = remember(detalleId, tiempos) {
        detalleId?.let { id -> tiempos.firstOrNull { it.id == id } }
    }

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
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = "Tiempos",
                        color = tema.texto,
                        fontSize = 33.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = (-0.8).sp,
                        maxLines = 1,
                    )
                    BrutalPillTag(
                        texto = "${tiempos.size}",
                        containerColor = tema.retroAmarillo,
                        textColor = tema.retroTintaOscura,
                        shadowX = 1.8.dp,
                        shadowY = 2.5.dp,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BrutalIconButton(
                        icon = if (vistaCuadricula) AppIcons.ListBullets else AppIcons.Grid3x3,
                        contentDescription = if (vistaCuadricula) "Vista de lista" else "Vista de cuadrícula",
                        onClick = { vistaCuadricula = !vistaCuadricula },
                        containerColor = tema.retroAmarillo,
                        tint = tema.retroTintaOscura,
                    )
                    BrutalIconButton(
                        icon = AppIcons.SortArrows,
                        contentDescription = "Ordenar tiempos",
                        onClick = { mostrarOrden = true },
                        containerColor = tema.retroLila,
                        tint = tema.retroTintaOscura,
                    )
                    BrutalIconButton(
                        icon = AppIcons.Trash,
                        contentDescription = "Eliminar todos los tiempos",
                        onClick = { confirmarEliminarTodos = true },
                        containerColor = tema.retroCoral,
                        tint = tema.retroTintaOscura,
                        enabled = tiempos.isNotEmpty(),
                    )
                }
            }
        } else {
            AdaptiveTopBar(
                title = "Tiempos",
                subtitle = if (tiempos.isEmpty()) null else "${tiempos.size} resoluciones · ${ordenActual.titulo}",
                trailing = {
                    AdaptiveIconButton(
                        icon = if (vistaCuadricula) AppIcons.ListBullets else AppIcons.Grid3x3,
                        contentDescription = if (vistaCuadricula) "Vista de lista" else "Vista de cuadrícula",
                        onClick = { vistaCuadricula = !vistaCuadricula },
                        tint = tema.acento,
                    )
                    AdaptiveIconButton(
                        icon = AppIcons.SortArrows,
                        contentDescription = "Ordenar tiempos",
                        onClick = { mostrarOrden = true },
                        tint = tema.texto,
                    )
                    AdaptiveIconButton(
                        icon = AppIcons.Trash,
                        contentDescription = "Eliminar todos los tiempos",
                        onClick = { confirmarEliminarTodos = true },
                        tint = tema.colorPeligro,
                        enabled = tiempos.isNotEmpty(),
                    )
                },
            )
        }

        AnimatedContent(
            targetState = tiempos.isEmpty(),
            transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(160)) },
            modifier = Modifier.weight(1f).fillMaxWidth(),
            label = "tiemposEmptyOrList",
        ) { vacio ->
            if (vacio) {
                AdaptiveEmptyState(
                    icon = AppIcons.Stopwatch,
                    titulo = "Aún no hay tiempos",
                    descripcion = "Tus tiempos aparecerán aquí después de tu primera resolución.",
                    modifier = Modifier.fillMaxSize(),
                )
            } else if (vistaCuadricula) {
                val filas = remember(tiempos) { tiempos.chunked(3) }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    itemsIndexed(filas, key = { idx, fila -> "${idx}_${fila.first().id}" }) { _, fila ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            fila.forEach { tiempo ->
                                if (retro) {
                                    TiempoGridRetroCard(
                                        tiempo = tiempo,
                                        modifier = Modifier.weight(1f),
                                        onOpenDetalle = { detalleId = tiempo.id },
                                    )
                                } else {
                                    TiempoGridNormalCard(
                                        tiempo = tiempo,
                                        modifier = Modifier.weight(1f),
                                        onOpenDetalle = { detalleId = tiempo.id },
                                    )
                                }
                            }
                            repeat(3 - fila.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    itemsIndexed(tiempos, key = { _, t -> t.id }) { _, tiempo ->
                        val itemAnim = Modifier.animateItem(
                            fadeInSpec = tween(220),
                            placementSpec = MotionSpecs.smoothSpring(),
                            fadeOutSpec = tween(180),
                        )
                        if (retro) {
                            TiempoRowRetroCard(tiempo, modifier = itemAnim) { detalleId = tiempo.id }
                        } else {
                            TiempoRowNormalCard(tiempo, modifier = itemAnim) { detalleId = tiempo.id }
                        }
                    }
                }
            }
        }
    }

    if (tiempoDetalle != null) {
        TiempoDetalleSheet(
            tiempo = tiempoDetalle,
            categoria = tiempoDetalle.categoria ?: categoriaSesion,
            onAplicarPenalizacion = { pen -> onPenalizar(pen, tiempoDetalle.id) },
            onEliminar = {
                onEliminarUno(tiempoDetalle.id)
                detalleId = null
            },
            onDismiss = { detalleId = null },
        )
    }

    if (mostrarOrden) {
        AlertDialog(
            onDismissRequest = { mostrarOrden = false },
            containerColor = tema.superficie,
            titleContentColor = tema.texto,
            title = { Text(if (retro) "ORDENAR TIEMPOS" else "Ordenar tiempos", fontSize = 18.sp, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Orden.entries.forEach { orden ->
                        val activo = orden == ordenActual
                        val shape = RoundedCornerShape(10.dp)
                        val rowBg = when {
                            activo && retro -> tema.rellenoInvertido
                            activo -> tema.acento.copy(alpha = 0.14f)
                            else -> tema.fondo.copy(alpha = if (retro) 1f else 0.5f)
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(shape)
                                .background(rowBg)
                                .then(if (retro) Modifier.border(1.5.dp, tema.bordeBrutal, shape) else Modifier)
                                .clickable {
                                    onCambiarOrden(orden)
                                    mostrarOrden = false
                                }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = if (retro) orden.titulo.uppercase() else orden.titulo,
                                color = if (activo && retro) tema.textoInvertido else tema.texto,
                                fontWeight = if (activo) FontWeight.Bold else FontWeight.SemiBold,
                                modifier = Modifier.weight(1f),
                            )
                            if (activo) {
                                Icon(
                                    imageVector = AppIcons.Check,
                                    contentDescription = null,
                                    tint = if (retro) tema.textoInvertido else tema.acento,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { mostrarOrden = false }) {
                    Text(if (retro) "CERRAR" else "Cerrar", color = tema.textoSecundario)
                }
            },
        )
    }

    if (confirmarEliminarTodos) {
        AlertDialog(
            onDismissRequest = { confirmarEliminarTodos = false },
            containerColor = tema.superficie,
            titleContentColor = tema.texto,
            textContentColor = tema.textoSecundario,
            title = { Text(if (retro) "ELIMINAR TIEMPOS" else "Eliminar tiempos", fontWeight = FontWeight.Bold) },
            text = { Text("¿Seguro que quieres eliminar TODOS los tiempos de esta sesión?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onEliminarTodos()
                        confirmarEliminarTodos = false
                    },
                ) {
                    Text(if (retro) "ELIMINAR" else "Eliminar", color = tema.colorPeligro, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmarEliminarTodos = false }) {
                    Text(if (retro) "CANCELAR" else "Cancelar", color = tema.textoSecundario)
                }
            },
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun TiempoRowRetroCard(
    tiempo: Tiempo,
    modifier: Modifier = Modifier,
    onOpenDetalle: () -> Unit,
) {
    val tema = LocalTemaApp.current
    val shape = RoundedCornerShape(22.dp)
    val pillBg = when (tiempo.penalizacion) {
        PenalizacionTiempo.DNF -> tema.retroCoral
        PenalizacionTiempo.MAS_DOS -> tema.retroAmarillo
        PenalizacionTiempo.NINGUNA -> tema.retroNaranja
    }
    val interactionSource = remember { MutableInteractionSource() }
    val (pressX, pressY) = rememberBrutalPressOffset(interactionSource, 2.dp, 3.5.dp)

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
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .offset(x = pressX, y = pressY)
                .clip(shape)
                .background(tema.superficie)
                .border(1.7.dp, tema.bordeBrutal, shape)
                .combinedClickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onOpenDetalle,
                    onLongClick = onOpenDetalle,
                )
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(pillBg)
                        .border(1.6.dp, tema.bordeBrutal, RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                ) {
                    Text(
                        text = tiempo.texto(largo = true),
                        style = TextStyle(
                            fontFamily = LocalMonoFont.current,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Black,
                            fontFeatureSettings = "tnum",
                        ),
                        color = tema.retroTintaOscura,
                        maxLines = 1,
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = formatDateDdMmYyHhMm(tiempo.fechaEpochMillis),
                        fontFamily = LocalMonoFont.current,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = tema.textoSecundario,
                    )
                    Icon(
                        imageVector = AppIcons.ArrowUpRight,
                        contentDescription = "Ver detalle",
                        tint = tema.texto,
                        modifier = Modifier.size(15.dp),
                    )
                }
            }

            if (tiempo.scramble.isNotEmpty()) {
                Text(
                    text = tiempo.scramble,
                    fontFamily = LocalMonoFont.current,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 17.sp,
                    color = tema.textoSecundario,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun TiempoGridRetroCard(
    tiempo: Tiempo,
    modifier: Modifier = Modifier,
    onOpenDetalle: () -> Unit,
) {
    val tema = LocalTemaApp.current
    val bg = when (tiempo.penalizacion) {
        PenalizacionTiempo.DNF -> tema.retroCoral
        PenalizacionTiempo.MAS_DOS -> tema.retroAmarillo
        PenalizacionTiempo.NINGUNA -> tema.superficie
    }
    val fg = when (tiempo.penalizacion) {
        PenalizacionTiempo.DNF, PenalizacionTiempo.MAS_DOS -> tema.retroTintaOscura
        PenalizacionTiempo.NINGUNA -> tema.texto
    }
    val fechaCorta = remember(tiempo.fechaEpochMillis) {
        formatDateDdMmYyHhMm(tiempo.fechaEpochMillis).take(5)
    }
    val valorTexto = remember(tiempo) { tiempo.texto(largo = false) }
    val tamanoValor = if (valorTexto.length >= 7) 15.5.sp else 19.sp

    BrutalCard(
        radius = 16.dp,
        containerColor = bg,
        shadowX = 2.dp,
        shadowY = 3.dp,
        onClick = onOpenDetalle,
        modifier = modifier,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(78.dp)
                .padding(horizontal = 10.dp, vertical = 8.dp),
        ) {
            Text(
                text = fechaCorta,
                fontFamily = LocalMonoFont.current,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = fg.copy(alpha = 0.68f),
                maxLines = 1,
                modifier = Modifier.align(Alignment.TopStart),
            )
            Text(
                text = valorTexto,
                style = TextStyle(
                    fontFamily = LocalMonoFont.current,
                    fontSize = tamanoValor,
                    fontWeight = FontWeight.Black,
                    fontFeatureSettings = "tnum",
                ),
                color = fg,
                textAlign = TextAlign.Center,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.Center)
                    .padding(top = 10.dp),
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TiempoGridNormalCard(
    tiempo: Tiempo,
    modifier: Modifier = Modifier,
    onOpenDetalle: () -> Unit,
) {
    val tema = LocalTemaApp.current
    val valorColor = when (tiempo.penalizacion) {
        PenalizacionTiempo.DNF -> tema.colorPeligro
        PenalizacionTiempo.MAS_DOS -> tema.acento
        PenalizacionTiempo.NINGUNA -> tema.texto
    }
    val fechaCorta = remember(tiempo.fechaEpochMillis) {
        formatDateDdMmYyHhMm(tiempo.fechaEpochMillis).take(5)
    }
    val valorTexto = remember(tiempo) { tiempo.texto(largo = false) }
    val tamanoValor = if (valorTexto.length >= 7) 16.sp else 20.sp
    val interactionSource = remember { MutableInteractionSource() }

    MinimalCard(
        radius = 18.dp,
        borderColor = tema.linea.copy(alpha = 0.65f),
        modifier = modifier
            .tactilePressScale(0.96f, interactionSource)
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onOpenDetalle,
                onLongClick = onOpenDetalle,
            ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(78.dp)
                .padding(horizontal = 10.dp, vertical = 8.dp),
        ) {
            Text(
                text = fechaCorta,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = tema.textoSecundario,
                maxLines = 1,
                modifier = Modifier.align(Alignment.TopStart),
            )
            Text(
                text = valorTexto,
                style = TextStyle(
                    fontSize = tamanoValor,
                    fontWeight = FontWeight.ExtraBold,
                    fontFeatureSettings = "tnum",
                ),
                color = valorColor,
                textAlign = TextAlign.Center,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.Center)
                    .padding(top = 10.dp),
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun TiempoRowNormalCard(
    tiempo: Tiempo,
    modifier: Modifier = Modifier,
    onOpenDetalle: () -> Unit,
) {
    val tema = LocalTemaApp.current
    val valorColor = when (tiempo.penalizacion) {
        PenalizacionTiempo.DNF -> tema.colorPeligro
        PenalizacionTiempo.MAS_DOS -> tema.acento
        PenalizacionTiempo.NINGUNA -> tema.texto
    }
    val interactionSource = remember { MutableInteractionSource() }

    MinimalCard(
        radius = 16.dp,
        modifier = modifier
            .tactilePressScale(0.975f, interactionSource)
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onOpenDetalle,
                onLongClick = onOpenDetalle,
            ),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = tiempo.texto(largo = true),
                    style = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold, fontFeatureSettings = "tnum", letterSpacing = (-0.5).sp),
                    color = valorColor,
                )
                Text(
                    text = formatDateDdMmYyHhMm(tiempo.fechaEpochMillis),
                    style = TextStyle(fontSize = 12.sp, fontFeatureSettings = "tnum"),
                    color = tema.textoSecundario,
                )
            }
            if (tiempo.scramble.isNotEmpty()) {
                Text(
                    text = tiempo.scramble,
                    fontFamily = LocalMonoFont.current,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    color = tema.textoSecundario,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Preview(showBackground = true, heightDp = 760)
@Composable
private fun ListaTiemposRetroPreview() {
    TimeCuberTheme(TemaVisual.RetroClaro) {
        ListaTiemposScreen(PreviewSampleData.tiemposDemo.reversed(), "3x3", Orden.FECHA, {}, { _, _ -> }, {}, {})
    }
}

@Preview(showBackground = true, heightDp = 760)
@Composable
private fun ListaTiemposNormalPreview() {
    TimeCuberTheme(TemaApp.AZUL_NOCHE) {
        ListaTiemposScreen(PreviewSampleData.tiemposDemo.reversed(), "3x3", Orden.FECHA, {}, { _, _ -> }, {}, {})
    }
}
