package org.example.project.ui.competencia

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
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
import org.example.project.ui.components.BrutalCard

@Composable
fun HistorialCompetenciasScreen(historial: List<CompetenciaSimulada>, onEliminar: (String) -> Unit, onRepetir: (ConfiguracionCompetencia) -> Unit, modifier: Modifier = Modifier) {
    val tema = LocalTemaApp.current
    var seleccionId by remember { mutableStateOf<String?>(null) }
    var revelarId by remember { mutableStateOf<String?>(null) }
    var eliminarId by remember { mutableStateOf<String?>(null) }
    val seleccion = historial.firstOrNull { it.id == seleccionId }
    LazyColumn(modifier.fillMaxSize().background(tema.fondo), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Historial", color = tema.texto, style = if (tema.esRetro) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
                if (tema.esRetro) {
                    Box(Modifier.background(tema.sombraBrutal, RoundedCornerShape(6.dp)).padding(end = 2.dp, bottom = 3.dp)) {
                        Text(historial.size.toString(), Modifier.background(tema.retroAmarillo, RoundedCornerShape(6.dp)).border(1.5.dp, tema.bordeBrutal, RoundedCornerShape(6.dp)).padding(horizontal = 6.dp, vertical = 2.dp), color = tema.retroTintaOscura, fontWeight = FontWeight.Black, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
        if (historial.isEmpty()) item {
            val vacio: @Composable () -> Unit = {
                Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(AppIcons.Trophy, contentDescription = null, tint = tema.textoSecundario, modifier = Modifier.size(32.dp))
                    Text("Sin competencias", color = tema.texto, fontWeight = FontWeight.Bold)
                    Text("Inicia una competencia para verla aquí.", color = tema.textoSecundario, style = MaterialTheme.typography.bodySmall)
                }
            }
            if (tema.esRetro) BrutalCard(radius = 14.dp) { vacio() } else Box(Modifier.fillMaxWidth().background(tema.superficie, RoundedCornerShape(14.dp))) { vacio() }
        }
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
            }, verticalAlignment = Alignment.CenterVertically) {
                val contenido: @Composable () -> Unit = {
                    Column(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 9.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(competencia.configuracion.categoria, Modifier.weight(1f), color = tema.texto, fontWeight = FontWeight.Black, style = MaterialTheme.typography.titleMedium)
                            val estado = when (competencia.resultado) {
                                ResultadoCompetencia.CAMPEON -> "Campeón"
                                ResultadoCompetencia.FINALISTA -> "Finalista"
                                ResultadoCompetencia.ELIMINADO -> "Eliminado en ronda ${competencia.rondas.size}"
                                null -> "En curso"
                            }
                            val fondo = when (competencia.resultado) {
                                ResultadoCompetencia.CAMPEON -> tema.retroLima
                                ResultadoCompetencia.ELIMINADO -> tema.retroCoral
                                else -> tema.retroLila
                            }
                            val colorEstado = when (competencia.resultado) {
                                ResultadoCompetencia.CAMPEON -> if (tema.esOscuro) Color(0xFF81D99A) else Color(0xFF176C36)
                                ResultadoCompetencia.ELIMINADO -> if (tema.esOscuro) Color(0xFFFFB4AB) else Color(0xFF9C241C)
                                else -> tema.textoSecundario
                            }
                            val fondoEstado = if (tema.esRetro) fondo else colorEstado.copy(alpha = 0.16f).compositeOver(tema.superficie)
                            Text(estado, Modifier.background(fondoEstado, if (tema.esRetro) RoundedCornerShape(5.dp) else RoundedCornerShape(percent = 50)).then(if (tema.esRetro) Modifier.border(1.dp, tema.bordeBrutal, RoundedCornerShape(5.dp)) else Modifier).padding(horizontal = 6.dp, vertical = 2.dp), color = if (tema.esRetro) tema.retroTintaOscura else colorEstado, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Black, maxLines = 1)
                        }
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(formatDateDdMmYyHhMm(competencia.fechaEpochMillis), Modifier.weight(1f), color = tema.textoSecundario, style = MaterialTheme.typography.bodySmall, fontFamily = if (tema.esRetro) FontFamily.Monospace else FontFamily.Default)
                            Text("${competencia.rondas.size} ${if (competencia.rondas.size == 1) "ronda" else "rondas"}", color = tema.textoSecundario, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
                Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    if (tema.esRetro) {
                        BrutalCard(modifier = Modifier.weight(1f), radius = 14.dp, onClick = { seleccionId = competencia.id }) { contenido() }
                    } else {
                        Box(Modifier.weight(1f).background(tema.superficie, RoundedCornerShape(12.dp)).clickable { seleccionId = competencia.id }) { contenido() }
                    }
                    Icon(AppIcons.ChevronRight, contentDescription = null, tint = tema.textoSecundario, modifier = Modifier.size(20.dp))
                }
                if (revelarId == competencia.id) {
                    IconButton(onClick = { eliminarId = competencia.id }, modifier = Modifier.padding(start = 8.dp).background(if (tema.esRetro) Color(0xFF922B21) else MaterialTheme.colorScheme.errorContainer, RoundedCornerShape(if (tema.esRetro) 4.dp else 12.dp))) {
                        Icon(AppIcons.Trash, contentDescription = "Eliminar competencia", tint = if (tema.esRetro) Color.White else MaterialTheme.colorScheme.onErrorContainer)
                    }
                }
            }
        }
    }

    if (seleccion != null) {
        AlertDialog(
            onDismissRequest = { seleccionId = null },
            containerColor = tema.superficie,
            title = { Text("Detalle de competencia", color = tema.texto) },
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
            containerColor = tema.superficie,
            title = { Text("Eliminar competencia", color = tema.texto) },
            text = { Text("¿Eliminar esta competencia del historial?", color = tema.texto) },
            confirmButton = {
                TextButton(onClick = {
                    eliminarId?.let(onEliminar)
                    eliminarId = null
                    revelarId = null
                }) { Text("Eliminar", color = if (tema.esOscuro) Color(0xFFFFB4AB) else Color(0xFF9C241C)) }
            },
            dismissButton = { TextButton(onClick = { eliminarId = null }) { Text("Cancelar", color = tema.texto) } },
        )
    }
}
