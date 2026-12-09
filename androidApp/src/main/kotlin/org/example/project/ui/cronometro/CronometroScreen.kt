package org.example.project.ui.cronometro

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInParent
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.model.AjustesConfig
import org.example.project.model.PenalizacionTiempo
import org.example.project.model.PuzzleCatalog
import org.example.project.theme.LocalModoRetro
import org.example.project.theme.LocalMonoFont
import org.example.project.theme.LocalTemaApp
import org.example.project.theme.TemaApp
import org.example.project.theme.TemaVisual
import org.example.project.ui.components.AdaptiveCard
import org.example.project.ui.components.AdaptiveIconButton
import org.example.project.ui.components.BrutalCard
import org.example.project.ui.components.BrutalIconButton
import org.example.project.ui.components.BrutalPillTag
import org.example.project.ui.components.BrutalStampBadge
import org.example.project.ui.components.MotionSpecs
import org.example.project.ui.components.PreviewSampleData
import org.example.project.ui.components.TimeCuberTheme
import org.example.project.ui.icons.AppIcons
import org.example.project.ui.icons.ScrambleDiagramaCanvas
import org.example.project.viewmodel.RubikUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CronometroScreen(
    state: RubikUiState,
    onIniciarInspeccion: () -> Unit = {},
    onIniciar: (PenalizacionTiempo) -> Unit,
    onInspeccionDnf: () -> Unit = {},
    onDetener: (Double) -> Unit,
    onBorrarUltimo: () -> Unit,
    onNuevoScramble: () -> Unit,
    modifier: Modifier = Modifier,
    dockBottomPadding: Dp = 0.dp,
    onCompetencia: () -> Unit = {},
) {
    val tema = LocalTemaApp.current
    val retro = LocalModoRetro.current
    val ajustes = state.ajustes
    val sesion = state.sesionActual
    val enCurso = state.timerState.enCurso

    var mostrarDiagrama by remember { mutableStateOf(false) }
    var mostrarPromedios by remember { mutableStateOf(false) }
    var refreshSpins by remember { mutableIntStateOf(0) }
    val refreshRotation by animateFloatAsState(
        targetValue = refreshSpins * 360f,
        animationSpec = MotionSpecs.smoothSpring(),
    )

    val tamanoScrambleSp = ajustes.tamanoScramble.tamanoFuenteAjustado(sesion.categoria)
    val esMezclaLarga = PuzzleCatalog.esMezclaLarga(sesion.categoria)

    var rootTopLeft by remember { mutableStateOf(androidx.compose.ui.geometry.Offset.Zero) }
    var retroSlotRect by remember { mutableStateOf<Rect?>(null) }
    val retroChromeAlpha by animateFloatAsState(
        targetValue = if (enCurso) 0f else 1f,
        animationSpec = tween(180),
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(tema.fondo)
            .onGloballyPositioned { coords ->
                rootTopLeft = coords.positionInRoot()
            },
    ) {
        // Área del cronómetro:
        // - En Modo Retro: ocupa 100% de la pantalla para capturar toques en curso, y dibuja el marco
        //   Neo-Brutalista + dígitos exactamente en el hueco central medido (0 px de salto al iniciar).
        // - En Modo Normal: fijado al centro absoluto de toda la pantalla.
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
            onInspeccionDnf = onInspeccionDnf,
            onDetener = onDetener,
            retroFrameRect = if (retro) retroSlotRect else null,
            retroFrameAlpha = retroChromeAlpha,
            modifier = Modifier.fillMaxSize(),
        )

        if (retro) {
            val topBlocker = remember { MutableInteractionSource() }
            val bottomBlocker = remember { MutableInteractionSource() }
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .then(if (dockBottomPadding > 0.dp) Modifier.navigationBarsPadding().padding(bottom = dockBottomPadding) else Modifier)
                    .graphicsLayer { alpha = retroChromeAlpha },
            ) {
                // Header superior + scramble (bloquea toques solo cuando !enCurso)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (!enCurso) {
                                Modifier.clickable(interactionSource = topBlocker, indication = null, onClick = {})
                            } else Modifier,
                        ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        BrutalIconButton(
                            icon = AppIcons.Trophy, contentDescription = "Competir",
                            onClick = onCompetencia, containerColor = tema.retroCoral,
                            tint = tema.retroTintaOscura, enabled = !enCurso,
                        )
                        BrutalStampBadge(
                            texto = "${sesion.categoria} · ${sesion.nombre}",
                            backgroundColor = tema.retroNaranja,
                            textColor = tema.retroTintaOscura,
                            modifier = Modifier.weight(1f, fill = false).padding(start = 8.dp),
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(start = 10.dp),
                        ) {
                            BrutalIconButton(
                                icon = AppIcons.Trash,
                                contentDescription = "Eliminar último tiempo",
                                onClick = { if (!enCurso) onBorrarUltimo() },
                                containerColor = tema.retroCoral,
                                tint = tema.retroTintaOscura,
                                enabled = !enCurso && sesion.tiempos.isNotEmpty(),
                            )
                            BrutalIconButton(
                                icon = AppIcons.CubeDiagram,
                                contentDescription = "Ver diagrama",
                                onClick = { if (!enCurso && state.scrambleActual.isNotEmpty()) mostrarDiagrama = true },
                                containerColor = tema.retroAmarillo,
                                tint = tema.retroTintaOscura,
                                enabled = !enCurso,
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateContentSize(MotionSpecs.smoothSpring())
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (!ajustes.mostrarScramble) {
                            UltimosTiemposBurbujaSuperior(
                                tiempos = sesion.tiempos,
                                categoria = sesion.categoria,
                            )
                        } else {
                            BrutalCard(
                                radius = 20.dp,
                                containerColor = tema.retroLila,
                                onClick = if (!enCurso) ({ onNuevoScramble() }) else null,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .animateContentSize(MotionSpecs.smoothSpring())
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    AnimatedContent(
                                        targetState = state.scrambleActual,
                                        transitionSpec = {
                                            (fadeIn(tween(220)) + slideInVertically(MotionSpecs.smoothSpring()) { it / 4 })
                                                .togetherWith(fadeOut(tween(140)) + slideOutVertically(tween(140)) { -it / 4 })
                                        },
                                        label = "scrambleRetroTransition",
                                    ) { scrambleText ->
                                        if (scrambleText.isEmpty()) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            ) {
                                                CircularProgressIndicator(strokeWidth = 2.dp, color = tema.retroTintaOscura, modifier = Modifier.width(16.dp).height(16.dp))
                                                Text(
                                                    "Preparando mezcla…",
                                                    fontFamily = LocalMonoFont.current,
                                                    color = tema.retroTintaOscura.copy(alpha = 0.72f),
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold,
                                                )
                                            }
                                        } else {
                                            val scrollModifier = if (mostrarPromedios && esMezclaLarga) {
                                                Modifier.heightIn(max = 132.dp).verticalScroll(rememberScrollState())
                                            } else {
                                                Modifier
                                            }
                                            Box(modifier = scrollModifier) {
                                                Text(
                                                    text = scrambleText,
                                                    style = ajustes.fuenteScramble.textStyle(
                                                        sizeSp = tamanoScrambleSp,
                                                        weightOverride = if (ajustes.fuenteScramble.id == "predeterminado") FontWeight.Bold else null,
                                                        monoFontOverride = LocalMonoFont.current,
                                                    ),
                                                    color = tema.retroTintaOscura,
                                                    textAlign = TextAlign.Center,
                                                    lineHeight = (tamanoScrambleSp * 1.35f).sp,
                                                    modifier = Modifier.fillMaxWidth(),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Hueco transparente que reporta su posición exacta al TimerArea (sin interceptar toques)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .onGloballyPositioned { coords ->
                            val pos = coords.positionInRoot() - rootTopLeft
                            retroSlotRect = Rect(
                                left = pos.x,
                                top = pos.y,
                                right = pos.x + coords.size.width,
                                bottom = pos.y + coords.size.height,
                            )
                        },
                )

                // Resumen inferior (5 tiempos recientes + barra menta)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (!enCurso) {
                                Modifier.clickable(interactionSource = bottomBlocker, indication = null, onClick = {})
                            } else Modifier,
                        ),
                ) {
                    EstadisticasCronometro(
                        tiempos = sesion.tiempos,
                        mostrarPromedios = mostrarPromedios,
                        onTogglePromedios = { if (!enCurso) mostrarPromedios = !mostrarPromedios },
                        mostrarRecientes = ajustes.mostrarScramble,
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 8.dp),
                    )
                }
            }
        } else {
            // MODO NORMAL: sin cambios (capas flotantes sobre TimerArea centrado en toda la pantalla)
            AnimatedVisibility(
                visible = !enCurso,
                enter = fadeIn(tween(220)) + slideInVertically(MotionSpecs.smoothSpring()) { -it / 2 },
                exit = fadeOut(tween(140)) + slideOutVertically(tween(150)) { -it / 2 },
                modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth(),
            ) {
                val topBlocker = remember { MutableInteractionSource() }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(interactionSource = topBlocker, indication = null, onClick = {}),
                ) {
                    Box(
                        modifier = Modifier.fillMaxWidth().statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        // Reserva el mismo espacio a ambos lados para centrar el nombre en pantalla.
                        Text(
                            text = sesion.nombre,
                            color = tema.texto,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 128.dp),
                        )
                        AdaptiveIconButton(
                            icon = AppIcons.Trophy,
                            contentDescription = "Competir",
                            onClick = onCompetencia,
                            enabled = !enCurso,
                            tint = tema.acento,
                            modifier = Modifier.align(Alignment.CenterStart),
                        )
                        Row(
                            modifier = Modifier.align(Alignment.CenterEnd),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            AdaptiveIconButton(
                                icon = AppIcons.Trash, contentDescription = "Eliminar último tiempo",
                                onClick = onBorrarUltimo, tint = tema.colorPeligro,
                                enabled = sesion.tiempos.isNotEmpty(),
                            )
                            AdaptiveIconButton(
                                icon = AppIcons.Refresh,
                                contentDescription = "Nuevo scramble",
                                onClick = {
                                    refreshSpins++
                                    onNuevoScramble()
                                },
                                tint = tema.textoSecundario,
                                iconRotation = refreshRotation,
                            )
                            AdaptiveIconButton(
                                icon = AppIcons.CubeDiagram,
                                contentDescription = "Ver diagrama",
                                onClick = { if (state.scrambleActual.isNotEmpty()) mostrarDiagrama = true },
                                tint = tema.acento,
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateContentSize(MotionSpecs.smoothSpring())
                            .padding(
                                horizontal = if (ajustes.mostrarScramble) 24.dp else 18.dp,
                                vertical = 10.dp,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (!ajustes.mostrarScramble) {
                            UltimosTiemposBurbujaSuperior(
                                tiempos = sesion.tiempos,
                                categoria = sesion.categoria,
                            )
                        } else {
                            AnimatedContent(
                                targetState = state.scrambleActual,
                                transitionSpec = {
                                    (fadeIn(tween(220)) + slideInVertically(MotionSpecs.smoothSpring()) { it / 4 })
                                        .togetherWith(fadeOut(tween(140)) + slideOutVertically(tween(140)) { -it / 4 })
                                },
                                label = "scrambleTransition",
                            ) { scrambleText ->
                                if (scrambleText.isEmpty()) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        CircularProgressIndicator(strokeWidth = 2.dp, color = tema.acento, modifier = Modifier.width(16.dp).height(16.dp))
                                        Text("Preparando mezcla…", color = tema.textoSecundario, fontSize = 13.sp)
                                    }
                                } else {
                                    val scrollModifier = if (mostrarPromedios && esMezclaLarga) {
                                        Modifier.heightIn(max = 140.dp).verticalScroll(rememberScrollState())
                                    } else {
                                        Modifier
                                    }
                                    Box(modifier = scrollModifier) {
                                        SelectionContainer {
                                            Text(
                                                text = scrambleText,
                                                style = ajustes.fuenteScramble.textStyle(
                                                    sizeSp = tamanoScrambleSp,
                                                    weightOverride = if (ajustes.fuenteScramble.id == "predeterminado") FontWeight.Bold else null,
                                                    monoFontOverride = LocalMonoFont.current,
                                                ),
                                                color = tema.texto,
                                                textAlign = TextAlign.Center,
                                                lineHeight = (tamanoScrambleSp * 1.36f).sp,
                                                modifier = Modifier.fillMaxWidth(),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = !enCurso,
                enter = fadeIn(tween(240)) + slideInVertically(MotionSpecs.smoothSpring()) { it / 2 },
                exit = fadeOut(tween(140)) + slideOutVertically(tween(150)) { it / 2 },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .then(if (dockBottomPadding > 0.dp) Modifier.navigationBarsPadding().padding(bottom = dockBottomPadding) else Modifier),
            ) {
                val bottomBlocker = remember { MutableInteractionSource() }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(interactionSource = bottomBlocker, indication = null, onClick = {}),
                ) {
                    EstadisticasCronometro(
                        tiempos = sesion.tiempos,
                        mostrarPromedios = mostrarPromedios,
                        onTogglePromedios = { mostrarPromedios = !mostrarPromedios },
                        mostrarRecientes = ajustes.mostrarScramble,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                    )
                }
            }
        }
    }

    if (mostrarDiagrama) {
        ModalBottomSheet(
            onDismissRequest = { mostrarDiagrama = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = if (retro) tema.fondo else tema.superficie,
            contentColor = tema.texto,
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                if (retro) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        BrutalPillTag(
                            texto = "DIAGRAMA · ${sesion.categoria}",
                            containerColor = tema.retroLila,
                            textColor = tema.retroTintaOscura,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            BrutalIconButton(
                                icon = AppIcons.Refresh,
                                contentDescription = "Nuevo scramble",
                                onClick = {
                                    refreshSpins++
                                    onNuevoScramble()
                                },
                                containerColor = tema.retroMenta,
                                tint = tema.retroTintaOscura,
                                iconRotation = refreshRotation,
                                size = 40.dp,
                            )
                            BrutalIconButton(
                                icon = AppIcons.Close,
                                contentDescription = "Cerrar",
                                onClick = { mostrarDiagrama = false },
                                containerColor = tema.retroAmarillo,
                                tint = tema.retroTintaOscura,
                                size = 40.dp,
                            )
                        }
                    }
                } else {
                    Text("Diagrama · ${sesion.categoria}", color = tema.textoSecundario, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
                if (!ajustes.mostrarScramble) {
                    AdaptiveCard(radius = 16.dp, containerColor = if (retro) tema.retroLila else tema.superficie) {
                        SelectionContainer {
                            Text(
                                text = state.scrambleActual,
                                style = ajustes.fuenteScramble.textStyle(
                                    sizeSp = tamanoScrambleSp,
                                    monoFontOverride = LocalMonoFont.current,
                                ),
                                color = if (retro) tema.retroTintaOscura else tema.texto,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                            )
                        }
                    }
                }
                if (retro) {
                    BrutalCard(radius = 20.dp) {
                        ScrambleDiagramaCanvas(
                            scramble = state.scrambleActual,
                            categoria = sesion.categoria,
                            modifier = Modifier.fillMaxWidth().height(210.dp).padding(14.dp),
                        )
                    }
                } else {
                    ScrambleDiagramaCanvas(
                        scramble = state.scrambleActual,
                        categoria = sesion.categoria,
                        modifier = Modifier.fillMaxWidth().height(210.dp),
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, heightDp = 780)
@Composable
private fun CronometroRetroPreview() {
    val state = RubikUiState(
        sesiones = PreviewSampleData.sesionesDemo,
        idSesionActual = PreviewSampleData.sesionesDemo.first().id,
        scrambleActual = "R U2 F' D L2 B R' U D2 F2 L' B2 U R2 D'",
        idTiempoMostrado = PreviewSampleData.tiemposDemo.last().id,
    )
    TimeCuberTheme(TemaVisual.RetroClaro) {
        CronometroScreen(state, {}, {}, {}, {}, {}, {})
    }
}

@Preview(showBackground = true, heightDp = 780)
@Composable
private fun CronometroNormalPreview() {
    val state = RubikUiState(
        sesiones = PreviewSampleData.sesionesDemo,
        idSesionActual = PreviewSampleData.sesionesDemo.first().id,
        scrambleActual = "R U2 F' D L2 B R' U D2 F2 L' B2 U R2 D'",
        idTiempoMostrado = PreviewSampleData.tiemposDemo.last().id,
    )
    TimeCuberTheme(TemaApp.AZUL_NOCHE) {
        CronometroScreen(state, {}, {}, {}, {}, {}, {})
    }
}

@Preview(showBackground = true, heightDp = 780)
@Composable
private fun CronometroRetroSinScramblePreview() {
    val state = RubikUiState(
        sesiones = PreviewSampleData.sesionesDemo,
        idSesionActual = PreviewSampleData.sesionesDemo.first().id,
        scrambleActual = "R U2 F' D L2 B R' U D2 F2 L' B2 U R2 D'",
        idTiempoMostrado = PreviewSampleData.tiemposDemo.last().id,
        ajustes = AjustesConfig(mostrarScramble = false, modoRetro = true),
    )
    TimeCuberTheme(TemaVisual.RetroClaro) {
        CronometroScreen(state, {}, {}, {}, {}, {}, {})
    }
}

@Preview(showBackground = true, heightDp = 780)
@Composable
private fun CronometroNormalSinScramblePreview() {
    val state = RubikUiState(
        sesiones = PreviewSampleData.sesionesDemo,
        idSesionActual = PreviewSampleData.sesionesDemo.first().id,
        scrambleActual = "R U2 F' D L2 B R' U D2 F2 L' B2 U R2 D'",
        idTiempoMostrado = PreviewSampleData.tiemposDemo.last().id,
        ajustes = AjustesConfig(mostrarScramble = false, modoRetro = false),
    )
    TimeCuberTheme(TemaApp.AZUL_NOCHE) {
        CronometroScreen(state, {}, {}, {}, {}, {}, {})
    }
}
