package org.example.project.ui.sesiones

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.model.PuzzleCatalog
import org.example.project.model.PuzzleOption
import org.example.project.theme.LocalTemaApp
import org.example.project.theme.TemaApp
import org.example.project.ui.components.BrutalActionButton
import org.example.project.ui.components.BrutalPillTag
import org.example.project.ui.components.TimeCuberTheme
import org.example.project.ui.components.brutalShadow
import org.example.project.ui.icons.AppIcons
import org.example.project.ui.icons.IconoPuzzle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CrearSesionSheet(
    onCrear: (nombre: String, categoria: String) -> Boolean,
    onDismiss: () -> Unit,
) {
    val tema = LocalTemaApp.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = tema.fondo,
        contentColor = tema.texto,
    ) {
        CrearSesionContent(onCrear = onCrear, onDismiss = onDismiss)
    }
}

@Composable
fun CrearSesionContent(
    onCrear: (nombre: String, categoria: String) -> Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    var nombre by remember { mutableStateOf("") }
    var puzzleIdx by remember { mutableIntStateOf(1) }
    var eventoId by remember { mutableStateOf("3x3") }
    var mostrarAlertaInvalido by remember { mutableStateOf(false) }

    val puzzleActual = PuzzleCatalog.puzzles[puzzleIdx]

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = "NUEVA SESIÓN",
            color = tema.texto,
            fontSize = 20.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 0.8.sp,
        )

        // Nombre con contador 0/10
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BrutalPillTag(texto = "NOMBRE")
                Text(
                    text = "${nombre.length}/10",
                    fontFamily = FontFamily.Monospace,
                    color = if (nombre.length >= 10) tema.colorPeligro else tema.textoSecundario,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
            }

            val inputShape = RoundedCornerShape(12.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .brutalShadow(radius = 12.dp, shadowColor = tema.sombraBrutal, offsetX = 2.dp, offsetY = 2.5.dp)
                    .clip(inputShape)
                    .background(tema.superficie)
                    .border(1.8.dp, tema.bordeBrutal, inputShape)
                    .padding(horizontal = 14.dp, vertical = 14.dp),
            ) {
                if (nombre.isEmpty()) {
                    Text(
                        text = "Nombre de la sesión",
                        color = tema.textoTerciario,
                        fontSize = 15.sp,
                    )
                }
                BasicTextField(
                    value = nombre,
                    onValueChange = { nuevo ->
                        nombre = if (nuevo.length > 10) nuevo.take(10) else nuevo
                    },
                    singleLine = true,
                    textStyle = TextStyle(
                        color = tema.texto,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    cursorBrush = SolidColor(tema.acento),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        // Grid 4 columnas × 10 puzzles estilo Check Frequency de Droplert
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            BrutalPillTag(texto = "PUZZLE")

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                PuzzleCatalog.puzzles.chunked(4).forEachIndexed { rowIndex, fila ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        fila.forEachIndexed { colIndex, puzzle ->
                            val idx = rowIndex * 4 + colIndex
                            val selected = idx == puzzleIdx
                            PuzzleBrutalGridCell(
                                puzzle = puzzle,
                                selected = selected,
                                eventoSeleccionado = eventoId,
                                onClick = {
                                    if (puzzleIdx != idx) {
                                        puzzleIdx = idx
                                        eventoId = puzzle.eventos.first().id
                                    }
                                },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        repeat(4 - fila.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }

        AnimatedVisibility(visible = puzzleActual.eventos.size > 1) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                BrutalPillTag(texto = "EVENTO · ${puzzleActual.display}")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    puzzleActual.eventos.forEach { ev ->
                        val activo = ev.id == eventoId
                        val evShape = RoundedCornerShape(10.dp)
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .brutalShadow(radius = 10.dp, shadowColor = tema.sombraBrutal, offsetX = 2.dp, offsetY = 2.dp)
                                .clip(evShape)
                                .background(if (activo) tema.rellenoInvertido else tema.superficie)
                                .border(1.6.dp, tema.bordeBrutal, evShape)
                                .clickable { eventoId = ev.id }
                                .padding(horizontal = 8.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = if (ev.badge.isEmpty()) ev.nombre else "${ev.nombre} (${ev.badge})",
                                color = if (activo) tema.textoInvertido else tema.texto,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (activo) {
                                Icon(
                                    imageVector = AppIcons.Check,
                                    contentDescription = null,
                                    tint = tema.textoInvertido,
                                    modifier = Modifier.padding(start = 4.dp).size(12.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        BrutalActionButton(
            texto = "+ Crear sesión",
            containerColor = tema.acento,
            textColor = tema.textoSobreAcento,
            onClick = {
                if (onCrear(nombre, eventoId)) {
                    onDismiss()
                } else {
                    mostrarAlertaInvalido = true
                }
            },
        )
    }

    if (mostrarAlertaInvalido) {
        AlertDialog(
            onDismissRequest = { mostrarAlertaInvalido = false },
            containerColor = tema.superficie,
            titleContentColor = tema.texto,
            textContentColor = tema.textoSecundario,
            title = { Text("NOMBRE INVÁLIDO", fontWeight = FontWeight.Black) },
            text = { Text("El nombre no puede estar vacío y tiene un máximo de 10 caracteres.") },
            confirmButton = {
                TextButton(onClick = { mostrarAlertaInvalido = false }) {
                    Text("ACEPTAR", color = tema.acento, fontWeight = FontWeight.Black)
                }
            },
        )
    }
}

@Composable
private fun PuzzleBrutalGridCell(
    puzzle: PuzzleOption,
    selected: Boolean,
    eventoSeleccionado: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    val bg = if (selected) tema.rellenoInvertido else tema.superficie
    val fg = if (selected) tema.textoInvertido else tema.texto
    val iconCat = if (selected) eventoSeleccionado else puzzle.id
    val label = if (selected) {
        val ev = puzzle.eventos.firstOrNull { it.id == eventoSeleccionado } ?: puzzle.eventos.first()
        if (ev.badge.isEmpty()) puzzle.display else "${puzzle.display} ${ev.badge}"
    } else {
        puzzle.display
    }

    val shape = RoundedCornerShape(11.dp)
    Box(
        modifier = modifier
            .brutalShadow(radius = 11.dp, shadowColor = tema.sombraBrutal, offsetX = 2.dp, offsetY = 2.5.dp)
            .height(64.dp)
            .clip(shape)
            .background(bg)
            .border(1.6.dp, tema.bordeBrutal, shape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(horizontal = 4.dp),
        ) {
            IconoPuzzle(categoria = iconCat, size = 24.dp, tint = fg)
            Text(
                text = label,
                color = fg,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (puzzle.eventos.size > 1 && !selected) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(5.dp)
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(tema.acento),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CrearSesionBrutalPreview() {
    TimeCuberTheme(TemaApp.CLARO) {
        Column(modifier = Modifier.background(TemaApp.CLARO.fondo).padding(top = 16.dp)) {
            CrearSesionContent(onCrear = { _, _ -> true }, onDismiss = {})
        }
    }
}
