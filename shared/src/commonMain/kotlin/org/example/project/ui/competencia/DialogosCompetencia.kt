package org.example.project.ui.competencia

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import org.example.project.model.CompetenciaSimulada
import org.example.project.model.PenalizacionTiempo
import org.example.project.model.ResultadoCompetencia
import org.example.project.model.RondaCompetencia
import org.example.project.model.textoIntentoCompetencia
import org.example.project.model.textoMarcaCompetencia
import org.example.project.theme.LocalTemaApp

@Composable
fun DialogoRondaCompetencia(
    competencia: CompetenciaSimulada,
    onPenalizar: (String, PenalizacionTiempo) -> Unit,
    onConfirmar: () -> Unit,
    onPausar: () -> Unit,
) {
    val tema = LocalTemaApp.current
    val ronda = competencia.rondaActual ?: return
    val continua = ronda.indice < competencia.configuracion.metas.lastIndex && competencia.clasifica(ronda)
    AlertDialog(
        onDismissRequest = onPausar,
        containerColor = tema.superficie,
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                TarjetaRondaCompetencia(competencia, ronda, onPenalizar)
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirmar, enabled = competencia.listaParaConfirmar) {
                Text(if (continua) "Continuar" else "Ver resumen", color = tema.texto)
            }
        },
        dismissButton = { TextButton(onClick = onPausar) { Text("Pausar", color = tema.texto) } },
    )
}

@Composable
fun DialogoResumenCompetencia(competencia: CompetenciaSimulada, onCerrar: () -> Unit, onRepetir: () -> Unit) {
    val tema = LocalTemaApp.current
    AlertDialog(
        onDismissRequest = onCerrar,
        containerColor = tema.superficie,
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ResumenCompetencia(competencia)
            }
        },
        confirmButton = { TextButton(onClick = onRepetir) { Text("Repetir", color = tema.texto) } },
        dismissButton = { TextButton(onClick = onCerrar) { Text("Cerrar", color = tema.texto) } },
    )
}

@Composable
internal fun ResumenCompetencia(competencia: CompetenciaSimulada, mostrarDetalles: Boolean = false) {
    val tema = LocalTemaApp.current
    val configuracion = competencia.configuracion
    val resultado = competencia.resultado
    val nombreUltimaRonda = configuracion.nombresRondas[competencia.rondas.lastIndex]
    val estado = when (resultado) {
        ResultadoCompetencia.CAMPEON -> "Campeón"
        ResultadoCompetencia.FINALISTA -> "Finalista"
        ResultadoCompetencia.ELIMINADO -> "Eliminado en ${nombreUltimaRonda.lowercase()}"
        null -> "En curso"
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.Start),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("Resultado", Modifier.weight(1f), color = tema.texto, style = MaterialTheme.typography.titleMedium)
        InsigniaCompetencia(estado, resultado == ResultadoCompetencia.CAMPEON)
    }

    Text("Promedios por ronda", color = tema.textoSecundario, style = MaterialTheme.typography.labelMedium)
    competencia.rondas.chunked(2).forEach { fila ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            fila.forEach { ronda ->
                TarjetaMetricaCompetencia(
                    nombre = configuracion.nombresRondas[ronda.indice],
                    valor = ronda.promedio(configuracion.formato).texto(),
                    modifier = Modifier.weight(1f),
                )
            }
            if (fila.size == 1) Spacer(Modifier.weight(1f))
        }
    }

    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        TarjetaMetricaCompetencia(
            "Mejor tiempo", competencia.mejorTiempo?.let(::textoIntentoCompetencia) ?: "—",
            Modifier.weight(1f), Color(0xFF2979E5),
        )
        TarjetaMetricaCompetencia(
            "Peor tiempo", competencia.peorTiempo?.let(::textoIntentoCompetencia) ?: "—",
            Modifier.weight(1f), Color(0xFFEA535C),
        )
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        TarjetaMetricaCompetencia(
            "Mejor ${configuracion.formato.titulo}", competencia.mejorPromedio?.let(::textoMarcaCompetencia) ?: "—",
            Modifier.weight(1f), Color(0xFF2DBA6C),
        )
        TarjetaMetricaCompetencia("DNF", competencia.cantidadDNF.toString(), Modifier.weight(1f))
    }

    if (mostrarDetalles) {
        competencia.rondas.forEach { TarjetaRondaCompetencia(competencia, it, null, mostrarDetalles = true) }
    }
}

@Composable
private fun TarjetaMetricaCompetencia(nombre: String, valor: String, modifier: Modifier, acento: Color? = null) {
    val tema = LocalTemaApp.current
    val forma = RoundedCornerShape(if (tema.esRetro) 5.dp else 8.dp)
    val fondo = acento?.copy(alpha = if (tema.esOscuro) 0.23f else 0.17f)?.compositeOver(tema.superficie)
        ?: tema.fondo
    Column(
        modifier.background(fondo, forma).border(1.dp, acento?.copy(alpha = 0.6f) ?: tema.linea, forma)
            .padding(horizontal = 8.dp, vertical = 5.dp),
    ) {
        Text(nombre, color = tema.textoSecundario, style = MaterialTheme.typography.labelSmall)
        Text(valor, color = tema.texto, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun MetricaCompetencia(nombre: String, valor: String, color: Color) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(nombre, color = LocalTemaApp.current.texto)
        Text(valor, color = color, fontWeight = FontWeight.Bold)
    }
}

@Composable
internal fun TarjetaRondaCompetencia(competencia: CompetenciaSimulada, ronda: RondaCompetencia, onPenalizar: ((String, PenalizacionTiempo) -> Unit)?, mostrarDetalles: Boolean = false) {
    val tema = LocalTemaApp.current
    val formato = competencia.configuracion.formato
    val descartados = ronda.descartes(formato)
    val completa = ronda.intentos.size == formato.cantidadIntentos
    val clasifica = competencia.clasifica(ronda)
    SeccionCompetencia(competencia.configuracion.nombresRondas.getOrElse(ronda.indice) { "Ronda ${ronda.indice + 1}" }) {
        Text("${formato.titulo} · ${formato.cantidadIntentos} intentos", color = tema.texto)
        if (completa) {
            val ultima = ronda.indice == competencia.configuracion.metas.lastIndex
            val estado = when {
                ultima && clasifica -> "Victoria"
                ultima -> "Finalista"
                clasifica -> "Clasifica"
                else -> "No clasifica"
            }
            InsigniaCompetencia(estado, clasifica)
        }
        MetricaCompetencia("Meta", competencia.configuracion.metas.getOrNull(ronda.indice)?.let(::textoMarcaCompetencia) ?: "—", tema.texto)
        MetricaCompetencia("Promedio ${formato.titulo}", ronda.promedio(formato).texto(), tema.texto)
        repeat(formato.cantidadIntentos) { indice ->
            val intento = ronda.intentos.getOrNull(indice)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("${indice + 1}.", color = tema.texto)
                Text(intento?.let(::textoIntentoCompetencia) ?: "—", color = tema.texto, textDecoration = if (intento?.id in descartados) TextDecoration.LineThrough else TextDecoration.None)
                if (intento != null && onPenalizar != null && !(intento.tiempo == 0.0 && intento.penalizacion == PenalizacionTiempo.DNF)) {
                    var menu by remember(intento.id) { mutableStateOf(false) }
                    Box {
                        TextButton(onClick = { menu = true }) { Text("Penalización", color = tema.texto) }
                        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                            PenalizacionTiempo.entries.forEach { penalizacion ->
                                DropdownMenuItem(text = { Text(penalizacion.titulo) }, onClick = {
                                    menu = false
                                    onPenalizar(intento.id, penalizacion)
                                })
                            }
                        }
                    }
                }
            }
            if (mostrarDetalles && intento != null) {
                var expandido by remember(intento.id) { mutableStateOf(false) }
                TextButton(onClick = { expandido = !expandido }) {
                    Text(if (expandido) "Ocultar detalle" else "Ver detalle del intento", color = tema.texto)
                }
                if (expandido) {
                    Text("Penalización: ${intento.penalizacion.titulo}", color = tema.texto)
                    Text("Mezcla: ${intento.scramble.ifBlank { "—" }}", color = tema.texto)
                }
            }
        }
    }
}

@Composable
private fun InsigniaCompetencia(texto: String, positivo: Boolean) {
    val tema = LocalTemaApp.current
    val fondo = if (positivo) Color(0xFF53DB83) else Color(0xFFFF7A82)
    val forma = if (tema.esRetro) RoundedCornerShape(5.dp) else RoundedCornerShape(percent = 50)
    Text(
        texto,
        Modifier.background(fondo, forma).padding(horizontal = 8.dp, vertical = 4.dp),
        color = Color(0xFF12241B),
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
    )
}
