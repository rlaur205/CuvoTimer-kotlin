package org.example.project.ui.tiempos

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.model.Orden
import org.example.project.model.PenalizacionTiempo
import org.example.project.model.Tiempo
import org.example.project.platform.formatDateDdMmYyHhMm
import org.example.project.theme.LocalTemaApp
import org.example.project.theme.TemaApp
import org.example.project.ui.components.BrutalCard
import org.example.project.ui.components.BrutalCenteredTagDivider
import org.example.project.ui.components.BrutalEmptyState
import org.example.project.ui.components.BrutalIconButton
import org.example.project.ui.components.BrutalTopBar
import org.example.project.ui.components.PreviewSampleData
import org.example.project.ui.components.TimeCuberTheme
import org.example.project.ui.components.brutalShadow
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
) {
    val tema = LocalTemaApp.current
    var mostrarOrden by remember { mutableStateOf(false) }
    var confirmarEliminarTodos by remember { mutableStateOf(false) }
    var detalleId by remember { mutableStateOf<String?>(null) }

    val tiempoDetalle = remember(detalleId, tiempos) {
        detalleId?.let { id -> tiempos.firstOrNull { it.id == id } }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(tema.fondo),
    ) {
        BrutalTopBar(
            title = "Tiempos",
            subtitle = "ORDEN · ${ordenActual.titulo}",
            trailing = {
                BrutalIconButton(
                    icon = AppIcons.SortArrows,
                    contentDescription = "Ordenar tiempos",
                    onClick = { mostrarOrden = true },
                    tint = tema.texto,
                )
                BrutalIconButton(
                    icon = AppIcons.Trash,
                    contentDescription = "Eliminar todos los tiempos",
                    onClick = { confirmarEliminarTodos = true },
                    containerColor = if (tiempos.isNotEmpty()) tema.colorPeligroFondoSuave else tema.superficie,
                    tint = tema.colorPeligro,
                    enabled = tiempos.isNotEmpty(),
                )
            },
        )

        if (tiempos.isEmpty()) {
            BrutalEmptyState(
                icon = AppIcons.Stopwatch,
                titulo = "Sin tiempos todavía",
                descripcion = "Tus resoluciones aparecerán aquí en cuanto completes tu primer solve.",
                modifier = Modifier.weight(1f),
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item(key = "divider-tag") {
                    BrutalCenteredTagDivider(texto = "SOLVES · ${tiempos.size}")
                }
                itemsIndexed(tiempos, key = { _, t -> t.id }) { idx, tiempo ->
                    TiempoRowBrutalCard(
                        tiempo = tiempo,
                        numero = tiempos.size - idx,
                        onOpenDetalle = { detalleId = tiempo.id },
                    )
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
            title = { Text("ORDENAR TIEMPOS", fontSize = 17.sp, fontWeight = FontWeight.Black, letterSpacing = 0.8.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Orden.entries.forEach { orden ->
                        val activo = orden == ordenActual
                        val shape = RoundedCornerShape(10.dp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(shape)
                                .background(if (activo) tema.rellenoInvertido else tema.fondo)
                                .border(1.5.dp, tema.bordeBrutal, shape)
                                .clickable {
                                    onCambiarOrden(orden)
                                    mostrarOrden = false
                                }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = orden.titulo.uppercase(),
                                color = if (activo) tema.textoInvertido else tema.texto,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp,
                                letterSpacing = 0.8.sp,
                                modifier = Modifier.weight(1f),
                            )
                            if (activo) {
                                Icon(
                                    imageVector = AppIcons.Check,
                                    contentDescription = null,
                                    tint = tema.textoInvertido,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { mostrarOrden = false }) {
                    Text("CERRAR", color = tema.textoSecundario, fontWeight = FontWeight.Bold)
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
            title = { Text("ELIMINAR TIEMPOS", fontWeight = FontWeight.Black, letterSpacing = 0.6.sp) },
            text = { Text("¿Seguro que quieres eliminar TODOS los tiempos de esta sesión?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onEliminarTodos()
                        confirmarEliminarTodos = false
                    },
                ) {
                    Text("ELIMINAR", color = tema.colorPeligro, fontWeight = FontWeight.Black)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmarEliminarTodos = false }) {
                    Text("CANCELAR", color = tema.textoSecundario, fontWeight = FontWeight.Bold)
                }
            },
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TiempoRowBrutalCard(
    tiempo: Tiempo,
    numero: Int,
    onOpenDetalle: () -> Unit,
) {
    val tema = LocalTemaApp.current
    val shape = RoundedCornerShape(14.dp)

    val valorColor = when (tiempo.penalizacion) {
        PenalizacionTiempo.DNF -> tema.colorPeligro
        PenalizacionTiempo.MAS_DOS -> tema.acento
        PenalizacionTiempo.NINGUNA -> tema.texto
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .brutalShadow(radius = 14.dp, shadowColor = tema.sombraBrutal, offsetX = 2.5.dp, offsetY = 3.dp)
            .clip(shape)
            .background(tema.superficie)
            .border(1.7.dp, tema.bordeBrutal, shape)
            .combinedClickable(onClick = onOpenDetalle, onLongClick = onOpenDetalle)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                // Etiqueta negra tipo Droplert `AMAZON`
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(tema.rellenoInvertido)
                        .padding(horizontal = 7.dp, vertical = 3.dp),
                ) {
                    Text(
                        text = "#$numero",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = tema.textoInvertido,
                    )
                }

                if (tiempo.penalizacion != PenalizacionTiempo.NINGUNA) {
                    val badgeBg = if (tiempo.penalizacion == PenalizacionTiempo.DNF) tema.colorPeligro else tema.colorAmarilloBrutal
                    val badgeFg = if (tiempo.penalizacion == PenalizacionTiempo.DNF) androidx.compose.ui.graphics.Color(0xFFFAF7EE) else androidx.compose.ui.graphics.Color(0xFF141414)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(badgeBg)
                            .border(1.2.dp, tema.bordeBrutal, RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                    ) {
                        Text(
                            text = tiempo.penalizacion.titulo,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            color = badgeFg,
                        )
                    }
                }

                Text(
                    text = formatDateDdMmYyHhMm(tiempo.fechaEpochMillis),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = tema.textoSecundario,
                )
            }

            Text(
                text = tiempo.texto(largo = true),
                style = TextStyle(
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    fontFeatureSettings = "tnum",
                    letterSpacing = (-0.6).sp,
                ),
                color = valorColor,
            )
        }

        if (tiempo.scramble.isNotEmpty()) {
            Text(
                text = tiempo.scramble,
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                lineHeight = 16.sp,
                color = tema.textoSecundario,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Preview(showBackground = true, heightDp = 760)
@Composable
private fun ListaTiemposBrutalLightPreview() {
    TimeCuberTheme(TemaApp.CLARO) {
        ListaTiemposScreen(
            tiempos = PreviewSampleData.tiemposDemo.reversed(),
            categoriaSesion = "3x3",
            ordenActual = Orden.FECHA,
            onCambiarOrden = {},
            onPenalizar = { _, _ -> },
            onEliminarUno = {},
            onEliminarTodos = {},
        )
    }
}

@Preview(showBackground = true, heightDp = 760)
@Composable
private fun ListaTiemposBrutalDarkPreview() {
    TimeCuberTheme(TemaApp.OSCURO) {
        ListaTiemposScreen(
            tiempos = PreviewSampleData.tiemposDemo.reversed(),
            categoriaSesion = "3x3",
            ordenActual = Orden.FECHA,
            onCambiarOrden = {},
            onPenalizar = { _, _ -> },
            onEliminarUno = {},
            onEliminarTodos = {},
        )
    }
}
