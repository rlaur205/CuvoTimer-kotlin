package org.example.project.ui.competencia

import org.example.project.R
import org.example.project.platform.textoApp
import org.example.project.ui.horizonte.fondoHorizonte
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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.example.project.theme.FuentePlano
import org.example.project.theme.FuenteTicket
import org.example.project.ui.plano.PlanoEtiqueta
import org.example.project.ui.plano.placaChaflanPlano
import org.example.project.ui.plano.planoAmarillo
import org.example.project.ui.plano.planoBorde
import org.example.project.ui.plano.planoCoral
import org.example.project.ui.plano.planoEsmeralda
import org.example.project.ui.ticket.TicketEtiquetaBoleto
import org.example.project.ui.ticket.tarjetaBoletoPerforado
import org.example.project.ui.ticket.ticketBorde
import org.example.project.ui.ticket.ticketCoral
import org.example.project.ui.ticket.ticketOro
import org.example.project.ui.ticket.ticketSombra
import org.example.project.ui.ticket.ticketTeal
import org.example.project.ui.ticket.ticketTextoContraste
import org.example.project.theme.FuenteArcade
import org.example.project.ui.arcade.ArcadeEtiquetaPixel
import org.example.project.ui.arcade.arcadeAmarillo
import org.example.project.ui.arcade.arcadeRojo
import org.example.project.ui.arcade.arcadeSombra
import org.example.project.ui.arcade.arcadeSuperficieProfunda
import org.example.project.ui.arcade.arcadeTextoContraste
import org.example.project.ui.arcade.arcadeVerde
import org.example.project.ui.arcade.marcoPixelArcade
import org.example.project.ui.diario.diarioBermellon
import org.example.project.ui.diario.diarioEsmeralda
import org.example.project.ui.diario.diarioOcre
import org.example.project.ui.diario.diarioTextoSobreOcre
import org.example.project.ui.diario.diarioTextoSobreTinta
import org.example.project.ui.diario.recortePrensaDiario
import androidx.compose.ui.unit.sp
import org.example.project.model.CompetenciaSimulada
import org.example.project.model.ConfiguracionCompetencia
import org.example.project.model.ResultadoCompetencia
import org.example.project.model.textoMarcaCompetencia
import org.example.project.platform.fechaHistorial
import org.example.project.theme.LocalTemaApp
import org.example.project.ui.icons.AppIcons
import org.example.project.ui.components.AdaptiveEmptyState
import org.example.project.ui.components.BrutalCard
import org.example.project.ui.terminal.terminalOro

@Composable
fun HistorialCompetenciasScreen(historial: List<CompetenciaSimulada>, onEliminar: (String) -> Unit, onRepetir: (ConfiguracionCompetencia) -> Unit, modifier: Modifier = Modifier) {
    val tema = LocalTemaApp.current
    var seleccionId by remember { mutableStateOf<String?>(null) }
    var revelarId by remember { mutableStateOf<String?>(null) }
    var eliminarId by remember { mutableStateOf<String?>(null) }
    val seleccion = historial.firstOrNull { it.id == seleccionId }
    LazyColumn(modifier.fillMaxSize().fondoHorizonte(tema), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (tema.esRetro) item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(textoApp(R.string.competir_eb6710d16f, "Historial"), color = tema.texto, style = if (tema.esRetro) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
                if (tema.esRetro) {
                    Box(Modifier.background(tema.sombraBrutal, RoundedCornerShape(6.dp)).padding(end = 2.dp, bottom = 3.dp)) {
                        Text(historial.size.toString(), Modifier.background(tema.retroAmarillo, RoundedCornerShape(6.dp)).border(1.5.dp, tema.bordeBrutal, RoundedCornerShape(6.dp)).padding(horizontal = 6.dp, vertical = 2.dp), color = tema.retroTintaOscura, fontWeight = FontWeight.Black, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
        if (historial.isEmpty()) item {
            if (tema.esTerminal || tema.esDiario) {
                AdaptiveEmptyState(
                    icon = AppIcons.Trophy,
                    titulo = textoApp(R.string.competir_936c39d93c, "Sin competencias"),
                    descripcion = textoApp(R.string.competir_90da9e1d6b, "Inicia una competencia para verla aquí."),
                )
            } else {
                val vacio: @Composable () -> Unit = {
                    Column(Modifier.fillMaxWidth().then(if (tema.esRetro) Modifier.padding(20.dp) else Modifier.heightIn(min = 250.dp).padding(horizontal = 20.dp, vertical = 48.dp)), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(if (tema.esRetro) 6.dp else 12.dp)) {
                        Icon(AppIcons.Trophy, contentDescription = null, tint = tema.textoSecundario, modifier = Modifier.size(if (tema.esRetro) 32.dp else 44.dp))
                        Text(textoApp(R.string.competir_936c39d93c, "Sin competencias"), color = tema.texto, fontWeight = FontWeight.Bold, fontSize = if (tema.esRetro) 16.sp else 20.sp)
                        Text(textoApp(R.string.competir_90da9e1d6b, "Inicia una competencia para verla aquí."), color = if (tema.esRetro) tema.textoSecundario else tema.texto, style = if (tema.esRetro) MaterialTheme.typography.bodySmall else MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
                    }
                }
                if (tema.esRetro) BrutalCard(radius = 14.dp) { vacio() } else vacio()
            }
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
                                ResultadoCompetencia.CAMPEON -> textoApp(R.string.competir_183b23a0d5, "Campeón")
                                ResultadoCompetencia.FINALISTA -> textoApp(R.string.competir_4f84c88583, "Finalista")
                                ResultadoCompetencia.ELIMINADO -> textoApp(R.string.competir_eliminado_ronda, "Eliminado en ronda %1\$d", competencia.rondas.size)
                                null -> textoApp(R.string.competir_b7b8053e3a, "En curso")
                            }
                            val fondo = when (competencia.resultado) {
                                ResultadoCompetencia.CAMPEON -> tema.retroLima
                                ResultadoCompetencia.ELIMINADO -> tema.retroCoral
                                else -> tema.retroLila
                            }
                            val colorEstado = when (competencia.resultado) {
                                ResultadoCompetencia.CAMPEON -> if (tema.esTerminal) tema.colorMejor else if (tema.esDiario) tema.diarioEsmeralda else if (tema.esTicket) tema.ticketTeal else if (tema.esPlano) tema.planoEsmeralda else if (tema.esArcade) tema.arcadeVerde else if (tema.esOscuro) Color(0xFF81D99A) else Color(0xFF176C36)
                                ResultadoCompetencia.ELIMINADO -> if (tema.esTerminal) tema.colorPeligro else if (tema.esDiario) tema.diarioBermellon else if (tema.esTicket) tema.ticketCoral else if (tema.esPlano) tema.planoCoral else if (tema.esArcade) tema.arcadeRojo else if (tema.esOscuro) Color(0xFFFFB4AB) else Color(0xFF9C241C)
                                else -> if (tema.esTerminal) tema.terminalOro else if (tema.esDiario) tema.diarioOcre else if (tema.esTicket) tema.ticketOro else if (tema.esPlano) tema.planoAmarillo else if (tema.esArcade) tema.arcadeAmarillo else tema.textoSecundario
                            }
                            if (tema.esTicket) {
                                TicketEtiquetaBoleto(
                                    texto = estado,
                                    colorFondo = colorEstado,
                                    colorTexto = tema.ticketTextoContraste(colorEstado),
                                )
                            } else if (tema.esPlano) {
                                PlanoEtiqueta(
                                    texto = estado,
                                    colorAcento = colorEstado,
                                )
                            } else if (tema.esArcade) {
                                ArcadeEtiquetaPixel(
                                    texto = estado,
                                    colorFondo = colorEstado,
                                    colorTexto = tema.arcadeTextoContraste(colorEstado),
                                    paso = 2.5.dp,
                                )
                            } else {
                                val fondoEstado = when {
                                    tema.esRetro -> fondo
                                    tema.esDiario -> colorEstado
                                    else -> colorEstado.copy(alpha = 0.16f).compositeOver(tema.superficie)
                                }
                                val badgeShape = when {
                                    tema.esTerminal -> RoundedCornerShape(0.dp)
                                    tema.esRetro -> RoundedCornerShape(5.dp)
                                    tema.esDiario -> RoundedCornerShape(4.dp)
                                    else -> RoundedCornerShape(percent = 50)
                                }
                                Text(
                                    estado,
                                    Modifier
                                        .background(fondoEstado, badgeShape)
                                        .then(
                                            when {
                                                tema.esRetro -> Modifier.border(1.dp, tema.bordeBrutal, badgeShape)
                                                tema.esTerminal -> Modifier.border(1.dp, colorEstado.copy(alpha = 0.6f), badgeShape)
                                                else -> Modifier
                                            },
                                        )
                                        .padding(horizontal = 6.dp, vertical = 2.dp),
                                    color = when {
                                        tema.esRetro -> tema.retroTintaOscura
                                        tema.esDiario && colorEstado == tema.diarioOcre -> tema.diarioTextoSobreOcre
                                        tema.esDiario -> tema.diarioTextoSobreTinta
                                        else -> colorEstado
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Black,
                                    maxLines = 1,
                                )
                            }
                        }
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(fechaHistorial(competencia.fechaEpochMillis), Modifier.weight(1f), color = tema.textoSecundario, style = MaterialTheme.typography.bodySmall, fontFamily = if (tema.esRetro) FontFamily.Monospace else FontFamily.Default)
                            Text(textoApp(if (competencia.rondas.size == 1) R.string.competir_rondas_uno else R.string.competir_rondas_varias, if (competencia.rondas.size == 1) "%1\$d ronda" else "%1\$d rondas", competencia.rondas.size), color = tema.textoSecundario, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
                Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    if (tema.esRetro) {
                        BrutalCard(modifier = Modifier.weight(1f), radius = 14.dp, onClick = { seleccionId = competencia.id }) { contenido() }
                    } else if (tema.esDiario) {
                        Box(
                            Modifier
                                .weight(1f)
                                .recortePrensaDiario(tema, radio = 6.dp, dobleFilete = false, sombraOffset = 2.5.dp)
                                .clickable { seleccionId = competencia.id },
                        ) { contenido() }
                    } else if (tema.esTicket) {
                        Box(
                            Modifier
                                .weight(1f)
                                .tarjetaBoletoPerforado(
                                    fondo = tema.superficie,
                                    borde = tema.ticketBorde,
                                    sombra = tema.ticketSombra,
                                    radio = 10.dp,
                                    muesca = 4.dp,
                                )
                                .clickable { seleccionId = competencia.id },
                        ) { contenido() }
                    } else if (tema.esPlano) {
                        Box(
                            Modifier
                                .weight(1f)
                                .placaChaflanPlano(
                                    fondo = tema.superficie,
                                    borde = tema.planoBorde,
                                    chaflan = 8.dp,
                                    grosorBorde = 1.5.dp,
                                )
                                .clickable { seleccionId = competencia.id },
                        ) { contenido() }
                    } else if (tema.esArcade) {
                        Box(
                            Modifier
                                .weight(1f)
                                .marcoPixelArcade(
                                    fondo = tema.arcadeSuperficieProfunda,
                                    borde = tema.linea,
                                    sombra = tema.arcadeSombra,
                                    paso = 4.5.dp,
                                    dobleLinea = false,
                                )
                                .clickable { seleccionId = competencia.id },
                        ) { contenido() }
                    } else if (tema.esTerminal) {
                        Box(Modifier.weight(1f).background(tema.superficie).border(1.dp, tema.linea).clickable { seleccionId = competencia.id }) { contenido() }
                    } else {
                        Box(Modifier.weight(1f).background(tema.superficie, RoundedCornerShape(12.dp)).clickable { seleccionId = competencia.id }) { contenido() }
                    }
                    Icon(AppIcons.ChevronRight, contentDescription = null, tint = tema.textoSecundario, modifier = Modifier.size(20.dp))
                }
                if (revelarId == competencia.id) {
                    IconButton(onClick = { eliminarId = competencia.id }, modifier = Modifier.padding(start = 8.dp).background(if (tema.esRetro) Color(0xFF922B21) else if (tema.esTerminal || tema.esDiario || tema.esTicket || tema.esArcade || tema.esPlano) tema.colorPeligro else MaterialTheme.colorScheme.errorContainer, RoundedCornerShape(if (tema.esTerminal || tema.esArcade) 0.dp else if (tema.esPlano) 6.dp else if (tema.esDiario) 6.dp else if (tema.esTicket) 10.dp else if (tema.esRetro) 4.dp else 12.dp))) {
                        Icon(AppIcons.Trash, contentDescription = textoApp(R.string.competir_e5a7dc1c2a, "Eliminar competencia"), tint = if (tema.esRetro || tema.esTerminal || tema.esDiario || tema.esTicket || tema.esArcade || tema.esPlano) Color.White else MaterialTheme.colorScheme.onErrorContainer)
                    }
                }
            }
        }
    }

    if (seleccion != null) {
        AlertDialog(
            onDismissRequest = { seleccionId = null },
            shape = RoundedCornerShape(if (tema.esTerminal || tema.esArcade) 0.dp else if (tema.esPlano) 6.dp else if (tema.esDiario) 12.dp else if (tema.esTicket) 14.dp else 28.dp),
            containerColor = tema.superficie,
            title = {
                Text(
                    if (tema.esTicket || tema.esPlano) textoApp(R.string.competir_0570706989, "Detalle de competencia").uppercase() else textoApp(R.string.competir_0570706989, "Detalle de competencia"),
                    color = tema.texto,
                    fontFamily = when {
                        tema.esArcade -> FuenteArcade
                        tema.esTicket -> FuenteTicket
                        tema.esPlano -> FuentePlano
                        else -> FontFamily.Default
                    },
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(fechaHistorial(seleccion.fechaEpochMillis), color = tema.texto)
                    ResumenCompetencia(seleccion, mostrarDetalles = true)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    seleccionId = null
                    onRepetir(seleccion.configuracion)
                }) {
                    Text(
                        if (tema.esTicket || tema.esPlano) textoApp(R.string.competir_ef52166e7d, "Repetir").uppercase() else textoApp(R.string.competir_ef52166e7d, "Repetir"),
                        color = tema.texto,
                        fontFamily = when {
                            tema.esArcade -> FuenteArcade
                            tema.esTicket -> FuenteTicket
                            tema.esPlano -> FuentePlano
                            else -> FontFamily.Default
                        },
                        fontWeight = FontWeight.Bold,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { seleccionId = null }) {
                    Text(
                        if (tema.esTicket || tema.esPlano) textoApp(R.string.competir_92eb39a140, "Cerrar").uppercase() else textoApp(R.string.competir_92eb39a140, "Cerrar"),
                        color = tema.texto,
                        fontFamily = when {
                            tema.esArcade -> FuenteArcade
                            tema.esTicket -> FuenteTicket
                            tema.esPlano -> FuentePlano
                            else -> FontFamily.Default
                        },
                        fontWeight = FontWeight.Bold,
                    )
                }
            },
        )
    }
    if (eliminarId != null) {
        AlertDialog(
            onDismissRequest = { eliminarId = null },
            shape = RoundedCornerShape(if (tema.esTerminal || tema.esArcade) 0.dp else if (tema.esPlano) 6.dp else if (tema.esDiario) 12.dp else if (tema.esTicket) 14.dp else 28.dp),
            containerColor = tema.superficie,
            title = { Text(textoApp(R.string.competir_e5a7dc1c2a, "Eliminar competencia"), color = tema.texto) },
            text = { Text(textoApp(R.string.competir_8ac1088317, "¿Eliminar esta competencia del historial?"), color = tema.texto) },
            confirmButton = {
                TextButton(onClick = {
                    eliminarId?.let(onEliminar)
                    eliminarId = null
                    revelarId = null
                }) { Text(textoApp(R.string.competir_5b5c9f9dc8, "Eliminar"), color = if (tema.esOscuro) Color(0xFFFFB4AB) else Color(0xFF9C241C)) }
            },
            dismissButton = { TextButton(onClick = { eliminarId = null }) { Text(textoApp(R.string.competir_847607d75e, "Cancelar"), color = tema.texto) } },
        )
    }
}
