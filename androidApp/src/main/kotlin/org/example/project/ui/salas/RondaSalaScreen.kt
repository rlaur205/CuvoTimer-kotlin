package org.example.project.ui.salas

import org.example.project.domain.tiempoCompactoCronometro
import org.example.project.R
import org.example.project.platform.textoApp
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import org.example.project.ui.horizonte.fondoHorizonte
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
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
import org.example.project.salas.SalasUiState
import org.example.project.salas.ConexionSala
import org.example.project.salas.JugadorRondaSala
import org.example.project.salas.jugadoresPorPuntos
import org.example.project.salas.jugadoresPorMedia
import org.example.project.salas.esUltimoGanador
import org.example.project.theme.FuenteArcade
import org.example.project.theme.FuenteMonoCuvo
import org.example.project.theme.FuentePlano
import org.example.project.theme.FuenteTicket
import org.example.project.theme.LocalModoRetro
import org.example.project.theme.LocalMonoFont
import org.example.project.theme.familiaTitulos
import org.example.project.theme.LocalTemaApp
import org.example.project.ui.ticket.TicketBotonIcono
import org.example.project.ui.ticket.TicketEtiquetaBoleto
import org.example.project.ui.ticket.TicketTopHeader
import org.example.project.ui.ticket.colorearScrambleTicket
import org.example.project.ui.ticket.fondoTicket
import org.example.project.ui.ticket.reciboDentadoDoble
import org.example.project.ui.ticket.tarjetaBoletoPerforado
import org.example.project.ui.ticket.ticketBorde
import org.example.project.ui.ticket.ticketCoral
import org.example.project.ui.ticket.ticketIndigo
import org.example.project.ui.ticket.ticketOro
import org.example.project.ui.ticket.ticketSombra
import org.example.project.ui.ticket.ticketTeal
import org.example.project.ui.ticket.ticketTextoContraste
import org.example.project.ui.arcade.ArcadeBotonPixelCircular
import org.example.project.ui.arcade.ArcadeEtiquetaPixel
import org.example.project.ui.arcade.ArcadeTopHeader
import org.example.project.ui.arcade.arcadeAmarillo
import org.example.project.ui.arcade.arcadeCian
import org.example.project.ui.arcade.arcadeRojo
import org.example.project.ui.arcade.arcadeSombra
import org.example.project.ui.arcade.arcadeSuperficieProfunda
import org.example.project.ui.arcade.arcadeTextoContraste
import org.example.project.ui.arcade.colorearScrambleArcade
import org.example.project.ui.arcade.fondoArcade
import org.example.project.ui.arcade.marcoPixelArcade
import org.example.project.ui.plumon.marcoPlumon
import org.example.project.ui.plumon.trazoPlumon
import org.example.project.ui.plano.PlanoBotonHerramienta
import org.example.project.ui.plano.PlanoEtiqueta
import org.example.project.ui.plano.PlanoTopHeader
import org.example.project.ui.plano.colorearScramblePlano
import org.example.project.ui.plano.fondoPlano
import org.example.project.ui.plano.marcoCrucePlano
import org.example.project.ui.plano.placaChaflanPlano
import org.example.project.ui.plano.planoAmarillo
import org.example.project.ui.plano.planoBorde
import org.example.project.ui.plano.planoCian
import org.example.project.ui.plano.planoCoral
import org.example.project.ui.plano.planoEsmeralda
import org.example.project.ui.plano.planoTextoContraste
import org.example.project.ui.components.escalaBotonSuperior
import org.example.project.ui.components.AdaptiveIconButton
import org.example.project.ui.components.AdaptiveCard
import org.example.project.ui.cronometro.TimerArea
import org.example.project.ui.icons.AppIcons
import org.example.project.ui.terminal.TerminalToolbarButton
import org.example.project.ui.terminal.TerminalTopTabBar
import org.example.project.ui.terminal.colorearScrambleOneDark
import org.example.project.ui.terminal.terminalOro
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.text.font.FontFamily
import org.example.project.ui.diario.DiarioEtiquetaImpresa
import org.example.project.ui.diario.DiarioSelloPrensa
import org.example.project.ui.diario.DiarioTopMasthead
import org.example.project.ui.diario.bordeRasgadoInferior
import org.example.project.ui.diario.colorearScrambleDiario
import org.example.project.ui.diario.diarioBermellon
import org.example.project.ui.diario.diarioCobalto
import org.example.project.ui.diario.diarioEsmeralda
import org.example.project.ui.diario.diarioOcre
import org.example.project.ui.diario.diarioTextoSobreTinta
import org.example.project.ui.diario.fondoPapelDiario
import org.example.project.ui.diario.recortePrensaDiario

@Composable
internal fun RondaSalaScreen(
    state: SalasUiState,
    ajustes: AjustesConfig,
    mostrarScramble: Boolean,
    onIniciarInspeccion: () -> Unit,
    onIniciar: () -> Unit,
    onDetener: () -> Unit,
    onReconectar: () -> Unit,
    onReintentarResultado: () -> Unit,
    onSalir: () -> Unit,
    onSiguienteRonda: (String, Boolean) -> Unit,
    onContacto: (Boolean) -> Unit,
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
    val habilitado = state.puedeResolver || state.timerState.enCurso
    val acento = tema.acento
    val activa = state.vistaCronometroActiva
    val ilustrado = tema.esPlumon || tema.esHorizonte

    val intentosPendientes = ronda.jugadores.filter { it.estado != "finished" }
    val puedeConfirmarCierre = state.puedeIniciarSiguienteRonda && intentosPendientes.isNotEmpty()
    var confirmarCierre by remember(ronda.id, puedeConfirmarCierre) { mutableStateOf(false) }
    if (confirmarCierre && puedeConfirmarCierre) {
        AlertDialog(
            onDismissRequest = { confirmarCierre = false },
            title = {
                Text(if (intentosPendientes.size == 1) {
                    textoApp(R.string.salas_cerrar_un_intento, "Cerrar ronda con 1 intento pendiente")
                } else {
                    textoApp(R.string.salas_cerrar_varios_intentos, "Cerrar ronda con %1\$d intentos pendientes", intentosPendientes.size)
                })
            },
            text = {
                Column(Modifier.heightIn(max = 220.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(textoApp(R.string.salas_cierre_dnf, "Los intentos pendientes se registrarán como DNF."))
                    intentosPendientes.forEach { Text(state.nombreVisible(it.nombre, it.id)) }
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmarCierre = false }) { Text(textoApp(R.string.salas_esperar_cierre, "Esperar")) }
            },
            confirmButton = {
                TextButton(onClick = {
                    confirmarCierre = false
                    onSiguienteRonda(ronda.id, true)
                }) { Text(textoApp(R.string.salas_cerrar_ronda, "Cerrar ronda")) }
            },
        )
    }

    Column(
        Modifier
            .fillMaxSize()
            .then(
                when {
                    tema.esDiario -> Modifier.fondoPapelDiario(tema)
                    tema.esTicket -> Modifier.fondoTicket(tema, intentoActivo = activa)
                    tema.esPlano -> Modifier.fondoPlano(tema, intentoActivo = activa)
                    tema.esArcade -> Modifier.fondoArcade(tema, intentoActivo = activa)
                    else -> Modifier.fondoHorizonte(tema, intentoActivo = activa)
                },
            )
            .then(if (!activa && !(tema.esTerminal || tema.esTicket || tema.esArcade || tema.esPlano)) Modifier.statusBarsPadding() else Modifier)
            .navigationBarsPadding()
            .then(if (activa || tema.esTerminal || tema.esTicket || tema.esArcade || tema.esPlano) Modifier else Modifier.padding(horizontal = 16.dp)),
    ) {
        if (!activa) {
            if (tema.esTerminal) {
                TerminalTopTabBar(
                    titulo = textoApp(R.string.competir_6e75cd77a8, "Sala privada"),
                    subtitulo = textoApp(R.string.competir_solve_categoria, "Solve %1\$d · %2\$s", ronda.numero, ronda.categoria ?: textoApp(R.string.competir_b1974fda13, "Categoría pendiente")),
                    trailing = {
                        TerminalToolbarButton(
                            icon = AppIcons.Close,
                            contentDescription = textoApp(R.string.competir_6f6bb85a7b, "Salir de la sala"),
                            onClick = onSalir,
                            tint = tema.texto,
                        )
                    },
                )
                Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp)) {
                    val terminados = ronda.jugadores.count { it.estado == "finished" }
                    val colorProgreso = if (terminados > 0 && terminados == ronda.jugadores.size) tema.colorMejor else acento
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            textoApp(R.string.competir_a8e917a841, "Clasificación").uppercase(),
                            color = tema.textoSecundario,
                            fontFamily = LocalMonoFont.current,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                        )
                        Text(
                            textoApp(R.string.competir_progreso_clasificacion, "%1\$d de %2\$d terminaron", terminados, ronda.jugadores.size),
                            color = colorProgreso,
                            fontFamily = LocalMonoFont.current,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Column(Modifier.weight(.30f)) {
                            Text(textoApp(R.string.competir_0b2b1641aa, "Puntos"), color = tema.textoSecundario, fontSize = 11.sp)
                            Column(Modifier.heightIn(max = 150.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                lideres.forEach { jugador ->
                                    Row(
                                        Modifier.fillMaxWidth().background(tema.superficie).border(1.dp, tema.linea).padding(horizontal = 6.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(state.nombreVisible(jugador.nombre, jugador.id), Modifier.weight(1f), color = tema.texto, fontSize = 11.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(jugador.points.toString(), color = tema.terminalOro, fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
                                    }
                                }
                            }
                        }
                        Column(Modifier.weight(.70f)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(textoApp(R.string.competir_0a1cad2b10, "Jugador"), Modifier.weight(1f), color = tema.textoSecundario, fontSize = 11.sp)
                                Text(textoApp(R.string.competir_476eed0034, "Último"), Modifier.width(64.dp), color = tema.textoSecundario, fontSize = 11.sp, textAlign = TextAlign.End)
                                Text(textoApp(R.string.competir_3b563524fd, "Media"), Modifier.width(52.dp), color = tema.textoSecundario, fontSize = 11.sp, textAlign = TextAlign.End)
                            }
                            Column(Modifier.fillMaxWidth().heightIn(max = 150.dp).verticalScroll(rememberScrollState())) {
                                jugadores.forEachIndexed { indice, jugador ->
                                    Row(
                                        Modifier.fillMaxWidth().padding(vertical = 2.dp).background(tema.superficie).border(1.dp, tema.linea).padding(horizontal = 6.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column(Modifier.weight(1f)) {
                                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                                Text("${indice + 1}. ", color = tema.textoSecundario, fontSize = 11.sp)
                                                Text(state.nombreVisible(jugador.nombre, jugador.id), Modifier.weight(1f, fill = false), color = tema.texto, fontWeight = FontWeight.SemiBold, fontSize = 11.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                Text(" (${jugador.solveCount})", color = tema.textoSecundario, fontSize = 11.sp)
                                                if (jugador.id == state.jugadorLocalId) {
                                                    Text(
                                                        " " + textoApp(R.string.competir_tu, " · Tú").trim().removePrefix("·").trim(),
                                                        color = tema.acento, fontWeight = FontWeight.Bold, fontSize = 10.sp, maxLines = 1,
                                                    )
                                                }
                                            }
                                            val estadoVisible = estadoVisibleJugador(state, jugador)
                                            Text(estadoVisible, color = tema.textoSecundario, fontSize = 10.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                        Row(Modifier.width(64.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.End) {
                                            if (ronda.esUltimoGanador(jugador)) {
                                                Text("★", Modifier.semantics { contentDescription = textoApp(R.string.competir_64de44324d, "Ganador de la última ronda puntuada") }, color = tema.terminalOro, fontSize = 11.5.sp)
                                            }
                                            Text(if (jugador.lastIsDnf) "DNF" else tiempoSala(jugador.lastMilliseconds), color = if (jugador.lastIsDnf) tema.colorPeligro else tema.texto, fontSize = 11.5.sp, textAlign = TextAlign.End, maxLines = 1)
                                        }
                                        Text(tiempoSala(jugador.averageMilliseconds), Modifier.width(52.dp), color = tema.acento, fontWeight = FontWeight.Bold, fontSize = 11.5.sp, textAlign = TextAlign.End, maxLines = 1)
                                    }
                                }
                            }
                        }
                    }
                }
                HorizontalDivider(color = tema.linea, modifier = Modifier.padding(top = 8.dp))
                if (mostrarScramble) Column(Modifier.fillMaxWidth().background(tema.fondo).padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        colorearScrambleOneDark(ronda.scramble, tema),
                        modifier = Modifier.fillMaxWidth().heightIn(max = 130.dp).verticalScroll(scrollScramble)
                            .clearAndSetSemantics { text = AnnotatedString(ronda.scramble) }
                            .padding(horizontal = 14.dp),
                        textAlign = TextAlign.Center,
                        style = ajustes.fuenteScramble.textStyle(
                            sizeSp = ajustes.tamanoScramble.tamanoFuenteAjustado(ronda.categoria.orEmpty()),
                            monoFontOverride = LocalMonoFont.current,
                        ),
                    )
                    if (scrollScramble.canScrollForward || scrollScramble.canScrollBackward) {
                        Text(textoApp(R.string.competir_ed1a7a369b, "Desliza para ver la mezcla completa"), color = tema.textoSecundario, fontSize = 11.sp)
                    }
                }
                HorizontalDivider(color = tema.linea)
            } else if (tema.esDiario) {
                DiarioTopMasthead(
                    titulo = ronda.categoria ?: "3x3",
                    subtitulo = textoApp(R.string.competir_solve_categoria, "Solve %1\$d · %2\$s", ronda.numero, ronda.categoria ?: textoApp(R.string.competir_b1974fda13, "Categoría pendiente")),
                    trailing = {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            DiarioEtiquetaImpresa(
                                texto = "S${ronda.numero}",
                                colorFondo = tema.diarioBermellon,
                                colorTexto = tema.diarioTextoSobreTinta,
                            )
                            DiarioSelloPrensa(
                                icon = AppIcons.Close,
                                contentDescription = textoApp(R.string.competir_6f6bb85a7b, "Salir de la sala"),
                                tint = tema.texto,
                                fillColor = tema.superficie,
                                onClick = onSalir,
                            )
                        }
                    },
                )
                Column(
                    Modifier.fillMaxWidth().padding(top = 6.dp)
                        .recortePrensaDiario(tema, radio = 8.dp, dobleFilete = false, sombraOffset = 3.dp)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    val pPuntos = lideres.firstOrNull()
                    val pMedia = jugadores.firstOrNull()
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(textoApp(R.string.competir_0b2b1641aa, "Puntos"), color = tema.textoSecundario, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(
                            if (pPuntos != null) "1. ${state.nombreVisible(pPuntos.nombre, pPuntos.id)} (${pPuntos.points})" else "—",
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.End,
                            color = tema.diarioOcre,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(textoApp(R.string.competir_3b563524fd, "Media"), color = tema.textoSecundario, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(
                            if (pMedia != null) "1. ${state.nombreVisible(pMedia.nombre, pMedia.id)} · ${tiempoSala(pMedia.averageMilliseconds)}" else "—",
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.End,
                            color = tema.diarioCobalto,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    val ganadorUltimo = ronda.jugadores.firstOrNull { ronda.esUltimoGanador(it) }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(textoApp(R.string.salas_ultimo_ganador, "Último ganador"), color = tema.textoSecundario, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(
                            ganadorUltimo?.let { state.nombreVisible(it.nombre, it.id) } ?: "—",
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.End,
                            color = tema.diarioEsmeralda,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = FontFamily.Serif,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    HorizontalDivider(Modifier.padding(top = 4.dp), color = tema.linea)
                    ProgresoRondaDiario(state, intentosPendientes)
                }
                if (mostrarScramble) {
                    Box(
                        Modifier.fillMaxWidth().padding(top = 8.dp)
                            .bordeRasgadoInferior(tema.superficie, tema.linea)
                            .border(1.5.dp, tema.linea)
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            colorearScrambleDiario(ronda.scramble, tema),
                            modifier = Modifier.fillMaxWidth().heightIn(max = 120.dp).verticalScroll(scrollScramble)
                                .clearAndSetSemantics { text = AnnotatedString(ronda.scramble) },
                            textAlign = TextAlign.Center,
                            style = ajustes.fuenteScramble.textStyle(
                                sizeSp = ajustes.tamanoScramble.tamanoFuenteAjustado(ronda.categoria.orEmpty()),
                                monoFontOverride = LocalMonoFont.current,
                            ),
                        )
                    }
                }
            } else if (tema.esTicket) {
                TicketTopHeader(
                    titulo = ronda.categoria ?: "3x3",
                    subtitulo = textoApp(R.string.competir_solve_categoria, "Solve %1\$d · %2\$s", ronda.numero, ronda.categoria ?: textoApp(R.string.competir_b1974fda13, "Categoría pendiente")),
                    trailing = {
                        TicketEtiquetaBoleto(
                            texto = "S${ronda.numero}",
                            colorFondo = tema.ticketOro,
                            colorTexto = tema.ticketTextoContraste(tema.ticketOro),
                        )
                        TicketBotonIcono(
                            icon = AppIcons.Close,
                            contentDescription = textoApp(R.string.competir_6f6bb85a7b, "Salir de la sala"),
                            containerColor = tema.ticketCoral,
                            tint = tema.ticketTextoContraste(tema.ticketCoral),
                            onClick = onSalir,
                        )
                    },
                )
                Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Column(
                            Modifier
                                .weight(.32f)
                                .tarjetaBoletoPerforado(
                                    fondo = tema.superficie,
                                    borde = tema.ticketBorde,
                                    sombra = tema.ticketSombra,
                                    radio = 8.dp,
                                    muesca = 4.dp,
                                )
                                .padding(8.dp),
                        ) {
                            Text(textoApp(R.string.competir_0b2b1641aa, "Puntos").uppercase(), color = tema.ticketOro, fontFamily = FuenteTicket, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Column(Modifier.heightIn(max = 140.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                lideres.forEach { jugador ->
                                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                        Text(state.nombreVisible(jugador.nombre, jugador.id), Modifier.weight(1f), color = tema.texto, fontSize = 11.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(jugador.points.toString(), color = tema.ticketOro, fontFamily = LocalMonoFont.current, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                        Column(
                            Modifier
                                .weight(.68f)
                                .tarjetaBoletoPerforado(
                                    fondo = tema.superficie,
                                    borde = tema.ticketBorde,
                                    sombra = tema.ticketSombra,
                                    radio = 8.dp,
                                    muesca = 4.dp,
                                )
                                .padding(8.dp),
                        ) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(textoApp(R.string.competir_0a1cad2b10, "Jugador").uppercase(), Modifier.weight(1f), color = tema.ticketIndigo, fontFamily = FuenteTicket, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                Text(textoApp(R.string.competir_476eed0034, "Último").uppercase(), Modifier.width(60.dp), color = tema.ticketIndigo, fontFamily = FuenteTicket, fontSize = 11.5.sp, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
                                Text(textoApp(R.string.competir_3b563524fd, "Media").uppercase(), Modifier.width(50.dp), color = tema.ticketIndigo, fontFamily = FuenteTicket, fontSize = 11.5.sp, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
                            }
                            Column(Modifier.fillMaxWidth().heightIn(max = 140.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                jugadores.forEachIndexed { indice, jugador ->
                                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                        Column(Modifier.weight(1f)) {
                                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                                Text("${indice + 1}. ", color = tema.textoSecundario, fontSize = 11.sp)
                                                Text(state.nombreVisible(jugador.nombre, jugador.id), Modifier.weight(1f, fill = false), color = tema.texto, fontWeight = FontWeight.SemiBold, fontSize = 11.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            }
                                            val estadoVisible = estadoVisibleJugador(state, jugador)
                                            Text(estadoVisible, color = tema.textoSecundario, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                        Text(
                                            if (jugador.lastIsDnf) "DNF" else tiempoSala(jugador.lastMilliseconds),
                                            Modifier.width(60.dp),
                                            color = if (jugador.lastIsDnf) tema.ticketCoral else tema.texto,
                                            fontFamily = LocalMonoFont.current,
                                            fontSize = 11.5.sp,
                                            textAlign = TextAlign.End,
                                            maxLines = 1,
                                        )
                                        Text(
                                            tiempoSala(jugador.averageMilliseconds),
                                            Modifier.width(50.dp),
                                            color = tema.ticketTeal,
                                            fontFamily = LocalMonoFont.current,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.5.sp,
                                            textAlign = TextAlign.End,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        }
                    }
                    if (mostrarScramble) {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .reciboDentadoDoble(
                                    fondo = tema.superficie,
                                    borde = tema.ticketBorde,
                                    sombra = tema.ticketSombra,
                                    altoDiente = 5.dp,
                                )
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                colorearScrambleTicket(ronda.scramble, tema),
                                modifier = Modifier.fillMaxWidth().heightIn(max = 120.dp).verticalScroll(scrollScramble)
                                    .clearAndSetSemantics { text = AnnotatedString(ronda.scramble) },
                                textAlign = TextAlign.Center,
                                style = ajustes.fuenteScramble.textStyle(
                                    sizeSp = ajustes.tamanoScramble.tamanoFuenteAjustado(ronda.categoria.orEmpty()),
                                    weightOverride = FontWeight.Bold,
                                    monoFontOverride = LocalMonoFont.current,
                                ),
                            )
                        }
                    }
                }
            } else if (tema.esPlano) {
                PlanoTopHeader(
                    titulo = ronda.categoria ?: "3x3",
                    subtitulo = textoApp(R.string.competir_solve_categoria, "Solve %1\$d · %2\$s", ronda.numero, ronda.categoria ?: textoApp(R.string.competir_b1974fda13, "Categoría pendiente")),
                    trailing = {
                        PlanoEtiqueta(
                            texto = "S${ronda.numero}",
                            colorAcento = tema.planoAmarillo,
                        )
                        PlanoBotonHerramienta(
                            icon = AppIcons.Close,
                            contentDescription = textoApp(R.string.competir_6f6bb85a7b, "Salir de la sala"),
                            colorAcento = tema.planoCoral,
                            enabled = true,
                            onClick = onSalir,
                        )
                    },
                )
                Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Column(
                            Modifier
                                .weight(.32f)
                                .placaChaflanPlano(
                                    fondo = tema.superficie,
                                    borde = tema.planoBorde,
                                    chaflan = 7.dp,
                                    grosorBorde = 1.4.dp,
                                )
                                .padding(8.dp),
                        ) {
                            Text(textoApp(R.string.competir_0b2b1641aa, "Puntos").uppercase(), color = tema.planoAmarillo, fontFamily = FuentePlano, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Column(Modifier.heightIn(max = 140.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                lideres.forEach { jugador ->
                                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                        Text(state.nombreVisible(jugador.nombre, jugador.id), Modifier.weight(1f), color = tema.texto, fontSize = 11.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(jugador.points.toString(), color = tema.planoAmarillo, fontFamily = FuenteMonoCuvo, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                        Column(
                            Modifier
                                .weight(.68f)
                                .placaChaflanPlano(
                                    fondo = tema.superficie,
                                    borde = tema.planoBorde,
                                    chaflan = 7.dp,
                                    grosorBorde = 1.4.dp,
                                )
                                .padding(8.dp),
                        ) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(textoApp(R.string.competir_0a1cad2b10, "Jugador").uppercase(), Modifier.weight(1f), color = tema.planoCian, fontFamily = FuentePlano, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                Text(textoApp(R.string.competir_476eed0034, "Último").uppercase(), Modifier.width(60.dp), color = tema.planoCian, fontFamily = FuentePlano, fontSize = 11.5.sp, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
                                Text(textoApp(R.string.competir_3b563524fd, "Media").uppercase(), Modifier.width(50.dp), color = tema.planoCian, fontFamily = FuentePlano, fontSize = 11.5.sp, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
                            }
                            Column(Modifier.fillMaxWidth().heightIn(max = 140.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                jugadores.forEachIndexed { indice, jugador ->
                                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                        Column(Modifier.weight(1f)) {
                                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                                Text("${indice + 1}. ", color = tema.textoSecundario, fontSize = 11.sp)
                                                Text(state.nombreVisible(jugador.nombre, jugador.id), Modifier.weight(1f, fill = false), color = tema.texto, fontWeight = FontWeight.SemiBold, fontSize = 11.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            }
                                            val estadoVisible = estadoVisibleJugador(state, jugador)
                                            Text(estadoVisible, color = tema.textoSecundario, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                        Text(
                                            if (jugador.lastIsDnf) "DNF" else tiempoSala(jugador.lastMilliseconds),
                                            Modifier.width(60.dp),
                                            color = if (jugador.lastIsDnf) tema.planoCoral else tema.texto,
                                            fontFamily = FuenteMonoCuvo,
                                            fontSize = 11.5.sp,
                                            textAlign = TextAlign.End,
                                            maxLines = 1,
                                        )
                                        Text(
                                            tiempoSala(jugador.averageMilliseconds),
                                            Modifier.width(50.dp),
                                            color = tema.planoEsmeralda,
                                            fontFamily = FuenteMonoCuvo,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.5.sp,
                                            textAlign = TextAlign.End,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        }
                    }
                    if (mostrarScramble) {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .marcoCrucePlano(
                                    fondo = tema.superficie,
                                    borde = tema.planoBorde,
                                    colorEscuadra = tema.planoCian,
                                )
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                colorearScramblePlano(ronda.scramble, tema),
                                modifier = Modifier.fillMaxWidth().heightIn(max = 120.dp).verticalScroll(scrollScramble)
                                    .clearAndSetSemantics { text = AnnotatedString(ronda.scramble) },
                                textAlign = TextAlign.Center,
                                style = ajustes.fuenteScramble.textStyle(
                                    sizeSp = ajustes.tamanoScramble.tamanoFuenteAjustado(ronda.categoria.orEmpty()),
                                    weightOverride = FontWeight.Bold,
                                    monoFontOverride = LocalMonoFont.current,
                                ),
                            )
                        }
                    }
                }
            } else if (tema.esArcade) {
                ArcadeTopHeader(
                    titulo = ronda.categoria ?: "3x3",
                    subtitulo = textoApp(R.string.competir_solve_categoria, "Solve %1\$d · %2\$s", ronda.numero, ronda.categoria ?: textoApp(R.string.competir_b1974fda13, "Categoría pendiente")),
                    trailing = {
                        ArcadeEtiquetaPixel(
                            texto = "S${ronda.numero}",
                            colorFondo = tema.arcadeAmarillo,
                            colorTexto = tema.arcadeTextoContraste(tema.arcadeAmarillo),
                            paso = 2.8.dp,
                        )
                        ArcadeBotonPixelCircular(
                            icon = AppIcons.Close,
                            contentDescription = textoApp(R.string.competir_6f6bb85a7b, "Salir de la sala"),
                            colorBoton = tema.arcadeRojo,
                            colorIcono = tema.arcadeTextoContraste(tema.arcadeRojo),
                            onClick = onSalir,
                        )
                    },
                )
                Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Column(
                            Modifier
                                .weight(.32f)
                                .marcoPixelArcade(
                                    fondo = tema.arcadeSuperficieProfunda,
                                    borde = tema.linea,
                                    sombra = tema.arcadeSombra,
                                    paso = 4.dp,
                                    dobleLinea = false,
                                )
                                .padding(8.dp),
                        ) {
                            Text(textoApp(R.string.competir_0b2b1641aa, "Puntos").uppercase(), color = tema.arcadeAmarillo, fontFamily = FuenteArcade, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Column(Modifier.heightIn(max = 140.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                lideres.forEach { jugador ->
                                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                        Text(state.nombreVisible(jugador.nombre, jugador.id), Modifier.weight(1f), color = tema.texto, fontSize = 11.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(jugador.points.toString(), color = tema.arcadeAmarillo, fontFamily = LocalMonoFont.current, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                        Column(
                            Modifier
                                .weight(.68f)
                                .marcoPixelArcade(
                                    fondo = tema.arcadeSuperficieProfunda,
                                    borde = tema.linea,
                                    sombra = tema.arcadeSombra,
                                    paso = 4.dp,
                                    dobleLinea = false,
                                )
                                .padding(8.dp),
                        ) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(textoApp(R.string.competir_0a1cad2b10, "Jugador").uppercase(), Modifier.weight(1f), color = tema.arcadeCian, fontFamily = FuenteArcade, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                                Text(textoApp(R.string.competir_476eed0034, "Último").uppercase(), Modifier.width(60.dp), color = tema.arcadeCian, fontFamily = FuenteArcade, fontSize = 9.5.sp, textAlign = TextAlign.End)
                                Text(textoApp(R.string.competir_3b563524fd, "Media").uppercase(), Modifier.width(50.dp), color = tema.arcadeCian, fontFamily = FuenteArcade, fontSize = 9.5.sp, textAlign = TextAlign.End)
                            }
                            Column(Modifier.fillMaxWidth().heightIn(max = 140.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                jugadores.forEachIndexed { indice, jugador ->
                                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                        Column(Modifier.weight(1f)) {
                                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                                Text("${indice + 1}. ", color = tema.textoSecundario, fontSize = 11.sp)
                                                Text(state.nombreVisible(jugador.nombre, jugador.id), Modifier.weight(1f, fill = false), color = tema.texto, fontWeight = FontWeight.SemiBold, fontSize = 11.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            }
                                            val estadoVisible = estadoVisibleJugador(state, jugador)
                                            Text(estadoVisible, color = tema.textoSecundario, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                        Text(
                                            if (jugador.lastIsDnf) "DNF" else tiempoSala(jugador.lastMilliseconds),
                                            Modifier.width(60.dp),
                                            color = if (jugador.lastIsDnf) tema.arcadeRojo else tema.texto,
                                            fontFamily = LocalMonoFont.current,
                                            fontSize = 11.5.sp,
                                            textAlign = TextAlign.End,
                                            maxLines = 1,
                                        )
                                        Text(
                                            tiempoSala(jugador.averageMilliseconds),
                                            Modifier.width(50.dp),
                                            color = tema.arcadeCian,
                                            fontFamily = LocalMonoFont.current,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.5.sp,
                                            textAlign = TextAlign.End,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        }
                    }
                    if (mostrarScramble) {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .marcoPixelArcade(
                                    fondo = tema.arcadeSuperficieProfunda,
                                    borde = tema.linea,
                                    sombra = tema.arcadeSombra,
                                    paso = 5.5.dp,
                                    dobleLinea = true,
                                )
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                colorearScrambleArcade(ronda.scramble, tema),
                                modifier = Modifier.fillMaxWidth().heightIn(max = 120.dp).verticalScroll(scrollScramble)
                                    .clearAndSetSemantics { text = AnnotatedString(ronda.scramble) },
                                textAlign = TextAlign.Center,
                                style = ajustes.fuenteScramble.textStyle(
                                    sizeSp = ajustes.tamanoScramble.tamanoFuenteAjustado(ronda.categoria.orEmpty()),
                                    weightOverride = FontWeight.Bold,
                                    monoFontOverride = LocalMonoFont.current,
                                ),
                            )
                        }
                    }
                }
            } else if (!tema.esTerminal && !tema.esDiario && !tema.esTicket && !tema.esPlano && (!ilustrado || !state.timerState.enCurso)) {
                Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (tema.esPlumon) {
                        Box(Modifier.padding(end = 6.dp).size(5.dp, 25.dp).trazoPlumon(acento, 2.8.dp, vertical = true))
                    }
                    Column(Modifier.weight(1f)) {
                        Text(textoApp(R.string.competir_6e75cd77a8, "Sala privada"), color = tema.texto, fontSize = 22.sp, fontWeight = FontWeight.Bold,
                            fontFamily = tema.familiaTitulos)
                        Text(textoApp(R.string.competir_solve_categoria, "Solve %1\$d · %2\$s", ronda.numero, ronda.categoria ?: textoApp(R.string.competir_b1974fda13, "Categoría pendiente")), color = tema.textoSecundario, fontSize = 13.sp)
                    }
                    AdaptiveIconButton(AppIcons.Close, textoApp(R.string.competir_6f6bb85a7b, "Salir de la sala"), onSalir,
                        retroContainerColor = tema.retroAmarillo,
                        escala = tema.escalaBotonSuperior,
                        modifier = if (tema.esPlumon) Modifier.marcoPlumon(tema.texto, 2.7.dp, 10.dp) else Modifier)
                }
                Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    if (tema.esHorizonte) {
                        Icon(AppIcons.NavigationChartFilled, contentDescription = null, tint = acento,
                            modifier = Modifier.size(28.dp).background(acento.copy(alpha = .15f), RoundedCornerShape(8.dp)).padding(5.dp))
                    }
                    Column(Modifier.weight(1f)) {
                        Text(textoApp(R.string.competir_a8e917a841, "Clasificación"), color = tema.texto,
                            fontFamily = tema.familiaTitulos, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        if (tema.esPlumon) Box(Modifier.size(58.dp, 3.dp).trazoPlumon(acento))
                    }
                    val terminados = ronda.jugadores.count { it.estado == "finished" }
                    val color = if (terminados > 0 && terminados == ronda.jugadores.size) tema.colorMejor else acento
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            textoApp(R.string.competir_progreso_clasificacion, "%1\$d de %2\$d terminaron", terminados, ronda.jugadores.size),
                            color = color, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                            modifier = if (tema.esHorizonte) Modifier.background(color.copy(alpha = .13f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 7.dp, vertical = 4.dp) else Modifier,
                        )
                        if (tema.esPlumon) Box(Modifier.size(68.dp, 3.dp).trazoPlumon(color, 1.6.dp))
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(Modifier.weight(.30f)) {
                        Text(textoApp(R.string.competir_0b2b1641aa, "Puntos"), color = tema.textoSecundario, fontSize = 12.sp, lineHeight = 15.sp)
                        Column(Modifier.heightIn(max = if (ilustrado) 182.dp else 150.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            lideres.forEach { jugador ->
                                Row(
                                    Modifier.fillMaxWidth().background(if (retro) tema.retroMenta.copy(alpha = .45f) else if (tema.esHorizonte || tema.esPlumon) tema.superficie.copy(alpha = .85f) else tema.acento.copy(alpha = .07f), RoundedCornerShape(8.dp))
                                        .then(if (retro) Modifier.border(1.dp, tema.bordeBrutal, RoundedCornerShape(8.dp)) else Modifier)
                                        .padding(horizontal = 6.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(state.nombreVisible(jugador.nombre, jugador.id), Modifier.weight(1f), color = tema.texto, fontSize = 12.sp, lineHeight = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(jugador.points.toString(), color = tema.texto, fontWeight = FontWeight.Bold, fontSize = 12.sp, lineHeight = 15.sp)
                                }
                            }
                        }
                    }
                    Column(Modifier.weight(.70f)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(textoApp(R.string.competir_0a1cad2b10, "Jugador"), Modifier.weight(1f), color = tema.textoSecundario, fontSize = 12.sp, lineHeight = 15.sp)
                            Text(textoApp(R.string.competir_476eed0034, "Último"), Modifier.width(64.dp), color = tema.textoSecundario, fontSize = 12.sp, lineHeight = 15.sp, textAlign = TextAlign.End)
                            Text(textoApp(R.string.competir_3b563524fd, "Media"), Modifier.width(52.dp), color = tema.textoSecundario, fontSize = 12.sp, lineHeight = 15.sp, textAlign = TextAlign.End)
                        }
                        Column(Modifier.fillMaxWidth().heightIn(max = if (ilustrado) 182.dp else 150.dp).verticalScroll(rememberScrollState())) {
                            jugadores.forEachIndexed { indice, jugador ->
                                Row(
                                    Modifier.fillMaxWidth().padding(vertical = 3.dp)
                                        .background(if (retro) tema.superficie else if (tema.esHorizonte || tema.esPlumon) tema.superficie.copy(alpha = .85f) else tema.acento.copy(alpha = .045f), RoundedCornerShape(10.dp))
                                        .border(
                                            if (tema.esPlumon) 0.dp else if (retro) 1.dp else .8.dp,
                                            if (retro) tema.bordeBrutal else tema.linea.copy(alpha = if (tema.esHorizonte) .65f else .18f),
                                            RoundedCornerShape(10.dp),
                                        )
                                        .padding(horizontal = 5.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    if (!retro) {
                                        Box(
                                            modifier = Modifier.padding(end = 4.dp).size(width = 21.dp, height = 25.dp)
                                                .background(tema.acento.copy(alpha = if (indice == 0) .18f else .09f), RoundedCornerShape(6.dp)),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text("${indice + 1}", color = tema.acento, fontSize = 12.sp, lineHeight = 15.sp, fontWeight = FontWeight.Black)
                                        }
                                    }
                                    Column(Modifier.weight(1f)) {
                                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                            if (retro) Text("${indice + 1}. ", color = tema.texto, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, lineHeight = 15.sp)
                                            Text(state.nombreVisible(jugador.nombre, jugador.id), Modifier.weight(1f, fill = false), color = tema.texto, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, lineHeight = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text(" (${jugador.solveCount})", color = tema.texto, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, lineHeight = 15.sp)
                                            if (!retro && jugador.id == state.jugadorLocalId) {
                                                Text(
                                                    textoApp(R.string.competir_tu, " · Tú").trim().removePrefix("·").trim(),
                                                    modifier = Modifier.padding(start = 3.dp),
                                                    color = tema.acento,
                                                    fontWeight = FontWeight.Black,
                                                    fontSize = 9.sp, lineHeight = 12.sp,
                                                    maxLines = 1,
                                                )
                                            }
                                        }
                                        val estadoVisible = estadoVisibleJugador(state, jugador)
                                        Text(estadoVisible + if (retro && jugador.id == state.jugadorLocalId) textoApp(R.string.competir_tu, " · Tú") else "", color = tema.textoSecundario, fontSize = 11.sp, lineHeight = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    Row(Modifier.width(64.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.End) {
                                        if (ronda.esUltimoGanador(jugador)) {
                                            Text("★", Modifier.semantics { contentDescription = textoApp(R.string.competir_64de44324d, "Ganador de la última ronda puntuada") }, color = if (retro) tema.retroNaranja else tema.acento, fontSize = 12.sp, lineHeight = 15.sp)
                                        }
                                        Text(if (jugador.lastIsDnf) "DNF" else tiempoSala(jugador.lastMilliseconds), color = tema.texto, fontSize = 12.sp, lineHeight = 15.sp, textAlign = TextAlign.End, maxLines = 1)
                                    }
                                    Text(tiempoSala(jugador.averageMilliseconds), Modifier.width(52.dp), color = if (retro) tema.texto else tema.acento, fontWeight = FontWeight.Bold, fontSize = 12.sp, lineHeight = 15.sp, textAlign = TextAlign.End, maxLines = 1)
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
                        style = ajustes.fuenteScramble.textStyle(
                            sizeSp = ajustes.tamanoScramble.tamanoFuenteAjustado(ronda.categoria.orEmpty()),
                            monoFontOverride = LocalMonoFont.current,
                        ),
                    )
                    if (scrollScramble.canScrollForward || scrollScramble.canScrollBackward) {
                        Text(textoApp(R.string.competir_ed1a7a369b, "Desliza para ver la mezcla completa"), color = tema.textoSecundario, fontSize = 11.sp)
                    }
                }
                HorizontalDivider(color = tema.texto.copy(alpha = .25f), modifier = Modifier.padding(vertical = 8.dp))
            }
        }
        if (!activa && state.rondaListaTrasEspectar == ronda.id && state.puedeResolver) {
            Text(textoApp(R.string.salas_ronda_disponible, "Ya puedes resolver"),
                color = tema.texto, fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 8.dp)
                    .testTag("salas-ronda-disponible"))
        }
        Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
            if (state.esEspectador) {
                val mensaje = when {
                    state.conexion != ConexionSala.CONECTADA ->
                        textoApp(R.string.salas_espectador_reconectar, "Reconecta para jugar en la siguiente ronda.")
                    state.relevoPendiente || state.participantes.none { it.esAnfitrion } ->
                        textoApp(R.string.salas_esperando_relevo, "Esperando al anfitrión o su relevo")
                    else -> textoApp(R.string.salas_espectador_siguiente, "Esta ronda ya empezó. Jugarás en la siguiente.")
                }
                Column(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp).testTag("salas-espectador"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(textoApp(R.string.salas_espectador, "Espectador"), color = tema.texto,
                        fontFamily = tema.familiaTitulos, fontWeight = FontWeight.Bold, fontSize = 20.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    Text(mensaje, color = tema.textoSecundario, fontSize = 14.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                }
            } else {
                TimerArea(
                    timerState = state.timerState,
                    inspeccion15s = ronda.inspeccion,
                    precision = ajustes.precision,
                    vibracion = ajustes.vibracion,
                    ocultarTiempoCorriendo = ajustes.ocultarTiempoCorriendo,
                    mantenerParaIniciar = ajustes.mantenerParaIniciar,
                    tiempoEspera = ajustes.tiempoEspera,

                    tamanoTimer = ajustes.tamanoTimer,
                    fuenteTimer = ajustes.fuenteTimer,
                    resultadoEnReposo = state.resultadoLocal,
                    onIniciarInspeccion = onIniciarInspeccion,
                    onIniciar = onIniciar,
                    onDetener = onDetener,
                    marcaInspeccionExterna = state.marcaInspeccion,
                    marcaResolucionExterna = state.marcaResolucion,
                    gestosHabilitados = habilitado,
                    onContacto = onContacto,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
        if (state.esperaConexionParaIniciar) {
            Text(
                textoApp(R.string.salas_esperando_conexion_inicio, "Esperando conexión para empezar"),
                color = tema.textoSecundario,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.align(Alignment.CenterHorizontally)
                    .padding(horizontal = 12.dp, vertical = 4.dp)
                    .testTag("salas-ronda-espera-conexion"),
            )
        }
        if (!activa) {
            if (state.relevoPendiente && !state.esEspectador) Text(textoApp(R.string.salas_esperando_relevo, "Esperando al anfitrión o su relevo"),
                color = tema.textoSecundario, modifier = Modifier.padding(horizontal = 12.dp))
            if (state.intentoInterrumpido) {
                Text(textoApp(R.string.salas_intento_interrumpido, "Intento interrumpido"),
                    color = tema.colorPeligro, modifier = Modifier.padding(horizontal = 12.dp))
            }
            state.avisoResultado?.let { Text(it, color = tema.colorPeligro, modifier = Modifier.padding(horizontal = 12.dp)) }
            if (state.resultadoPendiente) {
                Row(Modifier.padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(textoApp(R.string.salas_pendiente_envio, "Pendiente de envío"), color = tema.textoSecundario)
                    TextButton(enabled = !state.enviandoResultado, onClick = onReintentarResultado) {
                        Text(textoApp(R.string.salas_reintentar_envio, "Reintentar"))
                    }
                }
            }
        }
        if (!activa && (state.conexion == ConexionSala.DESCONECTADA || state.conexion == ConexionSala.RECONECTANDO)) {
            val estadoConexion = if (state.conexion == ConexionSala.RECONECTANDO)
                textoApp(R.string.competir_c31066e603, "Reconectando")
            else textoApp(R.string.salas_conexion_perdida, "Conexión perdida")
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(estadoConexion, color = tema.textoSecundario)
                TextButton(enabled = !state.ocupada, onClick = onReconectar) { Text(textoApp(R.string.competir_4672d56942, "Reconectar")) }
            }
        }
        if (!activa && state.esAnfitrion) {
            Button(
                onClick = {
                    if (intentosPendientes.isEmpty()) onSiguienteRonda(ronda.id, false)
                    else confirmarCierre = true
                },
                enabled = state.puedeIniciarSiguienteRonda,
                modifier = Modifier.fillMaxWidth()
                    .then(if (tema.esTerminal || tema.esTicket || tema.esArcade || tema.esPlano) Modifier.padding(horizontal = 14.dp, vertical = 8.dp) else Modifier.padding(vertical = 8.dp))
                    .then(
                        if (tema.esPlumon) Modifier.marcoPlumon(if (state.puedeIniciarSiguienteRonda) acento else tema.linea, 2.3.dp, 10.dp)
                        else Modifier,
                    ),
                shape = RoundedCornerShape(if (tema.esTerminal || tema.esArcade) 0.dp else if (tema.esPlano) 6.dp else if (tema.esDiario) 6.dp else if (tema.esTicket) 10.dp else 12.dp),
                border = when {
                    retro -> BorderStroke(1.5.dp, tema.bordeBrutal)
                    tema.esTicket -> BorderStroke(1.25.dp, tema.ticketBorde)
                    tema.esPlano -> BorderStroke(1.4.dp, tema.planoBorde)
                    tema.esDiario || tema.esArcade -> BorderStroke(1.5.dp, tema.linea)
                    else -> null
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (retro) tema.retroNaranja else if (tema.esPlumon) androidx.compose.ui.graphics.Color.Transparent else if (tema.esTicket) tema.ticketCoral else if (tema.esPlano) tema.planoCian else if (tema.esArcade) tema.arcadeAmarillo else acento,
                    contentColor = if (retro) tema.textoSobre(tema.retroNaranja) else if (tema.esPlumon) acento else if (tema.esTicket) tema.ticketTextoContraste(tema.ticketCoral) else if (tema.esPlano) tema.planoTextoContraste(tema.planoCian) else if (tema.esArcade) tema.arcadeTextoContraste(tema.arcadeAmarillo) else tema.textoSobreAcento,
                    disabledContainerColor = if (tema.esPlumon) androidx.compose.ui.graphics.Color.Transparent else acento.copy(alpha = .25f),
                    disabledContentColor = tema.textoSecundario,
                ),
            ) { Text(textoApp(R.string.competir_19dd2d647c, "Siguiente ronda"), fontWeight = FontWeight.Bold) }
        }
    }
}

@Composable
private fun ProgresoRondaDiario(state: SalasUiState, pendientes: List<JugadorRondaSala>) {
    val ronda = state.ronda ?: return
    val tema = LocalTemaApp.current
    val total = ronda.jugadores.size
    val progreso = textoApp(R.string.competir_progreso_clasificacion, "%1\$d de %2\$d terminaron", total - pendientes.size, total)
    var expandido by remember(ronda.id, pendientes.isEmpty()) { mutableStateOf(false) }
    if (pendientes.isEmpty()) {
        Text(progreso, color = tema.diarioEsmeralda, fontSize = 12.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(vertical = 6.dp))
        return
    }
    TextButton(onClick = { expandido = !expandido }, modifier = Modifier.fillMaxWidth()) {
        Text(progreso, Modifier.weight(1f), color = tema.texto, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Icon(AppIcons.ChevronRight, contentDescription = null, tint = tema.texto,
            modifier = Modifier.size(16.dp).rotate(if (expandido) -90f else 90f))
    }
    if (expandido) {
        Column(
            Modifier.fillMaxWidth().heightIn(max = 110.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            pendientes.forEach { jugador ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(state.nombreVisible(jugador.nombre, jugador.id), Modifier.weight(1f),
                        color = tema.texto, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                        maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text(estadoVisibleJugador(state, jugador), color = tema.textoSecundario, fontSize = 12.sp)
                }
            }
        }
    }
}

private fun estadoVisibleJugador(state: SalasUiState, jugador: JugadorRondaSala): String {
    if (jugador.id == state.jugadorLocalId) {
        if (state.rondaResultadoPendiente == state.ronda?.id && state.resultadoPendiente) {
            return textoApp(R.string.salas_pendiente_envio, "Pendiente de envío")
        }
        if (state.timerState.estaCorriendo) return estadoJugador("solving")
        if (state.timerState.enInspeccion) return estadoJugador("inspecting")
    }
    if (jugador.estado != "finished") {
        when (state.presencia[jugador.id]) {
            "left" -> return textoApp(R.string.salas_abandono, "Abandonó")
            "reconnecting" -> return textoApp(R.string.competir_c31066e603, "Reconectando")
            "disconnected" -> return textoApp(R.string.competir_c12b463d7e, "Desconectado")
        }
    }
    return estadoJugador(jugador.estado)
}

private fun estadoJugador(estado: String): String = when (estado) {
    "inspecting" -> textoApp(R.string.competir_0c403aa0df, "Inspeccionando")
    "solving" -> textoApp(R.string.competir_36be2c0ed1, "Resolviendo")
    "finished" -> textoApp(R.string.competir_d3d5e1eee9, "Terminado")
    else -> textoApp(R.string.competir_8ddd8d8839, "Listo")
}

private fun tiempoSala(milisegundos: Long?): String =
    milisegundos?.let { tiempoCompactoCronometro(formatoTiempo(it / 1000.0).dropLast(1)) } ?: "—"
