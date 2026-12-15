package org.example.project.ui.tiempos

import org.example.project.ui.plumon.marcoPlumon
import org.example.project.ui.plumon.divisorPlumon
import org.example.project.ui.plumon.trazoPlumon

import org.example.project.R
import org.example.project.platform.textoApp

import android.widget.Toast

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import org.example.project.model.FuenteTimerAjuste
import org.example.project.model.PenalizacionTiempo
import org.example.project.model.Tiempo
import org.example.project.platform.fechaHistorial
import org.example.project.theme.FuenteArcade
import org.example.project.theme.FuenteTicket
import org.example.project.theme.LocalModoRetro
import org.example.project.theme.LocalMonoFont
import org.example.project.theme.FuentePlano
import org.example.project.ui.plano.CotaSeccionPlano
import org.example.project.ui.plano.PlanoBotonAccion
import org.example.project.ui.plano.PlanoBotonHerramienta
import org.example.project.ui.plano.PlanoSelloCategoria
import org.example.project.ui.plano.colorearScramblePlano
import org.example.project.ui.plano.marcoCrucePlano
import org.example.project.ui.plano.placaChaflanPlano
import org.example.project.ui.plano.planoAmarillo
import org.example.project.ui.plano.planoBorde
import org.example.project.ui.plano.planoCapaFondo
import org.example.project.ui.plano.planoCian
import org.example.project.ui.plano.planoCoral
import org.example.project.ui.plano.planoHeroFondo
import org.example.project.ui.plano.planoSuperficieProfunda
import org.example.project.theme.familiaTitulos
import org.example.project.theme.estiloCronometro
import org.example.project.theme.colorMasDos
import org.example.project.theme.LocalTemaApp
import org.example.project.theme.TemaApp
import org.example.project.theme.TemaVisual
import org.example.project.ui.arcade.ArcadeBotonPixelCircular
import org.example.project.ui.arcade.ArcadeBotonTextoPixel
import org.example.project.ui.arcade.ArcadeDivisorPellets
import org.example.project.ui.arcade.ArcadeEtiquetaPixel
import org.example.project.ui.arcade.arcadeAmarillo
import org.example.project.ui.arcade.arcadeCian
import org.example.project.ui.arcade.arcadeRojo
import org.example.project.ui.arcade.arcadeRojoFondo
import org.example.project.ui.arcade.arcadeSombra
import org.example.project.ui.arcade.arcadeSuperficieProfunda
import org.example.project.ui.arcade.arcadeTextoContraste
import org.example.project.ui.arcade.arcadeVerde
import org.example.project.ui.arcade.colorearScrambleArcade
import org.example.project.ui.arcade.marcoPixelArcade
import org.example.project.ui.compartir.compartirImagenTiempo
import org.example.project.ui.components.AdaptiveCard
import org.example.project.ui.components.AdaptiveIconButton
import org.example.project.ui.components.AdaptiveSectionHeader
import org.example.project.ui.components.BrutalCard
import org.example.project.ui.diario.DiarioBandaHalftone
import org.example.project.ui.diario.DiarioDragHandle
import org.example.project.ui.diario.DiarioEtiquetaImpresa
import org.example.project.ui.diario.DiarioSelloPrensa
import org.example.project.ui.diario.colorearScrambleDiario
import org.example.project.ui.diario.diarioBermellon
import org.example.project.ui.diario.diarioCobalto
import org.example.project.ui.diario.diarioCobaltoFondo
import org.example.project.ui.diario.diarioEsmeralda
import org.example.project.ui.diario.diarioOcre
import org.example.project.ui.diario.diarioReglaSuave
import org.example.project.ui.diario.diarioTextoSobreOcre
import org.example.project.ui.diario.diarioTextoSobreTinta
import org.example.project.ui.diario.marcasCortePrensa
import org.example.project.ui.diario.recortePrensaDiario
import org.example.project.ui.components.BrutalPillTag
import org.example.project.ui.components.MotionSpecs
import org.example.project.ui.components.PreviewSampleData
import org.example.project.ui.components.TimeCuberTheme
import org.example.project.ui.components.rememberBrutalPressOffset
import org.example.project.ui.components.tactilePressScale
import org.example.project.ui.horizonte.fondoHorizonte
import org.example.project.ui.icons.AppIcons
import org.example.project.ui.icons.ScrambleDiagramaCanvas
import org.example.project.ui.terminal.TerminalPaneHeader
import org.example.project.ui.terminal.TerminalToolbarButton
import org.example.project.ui.terminal.colorearScrambleOneDark
import org.example.project.ui.terminal.terminalDivisorSuave
import org.example.project.ui.terminal.terminalElevado
import org.example.project.ui.terminal.terminalOro
import org.example.project.ui.ticket.TicketBotonAccion
import org.example.project.ui.ticket.TicketBotonIcono
import org.example.project.ui.ticket.TicketDivisorPunteado
import org.example.project.ui.ticket.TicketSelloGomaCircular
import org.example.project.ui.ticket.colorearScrambleTicket
import org.example.project.ui.ticket.crearPathBoletoPerforadoHorizontal
import org.example.project.ui.ticket.crearPathTiraRifaHorizontal
import org.example.project.ui.ticket.reciboDentadoDoble
import org.example.project.ui.ticket.ticketBorde
import org.example.project.ui.ticket.ticketCoral
import org.example.project.ui.ticket.ticketHeroIndigo
import org.example.project.ui.ticket.ticketOro
import org.example.project.ui.ticket.ticketSombra
import org.example.project.ui.ticket.ticketTeal
import org.example.project.ui.ticket.ticketTextoContraste

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TiempoDetalleSheet(
    tiempo: Tiempo,
    categoria: String,
    onAplicarPenalizacion: (PenalizacionTiempo) -> Unit = {},
    onEliminar: () -> Unit = {},
    onDismiss: () -> Unit,
    soloLectura: Boolean = false,
    fuenteTimer: FuenteTimerAjuste = FuenteTimerAjuste.PREDETERMINADO,
) {
    val tema = LocalTemaApp.current
    val retro = LocalModoRetro.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = tema.fondo,
        contentColor = tema.texto,
        shape = RoundedCornerShape(if (tema.esTerminal || tema.esArcade) 0.dp else if (tema.esPlano) 8.dp else if (tema.esDiario) 12.dp else if (tema.esTicket) 16.dp else 26.dp),
        dragHandle = {
            if (tema.esTerminal || tema.esArcade) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (tema.esArcade) tema.arcadeSuperficieProfunda else tema.superficie)
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .width(40.dp)
                            .height(4.dp)
                            .background(if (tema.esArcade) tema.arcadeCian else tema.linea),
                    )
                }
            } else if (tema.esDiario) {
                DiarioDragHandle()
            } else {
                BottomSheetDefaults.DragHandle(
                    color = if (retro) tema.bordeBrutal.copy(alpha = 0.45f) else if (tema.esPlano) tema.planoBorde.copy(alpha = 0.65f) else if (tema.esTicket) tema.ticketBorde.copy(alpha = 0.65f) else tema.textoSecundario.copy(alpha = 0.35f),
                )
            }
        },
    ) {
        TiempoDetalleContent(
            tiempo = tiempo,
            fuenteTimer = fuenteTimer,
            categoria = categoria,
            onAplicarPenalizacion = onAplicarPenalizacion,
            onEliminar = onEliminar,
            soloLectura = soloLectura,
            onCerrar = onDismiss,
        )
    }
}

@Composable
fun TiempoDetalleContent(
    tiempo: Tiempo,
    categoria: String,
    onAplicarPenalizacion: (PenalizacionTiempo) -> Unit = {},
    onEliminar: () -> Unit = {},
    soloLectura: Boolean = false,
    modifier: Modifier = Modifier,
    onCerrar: (() -> Unit)? = null,
    fuenteTimer: FuenteTimerAjuste = FuenteTimerAjuste.PREDETERMINADO,
) {
    val tema = LocalTemaApp.current
    val retro = LocalModoRetro.current
    val contexto = LocalContext.current
    val scope = rememberCoroutineScope()
    var compartiendo by remember(tiempo.id) { mutableStateOf(false) }
    val compartir: () -> Unit = {
        if (!compartiendo) {
            compartiendo = true
            scope.launch {
                try {
                    compartirImagenTiempo(contexto, tiempo, categoria, tema, fuenteTimer)
                } catch (cancelada: CancellationException) {
                    throw cancelada
                } catch (_: Exception) {
                    Toast.makeText(contexto, textoApp(R.string.practica_no_se_pudo_compartir_el_tiempo_intentalo_de_nuevo_d7455, "No se pudo compartir el tiempo. Inténtalo de nuevo."), Toast.LENGTH_LONG).show()
                } finally {
                    compartiendo = false
                }
            }
        }
    }

    if (retro) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(top = 2.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = compartir, enabled = !compartiendo) {
                    Text(textoApp(R.string.practica_compartir_fba5b, "Compartir"), color = tema.texto, fontWeight = FontWeight.Bold)
                }
            }
            val heroBg by animateColorAsState(
                targetValue = when (tiempo.penalizacion) {
                    PenalizacionTiempo.DNF -> tema.retroCoral
                    PenalizacionTiempo.MAS_DOS -> tema.retroAmarillo
                    PenalizacionTiempo.NINGUNA -> tema.retroAmarillo
                },
                animationSpec = MotionSpecs.colorTween(),
            )
            BrutalCard(radius = 20.dp, containerColor = heroBg) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    AnimatedContent(
                        targetState = tiempo.texto(largo = true),
                        transitionSpec = {
                            (fadeIn(tween(180)) + scaleIn(initialScale = 0.9f, animationSpec = MotionSpecs.bouncySpring()))
                                .togetherWith(fadeOut(tween(120)) + scaleOut(targetScale = 0.94f))
                        },
                        label = "detalleTimeTextRetro",
                    ) { formatted ->
                        Text(
                            text = formatted,
                            style = TextStyle(
                                fontFamily = LocalMonoFont.current,
                                fontSize = 36.sp,
                                fontWeight = FontWeight.Black,
                                fontFeatureSettings = "tnum",
                            ),
                            color = tema.retroTintaOscura,
                        )
                    }
                    Text(
                        text = fechaHistorial(tiempo.fechaEpochMillis),
                        fontFamily = LocalMonoFont.current,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = tema.retroTintaOscura.copy(alpha = 0.85f),
                    )
                }
            }

            if (tiempo.scramble.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    BrutalPillTag(
                        texto = textoApp(R.string.practica_scramble_aaead, "SCRAMBLE"),
                        containerColor = tema.retroLila,
                        textColor = tema.retroTintaOscura,
                    )
                    BrutalCard(radius = 20.dp, containerColor = tema.superficie) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            SelectionContainer {
                                Text(
                                    text = tiempo.scramble,
                                    fontFamily = LocalMonoFont.current,
                                    fontSize = 16.2.sp,
                                    fontWeight = FontWeight.Bold,
                                    lineHeight = 24.sp,
                                    color = tema.texto,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                            ScrambleDiagramaCanvas(
                                scramble = tiempo.scramble,
                                categoria = categoria,
                                modifier = Modifier.fillMaxWidth().height(190.dp),
                            )
                        }
                    }
                }
            }

            if (!soloLectura) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    BrutalPillTag(
                        texto = textoApp(R.string.practica_penalizacion_79dfc, "PENALIZACIÓN"),
                        containerColor = tema.retroMenta,
                        textColor = tema.retroTintaOscura,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        BrutalCard(
                            radius = 20.dp,
                            containerColor = tema.superficie,
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                listOf(
                                    PenalizacionTiempo.DNF,
                                    PenalizacionTiempo.MAS_DOS,
                                    PenalizacionTiempo.NINGUNA,
                                ).forEach { pen ->
                                    val selected = tiempo.penalizacion == pen
                                    val btnBg by animateColorAsState(
                                        targetValue = when {
                                            selected && pen == PenalizacionTiempo.DNF -> tema.retroCoral
                                            selected && pen == PenalizacionTiempo.MAS_DOS -> tema.retroAmarillo
                                            selected -> tema.retroLima
                                            else -> tema.superficie
                                        },
                                        animationSpec = MotionSpecs.colorTween(),
                                    )
                                    val btnFg = if (selected) tema.retroTintaOscura else tema.texto
                                    val shape = RoundedCornerShape(13.dp)
                                    val src = remember { MutableInteractionSource() }
                                    val (px, py) = rememberBrutalPressOffset(src, 1.5.dp, 2.dp)
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(end = 1.5.dp, bottom = 2.dp)
                                            .drawBehind {
                                                val r = 13.dp.toPx()
                                                drawRoundRect(
                                                    color = tema.sombraBrutal,
                                                    topLeft = Offset(1.5.dp.toPx(), 2.dp.toPx()),
                                                    size = size,
                                                    cornerRadius = CornerRadius(r, r),
                                                )
                                            },
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .offset(x = px, y = py)
                                                .height(46.dp)
                                                .clip(shape)
                                                .background(btnBg)
                                                .border(1.6.dp, tema.bordeBrutal, shape)
                                                .clickable(interactionSource = src, indication = null, enabled = !tiempo.esDnfDeInspeccion) {
                                                    onAplicarPenalizacion(pen)
                                                },
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            when (pen) {
                                                PenalizacionTiempo.DNF -> Text("DNF", fontFamily = LocalMonoFont.current, color = btnFg, fontSize = 14.sp, fontWeight = FontWeight.Black)
                                                PenalizacionTiempo.MAS_DOS -> Text("+2", fontFamily = LocalMonoFont.current, color = btnFg, fontSize = 14.sp, fontWeight = FontWeight.Black)
                                                PenalizacionTiempo.NINGUNA -> Icon(AppIcons.Check, textoApp(R.string.practica_sin_penalizacion_5df5d, "Sin penalización"), tint = btnFg, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Botón de papelera fuera del marco de penalización, alineado arriba y abajo con él
                        val delSrc = remember { MutableInteractionSource() }
                        val (dx, dy) = rememberBrutalPressOffset(delSrc, 2.dp, 3.5.dp)
                        val delShape = RoundedCornerShape(20.dp)
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .width(66.dp)
                                .padding(end = 2.dp, bottom = 3.5.dp)
                                .drawBehind {
                                    val r = 20.dp.toPx()
                                    drawRoundRect(
                                        color = tema.sombraBrutal,
                                        topLeft = Offset(2.dp.toPx(), 3.5.dp.toPx()),
                                        size = size,
                                        cornerRadius = CornerRadius(r, r),
                                    )
                                },
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .fillMaxHeight()
                                    .offset(x = dx, y = dy)
                                    .clip(delShape)
                                    .background(tema.retroCoral)
                                    .border(1.7.dp, tema.bordeBrutal, delShape)
                                    .clickable(interactionSource = delSrc, indication = null, onClick = onEliminar),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = AppIcons.Trash,
                                    contentDescription = textoApp(R.string.practica_eliminar_tiempo_b9cf2, "Eliminar tiempo"),
                                    tint = tema.retroTintaOscura,
                                    modifier = Modifier.size(31.5.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
        return
    }

    if (tema.esTerminal) {
        TiempoDetalleTerminal(
            tiempo = tiempo,
            categoria = categoria,
            compartir = compartir,
            compartiendo = compartiendo,
            onAplicarPenalizacion = onAplicarPenalizacion,
            onEliminar = onEliminar,
            onCerrar = onCerrar,
            soloLectura = soloLectura,
            modifier = modifier,
        )
        return
    }

    if (tema.esDiario) {
        TiempoDetalleDiario(
            tiempo = tiempo,
            categoria = categoria,
            compartir = compartir,
            compartiendo = compartiendo,
            onAplicarPenalizacion = onAplicarPenalizacion,
            onEliminar = onEliminar,
            onCerrar = onCerrar,
            soloLectura = soloLectura,
            modifier = modifier,
        )
        return
    }

    if (tema.esArcade) {
        TiempoDetalleArcade(
            tiempo = tiempo,
            categoria = categoria,
            compartir = compartir,
            compartiendo = compartiendo,
            onAplicarPenalizacion = onAplicarPenalizacion,
            onEliminar = onEliminar,
            onCerrar = onCerrar,
            soloLectura = soloLectura,
            modifier = modifier,
        )
        return
    }

    if (tema.esTicket) {
        TiempoDetalleTicket(
            tiempo = tiempo,
            categoria = categoria,
            compartir = compartir,
            compartiendo = compartiendo,
            onAplicarPenalizacion = onAplicarPenalizacion,
            onEliminar = onEliminar,
            onCerrar = onCerrar,
            soloLectura = soloLectura,
            modifier = modifier,
        )
        return
    }

    if (tema.esPlano) {
        TiempoDetallePlano(
            tiempo = tiempo,
            categoria = categoria,
            compartir = compartir,
            compartiendo = compartiendo,
            onAplicarPenalizacion = onAplicarPenalizacion,
            onEliminar = onEliminar,
            soloLectura = soloLectura,
            modifier = modifier,
        )
        return
    }

    if (tema.esPlumon || tema.esHorizonte) {
        TiempoDetalleIlustrado(
            tiempo, categoria, fuenteTimer, compartir, compartiendo, onAplicarPenalizacion,
            onEliminar, onCerrar, soloLectura, modifier,
        )
        return
    }

    // Modo Clásico
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 2.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                val valorColor by animateColorAsState(
                    targetValue = when (tiempo.penalizacion) {
                        PenalizacionTiempo.DNF -> tema.colorPeligro
                        PenalizacionTiempo.MAS_DOS -> tema.acento
                        PenalizacionTiempo.NINGUNA -> tema.texto
                    },
                    animationSpec = MotionSpecs.colorTween(),
                )
                AnimatedContent(
                    targetState = tiempo.texto(largo = true),
                    transitionSpec = {
                        (fadeIn(tween(180)) + scaleIn(initialScale = 0.9f, animationSpec = MotionSpecs.bouncySpring()))
                            .togetherWith(fadeOut(tween(120)) + scaleOut(targetScale = 0.94f))
                    },
                    label = "detalleTimeText",
                ) { formatted ->
                    Text(
                        text = formatted,
                        style = TextStyle(
                            fontSize = 36.sp,
                            fontFamily = tema.familiaTitulos,
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum",
                            letterSpacing = (-1).sp,
                        ),
                        color = valorColor,
                    )
                }
                Text(
                    text = fechaHistorial(tiempo.fechaEpochMillis),
                    color = tema.textoSecundario,
                    fontSize = 14.sp,
                )
            }
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(tema.acento.copy(alpha = 0.12f))
                    .clickable(enabled = !compartiendo, onClick = compartir),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    AppIcons.Share,
                    contentDescription = textoApp(R.string.practica_compartir_fba5b, "Compartir"),
                    tint = tema.acento,
                    modifier = Modifier.size(22.dp),
                )
            }
        }

        if (tiempo.scramble.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    textoApp(R.string.practica_scramble_8a789, "Scramble"),
                    color = tema.texto,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                SelectionContainer {
                    Text(
                        text = tiempo.scramble,
                        fontFamily = LocalMonoFont.current,
                        fontSize = 17.sp,
                        lineHeight = 25.sp,
                        color = tema.texto,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            ScrambleDiagramaCanvas(
                scramble = tiempo.scramble,
                categoria = categoria,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .padding(12.dp),
            )
        }

        if (!soloLectura) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(tema.texto.copy(alpha = if (tema.esOscuro) 0.16f else 0.08f))
                        .padding(2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    listOf(PenalizacionTiempo.DNF, PenalizacionTiempo.MAS_DOS, PenalizacionTiempo.NINGUNA).forEach { pen ->
                        val selected = tiempo.penalizacion == pen
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) tema.superficie else androidx.compose.ui.graphics.Color.Transparent)
                                .selectable(selected = selected, role = Role.RadioButton, enabled = !tiempo.esDnfDeInspeccion, onClick = { onAplicarPenalizacion(pen) }),
                            contentAlignment = Alignment.Center,
                        ) {
                            when (pen) {
                                PenalizacionTiempo.DNF -> Text("DNF", color = tema.texto, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                PenalizacionTiempo.MAS_DOS -> Text("+2", color = tema.texto, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                PenalizacionTiempo.NINGUNA -> Icon(AppIcons.Check, textoApp(R.string.practica_sin_penalizacion_5df5d, "Sin penalización"), tint = tema.texto, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                val delSrc = remember { MutableInteractionSource() }
                val delShape = RoundedCornerShape(12.dp)
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .tactilePressScale(0.92f, delSrc)
                        .clip(delShape)
                        .background(tema.colorPeligroFondoSuave)
                        .border(1.dp, tema.colorPeligro.copy(alpha = 0.3f), delShape)
                        .clickable(interactionSource = delSrc, indication = null, onClick = onEliminar),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = AppIcons.Trash,
                        contentDescription = textoApp(R.string.practica_eliminar_tiempo_b9cf2, "Eliminar tiempo"),
                        tint = tema.colorPeligro,
                        modifier = Modifier.size(19.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun TiempoDetalleIlustrado(
    tiempo: Tiempo,
    categoria: String,
    fuenteTimer: FuenteTimerAjuste,
    onCompartir: () -> Unit,
    compartiendo: Boolean,
    onPenalizar: (PenalizacionTiempo) -> Unit,
    onEliminar: () -> Unit,
    onCerrar: (() -> Unit)?,
    soloLectura: Boolean,
    modifier: Modifier,
) {
    val tema = LocalTemaApp.current
    val colorAccion = tema.acento
    val forma = RoundedCornerShape(12.dp)
    val panel = Modifier.fillMaxWidth().background(if (tema.esPlumon) tema.fondo else tema.superficie.copy(alpha = .92f), forma).then(
        if (tema.esPlumon) Modifier.marcoPlumon(tema.texto, 2.8.dp, 12.dp)
        else Modifier.border(1.dp, tema.linea, forma),
    )
    Column(
        modifier.fillMaxWidth().fondoHorizonte(tema)
            .verticalScroll(rememberScrollState()).padding(start = 18.dp, end = 18.dp, bottom = 22.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                val colorTiempo = when (tiempo.penalizacion) {
                    PenalizacionTiempo.DNF -> tema.colorPeligro
                    PenalizacionTiempo.MAS_DOS -> tema.colorMasDos
                    PenalizacionTiempo.NINGUNA -> tema.texto
                }
                Text(
                    tiempo.texto(largo = true),
                    style = fuenteTimer.estiloCronometro(tema, if (tema.esPlumon) 44f else 42f, LocalMonoFont.current),
                    color = colorTiempo,
                )
                if (tema.esPlumon) {
                    val colorTrazo = if (tiempo.penalizacion == PenalizacionTiempo.NINGUNA) tema.acento else colorTiempo
                    Box(Modifier.size(96.dp, 5.dp).trazoPlumon(colorTrazo, 3.4.dp))
                }
                Text("$categoria · ${fechaHistorial(tiempo.fechaEpochMillis)}", color = tema.textoSecundario, fontSize = 13.sp)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                AdaptiveIconButton(
                    AppIcons.Share, textoApp(R.string.practica_compartir_fba5b, "Compartir"), onCompartir,
                    enabled = !compartiendo, tint = if (tema.esPlumon) colorAccion else tema.textoSobreAcento,
                    modifier = if (tema.esPlumon) Modifier.marcoPlumon(colorAccion, 2.4.dp, 10.dp)
                    else Modifier.background(colorAccion, forma),
                )
                if (onCerrar != null) {
                    AdaptiveIconButton(
                        AppIcons.Close, textoApp(R.string.base_92eb39a140, "Cerrar"), onCerrar,
                        modifier = if (tema.esPlumon) Modifier.marcoPlumon(tema.texto, 2.4.dp, 10.dp)
                        else Modifier.border(1.dp, tema.linea, forma).background(tema.superficie, forma),
                    )
                }
            }
        }
        if (tiempo.scramble.isNotEmpty()) {
            Text(textoApp(R.string.practica_scramble_8a789, "Scramble"), color = tema.textoSecundario, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Column(panel.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SelectionContainer {
                    Text(tiempo.scramble, fontFamily = LocalMonoFont.current, fontSize = 16.sp, lineHeight = 22.sp, color = tema.texto)
                }
                if (tema.esPlumon) {
                    Box(Modifier.fillMaxWidth().height(10.dp).divisorPlumon(tema.linea, tiempo.id.hashCode()))
                }
                ScrambleDiagramaCanvas(tiempo.scramble, categoria, Modifier.fillMaxWidth().height(192.dp))
            }
        }
        if (!soloLectura) {
            Text(textoApp(R.string.competir_81ec86338a, "Penalización"), color = tema.textoSecundario, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Row(panel.padding(3.dp).height(IntrinsicSize.Min), verticalAlignment = Alignment.CenterVertically) {
                val opciones = listOf(PenalizacionTiempo.DNF, PenalizacionTiempo.MAS_DOS, PenalizacionTiempo.NINGUNA)
                opciones.forEachIndexed { indice, pen ->
                    if (tema.esPlumon && indice > 0) {
                        Box(Modifier.width(7.dp).fillMaxHeight().padding(vertical = 8.dp).trazoPlumon(tema.linea, 1.6.dp, vertical = true))
                    }
                    val seleccionado = tiempo.penalizacion == pen
                    val color = when (pen) {
                        PenalizacionTiempo.DNF -> tema.colorPeligro
                        PenalizacionTiempo.MAS_DOS -> tema.colorMasDos
                        PenalizacionTiempo.NINGUNA -> tema.colorMejor
                    }
                    Box(
                        Modifier.weight(1f).heightIn(min = if (tema.esPlumon) 50.dp else 44.dp).clip(forma)
                            .background(if (seleccionado) color.copy(alpha = .14f) else Color.Transparent)
                            .selectable(selected = seleccionado, role = Role.RadioButton, enabled = !tiempo.esDnfDeInspeccion) { onPenalizar(pen) }
                            .padding(horizontal = 3.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            when (pen) {
                                PenalizacionTiempo.DNF -> "DNF"
                                PenalizacionTiempo.MAS_DOS -> "+2"
                                PenalizacionTiempo.NINGUNA -> if (tema.esPlumon) textoApp(R.string.practica_opcion_normal, "Normal")
                                    else textoApp(R.string.practica_sin_penalizacion_5df5d, "Sin penalización")
                            },
                            color = if (seleccionado) color else tema.textoSecundario,
                            fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
            val peligro = tema.colorPeligro
            Button(
                onClick = onEliminar,
                modifier = Modifier.fillMaxWidth().then(
                    if (tema.esPlumon) Modifier.marcoPlumon(peligro, 2.4.dp, 10.dp) else Modifier,
                ),
                shape = forma,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (tema.esPlumon) Color.Transparent else peligro,
                    contentColor = if (tema.esPlumon) peligro else tema.textoSobre(peligro),
                ),
            ) {
                Icon(AppIcons.Trash, contentDescription = null, modifier = Modifier.size(17.dp))
                Text(textoApp(R.string.practica_eliminar_tiempo_b9cf2, "Eliminar tiempo"), Modifier.padding(start = 6.dp))
            }
        }
    }
}

@Composable
private fun TiempoDetalleTerminal(
    tiempo: Tiempo,
    categoria: String,
    compartir: () -> Unit,
    compartiendo: Boolean,
    onAplicarPenalizacion: (PenalizacionTiempo) -> Unit,
    onEliminar: () -> Unit,
    onCerrar: (() -> Unit)?,
    soloLectura: Boolean,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    val mono = LocalMonoFont.current
    val valorColor by animateColorAsState(
        targetValue = when (tiempo.penalizacion) {
            PenalizacionTiempo.DNF -> tema.colorPeligro
            PenalizacionTiempo.MAS_DOS -> tema.colorMasDos
            PenalizacionTiempo.NINGUNA -> tema.texto
        },
        animationSpec = MotionSpecs.colorTween(),
    )
    val valorLimpio = remember(tiempo) { tiempo.texto(largo = false) }
    val scrambleColoreado = remember(tiempo.scramble, tema) {
        colorearScrambleOneDark(tiempo.scramble, tema)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .background(tema.fondo)
            .padding(bottom = 24.dp),
    ) {
        // Cabecera plana de barra de editor
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
                .background(tema.superficie),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = categoria,
                    fontFamily = mono,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = tema.terminalOro,
                    maxLines = 1,
                )
                Text(
                    text = "·",
                    fontFamily = mono,
                    fontSize = 12.sp,
                    color = tema.textoTerciario,
                )
                Text(
                    text = fechaHistorial(tiempo.fechaEpochMillis),
                    fontFamily = mono,
                    fontSize = 11.5.sp,
                    color = tema.textoSecundario,
                    maxLines = 1,
                )
            }
            Box(Modifier.width(1.dp).fillMaxHeight().background(tema.linea))
            TerminalToolbarButton(
                icon = AppIcons.Share,
                contentDescription = textoApp(R.string.practica_compartir_fba5b, "Compartir"),
                onClick = compartir,
                enabled = !compartiendo,
                tint = tema.acento,
            )
            if (onCerrar != null) {
                Box(Modifier.width(1.dp).fillMaxHeight().background(tema.linea))
                TerminalToolbarButton(
                    icon = AppIcons.Close,
                    contentDescription = textoApp(R.string.base_92eb39a140, "Cerrar"),
                    onClick = onCerrar,
                    tint = tema.texto,
                )
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(tema.linea))

        // Tiempo principal centrado
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(tema.fondo)
                .padding(horizontal = 20.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AnimatedContent(
                targetState = valorLimpio,
                transitionSpec = {
                    (fadeIn(tween(180)) + scaleIn(initialScale = 0.92f, animationSpec = MotionSpecs.bouncySpring()))
                        .togetherWith(fadeOut(tween(120)))
                },
                label = "detalleTimeTerminal",
            ) { formatted ->
                Text(
                    text = formatted,
                    style = TextStyle(
                        fontFamily = mono,
                        fontSize = 44.sp,
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum, zero",
                    ),
                    color = valorColor,
                )
            }
            if (tiempo.penalizacion == PenalizacionTiempo.MAS_DOS) {
                Box(
                    modifier = Modifier
                        .background(tema.colorMasDos.copy(alpha = 0.14f))
                        .border(1.dp, tema.colorMasDos.copy(alpha = 0.6f))
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = "+2",
                        fontFamily = mono,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = tema.colorMasDos,
                    )
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(tema.linea))

        if (tiempo.scramble.isNotEmpty()) {
            TerminalPaneHeader(
                titulo = textoApp(R.string.practica_scramble_8a789, "Scramble"),
                acento = tema.acento,
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(tema.superficie),
            ) {
                SelectionContainer {
                    Text(
                        text = scrambleColoreado,
                        fontFamily = mono,
                        fontSize = 13.sp,
                        lineHeight = 20.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                    )
                }
                Box(Modifier.fillMaxWidth().height(1.dp).background(tema.terminalDivisorSuave))
                ScrambleDiagramaCanvas(
                    scramble = tiempo.scramble,
                    categoria = categoria,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(188.dp)
                        .padding(vertical = 10.dp),
                )
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(tema.linea))
        }

        if (!soloLectura) {
            TerminalPaneHeader(
                titulo = textoApp(R.string.competir_81ec86338a, "Penalización"),
                acento = tema.terminalOro,
            )
            val opciones = listOf(PenalizacionTiempo.NINGUNA, PenalizacionTiempo.MAS_DOS, PenalizacionTiempo.DNF)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .background(tema.superficie),
            ) {
                opciones.forEachIndexed { index, pen ->
                    if (index > 0) {
                        Box(Modifier.width(1.dp).fillMaxHeight().background(tema.linea))
                    }
                    val seleccionado = tiempo.penalizacion == pen
                    val color = when (pen) {
                        PenalizacionTiempo.DNF -> tema.colorPeligro
                        PenalizacionTiempo.MAS_DOS -> tema.colorMasDos
                        PenalizacionTiempo.NINGUNA -> tema.colorMejor
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(if (seleccionado) tema.fondo else tema.superficie)
                            .drawBehind {
                                if (seleccionado) {
                                    drawRect(
                                        color = color,
                                        size = androidx.compose.ui.geometry.Size(size.width, 2.dp.toPx()),
                                    )
                                }
                            }
                            .selectable(
                                selected = seleccionado,
                                role = Role.RadioButton,
                                enabled = !tiempo.esDnfDeInspeccion,
                            ) { onAplicarPenalizacion(pen) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = when (pen) {
                                PenalizacionTiempo.DNF -> "DNF"
                                PenalizacionTiempo.MAS_DOS -> "+2"
                                PenalizacionTiempo.NINGUNA -> textoApp(R.string.practica_opcion_normal, "Normal")
                            },
                            fontFamily = mono,
                            fontSize = 12.5.sp,
                            fontWeight = if (seleccionado) FontWeight.Bold else FontWeight.Medium,
                            color = if (seleccionado) color else tema.textoSecundario,
                        )
                    }
                }
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(tema.linea))

            Spacer(Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .height(46.dp)
                    .background(tema.superficie)
                    .border(1.dp, tema.colorPeligro)
                    .clickable(role = Role.Button, onClick = onEliminar),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(AppIcons.Trash, contentDescription = null, tint = tema.colorPeligro, modifier = Modifier.size(17.dp))
                    Text(
                        text = textoApp(R.string.practica_eliminar_tiempo_b9cf2, "Eliminar tiempo").uppercase(),
                        fontFamily = mono,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        color = tema.colorPeligro,
                    )
                }
            }
        }
    }
}

@Composable
private fun TiempoDetalleDiario(
    tiempo: Tiempo,
    categoria: String,
    compartir: () -> Unit,
    compartiendo: Boolean,
    onAplicarPenalizacion: (PenalizacionTiempo) -> Unit,
    onEliminar: () -> Unit,
    onCerrar: (() -> Unit)?,
    soloLectura: Boolean,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    val mono = LocalMonoFont.current
    val valorColor by animateColorAsState(
        targetValue = when (tiempo.penalizacion) {
            PenalizacionTiempo.DNF -> tema.diarioBermellon
            PenalizacionTiempo.MAS_DOS -> tema.diarioOcre
            PenalizacionTiempo.NINGUNA -> tema.texto
        },
        animationSpec = MotionSpecs.colorTween(),
    )
    val valorLimpio = remember(tiempo) { tiempo.texto(largo = true) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 6.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f),
            ) {
                DiarioEtiquetaImpresa(
                    texto = categoria,
                    colorFondo = tema.diarioBermellon,
                    colorTexto = tema.diarioTextoSobreTinta,
                )
                Text(
                    text = fechaHistorial(tiempo.fechaEpochMillis),
                    fontFamily = mono,
                    fontSize = 11.5.sp,
                    color = tema.textoSecundario,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DiarioSelloPrensa(
                    icon = AppIcons.Share,
                    contentDescription = textoApp(R.string.practica_compartir_fba5b, "Compartir"),
                    tint = tema.diarioCobalto,
                    fillColor = tema.diarioCobaltoFondo,
                    onClick = compartir,
                    enabled = !compartiendo,
                )
                if (onCerrar != null) {
                    DiarioSelloPrensa(
                        icon = AppIcons.Close,
                        contentDescription = textoApp(R.string.base_92eb39a140, "Cerrar"),
                        tint = tema.texto,
                        fillColor = tema.superficie,
                        onClick = onCerrar,
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .recortePrensaDiario(tema, radio = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            DiarioBandaHalftone(
                etiqueta = tiempo.categoria?.ifBlank { "3x3" } ?: "3x3",
                colorBanda = when (tiempo.penalizacion) {
                    PenalizacionTiempo.DNF -> tema.diarioBermellon
                    PenalizacionTiempo.MAS_DOS -> tema.diarioOcre
                    PenalizacionTiempo.NINGUNA -> tema.diarioCobalto
                },
                textoBanda = if (tiempo.penalizacion == PenalizacionTiempo.MAS_DOS) tema.diarioTextoSobreOcre else tema.diarioTextoSobreTinta,
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                AnimatedContent(
                    targetState = valorLimpio,
                    transitionSpec = {
                        (fadeIn(tween(180)) + scaleIn(initialScale = 0.92f, animationSpec = MotionSpecs.bouncySpring()))
                            .togetherWith(fadeOut(tween(120)))
                    },
                    label = "detalleTimeDiario",
                ) { formatted ->
                    Text(
                        text = formatted,
                        style = TextStyle(
                            fontFamily = FontFamily.Serif,
                            fontSize = 46.sp,
                            fontWeight = FontWeight.Black,
                            fontFeatureSettings = "tnum",
                        ),
                        color = valorColor,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }

        if (!soloLectura) {
            val opciones = listOf(
                Triple(PenalizacionTiempo.NINGUNA, textoApp(R.string.practica_opcion_normal, "Normal"), tema.diarioEsmeralda),
                Triple(PenalizacionTiempo.MAS_DOS, "+2", tema.diarioOcre),
                Triple(PenalizacionTiempo.DNF, "DNF", tema.diarioBermellon),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                opciones.forEach { (pen, label, color) ->
                    val activo = tiempo.penalizacion == pen
                    val shape = RoundedCornerShape(6.dp)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(shape)
                            .background(if (activo) color else tema.superficie)
                            .border(1.4.dp, if (activo) color else tema.linea.copy(alpha = 0.65f), shape)
                            .clickable { onAplicarPenalizacion(pen) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = label.uppercase(),
                            fontFamily = mono,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp,
                            letterSpacing = 0.8.sp,
                            color = when {
                                !activo -> tema.texto
                                color == tema.diarioOcre -> tema.diarioTextoSobreOcre
                                else -> tema.diarioTextoSobreTinta
                            },
                        )
                    }
                }
            }
        }

        if (tiempo.scramble.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .recortePrensaDiario(tema, radio = 8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .marcasCortePrensa(tema.diarioReglaSuave)
                        .padding(16.dp),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        SelectionContainer {
                            Text(
                                text = colorearScrambleDiario(tiempo.scramble, tema),
                                fontFamily = mono,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                lineHeight = 21.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        ScrambleDiagramaCanvas(
                            scramble = tiempo.scramble,
                            categoria = categoria,
                            modifier = Modifier.fillMaxWidth().height(156.dp),
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            org.example.project.ui.components.AdaptiveActionButton(
                texto = textoApp(R.string.practica_compartir_fba5b, "Compartir"),
                onClick = compartir,
                enabled = !compartiendo,
                containerColor = tema.diarioCobalto,
                textColor = tema.diarioTextoSobreTinta,
                modifier = Modifier.weight(1f),
            )
            if (!soloLectura) {
                org.example.project.ui.components.AdaptiveActionButton(
                    texto = textoApp(R.string.practica_eliminar_5b5c9, "Eliminar"),
                    onClick = onEliminar,
                    containerColor = tema.diarioBermellon,
                    textColor = tema.diarioTextoSobreTinta,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun TiempoDetalleArcade(
    tiempo: Tiempo,
    categoria: String,
    compartir: () -> Unit,
    compartiendo: Boolean,
    onAplicarPenalizacion: (PenalizacionTiempo) -> Unit,
    onEliminar: () -> Unit,
    onCerrar: (() -> Unit)?,
    soloLectura: Boolean,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    val mono = LocalMonoFont.current
    val valorLimpio = remember(tiempo) { tiempo.texto(largo = true) }
    val valorColor = when (tiempo.penalizacion) {
        PenalizacionTiempo.DNF -> tema.arcadeRojo
        PenalizacionTiempo.MAS_DOS -> tema.colorMasDos
        PenalizacionTiempo.NINGUNA -> tema.texto
    }
    val colorBadge = when (tiempo.penalizacion) {
        PenalizacionTiempo.DNF -> tema.arcadeRojo
        PenalizacionTiempo.MAS_DOS -> tema.arcadeAmarillo
        PenalizacionTiempo.NINGUNA -> tema.arcadeCian
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f),
            ) {
                ArcadeEtiquetaPixel(
                    texto = categoria,
                    colorFondo = colorBadge,
                    colorTexto = tema.arcadeTextoContraste(colorBadge),
                    paso = 2.8.dp,
                )
                Text(
                    text = fechaHistorial(tiempo.fechaEpochMillis),
                    fontFamily = mono,
                    fontSize = 11.5.sp,
                    color = tema.textoSecundario,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ArcadeBotonPixelCircular(
                    icon = AppIcons.Share,
                    contentDescription = textoApp(R.string.practica_compartir_resultado_6a310, "Compartir resultado"),
                    colorBoton = tema.arcadeCian,
                    colorIcono = tema.arcadeTextoContraste(tema.arcadeCian),
                    enabled = !compartiendo,
                    onClick = compartir,
                )
                if (onCerrar != null) {
                    ArcadeBotonPixelCircular(
                        icon = AppIcons.Close,
                        contentDescription = textoApp(R.string.base_92eb39a140, "Cerrar"),
                        colorBoton = tema.superficie,
                        colorIcono = tema.texto,
                        onClick = onCerrar,
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .marcoPixelArcade(
                    fondo = if (tiempo.penalizacion == PenalizacionTiempo.DNF) tema.arcadeRojoFondo else tema.arcadeSuperficieProfunda,
                    borde = if (tiempo.penalizacion == PenalizacionTiempo.DNF) tema.arcadeRojo else tema.linea,
                    sombra = tema.arcadeSombra,
                    paso = 5.5.dp,
                    dobleLinea = true,
                )
                .padding(horizontal = 18.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            ArcadeEtiquetaPixel(
                texto = tiempo.categoria?.ifBlank { categoria } ?: categoria,
                colorFondo = colorBadge,
                colorTexto = tema.arcadeTextoContraste(colorBadge),
                paso = 3.dp,
            )
            AnimatedContent(
                targetState = valorLimpio,
                transitionSpec = {
                    (fadeIn(tween(180)) + scaleIn(initialScale = 0.92f, animationSpec = MotionSpecs.bouncySpring()))
                        .togetherWith(fadeOut(tween(120)))
                },
                label = "detalleTimeArcade",
            ) { formatted ->
                Text(
                    text = formatted,
                    style = TextStyle(
                        fontFamily = mono,
                        fontSize = 44.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = valorColor,
                    textAlign = TextAlign.Center,
                )
            }
        }

        if (!soloLectura) {
            val opciones = listOf(
                Triple(PenalizacionTiempo.NINGUNA, textoApp(R.string.practica_opcion_normal, "Normal"), tema.arcadeVerde),
                Triple(PenalizacionTiempo.MAS_DOS, "+2", tema.arcadeAmarillo),
                Triple(PenalizacionTiempo.DNF, "DNF", tema.arcadeRojo),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                opciones.forEach { (pen, label, color) ->
                    val activo = tiempo.penalizacion == pen
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .marcoPixelArcade(
                                fondo = if (activo) color else tema.arcadeSuperficieProfunda,
                                borde = if (activo) tema.arcadeSombra else tema.linea,
                                sombra = tema.arcadeSombra,
                                paso = 3.5.dp,
                                dobleLinea = false,
                                offsetSombraX = 1.5.dp,
                                offsetSombraY = if (activo) 3.dp else 2.dp,
                            )
                            .height(42.dp)
                            .clickable { onAplicarPenalizacion(pen) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = label.uppercase(),
                            fontFamily = FuenteArcade,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp,
                            color = if (activo) tema.arcadeTextoContraste(color) else tema.texto,
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        if (tiempo.scramble.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .marcoPixelArcade(
                        fondo = tema.arcadeSuperficieProfunda,
                        borde = tema.linea,
                        sombra = tema.arcadeSombra,
                        paso = 5.5.dp,
                        dobleLinea = true,
                    )
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SelectionContainer {
                    Text(
                        text = colorearScrambleArcade(tiempo.scramble, tema),
                        fontFamily = mono,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        lineHeight = 20.sp,
                    )
                }
                ArcadeDivisorPellets()
                ScrambleDiagramaCanvas(
                    scramble = tiempo.scramble,
                    categoria = tiempo.categoria?.ifBlank { categoria } ?: categoria,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(172.dp),
                )
            }
        }

        if (!soloLectura) {
            ArcadeBotonTextoPixel(
                texto = textoApp(R.string.practica_eliminar_tiempo_b9cf2, "Eliminar tiempo"),
                onClick = onEliminar,
                containerColor = tema.arcadeRojo,
                textColor = tema.arcadeTextoContraste(tema.arcadeRojo),
            )
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun TiempoDetalleTicket(
    tiempo: Tiempo,
    categoria: String,
    compartir: () -> Unit,
    compartiendo: Boolean,
    onAplicarPenalizacion: (PenalizacionTiempo) -> Unit,
    onEliminar: () -> Unit,
    onCerrar: (() -> Unit)?,
    soloLectura: Boolean,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    val mono = LocalMonoFont.current
    val categoriaVisible = tiempo.categoria?.ifBlank { categoria } ?: categoria

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TicketBotonIcono(
                icon = AppIcons.Share,
                contentDescription = textoApp(R.string.practica_compartir_fba5b, "Compartir"),
                containerColor = tema.ticketTeal,
                tint = tema.ticketTextoContraste(tema.ticketTeal),
                enabled = !compartiendo,
                onClick = compartir,
            )
            if (onCerrar != null) {
                Spacer(Modifier.width(8.dp))
                TicketBotonIcono(
                    icon = AppIcons.Close,
                    contentDescription = textoApp(R.string.base_92eb39a140, "Cerrar"),
                    containerColor = tema.superficie,
                    tint = tema.texto,
                    onClick = onCerrar,
                )
            }
        }

        // Tarjeta hero bicolor de pase de abordar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    val path = crearPathBoletoPerforadoHorizontal(
                        size = size,
                        radiusPx = 14.dp.toPx(),
                        notchPx = 6.5.dp.toPx(),
                        notchRatioY = 0.5f,
                    )
                    translate(left = 1.5.dp.toPx(), top = 3.dp.toPx()) {
                        drawPath(path, tema.ticketSombra)
                    }
                    drawPath(path, tema.ticketHeroIndigo)
                    drawPath(path, tema.ticketBorde, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.2.dp.toPx()))
                }
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                val colorValor = when (tiempo.penalizacion) {
                    PenalizacionTiempo.DNF -> Color(0xFFFF758F)
                    PenalizacionTiempo.MAS_DOS -> Color(0xFFFDE68A)
                    PenalizacionTiempo.NINGUNA -> Color.White
                }
                Text(
                    text = tiempo.texto(largo = true),
                    style = TextStyle(
                        fontFamily = mono,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Black,
                        fontFeatureSettings = "tnum",
                    ),
                    color = colorValor,
                    maxLines = 1,
                )
                Text(
                    text = fechaHistorial(tiempo.fechaEpochMillis),
                    fontFamily = mono,
                    fontSize = 12.5.sp,
                    color = Color.White.copy(alpha = 0.78f),
                )
            }
            TicketSelloGomaCircular(
                texto = categoriaVisible,
                colorTinta = Color(0xFFFF758F),
                rotacionGrados = -8f,
            )
        }

        if (!soloLectura) {
            val opciones = listOf(
                PenalizacionTiempo.NINGUNA to textoApp(R.string.practica_opcion_normal, "Normal"),
                PenalizacionTiempo.MAS_DOS to "+2",
                PenalizacionTiempo.DNF to "DNF",
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .drawBehind {
                        val td = 4.dp.toPx()
                        val nr = 3.5.dp.toPx()
                        val path = crearPathTiraRifaHorizontal(
                            size = size,
                            teethPerSide = 4,
                            toothDepthPx = td,
                            segmentos = opciones.size,
                            notchRadiusPx = nr,
                        )
                        translate(left = 1.dp.toPx(), top = 2.5.dp.toPx()) {
                            drawPath(path, tema.ticketSombra)
                        }
                        val innerW = (size.width - td * 2f).coerceAtLeast(1f)
                        val slotW = innerW / opciones.size
                        clipPath(path) {
                            drawRect(color = tema.superficie, topLeft = Offset.Zero, size = size)
                            opciones.forEachIndexed { idx, (pen, _) ->
                                if (tiempo.penalizacion == pen) {
                                    val c = when (pen) {
                                        PenalizacionTiempo.NINGUNA -> tema.ticketTeal
                                        PenalizacionTiempo.MAS_DOS -> tema.ticketOro
                                        PenalizacionTiempo.DNF -> tema.ticketCoral
                                    }
                                    val left = if (idx == 0) 0f else td + slotW * idx
                                    val right = if (idx == opciones.lastIndex) size.width else td + slotW * (idx + 1)
                                    drawRect(color = c, topLeft = Offset(left, 0f), size = androidx.compose.ui.geometry.Size(right - left, size.height))
                                }
                            }
                        }
                        drawPath(path, tema.ticketBorde, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.1.dp.toPx()))
                    }
                    .padding(horizontal = 4.dp),
            ) {
                Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                    opciones.forEach { (pen, label) ->
                        val activo = tiempo.penalizacion == pen
                        val colorFondoActivo = when (pen) {
                            PenalizacionTiempo.NINGUNA -> tema.ticketTeal
                            PenalizacionTiempo.MAS_DOS -> tema.ticketOro
                            PenalizacionTiempo.DNF -> tema.ticketCoral
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clickable(enabled = !tiempo.esDnfDeInspeccion) { onAplicarPenalizacion(pen) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = label.uppercase(),
                                fontFamily = FuenteTicket,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                letterSpacing = 0.6.sp,
                                color = if (activo) tema.ticketTextoContraste(colorFondoActivo) else tema.texto,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }

        if (tiempo.scramble.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .reciboDentadoDoble(
                        fondo = tema.superficie,
                        borde = tema.ticketBorde,
                        sombra = tema.ticketSombra,
                        franjaSuperior = tema.ticketTeal,
                    )
                    .padding(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SelectionContainer {
                    Text(
                        text = colorearScrambleTicket(tiempo.scramble, tema),
                        fontFamily = mono,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        lineHeight = 20.sp,
                    )
                }
                TicketDivisorPunteado()
                ScrambleDiagramaCanvas(
                    scramble = tiempo.scramble,
                    categoria = categoriaVisible,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(172.dp),
                )
            }
        }

        if (!soloLectura) {
            TicketBotonAccion(
                texto = textoApp(R.string.practica_eliminar_tiempo_b9cf2, "Eliminar tiempo"),
                onClick = onEliminar,
                containerColor = tema.ticketCoral,
                contentColor = tema.ticketTextoContraste(tema.ticketCoral),
                icono = AppIcons.Trash,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun TiempoDetallePlano(
    tiempo: Tiempo,
    categoria: String,
    compartir: () -> Unit,
    compartiendo: Boolean,
    onAplicarPenalizacion: (PenalizacionTiempo) -> Unit,
    onEliminar: () -> Unit,
    soloLectura: Boolean,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    val mono = LocalMonoFont.current
    val esDnf = tiempo.penalizacion == PenalizacionTiempo.DNF
    val esMasDos = tiempo.penalizacion == PenalizacionTiempo.MAS_DOS
    val colorAcento = when {
        esDnf -> tema.planoCoral
        esMasDos -> tema.planoAmarillo
        else -> tema.planoCian
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 4.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            PlanoSelloCategoria(texto = categoria, colorAcento = tema.planoCian)
            PlanoBotonHerramienta(
                icon = AppIcons.Share,
                contentDescription = textoApp(R.string.practica_compartir_fba5b, "Compartir"),
                colorAcento = tema.planoCian,
                enabled = !compartiendo,
                onClick = compartir,
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .marcoCrucePlano(
                    fondo = tema.superficie,
                    borde = tema.planoBorde,
                    colorEscuadra = colorAcento,
                    overshoot = 7.dp,
                    largoEscuadra = 14.dp,
                    grosorBorde = 1.4.dp,
                )
                .padding(horizontal = 16.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = tiempo.texto(largo = true),
                style = TextStyle(
                    fontFamily = FuentePlano,
                    fontSize = 44.sp,
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum",
                ),
                color = when {
                    esDnf -> tema.colorPeligro
                    esMasDos -> tema.colorMasDos
                    else -> tema.texto
                },
                textAlign = TextAlign.Center,
            )
            Text(
                text = fechaHistorial(tiempo.fechaEpochMillis),
                fontFamily = mono,
                fontSize = 13.sp,
                color = tema.textoSecundario,
            )
        }

        if (!soloLectura) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(
                    PenalizacionTiempo.NINGUNA to "OK",
                    PenalizacionTiempo.MAS_DOS to "+2",
                    PenalizacionTiempo.DNF to "DNF",
                ).forEach { (pen, label) ->
                    val activo = tiempo.penalizacion == pen
                    val c = when (pen) {
                        PenalizacionTiempo.DNF -> tema.planoCoral
                        PenalizacionTiempo.MAS_DOS -> tema.planoAmarillo
                        PenalizacionTiempo.NINGUNA -> tema.planoCian
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .placaChaflanPlano(
                                fondo = if (activo) tema.planoHeroFondo else tema.planoCapaFondo(c),
                                borde = if (activo) c else tema.planoBorde,
                                chaflan = 6.dp,
                                grosorBorde = if (activo) 1.6.dp else 1.2.dp,
                            )
                            .selectable(
                                selected = activo,
                                role = Role.RadioButton,
                                enabled = !tiempo.esDnfDeInspeccion,
                                onClick = { onAplicarPenalizacion(pen) },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = label,
                            fontFamily = FuentePlano,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = if (activo) Color.White else c,
                        )
                    }
                }
            }
        }

        if (tiempo.scramble.isNotEmpty()) {
            CotaSeccionPlano(
                titulo = textoApp(R.string.practica_scramble_8a789, "Scramble"),
                colorAcento = tema.planoCian,
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .marcoCrucePlano(
                        fondo = tema.planoSuperficieProfunda,
                        borde = tema.planoBorde,
                        colorEscuadra = tema.planoCian,
                        overshoot = 6.dp,
                        largoEscuadra = 12.dp,
                        grosorBorde = 1.2.dp,
                    )
                    .padding(14.dp),
                contentAlignment = Alignment.Center,
            ) {
                SelectionContainer {
                    Text(
                        text = colorearScramblePlano(tiempo.scramble, tema),
                        fontFamily = mono,
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            ScrambleDiagramaCanvas(
                scramble = tiempo.scramble,
                categoria = categoria,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .padding(8.dp),
            )
        }

        if (!soloLectura) {
            PlanoBotonAccion(
                texto = textoApp(R.string.practica_eliminar_tiempo_b9cf2, "Eliminar tiempo"),
                onClick = onEliminar,
                containerColor = tema.planoCoral,
                textColor = Color.White,
                icono = AppIcons.Trash,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Preview(showBackground = true)
@Composable
private fun TiempoDetalleRetroPreview() {
    TimeCuberTheme(TemaVisual.RetroClaro) {
        Column(modifier = Modifier.background(TemaVisual.RetroClaro.fondo).padding(top = 16.dp)) {
            TiempoDetalleContent(PreviewSampleData.tiemposDemo[4], "3x3", {}, {})
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TiempoDetalleNormalPreview() {
    TimeCuberTheme(TemaApp.AZUL_NOCHE) {
        Column(modifier = Modifier.background(TemaApp.AZUL_NOCHE.superficie).padding(top = 16.dp)) {
            TiempoDetalleContent(PreviewSampleData.tiemposDemo[4], "3x3", {}, {})
        }
    }
}
