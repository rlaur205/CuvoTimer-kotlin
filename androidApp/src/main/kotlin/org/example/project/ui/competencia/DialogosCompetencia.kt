package org.example.project.ui.competencia

import org.example.project.R
import org.example.project.platform.textoApp
import androidx.compose.foundation.BorderStroke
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
import org.example.project.ui.arcade.arcadeAmarillo
import org.example.project.ui.arcade.arcadeCian
import org.example.project.ui.arcade.arcadeRojo
import org.example.project.ui.arcade.arcadeTextoContraste
import org.example.project.ui.arcade.arcadeVerde
import org.example.project.ui.components.AdaptiveCard
import org.example.project.ui.ticket.ticketBorde
import org.example.project.ui.ticket.ticketCoral
import org.example.project.ui.ticket.ticketIndigo
import org.example.project.ui.ticket.ticketOro
import org.example.project.ui.ticket.ticketTeal
import org.example.project.ui.ticket.ticketTextoContraste
import org.example.project.ui.diario.diarioBermellon
import org.example.project.ui.diario.diarioCobalto
import org.example.project.ui.diario.diarioEsmeralda
import org.example.project.ui.diario.diarioTextoSobreTinta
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
import org.example.project.theme.familiaTitulos
import org.example.project.ui.plumon.marcoPlumon
import org.example.project.ui.horizonte.fondoHorizonte
import org.example.project.ui.plano.planoBorde
import org.example.project.ui.plano.planoCian
import org.example.project.ui.plano.planoCoral
import org.example.project.ui.plano.planoEsmeralda
import org.example.project.ui.plano.planoTextoContraste
import org.example.project.ui.terminal.terminalOro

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
        AdaptiveCard(modifier = Modifier.padding(horizontal = 18.dp).widthIn(max = 500.dp).fillMaxWidth(), radius = if (tema.esTerminal || tema.esArcade) 0.dp else if (tema.esPlano) 6.dp else if (tema.esDiario) 8.dp else if (tema.esTicket) 14.dp else 14.dp, containerColor = tema.superficie) {
            Column(Modifier.fillMaxWidth()
                .then(if (tema.esHorizonte) Modifier.fondoHorizonte(tema) else Modifier)
                .heightIn(max = 620.dp).verticalScroll(rememberScrollState()).padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                TarjetaRondaCompetencia(competencia, ronda, onPenalizar, sinContorno = true)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BotonDialogoCompetencia(textoApp(R.string.competir_1127863ae4, "Pausar"), onPausar, Modifier.weight(1f), primario = false)
                    BotonDialogoCompetencia(if (continua) textoApp(R.string.competir_64b467714a, "Continuar") else textoApp(R.string.competir_63a3178061, "Ver resumen"), onConfirmar, Modifier.weight(1f), primario = true, habilitado = competencia.listaParaConfirmar)
                }
            }
        }
    }
}

@Composable
fun DialogoResumenCompetencia(competencia: CompetenciaSimulada, onCerrar: () -> Unit, onRepetir: () -> Unit) {
    val tema = LocalTemaApp.current
    Dialog(onDismissRequest = onCerrar, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        AdaptiveCard(modifier = Modifier.padding(horizontal = 18.dp).widthIn(max = 500.dp).fillMaxWidth(), radius = if (tema.esTerminal || tema.esArcade) 0.dp else if (tema.esPlano) 6.dp else if (tema.esDiario) 8.dp else if (tema.esTicket) 14.dp else 14.dp, containerColor = tema.superficie) {
            Column(Modifier.fillMaxWidth().heightIn(max = 620.dp).verticalScroll(rememberScrollState()).padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ResumenCompetencia(competencia)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BotonDialogoCompetencia(textoApp(R.string.competir_92eb39a140, "Cerrar"), onCerrar, Modifier.weight(1f), primario = false)
                    BotonDialogoCompetencia(textoApp(R.string.competir_ef52166e7d, "Repetir"), onRepetir, Modifier.weight(1f), primario = true)
                }
            }
        }
    }
}

@Composable
private fun BotonDialogoCompetencia(texto: String, onClick: () -> Unit, modifier: Modifier, primario: Boolean, habilitado: Boolean = true) {
    val tema = LocalTemaApp.current
    val forma = RoundedCornerShape(if (tema.esTerminal || tema.esArcade) 0.dp else if (tema.esPlano) 6.dp else if (tema.esDiario) 6.dp else if (tema.esTicket) 10.dp else if (tema.esRetro) 8.dp else 12.dp)
    val fondo = when {
        tema.esPlumon -> Color.Transparent
        !primario -> tema.fondo
        tema.esRetro -> tema.retroLima
        tema.esDiario -> tema.diarioBermellon
        tema.esTicket -> tema.ticketCoral
        tema.esPlano -> tema.planoCian
        tema.esArcade -> tema.arcadeAmarillo
        else -> tema.acento
    }
    val textoColor = when {
        !primario -> tema.texto
        tema.esPlumon -> tema.acento
        tema.esRetro -> tema.retroTintaOscura
        tema.esDiario -> tema.diarioTextoSobreTinta
        tema.esTicket -> tema.ticketTextoContraste(tema.ticketCoral)
        tema.esPlano -> tema.planoTextoContraste(tema.planoCian)
        tema.esArcade -> tema.arcadeTextoContraste(tema.arcadeAmarillo)
        else -> tema.textoSobreAcento
    }
    Box(modifier.background(fondo.copy(alpha = if (habilitado) fondo.alpha else fondo.alpha * .45f), forma)
        .then(if (tema.esPlumon) Modifier.marcoPlumon(if (primario) tema.acento else tema.linea, 2.2.dp, 10.dp)
        else Modifier.border(1.dp, tema.linea, forma))
        .clickable(enabled = habilitado, onClick = onClick)
        .heightIn(min = 42.dp).padding(horizontal = 6.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
        Text(texto, color = textoColor.copy(alpha = if (habilitado) 1f else 0.5f), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
    }
}

@Composable
internal fun ResumenCompetencia(competencia: CompetenciaSimulada, mostrarDetalles: Boolean = false) {
    val tema = LocalTemaApp.current
    val configuracion = competencia.configuracion
    val resultado = competencia.resultado
    val nombreUltimaRonda = configuracion.nombresRondas.getOrNull(competencia.rondas.lastIndex)?.let(::nombreRonda) ?: textoApp(R.string.competir_ronda_num, "Ronda %1\$d", competencia.rondas.size)
    val estado = when (resultado) {
        ResultadoCompetencia.CAMPEON -> textoApp(R.string.competir_183b23a0d5, "Campeón")
        ResultadoCompetencia.FINALISTA -> textoApp(R.string.competir_4f84c88583, "Finalista")
        ResultadoCompetencia.ELIMINADO -> textoApp(R.string.competir_eliminado_en, "Eliminado en %1\$s", nombreUltimaRonda)
        null -> textoApp(R.string.competir_b7b8053e3a, "En curso")
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.Start),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(textoApp(R.string.competir_57d1f77548, "Resultado"), Modifier.weight(1f), color = tema.texto, style = MaterialTheme.typography.titleMedium)
        InsigniaCompetencia(estado, when (resultado) { ResultadoCompetencia.CAMPEON -> 1; ResultadoCompetencia.ELIMINADO -> -1; else -> 0 })
    }

    Text(textoApp(R.string.competir_d5d874a991, "Promedios por ronda"), color = tema.textoSecundario, style = MaterialTheme.typography.labelMedium)
    competencia.rondas.chunked(2).forEach { fila ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            fila.forEach { ronda ->
                TarjetaMetricaCompetencia(
                    nombre = nombreRonda(configuracion.nombresRondas[ronda.indice]),
                    valor = ronda.promedio(configuracion.formato).texto(),
                    modifier = Modifier.weight(1f),
                )
            }
            if (fila.size == 1) Spacer(Modifier.weight(1f))
        }
    }

    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        TarjetaMetricaCompetencia(
            textoApp(R.string.competir_fc67cc30f6, "Mejor tiempo"), competencia.mejorTiempo?.let(::textoIntentoCompetencia) ?: "—",
            Modifier.weight(1f), if (tema.esTerminal) tema.acento else if (tema.esDiario) tema.diarioCobalto else if (tema.esTicket) tema.ticketIndigo else if (tema.esPlano) tema.planoCian else if (tema.esArcade) tema.arcadeCian else Color(0xFF2979E5),
        )
        TarjetaMetricaCompetencia(
            textoApp(R.string.competir_42d3a85778, "Peor tiempo"), competencia.peorTiempo?.let(::textoIntentoCompetencia) ?: "—",
            Modifier.weight(1f), if (tema.esTerminal) tema.colorPeligro else if (tema.esDiario) tema.diarioBermellon else if (tema.esTicket) tema.ticketCoral else if (tema.esPlano) tema.planoCoral else if (tema.esArcade) tema.arcadeRojo else Color(0xFFEA535C),
        )
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        TarjetaMetricaCompetencia(
            textoApp(R.string.competir_mejor_formato, "Mejor %1\$s", configuracion.formato.titulo), competencia.mejorPromedio?.let(::textoMarcaCompetencia) ?: "—",
            Modifier.weight(1f), if (tema.esTerminal) tema.colorMejor else if (tema.esDiario) tema.diarioEsmeralda else if (tema.esTicket) tema.ticketTeal else if (tema.esPlano) tema.planoEsmeralda else if (tema.esArcade) tema.arcadeVerde else Color(0xFF2DBA6C),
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
    val forma = RoundedCornerShape(if (tema.esTerminal || tema.esArcade) 0.dp else if (tema.esPlano) 6.dp else if (tema.esDiario) 6.dp else if (tema.esTicket) 8.dp else if (tema.esRetro) 5.dp else 8.dp)
    val fondo = acento?.copy(alpha = if (tema.esOscuro) 0.23f else 0.17f)?.compositeOver(tema.superficie)
        ?: tema.fondo
    Column(
        modifier.background(fondo, forma).border(1.dp, acento?.copy(alpha = 0.6f) ?: tema.linea, forma)
            .padding(horizontal = 8.dp, vertical = 5.dp),
    ) {
        Text(nombre, color = tema.textoSecundario, style = MaterialTheme.typography.labelSmall)
        Text(valor, color = tema.texto, style = MaterialTheme.typography.bodyMedium, fontFamily = tema.familiaTitulos, fontWeight = FontWeight.Bold)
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
                    Text(competencia.configuracion.nombresRondas.getOrNull(ronda.indice)?.let(::nombreRonda) ?: textoApp(R.string.competir_ronda_num, "Ronda %1\$d", ronda.indice + 1), color = tema.texto, style = MaterialTheme.typography.titleMedium, fontFamily = tema.familiaTitulos, fontWeight = FontWeight.Bold)
                    Text(textoApp(R.string.competir_intentos_formato, "%1\$s · %2\$d intentos", formato.titulo, formato.cantidadIntentos), color = tema.textoSecundario, style = MaterialTheme.typography.labelSmall)
                }
                if (completa) {
                    val ultima = ronda.indice == competencia.configuracion.metas.lastIndex
                    val estado = when {
                        ultima && clasifica -> textoApp(R.string.competir_dfee9e3947, "Victoria")
                        ultima -> textoApp(R.string.competir_4f84c88583, "Finalista")
                        clasifica -> textoApp(R.string.competir_f6b80164ac, "Clasifica")
                        else -> textoApp(R.string.competir_0ae87f30f8, "No clasifica")
                    }
                    InsigniaCompetencia(estado, if (clasifica) 1 else if (ultima) 0 else -1)
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                TarjetaMetricaCompetencia(textoApp(R.string.competir_9ac29d6482, "Promedio"), ronda.promedio(formato).texto(), Modifier.weight(1f))
                TarjetaMetricaCompetencia(textoApp(R.string.competir_b6755d218d, "Meta"), competencia.configuracion.metas.getOrNull(ronda.indice)?.let(::textoMarcaCompetencia) ?: "—", Modifier.weight(1f))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("#", Modifier.sizeIn(minWidth = 20.dp), color = tema.textoSecundario, style = MaterialTheme.typography.labelSmall)
                Text(textoApp(R.string.competir_9d3e23e905, "Tiempo"), Modifier.weight(1f), color = tema.textoSecundario, style = MaterialTheme.typography.labelSmall)
                if (onPenalizar != null) Text(textoApp(R.string.competir_81ec86338a, "Penalización"), color = tema.textoSecundario, style = MaterialTheme.typography.labelSmall)
            }
            repeat(formato.cantidadIntentos) { indice ->
                val intento = ronda.intentos.getOrNull(indice)
                Row(Modifier.fillMaxWidth().background(if (indice % 2 == 0) tema.texto.copy(alpha = 0.04f) else Color.Transparent, RoundedCornerShape(if (tema.esTerminal || tema.esArcade) 0.dp else 5.dp)).padding(horizontal = 3.dp, vertical = 2.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${indice + 1}", Modifier.sizeIn(minWidth = 17.dp), color = tema.textoSecundario, style = MaterialTheme.typography.labelMedium)
                    Text(intento?.let(::textoIntentoCompetencia) ?: "—", Modifier.weight(1f), color = if (intento?.id in descartados) tema.textoSecundario else tema.texto, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, textDecoration = if (intento?.id in descartados) TextDecoration.LineThrough else TextDecoration.None)
                    if (intento != null && onPenalizar != null && !(intento.tiempo == 0.0 && intento.penalizacion == PenalizacionTiempo.DNF)) {
                        var menu by remember(intento.id) { mutableStateOf(false) }
                        Box {
                            val badgeShape = RoundedCornerShape(if (tema.esTerminal || tema.esArcade) 0.dp else 6.dp)
                            Text(if (intento.penalizacion == PenalizacionTiempo.NINGUNA) "✓" else nombrePenalizacion(intento.penalizacion), Modifier.semantics { contentDescription = textoApp(R.string.competir_penalizacion_intento, "Penalización del intento %1\$d", indice + 1) }.background(tema.fondo, badgeShape).border(1.dp, tema.linea, badgeShape).clickable { menu = true }.padding(horizontal = 8.dp, vertical = 4.dp), color = tema.texto, style = MaterialTheme.typography.labelMedium)
                            DropdownMenu(
                                expanded = menu,
                                onDismissRequest = { menu = false },
                                shape = RoundedCornerShape(if (tema.esTerminal || tema.esArcade) 0.dp else if (tema.esPlano) 6.dp else if (tema.esDiario) 8.dp else 12.dp),
                                containerColor = tema.superficie,
                                shadowElevation = if (tema.esTerminal || tema.esDiario || tema.esTicket || tema.esArcade || tema.esPlano) 0.dp else 8.dp,
                                border = if (tema.esTerminal || tema.esDiario || tema.esTicket || tema.esArcade || tema.esPlano) BorderStroke(1.5.dp, if (tema.esTicket) tema.ticketBorde else if (tema.esPlano) tema.planoBorde else tema.linea) else null,
                            ) {
                                PenalizacionTiempo.entries.forEach { penalizacion ->
                                    DropdownMenuItem(text = { Text(nombrePenalizacion(penalizacion)) }, onClick = { menu = false; onPenalizar(intento.id, penalizacion) })
                                }
                            }
                        }
                    }
                }
                if (mostrarDetalles && intento != null) {
                    var expandido by remember(intento.id) { mutableStateOf(false) }
                    Text(if (expandido) textoApp(R.string.competir_b3cc44d15c, "Ocultar detalle") else textoApp(R.string.competir_4d719ad5bf, "Ver detalle del intento"), Modifier.clickable { expandido = !expandido }.padding(start = 25.dp, bottom = 3.dp), color = tema.acento, style = MaterialTheme.typography.labelMedium)
                    if (expandido) {
                        Text(textoApp(R.string.competir_penalizacion_valor, "Penalización: %1\$s", nombrePenalizacion(intento.penalizacion)), color = tema.texto, style = MaterialTheme.typography.bodySmall)
                        Text(textoApp(R.string.competir_mezcla_valor, "Mezcla: %1\$s", intento.scramble.ifBlank { "—" }), color = tema.texto, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
    if (sinContorno) contenido()
    else if (tema.esRetro) BrutalCard(radius = 14.dp, shadowX = 2.dp, shadowY = 2.dp) { contenido() }
    else {
        val cardShape = RoundedCornerShape(if (tema.esTerminal) 0.dp else 14.dp)
        Box(Modifier.fillMaxWidth().background(tema.superficie, cardShape).border(1.dp, tema.linea, cardShape)) { contenido() }
    }
}

@Composable
private fun InsigniaCompetencia(texto: String, tono: Int) {
    val tema = LocalTemaApp.current
    if (tema.esTerminal) {
        val c = when (tono) {
            1 -> tema.colorMejor
            -1 -> tema.colorPeligro
            else -> tema.terminalOro
        }
        Text(
            text = texto,
            modifier = Modifier
                .background(c.copy(alpha = 0.14f))
                .border(1.dp, c.copy(alpha = 0.6f))
                .padding(horizontal = 8.dp, vertical = 3.dp),
            color = c,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
        )
        return
    }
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
