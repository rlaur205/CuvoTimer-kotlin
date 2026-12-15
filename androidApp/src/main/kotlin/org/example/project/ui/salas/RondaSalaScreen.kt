package org.example.project.ui.salas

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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import org.example.project.salas.SalasUiState
import org.example.project.salas.ConexionSala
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
    val ilustrado = tema.esPlumon || tema.esHorizonte
    val acento = tema.acento
    val etiqueta = when {
        ilustrado && (state.resultadoLocal != null || jugadorLocal?.estado == "finished") ->
            textoApp(R.string.competir_tiempo_local, "Tiempo local")
        ilustrado && jugadorLocal == null -> textoApp(R.string.competir_observando, "Observando")
        jugadorLocal == null -> textoApp(R.string.competir_9f91c2a5a6, "Esperando la siguiente ronda")
        jugadorLocal.estado == "finished" -> textoApp(R.string.competir_d3d5e1eee9, "Terminado")
        !state.puedeResolver -> textoApp(R.string.competir_7b6ef2248c, "Esperando conexión")
        ronda.inspeccion -> textoApp(R.string.competir_8fe0c4e8f1, "Toca para inspeccionar")
        ajustes.mantenerParaIniciar -> textoApp(R.string.competir_5de96bcb27, "Mantén para iniciar")
        else -> textoApp(R.string.competir_dfdc58d0fb, "Toca para iniciar")
    }

    Column(
        Modifier
            .fillMaxSize()
            .then(
                when {
                    tema.esDiario -> Modifier.fondoPapelDiario(tema)
                    tema.esTicket -> Modifier.fondoTicket(tema, intentoActivo = state.timerState.enCurso)
                    tema.esPlano -> Modifier.fondoPlano(tema, intentoActivo = state.timerState.enCurso)
                    tema.esArcade -> Modifier.fondoArcade(tema, intentoActivo = state.timerState.enCurso)
                    else -> Modifier.fondoHorizonte(tema, intentoActivo = state.timerState.enCurso)
                },
            )
            .then(if (tema.esTerminal || tema.esTicket || tema.esArcade || tema.esPlano) Modifier else Modifier.statusBarsPadding())
            .navigationBarsPadding()
            .then(if (tema.esTerminal || tema.esTicket || tema.esArcade || tema.esPlano) Modifier else Modifier.padding(horizontal = 16.dp)),
    ) {
        if (tema.esTerminal && !state.timerState.enCurso) {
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
                                    Text(jugador.nombre, Modifier.weight(1f), color = tema.texto, fontSize = 11.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
                                            Text(jugador.nombre, Modifier.weight(1f, fill = false), color = tema.texto, fontWeight = FontWeight.SemiBold, fontSize = 11.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text(" (${jugador.solveCount})", color = tema.textoSecundario, fontSize = 11.sp)
                                            if (jugador.id == state.jugadorLocalId) {
                                                Text(
                                                    " " + textoApp(R.string.competir_tu, " · Tú").trim().removePrefix("·").trim(),
                                                    color = tema.acento, fontWeight = FontWeight.Bold, fontSize = 10.sp, maxLines = 1,
                                                )
                                            }
                                        }
                                        val estadoVisible = if (jugador.id == state.jugadorLocalId) {
                                            when {
                                                state.timerState.estaCorriendo -> textoApp(R.string.competir_36be2c0ed1, "Resolviendo")
                                                state.timerState.enInspeccion -> textoApp(R.string.competir_0c403aa0df, "Inspeccionando")
                                                state.resultadoPendiente -> textoApp(R.string.competir_d3d5e1eee9, "Terminado")
                                                else -> estadoJugador(jugador.estado)
                                            }
                                        } else estadoJugador(jugador.estado)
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
        } else if (tema.esDiario && !state.timerState.enCurso) {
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
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(textoApp(R.string.competir_0b2b1641aa, "Puntos"), color = tema.textoSecundario, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text(
                        if (pPuntos != null) "1. ${pPuntos.nombre} (${pPuntos.points})" else "—",
                        color = tema.diarioOcre,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(textoApp(R.string.competir_3b563524fd, "Media"), color = tema.textoSecundario, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text(
                        if (pMedia != null) "1. ${pMedia.nombre} · ${tiempoSala(pMedia.averageMilliseconds)}" else "—",
                        color = tema.diarioCobalto,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                val ganadorUltimo = ronda.jugadores.firstOrNull { ronda.esUltimoGanador(it) }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(textoApp(R.string.competir_476eed0034, "Último"), color = tema.textoSecundario, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text(
                        ganadorUltimo?.nombre ?: "—",
                        color = tema.diarioEsmeralda,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = FontFamily.Serif,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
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
        } else if (tema.esTicket && !state.timerState.enCurso) {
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
                                    Text(jugador.nombre, Modifier.weight(1f), color = tema.texto, fontSize = 11.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
                                            Text(jugador.nombre, Modifier.weight(1f, fill = false), color = tema.texto, fontWeight = FontWeight.SemiBold, fontSize = 11.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                        val estadoVisible = if (jugador.id == state.jugadorLocalId) {
                                            when {
                                                state.timerState.estaCorriendo -> textoApp(R.string.competir_36be2c0ed1, "Resolviendo")
                                                state.timerState.enInspeccion -> textoApp(R.string.competir_0c403aa0df, "Inspeccionando")
                                                state.resultadoPendiente -> textoApp(R.string.competir_d3d5e1eee9, "Terminado")
                                                else -> estadoJugador(jugador.estado)
                                            }
                                        } else estadoJugador(jugador.estado)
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
        } else if (tema.esPlano && !state.timerState.enCurso) {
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
                                    Text(jugador.nombre, Modifier.weight(1f), color = tema.texto, fontSize = 11.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
                                            Text(jugador.nombre, Modifier.weight(1f, fill = false), color = tema.texto, fontWeight = FontWeight.SemiBold, fontSize = 11.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                        val estadoVisible = if (jugador.id == state.jugadorLocalId) {
                                            when {
                                                state.timerState.estaCorriendo -> textoApp(R.string.competir_36be2c0ed1, "Resolviendo")
                                                state.timerState.enInspeccion -> textoApp(R.string.competir_0c403aa0df, "Inspeccionando")
                                                state.resultadoPendiente -> textoApp(R.string.competir_d3d5e1eee9, "Terminado")
                                                else -> estadoJugador(jugador.estado)
                                            }
                                        } else estadoJugador(jugador.estado)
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
        } else if (tema.esArcade && !state.timerState.enCurso) {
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
                                    Text(jugador.nombre, Modifier.weight(1f), color = tema.texto, fontSize = 11.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
                                            Text(jugador.nombre, Modifier.weight(1f, fill = false), color = tema.texto, fontWeight = FontWeight.SemiBold, fontSize = 11.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                        val estadoVisible = if (jugador.id == state.jugadorLocalId) {
                                            when {
                                                state.timerState.estaCorriendo -> textoApp(R.string.competir_36be2c0ed1, "Resolviendo")
                                                state.timerState.enInspeccion -> textoApp(R.string.competir_0c403aa0df, "Inspeccionando")
                                                state.resultadoPendiente -> textoApp(R.string.competir_d3d5e1eee9, "Terminado")
                                                else -> estadoJugador(jugador.estado)
                                            }
                                        } else estadoJugador(jugador.estado)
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
                                Text(jugador.nombre, Modifier.weight(1f), color = tema.texto, fontSize = 12.sp, lineHeight = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
                                        Text(jugador.nombre, Modifier.weight(1f, fill = false), color = tema.texto, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, lineHeight = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
                                    val estadoVisible = if (jugador.id == state.jugadorLocalId) {
                                        when {
                                            state.timerState.estaCorriendo -> textoApp(R.string.competir_36be2c0ed1, "Resolviendo")
                                            state.timerState.enInspeccion -> textoApp(R.string.competir_0c403aa0df, "Inspeccionando")
                                            state.resultadoPendiente -> textoApp(R.string.competir_d3d5e1eee9, "Terminado")
                                            else -> estadoJugador(jugador.estado)
                                        }
                                    } else estadoJugador(jugador.estado)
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
        Box(Modifier.fillMaxWidth().weight(1f)) {
            TimerArea(
                timerState = state.timerState,
                inspeccion15s = ronda.inspeccion,
                avisosInspeccion = ajustes.avisosInspeccion,
                precision = ajustes.precision,
                vibracion = ajustes.vibracion,
                ocultarTiempoCorriendo = ajustes.ocultarTiempoCorriendo,
                mantenerParaIniciar = ajustes.mantenerParaIniciar,
                tiempoEspera = ajustes.tiempoEspera,
                colorListo = ajustes.colorListo.color(tema.esOscuro),
                tamanoTimer = ajustes.tamanoTimer,
                fuenteTimer = ajustes.fuenteTimer,
                resultadoEnReposo = state.resultadoLocal,
                onIniciarInspeccion = onIniciarInspeccion,
                onIniciar = onIniciar,
                onDetener = onDetener,
                marcaInspeccionExterna = state.marcaInspeccion,
                marcaResolucionExterna = state.marcaResolucion,
                gestosHabilitados = habilitado,
                etiquetaReposo = etiqueta.takeIf { ilustrado && !state.resultadoPendiente },
                modifier = Modifier.fillMaxSize(),
            )
        }
        if (state.resultadoPendiente) {
            Text(if (state.enviandoResultado) textoApp(R.string.competir_ce4352c900, "Enviando resultado…") else textoApp(R.string.competir_3a78f67842, "Resultado pendiente de envío"), color = tema.textoSecundario)
            if (!state.enviandoResultado) TextButton(onClick = onReintentar) { Text(textoApp(R.string.competir_984807b15b, "Reintentar envío")) }
        } else if (!ilustrado && !state.timerState.enCurso) {
            Text(
                etiqueta,
                color = if (retro) tema.textoSobre(tema.retroNaranja) else tema.acento,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 12.dp)
                    .background(
                        if (retro) tema.retroNaranja else if (tema.esTerminal) tema.superficie else if (tema.esDiario) tema.superficie else if (tema.esTicket) tema.superficie else if (tema.esPlano) tema.superficie else if (tema.esArcade) tema.arcadeSuperficieProfunda else tema.acento.copy(alpha = .10f),
                        RoundedCornerShape(if (tema.esTerminal || tema.esArcade) 0.dp else if (tema.esDiario || tema.esPlano) 6.dp else 10.dp),
                    )
                    .then(
                        when {
                            retro -> Modifier.border(1.dp, tema.bordeBrutal, RoundedCornerShape(10.dp))
                            tema.esTicket -> Modifier.border(1.25.dp, tema.ticketBorde, RoundedCornerShape(10.dp))
                            tema.esPlano -> Modifier.border(1.4.dp, tema.planoBorde, RoundedCornerShape(6.dp))
                            tema.esTerminal || tema.esArcade -> Modifier.border(1.5.dp, tema.linea)
                            tema.esDiario -> Modifier.border(1.5.dp, tema.linea, RoundedCornerShape(6.dp))
                            else -> Modifier
                        },
                    )
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            )
        }
        state.aviso?.let { Text(it, color = tema.colorPeligro, modifier = Modifier.padding(bottom = 8.dp)) }
        if (state.conexion == ConexionSala.DESCONECTADA && !state.timerState.enCurso) {
            TextButton(onClick = onReconectar) { Text(textoApp(R.string.competir_4672d56942, "Reconectar")) }
        }
        if (state.esAnfitrion && ((!ilustrado && !tema.esTerminal && !tema.esTicket && !tema.esArcade && !tema.esPlano) || !state.timerState.enCurso)) {
            Button(
                onClick = onSiguienteRonda,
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
    if (state.confirmarSiguienteRonda) {
        Dialog(onDismissRequest = onCancelarSiguienteRonda) {
            AdaptiveCard(radius = if (tema.esTerminal || tema.esArcade) 0.dp else if (tema.esPlano) 6.dp else if (tema.esDiario) 12.dp else if (tema.esTicket) 14.dp else 18.dp) {
                Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        textoApp(R.string.competir_b05b673b58, "Aún hay competidores en curso"),
                        color = tema.texto,
                        fontSize = if (tema.esTicket || tema.esPlano) 21.sp else 19.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = if (tema.esDiario) FontFamily.Serif else if (tema.esArcade) FuenteArcade else if (tema.esTicket) FuenteTicket else if (tema.esPlano) FuentePlano else null,
                    )
                    Text(textoApp(R.string.competir_15f91b7b60, "Los competidores que no hayan terminado recibirán un DNF."), color = tema.textoSecundario)
                    TextButton(
                        onClick = onConfirmarSiguienteRonda,
                        enabled = state.puedeIniciarSiguienteRonda,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(textoApp(R.string.competir_19dd2d647c, "Siguiente ronda"), color = if (state.puedeIniciarSiguienteRonda) tema.colorPeligro else tema.textoSecundario)
                    }
                    TextButton(onClick = onCancelarSiguienteRonda, modifier = Modifier.fillMaxWidth()) {
                        Text(textoApp(R.string.competir_847607d75e, "Cancelar"), color = tema.texto)
                    }
                }
            }
        }
    }
}

private fun estadoJugador(estado: String): String = when (estado) {
    "inspecting" -> textoApp(R.string.competir_0c403aa0df, "Inspeccionando")
    "solving" -> textoApp(R.string.competir_36be2c0ed1, "Resolviendo")
    "finished" -> textoApp(R.string.competir_d3d5e1eee9, "Terminado")
    else -> textoApp(R.string.competir_8ddd8d8839, "Listo")
}

private fun tiempoSala(milisegundos: Long?): String =
    milisegundos?.let { formatoTiempo(it / 1000.0).dropLast(1) } ?: "—"
