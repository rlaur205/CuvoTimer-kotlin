package org.example.project.ui.sesiones

import org.example.project.ui.plumon.marcoPlumon

import org.example.project.R
import org.example.project.platform.textoApp
import org.example.project.ui.components.EncabezadoClasico
import org.example.project.ui.components.escalaBotonSuperior
import org.example.project.ui.components.tituloCriterio
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.text.font.FontFamily

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.model.CriterioSesiones
import org.example.project.model.OrdenLista
import org.example.project.model.Sesion
import org.example.project.theme.LocalModoRetro
import org.example.project.theme.LocalMonoFont
import org.example.project.theme.familiaTitulos
import org.example.project.theme.pesoTituloPantalla
import org.example.project.theme.tamanoTituloPantalla
import org.example.project.ui.plumon.trazoPlumon
import org.example.project.ui.plumon.divisorPlumon
import org.example.project.theme.FuenteArcade
import org.example.project.theme.FuenteTicket
import org.example.project.theme.LocalTemaApp
import org.example.project.theme.TemaApp
import org.example.project.theme.TemaVisual
import org.example.project.ui.arcade.ArcadeBotonPixelCircular
import org.example.project.ui.arcade.ArcadeEtiquetaPixel
import org.example.project.ui.arcade.ArcadeTopHeader
import org.example.project.ui.arcade.arcadeAmarillo
import org.example.project.ui.arcade.arcadeParAcento
import org.example.project.ui.arcade.arcadeSombra
import org.example.project.ui.arcade.arcadeSuperficieProfunda
import org.example.project.ui.arcade.arcadeTextoContraste
import org.example.project.ui.arcade.arcadeVerde
import org.example.project.ui.arcade.fondoArcade
import org.example.project.ui.arcade.marcoPixelArcade
import org.example.project.ui.components.AdaptiveIconButton
import org.example.project.ui.components.BrutalIconButton
import org.example.project.ui.components.BrutalPillTag
import org.example.project.ui.components.MenuOrden
import org.example.project.ui.components.MotionSpecs
import org.example.project.ui.components.PreviewSampleData
import org.example.project.ui.components.TimeCuberTheme
import org.example.project.ui.components.rememberBrutalPressOffset
import org.example.project.ui.diario.DiarioEtiquetaImpresa
import org.example.project.ui.diario.DiarioSelloPrensa
import org.example.project.ui.diario.DiarioTopMasthead
import org.example.project.ui.diario.diarioBermellon
import org.example.project.ui.diario.diarioEsmeralda
import org.example.project.ui.diario.diarioEsmeraldaFondo
import org.example.project.ui.diario.diarioOcre
import org.example.project.ui.diario.diarioParAcento
import org.example.project.ui.diario.diarioTextoSobreOcre
import org.example.project.ui.diario.diarioTextoSobreTinta
import org.example.project.ui.diario.fondoPapelDiario
import org.example.project.ui.diario.recortePrensaDiario
import org.example.project.ui.icons.AppIcons
import org.example.project.ui.icons.IconoPuzzle
import org.example.project.ui.terminal.TerminalToolbarButton
import org.example.project.ui.terminal.TerminalTopTabBar
import org.example.project.ui.terminal.terminalDivisorSuave
import org.example.project.ui.terminal.terminalElevado
import org.example.project.ui.terminal.terminalOro
import org.example.project.ui.ticket.TicketBotonIcono
import org.example.project.ui.ticket.TicketTopHeader
import org.example.project.ui.ticket.fondoTicket
import org.example.project.ui.ticket.tarjetaBoletoDosPartes
import org.example.project.ui.ticket.ticketBorde
import org.example.project.ui.ticket.ticketCoral
import org.example.project.ui.ticket.ticketIndigoFondo
import org.example.project.ui.ticket.ticketOro
import org.example.project.ui.ticket.ticketParAcento
import org.example.project.ui.ticket.ticketSombra
import org.example.project.ui.ticket.ticketTeal
import org.example.project.ui.ticket.ticketTextoContraste
import org.example.project.ui.plano.PlanoBotonHerramienta
import org.example.project.ui.plano.PlanoTopHeader
import org.example.project.ui.plano.fondoPlano
import org.example.project.ui.plano.placaChaflanPlano
import org.example.project.ui.plano.planoAmarillo
import org.example.project.ui.plano.planoBorde
import org.example.project.ui.plano.planoCapaColor
import org.example.project.ui.plano.planoCapaFondo
import org.example.project.ui.plano.planoCian
import org.example.project.ui.plano.planoHeroFondo
import org.example.project.theme.FuentePlano

@Composable
fun SesionesScreen(
    sesiones: List<Sesion>,
    idSesionActual: String,
    onSeleccionar: (Sesion) -> Unit,
    onCrear: (String, String) -> Boolean,
    onEliminar: (Sesion) -> Unit,
    modifier: Modifier = Modifier,
    ordenActual: OrdenLista<CriterioSesiones> = OrdenLista(CriterioSesiones.FECHA, true),
    onCambiarOrden: (CriterioSesiones) -> Unit = {},
    dockContentPadding: Dp = 0.dp,
) {
    val tema = LocalTemaApp.current
    val retro = LocalModoRetro.current
    var mostrarCrear by remember { mutableStateOf(false) }
    var sesionAEliminar by remember { mutableStateOf<Sesion?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .then(
                when {
                    tema.esDiario -> Modifier.fondoPapelDiario(tema)
                    tema.esArcade -> Modifier.fondoArcade(tema)
                    tema.esTicket -> Modifier.fondoTicket(tema)
                    tema.esPlano -> Modifier.fondoPlano(tema)
                    else -> Modifier
                },
            ),
    ) {
        if (retro) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = textoApp(R.string.practica_sesiones_c2c4a, "Sesiones"),
                        color = tema.texto,
                        fontSize = tema.tamanoTituloPantalla,
                    fontFamily = tema.familiaTitulos,
                        fontWeight = tema.pesoTituloPantalla,
                        letterSpacing = (-0.8).sp,
                    )
                    BrutalPillTag(
                        texto = "${sesiones.size}",
                        containerColor = tema.retroAmarillo,
                        textColor = tema.retroTintaOscura,
                        shadowX = 1.8.dp,
                        shadowY = 2.5.dp,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MenuOrden(
                        criterios = CriterioSesiones.entries,
                        ordenActual = ordenActual,
                        tituloCriterio = { tituloCriterio(it) },
                        onCambiarOrden = onCambiarOrden,
                        descripcionBoton = textoApp(R.string.practica_ordenar_sesiones_a4689, "Ordenar sesiones"),
                    )
                    BrutalIconButton(
                        icon = AppIcons.Plus,
                        contentDescription = textoApp(R.string.practica_nueva_sesion_96a92, "Nueva sesión"),
                        onClick = { mostrarCrear = true },
                        containerColor = tema.retroLima,
                        tint = tema.retroTintaOscura,
                    )
                }
            }
        } else if (tema.esHorizonte || tema.esPlumon) {
            val azulPlumon = if (tema.esOscuro) androidx.compose.ui.graphics.Color(0xFF60A5FA) else androidx.compose.ui.graphics.Color(0xFF1761D9)
            Row(
                modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(start = 18.dp, end = 18.dp, top = 17.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (tema.esPlumon) Box(Modifier.padding(end = 5.dp).size(5.dp, 25.dp).trazoPlumon(azulPlumon, 2.7.dp, vertical = true))
                Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    Text(textoApp(R.string.practica_sesiones_c2c4a, "Sesiones"), color = tema.texto,
                        fontFamily = tema.familiaTitulos, fontSize = tema.tamanoTituloPantalla, fontWeight = tema.pesoTituloPantalla,
                        modifier = Modifier.weight(1f, fill = false))
                    Spacer(Modifier.width(8.dp))
                    Text(sesiones.size.toString(), color = if (tema.esPlumon) azulPlumon else tema.acento, fontSize = 12.sp, fontWeight = tema.pesoTituloPantalla,
                        modifier = if (tema.esPlumon) Modifier else Modifier.clip(RoundedCornerShape(7.dp)).background(tema.superficie)
                            .border(1.dp, tema.linea, RoundedCornerShape(7.dp)).padding(horizontal = 8.dp, vertical = 3.dp))
                }
                Spacer(Modifier.width(8.dp))
                MenuOrden(CriterioSesiones.entries, ordenActual, { tituloCriterio(it) }, onCambiarOrden,
                    descripcionBoton = textoApp(R.string.practica_ordenar_sesiones_a4689, "Ordenar sesiones"),
                    tint = if (tema.esPlumon) tema.texto else if (tema.esOscuro) androidx.compose.ui.graphics.Color(0xFFD2C4FF) else androidx.compose.ui.graphics.Color(0xFF4D3494),
                    modifier = if (tema.esPlumon) Modifier.size(45.dp).marcoPlumon(tema.texto, 2.8.dp, 12.dp) else Modifier.clip(RoundedCornerShape(10.dp)).background(tema.superficie).border(1.dp, tema.linea, RoundedCornerShape(10.dp)))
                Spacer(Modifier.width(8.dp))
                AdaptiveIconButton(AppIcons.Plus, textoApp(R.string.practica_nueva_sesion_96a92, "Nueva sesión"),
                    { mostrarCrear = true }, tint = if (tema.esPlumon) azulPlumon else tema.textoSobreAcento,
                    modifier = if (tema.esPlumon) Modifier.size(45.dp).marcoPlumon(azulPlumon, 2.8.dp, 12.dp)
                    else Modifier.clip(RoundedCornerShape(10.dp)).background(tema.acento))
            }
        } else if (tema.esTerminal) {
            TerminalTopTabBar(
                titulo = textoApp(R.string.practica_sesiones_c2c4a, "Sesiones"),
                badge = "${sesiones.size}",
                badgeColor = tema.terminalOro,
                trailing = {
                    MenuOrden(
                        criterios = CriterioSesiones.entries,
                        ordenActual = ordenActual,
                        tituloCriterio = { tituloCriterio(it) },
                        onCambiarOrden = onCambiarOrden,
                        descripcionBoton = textoApp(R.string.practica_ordenar_sesiones_a4689, "Ordenar sesiones"),
                        tint = tema.terminalOro,
                    )
                    Box(Modifier.width(1.dp).height(46.dp).background(tema.linea))
                    TerminalToolbarButton(
                        icon = AppIcons.Plus,
                        contentDescription = textoApp(R.string.practica_nueva_sesion_96a92, "Nueva sesión"),
                        onClick = { mostrarCrear = true },
                        tint = tema.acento,
                    )
                },
            )
        } else if (tema.esDiario) {
            DiarioTopMasthead(
                titulo = textoApp(R.string.practica_sesiones_c2c4a, "Sesiones"),
                subtitulo = "${sesiones.size} ${textoApp(R.string.practica_sesiones_c2c4a, "Sesiones").lowercase()}",
                trailing = {
                    MenuOrden(
                        criterios = CriterioSesiones.entries,
                        ordenActual = ordenActual,
                        tituloCriterio = { tituloCriterio(it) },
                        onCambiarOrden = onCambiarOrden,
                        descripcionBoton = textoApp(R.string.practica_ordenar_sesiones_a4689, "Ordenar sesiones"),
                        tint = tema.diarioOcre,
                    )
                    DiarioSelloPrensa(
                        icon = AppIcons.Plus,
                        contentDescription = textoApp(R.string.practica_nueva_sesion_96a92, "Nueva sesión"),
                        tint = tema.diarioEsmeralda,
                        fillColor = tema.diarioEsmeraldaFondo,
                        onClick = { mostrarCrear = true },
                    )
                },
            )
        } else if (tema.esArcade) {
            ArcadeTopHeader(
                titulo = textoApp(R.string.practica_sesiones_c2c4a, "Sesiones"),
                subtitulo = "${sesiones.size} ${textoApp(R.string.practica_sesiones_c2c4a, "Sesiones").lowercase()}",
                trailing = {
                    MenuOrden(
                        criterios = CriterioSesiones.entries,
                        ordenActual = ordenActual,
                        tituloCriterio = { tituloCriterio(it) },
                        onCambiarOrden = onCambiarOrden,
                        descripcionBoton = textoApp(R.string.practica_ordenar_sesiones_a4689, "Ordenar sesiones"),
                        tint = tema.arcadeAmarillo,
                    )
                    ArcadeBotonPixelCircular(
                        icon = AppIcons.Plus,
                        contentDescription = textoApp(R.string.practica_nueva_sesion_96a92, "Nueva sesión"),
                        colorBoton = tema.arcadeVerde,
                        colorIcono = tema.arcadeTextoContraste(tema.arcadeVerde),
                        onClick = { mostrarCrear = true },
                    )
                },
            )
        } else if (tema.esTicket) {
            TicketTopHeader(
                titulo = textoApp(R.string.practica_sesiones_c2c4a, "Sesiones"),
                subtitulo = "${sesiones.size} ${textoApp(R.string.practica_sesiones_c2c4a, "Sesiones").lowercase()}",
                trailing = {
                    MenuOrden(
                        criterios = CriterioSesiones.entries,
                        ordenActual = ordenActual,
                        tituloCriterio = { tituloCriterio(it) },
                        onCambiarOrden = onCambiarOrden,
                        descripcionBoton = textoApp(R.string.practica_ordenar_sesiones_a4689, "Ordenar sesiones"),
                        tint = tema.ticketOro,
                    )
                    TicketBotonIcono(
                        icon = AppIcons.Plus,
                        contentDescription = textoApp(R.string.practica_nueva_sesion_96a92, "Nueva sesión"),
                        containerColor = tema.ticketTeal,
                        tint = tema.ticketTextoContraste(tema.ticketTeal),
                        onClick = { mostrarCrear = true },
                    )
                },
            )
        } else if (tema.esPlano) {
            PlanoTopHeader(
                titulo = textoApp(R.string.practica_sesiones_c2c4a, "Sesiones"),
                subtitulo = "${sesiones.size} ${textoApp(R.string.practica_sesiones_c2c4a, "Sesiones").lowercase()}",
                trailing = {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        MenuOrden(
                            criterios = CriterioSesiones.entries,
                            ordenActual = ordenActual,
                            tituloCriterio = { tituloCriterio(it) },
                            onCambiarOrden = onCambiarOrden,
                            descripcionBoton = textoApp(R.string.practica_ordenar_sesiones_a4689, "Ordenar sesiones"),
                            tint = tema.planoAmarillo,
                        )
                        PlanoBotonHerramienta(
                            icon = AppIcons.Plus,
                            contentDescription = textoApp(R.string.practica_nueva_sesion_96a92, "Nueva sesión"),
                            colorAcento = tema.planoCian,
                            enabled = true,
                            onClick = { mostrarCrear = true },
                        )
                    }
                },
            )
        } else {
            EncabezadoClasico(textoApp(R.string.practica_sesiones_c2c4a, "Sesiones")) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(24.dp))
                        .background(tema.superficie.copy(alpha = 0.65f))
                        .border(1.dp, tema.linea.copy(alpha = 0.7f), RoundedCornerShape(24.dp)),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MenuOrden(
                        criterios = CriterioSesiones.entries,
                        ordenActual = ordenActual,
                        tituloCriterio = { tituloCriterio(it) },
                        onCambiarOrden = onCambiarOrden,
                        descripcionBoton = textoApp(R.string.practica_ordenar_sesiones_a4689, "Ordenar sesiones"),
                        tint = tema.acento,
                        escala = tema.escalaBotonSuperior,
                    )
                    AdaptiveIconButton(
                        icon = AppIcons.Plus,
                        contentDescription = textoApp(R.string.practica_nueva_sesion_96a92, "Nueva sesión"),
                        onClick = { mostrarCrear = true },
                        tint = tema.acento,
                        escala = tema.escalaBotonSuperior,
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = if (tema.esTerminal || tema.esDiario || tema.esArcade || tema.esTicket) {
                PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 12.dp + dockContentPadding)
            } else {
                PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 8.dp + dockContentPadding)
            },
            verticalArrangement = Arrangement.spacedBy(if (retro || tema.esHorizonte) 12.dp else if (tema.esTerminal || tema.esDiario || tema.esArcade || tema.esTicket) 10.dp else 0.dp),
        ) {
            itemsIndexed(sesiones, key = { _, s -> s.id }) { index, sesion ->
                val seleccionada = sesion.id == idSesionActual
                val itemAnim = Modifier.animateItem(
                    fadeInSpec = tween(220),
                    placementSpec = MotionSpecs.smoothSpring(),
                    fadeOutSpec = tween(180),
                )
                if (retro) {
                    SesionRowRetroCard(
                        sesion = sesion,
                        seleccionada = seleccionada,
                        onClick = { onSeleccionar(sesion) },
                        onLongClick = { sesionAEliminar = sesion },
                        modifier = itemAnim,
                    )
                } else if (tema.esDiario) {
                    SesionRowDiarioCard(
                        sesion = sesion,
                        indice = index,
                        seleccionada = seleccionada,
                        onClick = { onSeleccionar(sesion) },
                        onLongClick = { sesionAEliminar = sesion },
                        modifier = itemAnim,
                    )
                } else if (tema.esArcade) {
                    SesionRowArcadeCard(
                        sesion = sesion,
                        indice = index,
                        seleccionada = seleccionada,
                        onClick = { onSeleccionar(sesion) },
                        onLongClick = { sesionAEliminar = sesion },
                        modifier = itemAnim,
                    )
                } else if (tema.esTicket) {
                    SesionRowTicketCard(
                        sesion = sesion,
                        indice = index,
                        seleccionada = seleccionada,
                        onClick = { onSeleccionar(sesion) },
                        onLongClick = { sesionAEliminar = sesion },
                        modifier = itemAnim,
                    )
                } else if (tema.esPlano) {
                    SesionRowPlanoCard(
                        sesion = sesion,
                        indice = index,
                        seleccionada = seleccionada,
                        onClick = { onSeleccionar(sesion) },
                        onLongClick = { sesionAEliminar = sesion },
                        modifier = itemAnim,
                    )
                } else if (tema.esTerminal) {
                    SesionRowTerminal(
                        sesion = sesion,
                        seleccionada = seleccionada,
                        ultima = index == sesiones.lastIndex,
                        onClick = { onSeleccionar(sesion) },
                        onLongClick = { sesionAEliminar = sesion },
                        modifier = itemAnim,
                    )
                } else {
                    SesionRowNormalCard(
                        sesion = sesion,
                        seleccionada = seleccionada,
                        onClick = { onSeleccionar(sesion) },
                        onLongClick = { sesionAEliminar = sesion },
                        modifier = itemAnim,
                        primera = tema.esHorizonte || index == 0,
                        ultima = tema.esHorizonte || index == sesiones.lastIndex,
                    )
                }
            }
        }
    }

    if (mostrarCrear) {
        CrearSesionSheet(onCrear = onCrear, onDismiss = { mostrarCrear = false })
    }

    val objetivoEliminar = sesionAEliminar
    if (objetivoEliminar != null) {
        if (sesiones.size <= 1) {
            AlertDialog(
                onDismissRequest = { sesionAEliminar = null },
                shape = RoundedCornerShape(if (tema.esTerminal || tema.esArcade) 0.dp else if (tema.esPlano) 6.dp else if (tema.esDiario) 12.dp else if (tema.esTicket) 14.dp else 28.dp),
                containerColor = tema.superficie,
                titleContentColor = tema.texto,
                textContentColor = tema.textoSecundario,
                title = {
                    Text(
                        if (retro || tema.esArcade || tema.esTicket || tema.esPlano) textoApp(R.string.practica_no_se_puede_eliminar_dc1a0, "No se puede eliminar").uppercase() else textoApp(R.string.practica_no_se_puede_eliminar_dc1a0, "No se puede eliminar"),
                        fontFamily = if (tema.esArcade) FuenteArcade else if (tema.esTicket) FuenteTicket else if (tema.esPlano) FuentePlano else FontFamily.Default,
                        fontWeight = FontWeight.Bold,
                    )
                },
                text = { Text(textoApp(R.string.practica_debe_quedar_al_menos_una_sesion_en_la_lista_44d66, "Debe quedar al menos una sesión en la lista.")) },
                confirmButton = {
                    TextButton(onClick = { sesionAEliminar = null }) {
                        Text(
                            if (retro || tema.esArcade || tema.esTicket || tema.esPlano) textoApp(R.string.practica_aceptar_d1cdc, "Aceptar").uppercase() else textoApp(R.string.practica_aceptar_d1cdc, "Aceptar"),
                            color = tema.acento,
                            fontFamily = if (tema.esArcade) FuenteArcade else if (tema.esTicket) FuenteTicket else if (tema.esPlano) FuentePlano else FontFamily.Default,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                },
            )
        } else {
            AlertDialog(
                onDismissRequest = { sesionAEliminar = null },
                shape = RoundedCornerShape(if (tema.esTerminal || tema.esArcade) 0.dp else if (tema.esPlano) 6.dp else if (tema.esDiario) 12.dp else if (tema.esTicket) 14.dp else 28.dp),
                containerColor = tema.superficie,
                titleContentColor = tema.texto,
                textContentColor = tema.textoSecundario,
                title = {
                    Text(
                        if (retro || tema.esArcade || tema.esTicket || tema.esPlano) textoApp(R.string.practica_eliminar_sesion_03f6a, "Eliminar sesión").uppercase() else textoApp(R.string.practica_eliminar_sesion_03f6a, "Eliminar sesión"),
                        fontFamily = if (tema.esArcade) FuenteArcade else if (tema.esTicket) FuenteTicket else if (tema.esPlano) FuentePlano else FontFamily.Default,
                        fontWeight = FontWeight.Bold,
                    )
                },
                text = { Text(textoApp(R.string.practica_seguro_que_deseas_eliminar_1_s_2_s_eecb3, "¿Seguro que deseas eliminar «%1\$s» (%2\$s)?", objetivoEliminar.nombre, objetivoEliminar.categoria)) },
                confirmButton = {
                    TextButton(
                        onClick = {
                            onEliminar(objetivoEliminar)
                            sesionAEliminar = null
                        },
                    ) {
                        Text(
                            if (retro || tema.esArcade || tema.esTicket || tema.esPlano) textoApp(R.string.practica_eliminar_5b5c9, "Eliminar").uppercase() else textoApp(R.string.practica_eliminar_5b5c9, "Eliminar"),
                            color = tema.colorPeligro,
                            fontFamily = if (tema.esArcade) FuenteArcade else if (tema.esTicket) FuenteTicket else if (tema.esPlano) FuentePlano else FontFamily.Default,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                },
                dismissButton = {
                    TextButton(onClick = { sesionAEliminar = null }) {
                        Text(
                            if (retro || tema.esArcade || tema.esTicket || tema.esPlano) textoApp(R.string.practica_cancelar_84760, "Cancelar").uppercase() else textoApp(R.string.practica_cancelar_84760, "Cancelar"),
                            color = tema.textoSecundario,
                            fontFamily = if (tema.esArcade) FuenteArcade else if (tema.esTicket) FuenteTicket else if (tema.esPlano) FuentePlano else FontFamily.Default,
                        )
                    }
                },
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SesionRowRetroCard(
    sesion: Sesion,
    seleccionada: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    val shape = RoundedCornerShape(22.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val (pressX, pressY) = rememberBrutalPressOffset(interactionSource, 2.dp, 3.5.dp)
    val animatedBadgeColor by animateColorAsState(
        targetValue = if (seleccionada) tema.retroCoral else tema.retroLila,
        animationSpec = MotionSpecs.colorTween(),
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(end = 2.dp, bottom = 3.5.dp)
            .drawBehind {
                val r = 22.dp.toPx()
                drawRoundRect(
                    color = tema.sombraBrutal,
                    topLeft = Offset(2.dp.toPx(), 3.5.dp.toPx()),
                    size = size,
                    cornerRadius = CornerRadius(r, r),
                )
            },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .offset(x = pressX, y = pressY)
                .clip(shape)
                .background(tema.superficie)
                .border(1.7.dp, tema.bordeBrutal, shape)
                .combinedClickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick,
                    onLongClick = onLongClick,
                )
                .padding(horizontal = 13.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            val badgeShape = RoundedCornerShape(14.dp)
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(badgeShape)
                    .background(animatedBadgeColor)
                    .border(1.6.dp, tema.bordeBrutal, badgeShape),
                contentAlignment = Alignment.Center,
            ) {
                IconoPuzzle(
                    categoria = sesion.categoria,
                    size = 30.dp,
                    tint = tema.retroTintaOscura,
                    multiplicadorTrazo = 1.35f,
                )
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = sesion.nombre,
                    color = tema.texto,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-0.3).sp,
                )
                Text(
                    text = pluralStringResource(R.plurals.practica_numero_resoluciones, sesion.tiempos.size, sesion.categoria, sesion.tiempos.size),
                    fontFamily = LocalMonoFont.current,
                    color = tema.texto.copy(alpha = 0.85f),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                )
            }

            AnimatedVisibility(
                visible = seleccionada,
                enter = scaleIn(MotionSpecs.bouncySpring()) + fadeIn(tween(150)),
                exit = scaleOut(tween(120)) + fadeOut(tween(120)),
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(9.dp))
                        .background(tema.retroCoral)
                        .border(1.5.dp, tema.bordeBrutal, RoundedCornerShape(9.dp))
                        .padding(horizontal = 9.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = textoApp(R.string.practica_activa_4303c, "ACTIVA"),
                        fontFamily = LocalMonoFont.current,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = tema.retroTintaOscura,
                        letterSpacing = 0.6.sp,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SesionRowNormalCard(
    sesion: Sesion,
    seleccionada: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
    primera: Boolean,
    ultima: Boolean,
) {
    val tema = LocalTemaApp.current
    val interactionSource = remember { MutableInteractionSource() }
    val iconTint by animateColorAsState(
        targetValue = when {
            tema.esPlumon && seleccionada -> if (tema.esOscuro) androidx.compose.ui.graphics.Color(0xFF60A5FA) else androidx.compose.ui.graphics.Color(0xFF1761D9)
            tema.esHorizonte -> tema.acento
            seleccionada -> tema.acento
            else -> tema.texto.copy(alpha = 0.85f)
        },
        animationSpec = MotionSpecs.colorTween(),
    )
    val shape = if (tema.esHorizonte) RoundedCornerShape(16.dp) else RoundedCornerShape(
        topStart = if (primera) 22.dp else 0.dp,
        topEnd = if (primera) 22.dp else 0.dp,
        bottomStart = if (ultima) 22.dp else 0.dp,
        bottomEnd = if (ultima) 22.dp else 0.dp,
    )

    Column(modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth()
                .then(if (tema.esPlumon) Modifier else Modifier.clip(shape).background(tema.superficie))
                .then(if (tema.esHorizonte) Modifier.border(1.dp, if (seleccionada) tema.acento else tema.linea, shape) else Modifier)
                .drawBehind {
                    if (!tema.esPlumon && !ultima) {
                        drawLine(
                            color = tema.linea,
                            start = Offset(64.dp.toPx(), size.height - 0.5.dp.toPx()),
                            end = Offset(size.width - 16.dp.toPx(), size.height - 0.5.dp.toPx()),
                            strokeWidth = 1.dp.toPx(),
                        )
                    }
                }
                .combinedClickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick,
                    onLongClick = onLongClick,
                )
                .padding(
                    horizontal = if (tema.esPlumon) 4.dp else 13.dp,
                    vertical = when {
                        tema.esPlumon -> 12.dp
                        tema.esHorizonte -> 13.dp
                        else -> 24.dp
                    },
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = if (tema.esPlumon) Modifier.size(46.dp).background(tema.fondo, RoundedCornerShape(12.dp))
                    .marcoPlumon(if (seleccionada) iconTint else tema.texto, if (seleccionada) 2.9.dp else 2.2.dp, 12.dp) else if (tema.esHorizonte) Modifier.size(48.dp).clip(RoundedCornerShape(12.dp))
                    .background(if (seleccionada) tema.acento else tema.acento.copy(alpha = .10f)) else Modifier,
                contentAlignment = Alignment.Center,
            ) {
                IconoPuzzle(categoria = sesion.categoria, size = if (tema.esHorizonte || tema.esPlumon) 27.dp else 34.dp,
                    tint = if (tema.esHorizonte && seleccionada) tema.textoSobreAcento else iconTint, multiplicadorTrazo = 1.35f)
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(sesion.nombre, color = tema.texto, fontFamily = tema.familiaTitulos, fontSize = when { tema.esPlumon -> 24.sp; tema.esHorizonte -> 23.sp; else -> 20.sp },
                        fontWeight = if (tema.esHorizonte || tema.esPlumon) FontWeight.Bold else FontWeight.SemiBold,
                        modifier = Modifier.weight(1f, fill = false), maxLines = if (tema.esPlumon) 1 else Int.MAX_VALUE,
                        overflow = TextOverflow.Ellipsis)
                    if (tema.esPlumon && seleccionada) {
                        Spacer(Modifier.width(6.dp))
                        Icon(AppIcons.Check, textoApp(R.string.practica_sesion_actual_3ec3a, "Sesión actual"), tint = tema.colorMejor, modifier = Modifier.size(19.dp))
                    }
                }
                val cantidad = sesion.tiempos.size
                Text(
                    if (tema.esPlumon) sesion.categoria else pluralStringResource(R.plurals.practica_numero_resoluciones, cantidad, sesion.categoria, cantidad),
                    color = if (tema.esPlumon && seleccionada) iconTint else tema.textoSecundario,
                    fontSize = when { tema.esPlumon -> 14.5.sp; tema.esHorizonte -> 13.5.sp; else -> 16.sp },
                )
            }
            if (tema.esPlumon) {
                Column(horizontalAlignment = Alignment.End) {
                    Text(sesion.tiempos.size.toString(), color = tema.texto, fontSize = 21.sp, fontFamily = tema.familiaTitulos, fontWeight = FontWeight.ExtraBold)
                    Text(textoApp(R.string.practica_solves_a3b22, "Solves"), color = tema.textoSecundario, fontSize = 12.sp)
                }
            }
            AnimatedVisibility(
                visible = seleccionada && !tema.esPlumon,
                enter = scaleIn(MotionSpecs.bouncySpring()) + fadeIn(tween(150)),
                exit = scaleOut(tween(120)) + fadeOut(tween(120)),
            ) {
                if (tema.esHorizonte) {
                    Row(Modifier.clip(RoundedCornerShape(50)).background(tema.acento.copy(alpha = .12f)).padding(horizontal = 9.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Icon(AppIcons.Check, textoApp(R.string.practica_sesion_actual_3ec3a, "Sesión actual"), tint = tema.acento, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(textoApp(R.string.practica_activa_4303c, "Activa"), color = tema.acento, fontSize = 12.sp)
                    }
                } else {
                    Box(Modifier.size(24.dp).clip(CircleShape).background(tema.acento), contentAlignment = Alignment.Center) {
                        Icon(AppIcons.Check, textoApp(R.string.practica_sesion_actual_3ec3a, "Sesión actual"), tint = tema.textoSobreAcento, modifier = Modifier.size(14.dp))
                    }
                }
            }
        }
        if (tema.esPlumon && !ultima) {
            Box(Modifier.fillMaxWidth().height(11.dp).divisorPlumon(tema.linea, sesion.id.hashCode()))
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SesionRowTerminal(
    sesion: Sesion,
    seleccionada: Boolean,
    ultima: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    val mono = LocalMonoFont.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(if (seleccionada) tema.terminalElevado else tema.superficie)
            .border(1.dp, if (seleccionada) tema.acento else tema.linea)
            .drawBehind {
                if (seleccionada) {
                    drawRect(
                        color = tema.acento,
                        size = androidx.compose.ui.geometry.Size(3.dp.toPx(), size.height),
                    )
                }
            }
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
            ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(tema.fondo)
                    .border(1.dp, if (seleccionada) tema.acento else tema.linea),
                contentAlignment = Alignment.Center,
            ) {
                IconoPuzzle(
                    categoria = sesion.categoria,
                    size = 24.dp,
                    tint = if (seleccionada) tema.acento else tema.terminalOro,
                    multiplicadorTrazo = 1.3f,
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = sesion.nombre,
                    fontFamily = mono,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = tema.texto,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = sesion.categoria,
                    fontFamily = mono,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (seleccionada) tema.acento else tema.terminalOro,
                    maxLines = 1,
                )
            }
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = "${sesion.tiempos.size}",
                    style = androidx.compose.ui.text.TextStyle(
                        fontFamily = mono,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum, zero",
                    ),
                    color = if (seleccionada) tema.texto else tema.textoSecundario,
                )
                if (seleccionada) {
                    Icon(
                        imageVector = AppIcons.Check,
                        contentDescription = textoApp(R.string.practica_sesion_actual_3ec3a, "Sesión actual"),
                        tint = tema.colorMejor,
                        modifier = Modifier.size(14.dp),
                    )
                } else {
                    Text(
                        text = textoApp(R.string.practica_solves_a3b22, "Solves"),
                        fontFamily = mono,
                        fontSize = 10.sp,
                        color = tema.textoTerciario,
                    )
                }
            }
        }
    }
}

@Composable
private fun SesionRowDiarioCard(
    sesion: Sesion,
    indice: Int,
    seleccionada: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    val mono = LocalMonoFont.current
    val (acentoRotativo, fondoSuave) = tema.diarioParAcento(indice)
    val acento = if (seleccionada) tema.diarioBermellon else acentoRotativo
    val fondo = if (seleccionada) tema.superficie else fondoSuave
    val textoBadge = if (acento == tema.diarioOcre) tema.diarioTextoSobreOcre else tema.diarioTextoSobreTinta

    Column(
        modifier = modifier
            .fillMaxWidth()
            .recortePrensaDiario(
                tema = tema,
                radio = 6.dp,
                fondo = fondo,
                colorBorde = if (seleccionada) tema.diarioBermellon else acento.copy(alpha = 0.65f),
                colorTrama = (if (seleccionada) tema.diarioBermellon else acento).copy(alpha = 0.32f),
                dobleFilete = false,
                sombraOffset = if (seleccionada) 3.5.dp else 2.5.dp,
            )
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
            ),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(if (seleccionada) 5.dp else 3.5.dp)
                .background(acento),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (seleccionada) tema.diarioBermellon else tema.superficie)
                    .border(1.3.dp, acento.copy(alpha = 0.72f), RoundedCornerShape(6.dp)),
                contentAlignment = Alignment.Center,
            ) {
                IconoPuzzle(
                    categoria = sesion.categoria,
                    size = 24.dp,
                    tint = if (seleccionada) tema.diarioTextoSobreTinta else acento,
                    multiplicadorTrazo = 1.3f,
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = sesion.nombre,
                    fontFamily = FontFamily.Serif,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Black,
                    color = tema.texto,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                DiarioEtiquetaImpresa(
                    texto = sesion.categoria,
                    colorFondo = acento,
                    colorTexto = textoBadge,
                )
            }
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = "${sesion.tiempos.size}",
                    style = androidx.compose.ui.text.TextStyle(
                        fontFamily = FontFamily.Serif,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        fontFeatureSettings = "tnum",
                    ),
                    color = if (seleccionada) tema.diarioBermellon else tema.texto,
                )
                if (seleccionada) {
                    Icon(
                        imageVector = AppIcons.Check,
                        contentDescription = textoApp(R.string.practica_sesion_actual_3ec3a, "Sesión actual"),
                        tint = tema.diarioEsmeralda,
                        modifier = Modifier.size(16.dp),
                    )
                } else {
                    Text(
                        text = textoApp(R.string.practica_solves_a3b22, "Solves").uppercase(),
                        fontFamily = mono,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = tema.textoSecundario,
                    )
                }
            }
        }
    }
}

@Composable
private fun SesionRowArcadeCard(
    sesion: Sesion,
    indice: Int,
    seleccionada: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    val mono = LocalMonoFont.current
    val (acento, acentoFondo) = tema.arcadeParAcento(indice)
    val borde = if (seleccionada) tema.arcadeAmarillo else tema.linea

    Row(
        modifier = modifier
            .fillMaxWidth()
            .marcoPixelArcade(
                fondo = if (seleccionada) tema.superficie else tema.arcadeSuperficieProfunda,
                borde = borde,
                sombra = tema.arcadeSombra,
                paso = 5.dp,
                dobleLinea = seleccionada,
                offsetSombraX = 2.dp,
                offsetSombraY = if (seleccionada) 4.dp else 3.dp,
            )
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .marcoPixelArcade(
                    fondo = if (seleccionada) tema.arcadeAmarillo else acentoFondo,
                    borde = if (seleccionada) tema.arcadeSombra else acento,
                    sombra = tema.arcadeSombra,
                    paso = 3.dp,
                    dobleLinea = false,
                    offsetSombraX = 1.5.dp,
                    offsetSombraY = 2.dp,
                ),
            contentAlignment = Alignment.Center,
        ) {
            IconoPuzzle(
                categoria = sesion.categoria,
                size = 22.dp,
                tint = if (seleccionada) tema.arcadeTextoContraste(tema.arcadeAmarillo) else acento,
                multiplicadorTrazo = 1.3f,
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = sesion.nombre.uppercase(),
                fontFamily = FuenteArcade,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = tema.texto,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            ArcadeEtiquetaPixel(
                texto = sesion.categoria,
                colorFondo = acento,
                colorTexto = tema.arcadeTextoContraste(acento),
                paso = 2.5.dp,
            )
        }
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                text = "${sesion.tiempos.size}",
                style = androidx.compose.ui.text.TextStyle(
                    fontFamily = mono,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFeatureSettings = "tnum",
                ),
                color = if (seleccionada) tema.arcadeAmarillo else tema.texto,
            )
            if (seleccionada) {
                Icon(
                    imageVector = AppIcons.Check,
                    contentDescription = textoApp(R.string.practica_sesion_actual_3ec3a, "Sesión actual"),
                    tint = tema.arcadeVerde,
                    modifier = Modifier.size(16.dp),
                )
            } else {
                Text(
                    text = textoApp(R.string.practica_solves_a3b22, "Solves").uppercase(),
                    fontFamily = FuenteArcade,
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = tema.textoSecundario,
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SesionRowTicketCard(
    sesion: Sesion,
    indice: Int,
    seleccionada: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    val mono = LocalMonoFont.current
    val (acento, _) = tema.ticketParAcento(indice)
    val colorTalon = if (seleccionada) tema.ticketCoral else acento
    val colorTextoTalon = tema.ticketTextoContraste(colorTalon)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .tarjetaBoletoDosPartes(
                colorTalon = colorTalon,
                colorCuerpo = tema.superficie,
                colorBorde = if (seleccionada) tema.ticketCoral else tema.ticketBorde,
                colorSombra = tema.ticketSombra,
                ratioTalon = 0.24f,
                radio = 13.dp,
                muesca = 5.5.dp,
                grosorBorde = if (seleccionada) 1.5.dp else 1.1.dp,
                offsetSombraX = 1.5.dp,
                offsetSombraY = 3.dp,
            )
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.24f)
                .fillMaxHeight()
                .padding(horizontal = 6.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
        ) {
            IconoPuzzle(
                categoria = sesion.categoria,
                size = 24.dp,
                tint = colorTextoTalon,
                multiplicadorTrazo = 1.25f,
            )
            Text(
                text = sesion.categoria.uppercase(),
                fontFamily = FuenteTicket,
                fontWeight = FontWeight.Bold,
                fontSize = 13.5.sp,
                letterSpacing = 0.5.sp,
                color = colorTextoTalon,
                maxLines = 1,
                softWrap = false,
            )
        }

        Row(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = sesion.nombre,
                    fontFamily = FuenteTicket,
                    fontWeight = FontWeight.Bold,
                    fontSize = 21.sp,
                    color = tema.texto,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${sesion.tiempos.size} ${textoApp(R.string.practica_solves_a3b22, "Solves").lowercase()}",
                    fontFamily = mono,
                    fontSize = 12.sp,
                    color = tema.textoSecundario,
                    maxLines = 1,
                )
            }
            if (seleccionada) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(tema.ticketTeal),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = AppIcons.Check,
                        contentDescription = textoApp(R.string.practica_sesion_actual_3ec3a, "Sesión actual"),
                        tint = tema.ticketTextoContraste(tema.ticketTeal),
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SesionRowPlanoCard(
    sesion: Sesion,
    indice: Int,
    seleccionada: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    val mono = LocalMonoFont.current
    val colorCapa = tema.planoCapaColor(indice)
    val fondo = if (seleccionada) tema.planoCapaFondo(tema.planoCian) else tema.superficie
    val borde = if (seleccionada) tema.planoCian else tema.planoBorde

    Row(
        modifier = modifier
            .fillMaxWidth()
            .placaChaflanPlano(
                fondo = fondo,
                borde = borde,
                chaflan = 9.dp,
                grosorBorde = if (seleccionada) 1.7.dp else 1.4.dp,
                dobleBorde = seleccionada,
            )
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(width = 64.dp, height = 42.dp)
                .placaChaflanPlano(
                    fondo = if (seleccionada) tema.planoHeroFondo else tema.planoCapaFondo(colorCapa),
                    borde = if (seleccionada) tema.planoCian else colorCapa,
                    chaflan = 6.dp,
                    grosorBorde = 1.3.dp,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = sesion.categoria.uppercase(),
                fontFamily = FuentePlano,
                fontWeight = FontWeight.Bold,
                fontSize = 13.5.sp,
                letterSpacing = 0.6.sp,
                color = if (seleccionada) androidx.compose.ui.graphics.Color.White else colorCapa,
                maxLines = 1,
                softWrap = false,
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = sesion.nombre,
                fontFamily = FuentePlano,
                fontWeight = FontWeight.Bold,
                fontSize = 19.sp,
                color = tema.texto,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${sesion.tiempos.size} ${textoApp(R.string.practica_solves_a3b22, "Solves").lowercase()}",
                fontFamily = mono,
                fontSize = 12.5.sp,
                color = tema.textoSecundario,
                maxLines = 1,
            )
        }
        if (seleccionada) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .placaChaflanPlano(
                        fondo = tema.planoCian,
                        borde = tema.planoCian,
                        chaflan = 5.dp,
                        grosorBorde = 1.dp,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = AppIcons.Check,
                    contentDescription = textoApp(R.string.practica_sesion_actual_3ec3a, "Sesión actual"),
                    tint = tema.textoSobre(tema.planoCian),
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Preview(showBackground = true, heightDp = 740)
@Composable
private fun SesionesRetroPreview() {
    TimeCuberTheme(TemaVisual.RetroClaro) {
        SesionesScreen(PreviewSampleData.sesionesDemo, PreviewSampleData.sesionesDemo.first().id, {}, { _, _ -> true }, {})
    }
}

@Preview(showBackground = true, heightDp = 740)
@Composable
private fun SesionesNormalPreview() {
    TimeCuberTheme(TemaApp.AZUL_NOCHE) {
        SesionesScreen(PreviewSampleData.sesionesDemo, PreviewSampleData.sesionesDemo.first().id, {}, { _, _ -> true }, {})
    }
}
