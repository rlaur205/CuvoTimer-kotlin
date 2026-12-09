package org.example.project.ui.ajustes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.model.IdiomaAjuste
import org.example.project.theme.LocalModoRetro
import org.example.project.theme.LocalMonoFont
import org.example.project.theme.LocalTemaApp
import org.example.project.theme.TemaVisual
import org.example.project.ui.components.AdaptiveCard
import org.example.project.ui.components.AdaptiveEmptyState
import org.example.project.ui.components.BrutalPillTag
import org.example.project.ui.components.TimeCuberTheme
import org.example.project.ui.icons.AppIcons

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IdiomaSelectorSheet(
    idiomaActual: IdiomaAjuste,
    onSelect: (IdiomaAjuste) -> Unit,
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
        IdiomaSelectorContent(idiomaActual, onSelect, onDismiss)
    }
}

@Composable
fun IdiomaSelectorContent(
    idiomaActual: IdiomaAjuste,
    onSelect: (IdiomaAjuste) -> Unit,
    onDismiss: () -> Unit,
) {
    val tema = LocalTemaApp.current
    val retro = LocalModoRetro.current

    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            if (retro) BrutalPillTag(texto = "IDIOMA") else Text("Idioma", color = tema.texto, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            TextButton(onClick = onDismiss) {
                Text(if (retro) "LISTO" else "Listo", color = tema.acento, fontWeight = FontWeight.Bold)
            }
        }

        AdaptiveCard(radius = 16.dp) {
            IdiomaAjuste.entries.forEachIndexed { idx, idioma ->
                val selected = idioma == idiomaActual
                val rowBg = if (selected && retro) tema.rellenoInvertido else tema.superficie
                val fg = if (selected && retro) tema.textoInvertido else tema.texto
                val subFg = if (selected && retro) tema.textoInvertido.copy(alpha = 0.78f) else tema.textoSecundario

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(rowBg)
                        .clickable { onSelect(idioma) }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(idioma.nombre, color = fg, fontSize = 15.sp, fontWeight = if (retro) FontWeight.ExtraBold else FontWeight.SemiBold)
                        if (idioma.detalle != null) Text(idioma.detalle, color = subFg, fontSize = 12.sp)
                    }
                    if (selected) {
                        Icon(AppIcons.Check, "Seleccionado", tint = if (retro) tema.textoInvertido else tema.acento, modifier = Modifier.size(16.dp))
                    }
                }
                if (idx < IdiomaAjuste.entries.lastIndex) {
                    HorizontalDivider(color = tema.linea.copy(alpha = if (retro) 0.18f else 0.45f))
                }
            }
        }

        Text(
            text = "La selección es una preferencia local de esta pantalla y no cambia el idioma de la app.",
            fontFamily = if (retro) LocalMonoFont.current else FontFamily.Default,
            color = tema.textoSecundario,
            fontSize = if (retro) 11.sp else 12.sp,
            lineHeight = 16.sp,
            modifier = Modifier.padding(horizontal = 4.dp),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LicenciasSheet(onDismiss: () -> Unit) {
    val tema = LocalTemaApp.current
    val retro = LocalModoRetro.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = if (retro) tema.fondo else tema.superficie,
        contentColor = tema.texto,
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
                if (retro) BrutalPillTag(texto = "LICENCIAS DE TERCEROS") else Text("Licencias de terceros", color = tema.texto, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                TextButton(onClick = onDismiss) {
                    Text(if (retro) "LISTO" else "Listo", color = tema.acento, fontWeight = FontWeight.Bold)
                }
            }
            AdaptiveEmptyState(
                icon = AppIcons.Document,
                titulo = "Licencias de terceros",
                descripcion = "El listado de dependencias y sus licencias se incorporará en una próxima versión.",
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun IdiomaPreview() {
    TimeCuberTheme(TemaVisual.RetroClaro) {
        Column(modifier = Modifier.background(TemaVisual.RetroClaro.fondo).padding(top = 12.dp)) {
            IdiomaSelectorContent(IdiomaAjuste.SISTEMA, {}, {})
        }
    }
}
