package org.example.project.ui.ajustes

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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.theme.BloqueTema
import org.example.project.theme.LocalTemaApp
import org.example.project.theme.TemaApp
import org.example.project.ui.components.BrutalPillTag
import org.example.project.ui.components.TimeCuberTheme
import org.example.project.ui.components.brutalShadow
import org.example.project.ui.icons.AppIcons

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TemaSelectorSheet(
    temaElegido: TemaApp,
    onSelect: (TemaApp) -> Unit,
    onDismiss: () -> Unit,
) {
    val tema = LocalTemaApp.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = tema.fondo,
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
    temaElegido: TemaApp,
    onSelect: (TemaApp) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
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
            BrutalPillTag(texto = "16 TEMAS NEO-BRUTALES")
            Spacer(Modifier.weight(1f))
            TextButton(onClick = onDismiss) {
                Text("LISTO", color = tema.acento, fontWeight = FontWeight.Black)
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            TemaApp.entries.chunked(4).forEach { fila ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    fila.forEach { opcion ->
                        TarjetaTemaBrutal(
                            tema = opcion,
                            seleccionado = opcion == temaElegido,
                            onClick = { onSelect(opcion) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    repeat(4 - fila.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
private fun TarjetaTemaBrutal(
    tema: TemaApp,
    seleccionado: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val actual = LocalTemaApp.current
    val shape = RoundedCornerShape(10.dp)

    Column(
        modifier = modifier.clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .brutalShadow(
                    radius = 10.dp,
                    shadowColor = if (seleccionado) actual.acento else actual.sombraBrutal,
                    offsetX = 2.dp,
                    offsetY = 2.5.dp,
                )
                .height(66.dp)
                .clip(shape)
                .background(tema.fondo)
                .border(
                    width = if (seleccionado) 2.2.dp else 1.5.dp,
                    color = actual.bordeBrutal,
                    shape = shape,
                )
                .padding(6.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(tema.superficie)
                        .border(1.dp, tema.bordeBrutal, RoundedCornerShape(5.dp))
                        .padding(5.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Box(Modifier.fillMaxWidth().height(4.dp).clip(CircleShape).background(tema.acento))
                    Box(Modifier.fillMaxWidth(0.75f).height(3.dp).clip(CircleShape).background(tema.estilo(BloqueTema.RESUMEN).acento))
                    Box(Modifier.fillMaxWidth(0.55f).height(3.dp).clip(CircleShape).background(tema.texto.copy(alpha = 0.45f)))
                }
                Box(Modifier.fillMaxWidth().height(3.dp).clip(CircleShape).background(tema.bordeBrutal.copy(alpha = 0.6f)))
            }

            if (seleccionado) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(actual.rellenoInvertido)
                        .border(1.dp, actual.bordeBrutal, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = AppIcons.Check,
                        contentDescription = null,
                        tint = actual.textoInvertido,
                        modifier = Modifier.size(10.dp),
                    )
                }
            }
        }

        Text(
            text = tema.nombre.uppercase(),
            fontFamily = FontFamily.Monospace,
            color = if (seleccionado) actual.texto else actual.textoSecundario,
            fontSize = 10.sp,
            fontWeight = if (seleccionado) FontWeight.Black else FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun TemaSelectorBrutalPreview() {
    TimeCuberTheme(TemaApp.CLARO) {
        Column(modifier = Modifier.background(TemaApp.CLARO.fondo).padding(top = 12.dp)) {
            TemaSelectorContent(
                temaElegido = TemaApp.CLARO,
                onSelect = {},
                onDismiss = {},
            )
        }
    }
}
