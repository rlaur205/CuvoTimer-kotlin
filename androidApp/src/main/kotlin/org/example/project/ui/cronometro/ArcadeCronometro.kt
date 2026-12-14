package org.example.project.ui.cronometro

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInParent
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.R
import org.example.project.domain.avg
import org.example.project.domain.formatoPromedio
import org.example.project.domain.mediaTotal
import org.example.project.domain.mejorTiempo
import org.example.project.domain.mo3
import org.example.project.domain.peorTiempo
import org.example.project.model.AjustesConfig
import org.example.project.model.PenalizacionTiempo
import org.example.project.model.PuzzleCatalog
import org.example.project.platform.textoApp
import org.example.project.theme.FuenteArcade
import org.example.project.theme.FuenteMonoCuvo
import org.example.project.theme.LocalTemaApp
import org.example.project.theme.colorMasDos
import org.example.project.ui.arcade.ArcadeBotonPixelCircular
import org.example.project.ui.arcade.arcadeAmarillo
import org.example.project.ui.arcade.arcadeAzul
import org.example.project.ui.arcade.arcadeCian
import org.example.project.ui.arcade.arcadeMagenta
import org.example.project.ui.arcade.arcadeNaranja
import org.example.project.ui.arcade.arcadeRojo
import org.example.project.ui.arcade.arcadeRojoFondo
import org.example.project.ui.arcade.arcadeSombra
import org.example.project.ui.arcade.arcadeSuperficieProfunda
import org.example.project.ui.arcade.arcadeTextoSobreClaro
import org.example.project.ui.arcade.arcadeTextoSobreOscuro
import org.example.project.ui.arcade.arcadeVerde
import org.example.project.ui.arcade.arcadeVerdeFondo
import org.example.project.ui.arcade.colorearScrambleArcade
import org.example.project.ui.arcade.fondoArcade
import org.example.project.ui.arcade.marcoPixelArcade
import org.example.project.ui.components.MotionSpecs
import org.example.project.ui.icons.AppIcons
import org.example.project.viewmodel.EstadoScramble
import org.example.project.viewmodel.RubikUiState

/**
 * Cronómetro en diseño Arcade retro 8-bit:
 * - Marcos pixelados escalonados (sin bordes suaves), botones en círculo pixelado 3D y LEDs cuadrados.
 * - Visor CRT para la mezcla, mira cuadrada en esquinas y consola unificada inferior.
 */
@Composable
internal fun ArcadeCronometro(
    state: RubikUiState,
    onIniciarInspeccion: () -> Unit,
    onIniciar: () -> Unit,
    onDetener: () -> Unit,
    onBorrarUltimo: (String) -> Unit,
    onNuevoScramble: () -> Unit,
    onCompetencia: () -> Unit,
    modifier: Modifier = Modifier,
    dockBottomPadding: Dp = 0.dp,
) {
    val tema = LocalTemaApp.current
    val mono = FuenteMonoCuvo
    val ajustes = state.ajustes
    val sesion = state.sesionActual
    val enCurso = state.timerState.enCurso
    val scrambleListo = state.estadoScramble == EstadoScramble.LISTO && state.scrambleActual.isNotEmpty()

    var borrarId by remember { mutableStateOf<String?>(null) }
    var expandido by remember { mutableStateOf(false) }

    val tamanoScrambleSp = ajustes.tamanoScramble.tamanoFuenteAjustado(sesion.categoria)
    val esMezclaLarga = PuzzleCatalog.esMezclaLarga(sesion.categoria)
    val mejorId = remember(sesion.tiempos) { mejorTiempo(sesion.tiempos)?.id }

    var rootTopLeft by remember { mutableStateOf(Offset.Zero) }
    var arcadeSlotRect by remember { mutableStateOf<Rect?>(null) }
    val chromeAlpha by animateFloatAsState(
        targetValue = if (enCurso) 0f else 1f,
        animationSpec = tween(180),
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .fondoArcade(tema, intentoActivo = enCurso)
            .onGloballyPositioned { coords ->
                rootTopLeft = coords.positionInRoot()
            },
    ) {
        val resumenDesplazable = cronometroEnDosColumnas() || maxHeight < 560.dp
        val altoResumen = maxHeight * if (resumenDesplazable) .30f else .42f

        TimerArea(
            timerState = state.timerState,
            inspeccion15s = ajustes.inspeccion15s,
            avisosInspeccion = ajustes.avisosInspeccion,
            ocultarTiempoCorriendo = ajustes.ocultarTiempoCorriendo,
            mantenerParaIniciar = ajustes.mantenerParaIniciar,
            tiempoEspera = AjustesConfig.esperaValida(ajustes.tiempoEspera),
            colorListo = ajustes.colorListo.color(tema.esOscuro),
            tamanoTimer = AjustesConfig.tamanoTimerValido(ajustes.tamanoTimer),
            fuenteTimer = ajustes.fuenteTimer,
            resultadoEnReposo = state.resultadoCronometro,
            onIniciarInspeccion = onIniciarInspeccion,
            onIniciar = onIniciar,
            onDetener = onDetener,
            marcaInspeccionExterna = state.marcaInspeccion,
            marcaResolucionExterna = state.marcaResolucion,
            gestosHabilitados = scrambleListo || state.timerState.estaCorriendo,
            terminalFrameRect = arcadeSlotRect,
            terminalFrameAlpha = chromeAlpha,
            mostrarRecordPersonal = state.resultadoCronometro?.id?.let { it == mejorId } == true,
            modifier = Modifier.fillMaxSize(),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(if (dockBottomPadding > 0.dp) Modifier.navigationBarsPadding().padding(bottom = dockBottomPadding) else Modifier),
        ) {
            val topBlocker = remember { MutableInteractionSource() }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 6.dp)
                    .graphicsLayer { alpha = chromeAlpha }
                    .then(
                        if (!enCurso) Modifier.clickable(interactionSource = topBlocker, indication = null, onClick = {})
                        else Modifier,
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .marcoPixelArcade(
                                fondo = tema.arcadeAmarillo,
                                borde = tema.arcadeSombra,
                                sombra = tema.arcadeSombra,
                                paso = 3.5.dp,
                                dobleLinea = false,
                                offsetSombraX = 2.dp,
                                offsetSombraY = 3.dp,
                            )
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                    ) {
                        Text(
                            text = sesion.categoria,
                            fontFamily = FuenteArcade,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = tema.arcadeTextoSobreClaro,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Text(
                        text = sesion.nombre,
                        fontFamily = FuenteArcade,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = tema.texto,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ArcadeBotonPixelCircular(
                        icon = AppIcons.Trophy,
                        contentDescription = textoApp(R.string.practica_competir_42506, "Competir"),
                        colorBoton = tema.arcadeAmarillo,
                        colorIcono = tema.arcadeTextoSobreClaro,
                        enabled = !enCurso,
                        onClick = onCompetencia,
                    )
                    val ultimoId = sesion.tiempos.lastOrNull()?.id
                    ArcadeBotonPixelCircular(
                        icon = AppIcons.Trash,
                        contentDescription = textoApp(R.string.practica_eliminar_ultimo_tiempo_fcddd, "Eliminar último tiempo"),
                        colorBoton = tema.arcadeRojo,
                        colorIcono = tema.arcadeTextoSobreOscuro,
                        enabled = ultimoId != null && !enCurso,
                        onClick = { if (ultimoId != null) borrarId = ultimoId },
                    )
                    DiagramaAnclado(state, scrambleListo && !enCurso) { abrir ->
                        ArcadeBotonPixelCircular(
                            icon = AppIcons.CubeDiagram,
                            contentDescription = textoApp(R.string.practica_ver_diagrama_f8752, "Ver diagrama"),
                            colorBoton = tema.arcadeCian,
                            colorIcono = if (tema.esOscuro) tema.arcadeTextoSobreClaro else tema.arcadeTextoSobreOscuro,
                            enabled = scrambleListo && !enCurso,
                            onClick = abrir,
                        )
                    }
                }
            }

            if (ajustes.mostrarScramble) {
                val scrambleBlocker = remember { MutableInteractionSource() }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(top = 6.dp)
                        .graphicsLayer { alpha = chromeAlpha }
                        .then(
                            if (!enCurso) Modifier.clickable(interactionSource = scrambleBlocker, indication = null, onClick = {})
                            else Modifier,
                        )
                        .marcoPixelArcade(
                            fondo = tema.arcadeSuperficieProfunda,
                            borde = tema.linea,
                            sombra = tema.arcadeSombra,
                            paso = 5.5.dp,
                            dobleLinea = true,
                            offsetSombraX = 2.dp,
                            offsetSombraY = 4.dp,
                        )
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .size(5.dp)
                            .background(tema.arcadeVerde),
                    )
                    when (state.estadoScramble) {
                        EstadoScramble.LISTO -> {
                            val scrollScramble = rememberScrollState()
                            SelectionContainer(
                                Modifier
                                    .heightIn(max = if (esMezclaLarga) 128.dp else 110.dp)
                                    .verticalScroll(scrollScramble),
                            ) {
                                Text(
                                    text = colorearScrambleArcade(state.scrambleActual, tema),
                                    textAlign = TextAlign.Center,
                                    style = ajustes.fuenteScramble.textStyle(
                                        sizeSp = tamanoScrambleSp,
                                        weightOverride = FontWeight.Bold,
                                        monoFontOverride = mono,
                                    ).copy(lineHeight = (tamanoScrambleSp * 1.38f).sp),
                                )
                            }
                        }
                        EstadoScramble.ERROR -> Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = textoApp(R.string.practica_no_se_pudo_generar_la_mezcla_92453, "No se pudo generar la mezcla."),
                                fontFamily = mono,
                                fontSize = 12.sp,
                                color = tema.colorPeligro,
                            )
                            TextButton(onClick = onNuevoScramble) {
                                Text(
                                    text = textoApp(R.string.practica_reintentar_17965, "Reintentar").uppercase(),
                                    fontFamily = FuenteArcade,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = tema.arcadeAmarillo,
                                )
                            }
                        }
                        EstadoScramble.PREPARANDO -> Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = tema.arcadeCian,
                            )
                            Text(
                                text = textoApp(R.string.practica_preparando_mezcla_e8da3, "Preparando mezcla…"),
                                fontFamily = mono,
                                fontSize = 12.sp,
                                color = tema.textoSecundario,
                            )
                        }
                    }
                }
            } else if (sesion.tiempos.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(top = 14.dp)
                        .graphicsLayer { alpha = chromeAlpha },
                ) {
                    RecientesArcadeCinta(state = state, mejorId = mejorId)
                }
            }

            // Campo de juego central con miras cuadradas CRT en las 4 esquinas
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 10.dp)
                    .onGloballyPositioned { coords ->
                        val rect = coords.boundsInParent()
                        val rootOffset = coords.positionInRoot()
                        val localLeft = rootOffset.x - rootTopLeft.x
                        val localTop = rootOffset.y - rootTopLeft.y
                        arcadeSlotRect = Rect(
                            left = localLeft,
                            top = localTop,
                            right = localLeft + rect.width,
                            bottom = localTop + rect.height,
                        )
                    }
                    .drawBehind {
                        if (chromeAlpha <= 0.02f) return@drawBehind
                        val c = tema.linea.copy(alpha = 0.45f * chromeAlpha)
                        val len = 14.dp.toPx()
                        val sw = 2.dp.toPx()
                        val w = size.width
                        val h = size.height
                        drawLine(c, Offset(0f, 0f), Offset(len, 0f), sw, StrokeCap.Square)
                        drawLine(c, Offset(0f, 0f), Offset(0f, len), sw, StrokeCap.Square)
                        drawLine(c, Offset(w - len, 0f), Offset(w, 0f), sw, StrokeCap.Square)
                        drawLine(c, Offset(w, 0f), Offset(w, len), sw, StrokeCap.Square)
                        drawLine(c, Offset(0f, h - len), Offset(0f, h), sw, StrokeCap.Square)
                        drawLine(c, Offset(0f, h), Offset(len, h), sw, StrokeCap.Square)
                        drawLine(c, Offset(w - len, h), Offset(w, h), sw, StrokeCap.Square)
                        drawLine(c, Offset(w, h - len), Offset(w, h), sw, StrokeCap.Square)
                    },
            )

            // Bloque inferior: últimos 5 + consola unificada de marcador arcade
            val bottomBlocker = remember { MutableInteractionSource() }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 10.dp)
                    .graphicsLayer { alpha = chromeAlpha }
                    .then(
                        if (!enCurso) Modifier.clickable(interactionSource = bottomBlocker, indication = null, onClick = {})
                        else Modifier,
                    ),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (ajustes.mostrarScramble && sesion.tiempos.isNotEmpty()) {
                    RecientesArcadeCinta(state = state, mejorId = mejorId)
                }

                val contentCol: @Composable () -> Unit = {
                    val stats = sesion.tiempos
                    val peorId = remember(stats) { peorTiempo(stats)?.id }
                    val media = remember(stats) { formatoPromedio(mediaTotal(stats)) }
                    val mejor = remember(stats, mejorId) { stats.firstOrNull { it.id == mejorId }?.texto(largo = true) ?: "—" }
                    val peor = remember(stats, peorId) { stats.firstOrNull { it.id == peorId }?.texto(largo = true) ?: "—" }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .marcoPixelArcade(
                                fondo = tema.arcadeSuperficieProfunda,
                                borde = tema.linea,
                                sombra = tema.arcadeSombra,
                                paso = 5.5.dp,
                                dobleLinea = true,
                                offsetSombraX = 2.dp,
                                offsetSombraY = 4.dp,
                            )
                            .clickable(
                                enabled = !enCurso,
                                role = Role.Button,
                                onClick = { expandido = !expandido },
                            )
                            .animateContentSize(MotionSpecs.snappySpring())
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            SlotMarcadorArcade(
                                titulo = textoApp(R.string.practica_solves_a3b22, "Solves"),
                                valor = stats.size.toString(),
                                colorAcento = tema.arcadeAmarillo,
                                modifier = Modifier.weight(1f),
                            )
                            DivisorVerticalArcade()
                            SlotMarcadorArcade(
                                titulo = textoApp(R.string.practica_media_3b563, "Media"),
                                valor = media,
                                colorAcento = tema.arcadeCian,
                                modifier = Modifier.weight(1f),
                            )
                            DivisorVerticalArcade()
                            SlotMarcadorArcade(
                                titulo = textoApp(R.string.practica_mejor_d802d, "Mejor"),
                                valor = mejor,
                                colorAcento = tema.arcadeVerde,
                                modifier = Modifier.weight(1f),
                            )
                            DivisorVerticalArcade()
                            SlotMarcadorArcade(
                                titulo = textoApp(R.string.practica_peor_ea991, "Peor"),
                                valor = peor,
                                colorAcento = tema.arcadeRojo,
                                modifier = Modifier.weight(1f),
                            )
                        }

                        AnimatedVisibility(
                            visible = expandido,
                            enter = fadeIn(tween(150)) + expandVertically(MotionSpecs.snappySpring()),
                            exit = fadeOut(tween(110)) + shrinkVertically(MotionSpecs.snappySpring()),
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Canvas(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .padding(horizontal = 8.dp),
                                ) {
                                    val sq = 3.5.dp.toPx()
                                    val step = 10.dp.toPx()
                                    var x = 0f
                                    val top = (size.height - sq) / 2f
                                    val dotC = tema.linea.copy(alpha = 0.55f)
                                    while (x + sq <= size.width) {
                                        drawRect(dotC, topLeft = Offset(x, top), size = Size(sq, sq))
                                        x += step
                                    }
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(IntrinsicSize.Min),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    SlotMarcadorArcade(
                                        titulo = "MO3",
                                        valor = formatoPromedio(mo3(stats)),
                                        colorAcento = tema.arcadeMagenta,
                                        modifier = Modifier.weight(1f),
                                    )
                                    DivisorVerticalArcade()
                                    SlotMarcadorArcade(
                                        titulo = "AO5",
                                        valor = formatoPromedio(avg(stats, 5)),
                                        colorAcento = tema.arcadeAzul,
                                        modifier = Modifier.weight(1f),
                                    )
                                    DivisorVerticalArcade()
                                    SlotMarcadorArcade(
                                        titulo = "AO12",
                                        valor = formatoPromedio(avg(stats, 12)),
                                        colorAcento = tema.arcadeNaranja,
                                        modifier = Modifier.weight(1f),
                                    )
                                    DivisorVerticalArcade()
                                    SlotMarcadorArcade(
                                        titulo = "AO50",
                                        valor = formatoPromedio(avg(stats, 50)),
                                        colorAcento = tema.arcadeVerde,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }
                    }
                }

                if (resumenDesplazable && expandido) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = altoResumen)
                            .verticalScroll(rememberScrollState()),
                    ) {
                        contentCol()
                    }
                } else {
                    contentCol()
                }
            }
        }
    }

    borrarId?.let { id ->
        AlertDialog(
            onDismissRequest = { borrarId = null },
            shape = RoundedCornerShape(0.dp),
            containerColor = tema.superficie,
            title = {
                Text(
                    textoApp(R.string.practica_eliminar_tiempo_b9cf2, "Eliminar tiempo"),
                    fontFamily = FuenteArcade,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = tema.texto,
                )
            },
            text = {
                val objetivo = sesion.tiempos.firstOrNull { it.id == id }
                if (objetivo != null) {
                    Text(objetivo.texto(largo = true), fontFamily = mono, color = tema.textoSecundario)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onBorrarUltimo(id)
                        borrarId = null
                    },
                ) {
                    Text(
                        textoApp(R.string.practica_eliminar_5b5c9, "Eliminar").uppercase(),
                        fontFamily = FuenteArcade,
                        fontWeight = FontWeight.Bold,
                        color = tema.colorPeligro,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { borrarId = null }) {
                    Text(
                        textoApp(R.string.practica_cancelar_84760, "Cancelar").uppercase(),
                        fontFamily = FuenteArcade,
                        color = tema.textoSecundario,
                    )
                }
            },
        )
    }
}

@Composable
private fun DivisorVerticalArcade() {
    val tema = LocalTemaApp.current
    Box(
        modifier = Modifier
            .width(1.dp)
            .fillMaxHeight()
            .padding(vertical = 4.dp)
            .background(tema.linea.copy(alpha = 0.45f)),
    )
}

@Composable
private fun RecientesArcadeCinta(
    state: RubikUiState,
    mejorId: String?,
) {
    val tema = LocalTemaApp.current
    val mono = FuenteMonoCuvo
    val recientes = state.sesionActual.tiempos.takeLast(5)
    val mejorRecienteId = remember(recientes) { mejorTiempo(recientes)?.id }
    val peorRecienteId = remember(recientes) { peorTiempo(recientes)?.id }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        recientes.forEach { t ->
            val esMejor = t.id == mejorRecienteId || t.id == mejorId
            val esPeor = t.id == peorRecienteId && !esMejor
            val colorBorde = when {
                esMejor -> tema.arcadeVerde
                esPeor || t.penalizacion == PenalizacionTiempo.DNF -> tema.arcadeRojo
                t.penalizacion == PenalizacionTiempo.MAS_DOS -> tema.colorMasDos
                else -> tema.linea
            }
            val fondo = when {
                esMejor -> tema.arcadeVerdeFondo
                esPeor || t.penalizacion == PenalizacionTiempo.DNF -> tema.arcadeRojoFondo
                else -> tema.superficie
            }
            val colorTexto = when {
                esMejor -> tema.arcadeVerde
                esPeor || t.penalizacion == PenalizacionTiempo.DNF -> tema.arcadeRojo
                t.penalizacion == PenalizacionTiempo.MAS_DOS -> tema.colorMasDos
                else -> tema.texto
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .marcoPixelArcade(
                        fondo = fondo,
                        borde = colorBorde,
                        sombra = tema.arcadeSombra,
                        paso = 3.5.dp,
                        dobleLinea = false,
                        offsetSombraX = 1.5.dp,
                        offsetSombraY = 2.5.dp,
                    )
                    .padding(horizontal = 4.dp, vertical = 7.dp),
                contentAlignment = Alignment.Center,
            ) {
                BasicText(
                    text = t.texto(largo = false),
                    style = TextStyle(
                        fontFamily = mono,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.5.sp,
                        color = colorTexto,
                        textAlign = TextAlign.Center,
                        fontFeatureSettings = "tnum",
                    ),
                    maxLines = 1,
                    softWrap = false,
                    autoSize = TextAutoSize.StepBased(
                        minFontSize = 10.5.sp,
                        maxFontSize = 14.5.sp,
                    ),
                )
            }
        }
    }
}

@Composable
private fun SlotMarcadorArcade(
    titulo: String,
    valor: String,
    colorAcento: Color,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    val mono = FuenteMonoCuvo
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        BasicText(
            text = valor,
            style = TextStyle(
                fontFamily = mono,
                fontWeight = FontWeight.Black,
                fontSize = 20.sp,
                color = colorAcento,
                textAlign = TextAlign.Center,
                fontFeatureSettings = "tnum",
            ),
            maxLines = 1,
            softWrap = false,
            autoSize = TextAutoSize.StepBased(
                minFontSize = 12.sp,
                maxFontSize = 20.sp,
            ),
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .background(colorAcento),
            )
            Text(
                text = titulo.uppercase(),
                fontFamily = mono,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                letterSpacing = 0.4.sp,
                color = tema.textoSecundario,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
