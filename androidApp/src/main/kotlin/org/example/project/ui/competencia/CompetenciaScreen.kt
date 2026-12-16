package org.example.project.ui.competencia

import org.example.project.domain.tiempoCompactoCronometro
import org.example.project.R
import org.example.project.platform.textoApp
import org.example.project.ui.horizonte.fondoHorizonte
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.model.*
import org.example.project.theme.FuenteArcade
import org.example.project.theme.FuenteMonoCuvo
import org.example.project.theme.FuentePlano
import org.example.project.theme.FuenteTicket
import org.example.project.theme.LocalTemaApp
import org.example.project.theme.LocalMonoFont
import org.example.project.theme.colorMasDos
import org.example.project.theme.familiaTitulos
import org.example.project.ui.ticket.TicketBotonIcono
import org.example.project.ui.ticket.TicketEtiquetaBoleto
import org.example.project.ui.ticket.TicketTopHeader
import org.example.project.ui.ticket.colorearScrambleTicket
import org.example.project.ui.ticket.fondoTicket
import org.example.project.ui.ticket.reciboDentadoDoble
import org.example.project.ui.ticket.tarjetaBoletoCine
import org.example.project.ui.ticket.tarjetaBoletoPerforado
import org.example.project.ui.ticket.ticketBorde
import org.example.project.ui.ticket.ticketCoral
import org.example.project.ui.ticket.ticketCoralFondo
import org.example.project.ui.ticket.ticketIndigo
import org.example.project.ui.ticket.ticketOro
import org.example.project.ui.ticket.ticketOroFondo
import org.example.project.ui.ticket.ticketSombra
import org.example.project.ui.ticket.ticketTalon
import org.example.project.ui.ticket.ticketTeal
import org.example.project.ui.ticket.ticketTealFondo
import org.example.project.ui.ticket.ticketTextoContraste
import org.example.project.ui.arcade.ArcadeBotonPixelCircular
import org.example.project.ui.arcade.ArcadeEtiquetaPixel
import org.example.project.ui.arcade.ArcadeTopHeader
import org.example.project.ui.arcade.arcadeAmarillo
import org.example.project.ui.arcade.arcadeCian
import org.example.project.ui.arcade.arcadeCianFondo
import org.example.project.ui.arcade.arcadeRojo
import org.example.project.ui.arcade.arcadeRojoFondo
import org.example.project.ui.arcade.arcadeSombra
import org.example.project.ui.arcade.arcadeSuperficieProfunda
import org.example.project.ui.arcade.arcadeTextoContraste
import org.example.project.ui.arcade.arcadeVerde
import org.example.project.ui.arcade.arcadeVerdeFondo
import org.example.project.ui.arcade.colorearScrambleArcade
import org.example.project.ui.arcade.fondoArcade
import org.example.project.ui.arcade.marcoPixelArcade
import org.example.project.ui.diario.DiarioEtiquetaImpresa
import org.example.project.ui.diario.DiarioSelloPrensa
import org.example.project.ui.diario.DiarioTopMasthead
import org.example.project.ui.diario.bordeRasgadoInferior
import org.example.project.ui.diario.colorearScrambleDiario
import org.example.project.ui.diario.diarioBermellon
import org.example.project.ui.diario.diarioCobalto
import org.example.project.ui.diario.diarioCobaltoFondo
import org.example.project.ui.diario.diarioEsmeralda
import org.example.project.ui.diario.diarioOcre
import org.example.project.ui.diario.diarioOcreFondo
import org.example.project.ui.diario.diarioReglaSuave
import org.example.project.ui.diario.diarioTextoSobreOcre
import org.example.project.ui.diario.diarioTextoSobreTinta
import org.example.project.ui.diario.fondoPapelDiario
import org.example.project.ui.diario.marcasCortePrensa
import org.example.project.ui.diario.recortePrensaDiario
import org.example.project.ui.plumon.marcoPlumon
import org.example.project.ui.plano.PlanoBotonHerramienta
import org.example.project.ui.plano.PlanoEtiqueta
import org.example.project.ui.plano.PlanoTopHeader
import org.example.project.ui.plano.colorearScramblePlano
import org.example.project.ui.plano.fondoPlano
import org.example.project.ui.plano.marcoCrucePlano
import org.example.project.ui.plano.placaChaflanPlano
import org.example.project.ui.plano.planoAmarillo
import org.example.project.ui.plano.planoBorde
import org.example.project.ui.plano.planoCapaFondo
import org.example.project.ui.plano.planoCian
import org.example.project.ui.plano.planoCoral
import org.example.project.ui.plano.planoEsmeralda
import org.example.project.ui.plano.planoSuperficieProfunda
import org.example.project.ui.components.BotonTextoSuperior
import org.example.project.ui.components.escalaBotonSuperior
import org.example.project.ui.components.BrutalBox
import org.example.project.ui.components.BrutalIconButton
import org.example.project.ui.cronometro.TimerArea
import org.example.project.ui.icons.AppIcons
import org.example.project.ui.icons.ScrambleDiagramaCanvas
import org.example.project.ui.terminal.TerminalToolbarButton
import org.example.project.ui.terminal.TerminalToolbarTextButton
import org.example.project.ui.terminal.TerminalTopTabBar
import org.example.project.ui.terminal.colorearScrambleOneDark
import org.example.project.ui.terminal.terminalDivisorSuave
import org.example.project.ui.terminal.terminalOro
import org.example.project.viewmodel.CompetenciaViewModel

@Composable
fun CompetenciaScreen(vm: CompetenciaViewModel, ajustes: AjustesConfig, onCerrar: () -> Unit) {
    val state by vm.uiState.collectAsState()
    var historial by remember { mutableStateOf(false) }
    var mostrarDiagrama by remember { mutableStateOf(false) }
    DisposableEffect(Unit) { onDispose { vm.cancelarIntentoEnCurso() } }
    val activa = state.activa
    val tema = LocalTemaApp.current
    val ilustrado = tema.esPlumon || tema.esHorizonte
    fun salir() {
        if (historial) historial = false else {
            if (state.timerState.enCurso) vm.cancelarIntentoEnCurso()
            onCerrar()
        }
    }
    CompetenciaBackHandler { salir() }
    Column(
        Modifier
            .fillMaxSize()
            .then(
                when {
                    tema.esDiario -> Modifier.fondoPapelDiario(tema)
                    tema.esTicket -> Modifier.fondoTicket(tema, intentoActivo = state.timerState.enCurso)
                    tema.esArcade -> Modifier.fondoArcade(tema, intentoActivo = state.timerState.enCurso)
                    tema.esPlano -> Modifier.fondoPlano(tema, intentoActivo = state.timerState.enCurso)
                    else -> Modifier.fondoHorizonte(tema, intentoActivo = state.timerState.enCurso)
                },
            )
            .then(if (tema.esTerminal || tema.esDiario || tema.esTicket || tema.esArcade || tema.esPlano) Modifier else Modifier.statusBarsPadding())
            .navigationBarsPadding()
            .imePadding(),
    ) {
        when {
            historial -> {
                if (tema.esTerminal) {
                    TerminalTopTabBar(
                        titulo = textoApp(R.string.competir_eb6710d16f, "Historial"),
                        leading = {
                            TerminalToolbarButton(
                                icon = AppIcons.Back,
                                contentDescription = textoApp(R.string.competir_270ca015c0, "Volver"),
                                onClick = ::salir,
                                tint = tema.acento,
                            )
                        },
                    )
                } else if (tema.esDiario) {
                    DiarioTopMasthead(
                        titulo = textoApp(R.string.competir_eb6710d16f, "Historial"),
                        leading = {
                            DiarioSelloPrensa(
                                icon = AppIcons.Back,
                                contentDescription = textoApp(R.string.competir_270ca015c0, "Volver"),
                                tint = tema.diarioCobalto,
                                fillColor = tema.diarioCobaltoFondo,
                                onClick = ::salir,
                            )
                        },
                    )
                } else if (tema.esTicket) {
                    TicketTopHeader(
                        titulo = textoApp(R.string.competir_eb6710d16f, "Historial"),
                        leading = {
                            TicketBotonIcono(
                                icon = AppIcons.Back,
                                contentDescription = textoApp(R.string.competir_270ca015c0, "Volver"),
                                containerColor = tema.ticketIndigo,
                                tint = tema.ticketTextoContraste(tema.ticketIndigo),
                                onClick = ::salir,
                            )
                        },
                    )
                } else if (tema.esPlano) {
                    PlanoTopHeader(
                        titulo = textoApp(R.string.competir_eb6710d16f, "Historial"),
                        leading = {
                            PlanoBotonHerramienta(
                                icon = AppIcons.Back,
                                contentDescription = textoApp(R.string.competir_270ca015c0, "Volver"),
                                colorAcento = tema.planoCian,
                                enabled = true,
                                onClick = ::salir,
                            )
                        },
                    )
                } else if (tema.esArcade) {
                    ArcadeTopHeader(
                        titulo = textoApp(R.string.competir_eb6710d16f, "Historial"),
                        leading = {
                            ArcadeBotonPixelCircular(
                                icon = AppIcons.Back,
                                contentDescription = textoApp(R.string.competir_270ca015c0, "Volver"),
                                colorBoton = tema.arcadeCian,
                                colorIcono = tema.arcadeTextoContraste(tema.arcadeCian),
                                onClick = ::salir,
                            )
                        },
                    )
                } else {
                    Box(Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 16.dp), contentAlignment = Alignment.CenterStart) {
                        BotonCompetencia(AppIcons.Back, textoApp(R.string.competir_270ca015c0, "Volver"), tema.retroAmarillo, onClick = ::salir)
                        if (!tema.esRetro) {
                            Text(textoApp(R.string.competir_eb6710d16f, "Historial"), Modifier.align(Alignment.Center), color = tema.texto, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        }
                    }
                }
                HistorialCompetenciasScreen(
                    historial = state.historial,
                    onEliminar = vm::borrarHistorial,
                    onRepetir = { config -> if (vm.iniciar(config)) historial = false },
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                )
            }
            activa == null -> {
                if (tema.esTerminal) {
                    TerminalTopTabBar(
                        titulo = textoApp(R.string.competir_81673611fc, "Competencia"),
                        trailing = {
                            TerminalToolbarButton(
                                icon = AppIcons.ClockHistory,
                                contentDescription = textoApp(R.string.competir_eb6710d16f, "Historial"),
                                onClick = { historial = true },
                                tint = tema.terminalOro,
                            )
                            Box(Modifier.width(1.dp).height(46.dp).background(tema.linea))
                            TerminalToolbarTextButton(
                                texto = textoApp(R.string.competir_92eb39a140, "Cerrar"),
                                onClick = ::salir,
                                tint = tema.texto,
                            )
                        },
                    )
                } else if (tema.esDiario) {
                    DiarioTopMasthead(
                        titulo = textoApp(R.string.competir_81673611fc, "Competencia"),
                        trailing = {
                            DiarioSelloPrensa(
                                icon = AppIcons.ClockHistory,
                                contentDescription = textoApp(R.string.competir_eb6710d16f, "Historial"),
                                tint = tema.diarioOcre,
                                fillColor = tema.diarioOcreFondo,
                                onClick = { historial = true },
                            )
                            DiarioSelloPrensa(
                                icon = AppIcons.Close,
                                contentDescription = textoApp(R.string.competir_92eb39a140, "Cerrar"),
                                tint = tema.diarioBermellon,
                                fillColor = tema.superficie,
                                onClick = ::salir,
                            )
                        },
                    )
                } else if (tema.esTicket) {
                    TicketTopHeader(
                        titulo = textoApp(R.string.competir_81673611fc, "Competencia"),
                        trailing = {
                            TicketBotonIcono(
                                icon = AppIcons.ClockHistory,
                                contentDescription = textoApp(R.string.competir_eb6710d16f, "Historial"),
                                containerColor = tema.ticketOro,
                                tint = tema.ticketTextoContraste(tema.ticketOro),
                                onClick = { historial = true },
                            )
                            TicketBotonIcono(
                                icon = AppIcons.Close,
                                contentDescription = textoApp(R.string.competir_92eb39a140, "Cerrar"),
                                containerColor = tema.ticketCoral,
                                tint = tema.ticketTextoContraste(tema.ticketCoral),
                                onClick = ::salir,
                            )
                        },
                    )
                } else if (tema.esPlano) {
                    PlanoTopHeader(
                        titulo = textoApp(R.string.competir_81673611fc, "Competencia"),
                        trailing = {
                            PlanoBotonHerramienta(
                                icon = AppIcons.ClockHistory,
                                contentDescription = textoApp(R.string.competir_eb6710d16f, "Historial"),
                                colorAcento = tema.planoAmarillo,
                                enabled = true,
                                onClick = { historial = true },
                            )
                            PlanoBotonHerramienta(
                                icon = AppIcons.Close,
                                contentDescription = textoApp(R.string.competir_92eb39a140, "Cerrar"),
                                colorAcento = tema.planoCoral,
                                enabled = true,
                                onClick = ::salir,
                            )
                        },
                    )
                } else if (tema.esArcade) {
                    ArcadeTopHeader(
                        titulo = textoApp(R.string.competir_81673611fc, "Competencia"),
                        trailing = {
                            ArcadeBotonPixelCircular(
                                icon = AppIcons.ClockHistory,
                                contentDescription = textoApp(R.string.competir_eb6710d16f, "Historial"),
                                colorBoton = tema.arcadeAmarillo,
                                colorIcono = tema.arcadeTextoContraste(tema.arcadeAmarillo),
                                onClick = { historial = true },
                            )
                            ArcadeBotonPixelCircular(
                                icon = AppIcons.Close,
                                contentDescription = textoApp(R.string.competir_92eb39a140, "Cerrar"),
                                colorBoton = tema.arcadeRojo,
                                colorIcono = tema.arcadeTextoContraste(tema.arcadeRojo),
                                onClick = ::salir,
                            )
                        },
                    )
                } else {
                    Box(Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 16.dp), contentAlignment = Alignment.Center) {
                        Text(textoApp(R.string.competir_81673611fc, "Competencia"), color = tema.texto, fontWeight = if (tema.esRetro) FontWeight.Black else FontWeight.Bold, fontSize = 18.sp)
                        Box(Modifier.align(Alignment.CenterStart)) {
                            if (tema.esRetro) BotonCompetencia(AppIcons.Close, textoApp(R.string.competir_92eb39a140, "Cerrar"), tema.retroAmarillo, onClick = ::salir)
                            else BotonTextoSuperior(
                                textoApp(R.string.competir_92eb39a140, "Cerrar"),
                                onClick = ::salir,
                                modifier = Modifier.background(tema.superficie.copy(alpha = 0.75f), RoundedCornerShape(50))
                                    .border(0.5.dp, tema.linea, RoundedCornerShape(50)),
                            )
                        }
                        Box(Modifier.align(Alignment.CenterEnd)) {
                            BotonCompetencia(AppIcons.ClockHistory, textoApp(R.string.competir_eb6710d16f, "Historial"), tema.retroLila) { historial = true }
                        }
                    }
                }
                if (state.resumen == null) ConfiguracionCompetenciaScreen(onIniciar = { vm.iniciar(it) }, modifier = Modifier.weight(1f))
            }
            else -> {
                val ronda = activa.rondaActual
                val listo = state.scrambleListo && !activa.listaParaConfirmar && state.intentoPendiente == null
                val config = LocalConfiguration.current
                val puedeDesplazar = config.fontScale >= 1.3f || config.screenHeightDp < 620
                val scroll = rememberScrollState()
                BoxWithConstraints(Modifier.fillMaxSize()) {
                    val altoDisponible = maxHeight
                    Column(
                        Modifier
                            .fillMaxSize()
                            .then(if (state.timerState.enCurso || tema.esTerminal || tema.esDiario || tema.esTicket || tema.esArcade) Modifier else Modifier.padding(horizontal = 16.dp))
                            .then(if (puedeDesplazar) Modifier.verticalScroll(scroll, enabled = !state.timerState.enCurso) else Modifier),
                    ) {
                        if (!state.timerState.enCurso) {
                            if (tema.esTerminal && ronda != null) {
                                TerminalTopTabBar(
                                    titulo = nombreRonda(activa.configuracion.nombresRondas[ronda.indice]),
                                    subtitulo = "${activa.configuracion.categoria} · ${activa.configuracion.formato.titulo}",
                                    badge = "${minOf(ronda.intentos.size + 1, activa.configuracion.formato.cantidadIntentos)}/${activa.configuracion.formato.cantidadIntentos}",
                                    badgeColor = tema.terminalOro,
                                    trailing = {
                                        TerminalToolbarButton(
                                            icon = AppIcons.ClockHistory,
                                            contentDescription = textoApp(R.string.competir_eb6710d16f, "Historial"),
                                            onClick = { historial = true },
                                            tint = tema.terminalOro,
                                        )
                                        Box(Modifier.width(1.dp).height(46.dp).background(tema.linea))
                                        TerminalToolbarButton(
                                            icon = AppIcons.CubeDiagram,
                                            contentDescription = textoApp(R.string.competir_b8f93678f5, "Ver mezcla y diagrama"),
                                            onClick = { mostrarDiagrama = true },
                                            enabled = activa.scramblePendiente != null,
                                            tint = tema.acento,
                                        )
                                        Box(Modifier.width(1.dp).height(46.dp).background(tema.linea))
                                        TerminalToolbarTextButton(
                                            texto = textoApp(R.string.competir_1127863ae4, "Pausar"),
                                            onClick = ::salir,
                                            tint = tema.texto,
                                        )
                                    },
                                )
                                val guia = when (val meta = activa.metaUltimoIntento) {
                                    MetaUltimoIntento.Asegurada -> textoApp(R.string.competir_241859fb5f, "Meta asegurada") to tema.colorMejor
                                    MetaUltimoIntento.Inalcanzable -> textoApp(R.string.competir_d3855a634d, "Meta inalcanzable") to tema.colorPeligro
                                    is MetaUltimoIntento.Marca -> textoApp(R.string.competir_necesitas, "Necesitas %1\$s o menos", tiempoCompactoCronometro(textoMarcaCompetencia(meta.centesimas))) to tema.acento
                                    null -> null
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(tema.superficie)
                                        .padding(horizontal = 14.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text(textoApp(R.string.competir_b6755d218d, "Meta").uppercase(), fontFamily = LocalMonoFont.current, fontSize = 10.5.sp, color = tema.textoSecundario)
                                        Text(tiempoCompactoCronometro(textoMarcaCompetencia(activa.configuracion.metas[ronda.indice])), fontFamily = LocalMonoFont.current, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = tema.terminalOro)
                                    }
                                    if (guia != null) {
                                        Text(guia.first, fontFamily = LocalMonoFont.current, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = guia.second)
                                    }
                                }
                                Box(Modifier.fillMaxWidth().height(1.dp).background(tema.linea))
                                if (ronda.intentos.isNotEmpty()) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().background(tema.superficie).horizontalScroll(rememberScrollState()),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        ronda.intentos.forEachIndexed { idx, intento ->
                                            if (idx > 0) Box(Modifier.width(1.dp).height(34.dp).background(tema.terminalDivisorSuave))
                                            val fg = when (intento.penalizacion) {
                                                PenalizacionTiempo.DNF -> tema.colorPeligro
                                                PenalizacionTiempo.MAS_DOS -> tema.colorMasDos
                                                PenalizacionTiempo.NINGUNA -> tema.texto
                                            }
                                            Text(
                                                text = "${idx + 1}: ${tiempoCompactoCronometro(intento.texto(largo = false))}",
                                                fontFamily = LocalMonoFont.current,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = fg,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                            )
                                        }
                                    }
                                    Box(Modifier.fillMaxWidth().height(1.dp).background(tema.linea))
                                }
                                if (ajustes.mostrarScramble && (activa.scramblePendiente != null || state.generandoScramble)) {
                                    val scrambleText = activa.scramblePendiente
                                    Box(
                                        modifier = Modifier.fillMaxWidth().background(tema.fondo).padding(horizontal = 14.dp, vertical = 12.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        if (scrambleText != null) {
                                            Text(
                                                text = colorearScrambleOneDark(scrambleText, tema),
                                                style = ajustes.fuenteScramble.textStyle(sizeSp = ajustes.tamanoScramble.tamanoFuenteAjustado(activa.configuracion.categoria), monoFontOverride = LocalMonoFont.current),
                                                textAlign = TextAlign.Center,
                                            )
                                        } else if (tema.esDiario && ronda != null) {
                                DiarioTopMasthead(
                                    titulo = nombreRonda(activa.configuracion.nombresRondas[ronda.indice]),
                                    subtitulo = "${activa.configuracion.categoria} · ${activa.configuracion.formato.titulo}",
                                    trailing = {
                                        DiarioEtiquetaImpresa(
                                            texto = "${minOf(ronda.intentos.size + 1, activa.configuracion.formato.cantidadIntentos)}/${activa.configuracion.formato.cantidadIntentos}",
                                            colorFondo = tema.diarioOcre,
                                            colorTexto = tema.diarioTextoSobreOcre,
                                        )
                                        DiarioSelloPrensa(
                                            icon = AppIcons.ClockHistory,
                                            contentDescription = textoApp(R.string.competir_eb6710d16f, "Historial"),
                                            tint = tema.diarioOcre,
                                            fillColor = tema.diarioOcreFondo,
                                            onClick = { historial = true },
                                        )
                                        DiarioSelloPrensa(
                                            icon = AppIcons.CubeDiagram,
                                            contentDescription = textoApp(R.string.competir_b8f93678f5, "Ver mezcla y diagrama"),
                                            tint = tema.diarioCobalto,
                                            fillColor = tema.diarioCobaltoFondo,
                                            onClick = { mostrarDiagrama = true },
                                            enabled = activa.scramblePendiente != null,
                                        )
                                        DiarioSelloPrensa(
                                            icon = AppIcons.Close,
                                            contentDescription = textoApp(R.string.competir_1127863ae4, "Pausar"),
                                            tint = tema.diarioBermellon,
                                            fillColor = tema.superficie,
                                            onClick = ::salir,
                                        )
                                    },
                                )
                                val guia = when (val meta = activa.metaUltimoIntento) {
                                    MetaUltimoIntento.Asegurada -> textoApp(R.string.competir_241859fb5f, "Meta asegurada") to tema.diarioEsmeralda
                                    MetaUltimoIntento.Inalcanzable -> textoApp(R.string.competir_d3855a634d, "Meta inalcanzable") to tema.diarioBermellon
                                    is MetaUltimoIntento.Marca -> textoApp(R.string.competir_necesitas, "Necesitas %1\$s o menos", tiempoCompactoCronometro(textoMarcaCompetencia(meta.centesimas))) to tema.diarioCobalto
                                    null -> null
                                }
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 6.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .recortePrensaDiario(tema, radio = 6.dp, dobleFilete = false, sombraOffset = 2.5.dp)
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                textoApp(R.string.competir_b6755d218d, "Meta").uppercase(),
                                                fontFamily = LocalMonoFont.current,
                                                fontSize = 10.5.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = tema.textoSecundario,
                                            )
                                            Text(
                                                tiempoCompactoCronometro(textoMarcaCompetencia(activa.configuracion.metas[ronda.indice])),
                                                fontFamily = FontFamily.Serif,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Black,
                                                color = tema.diarioOcre,
                                            )
                                        }
                                        if (guia != null) {
                                            DiarioEtiquetaImpresa(
                                                texto = guia.first,
                                                colorFondo = guia.second,
                                                colorTexto = if (guia.second == tema.diarioOcre) tema.diarioTextoSobreOcre else tema.diarioTextoSobreTinta,
                                            )
                                        }
                                    }
                                    if (ronda.intentos.isNotEmpty()) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            ronda.intentos.forEachIndexed { idx, intento ->
                                                val fg = when (intento.penalizacion) {
                                                    PenalizacionTiempo.DNF -> tema.diarioBermellon
                                                    PenalizacionTiempo.MAS_DOS -> tema.diarioOcre
                                                    PenalizacionTiempo.NINGUNA -> tema.texto
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(5.dp))
                                                        .background(tema.superficie)
                                                        .border(1.dp, tema.linea.copy(alpha = 0.45f), RoundedCornerShape(5.dp))
                                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                                ) {
                                                    Text(
                                                        text = "${idx + 1}: ${tiempoCompactoCronometro(intento.texto(largo = false))}",
                                                        fontFamily = FontFamily.Serif,
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = fg,
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    if (ajustes.mostrarScramble && (activa.scramblePendiente != null || state.generandoScramble)) {
                                        val scrambleText = activa.scramblePendiente
                                        val bordeScramble = tema.linea.copy(alpha = if (tema.esOscuro) 0.72f else 0.58f)
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .bordeRasgadoInferior(fondo = tema.superficie, borde = bordeScramble),
                                        ) {
                                            Box(Modifier.fillMaxWidth().height(1.2.dp).background(bordeScramble))
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .marcasCortePrensa(tema.diarioReglaSuave)
                                                    .padding(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 16.dp),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                if (scrambleText != null) {
                                                    Text(
                                                        text = colorearScrambleDiario(scrambleText, tema),
                                                        style = ajustes.fuenteScramble.textStyle(
                                                            sizeSp = ajustes.tamanoScramble.tamanoFuenteAjustado(activa.configuracion.categoria),
                                                            weightOverride = FontWeight.Bold,
                                                            monoFontOverride = LocalMonoFont.current,
                                                        ),
                                                        textAlign = TextAlign.Center,
                                                    )
                                                } else {
                                                    Text(textoApp(R.string.competir_e8da3fc81b, "Preparando mezcla…"), fontFamily = FontFamily.Serif, color = tema.textoSecundario, textAlign = TextAlign.Center)
                                                }
                                            }
                                        }
                                    } else if (state.generandoScramble) {
                                        Text(textoApp(R.string.competir_e8da3fc81b, "Preparando mezcla…"), Modifier.fillMaxWidth().padding(top = 6.dp), fontFamily = FontFamily.Serif, color = tema.textoSecundario, textAlign = TextAlign.Center)
                                    }
                                }
                            } else {
                                            Text(textoApp(R.string.competir_e8da3fc81b, "Preparando mezcla…"), fontFamily = LocalMonoFont.current, color = tema.textoSecundario, textAlign = TextAlign.Center)
                                        }
                                    }
                                    Box(Modifier.fillMaxWidth().height(1.dp).background(tema.terminalDivisorSuave))
                                } else if (state.generandoScramble) {
                                    Text(textoApp(R.string.competir_e8da3fc81b, "Preparando mezcla…"), Modifier.fillMaxWidth().padding(top = 8.dp), fontFamily = LocalMonoFont.current, color = tema.textoSecundario, textAlign = TextAlign.Center)
                                }
                            } else if (tema.esTicket && ronda != null) {
                                TicketTopHeader(
                                    titulo = nombreRonda(activa.configuracion.nombresRondas[ronda.indice]),
                                    subtitulo = "${activa.configuracion.categoria} · ${activa.configuracion.formato.titulo}",
                                    trailing = {
                                        TicketEtiquetaBoleto(
                                            texto = "${minOf(ronda.intentos.size + 1, activa.configuracion.formato.cantidadIntentos)}/${activa.configuracion.formato.cantidadIntentos}",
                                            colorFondo = tema.ticketOro,
                                            colorTexto = tema.ticketTextoContraste(tema.ticketOro),
                                        )
                                        TicketBotonIcono(
                                            icon = AppIcons.ClockHistory,
                                            contentDescription = textoApp(R.string.competir_eb6710d16f, "Historial"),
                                            containerColor = tema.ticketOro,
                                            tint = tema.ticketTextoContraste(tema.ticketOro),
                                            onClick = { historial = true },
                                        )
                                        TicketBotonIcono(
                                            icon = AppIcons.CubeDiagram,
                                            contentDescription = textoApp(R.string.competir_b8f93678f5, "Ver mezcla y diagrama"),
                                            containerColor = tema.ticketIndigo,
                                            tint = tema.ticketTextoContraste(tema.ticketIndigo),
                                            enabled = activa.scramblePendiente != null,
                                            onClick = { mostrarDiagrama = true },
                                        )
                                        TicketBotonIcono(
                                            icon = AppIcons.Close,
                                            contentDescription = textoApp(R.string.competir_1127863ae4, "Pausar"),
                                            containerColor = tema.ticketCoral,
                                            tint = tema.ticketTextoContraste(tema.ticketCoral),
                                            onClick = ::salir,
                                        )
                                    },
                                )
                                val guia = when (val meta = activa.metaUltimoIntento) {
                                    MetaUltimoIntento.Asegurada -> textoApp(R.string.competir_241859fb5f, "Meta asegurada") to tema.ticketTeal
                                    MetaUltimoIntento.Inalcanzable -> textoApp(R.string.competir_d3855a634d, "Meta inalcanzable") to tema.ticketCoral
                                    is MetaUltimoIntento.Marca -> textoApp(R.string.competir_necesitas, "Necesitas %1\$s o menos", tiempoCompactoCronometro(textoMarcaCompetencia(meta.centesimas))) to tema.ticketIndigo
                                    null -> null
                                }
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 6.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .tarjetaBoletoPerforado(
                                                fondo = tema.superficie,
                                                borde = tema.ticketBorde,
                                                sombra = tema.ticketSombra,
                                                radio = 10.dp,
                                                muesca = 4.dp,
                                            )
                                            .padding(horizontal = 14.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(
                                            text = "${textoApp(R.string.competir_b6755d218d, "Meta").uppercase()} ${tiempoCompactoCronometro(textoMarcaCompetencia(activa.configuracion.metas[ronda.indice]))}",
                                            fontFamily = FuenteTicket,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = tema.texto,
                                            letterSpacing = 0.5.sp,
                                        )
                                        if (guia != null) {
                                            TicketEtiquetaBoleto(
                                                texto = guia.first,
                                                colorFondo = guia.second,
                                                colorTexto = tema.ticketTextoContraste(guia.second),
                                            )
                                        }
                                    }
                                    if (ronda.intentos.isNotEmpty()) {
                                        val mejorInt = ronda.intentos.minByOrNull { it.segundosValidos ?: Double.POSITIVE_INFINITY }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            ronda.intentos.forEach { intento ->
                                                val esMejorInt = intento.id == mejorInt?.id
                                                val colBorde = when {
                                                    intento.penalizacion == PenalizacionTiempo.DNF -> tema.ticketCoral
                                                    esMejorInt -> tema.ticketTeal
                                                    intento.penalizacion == PenalizacionTiempo.MAS_DOS -> tema.ticketOro
                                                    else -> tema.ticketBorde
                                                }
                                                val colFondo = when {
                                                    intento.penalizacion == PenalizacionTiempo.DNF -> tema.ticketCoralFondo
                                                    esMejorInt -> tema.ticketTealFondo
                                                    intento.penalizacion == PenalizacionTiempo.MAS_DOS -> tema.ticketOroFondo
                                                    else -> tema.ticketTalon
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .tarjetaBoletoCine(
                                                            fondo = colFondo,
                                                            borde = colBorde,
                                                            sombra = tema.ticketSombra,
                                                            muesca = 3.dp,
                                                        )
                                                        .padding(vertical = 6.dp),
                                                    contentAlignment = Alignment.Center,
                                                ) {
                                                    Text(
                                                        text = tiempoCompactoCronometro(textoIntentoCompetencia(intento)),
                                                        fontFamily = LocalMonoFont.current,
                                                        fontSize = 12.5.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = colBorde,
                                                        maxLines = 1,
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    val scrambleText = activa.scramblePendiente
                                    if (scrambleText != null) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .reciboDentadoDoble(
                                                    fondo = tema.superficie,
                                                    borde = tema.ticketBorde,
                                                    sombra = tema.ticketSombra,
                                                    altoDiente = 5.dp,
                                                )
                                                .padding(horizontal = 14.dp, vertical = 12.dp),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                text = colorearScrambleTicket(scrambleText, tema),
                                                style = ajustes.fuenteScramble.textStyle(
                                                    sizeSp = ajustes.tamanoScramble.tamanoFuenteAjustado(activa.configuracion.categoria),
                                                    weightOverride = FontWeight.Bold,
                                                    monoFontOverride = LocalMonoFont.current,
                                                ),
                                                textAlign = TextAlign.Center,
                                            )
                                        }
                                    } else if (state.generandoScramble) {
                                        Text(
                                            text = textoApp(R.string.competir_e8da3fc81b, "Preparando mezcla…"),
                                            fontFamily = LocalMonoFont.current,
                                            color = tema.textoSecundario,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.fillMaxWidth(),
                                        )
                                    }
                                }
                            } else if (tema.esPlano && ronda != null) {
                                PlanoTopHeader(
                                    titulo = nombreRonda(activa.configuracion.nombresRondas[ronda.indice]),
                                    subtitulo = "${activa.configuracion.categoria} · ${activa.configuracion.formato.titulo}",
                                    trailing = {
                                        PlanoEtiqueta(
                                            texto = "${minOf(ronda.intentos.size + 1, activa.configuracion.formato.cantidadIntentos)}/${activa.configuracion.formato.cantidadIntentos}",
                                            colorAcento = tema.planoAmarillo,
                                        )
                                        PlanoBotonHerramienta(
                                            icon = AppIcons.ClockHistory,
                                            contentDescription = textoApp(R.string.competir_eb6710d16f, "Historial"),
                                            colorAcento = tema.planoAmarillo,
                                            enabled = true,
                                            onClick = { historial = true },
                                        )
                                        PlanoBotonHerramienta(
                                            icon = AppIcons.CubeDiagram,
                                            contentDescription = textoApp(R.string.competir_b8f93678f5, "Ver mezcla y diagrama"),
                                            colorAcento = tema.planoCian,
                                            enabled = activa.scramblePendiente != null,
                                            onClick = { mostrarDiagrama = true },
                                        )
                                        PlanoBotonHerramienta(
                                            icon = AppIcons.Close,
                                            contentDescription = textoApp(R.string.competir_1127863ae4, "Pausar"),
                                            colorAcento = tema.planoCoral,
                                            enabled = true,
                                            onClick = ::salir,
                                        )
                                    },
                                )
                                val guia = when (val meta = activa.metaUltimoIntento) {
                                    MetaUltimoIntento.Asegurada -> textoApp(R.string.competir_241859fb5f, "Meta asegurada") to tema.planoEsmeralda
                                    MetaUltimoIntento.Inalcanzable -> textoApp(R.string.competir_d3855a634d, "Meta inalcanzable") to tema.planoCoral
                                    is MetaUltimoIntento.Marca -> textoApp(R.string.competir_necesitas, "Necesitas %1\$s o menos", tiempoCompactoCronometro(textoMarcaCompetencia(meta.centesimas))) to tema.planoCian
                                    null -> null
                                }
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 6.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .placaChaflanPlano(
                                                fondo = tema.planoSuperficieProfunda,
                                                borde = tema.planoBorde,
                                                chaflan = 7.dp,
                                                grosorBorde = 1.4.dp,
                                            )
                                            .padding(horizontal = 14.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(
                                            text = "${textoApp(R.string.competir_b6755d218d, "Meta").uppercase()} ${tiempoCompactoCronometro(textoMarcaCompetencia(activa.configuracion.metas[ronda.indice]))}",
                                            fontFamily = FuentePlano,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = tema.texto,
                                            letterSpacing = 0.5.sp,
                                        )
                                        if (guia != null) {
                                            PlanoEtiqueta(
                                                texto = guia.first,
                                                colorAcento = guia.second,
                                            )
                                        }
                                    }
                                    if (ronda.intentos.isNotEmpty()) {
                                        val mejorInt = ronda.intentos.minByOrNull { it.segundosValidos ?: Double.POSITIVE_INFINITY }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            ronda.intentos.forEach { intento ->
                                                val esMejorInt = intento.id == mejorInt?.id
                                                val colBorde = when {
                                                    intento.penalizacion == PenalizacionTiempo.DNF -> tema.planoCoral
                                                    esMejorInt -> tema.planoEsmeralda
                                                    intento.penalizacion == PenalizacionTiempo.MAS_DOS -> tema.planoAmarillo
                                                    else -> tema.planoBorde
                                                }
                                                val colFondo = when {
                                                    intento.penalizacion == PenalizacionTiempo.DNF -> tema.planoCapaFondo(tema.planoCoral)
                                                    esMejorInt -> tema.planoCapaFondo(tema.planoEsmeralda)
                                                    intento.penalizacion == PenalizacionTiempo.MAS_DOS -> tema.planoCapaFondo(tema.planoAmarillo)
                                                    else -> tema.superficie
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .placaChaflanPlano(
                                                            fondo = colFondo,
                                                            borde = colBorde,
                                                            chaflan = 6.dp,
                                                            grosorBorde = 1.4.dp,
                                                        )
                                                        .padding(vertical = 6.dp),
                                                    contentAlignment = Alignment.Center,
                                                ) {
                                                    Text(
                                                        text = tiempoCompactoCronometro(textoIntentoCompetencia(intento)),
                                                        fontFamily = FuenteMonoCuvo,
                                                        fontSize = 12.5.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = colBorde,
                                                        maxLines = 1,
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    val scrambleText = activa.scramblePendiente
                                    if (scrambleText != null) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .marcoCrucePlano(
                                                    fondo = tema.superficie,
                                                    borde = tema.planoBorde,
                                                    colorEscuadra = tema.planoCian,
                                                )
                                                .padding(horizontal = 14.dp, vertical = 12.dp),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                text = colorearScramblePlano(scrambleText, tema),
                                                style = ajustes.fuenteScramble.textStyle(
                                                    sizeSp = ajustes.tamanoScramble.tamanoFuenteAjustado(activa.configuracion.categoria),
                                                    weightOverride = FontWeight.Bold,
                                                    monoFontOverride = LocalMonoFont.current,
                                                ),
                                                textAlign = TextAlign.Center,
                                            )
                                        }
                                    } else if (state.generandoScramble) {
                                        Text(
                                            text = textoApp(R.string.competir_e8da3fc81b, "Preparando mezcla…"),
                                            fontFamily = FuenteMonoCuvo,
                                            color = tema.textoSecundario,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.fillMaxWidth(),
                                        )
                                    }
                                }
                            } else if (tema.esArcade && ronda != null) {
                                ArcadeTopHeader(
                                    titulo = nombreRonda(activa.configuracion.nombresRondas[ronda.indice]),
                                    subtitulo = "${activa.configuracion.categoria} · ${activa.configuracion.formato.titulo}",
                                    trailing = {
                                        ArcadeEtiquetaPixel(
                                            texto = "${minOf(ronda.intentos.size + 1, activa.configuracion.formato.cantidadIntentos)}/${activa.configuracion.formato.cantidadIntentos}",
                                            colorFondo = tema.arcadeAmarillo,
                                            colorTexto = tema.arcadeTextoContraste(tema.arcadeAmarillo),
                                            paso = 2.8.dp,
                                        )
                                        ArcadeBotonPixelCircular(
                                            icon = AppIcons.ClockHistory,
                                            contentDescription = textoApp(R.string.competir_eb6710d16f, "Historial"),
                                            colorBoton = tema.arcadeAmarillo,
                                            colorIcono = tema.arcadeTextoContraste(tema.arcadeAmarillo),
                                            onClick = { historial = true },
                                        )
                                        ArcadeBotonPixelCircular(
                                            icon = AppIcons.CubeDiagram,
                                            contentDescription = textoApp(R.string.competir_b8f93678f5, "Ver mezcla y diagrama"),
                                            colorBoton = tema.arcadeCian,
                                            colorIcono = tema.arcadeTextoContraste(tema.arcadeCian),
                                            enabled = activa.scramblePendiente != null,
                                            onClick = { mostrarDiagrama = true },
                                        )
                                        ArcadeBotonPixelCircular(
                                            icon = AppIcons.Close,
                                            contentDescription = textoApp(R.string.competir_1127863ae4, "Pausar"),
                                            colorBoton = tema.arcadeRojo,
                                            colorIcono = tema.arcadeTextoContraste(tema.arcadeRojo),
                                            onClick = ::salir,
                                        )
                                    },
                                )
                                val guia = when (val meta = activa.metaUltimoIntento) {
                                    MetaUltimoIntento.Asegurada -> textoApp(R.string.competir_241859fb5f, "Meta asegurada") to tema.arcadeVerde
                                    MetaUltimoIntento.Inalcanzable -> textoApp(R.string.competir_d3855a634d, "Meta inalcanzable") to tema.arcadeRojo
                                    is MetaUltimoIntento.Marca -> textoApp(R.string.competir_necesitas, "Necesitas %1\$s o menos", tiempoCompactoCronometro(textoMarcaCompetencia(meta.centesimas))) to tema.arcadeCian
                                    null -> null
                                }
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 6.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .marcoPixelArcade(
                                                fondo = tema.arcadeSuperficieProfunda,
                                                borde = tema.linea,
                                                sombra = tema.arcadeSombra,
                                                paso = 4.dp,
                                                dobleLinea = false,
                                            )
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(
                                            text = "${textoApp(R.string.competir_b6755d218d, "Meta").uppercase()} ${tiempoCompactoCronometro(textoMarcaCompetencia(activa.configuracion.metas[ronda.indice]))}",
                                            fontFamily = FuenteArcade,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = tema.texto,
                                        )
                                        if (guia != null) {
                                            ArcadeEtiquetaPixel(
                                                texto = guia.first,
                                                colorFondo = guia.second,
                                                colorTexto = tema.arcadeTextoContraste(guia.second),
                                                paso = 2.5.dp,
                                            )
                                        }
                                    }
                                    if (ronda.intentos.isNotEmpty()) {
                                        val mejorInt = ronda.intentos.minByOrNull { it.segundosValidos ?: Double.POSITIVE_INFINITY }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            ronda.intentos.forEach { intento ->
                                                val esMejorInt = intento.id == mejorInt?.id
                                                val colBorde = when {
                                                    intento.penalizacion == PenalizacionTiempo.DNF -> tema.arcadeRojo
                                                    esMejorInt -> tema.arcadeVerde
                                                    intento.penalizacion == PenalizacionTiempo.MAS_DOS -> tema.colorMasDos
                                                    else -> tema.linea
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .marcoPixelArcade(
                                                            fondo = when {
                                                                intento.penalizacion == PenalizacionTiempo.DNF -> tema.arcadeRojoFondo
                                                                esMejorInt -> tema.arcadeVerdeFondo
                                                                else -> tema.superficie
                                                            },
                                                            borde = colBorde,
                                                            sombra = tema.arcadeSombra,
                                                            paso = 3.dp,
                                                            dobleLinea = false,
                                                            offsetSombraX = 1.5.dp,
                                                            offsetSombraY = 2.dp,
                                                        )
                                                        .padding(vertical = 6.dp),
                                                    contentAlignment = Alignment.Center,
                                                ) {
                                                    Text(
                                                        text = tiempoCompactoCronometro(textoIntentoCompetencia(intento)),
                                                        fontFamily = LocalMonoFont.current,
                                                        fontSize = 12.5.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = colBorde,
                                                        maxLines = 1,
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    val scrambleText = activa.scramblePendiente
                                    if (scrambleText != null) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .marcoPixelArcade(
                                                    fondo = tema.arcadeSuperficieProfunda,
                                                    borde = tema.linea,
                                                    sombra = tema.arcadeSombra,
                                                    paso = 5.5.dp,
                                                    dobleLinea = true,
                                                )
                                                .padding(horizontal = 14.dp, vertical = 12.dp),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                text = colorearScrambleArcade(scrambleText, tema),
                                                style = ajustes.fuenteScramble.textStyle(
                                                    sizeSp = ajustes.tamanoScramble.tamanoFuenteAjustado(activa.configuracion.categoria),
                                                    weightOverride = FontWeight.Bold,
                                                    monoFontOverride = LocalMonoFont.current,
                                                ),
                                                textAlign = TextAlign.Center,
                                            )
                                        }
                                    } else if (state.generandoScramble) {
                                        Text(
                                            text = textoApp(R.string.competir_e8da3fc81b, "Preparando mezcla…"),
                                            fontFamily = LocalMonoFont.current,
                                            color = tema.textoSecundario,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.fillMaxWidth(),
                                        )
                                    }
                                }
                            } else if (tema.esDiario && ronda != null) {
                                DiarioTopMasthead(
                                    titulo = nombreRonda(activa.configuracion.nombresRondas[ronda.indice]),
                                    subtitulo = "${activa.configuracion.categoria} · ${activa.configuracion.formato.titulo}",
                                    trailing = {
                                        DiarioEtiquetaImpresa(
                                            texto = "${minOf(ronda.intentos.size + 1, activa.configuracion.formato.cantidadIntentos)}/${activa.configuracion.formato.cantidadIntentos}",
                                            colorFondo = tema.diarioOcre,
                                            colorTexto = tema.diarioTextoSobreOcre,
                                        )
                                        DiarioSelloPrensa(
                                            icon = AppIcons.ClockHistory,
                                            contentDescription = textoApp(R.string.competir_eb6710d16f, "Historial"),
                                            tint = tema.diarioOcre,
                                            fillColor = tema.diarioOcreFondo,
                                            onClick = { historial = true },
                                        )
                                        DiarioSelloPrensa(
                                            icon = AppIcons.CubeDiagram,
                                            contentDescription = textoApp(R.string.competir_b8f93678f5, "Ver mezcla y diagrama"),
                                            tint = tema.diarioCobalto,
                                            fillColor = tema.diarioCobaltoFondo,
                                            onClick = { mostrarDiagrama = true },
                                            enabled = activa.scramblePendiente != null,
                                        )
                                        DiarioSelloPrensa(
                                            icon = AppIcons.Close,
                                            contentDescription = textoApp(R.string.competir_1127863ae4, "Pausar"),
                                            tint = tema.diarioBermellon,
                                            fillColor = tema.superficie,
                                            onClick = ::salir,
                                        )
                                    },
                                )
                                val guia = when (val meta = activa.metaUltimoIntento) {
                                    MetaUltimoIntento.Asegurada -> textoApp(R.string.competir_241859fb5f, "Meta asegurada") to tema.diarioEsmeralda
                                    MetaUltimoIntento.Inalcanzable -> textoApp(R.string.competir_d3855a634d, "Meta inalcanzable") to tema.diarioBermellon
                                    is MetaUltimoIntento.Marca -> textoApp(R.string.competir_necesitas, "Necesitas %1\$s o menos", tiempoCompactoCronometro(textoMarcaCompetencia(meta.centesimas))) to tema.diarioCobalto
                                    null -> null
                                }
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 6.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .recortePrensaDiario(tema, radio = 6.dp, dobleFilete = false, sombraOffset = 2.5.dp)
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                textoApp(R.string.competir_b6755d218d, "Meta").uppercase(),
                                                fontFamily = LocalMonoFont.current,
                                                fontSize = 10.5.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = tema.textoSecundario,
                                            )
                                            Text(
                                                tiempoCompactoCronometro(textoMarcaCompetencia(activa.configuracion.metas[ronda.indice])),
                                                fontFamily = FontFamily.Serif,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Black,
                                                color = tema.diarioOcre,
                                            )
                                        }
                                        if (guia != null) {
                                            DiarioEtiquetaImpresa(
                                                texto = guia.first,
                                                colorFondo = guia.second,
                                                colorTexto = if (guia.second == tema.diarioOcre) tema.diarioTextoSobreOcre else tema.diarioTextoSobreTinta,
                                            )
                                        }
                                    }
                                    if (ronda.intentos.isNotEmpty()) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            ronda.intentos.forEachIndexed { idx, intento ->
                                                val fg = when (intento.penalizacion) {
                                                    PenalizacionTiempo.DNF -> tema.diarioBermellon
                                                    PenalizacionTiempo.MAS_DOS -> tema.diarioOcre
                                                    PenalizacionTiempo.NINGUNA -> tema.texto
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(5.dp))
                                                        .background(tema.superficie)
                                                        .border(1.dp, tema.linea.copy(alpha = 0.45f), RoundedCornerShape(5.dp))
                                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                                ) {
                                                    Text(
                                                        text = "${idx + 1}: ${tiempoCompactoCronometro(intento.texto(largo = false))}",
                                                        fontFamily = FontFamily.Serif,
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = fg,
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    if (ajustes.mostrarScramble && (activa.scramblePendiente != null || state.generandoScramble)) {
                                        val scrambleText = activa.scramblePendiente
                                        val bordeScramble = tema.linea.copy(alpha = if (tema.esOscuro) 0.72f else 0.58f)
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .bordeRasgadoInferior(fondo = tema.superficie, borde = bordeScramble),
                                        ) {
                                            Box(Modifier.fillMaxWidth().height(1.2.dp).background(bordeScramble))
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .marcasCortePrensa(tema.diarioReglaSuave)
                                                    .padding(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 16.dp),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                if (scrambleText != null) {
                                                    Text(
                                                        text = colorearScrambleDiario(scrambleText, tema),
                                                        style = ajustes.fuenteScramble.textStyle(
                                                            sizeSp = ajustes.tamanoScramble.tamanoFuenteAjustado(activa.configuracion.categoria),
                                                            weightOverride = FontWeight.Bold,
                                                            monoFontOverride = LocalMonoFont.current,
                                                        ),
                                                        textAlign = TextAlign.Center,
                                                    )
                                                } else {
                                                    Text(textoApp(R.string.competir_e8da3fc81b, "Preparando mezcla…"), fontFamily = FontFamily.Serif, color = tema.textoSecundario, textAlign = TextAlign.Center)
                                                }
                                            }
                                        }
                                    } else if (state.generandoScramble) {
                                        Text(textoApp(R.string.competir_e8da3fc81b, "Preparando mezcla…"), Modifier.fillMaxWidth().padding(top = 6.dp), fontFamily = FontFamily.Serif, color = tema.textoSecundario, textAlign = TextAlign.Center)
                                    }
                                }
                            } else {
                                Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    BotonCompetencia(AppIcons.Close, textoApp(R.string.competir_1127863ae4, "Pausar"), tema.retroAmarillo, onClick = ::salir)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        BotonCompetencia(AppIcons.ClockHistory, textoApp(R.string.competir_eb6710d16f, "Historial"), tema.retroLila) { historial = true }
                                        BotonCompetencia(AppIcons.CubeDiagram, textoApp(R.string.competir_b8f93678f5, "Ver mezcla y diagrama"), tema.retroAmarillo, enabled = activa.scramblePendiente != null) { mostrarDiagrama = true }
                                    }
                                }
                                if (ronda != null) {
                                    val forma = RoundedCornerShape(if (tema.esRetro) 10.dp else 12.dp)
                                    Row(
                                        Modifier.fillMaxWidth().background(tema.superficie.copy(alpha = .92f), forma)
                                            .then(when {
                                                tema.esPlumon -> Modifier.marcoPlumon(tema.texto, 3.dp, 12.dp)
                                                tema.esRetro -> Modifier.border(1.5.dp, tema.bordeBrutal, forma)
                                                tema.esHorizonte -> Modifier.border(1.dp, tema.linea, forma)
                                                else -> Modifier
                                            })
                                            .padding(horizontal = 12.dp, vertical = 9.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Column(Modifier.weight(1f)) {
                                            Text(nombreRonda(activa.configuracion.nombresRondas[ronda.indice]), color = tema.texto, fontSize = 20.sp, fontFamily = tema.familiaTitulos, fontWeight = FontWeight.Bold, maxLines = 1)
                                            Text("${activa.configuracion.categoria}  ·  ${activa.configuracion.formato.titulo}", color = tema.texto, fontSize = 14.sp)
                                            Text(textoApp(R.string.competir_intento_num, "Intento %1\$d/%2\$d", minOf(ronda.intentos.size + 1, activa.configuracion.formato.cantidadIntentos), activa.configuracion.formato.cantidadIntentos), color = tema.texto, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(textoApp(R.string.competir_b6755d218d, "Meta"), color = tema.textoSecundario, fontSize = 12.sp)
                                            Text(tiempoCompactoCronometro(textoMarcaCompetencia(activa.configuracion.metas[ronda.indice])), color = tema.texto, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                    val guia = when (val meta = activa.metaUltimoIntento) {
                                        MetaUltimoIntento.Asegurada -> textoApp(R.string.competir_241859fb5f, "Meta asegurada")
                                        MetaUltimoIntento.Inalcanzable -> textoApp(R.string.competir_d3855a634d, "Meta inalcanzable")
                                        is MetaUltimoIntento.Marca -> textoApp(R.string.competir_necesitas, "Necesitas %1\$s o menos", tiempoCompactoCronometro(textoMarcaCompetencia(meta.centesimas)))
                                        null -> null
                                    }
                                    if (guia != null) Text(guia, Modifier.fillMaxWidth().padding(top = 4.dp), color = tema.texto, textAlign = TextAlign.Center)
                                    if (!ilustrado && ronda.intentos.isNotEmpty()) {
                                        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            ronda.intentos.forEach { intento ->
                                                Text(tiempoCompactoCronometro(intento.texto(largo = false)), Modifier.background(tema.superficie, RoundedCornerShape(8.dp)).padding(horizontal = 8.dp, vertical = 4.dp), color = tema.texto, fontSize = 12.sp)
                                            }
                                        }
                                    }
                                }
                                if (ajustes.mostrarScramble && (activa.scramblePendiente != null || state.generandoScramble)) {
                                    Text(activa.scramblePendiente ?: textoApp(R.string.competir_e8da3fc81b, "Preparando mezcla…"), Modifier.fillMaxWidth().padding(top = 6.dp), style = ajustes.fuenteScramble.textStyle(sizeSp = ajustes.tamanoScramble.tamanoFuenteAjustado(activa.configuracion.categoria), monoFontOverride = LocalMonoFont.current), color = tema.texto, textAlign = TextAlign.Center)
                                } else if (state.generandoScramble) {
                                    Text(textoApp(R.string.competir_e8da3fc81b, "Preparando mezcla…"), Modifier.fillMaxWidth().padding(top = 6.dp), color = tema.textoSecundario, textAlign = TextAlign.Center)
                                }
                            }
                            if (state.scrambleError) TextButton(onClick = vm::reintentarScramble) { Text(textoApp(R.string.competir_80ecc56225, "Reintentar mezcla"), color = tema.texto) }
                            if (state.intentoPendiente != null) TextButton(onClick = vm::reintentarGuardado) { Text(textoApp(R.string.competir_b276d4565d, "Reintentar guardado"), color = tema.texto) }
                        }
                        val espacioCronometro = if (puedeDesplazar) {
                            Modifier.height(if (state.timerState.enCurso) altoDisponible else 280.dp)
                        } else Modifier.weight(1f)
                        Box(espacioCronometro.fillMaxWidth().then(if (state.timerState.enCurso) Modifier else Modifier.padding(top = 12.dp, bottom = 16.dp))) {
                            if (tema.esRetro && !state.timerState.enCurso) {
                                BrutalBox(Modifier.fillMaxSize().padding(end = 3.dp, bottom = 4.dp), radius = 20.dp, borderWidth = 1.8.dp, shadowX = 3.dp, shadowY = 4.dp) {}
                            }
                            TimerArea(
                                timerState = state.timerState, inspeccion15s = true,
                                precision = ajustes.precision,
                                vibracion = ajustes.vibracion,
                                gestosHabilitados = listo || state.timerState.enCurso,
                                ocultarTiempoCorriendo = ajustes.ocultarTiempoCorriendo,
                                mantenerParaIniciar = ajustes.mantenerParaIniciar,
                                tiempoEspera = AjustesConfig.esperaValida(ajustes.tiempoEspera),

                                tamanoTimer = AjustesConfig.tamanoTimerValido(ajustes.tamanoTimer),
                                fuenteTimer = ajustes.fuenteTimer, resultadoEnReposo = state.resultadoCronometro,
                                onIniciarInspeccion = vm::iniciarInspeccion, onIniciar = vm::iniciarCronometro,
                                onDetener = vm::detenerYRegistrarTiempo,
                                marcaInspeccionExterna = state.marcaInspeccion,
                                marcaResolucionExterna = state.marcaResolucion,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                        if (ilustrado && !state.timerState.enCurso && ronda != null && ronda.intentos.isNotEmpty()) {
                            IntentosCompetencia(ronda.intentos)
                        }
                    }
                }
            }
        }
    }
    if (mostrarDiagrama && activa != null) AlertDialog(
        onDismissRequest = { mostrarDiagrama = false },
        shape = RoundedCornerShape(if (tema.esTerminal || tema.esArcade) 0.dp else if (tema.esPlano) 6.dp else if (tema.esDiario) 12.dp else if (tema.esTicket) 14.dp else 28.dp),
        containerColor = tema.superficie,
        title = {
            Text(
                if (tema.esArcade || tema.esTicket || tema.esPlano) textoApp(R.string.competir_mezcla_categoria, "Mezcla · %1\$s", activa.configuracion.categoria).uppercase() else textoApp(R.string.competir_mezcla_categoria, "Mezcla · %1\$s", activa.configuracion.categoria),
                fontFamily = when {
                    tema.esArcade -> FuenteArcade
                    tema.esTicket -> FuenteTicket
                    tema.esPlano -> FuentePlano
                    else -> FontFamily.Default
                },
                fontWeight = FontWeight.Bold,
            )
        },
        text = { Column { Text(activa.scramblePendiente ?: ""); ScrambleDiagramaCanvas(scramble = activa.scramblePendiente ?: "", categoria = activa.configuracion.categoria, modifier = Modifier.fillMaxWidth().height(210.dp)) } },
        confirmButton = {
            TextButton(onClick = { mostrarDiagrama = false }) {
                Text(
                    if (tema.esArcade || tema.esTicket || tema.esPlano) textoApp(R.string.competir_92eb39a140, "Cerrar").uppercase() else textoApp(R.string.competir_92eb39a140, "Cerrar"),
                    color = if (tema.esPlano) tema.planoCian else tema.acento,
                    fontFamily = when {
                        tema.esArcade -> FuenteArcade
                        tema.esTicket -> FuenteTicket
                        tema.esPlano -> FuentePlano
                        else -> FontFamily.Default
                    },
                )
            }
        },
    )
    if (!historial && activa != null && activa.listaParaConfirmar) {
        DialogoRondaCompetencia(competencia = activa, onPenalizar = vm::penalizar, onConfirmar = vm::confirmarRonda, onPausar = onCerrar)
    }
    if (!historial && state.resumen != null) {
        DialogoResumenCompetencia(competencia = state.resumen!!, onCerrar = vm::cerrarResumen, onRepetir = { val config = state.resumen!!.configuracion; vm.cerrarResumen(); vm.iniciar(config) })
    }
    if (state.aviso != null) AlertDialog(
        onDismissRequest = vm::limpiarAviso,
        shape = RoundedCornerShape(if (tema.esTerminal || tema.esArcade) 0.dp else if (tema.esPlano) 6.dp else if (tema.esDiario) 12.dp else if (tema.esTicket) 14.dp else 28.dp),
        containerColor = tema.superficie,
        title = {
            Text(
                if (tema.esArcade || tema.esTicket || tema.esPlano) textoApp(R.string.competir_81673611fc, "Competencia").uppercase() else textoApp(R.string.competir_81673611fc, "Competencia"),
                fontFamily = when {
                    tema.esArcade -> FuenteArcade
                    tema.esTicket -> FuenteTicket
                    tema.esPlano -> FuentePlano
                    else -> FontFamily.Default
                },
                fontWeight = FontWeight.Bold,
            )
        },
        text = { Text(state.aviso ?: "") },
        confirmButton = {
            TextButton(onClick = vm::limpiarAviso) {
                Text(
                    if (tema.esArcade || tema.esTicket || tema.esPlano) textoApp(R.string.competir_aceptar, "Aceptar").uppercase() else textoApp(R.string.competir_aceptar, "Aceptar"),
                    color = if (tema.esPlano) tema.planoCian else tema.acento,
                    fontFamily = when {
                        tema.esArcade -> FuenteArcade
                        tema.esTicket -> FuenteTicket
                        tema.esPlano -> FuentePlano
                        else -> FontFamily.Default
                    },
                )
            }
        },
    )
}

@Composable
private fun IntentosCompetencia(intentos: List<Tiempo>) {
    val tema = LocalTemaApp.current
    val mejor = intentos.minByOrNull { it.segundosValidos ?: Double.POSITIVE_INFINITY }
    val forma = RoundedCornerShape(12.dp)
    Row(
        Modifier.fillMaxWidth().padding(bottom = 10.dp)
            .background(tema.superficie.copy(alpha = .9f), forma)
            .then(if (tema.esPlumon) Modifier.marcoPlumon(tema.texto, 3.dp, 12.dp) else Modifier.border(1.dp, tema.linea, forma))
            .horizontalScroll(rememberScrollState()).padding(vertical = 7.dp, horizontal = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        intentos.forEachIndexed { indice, intento ->
            Column(Modifier.widthIn(min = 60.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("${indice + 1}", color = tema.textoSecundario, fontSize = 11.sp, lineHeight = 13.sp)
                Text(
                    tiempoCompactoCronometro(intento.texto(largo = false)), fontFamily = tema.familiaTitulos,
                    fontSize = 17.sp, lineHeight = 21.sp, fontWeight = FontWeight.Bold,
                    color = when {
                        intento.penalizacion == PenalizacionTiempo.DNF -> tema.colorPeligro
                        intento.penalizacion == PenalizacionTiempo.MAS_DOS -> tema.colorMasDos
                        intento.id == mejor?.id -> tema.colorMejor
                        else -> tema.texto
                    },
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
            }
        }
    }
}

@Composable
private fun BotonCompetencia(icono: ImageVector, descripcion: String, colorRetro: androidx.compose.ui.graphics.Color, enabled: Boolean = true, onClick: () -> Unit) {
    val tema = LocalTemaApp.current
    if (tema.esRetro) {
        BrutalIconButton(icon = icono, contentDescription = descripcion, onClick = onClick, containerColor = colorRetro, tint = tema.retroTintaOscura, enabled = enabled, size = 42.dp)
    } else {
        BotonIconoCompetencia(icono, descripcion, enabled = enabled, onClick = onClick)
    }
}

@Composable
private fun BotonIconoCompetencia(icono: ImageVector, descripcion: String, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    val tema = LocalTemaApp.current
    val forma = RoundedCornerShape(if (tema.esPlumon || tema.esHorizonte) 12.dp else 50.dp)
    val color = if (tema.esPlumon && icono != AppIcons.Close) tema.acento
    else if (tema.esPlumon) tema.texto else tema.acento
    IconButton(
        onClick = onClick, enabled = enabled,
        modifier = modifier.size(44.dp * tema.escalaBotonSuperior).background(tema.superficie.copy(alpha = .88f), forma)
            .then(if (tema.esPlumon) Modifier.marcoPlumon(color, 2.8.dp, 12.dp) else Modifier.border(.8.dp, tema.linea, forma)),
    ) {
        Icon(icono, descripcion, tint = if (enabled) color else tema.textoTerciario, modifier = Modifier.size(21.dp * tema.escalaBotonSuperior))
    }
}
