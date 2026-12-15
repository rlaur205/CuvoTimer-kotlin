package org.example.project.ui.competencia

import org.example.project.R
import org.example.project.platform.textoApp
import org.example.project.ui.arcade.ArcadeEncabezadoPellet
import org.example.project.ui.arcade.arcadeAmarillo
import org.example.project.ui.arcade.arcadeCian
import org.example.project.ui.arcade.arcadeSuperficieProfunda
import org.example.project.ui.arcade.arcadeTextoContraste
import org.example.project.ui.arcade.arcadeVerde
import org.example.project.ui.arcade.placaPixelArcade
import org.example.project.theme.FuentePlano
import org.example.project.theme.FuenteTicket
import org.example.project.ui.plano.CotaSeccionPlano
import org.example.project.ui.plano.PlanoDivisorTecnico
import org.example.project.ui.plano.placaChaflanPlano
import org.example.project.ui.plano.planoAmarillo
import org.example.project.ui.plano.planoBorde
import org.example.project.ui.plano.planoCian
import org.example.project.ui.plano.planoEsmeralda
import org.example.project.ui.plano.planoSuperficieProfunda
import org.example.project.ui.plano.planoTextoContraste
import org.example.project.ui.ticket.TicketDivisorPunteado
import org.example.project.ui.ticket.TicketSeparadorCorte
import org.example.project.ui.ticket.tarjetaBoletoCine
import org.example.project.ui.ticket.ticketBorde
import org.example.project.ui.ticket.ticketCoral
import org.example.project.ui.ticket.ticketIndigo
import org.example.project.ui.ticket.ticketOro
import org.example.project.ui.ticket.ticketSombra
import org.example.project.ui.ticket.ticketTalon
import org.example.project.ui.ticket.ticketTeal
import org.example.project.ui.ticket.ticketTextoContraste
import org.example.project.ui.plumon.marcoPlumon
import org.example.project.ui.plumon.divisorPlumon
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Icon
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.semantics.Role
import org.example.project.model.ConfiguracionCompetencia
import org.example.project.model.parsearMetaCompetencia
import org.example.project.theme.LocalTemaApp
import org.example.project.theme.familiaTitulos
import org.example.project.theme.LocalMonoFont
import org.example.project.ui.icons.AppIcons
import org.example.project.ui.components.AdaptiveActionButton
import org.example.project.ui.components.AdaptiveSegmentedControl
import org.example.project.ui.diario.DiarioEncabezadoSeccion
import org.example.project.ui.diario.diarioBermellon
import org.example.project.ui.diario.diarioCobalto
import org.example.project.ui.diario.diarioEsmeralda
import org.example.project.ui.diario.diarioOcre
import org.example.project.ui.diario.diarioTextoSobreOcre
import org.example.project.ui.diario.diarioTextoSobreTinta
import org.example.project.ui.components.AdaptiveCard
import org.example.project.ui.components.BrutalCard
import org.example.project.ui.terminal.TerminalPaneHeader
import org.example.project.ui.terminal.terminalDivisorSuave
import org.example.project.ui.terminal.terminalOro

private fun finalidadMeta(nombres: List<String>, indice: Int): String =
    if (indice == nombres.lastIndex) textoApp(R.string.competir_a26416b0e2, "Para ganar la final") else when (nombres[indice + 1]) {
        "Segunda ronda" -> textoApp(R.string.competir_f6ed2750bd, "Para pasar a la segunda ronda")
        "Semifinal" -> textoApp(R.string.competir_c66275e9e5, "Para pasar a la semifinal")
        else -> textoApp(R.string.competir_e33962248e, "Para pasar a la final")
    }

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun ConfiguracionCompetenciaScreen(onIniciar: (ConfiguracionCompetencia) -> Unit, modifier: Modifier = Modifier) {
    val tema = LocalTemaApp.current
    val foco = LocalFocusManager.current
    var categoria by remember { mutableStateOf("3x3") }
    var cantidad by remember { mutableIntStateOf(3) }
    val entradas = remember { mutableStateMapOf<String, String>() }
    var error by remember { mutableStateOf(false) }
    var menu by remember { mutableStateOf(false) }
    val nombres = ConfiguracionCompetencia.nombresRondas(cantidad)
    val seleccion = remember(tema.texto) {
        TextSelectionColors(handleColor = tema.texto, backgroundColor = tema.texto.copy(alpha = 0.25f))
    }

    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        BloqueConfiguracion(textoApp(R.string.competir_624c6b241d, "Categoría"), tema.retroLila) {
            Column(Modifier.padding(horizontal = 12.dp, vertical = 4.dp)) {
                Box {
                    Row(
                        Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable { menu = true }.padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (!tema.esRetro && !tema.esHorizonte) {
                            Text(textoApp(R.string.competir_624c6b241d, "Categoría"), Modifier.weight(1f), color = tema.texto, style = MaterialTheme.typography.bodyLarge)
                        }
                        Text(categoria, color = if (tema.esRetro) tema.texto else tema.acento, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Normal)
                        CompositionLocalProvider(LocalContentColor provides if (tema.esRetro) tema.texto else tema.acento) {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = menu)
                        }
                    }
                    DropdownMenu(
                        expanded = menu,
                        onDismissRequest = { menu = false },
                        shape = RoundedCornerShape(if (tema.esTerminal || tema.esArcade) 0.dp else if (tema.esPlano) 6.dp else if (tema.esDiario) 8.dp else if (tema.esTicket) 12.dp else 12.dp),
                        containerColor = tema.superficie,
                        shadowElevation = if (tema.esTerminal || tema.esDiario || tema.esTicket || tema.esArcade || tema.esPlano) 0.dp else 8.dp,
                        border = when {
                            tema.esTerminal -> BorderStroke(1.dp, tema.linea)
                            tema.esDiario -> BorderStroke(1.5.dp, tema.linea.copy(alpha = 0.72f))
                            tema.esTicket -> BorderStroke(1.25.dp, tema.ticketBorde)
                            tema.esPlano -> BorderStroke(1.3.dp, tema.planoBorde)
                            tema.esArcade -> BorderStroke(2.dp, tema.linea)
                            else -> null
                        },
                    ) {
                        ConfiguracionCompetencia.categorias.forEach { opcion ->
                            DropdownMenuItem(text = { Text(opcion) }, onClick = { categoria = opcion; menu = false })
                        }
                    }
                }
                if (tema.esPlumon) Box(Modifier.fillMaxWidth().height(9.dp).divisorPlumon(tema.linea, 413))
                Row(Modifier.fillMaxWidth().padding(start = 8.dp, end = 8.dp, bottom = 10.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(textoApp(R.string.competir_db2a3791ec, "Formato"), color = tema.texto, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Normal)
                    Text(ConfiguracionCompetencia(categoria, List(cantidad) { 100L }).formato.titulo, color = tema.texto, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Normal)
                }
            }
        }
        BloqueConfiguracion(textoApp(R.string.competir_006d62764c, "Rondas"), tema.retroAmarillo) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (tema.esTerminal) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .height(40.dp)
                            .background(tema.superficie)
                            .border(1.dp, tema.linea)
                            .selectableGroup(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        (1..4).forEachIndexed { idx, numero ->
                            if (idx > 0) Box(Modifier.width(1.dp).fillMaxHeight().background(tema.terminalDivisorSuave))
                            val activo = cantidad == numero
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .background(if (activo) tema.fondo else tema.superficie)
                                    .drawBehind {
                                        if (activo) drawRect(color = tema.acento, size = Size(size.width, 2.dp.toPx()))
                                    }
                                    .selectable(selected = activo, role = Role.RadioButton) { cantidad = numero },
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    "$numero",
                                    color = if (activo) tema.acento else tema.textoSecundario,
                                    fontFamily = LocalMonoFont.current,
                                    fontWeight = if (activo) FontWeight.Bold else FontWeight.Medium,
                                )
                            }
                        }
                    }
                } else if (tema.esDiario || tema.esTicket || tema.esPlano) {
                    AdaptiveSegmentedControl(
                        items = (1..4).toList(),
                        selected = cantidad,
                        onSelect = { cantidad = it },
                        modifier = Modifier.fillMaxWidth().selectableGroup(),
                    ) { numero, activo ->
                        Text(
                            "$numero",
                            color = when {
                                tema.esTicket && activo -> tema.ticketTextoContraste(tema.ticketIndigo)
                                tema.esTicket -> tema.texto
                                tema.esPlano && activo -> tema.planoTextoContraste(tema.planoCian)
                                tema.esPlano -> tema.texto
                                activo -> tema.diarioTextoSobreTinta
                                else -> tema.texto
                            },
                            fontFamily = if (tema.esTicket) FuenteTicket else if (tema.esPlano) FuentePlano else FontFamily.Serif,
                            fontWeight = FontWeight.Black,
                        )
                    }
                } else {
                Row(
                    Modifier.fillMaxWidth().selectableGroup().then(
                        if (tema.esRetro || tema.esPlumon) Modifier
                        else Modifier.background(tema.texto.copy(alpha = 0.08f), RoundedCornerShape(50)),
                    ),
                    horizontalArrangement = if (tema.esRetro || tema.esPlumon) Arrangement.spacedBy(6.dp) else Arrangement.Start,
                ) {
                    (1..4).forEach { numero ->
                        val activo = cantidad == numero
                        if (tema.esRetro) FilterChip(
                            selected = activo,
                            onClick = { cantidad = numero },
                            modifier = Modifier.weight(1f),
                            label = { Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { Text("$numero") } },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = tema.superficie,
                                labelColor = tema.texto,
                                selectedContainerColor = tema.rellenoInvertido,
                                selectedLabelColor = tema.textoInvertido,
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true, selected = activo,
                                borderColor = tema.linea, selectedBorderColor = tema.rellenoInvertido,
                            ),
                        ) else Box(
                            Modifier.weight(1f).padding(2.dp).height(38.dp)
                                .background(if (activo) tema.superficie else Color.Transparent, RoundedCornerShape(50))
                                .then(if (tema.esPlumon) Modifier.marcoPlumon(if (activo) tema.acento else tema.linea, if (activo) 2.3.dp else 1.3.dp, 9.dp) else Modifier)
                                .selectable(selected = activo, role = Role.RadioButton) { cantidad = numero },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("$numero", color = if (activo && tema.esPlumon) tema.acento else tema.texto, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
                }
                if (tema.esPlumon) Box(Modifier.fillMaxWidth().height(9.dp).divisorPlumon(tema.linea, 427))
                Text(nombres.joinToString(" · ") { nombreRonda(it) }, color = tema.textoSecundario, style = MaterialTheme.typography.bodySmall)
            }
        }
        BloqueConfiguracion(textoApp(R.string.competir_01de4b2dd1, "Metas en segundos"), tema.retroMenta) {
            Column(Modifier.padding(horizontal = 12.dp, vertical = 4.dp)) {
                CompositionLocalProvider(LocalTextSelectionColors provides seleccion) {
                    nombres.forEachIndexed { i, _ ->
                        val finalidad = finalidadMeta(nombres, i)
                        Row(Modifier.fillMaxWidth().heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(finalidad, modifier = Modifier.weight(1f), color = tema.texto, style = if (tema.esRetro) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Normal)
                            BasicTextField(
                                value = entradas[finalidad].orEmpty(),
                                onValueChange = { entradas[finalidad] = it; error = false },
                                modifier = Modifier.widthIn(min = 76.dp, max = 110.dp).semantics { contentDescription = finalidad },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyLarge.copy(color = tema.texto, textAlign = TextAlign.End, fontWeight = FontWeight.Normal),
                                cursorBrush = SolidColor(tema.texto),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = if (i == nombres.lastIndex) ImeAction.Done else ImeAction.Next),
                                keyboardActions = KeyboardActions(onNext = { foco.moveFocus(FocusDirection.Next) }, onDone = { foco.clearFocus() }),
                                decorationBox = { campo ->
                                    Box(
                                        Modifier.fillMaxWidth()
                                            .heightIn(min = if (tema.esPlumon) 39.dp else 44.dp)
                                            .then(
                                                when {
                                                    tema.esPlumon -> Modifier.marcoPlumon(tema.linea, 1.6.dp, 12.dp)
                                                    tema.esTerminal -> Modifier.background(tema.fondo).border(1.dp, tema.linea).padding(horizontal = 8.dp)
                                                    tema.esDiario -> Modifier.background(tema.fondo, RoundedCornerShape(6.dp)).border(1.2.dp, tema.linea.copy(alpha = 0.65f), RoundedCornerShape(6.dp)).padding(horizontal = 8.dp)
                                                    tema.esTicket -> Modifier.tarjetaBoletoCine(tema.ticketTalon, tema.ticketBorde, tema.ticketSombra, muesca = 3.dp).padding(horizontal = 10.dp)
                                                    tema.esPlano -> Modifier.placaChaflanPlano(tema.planoSuperficieProfunda, tema.planoBorde, chaflan = 5.dp, grosorBorde = 1.3.dp).padding(horizontal = 10.dp)
                                                    tema.esArcade -> Modifier.placaPixelArcade(tema.arcadeSuperficieProfunda, tema.linea, paso = 2.8.dp).padding(horizontal = 10.dp)
                                                    else -> Modifier
                                                },
                                            )
                                            .padding(end = if (tema.esPlumon) 10.dp else 0.dp),
                                        contentAlignment = Alignment.CenterEnd,
                                    ) {
                                        if (entradas[finalidad].isNullOrEmpty()) Text("0.00", color = tema.textoSecundario, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.End)
                                        campo()
                                    }
                                },
                            )
                        }
                        if (i < nombres.lastIndex) {
                            if (tema.esPlumon) Box(Modifier.fillMaxWidth().height(9.dp).divisorPlumon(tema.linea, 440 + i))
                            else if (tema.esTicket) TicketDivisorPunteado()
                            else if (tema.esPlano) PlanoDivisorTecnico()
                            else if (!tema.esRetro) HorizontalDivider(color = tema.linea, thickness = 1.dp)
                        }
                    }
                }
            }
        }
        if (error) Text(textoApp(R.string.competir_9484ea122b, "Escribe una meta positiva por ronda con hasta dos decimales."), color = if (tema.esRetro && !tema.esOscuro) Color(0xFF9B1C1C) else MaterialTheme.colorScheme.error)
        val iniciar = {
            foco.clearFocus()
            val metas = nombres.indices.mapNotNull { parsearMetaCompetencia(entradas[finalidadMeta(nombres, it)].orEmpty()) }
            if (metas.size == cantidad) {
                val configuracion = ConfiguracionCompetencia(categoria, metas)
                if (configuracion.esValida) onIniciar(configuracion) else error = true
            } else error = true
        }
        if (tema.esRetro) {
            BrutalCard(radius = 12.dp, containerColor = tema.retroLima, onClick = iniciar) {
                Row(Modifier.fillMaxWidth().heightIn(min = 48.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    Icon(AppIcons.Play, contentDescription = null, tint = tema.retroTintaOscura, modifier = Modifier.size(18.dp))
                    Text("  " + textoApp(R.string.competir_iniciar_competencia, "Iniciar competencia"), color = tema.retroTintaOscura, fontFamily = LocalMonoFont.current, fontWeight = FontWeight.Bold)
                }
            }
        } else if (tema.esPlumon) {
            Row(Modifier.fillMaxWidth().marcoPlumon(tema.acento, 2.dp).clickable(onClick = iniciar).heightIn(min = 48.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                Icon(AppIcons.Play, contentDescription = null, tint = tema.acento, modifier = Modifier.size(18.dp))
                Text("  " + textoApp(R.string.competir_iniciar_competencia, "Iniciar competencia"), color = tema.acento, fontWeight = FontWeight.Bold)
            }
        } else if (tema.esTerminal || tema.esDiario || tema.esTicket || tema.esArcade || tema.esPlano) {
            val btnBg = when {
                tema.esDiario -> tema.diarioBermellon
                tema.esTicket -> tema.ticketCoral
                tema.esArcade -> tema.arcadeAmarillo
                tema.esPlano -> tema.planoCian
                else -> tema.acento
            }
            AdaptiveActionButton(
                texto = textoApp(R.string.competir_iniciar_competencia, "Iniciar competencia"),
                onClick = iniciar,
                containerColor = btnBg,
                textColor = when {
                    tema.esDiario -> tema.diarioTextoSobreTinta
                    tema.esTicket -> tema.ticketTextoContraste(btnBg)
                    tema.esArcade -> tema.arcadeTextoContraste(btnBg)
                    tema.esPlano -> tema.planoTextoContraste(btnBg)
                    else -> tema.textoSobreAcento
                },
            )
        } else if (tema.esHorizonte) {
            Row(
                Modifier.fillMaxWidth().background(tema.acento, RoundedCornerShape(10.dp))
                    .clickable(onClick = iniciar).heightIn(min = 48.dp),
                horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(AppIcons.Play, contentDescription = null, tint = tema.textoSobreAcento, modifier = Modifier.size(18.dp))
                Text("  " + textoApp(R.string.competir_iniciar_competencia, "Iniciar competencia"), color = tema.textoSobreAcento, fontWeight = FontWeight.Bold)
            }
        } else {
            AdaptiveCard(radius = 24.dp) {
                Box(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp).background(tema.acento, RoundedCornerShape(50)).clickable(onClick = iniciar).heightIn(min = 42.dp), contentAlignment = Alignment.Center) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(AppIcons.Play, contentDescription = null, tint = tema.textoSobreAcento, modifier = Modifier.size(18.dp))
                        Text("  " + textoApp(R.string.competir_iniciar_competencia, "Iniciar competencia"), color = tema.textoSobreAcento, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun BloqueConfiguracion(titulo: String, colorTag: Color, contenido: @Composable ColumnScope.() -> Unit) {
    val tema = LocalTemaApp.current
    Column(verticalArrangement = Arrangement.spacedBy(if (tema.esTerminal) 0.dp else 8.dp)) {
        if (tema.esTerminal) {
            TerminalPaneHeader(titulo, acento = tema.terminalOro)
            AdaptiveCard(radius = 0.dp, content = contenido)
            return@Column
        }
        if (tema.esDiario) {
            val acentoDiario = when (colorTag) {
                tema.retroLila -> tema.diarioCobalto
                tema.retroAmarillo -> tema.diarioOcre
                else -> tema.diarioEsmeralda
            }
            DiarioEncabezadoSeccion(
                titulo = titulo,
                colorAcento = acentoDiario,
                colorTextoTab = if (acentoDiario == tema.diarioOcre) tema.diarioTextoSobreOcre else tema.diarioTextoSobreTinta,
            )
            AdaptiveCard(radius = 8.dp, content = contenido)
            return@Column
        }
        if (tema.esTicket) {
            val acentoTicket = when (colorTag) {
                tema.retroLila -> tema.ticketIndigo
                tema.retroAmarillo -> tema.ticketOro
                else -> tema.ticketTeal
            }
            TicketSeparadorCorte(
                titulo = titulo,
                colorAcento = acentoTicket,
            )
            AdaptiveCard(radius = 12.dp, content = contenido)
            return@Column
        }
        if (tema.esPlano) {
            val acentoPlano = when (colorTag) {
                tema.retroLila -> tema.planoCian
                tema.retroAmarillo -> tema.planoAmarillo
                else -> tema.planoEsmeralda
            }
            CotaSeccionPlano(
                titulo = titulo,
                colorAcento = acentoPlano,
            )
            AdaptiveCard(radius = 6.dp, content = contenido)
            return@Column
        }
        if (tema.esArcade) {
            val acentoArcade = when (colorTag) {
                tema.retroLila -> tema.arcadeCian
                tema.retroAmarillo -> tema.arcadeAmarillo
                else -> tema.arcadeVerde
            }
            ArcadeEncabezadoPellet(
                titulo = titulo,
                colorAcento = acentoArcade,
                colorTexto = tema.arcadeTextoContraste(acentoArcade),
            )
            AdaptiveCard(radius = 0.dp, content = contenido)
            return@Column
        }
        if (tema.esRetro) {
            Text(titulo, modifier = Modifier.background(colorTag, RoundedCornerShape(8.dp)).border(1.5.dp, tema.bordeBrutal, RoundedCornerShape(8.dp)).padding(horizontal = 8.dp, vertical = 3.dp), color = tema.retroTintaOscura, fontFamily = LocalMonoFont.current, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 0.5.sp)
        } else if (tema.esHorizonte) {
            Text(titulo.uppercase(), Modifier.padding(start = 2.dp, top = 5.dp), color = tema.textoSecundario,
                fontSize = 12.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp)
        } else {
            Text(titulo, Modifier.padding(start = if (tema.esPlumon) 2.dp else 20.dp, top = 8.dp),
                color = tema.texto, fontFamily = tema.familiaTitulos, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        }
        if (tema.esPlumon) Column(Modifier.fillMaxWidth().marcoPlumon(tema.texto, 3.dp, 12.dp), content = contenido)
        else AdaptiveCard(radius = if (tema.esRetro) 16.dp else if (tema.esHorizonte) 10.dp else 24.dp, content = contenido)
    }
}
