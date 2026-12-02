package org.example.project.ui.competencia

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.example.project.model.CompetenciaSimulada
import org.example.project.model.ConfiguracionCompetencia
import org.example.project.model.ResultadoCompetencia
import org.example.project.model.textoMarcaCompetencia
import org.example.project.platform.formatDateDdMmYyHhMm
import org.example.project.theme.LocalTemaApp
import org.example.project.ui.icons.AppIcons

@Composable
fun HistorialCompetenciasScreen(historial: List<CompetenciaSimulada>, onEliminar: (String) -> Unit, onRepetir: (ConfiguracionCompetencia) -> Unit, modifier: Modifier = Modifier) {
    val tema = LocalTemaApp.current
    var seleccionId by remember { mutableStateOf<String?>(null) }
    var revelarId by remember { mutableStateOf<String?>(null) }
    var eliminarId by remember { mutableStateOf<String?>(null) }
    val seleccion = historial.firstOrNull { it.id == seleccionId }
    LazyColumn(modifier.fillMaxSize().background(tema.fondo), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("Historial de competencias", color = tema.texto, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold) }
        if (historial.isEmpty()) item { Text("Aún no hay competencias.", color = tema.texto) }
        items(historial, key = { it.id }) { competencia ->
            var desplazamiento by remember(competencia.id) { mutableFloatStateOf(0f) }
            Row(Modifier.fillMaxWidth().pointerInput(competencia.id) {
                detectHorizontalDragGestures(
                    onDragEnd = {
                        if (desplazamiento < -30f) revelarId = competencia.id
                        if (desplazamiento > 30f) revelarId = null
                        desplazamiento = 0f
                    },
                    onDragCancel = { desplazamiento = 0f },
                    onHorizontalDrag = { _, delta -> desplazamiento += delta },
                )
            }) {
                Column(Modifier.weight(1f).clickable { seleccionId = competencia.id }) {
                    SeccionCompetencia(competencia.configuracion.categoria) {
                        Text(formatDateDdMmYyHhMm(competencia.fechaEpochMillis), color = tema.texto)
                        val resultado = when (competencia.resultado) {
                            ResultadoCompetencia.CAMPEON -> "Campeón"
                            ResultadoCompetencia.FINALISTA -> "Finalista"
                            ResultadoCompetencia.ELIMINADO -> "No clasifica"
                            null -> "En curso"
                        }
                        Text(resultado, color = tema.texto)
                        Text("Mejor ${competencia.configuracion.formato.titulo}: ${competencia.mejorPromedio?.let(::textoMarcaCompetencia) ?: "—"}", color = tema.texto)
                    }
                }
                if (revelarId == competencia.id) {
                    IconButton(
                        onClick = { eliminarId = competencia.id },
                        modifier = Modifier.padding(start = 8.dp).background(if (tema.esRetro) Color(0xFF922B21) else MaterialTheme.colorScheme.errorContainer, RoundedCornerShape(if (tema.esRetro) 4.dp else 12.dp)),
                    ) {
                        Icon(AppIcons.Trash, contentDescription = "Eliminar competencia", tint = if (tema.esRetro) Color.White else MaterialTheme.colorScheme.onErrorContainer)
                    }
                }
            }
        }
    }
    if (seleccion != null) {
        AlertDialog(
            onDismissRequest = { seleccionId = null },
            title = { Text("Detalle de competencia") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(formatDateDdMmYyHhMm(seleccion.fechaEpochMillis), color = tema.texto)
                    ResumenCompetencia(seleccion, mostrarDetalles = true)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    seleccionId = null
                    onRepetir(seleccion.configuracion)
                }) { Text("Repetir", color = tema.texto) }
            },
            dismissButton = { TextButton(onClick = { seleccionId = null }) { Text("Cerrar", color = tema.texto) } },
        )
    }
    if (eliminarId != null) {
        AlertDialog(
            onDismissRequest = { eliminarId = null },
            title = { Text("Eliminar competencia") },
            text = { Text("¿Eliminar esta competencia del historial?") },
            confirmButton = {
                TextButton(onClick = {
                    eliminarId?.let(onEliminar)
                    eliminarId = null
                    revelarId = null
                }) { Text("Eliminar", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { eliminarId = null }) { Text("Cancelar", color = tema.texto) } },
        )
    }
}
