package org.example.project.ui.salas

import org.example.project.ui.ajustes.nombreTema
import org.example.project.R
import org.example.project.platform.textoApp
import org.example.project.theme.FuenteArcade
import org.example.project.theme.FuenteTicket
import org.example.project.ui.ticket.TicketTopHeader
import org.example.project.ui.ticket.crearPathTiraRifaHorizontal
import org.example.project.ui.ticket.fondoTicket
import org.example.project.ui.ticket.ticketBorde
import org.example.project.ui.ticket.ticketCoral
import org.example.project.ui.ticket.ticketIndigo
import org.example.project.ui.ticket.ticketTeal
import org.example.project.ui.ticket.ticketTextoContraste
import org.example.project.ui.arcade.ArcadeTopHeader
import org.example.project.ui.arcade.arcadeAmarillo
import org.example.project.ui.arcade.arcadeRojo
import org.example.project.ui.arcade.arcadeSombra
import org.example.project.ui.arcade.arcadeSuperficieProfunda
import org.example.project.ui.arcade.arcadeTextoContraste
import org.example.project.ui.arcade.botonCirculoPixelFondo
import org.example.project.ui.arcade.fondoArcade
import org.example.project.ui.arcade.marcoPixelArcade
import org.example.project.ui.horizonte.fondoHorizonte
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.vector.ImageVector
import org.example.project.theme.LocalModoRetro
import org.example.project.theme.LocalTemaApp
import org.example.project.ui.plumon.marcoPlumon
import org.example.project.ui.plumon.circuloPlumon
import org.example.project.theme.TemaApp
import org.example.project.ui.ajustes.TemaSelectorSheet
import org.example.project.ui.components.AdaptiveCard
import org.example.project.ui.components.AdaptiveSwitch
import org.example.project.ui.icons.AppIcons
import org.example.project.ui.terminal.TerminalTopTabBar
import org.example.project.ui.terminal.terminalDivisorSuave
import androidx.compose.ui.text.font.FontFamily
import org.example.project.ui.diario.DiarioTopMasthead
import org.example.project.ui.diario.diarioBermellon
import org.example.project.ui.diario.diarioTextoSobreTinta
import org.example.project.ui.diario.fondoPapelDiario
import org.example.project.theme.FuenteMonoCuvo
import org.example.project.theme.FuentePlano
import org.example.project.ui.plano.PlanoTopHeader
import org.example.project.ui.plano.fondoPlano
import org.example.project.ui.plano.placaChaflanPlano
import org.example.project.ui.plano.planoBorde
import org.example.project.ui.plano.planoCian
import org.example.project.ui.plano.planoEsmeralda
import org.example.project.ui.plano.planoLila
import org.example.project.ui.plano.planoTextoContraste

internal enum class PestanaSala { CRONOMETRO, ESTADISTICAS, AJUSTES }
internal enum class TemaSala { CRONOMETRO, CLARO, OSCURO, SISTEMA, PERSONALIZADO }

@Composable
internal fun NavegacionSala(actual: PestanaSala, onSeleccionar: (PestanaSala) -> Unit) {
    val tema = LocalTemaApp.current
    val retro = LocalModoRetro.current
    val iconos = listOf(AppIcons.Stopwatch, AppIcons.ChartBar, AppIcons.Settings)
    val nombres = listOf(textoApp(R.string.competir_389d93a0c7, "Cronómetro"), textoApp(R.string.competir_f66aff29ba, "Estadísticas"), textoApp(R.string.competir_9b8c5566f1, "Ajustes"))
    if (retro) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
                .background(tema.superficie, RoundedCornerShape(16.dp))
                .border(2.dp, tema.bordeBrutal, RoundedCornerShape(16.dp)).padding(4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            nombres.forEachIndexed { indice, nombre ->
                val pestana = PestanaSala.entries[indice]
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier.weight(1f).background(if (actual == pestana) tema.retroLima else tema.superficie, RoundedCornerShape(10.dp))
                        .selectable(selected = actual == pestana, role = Role.Tab) { onSeleccionar(pestana) }.padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(iconos[indice], contentDescription = nombre, tint = if (actual == pestana) tema.textoSobre(tema.retroLima) else tema.texto)
                }
            }
        }
    } else if (tema.esPlumon || tema.esHorizonte) {
        val forma = RoundedCornerShape(26.dp)
        val acento = tema.acento
        val iconosTema = if (tema.esHorizonte) {
            listOf(AppIcons.NavigationStopwatchFilled, AppIcons.NavigationChartFilled, AppIcons.NavigationSettingsFilled)
        } else listOf(AppIcons.Stopwatch, AppIcons.NavigationChart, AppIcons.NavigationSettings)
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 6.dp)
                .background(tema.superficie, forma)
                .then(if (tema.esPlumon) Modifier.marcoPlumon(tema.texto, 3.3.dp, 26.dp) else Modifier.border(1.dp, tema.linea, forma))
                .padding(horizontal = 6.dp, vertical = 5.dp),
        ) {
            PestanaSala.entries.forEachIndexed { indice, pestana ->
                val elegida = actual == pestana
                androidx.compose.foundation.layout.Box(
                    Modifier.weight(1f).heightIn(min = 46.dp)
                        .selectable(selected = elegida, role = Role.Tab) { onSeleccionar(pestana) },
                    contentAlignment = Alignment.Center,
                ) {
                    if (elegida) {
                        androidx.compose.foundation.layout.Box(
                            if (tema.esPlumon) Modifier.size(48.dp, 36.dp).circuloPlumon(acento, 2.2.dp)
                            else Modifier.size(90.dp, 38.dp).background(acento, forma),
                        )
                    }
                    Icon(iconosTema[indice], nombres[indice],
                        tint = if (elegida && tema.esHorizonte) tema.textoSobreAcento else if (elegida) acento else tema.texto,
                        modifier = Modifier.size(22.dp))
                }
            }
        }
    } else if (tema.esTerminal) {
        val dockShape = RoundedCornerShape(8.dp)
        val keycapShape = RoundedCornerShape(5.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .clip(dockShape)
                .background(tema.superficie)
                .border(1.dp, tema.linea, dockShape)
                .height(58.dp)
                .padding(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PestanaSala.entries.forEachIndexed { indice, pestana ->
                val active = actual == pestana
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(keycapShape)
                        .background(if (active) tema.fondo else tema.superficie)
                        .then(if (active) Modifier.border(1.dp, tema.linea, keycapShape) else Modifier)
                        .drawBehind {
                            if (active) {
                                drawRect(color = tema.acento, size = Size(size.width, 2.dp.toPx()))
                            }
                        }
                        .selectable(selected = active, role = Role.Tab) { onSeleccionar(pestana) },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        iconos[indice],
                        contentDescription = nombres[indice],
                        tint = if (active) tema.acento else tema.textoSecundario,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
    } else if (tema.esTicket) {
        val acentos = listOf(tema.ticketIndigo, tema.ticketCoral, tema.ticketTeal)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .height(62.dp)
                .drawBehind {
                    val path = crearPathTiraRifaHorizontal(
                        size = size,
                        teethPerSide = 7,
                        toothDepthPx = 3.5.dp.toPx(),
                        segmentos = PestanaSala.entries.size,
                        notchRadiusPx = 4.dp.toPx(),
                    )
                    drawPath(path, color = tema.superficie)
                    val slotW = size.width / PestanaSala.entries.size
                    val idxActivo = PestanaSala.entries.indexOf(actual)
                    if (idxActivo >= 0) {
                        val colorActivo = acentos[idxActivo % acentos.size]
                        clipPath(path) {
                            drawRect(
                                color = colorActivo,
                                topLeft = Offset(slotW * idxActivo, 0f),
                                size = Size(slotW, size.height),
                            )
                        }
                    }
                    drawPath(path, color = tema.ticketBorde, style = Stroke(width = 1.4.dp.toPx()))
                },
        ) {
            Row(
                Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PestanaSala.entries.forEachIndexed { indice, pestana ->
                    val active = actual == pestana
                    val colorActivo = acentos[indice % acentos.size]
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .selectable(selected = active, role = Role.Tab) { onSeleccionar(pestana) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            iconos[indice],
                            contentDescription = nombres[indice],
                            tint = if (active) tema.ticketTextoContraste(colorActivo) else tema.textoSecundario,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }
        }
    } else if (tema.esPlano) {
        val acentos = listOf(tema.planoCian, tema.planoEsmeralda, tema.planoLila)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .placaChaflanPlano(
                    fondo = tema.superficie,
                    borde = tema.planoBorde,
                    chaflan = 10.dp,
                    grosorBorde = 1.6.dp,
                )
                .height(60.dp)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PestanaSala.entries.forEachIndexed { indice, pestana ->
                val active = actual == pestana
                val colorActivo = acentos[indice % acentos.size]
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .then(
                            if (active) {
                                Modifier.placaChaflanPlano(
                                    fondo = colorActivo,
                                    borde = colorActivo,
                                    chaflan = 6.dp,
                                    grosorBorde = 1.2.dp,
                                )
                            } else Modifier,
                        )
                        .selectable(selected = active, role = Role.Tab) { onSeleccionar(pestana) },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        iconos[indice],
                        contentDescription = nombres[indice],
                        tint = if (active) tema.planoTextoContraste(colorActivo) else tema.textoSecundario,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
    } else if (tema.esArcade) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .marcoPixelArcade(
                    fondo = tema.superficie,
                    borde = tema.linea,
                    sombra = tema.arcadeSombra,
                    paso = 6.dp,
                    dobleLinea = true,
                )
                .height(60.dp)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PestanaSala.entries.forEachIndexed { indice, pestana ->
                val active = actual == pestana
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .selectable(selected = active, role = Role.Tab) { onSeleccionar(pestana) },
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .then(
                                if (active) {
                                    Modifier.botonCirculoPixelFondo(
                                        fondo = tema.arcadeRojo,
                                        borde = tema.arcadeSombra,
                                        sombra = tema.arcadeSombra,
                                        paso = 3.dp,
                                    )
                                } else {
                                    Modifier
                                },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            iconos[indice],
                            contentDescription = nombres[indice],
                            tint = if (active) tema.arcadeTextoContraste(tema.arcadeRojo) else tema.texto,
                            modifier = Modifier.size(21.dp),
                        )
                    }
                }
            }
        }
    } else if (tema.esDiario) {
        val dockShape = RoundedCornerShape(10.dp)
        val tabShape = RoundedCornerShape(6.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .clip(dockShape)
                .background(tema.superficie)
                .border(1.5.dp, tema.linea, dockShape)
                .height(58.dp)
                .padding(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PestanaSala.entries.forEachIndexed { indice, pestana ->
                val active = actual == pestana
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(tabShape)
                        .background(if (active) tema.diarioBermellon else tema.superficie)
                        .then(if (active) Modifier.border(1.dp, tema.linea, tabShape) else Modifier)
                        .selectable(selected = active, role = Role.Tab) { onSeleccionar(pestana) },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        iconos[indice],
                        contentDescription = nombres[indice],
                        tint = if (active) tema.diarioTextoSobreTinta else tema.texto,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
    } else {
        NavigationBar(containerColor = tema.superficie) {
            nombres.forEachIndexed { indice, nombre ->
                val pestana = PestanaSala.entries[indice]
                NavigationBarItem(selected = actual == pestana, onClick = { onSeleccionar(pestana) }, icon = {
                    Icon(iconos[indice], contentDescription = null)
                }, label = { Text(nombre) })
            }
        }
    }
}

@Composable
internal fun AjustesSalaScreen(
    seleccionTema: TemaSala,
    temaPersonalizado: TemaApp,
    onSeleccionTema: (TemaSala) -> Unit,
    onTemaPersonalizado: (TemaApp) -> Unit,
    mostrarScramble: Boolean,
    onMostrarScramble: (Boolean) -> Unit,
    codigo: String,
    categoria: String?,
    inspeccionSiguiente: Boolean,
    puedeCambiarInspeccion: Boolean,
    onInspeccionSiguiente: (Boolean) -> Unit,
    candidatosAnfitrion: List<org.example.project.salas.ParticipanteSala>,
    cediendoAnfitrion: Boolean,
    aviso: String?,
    onCederAnfitrion: (String) -> Unit,
    nombreVisible: (String, String) -> String,
    onCopiar: () -> Unit,
    onCompartir: () -> Unit,
    onSalir: () -> Unit,
) {
    val tema = LocalTemaApp.current
    val retro = LocalModoRetro.current
    var mostrarSelector by rememberSaveable { mutableStateOf(false) }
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
            .then(if (tema.esTerminal || tema.esTicket || tema.esArcade || tema.esPlano) Modifier else Modifier.statusBarsPadding()),
    ) {
        if (tema.esTerminal) {
            TerminalTopTabBar(titulo = textoApp(R.string.competir_9b8c5566f1, "Ajustes"))
        } else if (tema.esTicket) {
            TicketTopHeader(titulo = textoApp(R.string.competir_9b8c5566f1, "Ajustes"))
        } else if (tema.esPlano) {
            PlanoTopHeader(titulo = textoApp(R.string.competir_9b8c5566f1, "Ajustes"))
        } else if (tema.esArcade) {
            ArcadeTopHeader(titulo = textoApp(R.string.competir_9b8c5566f1, "Ajustes"))
        } else if (tema.esDiario) {
            DiarioTopMasthead(
                titulo = textoApp(R.string.competir_9b8c5566f1, "Ajustes"),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            )
        }
        Column(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            CederAnfitrionSala(candidatosAnfitrion, cediendoAnfitrion, nombreVisible, onCederAnfitrion)
            aviso?.let { Text(it, color = tema.colorPeligro) }
            if (!tema.esTerminal && !tema.esDiario && !tema.esTicket && !tema.esPlano) {
                Text(textoApp(R.string.competir_9b8c5566f1, "Ajustes"), color = tema.texto, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            }
            AdaptiveCard(radius = if (tema.esTerminal) 0.dp else if (tema.esDiario || tema.esPlano) 6.dp else 18.dp) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    TituloAjusteSala(textoApp(R.string.competir_e3f16d429e, "Apariencia"), AppIcons.Settings)
                    Text(textoApp(R.string.competir_a15ee51583, "Tema de la sala"), color = tema.texto)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf(TemaSala.CLARO to textoApp(R.string.competir_abfd24adfe, "Claro"), TemaSala.OSCURO to textoApp(R.string.competir_e453a886a3, "Oscuro"), TemaSala.SISTEMA to textoApp(R.string.competir_b431d1485a, "Sistema")).forEach { (id, nombre) ->
                            val seleccionado = seleccionTema == id
                            val fondo = if (seleccionado) { if (retro) tema.retroLima else if (tema.esPlano) tema.planoCian else tema.acento } else if (retro) tema.superficie else tema.fondo
                            OutlinedButton(
                                onClick = { onSeleccionTema(id) }, modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(if (tema.esTerminal || tema.esArcade) 0.dp else if (tema.esDiario || tema.esPlano) 6.dp else if (tema.esTicket) 8.dp else 10.dp),
                                border = BorderStroke(if (retro || tema.esDiario || tema.esTicket || tema.esArcade || tema.esPlano) 1.5.dp else 1.dp, if (retro) tema.bordeBrutal else if (tema.esTicket) tema.ticketBorde else if (tema.esPlano) tema.planoBorde else if (tema.esTerminal || tema.esDiario || tema.esArcade) tema.linea else tema.linea.copy(alpha = .3f)),
                                colors = ButtonDefaults.outlinedButtonColors(containerColor = fondo),
                                contentPadding = PaddingValues(horizontal = 4.dp),
                            ) {
                                Text(if (seleccionado) "✓ $nombre" else nombre, color = if (seleccionado) { if (retro) tema.textoSobre(fondo) else if (tema.esPlano) tema.planoTextoContraste(tema.planoCian) else tema.textoSobreAcento } else tema.texto, maxLines = 1, fontSize = 12.sp)
                            }
                        }
                    }
                    TextButton(onClick = { onSeleccionTema(TemaSala.CRONOMETRO) }) {
                        Text((if (seleccionTema == TemaSala.CRONOMETRO) "✓ " else "") + textoApp(R.string.competir_3b6917dc2c, "Tema del cronómetro"), color = tema.texto)
                    }
                    if (!retro && !tema.esHorizonte && !tema.esPlumon && !tema.esTerminal && !tema.esDiario && !tema.esTicket && !tema.esArcade && !tema.esPlano) TextButton(onClick = { mostrarSelector = true }) {
                        Text(textoApp(R.string.competir_ecbbc116b7, "Más temas") + if (seleccionTema == TemaSala.PERSONALIZADO) ": ${nombreTema(temaPersonalizado)}" else "", color = tema.texto)
                    }
                }
            }
            AdaptiveCard(radius = if (tema.esTerminal) 0.dp else if (tema.esDiario || tema.esPlano) 6.dp else 18.dp) {
                Column(Modifier.fillMaxWidth().padding(16.dp)) {
                    TituloAjusteSala(textoApp(R.string.competir_389d93a0c7, "Cronómetro"), AppIcons.Stopwatch)
                    Row(
                        Modifier.fillMaxWidth().toggleable(value = mostrarScramble, role = Role.Switch, onValueChange = onMostrarScramble),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(textoApp(R.string.competir_bd6d0f9706, "Mostrar scramble"), color = tema.texto, modifier = Modifier.weight(1f))
                        if (tema.esTerminal || tema.esDiario || tema.esTicket || tema.esArcade || tema.esPlano) {
                            AdaptiveSwitch(checked = mostrarScramble, onCheckedChange = onMostrarScramble)
                        } else {
                            Switch(checked = mostrarScramble, onCheckedChange = null)
                        }
                    }
                }
            }
            AdaptiveCard(radius = if (tema.esTerminal) 0.dp else if (tema.esDiario || tema.esPlano) 6.dp else 18.dp) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    TituloAjusteSala(textoApp(R.string.competir_e5e128762d, "Reglas de la sala"), AppIcons.CubeDiagram)
                    Text(textoApp(R.string.competir_categoria_punto, "Categoría · %1\$s", categoria ?: textoApp(R.string.competir_965549180b, "Pendiente de confirmar")), color = tema.texto)
                    Row(
                        Modifier.fillMaxWidth().toggleable(
                            value = inspeccionSiguiente,
                            enabled = puedeCambiarInspeccion,
                            role = Role.Switch,
                            onValueChange = onInspeccionSiguiente,
                        ),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(textoApp(R.string.competir_8621ab4d64, "Inspección"), color = tema.texto, modifier = Modifier.weight(1f))
                        if (tema.esTerminal || tema.esDiario || tema.esTicket || tema.esArcade || tema.esPlano) {
                            AdaptiveSwitch(checked = inspeccionSiguiente, onCheckedChange = { if (puedeCambiarInspeccion) onInspeccionSiguiente(it) })
                        } else {
                            Switch(checked = inspeccionSiguiente, onCheckedChange = null, enabled = puedeCambiarInspeccion)
                        }
                    }
                    Text(textoApp(R.string.competir_f2bda8e46c, "Los cambios se aplican en la siguiente ronda."), color = tema.textoSecundario, fontSize = 12.sp)
                }
            }
            AdaptiveCard(radius = if (tema.esTerminal) 0.dp else if (tema.esDiario || tema.esPlano) 6.dp else 18.dp) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    TituloAjusteSala(textoApp(R.string.competir_828bf4c36b, "Invitar amigos"), AppIcons.User)
                    Text(textoApp(R.string.competir_f19fd478b3, "Código de sala"), color = tema.textoSecundario)
                    Text(codigo, color = tema.texto, fontSize = 22.sp, fontWeight = FontWeight.Bold, fontFamily = if (tema.esDiario) FontFamily.Serif else if (tema.esArcade) FuenteArcade else if (tema.esTicket) FuenteTicket else if (tema.esPlano) FuenteMonoCuvo else null)
                    Row {
                        TextButton(onClick = onCopiar) { Text(textoApp(R.string.competir_c442b95bfa, "Copiar código"), color = tema.texto) }
                        TextButton(onClick = onCompartir) { Text(textoApp(R.string.competir_fba5ba0a6d, "Compartir"), color = tema.texto) }
                    }
                }
            }
            OutlinedButton(
                onClick = onSalir,
                shape = RoundedCornerShape(if (tema.esTerminal || tema.esArcade) 0.dp else if (tema.esDiario || tema.esPlano) 6.dp else if (tema.esTicket) 10.dp else 20.dp),
                border = if (tema.esDiario || tema.esTicket || tema.esArcade || tema.esPlano) BorderStroke(1.5.dp, if (tema.esTicket) tema.ticketBorde else if (tema.esPlano) tema.planoBorde else tema.linea) else null,
                modifier = Modifier.fillMaxWidth(),
            ) { Text(textoApp(R.string.competir_6f6bb85a7b, "Salir de la sala")) }
        }
    }
    if (mostrarSelector) TemaSelectorSheet(
        temaElegido = temaPersonalizado.takeIf { seleccionTema == TemaSala.PERSONALIZADO },
        onSelect = { if (it != null) onTemaPersonalizado(it) else onSeleccionTema(TemaSala.SISTEMA); mostrarSelector = false },
        onDismiss = { mostrarSelector = false },
    )
}

@Composable
private fun TituloAjusteSala(titulo: String, icono: ImageVector) {
    val tema = LocalTemaApp.current
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Icon(icono, contentDescription = null, tint = if (LocalModoRetro.current) tema.texto else tema.acento)
        Text(titulo, color = tema.texto, fontSize = 19.sp, fontWeight = FontWeight.Bold)
    }
}
