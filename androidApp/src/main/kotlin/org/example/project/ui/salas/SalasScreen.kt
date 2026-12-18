package org.example.project.ui.salas

import org.example.project.R
import org.example.project.platform.textoApp
import org.example.project.ui.horizonte.fondoHorizonte
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.model.PuzzleCatalog
import org.example.project.salas.ConexionSala
import org.example.project.salas.SalasUiState
import org.example.project.salas.codigoSalaValido
import org.example.project.theme.FuenteArcade
import org.example.project.theme.FuentePlano
import org.example.project.theme.FuenteTicket
import org.example.project.theme.LocalModoRetro
import org.example.project.theme.LocalTemaApp
import org.example.project.theme.familiaTitulos
import androidx.compose.ui.text.font.FontFamily
import org.example.project.ui.ticket.TicketBotonIcono
import org.example.project.ui.ticket.TicketTopHeader
import org.example.project.ui.ticket.fondoTicket
import org.example.project.ui.ticket.tarjetaBoletoCine
import org.example.project.ui.ticket.ticketBorde
import org.example.project.ui.ticket.ticketCoral
import org.example.project.ui.ticket.ticketIndigo
import org.example.project.ui.ticket.ticketIndigoFondo
import org.example.project.ui.ticket.ticketSombra
import org.example.project.ui.ticket.ticketTextoContraste
import org.example.project.ui.arcade.ArcadeBotonPixelCircular
import org.example.project.ui.arcade.ArcadeTopHeader
import org.example.project.ui.arcade.arcadeAmarillo
import org.example.project.ui.arcade.arcadeCian
import org.example.project.ui.arcade.arcadeCianFondo
import org.example.project.ui.arcade.arcadeRojo
import org.example.project.ui.arcade.arcadeSombra
import org.example.project.ui.arcade.arcadeTextoContraste
import org.example.project.ui.arcade.fondoArcade
import org.example.project.ui.arcade.marcoPixelArcade
import org.example.project.ui.diario.DiarioSelloPrensa
import org.example.project.ui.diario.DiarioTopMasthead
import org.example.project.ui.diario.diarioCobalto
import org.example.project.ui.diario.diarioTextoSobreTinta
import org.example.project.ui.diario.fondoPapelDiario
import org.example.project.ui.components.BotonTextoSuperior
import org.example.project.ui.components.escalaBotonSuperior
import org.example.project.ui.components.AdaptiveCard
import org.example.project.ui.components.AdaptiveIconButton
import org.example.project.ui.icons.AppIcons
import org.example.project.ui.plumon.marcoPlumon
import org.example.project.ui.plumon.trazoPlumon
import org.example.project.ui.plano.PlanoBotonHerramienta
import org.example.project.ui.plano.PlanoTopHeader
import org.example.project.ui.plano.fondoPlano
import org.example.project.ui.plano.placaChaflanPlano
import org.example.project.ui.plano.planoBorde
import org.example.project.ui.plano.planoCapaFondo
import org.example.project.ui.plano.planoCian
import org.example.project.ui.plano.planoCoral
import org.example.project.ui.plano.planoTextoContraste
import org.example.project.ui.terminal.TerminalToolbarButton
import org.example.project.ui.terminal.TerminalToolbarTextButton
import org.example.project.ui.terminal.TerminalTopTabBar
import org.example.project.ui.terminal.terminalOro
import java.util.Locale

@Composable
internal fun CompetirScreen(
    torneoActivo: Boolean,
    onAmigos: () -> Unit,
    onTorneo: () -> Unit,
    onVolver: () -> Unit,
) {
    val tema = LocalTemaApp.current
    PantallaSala(textoApp(R.string.competir_4250675a32, "Competir"), onVolver, entrada = true) {
        OpcionCompetir(
            textoApp(R.string.competir_706cdf6a56, "Jugar con amigos"), AppIcons.User, tema.retroNaranja, onAmigos,
            textoApp(R.string.competir_descripcion_salas, "Crear o unirse a una sala"),
        )
        OpcionCompetir(
            textoApp(R.string.competir_78735693fe, "Simular torneo"), AppIcons.Trophy, tema.retroLila, onTorneo,
            if (torneoActivo) textoApp(R.string.competir_22133b0c31, "Torneo en curso")
            else textoApp(R.string.competir_descripcion_torneo, "Competencia individual"),
        )
    }
}

@Composable
private fun OpcionCompetir(titulo: String, icono: ImageVector, color: Color, onClick: () -> Unit, subtitulo: String) {
    val tema = LocalTemaApp.current
    val retro = LocalModoRetro.current
    AdaptiveCard(
        radius = if (tema.esTerminal || tema.esArcade) 0.dp else if (tema.esPlano) 6.dp else if (tema.esDiario) 8.dp else if (tema.esTicket) 12.dp else if (retro) 12.dp else 18.dp,
        containerColor = if (tema.esPlumon) tema.fondo else tema.superficie,
        onClick = onClick,
    ) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            IconoSala(icono, if (retro) color else tema.acento.copy(alpha = .12f))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    if (tema.esArcade || tema.esTicket || tema.esPlano) titulo.uppercase() else titulo,
                    color = tema.texto,
                    fontFamily = when {
                        tema.esDiario -> FontFamily.Serif
                        tema.esArcade -> FuenteArcade
                        tema.esTicket -> FuenteTicket
                        tema.esPlano -> FuentePlano
                        else -> tema.familiaTitulos
                    },
                    fontSize = if (tema.esArcade) 16.sp else if (tema.esTicket || tema.esPlano) 20.sp else 18.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(subtitulo, color = tema.textoSecundario, fontSize = 14.sp)
            }
            Icon(if (retro) AppIcons.ArrowUpRight else AppIcons.ChevronRight,
                contentDescription = null, tint = tema.textoSecundario, modifier = Modifier.size(19.dp))
        }
    }
}

@Composable
private fun IconoSala(icono: ImageVector, fondo: Color) {
    val tema = LocalTemaApp.current
    val retro = LocalModoRetro.current
    val radioIcono = RoundedCornerShape(if (tema.esTerminal || tema.esArcade) 0.dp else if (tema.esDiario) 8.dp else 12.dp)
    Box(
        Modifier.size(46.dp)
            .then(
                when {
                    tema.esTicket -> Modifier.tarjetaBoletoCine(
                        fondo = tema.ticketIndigoFondo,
                        borde = tema.ticketIndigo,
                        sombra = tema.ticketSombra,
                        muesca = 3.dp,
                    )
                    tema.esPlano -> Modifier.placaChaflanPlano(
                        fondo = tema.planoCapaFondo(tema.planoCian),
                        borde = tema.planoCian,
                        chaflan = 6.dp,
                        grosorBorde = 1.5.dp,
                    )
                    tema.esArcade -> Modifier.marcoPixelArcade(
                        fondo = tema.arcadeCianFondo,
                        borde = tema.arcadeCian,
                        sombra = tema.arcadeSombra,
                        paso = 3.5.dp,
                        dobleLinea = false,
                        offsetSombraX = 1.5.dp,
                        offsetSombraY = 2.dp,
                    )
                    else -> Modifier
                        .background(
                            when {
                                tema.esPlumon || tema.esTerminal -> tema.fondo
                                tema.esDiario -> tema.diarioCobalto
                                else -> fondo
                            },
                            radioIcono,
                        )
                        .then(when {
                            retro -> Modifier.border(1.5.dp, tema.bordeBrutal, RoundedCornerShape(12.dp))
                            tema.esPlumon -> Modifier.marcoPlumon(tema.acento, 2.5.dp, 12.dp)
                            tema.esTerminal -> Modifier.border(1.dp, tema.linea)
                            tema.esDiario -> Modifier.border(1.5.dp, tema.linea, radioIcono)
                            else -> Modifier
                        })
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            icono,
            contentDescription = null,
            tint = when {
                tema.esDiario -> tema.diarioTextoSobreTinta
                tema.esTicket -> tema.ticketIndigo
                tema.esPlano -> tema.planoCian
                tema.esArcade -> tema.arcadeCian
                retro -> tema.textoSobre(fondo)
                else -> tema.acento
            },
            modifier = Modifier.size(23.dp),
        )
    }
}

@Composable
internal fun SalasScreen(
    state: SalasUiState,
    nombreSugerido: String,
    onCrear: (String, String) -> Unit,
    onUnirse: (String, String) -> Unit,
    onVolverSalaGuardada: () -> Unit,
    onCederAnfitrion: (String) -> Unit,
    onReconectar: () -> Unit,
    onSalir: () -> Unit,
    onCompartir: (String) -> Unit,
    onIniciarRonda: () -> Unit,
    onVolver: () -> Unit,
) {
    var nombreEditado by rememberSaveable { mutableStateOf<String?>(null) }
    val nombre = nombreEditado ?: nombreSugerido
    var categoria by rememberSaveable { mutableStateOf("3x3") }
    var codigo by rememberSaveable { mutableStateOf("") }
    var intentoCodigo by rememberSaveable { mutableStateOf(false) }
    var unirse by rememberSaveable { mutableStateOf(false) }
    var desplegado by rememberSaveable { mutableStateOf(false) }
    val tema = LocalTemaApp.current
    val nombreLimpio = nombre.trim()
    val nombreValido = nombreLimpio.isNotEmpty() && nombreLimpio.codePointCount(0, nombreLimpio.length) <= 30 &&
        nombreLimpio.none { it <= '\u001f' || it == '\u007f' }
    val codigoValido = codigoSalaValido(codigo.trim().uppercase(Locale.ROOT))
    val codigoSala = state.codigo

    PantallaSala(
        if (codigoSala == null) textoApp(R.string.competir_706cdf6a56, "Jugar con amigos") else textoApp(R.string.competir_6e75cd77a8, "Sala privada"),
        onVolver,
    ) {
        if (codigoSala == null) {
            state.codigoParaVolver?.let { guardada ->
                AccionSala(textoApp(R.string.salas_volver_guardada, "Volver a la sala %1\$s", guardada),
                    state.configurada && !state.ocupada, onVolverSalaGuardada)
            }
            AdaptiveCard(radius = 18.dp, containerColor = if (tema.esPlumon) tema.fondo else tema.superficie) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        IconoSala(AppIcons.User, if (LocalModoRetro.current) tema.retroMenta else tema.acento.copy(alpha = .12f))
                        Text(
                            if (unirse) textoApp(R.string.competir_unirse_a_sala, "Unirse a sala")
                            else textoApp(R.string.competir_706cdf6a56, "Jugar con amigos"),
                            color = tema.texto, fontFamily = tema.familiaTitulos, fontSize = 21.sp, fontWeight = FontWeight.Bold,
                        )
                    }
                    if (tema.esPlumon) Box(Modifier.size(78.dp, 4.dp).trazoPlumon(tema.acento, 2.5.dp))
                    Text(textoApp(R.string.competir_6531562fa8, "Comparte una sala con tus amigos."), color = tema.textoSecundario)
                    OutlinedTextField(
                        value = nombre,
                        onValueChange = { nombreEditado = it },
                        label = { Text(textoApp(R.string.competir_51dfcd6a75, "Tu nombre")) },
                        supportingText = {
                            Text(if (nombre.isNotEmpty() && !nombreValido) textoApp(R.string.competir_006418c500, "Introduce un nombre válido de hasta 30 caracteres.") else textoApp(R.string.competir_aaed9ebe64, "Hasta 30 caracteres"))
                        },
                        isError = nombre.isNotEmpty() && !nombreValido,
                        singleLine = true,
                        enabled = !state.ocupada,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (unirse) {
                        OutlinedTextField(
                            value = codigo,
                            onValueChange = { codigo = it },
                            label = { Text(textoApp(R.string.competir_f19fd478b3, "Código de sala")) },
                            isError = intentoCodigo && !codigoValido,
                            supportingText = {
                                if (intentoCodigo && !codigoValido) Text(textoApp(R.string.competir_71e272fd6c, "Introduce un código de sala válido."))
                            },
                            singleLine = true,
                            enabled = !state.ocupada,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        AccionSala(textoApp(R.string.competir_0d8bc25800, "Unirse"), state.configurada && !state.ocupada && nombreValido, {
                            intentoCodigo = true
                            onUnirse(codigo, nombreLimpio)
                        })
                        OutlinedButton(
                            onClick = { unirse = false },
                            enabled = !state.ocupada,
                            shape = RoundedCornerShape(if (tema.esTerminal || tema.esArcade) 0.dp else if (tema.esPlano) 6.dp else if (tema.esDiario) 6.dp else if (tema.esTicket) 10.dp else 20.dp),
                            border = if (tema.esDiario || tema.esTicket || tema.esArcade || tema.esPlano) BorderStroke(1.5.dp, if (tema.esTicket) tema.ticketBorde else if (tema.esPlano) tema.planoBorde else tema.linea) else null,
                            modifier = Modifier.fillMaxWidth(),
                        ) { Text(textoApp(R.string.competir_847607d75e, "Cancelar")) }
                    } else {
                        Box {
                            OutlinedButton(
                                onClick = { desplegado = true },
                                enabled = !state.ocupada,
                                shape = RoundedCornerShape(if (tema.esTerminal || tema.esArcade) 0.dp else if (tema.esPlano) 6.dp else if (tema.esDiario) 6.dp else if (tema.esTicket) 10.dp else 20.dp),
                                border = if (tema.esDiario || tema.esTicket || tema.esArcade || tema.esPlano) BorderStroke(1.5.dp, if (tema.esTicket) tema.ticketBorde else if (tema.esPlano) tema.planoBorde else tema.linea) else null,
                            ) {
                                Text(textoApp(R.string.competir_categoria_valor, "Categoría: %1\$s", categoria))
                            }
                            DropdownMenu(
                                expanded = desplegado,
                                onDismissRequest = { desplegado = false },
                                shape = RoundedCornerShape(if (tema.esTerminal || tema.esArcade) 0.dp else if (tema.esPlano) 6.dp else if (tema.esDiario) 8.dp else if (tema.esTicket) 12.dp else 12.dp),
                                containerColor = tema.superficie,
                                shadowElevation = if (tema.esTerminal || tema.esDiario || tema.esTicket || tema.esArcade || tema.esPlano) 0.dp else 8.dp,
                                border = when {
                                    tema.esTerminal -> BorderStroke(1.dp, tema.linea)
                                    tema.esDiario -> BorderStroke(1.5.dp, tema.linea)
                                    tema.esTicket -> BorderStroke(1.25.dp, tema.ticketBorde)
                                    tema.esPlano -> BorderStroke(1.3.dp, tema.planoBorde)
                                    tema.esArcade -> BorderStroke(2.dp, tema.linea)
                                    else -> null
                                },
                            ) {
                                PuzzleCatalog.puzzles.flatMap { it.eventos }.forEach { evento ->
                                    DropdownMenuItem(text = { Text(evento.id) }, onClick = {
                                        categoria = evento.id
                                        desplegado = false
                                    })
                                }
                            }
                        }
                        AccionSala(textoApp(R.string.competir_6477142468, "Crear sala"), state.configurada && !state.ocupada && nombreValido, { onCrear(nombreLimpio, categoria) })
                        OutlinedButton(
                            onClick = { unirse = true },
                            enabled = !state.ocupada,
                            shape = RoundedCornerShape(if (tema.esTerminal || tema.esArcade) 0.dp else if (tema.esPlano) 6.dp else if (tema.esDiario) 6.dp else if (tema.esTicket) 10.dp else 20.dp),
                            border = if (tema.esDiario || tema.esTicket || tema.esArcade || tema.esPlano) BorderStroke(1.5.dp, if (tema.esTicket) tema.ticketBorde else if (tema.esPlano) tema.planoBorde else tema.linea) else null,
                            modifier = Modifier.fillMaxWidth(),
                        ) { Text(textoApp(R.string.competir_21e0445568, "Unirse con código")) }
                    }
                    if (!state.configurada) Text(textoApp(R.string.competir_9c12aa48d1, "Las salas aún no están configuradas."), color = tema.textoSecundario)
                    if (state.ocupada) CircularProgressIndicator()
                    state.aviso?.takeUnless { intentoCodigo && !codigoValido && it == textoApp(R.string.competir_71e272fd6c, "Introduce un código de sala válido.") }
                        ?.let { Text(it, color = tema.colorPeligro) }
                }
            }
        } else {
            AdaptiveCard(radius = 18.dp) {
                Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(textoApp(R.string.competir_f19fd478b3, "Código de sala"), color = tema.texto, fontWeight = FontWeight.Bold)
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(codigoSala, color = tema.texto, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp)
                        TextButton(onClick = { onCompartir(codigoSala) }) { Text(textoApp(R.string.competir_fba5ba0a6d, "Compartir"), color = tema.texto) }
                    }
                }
            }
            AdaptiveCard(radius = 18.dp) {
                val categoria = state.categoria ?: state.categoriaProvisional?.let {
                    textoApp(R.string.salas_categoria_provisional, "%1\$s (por confirmar)", it)
                } ?: textoApp(R.string.competir_592a5fbfe0, "Categoría pendiente de confirmar")
                Row(Modifier.fillMaxWidth().padding(18.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(AppIcons.CubeDiagram, contentDescription = null, tint = tema.texto)
                    Text(categoria, color = tema.texto, fontWeight = FontWeight.SemiBold)
                }
            }
            AdaptiveCard(radius = 18.dp) {
                Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(textoApp(R.string.competir_ebc987790c, "Jugadores"), color = tema.texto, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    state.participantes.forEach { jugador ->
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            IconoSala(AppIcons.User, if (LocalModoRetro.current) tema.retroLila else tema.acento.copy(alpha = .12f))
                            Column {
                                Text(state.nombreVisible(jugador.nombre, jugador.id), color = tema.texto, fontWeight = FontWeight.SemiBold)
                                Text(if (jugador.esAnfitrion) textoApp(R.string.competir_8f2cd0ca95, "Anfitrión") else textoApp(R.string.competir_dfe37c2073, "Invitado"), color = tema.textoSecundario, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
            val conexion = when (state.conexion) {
                ConexionSala.DESCONECTADA -> textoApp(R.string.competir_c12b463d7e, "Desconectado")
                ConexionSala.CONECTANDO -> textoApp(R.string.competir_bfd362991b, "Conectando")
                ConexionSala.CONECTADA -> textoApp(R.string.competir_5866e31400, "Conectado")
                ConexionSala.RECONECTANDO -> textoApp(R.string.competir_c31066e603, "Reconectando")
            }
            Text(conexion, color = tema.textoSecundario)
            if (state.relevoPendiente) Text(textoApp(R.string.salas_esperando_relevo, "Esperando al anfitrión o su relevo"), color = tema.textoSecundario)
            state.aviso?.let { Text(it, color = tema.colorPeligro) }
            if (state.conexion == ConexionSala.DESCONECTADA || state.conexion == ConexionSala.RECONECTANDO) {
                OutlinedButton(
                    onClick = onReconectar,
                    enabled = !state.ocupada,
                    shape = RoundedCornerShape(if (tema.esTerminal) 0.dp else 20.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) { Text(textoApp(R.string.competir_4672d56942, "Reconectar")) }
            }
            CederAnfitrionSala(state.candidatosAnfitrion, state.cediendoAnfitrion, state::nombreVisible, onCederAnfitrion)
            if (state.esAnfitrion) AccionSala(textoApp(R.string.competir_a386872910, "Empezar ronda"), state.puedeIniciarRonda, onIniciarRonda)
            OutlinedButton(
                onClick = onSalir,
                shape = RoundedCornerShape(if (tema.esTerminal) 0.dp else 20.dp),
                modifier = Modifier.fillMaxWidth(),
            ) { Text(textoApp(R.string.competir_6f6bb85a7b, "Salir de la sala")) }
        }
    }
}

@Composable
private fun PantallaSala(titulo: String, onVolver: () -> Unit, entrada: Boolean = false, content: @Composable () -> Unit) {
    val tema = LocalTemaApp.current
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
            .navigationBarsPadding()
            .imePadding(),
    ) {
        if (tema.esTerminal) {
            TerminalTopTabBar(
                titulo = titulo,
                leading = if (!entrada) {
                    {
                        TerminalToolbarButton(
                            icon = AppIcons.Back,
                            contentDescription = textoApp(R.string.competir_270ca015c0, "Volver"),
                            onClick = onVolver,
                            tint = tema.acento,
                        )
                    }
                } else null,
                trailing = if (entrada) {
                    {
                        TerminalToolbarTextButton(
                            texto = textoApp(R.string.base_92eb39a140, "Cerrar"),
                            onClick = onVolver,
                            tint = tema.acento,
                        )
                    }
                } else null,
            )
        } else if (tema.esTicket) {
            TicketTopHeader(
                titulo = titulo,
                leading = if (!entrada) {
                    {
                        TicketBotonIcono(
                            icon = AppIcons.Back,
                            contentDescription = textoApp(R.string.competir_270ca015c0, "Volver"),
                            containerColor = tema.ticketIndigo,
                            tint = tema.ticketTextoContraste(tema.ticketIndigo),
                            onClick = onVolver,
                        )
                    }
                } else null,
                trailing = if (entrada) {
                    {
                        TicketBotonIcono(
                            icon = AppIcons.Close,
                            contentDescription = textoApp(R.string.base_92eb39a140, "Cerrar"),
                            containerColor = tema.ticketCoral,
                            tint = tema.ticketTextoContraste(tema.ticketCoral),
                            onClick = onVolver,
                        )
                    }
                } else null,
            )
        } else if (tema.esPlano) {
            PlanoTopHeader(
                titulo = titulo,
                leading = if (!entrada) {
                    {
                        PlanoBotonHerramienta(
                            icon = AppIcons.Back,
                            contentDescription = textoApp(R.string.competir_270ca015c0, "Volver"),
                            colorAcento = tema.planoCian,
                            enabled = true,
                            onClick = onVolver,
                        )
                    }
                } else null,
                trailing = if (entrada) {
                    {
                        PlanoBotonHerramienta(
                            icon = AppIcons.Close,
                            contentDescription = textoApp(R.string.base_92eb39a140, "Cerrar"),
                            colorAcento = tema.planoCoral,
                            enabled = true,
                            onClick = onVolver,
                        )
                    }
                } else null,
            )
        } else if (tema.esArcade) {
            ArcadeTopHeader(
                titulo = titulo,
                leading = if (!entrada) {
                    {
                        ArcadeBotonPixelCircular(
                            icon = AppIcons.Back,
                            contentDescription = textoApp(R.string.competir_270ca015c0, "Volver"),
                            colorBoton = tema.arcadeCian,
                            colorIcono = tema.arcadeTextoContraste(tema.arcadeCian),
                            onClick = onVolver,
                        )
                    }
                } else null,
                trailing = if (entrada) {
                    {
                        ArcadeBotonPixelCircular(
                            icon = AppIcons.Close,
                            contentDescription = textoApp(R.string.base_92eb39a140, "Cerrar"),
                            colorBoton = tema.arcadeRojo,
                            colorIcono = tema.arcadeTextoContraste(tema.arcadeRojo),
                            onClick = onVolver,
                        )
                    }
                } else null,
            )
        } else if (tema.esDiario) {
            DiarioTopMasthead(
                titulo = titulo,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                leading = {
                    if (entrada) {
                        BotonTextoSuperior(
                            textoApp(R.string.base_92eb39a140, "Cerrar"),
                            onClick = onVolver,
                            modifier = Modifier
                                .background(tema.superficie, RoundedCornerShape(6.dp))
                                .border(1.5.dp, tema.linea, RoundedCornerShape(6.dp)),
                        )
                    } else {
                        DiarioSelloPrensa(
                            icon = AppIcons.Back,
                            contentDescription = textoApp(R.string.competir_270ca015c0, "Volver"),
                            tint = tema.texto,
                            fillColor = tema.superficie,
                            onClick = onVolver,
                        )
                    }
                },
            )
        } else {
            Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp), contentAlignment = Alignment.Center) {
                if (entrada) {
                    BotonTextoSuperior(
                        textoApp(R.string.base_92eb39a140, "Cerrar"),
                        onClick = onVolver,
                        modifier = Modifier.align(Alignment.CenterStart)
                            .background(tema.superficie, RoundedCornerShape(50))
                            .border(1.dp, tema.linea.copy(alpha = .55f), RoundedCornerShape(50)),
                    )
                } else {
                    val borde = if (tema.esPlumon) Modifier.marcoPlumon(tema.texto, 2.dp, 12.dp) else Modifier
                    AdaptiveIconButton(AppIcons.Back, textoApp(R.string.competir_270ca015c0, "Volver"), onVolver,
                        modifier = Modifier.align(Alignment.CenterStart).then(borde), retroContainerColor = tema.retroNaranja, escala = tema.escalaBotonSuperior)
                }
                Text(titulo, Modifier.padding(horizontal = 84.dp), color = tema.texto, fontFamily = tema.familiaTitulos,
                    fontWeight = FontWeight.Bold, fontSize = 18.sp, textAlign = TextAlign.Center)
            }
        }
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) { content() }
    }
}

@Composable
private fun AccionSala(texto: String, enabled: Boolean, onClick: () -> Unit) {
    val tema = LocalTemaApp.current
    val retro = LocalModoRetro.current
    val bordePlumon = if (enabled) tema.acento else tema.textoTerciario
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            .then(if (tema.esPlumon) Modifier.marcoPlumon(bordePlumon, 2.6.dp, 12.dp) else Modifier),
        shape = RoundedCornerShape(if (tema.esTerminal || tema.esArcade) 0.dp else if (tema.esPlano) 6.dp else if (tema.esDiario) 6.dp else if (tema.esTicket) 10.dp else if (retro) 10.dp else 12.dp),
        border = when {
            retro -> BorderStroke(1.5.dp, tema.bordeBrutal)
            tema.esTicket -> BorderStroke(1.25.dp, tema.ticketBorde)
            tema.esPlano -> BorderStroke(1.4.dp, tema.planoBorde)
            tema.esDiario || tema.esArcade -> BorderStroke(1.5.dp, tema.linea)
            else -> null
        },
        colors = ButtonDefaults.buttonColors(
            containerColor = when {
                retro -> tema.retroNaranja
                tema.esPlumon -> tema.fondo
                tema.esTicket -> tema.ticketCoral
                tema.esPlano -> tema.planoCian
                tema.esArcade -> tema.arcadeAmarillo
                else -> tema.acento
            },
            contentColor = when {
                retro -> tema.textoSobre(tema.retroNaranja)
                tema.esPlumon -> tema.acento
                tema.esTicket -> tema.ticketTextoContraste(tema.ticketCoral)
                tema.esPlano -> tema.planoTextoContraste(tema.planoCian)
                tema.esArcade -> tema.arcadeTextoContraste(tema.arcadeAmarillo)
                else -> tema.textoSobreAcento
            },
            disabledContainerColor = if (tema.esPlumon) tema.fondo else tema.texto.copy(alpha = .12f),
            disabledContentColor = tema.textoTerciario,
        ),
    ) { Text(texto, fontWeight = FontWeight.Bold) }
}


@Composable
internal fun CederAnfitrionSala(
    candidatos: List<org.example.project.salas.ParticipanteSala>,
    ocupado: Boolean,
    nombreVisible: (String, String) -> String,
    onCeder: (String) -> Unit,
) {
    if (candidatos.isEmpty()) return
    var eligiendo by rememberSaveable { mutableStateOf(false) }
    Box {
        AccionSala(textoApp(R.string.salas_ceder_anfitrion, "Ceder rol de anfitrión"), !ocupado) {
            eligiendo = true
        }
        DropdownMenu(expanded = eligiendo, onDismissRequest = { eligiendo = false }) {
            candidatos.forEach { candidato ->
                DropdownMenuItem(text = { Text(nombreVisible(candidato.nombre, candidato.id)) }, onClick = {
                    eligiendo = false
                    onCeder(candidato.id)
                })
            }
        }
    }
}
