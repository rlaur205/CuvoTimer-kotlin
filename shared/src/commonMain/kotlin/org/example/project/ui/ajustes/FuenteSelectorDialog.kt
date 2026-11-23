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
import org.example.project.theme.LocalModoRetro
import org.example.project.theme.LocalMonoFont
import org.example.project.theme.LocalTemaApp
import org.example.project.theme.TemaVisual
import org.example.project.ui.components.AdaptiveCard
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
    val retro = LocalModoRetro.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = if (retro) tema.fondo else tema.superficie,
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
    val retro = LocalModoRetro.current

    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = 18.dp).padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            if (retro) BrutalPillTag(texto = titulo) else Text(titulo, color = tema.texto, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            TextButton(onClick = onDismiss) {
                Text(if (retro) "CERRAR" else "Cerrar", color = tema.acento, fontWeight = FontWeight.Bold)
            }
        }

        AdaptiveCard(radius = 16.dp) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp),
                contentPadding = PaddingValues(vertical = 4.dp),
            ) {
                itemsIndexed(opciones, key = { _, o -> o.id }) { idx, opcion ->
                    val active = opcion == seleccion
                    val rowBg = if (active && retro) tema.rellenoInvertido else tema.superficie
                    val titleFg = if (active && retro) tema.textoInvertido else tema.texto
                    val sampleFg = if (active && retro) tema.textoInvertido.copy(alpha = 0.85f) else tema.textoSecundario

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(rowBg)
                            .clickable { onSelect(opcion) }
                            .padding(horizontal = 16.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        val monoFont = LocalMonoFont.current
                        Text(
                            text = opcion.nombre,
                            style = opcion.textStyle(sizeSp = 15f, monoFontOverride = monoFont),
                            color = titleFg,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Text(ejemplo, style = opcion.textStyle(sizeSp = 14f, monoFontOverride = monoFont), color = sampleFg, maxLines = 1)
                        if (active) {
                            Icon(
                                imageVector = AppIcons.Check,
                                contentDescription = "Seleccionado",
                                tint = if (retro) tema.textoInvertido else tema.acento,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                    if (idx < opciones.lastIndex) {
                        HorizontalDivider(color = tema.linea.copy(alpha = if (retro) 0.16f else 0.45f))
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun FuenteSelectorPreview() {
    TimeCuberTheme(TemaVisual.RetroClaro) {
        Column(modifier = Modifier.background(TemaVisual.RetroClaro.fondo).padding(top = 12.dp)) {
            FuenteSelectorContent("Fuente del scramble", FuenteScrambleAjuste.entries, FuenteScrambleAjuste.PREDETERMINADO, "R U2 F′", {}, {})
        }
    }
}
