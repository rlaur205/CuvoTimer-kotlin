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
import org.example.project.theme.LocalTemaApp
import org.example.project.theme.TemaApp
import org.example.project.ui.components.BrutalCard
import org.example.project.ui.components.BrutalEmptyState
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
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = tema.fondo,
        contentColor = tema.texto,
    ) {
        IdiomaSelectorContent(
            idiomaActual = idiomaActual,
            onSelect = onSelect,
            onDismiss = onDismiss,
        )
    }
}

@Composable
fun IdiomaSelectorContent(
    idiomaActual: IdiomaAjuste,
    onSelect: (IdiomaAjuste) -> Unit,
    onDismiss: () -> Unit,
) {
    val tema = LocalTemaApp.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BrutalPillTag(texto = "IDIOMA")
            Spacer(Modifier.weight(1f))
            TextButton(onClick = onDismiss) {
                Text("LISTO", color = tema.acento, fontWeight = FontWeight.Black)
            }
        }

        BrutalCard(radius = 16.dp) {
            IdiomaAjuste.entries.forEachIndexed { idx, idioma ->
                val selected = idioma == idiomaActual
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (selected) tema.rellenoInvertido else tema.superficie)
                        .clickable { onSelect(idioma) }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = idioma.nombre,
                            color = if (selected) tema.textoInvertido else tema.texto,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        if (idioma.detalle != null) {
                            Text(
                                text = idioma.detalle,
                                color = if (selected) tema.textoInvertido.copy(alpha = 0.78f) else tema.textoSecundario,
                                fontSize = 12.sp,
                            )
                        }
                    }
                    if (selected) {
                        Icon(
                            imageVector = AppIcons.Check,
                            contentDescription = "Seleccionado",
                            tint = tema.textoInvertido,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
                if (idx < IdiomaAjuste.entries.lastIndex) {
                    HorizontalDivider(color = tema.bordeBrutal.copy(alpha = 0.18f))
                }
            }
        }

        Text(
            text = "La selección es una preferencia local de esta pantalla y no cambia el idioma de la app.",
            fontFamily = FontFamily.Monospace,
            color = tema.textoSecundario,
            fontSize = 11.sp,
            lineHeight = 16.sp,
            modifier = Modifier.padding(horizontal = 4.dp),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LicenciasSheet(onDismiss: () -> Unit) {
    val tema = LocalTemaApp.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = tema.fondo,
        contentColor = tema.texto,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BrutalPillTag(texto = "LICENCIAS DE TERCEROS")
                Spacer(Modifier.weight(1f))
                TextButton(onClick = onDismiss) {
                    Text("LISTO", color = tema.acento, fontWeight = FontWeight.Black)
                }
            }
            BrutalEmptyState(
                icon = AppIcons.Document,
                titulo = "Licencias de terceros",
                descripcion = "El listado de dependencias y sus licencias se incorporará en una próxima versión.",
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun IdiomaBrutalPreview() {
    TimeCuberTheme(TemaApp.CLARO) {
        Column(modifier = Modifier.background(TemaApp.CLARO.fondo).padding(top = 12.dp)) {
            IdiomaSelectorContent(
                idiomaActual = IdiomaAjuste.SISTEMA,
                onSelect = {},
                onDismiss = {},
            )
        }
    }
}
