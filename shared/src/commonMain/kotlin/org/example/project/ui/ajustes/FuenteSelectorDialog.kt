package org.example.project.ui.ajustes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.model.FuenteAjuste
import org.example.project.model.FuenteScrambleAjuste
import org.example.project.theme.LocalTemaApp
import org.example.project.theme.TemaApp
import org.example.project.ui.components.BrutalCard
import org.example.project.ui.components.BrutalPillTag
import org.example.project.ui.components.TimeCuberTheme
import org.example.project.ui.icons.AppIcons

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <F : FuenteAjuste> FuenteSelectorSheet(
    titulo: String,
    opciones: List<F>,
    seleccion: F,
    ejemplo: String,
    onSelect: (F) -> Unit,
    onDismiss: () -> Unit,
) {
    val tema = LocalTemaApp.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = tema.fondo,
        contentColor = tema.texto,
    ) {
        FuenteSelectorContent(
            titulo = titulo,
            opciones = opciones,
            seleccion = seleccion,
            ejemplo = ejemplo,
            onSelect = {
                onSelect(it)
                onDismiss()
            },
            onDismiss = onDismiss,
        )
    }
}

@Composable
fun <F : FuenteAjuste> FuenteSelectorContent(
    titulo: String,
    opciones: List<F>,
    seleccion: F,
    ejemplo: String,
    onSelect: (F) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp)
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BrutalPillTag(texto = titulo)
            Spacer(Modifier.weight(1f))
            TextButton(onClick = onDismiss) {
                Text("CERRAR", color = tema.acento, fontWeight = FontWeight.Black)
            }
        }

        BrutalCard(radius = 16.dp) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp),
                contentPadding = PaddingValues(vertical = 4.dp),
            ) {
                itemsIndexed(opciones, key = { _, o -> o.id }) { idx, opcion ->
                    val active = opcion == seleccion
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (active) tema.rellenoInvertido else tema.superficie)
                            .clickable { onSelect(opcion) }
                            .padding(horizontal = 16.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = opcion.nombre,
                            style = opcion.textStyle(sizeSp = 15f),
                            color = if (active) tema.textoInvertido else tema.texto,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = ejemplo,
                            style = opcion.textStyle(sizeSp = 14f),
                            color = if (active) tema.textoInvertido.copy(alpha = 0.85f) else tema.textoSecundario,
                            maxLines = 1,
                        )
                        if (active) {
                            Icon(
                                imageVector = AppIcons.Check,
                                contentDescription = "Seleccionado",
                                tint = tema.textoInvertido,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                    if (idx < opciones.lastIndex) {
                        HorizontalDivider(color = tema.bordeBrutal.copy(alpha = 0.16f))
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun FuenteSelectorBrutalPreview() {
    TimeCuberTheme(TemaApp.CLARO) {
        Column(modifier = Modifier.background(TemaApp.CLARO.fondo).padding(top = 12.dp)) {
            FuenteSelectorContent(
                titulo = "Fuente del scramble",
                opciones = FuenteScrambleAjuste.entries,
                seleccion = FuenteScrambleAjuste.PREDETERMINADO,
                ejemplo = "R U2 F′",
                onSelect = {},
                onDismiss = {},
            )
        }
    }
}
