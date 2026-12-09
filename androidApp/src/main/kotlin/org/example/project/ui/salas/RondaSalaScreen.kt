package org.example.project.ui.salas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import org.example.project.domain.formatoTiempo
import org.example.project.model.AjustesConfig
import org.example.project.model.PenalizacionTiempo
import org.example.project.salas.SalasUiState
import org.example.project.salas.ConexionSala
import org.example.project.salas.jugadoresPorPuntos
import org.example.project.salas.jugadoresPorMedia
import org.example.project.salas.esUltimoGanador
import org.example.project.theme.LocalModoRetro
import org.example.project.theme.LocalTemaApp
import org.example.project.ui.components.AdaptiveIconButton
import org.example.project.ui.components.AdaptiveCard
import org.example.project.ui.cronometro.TimerArea
import org.example.project.ui.icons.AppIcons

@Composable
internal fun RondaSalaScreen(
    state: SalasUiState,
    ajustes: AjustesConfig,
    mostrarScramble: Boolean,
    onIniciarInspeccion: () -> Unit,
    onIniciar: (PenalizacionTiempo) -> Unit,
    onInspeccionDnf: () -> Unit,
    onDetener: (Double) -> Unit,
    onReintentar: () -> Unit,
    onReconectar: () -> Unit,
    onSalir: () -> Unit,
    onSiguienteRonda: () -> Unit,
    onConfirmarSiguienteRonda: () -> Unit,
    onCancelarSiguienteRonda: () -> Unit,
) {
    val ronda = state.ronda ?: return
    val tema = LocalTemaApp.current
    val retro = LocalModoRetro.current
    val scrollScramble = rememberScrollState()
    LaunchedEffect(ronda.id) { scrollScramble.scrollTo(0) }
    val mezclaVisual = remember(ronda.scramble) {
        ronda.scramble.replace(Regex("(?<=\\S)(?=\\S)"), "\u2060")
    }
    val jugadores = remember(ronda) { ronda.jugadoresPorMedia() }
    val lideres = remember(ronda) { ronda.jugadoresPorPuntos().take(5) }
    val jugadorLocal = ronda.jugadores.firstOrNull { it.id == state.jugadorLocalId }
    val habilitado = state.puedeResolver || state.timerState.enCurso

    Column(
        Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 16.dp),
    ) {
        Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Sala privada", color = tema.texto, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("Solve ${ronda.numero} · ${ronda.categoria ?: "Categoría pendiente"}", color = tema.textoSecundario, fontSize = 13.sp)
            }
            AdaptiveIconButton(AppIcons.Close, "Salir de la sala", onSalir, retroContainerColor = tema.retroAmarillo)
        }
        Text("Clasificación", color = tema.texto, fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.padding(vertical = 6.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(Modifier.weight(.30f)) {
                Text("Puntos", color = tema.textoSecundario, fontSize = 12.sp)
                Column(Modifier.heightIn(max = 150.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    lideres.forEach { jugador ->
                        Row(
                            Modifier.fillMaxWidth().background(if (retro) tema.retroMenta.copy(alpha = .45f) else tema.acento.copy(alpha = .08f), RoundedCornerShape(8.dp))
                                .then(if (retro) Modifier.border(1.dp, tema.bordeBrutal, RoundedCornerShape(8.dp)) else Modifier)
                                .padding(horizontal = 6.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(jugador.nombre, Modifier.weight(1f), color = tema.texto, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(jugador.points.toString(), color = tema.texto, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
            Column(Modifier.weight(.70f)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Jugador", Modifier.weight(1f), color = tema.textoSecundario, fontSize = 12.sp)
                    Text("Último", Modifier.width(64.dp), color = tema.textoSecundario, fontSize = 12.sp, textAlign = TextAlign.End)
                    Text("Media", Modifier.width(52.dp), color = tema.textoSecundario, fontSize = 12.sp, textAlign = TextAlign.End)
                }
                Column(Modifier.fillMaxWidth().heightIn(max = 150.dp).verticalScroll(rememberScrollState())) {
                    jugadores.forEachIndexed { indice, jugador ->
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 3.dp)
                                .background(if (retro) tema.superficie else tema.acento.copy(alpha = .07f), RoundedCornerShape(10.dp))
                                .then(if (retro) Modifier.border(1.dp, tema.bordeBrutal, RoundedCornerShape(10.dp)) else Modifier)
                                .padding(horizontal = 5.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Text("${indice + 1}. ", color = tema.texto, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                    Text(jugador.nombre, Modifier.weight(1f, fill = false), color = tema.texto, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(" (${jugador.solveCount})", color = tema.texto, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                }
                                val estadoVisible = if (jugador.id == state.jugadorLocalId) {
                                    when {
                                        state.timerState.estaCorriendo -> "Resolviendo"
                                        state.timerState.enInspeccion -> "Inspeccionando"
                                        state.resultadoPendiente -> "Terminado"
                                        else -> estadoJugador(jugador.estado)
                                    }
                                } else estadoJugador(jugador.estado)
                                Text(estadoVisible + if (jugador.id == state.jugadorLocalId) " · Tú" else "", color = tema.textoSecundario, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Row(Modifier.width(64.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.End) {
                                if (ronda.esUltimoGanador(jugador)) {
                                    Text("★", Modifier.semantics { contentDescription = "Ganador de la última ronda puntuada" }, color = if (retro) tema.retroNaranja else tema.acento, fontSize = 12.sp)
                                }
                                Text(if (jugador.lastIsDnf) "DNF" else tiempoSala(jugador.lastMilliseconds), color = tema.texto, fontSize = 12.sp, textAlign = TextAlign.End, maxLines = 1)
                            }
                            Text(tiempoSala(jugador.averageMilliseconds), Modifier.width(52.dp), color = tema.texto, fontWeight = FontWeight.Bold, fontSize = 12.sp, textAlign = TextAlign.End, maxLines = 1)
                        }
                    }
                }
            }
        }
        HorizontalDivider(color = tema.texto.copy(alpha = .25f), modifier = Modifier.padding(vertical = 8.dp))
        if (mostrarScramble) Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                mezclaVisual,
                modifier = Modifier.fillMaxWidth().heightIn(max = 130.dp).verticalScroll(scrollScramble)
                    .clearAndSetSemantics { text = AnnotatedString(ronda.scramble) }
                    .padding(horizontal = 8.dp),
                color = tema.texto,
                textAlign = TextAlign.Center,
                fontSize = 16.sp,
                fontWeight = if (retro) FontWeight.Bold else FontWeight.Medium,
            )
            if (scrollScramble.canScrollForward || scrollScramble.canScrollBackward) {
                Text("Desliza para ver la mezcla completa", color = tema.textoSecundario, fontSize = 11.sp)
            }
        }
        HorizontalDivider(color = tema.texto.copy(alpha = .25f), modifier = Modifier.padding(vertical = 8.dp))
        Box(Modifier.fillMaxWidth().weight(1f)) {
            TimerArea(
                timerState = state.timerState,
                inspeccion15s = ronda.inspeccion,
                avisosInspeccion = ajustes.avisosInspeccion,
                ocultarTiempoCorriendo = ajustes.ocultarTiempoCorriendo,
                mantenerParaIniciar = ajustes.mantenerParaIniciar,
                tiempoEspera = ajustes.tiempoEspera,
                colorListo = ajustes.colorListo.color(tema.esOscuro),
                tamanoTimer = ajustes.tamanoTimer,
                fuenteTimer = ajustes.fuenteTimer,
                resultadoEnReposo = state.resultadoLocal,
                onIniciarInspeccion = onIniciarInspeccion,
                onIniciar = onIniciar,
                onInspeccionDnf = onInspeccionDnf,
                onDetener = onDetener,
                marcaInspeccionExterna = state.marcaInspeccion,
                marcaResolucionExterna = state.marcaResolucion,
                gestosHabilitados = habilitado,
                modifier = Modifier.fillMaxSize(),
            )
        }
        if (state.resultadoPendiente) {
            Text(if (state.enviandoResultado) "Enviando resultado…" else "Resultado pendiente de envío", color = tema.textoSecundario)
            if (!state.enviandoResultado) TextButton(onClick = onReintentar) { Text("Reintentar envío") }
        } else if (!state.timerState.enCurso) {
            Text(
                when {
                    jugadorLocal == null -> "Esperando la siguiente ronda"
                    jugadorLocal.estado == "finished" -> "Terminado"
                    !state.puedeResolver -> "Esperando conexión"
                    ronda.inspeccion -> "Toca para inspeccionar"
                    ajustes.mantenerParaIniciar -> "Mantén para iniciar"
                    else -> "Toca para iniciar"
                },
                color = if (retro) tema.textoSobre(tema.retroNaranja) else tema.acento,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 12.dp)
                    .background(if (retro) tema.retroNaranja else tema.acento.copy(alpha = .10f), RoundedCornerShape(10.dp))
                    .then(if (retro) Modifier.border(1.dp, tema.bordeBrutal, RoundedCornerShape(10.dp)) else Modifier)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            )
        }
        state.aviso?.let { Text(it, color = tema.colorPeligro, modifier = Modifier.padding(bottom = 8.dp)) }
        if (state.conexion == ConexionSala.DESCONECTADA && !state.timerState.enCurso) {
            TextButton(onClick = onReconectar) { Text("Reconectar") }
        }
        if (state.esAnfitrion) {
            Button(
                onClick = onSiguienteRonda,
                enabled = state.puedeIniciarSiguienteRonda,
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                shape = RoundedCornerShape(12.dp),
                border = if (retro) androidx.compose.foundation.BorderStroke(1.5.dp, tema.bordeBrutal) else null,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (retro) tema.retroNaranja else tema.acento,
                    contentColor = if (retro) tema.textoSobre(tema.retroNaranja) else tema.textoSobreAcento,
                ),
            ) { Text("Siguiente ronda", fontWeight = FontWeight.Bold) }
        }
    }
    if (state.confirmarSiguienteRonda) {
        Dialog(onDismissRequest = onCancelarSiguienteRonda) {
            AdaptiveCard(radius = 18.dp) {
                Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Aún hay competidores en curso", color = tema.texto, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    Text("Los competidores que no hayan terminado recibirán un DNF.", color = tema.textoSecundario)
                    TextButton(
                        onClick = onConfirmarSiguienteRonda,
                        enabled = state.puedeIniciarSiguienteRonda,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Siguiente ronda", color = if (state.puedeIniciarSiguienteRonda) tema.colorPeligro else tema.textoSecundario)
                    }
                    TextButton(onClick = onCancelarSiguienteRonda, modifier = Modifier.fillMaxWidth()) {
                        Text("Cancelar", color = tema.texto)
                    }
                }
            }
        }
    }
}

private fun estadoJugador(estado: String): String = when (estado) {
    "inspecting" -> "Inspeccionando"
    "solving" -> "Resolviendo"
    "finished" -> "Terminado"
    else -> "Listo"
}

private fun tiempoSala(milisegundos: Long?): String =
    milisegundos?.let { formatoTiempo(it / 1000.0).dropLast(1) } ?: "—"
