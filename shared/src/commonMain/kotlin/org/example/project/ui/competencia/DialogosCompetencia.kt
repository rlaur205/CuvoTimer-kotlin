package org.example.project.ui.competencia

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import org.example.project.ui.components.AdaptiveCard
import org.example.project.ui.components.BrutalCard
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
    Dialog(onDismissRequest = onPausar, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        AdaptiveCard(modifier = Modifier.padding(horizontal = 18.dp).widthIn(max = 500.dp).fillMaxWidth(), radius = 14.dp, containerColor = tema.superficie) {
            Column(Modifier.fillMaxWidth().heightIn(max = 620.dp).verticalScroll(rememberScrollState()).padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                TarjetaRondaCompetencia(competencia, ronda, onPenalizar, sinContorno = true)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BotonDialogoCompetencia("Pausar", onPausar, Modifier.weight(1f), primario = false)
                    BotonDialogoCompetencia(if (continua) "Continuar" else "Ver resumen", onConfirmar, Modifier.weight(1f), primario = true, habilitado = competencia.listaParaConfirmar)
                }
            }
        }
    }
}

@Composable
fun DialogoResumenCompetencia(competencia: CompetenciaSimulada, onCerrar: () -> Unit, onRepetir: () -> Unit) {
    val tema = LocalTemaApp.current
    Dialog(onDismissRequest = onCerrar, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        AdaptiveCard(modifier = Modifier.padding(horizontal = 18.dp).widthIn(max = 500.dp).fillMaxWidth(), radius = 14.dp, containerColor = tema.superficie) {
            Column(Modifier.fillMaxWidth().heightIn(max = 620.dp).verticalScroll(rememberScrollState()).padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ResumenCompetencia(competencia)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BotonDialogoCompetencia("Cerrar", onCerrar, Modifier.weight(1f), primario = false)
                    BotonDialogoCompetencia("Repetir", onRepetir, Modifier.weight(1f), primario = true)
                }
            }
        }
    }
}

@Composable
private fun BotonDialogoCompetencia(texto: String, onClick: () -> Unit, modifier: Modifier, primario: Boolean, habilitado: Boolean = true) {
    val tema = LocalTemaApp.current
    val forma = RoundedCornerShape(if (tema.esRetro) 8.dp else 12.dp)
    val fondo = if (primario) {
        if (tema.esRetro) tema.retroLima else tema.acento
    } else tema.fondo
    val textoColor = if (primario) {
        if (tema.esRetro) tema.retroTintaOscura else tema.textoSobreAcento
    } else tema.texto
    Box(modifier.background(fondo.copy(alpha = if (habilitado) 1f else 0.45f), forma)
        .border(1.dp, tema.linea, forma).clickable(enabled = habilitado, onClick = onClick)
        .heightIn(min = 42.dp).padding(horizontal = 6.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
        Text(texto, color = textoColor.copy(alpha = if (habilitado) 1f else 0.5f), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
    }
}

@Composable
internal fun ResumenCompetencia(competencia: CompetenciaSimulada, mostrarDetalles: Boolean = false) {
    val tema = LocalTemaApp.current
    val configuracion = competencia.configuracion
    val resultado = competencia.resultado
    val nombreUltimaRonda = configuracion.nombresRondas.getOrElse(competencia.rondas.lastIndex) { "ronda ${competencia.rondas.size}" }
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
        InsigniaCompetencia(estado, when (resultado) { ResultadoCompetencia.CAMPEON -> 1; ResultadoCompetencia.ELIMINADO -> -1; else -> 0 })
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
internal fun TarjetaRondaCompetencia(competencia: CompetenciaSimulada, ronda: RondaCompetencia, onPenalizar: ((String, PenalizacionTiempo) -> Unit)?, mostrarDetalles: Boolean = false, sinContorno: Boolean = false) {
    val tema = LocalTemaApp.current
    val formato = competencia.configuracion.formato
    val descartados = ronda.descartes(formato)
    val completa = ronda.intentos.size == formato.cantidadIntentos
    val clasifica = competencia.clasifica(ronda)
    val contenido: @Composable () -> Unit = {
        Column(Modifier.fillMaxWidth().padding(if (sinContorno) 0.dp else 10.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Column(Modifier.weight(1f)) {
                    Text(competencia.configuracion.nombresRondas.getOrElse(ronda.indice) { "Ronda ${ronda.indice + 1}" }, color = tema.texto, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("${formato.titulo} · ${formato.cantidadIntentos} intentos", color = tema.textoSecundario, style = MaterialTheme.typography.labelSmall)
                }
                if (completa) {
                    val ultima = ronda.indice == competencia.configuracion.metas.lastIndex
                    val estado = when {
                        ultima && clasifica -> "Victoria"
                        ultima -> "Finalista"
                        clasifica -> "Clasifica"
                        else -> "No clasifica"
                    }
                    InsigniaCompetencia(estado, if (clasifica) 1 else if (ultima) 0 else -1)
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                TarjetaMetricaCompetencia("Promedio", ronda.promedio(formato).texto(), Modifier.weight(1f))
                TarjetaMetricaCompetencia("Meta", competencia.configuracion.metas.getOrNull(ronda.indice)?.let(::textoMarcaCompetencia) ?: "—", Modifier.weight(1f))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("#", Modifier.sizeIn(minWidth = 20.dp), color = tema.textoSecundario, style = MaterialTheme.typography.labelSmall)
                Text("Tiempo", Modifier.weight(1f), color = tema.textoSecundario, style = MaterialTheme.typography.labelSmall)
                if (onPenalizar != null) Text("Penalización", color = tema.textoSecundario, style = MaterialTheme.typography.labelSmall)
            }
            repeat(formato.cantidadIntentos) { indice ->
                val intento = ronda.intentos.getOrNull(indice)
                Row(Modifier.fillMaxWidth().background(if (indice % 2 == 0) tema.texto.copy(alpha = 0.04f) else Color.Transparent, RoundedCornerShape(5.dp)).padding(horizontal = 3.dp, vertical = 2.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${indice + 1}", Modifier.sizeIn(minWidth = 17.dp), color = tema.textoSecundario, style = MaterialTheme.typography.labelMedium)
                    Text(intento?.let(::textoIntentoCompetencia) ?: "—", Modifier.weight(1f), color = if (intento?.id in descartados) tema.textoSecundario else tema.texto, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, textDecoration = if (intento?.id in descartados) TextDecoration.LineThrough else TextDecoration.None)
                    if (intento != null && onPenalizar != null && !(intento.tiempo == 0.0 && intento.penalizacion == PenalizacionTiempo.DNF)) {
                        var menu by remember(intento.id) { mutableStateOf(false) }
                        Box {
                            Text(if (intento.penalizacion == PenalizacionTiempo.NINGUNA) "✓" else intento.penalizacion.titulo, Modifier.semantics { contentDescription = "Penalización del intento ${indice + 1}" }.background(tema.fondo, RoundedCornerShape(6.dp)).border(1.dp, tema.linea, RoundedCornerShape(6.dp)).clickable { menu = true }.padding(horizontal = 8.dp, vertical = 4.dp), color = tema.texto, style = MaterialTheme.typography.labelMedium)
                            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                                PenalizacionTiempo.entries.forEach { penalizacion ->
                                    DropdownMenuItem(text = { Text(penalizacion.titulo) }, onClick = { menu = false; onPenalizar(intento.id, penalizacion) })
                                }
                            }
                        }
                    }
                }
                if (mostrarDetalles && intento != null) {
                    var expandido by remember(intento.id) { mutableStateOf(false) }
                    Text(if (expandido) "Ocultar detalle" else "Ver detalle del intento", Modifier.clickable { expandido = !expandido }.padding(start = 25.dp, bottom = 3.dp), color = tema.acento, style = MaterialTheme.typography.labelMedium)
                    if (expandido) {
                        Text("Penalización: ${intento.penalizacion.titulo}", color = tema.texto, style = MaterialTheme.typography.bodySmall)
                        Text("Mezcla: ${intento.scramble.ifBlank { "—" }}", color = tema.texto, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
    if (sinContorno) contenido()
    else if (tema.esRetro) BrutalCard(radius = 14.dp, shadowX = 2.dp, shadowY = 2.dp) { contenido() }
    else Box(Modifier.fillMaxWidth().background(tema.superficie, RoundedCornerShape(14.dp)).border(1.dp, tema.linea, RoundedCornerShape(14.dp))) { contenido() }
}

@Composable
private fun InsigniaCompetencia(texto: String, tono: Int) {
    val tema = LocalTemaApp.current
    val fondo = when (tono) { 1 -> tema.retroLima; -1 -> tema.retroCoral; else -> tema.retroLila }
    val forma = if (tema.esRetro) RoundedCornerShape(5.dp) else RoundedCornerShape(percent = 50)
    Text(
        texto,
        Modifier.background(fondo, forma).then(if (tema.esRetro) Modifier.border(1.dp, tema.bordeBrutal, forma) else Modifier).padding(horizontal = 8.dp, vertical = 3.dp),
        color = Color(0xFF12241B),
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
    )
}
