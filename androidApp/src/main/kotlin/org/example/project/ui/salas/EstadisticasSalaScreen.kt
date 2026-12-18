package org.example.project.ui.salas

import org.example.project.R
import org.example.project.platform.textoApp
import org.example.project.ui.horizonte.fondoHorizonte
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.domain.formatoTiempo
import org.example.project.domain.formatoPromedio
import org.example.project.salas.DetalleJugadorSala
import org.example.project.theme.FuenteArcade
import org.example.project.theme.FuenteMonoCuvo
import org.example.project.theme.FuentePlano
import org.example.project.theme.FuenteTicket
import org.example.project.ui.ticket.TicketBotonIcono
import org.example.project.ui.ticket.TicketTopHeader
import org.example.project.ui.ticket.fondoTicket
import org.example.project.ui.ticket.tarjetaBoletoCine
import org.example.project.ui.ticket.ticketBorde
import org.example.project.ui.ticket.ticketCoral
import org.example.project.ui.ticket.ticketIndigo
import org.example.project.ui.ticket.ticketIndigoFondo
import org.example.project.ui.ticket.ticketOro
import org.example.project.ui.ticket.ticketSombra
import org.example.project.ui.ticket.ticketTalon
import org.example.project.ui.ticket.ticketTextoContraste
import org.example.project.ui.arcade.ArcadeBotonPixelCircular
import org.example.project.ui.arcade.ArcadeTopHeader
import org.example.project.ui.arcade.arcadeAmarillo
import org.example.project.ui.arcade.arcadeCian
import org.example.project.ui.arcade.arcadeCianFondo
import org.example.project.ui.arcade.arcadeRojo
import org.example.project.ui.arcade.arcadeSombra
import org.example.project.ui.arcade.arcadeSuperficieProfunda
import org.example.project.ui.arcade.arcadeTextoContraste
import org.example.project.ui.arcade.fondoArcade
import org.example.project.ui.arcade.placaPixelArcade
import org.example.project.salas.JugadorRondaSala
import org.example.project.salas.SalasUiState
import org.example.project.salas.ConexionSala
import org.example.project.salas.firmaRecientesSala
import org.example.project.salas.jugadoresPorMedia
import org.example.project.salas.jugadoresPorPuntos
import org.example.project.salas.calcularPromediosSala
import org.example.project.theme.LocalModoRetro
import org.example.project.theme.LocalTemaApp
import org.example.project.ui.components.escalaBotonSuperior
import org.example.project.ui.components.AdaptiveCard
import org.example.project.ui.components.AdaptiveIconButton
import org.example.project.ui.icons.AppIcons
import org.example.project.ui.terminal.TerminalToolbarButton
import org.example.project.ui.terminal.TerminalTopTabBar
import org.example.project.ui.terminal.terminalOro
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.text.font.FontFamily
import org.example.project.ui.diario.DiarioSelloPrensa
import org.example.project.ui.diario.DiarioTopMasthead
import org.example.project.ui.plano.CotaSeccionPlano
import org.example.project.ui.plano.PlanoBotonHerramienta
import org.example.project.ui.plano.PlanoTopHeader
import org.example.project.ui.plano.fondoPlano
import org.example.project.ui.plano.placaChaflanPlano
import org.example.project.ui.plano.planoAmarillo
import org.example.project.ui.plano.planoBorde
import org.example.project.ui.plano.planoCapaFondo
import org.example.project.ui.plano.planoCian
import org.example.project.ui.plano.planoCoral
import org.example.project.ui.plano.planoTextoContraste
import org.example.project.ui.diario.diarioBermellon
import org.example.project.ui.diario.diarioCobaltoFondo
import org.example.project.ui.diario.diarioOcre
import org.example.project.ui.diario.diarioTextoSobreOcre
import org.example.project.ui.diario.diarioTextoSobreTinta
import org.example.project.ui.diario.fondoPapelDiario

@Composable
internal fun EstadisticasSalaScreen(
    state: SalasUiState,
    onAbrirDetalle: (String) -> Unit,
    onCerrarDetalle: () -> Unit,
    onReintentarHistorial: () -> Unit,
    onVolver: () -> Unit,
    onCargarRecientes: (String) -> Unit,
    onDetenerCargaRecientes: () -> Unit,
) {
    val tema = LocalTemaApp.current
    val detalle = state.detalle
    var porPuntos by rememberSaveable { mutableStateOf(true) }
    val listaEstado = rememberLazyListState()
    val jugadores = state.ronda?.let {
        if (porPuntos) it.jugadoresPorPuntos(incluirNoConvocados = true)
        else it.jugadoresPorMedia(incluirNoConvocados = true)
    }.orEmpty()

    DisposableEffect(Unit) {
        onDispose { onDetenerCargaRecientes() }
    }

    Column(
        Modifier
            .fillMaxSize()
            .then(
                when {
                    tema.esDiario -> Modifier.fondoPapelDiario(tema)
                    tema.esTicket -> Modifier.fondoTicket(tema)
                    tema.esPlano -> Modifier.fondoPlano(tema)
                    tema.esArcade -> Modifier.fondoArcade(tema)
                    else -> Modifier.fondoHorizonte(tema)
                },
            )
            .then(if (tema.esTerminal || tema.esTicket || tema.esArcade || tema.esPlano) Modifier else Modifier.statusBarsPadding())
            .navigationBarsPadding(),
    ) {
        if (tema.esTerminal) {
            TerminalTopTabBar(
                titulo = if (detalle != null) textoApp(R.string.competir_0a1cad2b10, "Jugador") else textoApp(R.string.competir_f66aff29ba, "Estadísticas"),
                leading = if (detalle != null) {
                    {
                        TerminalToolbarButton(
                            icon = AppIcons.Back,
                            contentDescription = textoApp(R.string.competir_6373cc49ca, "Volver a estadísticas"),
                            onClick = onCerrarDetalle,
                            tint = tema.acento,
                        )
                    }
                } else null,
                trailing = if (detalle == null) {
                    {
                        TerminalToolbarButton(
                            icon = AppIcons.Close,
                            contentDescription = textoApp(R.string.competir_452813eac0, "Volver al cronómetro"),
                            onClick = onVolver,
                            tint = tema.texto,
                        )
                    }
                } else null,
            )
        } else if (tema.esTicket) {
            TicketTopHeader(
                titulo = if (detalle != null) textoApp(R.string.competir_0a1cad2b10, "Jugador") else textoApp(R.string.competir_f66aff29ba, "Estadísticas"),
                leading = if (detalle != null) {
                    {
                        TicketBotonIcono(
                            icon = AppIcons.Back,
                            contentDescription = textoApp(R.string.competir_6373cc49ca, "Volver a estadísticas"),
                            containerColor = tema.ticketIndigo,
                            tint = tema.ticketTextoContraste(tema.ticketIndigo),
                            onClick = onCerrarDetalle,
                        )
                    }
                } else null,
                trailing = if (detalle == null) {
                    {
                        TicketBotonIcono(
                            icon = AppIcons.Close,
                            contentDescription = textoApp(R.string.competir_452813eac0, "Volver al cronómetro"),
                            containerColor = tema.ticketCoral,
                            tint = tema.ticketTextoContraste(tema.ticketCoral),
                            onClick = onVolver,
                        )
                    }
                } else null,
            )
        } else if (tema.esPlano) {
            PlanoTopHeader(
                titulo = if (detalle != null) textoApp(R.string.competir_0a1cad2b10, "Jugador") else textoApp(R.string.competir_f66aff29ba, "Estadísticas"),
                leading = if (detalle != null) {
                    {
                        PlanoBotonHerramienta(
                            icon = AppIcons.Back,
                            contentDescription = textoApp(R.string.competir_6373cc49ca, "Volver a estadísticas"),
                            colorAcento = tema.planoCian,
                            enabled = true,
                            onClick = onCerrarDetalle,
                        )
                    }
                } else null,
                trailing = if (detalle == null) {
                    {
                        PlanoBotonHerramienta(
                            icon = AppIcons.Close,
                            contentDescription = textoApp(R.string.competir_452813eac0, "Volver al cronómetro"),
                            colorAcento = tema.planoCoral,
                            enabled = true,
                            onClick = onVolver,
                        )
                    }
                } else null,
            )
        } else if (tema.esArcade) {
            ArcadeTopHeader(
                titulo = if (detalle != null) textoApp(R.string.competir_0a1cad2b10, "Jugador") else textoApp(R.string.competir_f66aff29ba, "Estadísticas"),
                leading = if (detalle != null) {
                    {
                        ArcadeBotonPixelCircular(
                            icon = AppIcons.Back,
                            contentDescription = textoApp(R.string.competir_6373cc49ca, "Volver a estadísticas"),
                            colorBoton = tema.arcadeCian,
                            colorIcono = tema.arcadeTextoContraste(tema.arcadeCian),
                            onClick = onCerrarDetalle,
                        )
                    }
                } else null,
                trailing = if (detalle == null) {
                    {
                        ArcadeBotonPixelCircular(
                            icon = AppIcons.Close,
                            contentDescription = textoApp(R.string.competir_452813eac0, "Volver al cronómetro"),
                            colorBoton = tema.arcadeRojo,
                            colorIcono = tema.arcadeTextoContraste(tema.arcadeRojo),
                            onClick = onVolver,
                        )
                    }
                } else null,
            )
        } else if (tema.esDiario) {
            DiarioTopMasthead(
                titulo = if (detalle != null) textoApp(R.string.competir_0a1cad2b10, "Jugador") else textoApp(R.string.competir_f66aff29ba, "Estadísticas"),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                leading = if (detalle != null) {
                    {
                        DiarioSelloPrensa(
                            icon = AppIcons.Back,
                            contentDescription = textoApp(R.string.competir_6373cc49ca, "Volver a estadísticas"),
                            tint = tema.texto,
                            fillColor = tema.superficie,
                            onClick = onCerrarDetalle,
                        )
                    }
                } else null,
                trailing = if (detalle == null) {
                    {
                        DiarioSelloPrensa(
                            icon = AppIcons.Close,
                            contentDescription = textoApp(R.string.competir_452813eac0, "Volver al cronómetro"),
                            tint = tema.texto,
                            fillColor = tema.superficie,
                            onClick = onVolver,
                        )
                    }
                } else null,
            )
        } else {
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                if (detalle != null) {
                    AdaptiveIconButton(AppIcons.Back, textoApp(R.string.competir_6373cc49ca, "Volver a estadísticas"), onCerrarDetalle, retroContainerColor = tema.retroAmarillo, escala = tema.escalaBotonSuperior)
                    Text(textoApp(R.string.competir_0a1cad2b10, "Jugador"), color = tema.texto, fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f).padding(start = 12.dp))
                } else {
                    Text(textoApp(R.string.competir_f66aff29ba, "Estadísticas"), color = tema.texto, fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    AdaptiveIconButton(AppIcons.Close, textoApp(R.string.competir_452813eac0, "Volver al cronómetro"), onVolver, retroContainerColor = tema.retroAmarillo, escala = tema.escalaBotonSuperior)
                }
            }
        }
        if (detalle == null) {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                state = listaEstado,
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            textoApp(R.string.competir_a8e917a841, "Clasificación"),
                            color = tema.texto,
                            fontSize = if (tema.esTicket || tema.esPlano) 22.sp else 20.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = if (tema.esDiario) FontFamily.Serif else if (tema.esArcade) FuenteArcade else if (tema.esTicket) FuenteTicket else if (tema.esPlano) FuentePlano else null,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedButton(
                            onClick = { porPuntos = !porPuntos },
                            shape = RoundedCornerShape(if (tema.esTerminal || tema.esArcade) 0.dp else if (tema.esPlano) 6.dp else if (tema.esDiario) 6.dp else if (tema.esTicket) 10.dp else 20.dp),
                            border = if (tema.esDiario || tema.esTicket || tema.esArcade || tema.esPlano) BorderStroke(1.5.dp, if (tema.esTicket) tema.ticketBorde else if (tema.esPlano) tema.planoBorde else tema.linea) else null,
                        ) { Text(if (porPuntos) textoApp(R.string.competir_c62c8763f9, "Orden: Puntos") else textoApp(R.string.competir_1379112676, "Orden: Media")) }
                    }
                }
                if (jugadores.isEmpty()) item { Text(textoApp(R.string.competir_9931b98320, "Aún no hay jugadores en esta ronda."), color = tema.textoSecundario) }
                itemsIndexed(jugadores, key = { _, jugador -> jugador.id }) { indice, jugador ->
                    val ronda = state.ronda ?: return@itemsIndexed
                    val firma = firmaRecientesSala(ronda, jugador)
                    LaunchedEffect(firma, state.conexion) {
                        if (state.conexion == ConexionSala.CONECTADA) onCargarRecientes(jugador.id)
                    }
                    val recuperados = state.recientesRecuperados[jugador.id]?.takeIf { it.firma == firma }?.resultados
                    TarjetaJugadorSala(jugador, state.nombreVisible(jugador.nombre, jugador.id),
                        indice + 1, state.jugadorLocalId == jugador.id, firma.categoria,
                        estadoJugador = state.estadoClasificacion(jugador.id), recuperados, onClick = { onAbrirDetalle(jugador.id) })
                }
            }
        } else {
            DetalleSala(
                detalle,
                nombreVisible = state.nombreVisible(detalle.jugador.nombre, detalle.jugador.id),
                estadoJugador = state.estadoClasificacion(detalle.jugador.id),
                puedeReintentar = state.conexion == ConexionSala.CONECTADA &&
                    state.ronda?.clasificacion?.any { it.id == detalle.jugador.id } == true,
                onReintentar = onReintentarHistorial,
            )
        }
    }
}

private fun SalasUiState.estadoClasificacion(id: String): String? {
    val actual = ronda ?: return null
    if (id in presencia) return textoApp(R.string.competir_c12b463d7e, "Desconectado")
    if (actual.jugadores.none { it.id == id }) {
        return if (participantes.any { it.id == id }) textoApp(R.string.salas_espectador, "Espectador")
        else textoApp(R.string.competir_c12b463d7e, "Desconectado")
    }
    return null
}

@Composable
private fun TarjetaJugadorSala(jugador: JugadorRondaSala, nombreVisible: String, puesto: Int, esLocal: Boolean, categoria: String,
    estadoJugador: String?, recuperados: List<org.example.project.salas.ResultadoRecienteSala>?, onClick: () -> Unit) {
    val tema = LocalTemaApp.current
    val retro = LocalModoRetro.current
    val recientes = (recuperados ?: jugador.recentResults).filter { (it.category ?: "3x3") == categoria }.take(5).reversed()
    val fichas = if (recientes.isNotEmpty()) {
        recientes.map { resultado ->
            (resultado.milliseconds?.let(::formatoSala) ?: "DNF") to (resultado.inspectionPlusTwo && resultado.milliseconds != null)
        }
    } else if (jugador.recentResults.isEmpty() && (jugador.lastIsDnf || jugador.lastMilliseconds != null)) {
        listOf((if (jugador.lastIsDnf) "DNF" else formatoSala(jugador.lastMilliseconds)) to false)
    } else emptyList()
    AdaptiveCard(radius = if (tema.esDiario) 8.dp else if (tema.esArcade) 0.dp else if (tema.esPlano) 6.dp else if (tema.esTicket) 12.dp else 16.dp, onClick = onClick) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                val fondoPuesto = when {
                    retro -> if (puesto == 1) tema.retroAmarillo else tema.retroMenta
                    tema.esTerminal -> tema.fondo
                    tema.esDiario -> if (puesto == 1) tema.diarioOcre else tema.superficie
                    tema.esTicket -> if (puesto == 1) tema.ticketOro else tema.ticketTalon
                    tema.esPlano -> if (puesto == 1) tema.planoAmarillo else tema.planoCapaFondo(tema.planoCian)
                    tema.esArcade -> if (puesto == 1) tema.arcadeAmarillo else tema.arcadeSuperficieProfunda
                    else -> tema.acento.copy(alpha = .12f)
                }
                val shapePuesto = RoundedCornerShape(if (tema.esTerminal || tema.esArcade) 0.dp else if (tema.esDiario || tema.esPlano) 6.dp else if (tema.esTicket) 8.dp else 10.dp)
                Box(
                    Modifier.padding(end = 12.dp).size(40.dp).background(fondoPuesto, shapePuesto)
                        .then(
                            when {
                                retro -> Modifier.border(1.5.dp, tema.bordeBrutal, RoundedCornerShape(10.dp))
                                tema.esTerminal -> Modifier.border(1.dp, if (puesto == 1) tema.terminalOro else tema.linea)
                                tema.esDiario -> Modifier.border(1.5.dp, tema.linea, shapePuesto)
                                tema.esTicket -> Modifier.border(1.25.dp, if (puesto == 1) tema.ticketOro else tema.ticketBorde, shapePuesto)
                                tema.esPlano -> Modifier.border(1.4.dp, if (puesto == 1) tema.planoAmarillo else tema.planoBorde, shapePuesto)
                                tema.esArcade -> Modifier.border(1.5.dp, if (puesto == 1) tema.arcadeSombra else tema.linea)
                                else -> Modifier
                            },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "$puesto",
                        color = when {
                            retro -> tema.textoSobre(fondoPuesto)
                            tema.esDiario -> if (puesto == 1) tema.diarioTextoSobreOcre else tema.texto
                            tema.esTicket -> if (puesto == 1) tema.ticketTextoContraste(tema.ticketOro) else tema.ticketIndigo
                            tema.esPlano -> if (puesto == 1) tema.planoTextoContraste(tema.planoAmarillo) else tema.planoCian
                            tema.esArcade -> if (puesto == 1) tema.arcadeTextoContraste(tema.arcadeAmarillo) else tema.arcadeCian
                            else -> tema.acento
                        },
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = if (tema.esDiario) FontFamily.Serif else if (tema.esArcade) FuenteArcade else if (tema.esTicket) FuenteTicket else if (tema.esPlano) FuentePlano else null,
                    )
                }
                Column(Modifier.weight(1f)) {
                    Text(
                        nombreVisible + if (esLocal) textoApp(R.string.competir_tu, " · Tú") else "",
                        color = tema.texto,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = if (tema.esDiario) FontFamily.Serif else if (tema.esArcade) FuenteArcade else if (tema.esTicket) FuenteTicket else if (tema.esPlano) FuentePlano else null,
                    )
                    Text(textoApp(R.string.competir_solves_puntos, "%1\$d solves · %2\$d puntos", jugador.solveCount, jugador.points), color = tema.textoSecundario, fontSize = 12.sp)
                    estadoJugador?.let { Text(it, color = tema.textoSecundario, fontSize = 12.sp) }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(textoApp(R.string.competir_3b563524fd, "Media"), color = tema.textoSecundario, fontSize = 12.sp)
                    Text(formatoSala(jugador.averageMilliseconds), color = if (retro) tema.texto else tema.acento, fontWeight = FontWeight.Bold)
                }
                Icon(AppIcons.ChevronRight, contentDescription = null, tint = tema.textoSecundario)
            }
            Text(textoApp(R.string.competir_c98ee4c436, "Últimos tiempos"), color = tema.textoSecundario, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            if (fichas.isEmpty()) Text("—", color = tema.textoSecundario)
            else Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                fichas.forEachIndexed { indice, (resultado, masDos) ->
                    val destacado = indice == fichas.lastIndex
                    val colorFondo = when {
                        retro -> if (destacado) tema.retroLima else tema.superficie
                        tema.esTerminal -> tema.fondo
                        tema.esDiario -> if (destacado) tema.diarioCobaltoFondo else tema.fondo
                        else -> tema.acento.copy(alpha = if (destacado) .17f else .06f)
                    }
                    val shapeFicha = RoundedCornerShape(if (tema.esTerminal) 0.dp else if (tema.esDiario) 6.dp else 8.dp)
                    Box(
                        modifier = Modifier.weight(1f)
                            .background(colorFondo, shapeFicha)
                            .then(
                                when {
                                    retro -> Modifier.border(1.dp, tema.bordeBrutal, RoundedCornerShape(8.dp))
                                    tema.esTerminal -> Modifier.border(1.dp, if (destacado) tema.acento else tema.linea)
                                    tema.esDiario -> Modifier.border(1.dp, tema.linea, shapeFicha)
                                    else -> Modifier
                                },
                            )
                            .padding(horizontal = 2.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        val color = if (retro && destacado) tema.textoSobre(tema.retroLima) else tema.texto
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(resultado, color = color, fontWeight = if (destacado) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 12.sp, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                            if (masDos) Text("+2", color = color, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetalleSala(detalle: DetalleJugadorSala, nombreVisible: String, estadoJugador: String?,
    puedeReintentar: Boolean, onReintentar: () -> Unit) {
    val tema = LocalTemaApp.current
    val retro = LocalModoRetro.current
    val jugador = detalle.jugador
    val promedios = androidx.compose.runtime.remember(detalle.resultados, detalle.categoria, detalle.completo) {
        calcularPromediosSala(detalle)
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            AdaptiveCard(radius = if (tema.esDiario) 8.dp else if (tema.esArcade) 0.dp else if (tema.esPlano) 6.dp else if (tema.esTicket) 12.dp else 16.dp) {
                Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    val fondoIcono = when {
                        retro -> tema.retroLila
                        tema.esTerminal -> tema.fondo
                        tema.esDiario -> tema.diarioBermellon
                        tema.esTicket -> tema.ticketIndigoFondo
                        tema.esPlano -> tema.planoCapaFondo(tema.planoCian)
                        tema.esArcade -> tema.arcadeCianFondo
                        else -> tema.acento.copy(alpha = .12f)
                    }
                    val shapeIcono = RoundedCornerShape(if (tema.esTerminal || tema.esArcade) 0.dp else if (tema.esDiario || tema.esPlano) 6.dp else if (tema.esTicket) 8.dp else 12.dp)
                    Box(Modifier.size(48.dp).background(fondoIcono, shapeIcono)
                        .then(
                            when {
                                retro -> Modifier.border(1.5.dp, tema.bordeBrutal, RoundedCornerShape(12.dp))
                                tema.esTerminal -> Modifier.border(1.dp, tema.acento)
                                tema.esDiario -> Modifier.border(1.5.dp, tema.linea, shapeIcono)
                                tema.esTicket -> Modifier.border(1.25.dp, tema.ticketIndigo, shapeIcono)
                                tema.esPlano -> Modifier.border(1.5.dp, tema.planoCian, shapeIcono)
                                tema.esArcade -> Modifier.border(1.5.dp, tema.arcadeCian)
                                else -> Modifier
                            },
                        ), contentAlignment = Alignment.Center) {
                        Icon(AppIcons.User, contentDescription = null, tint = if (tema.esDiario) tema.diarioTextoSobreTinta else if (tema.esTicket) tema.ticketIndigo else if (tema.esPlano) tema.planoCian else if (tema.esArcade) tema.arcadeCian else if (retro) tema.textoSobre(fondoIcono) else tema.acento)
                    }
                    Column {
                        Text(nombreVisible, color = tema.texto, fontSize = 22.sp, fontWeight = FontWeight.Bold, fontFamily = if (tema.esDiario) FontFamily.Serif else if (tema.esArcade) FuenteArcade else if (tema.esTicket) FuenteTicket else if (tema.esPlano) FuentePlano else null)
                        Text(textoApp(R.string.competir_solves_puntos, "%1\$d solves · %2\$d puntos", jugador.solveCount, jugador.points), color = tema.textoSecundario)
                        estadoJugador?.let { Text(it, color = tema.textoSecundario, fontSize = 12.sp) }
                    }
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DatoSala(textoApp(R.string.competir_3b563524fd, "Media"), formatoSala(jugador.averageMilliseconds), if (retro) tema.retroLima else tema.superficie)
                DatoSala(textoApp(R.string.competir_d802d7918b, "Mejor"), if (detalle.completo) formatoSala(detalle.mejorMilliseconds) else "—", if (retro) tema.retroMenta else tema.superficie)
                DatoSala(textoApp(R.string.competir_ea991de493, "Peor"), if (detalle.completo) formatoSala(detalle.peorMilliseconds) else "—", if (retro) tema.retroAmarillo else tema.superficie)
                DatoSala(textoApp(R.string.competir_476eed0034, "Último"), if (jugador.lastIsDnf) "DNF" else formatoSala(jugador.lastMilliseconds), if (retro) tema.retroLila else tema.superficie)
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DatoSala("Mo3", formatoPromedio(promedios.mo3), if (retro) tema.retroMenta else tema.superficie, Modifier.weight(1f))
                DatoSala("Ao5", formatoPromedio(promedios.ao5), if (retro) tema.retroLila else tema.superficie, Modifier.weight(1f))
            }
        }
        item {
            if (tema.esPlano) {
                CotaSeccionPlano(
                    titulo = textoApp(R.string.competir_eb6710d16f, "Historial"),
                    colorAcento = tema.planoCian,
                )
            } else {
                Text(textoApp(R.string.competir_eb6710d16f, "Historial"), color = tema.texto, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
        }
        if (detalle.cargando) item { CircularProgressIndicator() }
        detalle.aviso?.let { aviso ->
            item {
                Column {
                    Text(aviso, color = tema.colorPeligro)
                    if (puedeReintentar) TextButton(onClick = onReintentar) { Text(textoApp(R.string.competir_17965461c2, "Reintentar")) }
                }
            }
        }
        itemsIndexed(detalle.resultados, key = { _, resultado -> resultado.numeroRonda }) { _, resultado ->
            val total = resultado.milisegundos
            val base = total?.takeIf { resultado.penalizacionInspeccionMasDos && it >= 2_010 }?.minus(2_000L)
            AdaptiveCard(radius = if (tema.esDiario || tema.esPlano) 6.dp else 12.dp) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(textoApp(R.string.competir_solve_num, "Solve %1\$d", resultado.numeroRonda), color = tema.texto, fontWeight = FontWeight.SemiBold)
                        Text(resultado.categoria ?: "3x3", color = tema.textoSecundario, fontSize = 12.sp)
                        if (resultado.milisegundos == null) {
                            val motivo = when (resultado.motivoDnf) {
                                "inspection_timeout" -> textoApp(R.string.salas_dnf_inspeccion, "Se agotó la inspección")
                                "interrupted" -> textoApp(R.string.salas_intento_interrumpido, "Intento interrumpido")
                                "host_closed" -> textoApp(R.string.salas_dnf_cierre, "Ronda cerrada por el anfitrión")
                                else -> null
                            }
                            motivo?.let { Text(it, color = tema.textoSecundario, fontSize = 12.sp) }
                        } else if (base != null) {
                            Text("${formatoSala(base)} + 2", color = tema.textoSecundario, fontSize = 12.sp)
                        }
                    }
                    val valor = total?.let(::formatoSala) ?: "DNF"
                    Text(if (base != null) "$valor +2" else valor, color = tema.texto, fontWeight = FontWeight.Bold)
                }
            }
        }
        if (detalle.completo && detalle.resultados.isEmpty()) item { Text(textoApp(R.string.competir_4b0e59a243, "Aún no hay resultados."), color = tema.textoSecundario) }
    }
}

@Composable
private fun DatoSala(titulo: String, valor: String, fondo: androidx.compose.ui.graphics.Color, modifier: Modifier = Modifier) {
    val tema = LocalTemaApp.current
    val retro = LocalModoRetro.current
    val shapeDato = RoundedCornerShape(if (tema.esTerminal || tema.esArcade) 0.dp else if (tema.esDiario || tema.esPlano) 6.dp else if (tema.esTicket) 8.dp else 10.dp)
    Column(
        modifier
            .then(
                when {
                    tema.esTicket -> Modifier.tarjetaBoletoCine(tema.superficie, tema.ticketBorde, tema.ticketSombra, muesca = 3.dp)
                    tema.esPlano -> Modifier.placaChaflanPlano(tema.superficie, tema.planoBorde, chaflan = 6.dp, grosorBorde = 1.4.dp)
                    tema.esArcade -> Modifier.placaPixelArcade(tema.arcadeSuperficieProfunda, tema.linea, paso = 2.8.dp)
                    else -> Modifier
                        .background(fondo, shapeDato)
                        .border(
                            if (retro || tema.esDiario) 1.5.dp else 1.dp,
                            if (retro) tema.bordeBrutal else if (tema.esTerminal || tema.esDiario) tema.linea else tema.linea.copy(alpha = .25f),
                            shapeDato,
                        )
                },
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val colorTexto = if (retro) tema.textoSobre(fondo) else tema.texto
        Text(titulo, color = if (tema.esArcade || tema.esTicket || tema.esPlano) tema.textoSecundario else colorTexto, fontSize = 12.sp, textAlign = TextAlign.Center)
        Text(valor, color = if (tema.esArcade) tema.arcadeCian else if (tema.esTicket) tema.ticketIndigo else if (tema.esPlano) tema.planoCian else colorTexto, fontWeight = FontWeight.Bold, fontFamily = if (tema.esDiario) FontFamily.Serif else if (tema.esArcade) FuenteArcade else if (tema.esTicket) FuenteTicket else if (tema.esPlano) FuenteMonoCuvo else null)
    }
}

private fun formatoSala(valor: Long?): String = valor?.let { formatoTiempo(it / 1000.0).dropLast(1) } ?: "—"
