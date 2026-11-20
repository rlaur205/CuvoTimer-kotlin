package org.example.project.ui.tiempos

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.model.PenalizacionTiempo
import org.example.project.model.Tiempo
import org.example.project.platform.formatDateDdMmYyHhMm
import org.example.project.theme.LocalTemaApp
import org.example.project.theme.TemaApp
import org.example.project.ui.components.BrutalCard
import org.example.project.ui.components.BrutalIconButton
import org.example.project.ui.components.BrutalPillTag
import org.example.project.ui.components.BrutalSegmentedControl
import org.example.project.ui.components.PreviewSampleData
import org.example.project.ui.components.TimeCuberTheme
import org.example.project.ui.icons.AppIcons
import org.example.project.ui.icons.ScrambleDiagramaCanvas

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TiempoDetalleSheet(
    tiempo: Tiempo,
    categoria: String,
    onAplicarPenalizacion: (PenalizacionTiempo) -> Unit,
    onEliminar: () -> Unit,
    onDismiss: () -> Unit,
) {
    val tema = LocalTemaApp.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = tema.fondo,
        contentColor = tema.texto,
    ) {
        TiempoDetalleContent(
            tiempo = tiempo,
            categoria = categoria,
            onAplicarPenalizacion = onAplicarPenalizacion,
            onEliminar = onEliminar,
            onDismiss = onDismiss,
        )
    }
}

@Composable
fun TiempoDetalleContent(
    tiempo: Tiempo,
    categoria: String,
    onAplicarPenalizacion: (PenalizacionTiempo) -> Unit,
    onEliminar: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Cabecera Neo-Brutalista estilo "CURRENT PRICE" card
        BrutalCard(radius = 16.dp) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "RESOLUCIÓN · ${categoria.uppercase()}",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp,
                        color = tema.textoSecundario,
                    )
                    Text(
                        text = tiempo.texto(largo = true),
                        style = TextStyle(
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Black,
                            fontFeatureSettings = "tnum",
                            letterSpacing = (-1).sp,
                        ),
                        color = tema.texto,
                    )
                    Text(
                        text = formatDateDdMmYyHhMm(tiempo.fechaEpochMillis),
                        fontFamily = FontFamily.Monospace,
                        color = tema.textoSecundario,
                        fontSize = 12.sp,
                    )
                }
                TextButton(onClick = onDismiss) {
                    Text("LISTO", color = tema.acento, fontWeight = FontWeight.Black, letterSpacing = 0.8.sp)
                }
            }
        }

        if (tiempo.scramble.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                BrutalPillTag(texto = "SCRAMBLE")
                BrutalCard(radius = 14.dp) {
                    SelectionContainer {
                        Text(
                            text = tiempo.scramble,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 21.sp,
                            color = tema.texto,
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                BrutalPillTag(texto = "DIAGRAMA 2D")
                BrutalCard(radius = 14.dp) {
                    ScrambleDiagramaCanvas(
                        scramble = tiempo.scramble,
                        categoria = categoria,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(185.dp)
                            .padding(12.dp),
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            BrutalIconButton(
                icon = AppIcons.Trash,
                contentDescription = "Eliminar tiempo",
                onClick = onEliminar,
                containerColor = tema.colorPeligroFondoSuave,
                tint = tema.colorPeligro,
            )

            Spacer(Modifier.width(12.dp))

            BrutalSegmentedControl(
                items = listOf(PenalizacionTiempo.DNF, PenalizacionTiempo.MAS_DOS, PenalizacionTiempo.NINGUNA),
                selected = tiempo.penalizacion,
                onSelect = onAplicarPenalizacion,
                modifier = Modifier.weight(1f),
            ) { pen, selected ->
                val tint = if (selected) tema.textoInvertido else tema.texto
                when (pen) {
                    PenalizacionTiempo.DNF -> Text("DNF", color = tint, fontSize = 12.sp, fontWeight = FontWeight.Black)
                    PenalizacionTiempo.MAS_DOS -> Text("+2", color = tint, fontSize = 12.sp, fontWeight = FontWeight.Black)
                    PenalizacionTiempo.NINGUNA -> Icon(
                        imageVector = AppIcons.Check,
                        contentDescription = "Sin penalización",
                        tint = tint,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TiempoDetalleBrutalPreview() {
    TimeCuberTheme(TemaApp.CLARO) {
        Column(modifier = Modifier.background(TemaApp.CLARO.fondo).padding(top = 16.dp)) {
            TiempoDetalleContent(
                tiempo = PreviewSampleData.tiemposDemo[4],
                categoria = "3x3",
                onAplicarPenalizacion = {},
                onEliminar = {},
                onDismiss = {},
            )
        }
    }
}
