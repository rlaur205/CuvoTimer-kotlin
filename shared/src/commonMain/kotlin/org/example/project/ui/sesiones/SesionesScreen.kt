package org.example.project.ui.sesiones

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.model.Sesion
import org.example.project.theme.LocalTemaApp
import org.example.project.theme.TemaApp
import org.example.project.ui.components.BrutalActionButton
import org.example.project.ui.components.BrutalBox
import org.example.project.ui.components.BrutalCenteredTagDivider
import org.example.project.ui.components.BrutalTopBar
import org.example.project.ui.components.PreviewSampleData
import org.example.project.ui.components.TimeCuberTheme
import org.example.project.ui.components.brutalShadow
import org.example.project.ui.icons.AppIcons
import org.example.project.ui.icons.IconoPuzzle

private val BadgePalette = listOf(
    Color(0xFF0E7C4D), // Emerald
    Color(0xFF0284C7), // Sky Cobalt
    Color(0xFF6D28D9), // Violet
    Color(0xFFC0267A), // Berry
    Color(0xFFD97706), // Amber
    Color(0xFFDC5449), // Coral
)

@Composable
fun SesionesScreen(
    sesiones: List<Sesion>,
    idSesionActual: String,
    onSeleccionar: (Sesion) -> Unit,
    onCrear: (String, String) -> Boolean,
    onEliminar: (Sesion) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    var mostrarCrear by remember { mutableStateOf(false) }
    var sesionAEliminar by remember { mutableStateOf<Sesion?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(tema.fondo),
    ) {
        BrutalTopBar(
            title = "Sesiones",
            subtitle = "MANTÉN PULSADO PARA ELIMINAR",
        )

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item(key = "header-divider") {
                BrutalCenteredTagDivider(texto = "ACTIVAS · ${sesiones.size}")
            }
            itemsIndexed(sesiones, key = { _, s -> s.id }) { idx, sesion ->
                SesionRowBrutalCard(
                    sesion = sesion,
                    badgeColor = BadgePalette[idx % BadgePalette.size],
                    seleccionada = sesion.id == idSesionActual,
                    onClick = { onSeleccionar(sesion) },
                    onLongClick = { sesionAEliminar = sesion },
                )
            }
        }

        // Botón inferior ancho estilo Droplert `+ ADD ANOTHER`
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            BrutalActionButton(
                texto = "+ Nueva sesión",
                containerColor = tema.colorAmarilloBrutal,
                textColor = Color(0xFF141414),
                onClick = { mostrarCrear = true },
            )
        }
    }

    if (mostrarCrear) {
        CrearSesionSheet(
            onCrear = onCrear,
            onDismiss = { mostrarCrear = false },
        )
    }

    val objetivoEliminar = sesionAEliminar
    if (objetivoEliminar != null) {
        if (sesiones.size <= 1) {
            AlertDialog(
                onDismissRequest = { sesionAEliminar = null },
                containerColor = tema.superficie,
                titleContentColor = tema.texto,
                textContentColor = tema.textoSecundario,
                title = { Text("NO SE PUEDE ELIMINAR", fontWeight = FontWeight.Black) },
                text = { Text("Debe quedar al menos una sesión en la lista.") },
                confirmButton = {
                    TextButton(onClick = { sesionAEliminar = null }) {
                        Text("ACEPTAR", color = tema.acento, fontWeight = FontWeight.Black)
                    }
                },
            )
        } else {
            AlertDialog(
                onDismissRequest = { sesionAEliminar = null },
                containerColor = tema.superficie,
                titleContentColor = tema.texto,
                textContentColor = tema.textoSecundario,
                title = { Text("ELIMINAR SESIÓN", fontWeight = FontWeight.Black) },
                text = { Text("¿Seguro que deseas eliminar «${objetivoEliminar.nombre}» (${objetivoEliminar.categoria})?") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            onEliminar(objetivoEliminar)
                            sesionAEliminar = null
                        },
                    ) {
                        Text("ELIMINAR", color = tema.colorPeligro, fontWeight = FontWeight.Black)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { sesionAEliminar = null }) {
                        Text("CANCELAR", color = tema.textoSecundario, fontWeight = FontWeight.Bold)
                    }
                },
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SesionRowBrutalCard(
    sesion: Sesion,
    badgeColor: Color,
    seleccionada: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    val tema = LocalTemaApp.current
    val shape = RoundedCornerShape(14.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .brutalShadow(
                radius = 14.dp,
                shadowColor = if (seleccionada) tema.acento else tema.sombraBrutal,
                offsetX = 2.5.dp,
                offsetY = 3.dp,
            )
            .clip(shape)
            .background(tema.superficie)
            .border(if (seleccionada) 2.2.dp else 1.7.dp, tema.bordeBrutal, shape)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        BrutalBox(
            modifier = Modifier.size(44.dp),
            radius = 11.dp,
            containerColor = if (seleccionada) tema.acento else badgeColor,
            borderColor = tema.bordeBrutal,
            shadowColor = tema.sombraBrutal,
            borderWidth = 1.5.dp,
            shadowX = 2.dp,
            shadowY = 2.dp,
        ) {
            IconoPuzzle(
                categoria = sesion.categoria,
                size = 26.dp,
                tint = Color(0xFFFAF7EE),
                multiplicadorTrazo = 1.45f,
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = sesion.nombre,
                color = tema.texto,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(5.dp))
                        .background(tema.rellenoInvertido)
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = sesion.categoria.uppercase(),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = tema.textoInvertido,
                    )
                }
                Text(
                    text = "${sesion.tiempos.size} solves",
                    fontFamily = FontFamily.Monospace,
                    color = tema.textoSecundario,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        if (seleccionada) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(tema.colorMejor)
                    .border(1.5.dp, tema.bordeBrutal, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = AppIcons.Check,
                    contentDescription = "Sesión actual",
                    tint = tema.textoSobreMejor,
                    modifier = Modifier.size(15.dp),
                )
            }
        }
    }
}

@Preview(showBackground = true, heightDp = 760)
@Composable
private fun SesionesBrutalLightPreview() {
    TimeCuberTheme(TemaApp.CLARO) {
        SesionesScreen(
            sesiones = PreviewSampleData.sesionesDemo,
            idSesionActual = PreviewSampleData.sesionesDemo.first().id,
            onSeleccionar = {},
            onCrear = { _, _ -> true },
            onEliminar = {},
        )
    }
}

@Preview(showBackground = true, heightDp = 760)
@Composable
private fun SesionesBrutalDarkPreview() {
    TimeCuberTheme(TemaApp.OSCURO) {
        SesionesScreen(
            sesiones = PreviewSampleData.sesionesDemo,
            idSesionActual = PreviewSampleData.sesionesDemo.first().id,
            onSeleccionar = {},
            onCrear = { _, _ -> true },
            onEliminar = {},
        )
    }
}
