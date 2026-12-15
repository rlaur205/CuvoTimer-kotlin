package org.example.project.ui.cronometro

import org.example.project.ui.horizonte.fondoHorizonte
import org.example.project.R
import org.example.project.platform.textoApp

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
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalDensity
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
import org.example.project.model.PuzzleCatalog
import org.example.project.theme.LocalModoRetro
import org.example.project.theme.LocalMonoFont
import org.example.project.theme.LocalTemaApp
import org.example.project.theme.TemaApp
import org.example.project.theme.TemaVisual
import org.example.project.ui.components.escalaBotonSuperior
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
import org.example.project.viewmodel.EstadoScramble
import org.example.project.viewmodel.RubikUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CronometroScreen(
    state: RubikUiState,
    onIniciarInspeccion: () -> Unit = {},
    onIniciar: () -> Unit,
    onDetener: () -> Unit,
    onBorrarUltimo: (String) -> Unit,
    onNuevoScramble: () -> Unit,
    modifier: Modifier = Modifier,
    dockBottomPadding: Dp = 0.dp,
    onCompetencia: () -> Unit = {},
) {
    val tema = LocalTemaApp.current
    if (tema.esPlumon) {
        PlumonCronometro(state, onIniciarInspeccion, onIniciar, onDetener,
            onBorrarUltimo, onNuevoScramble, onCompetencia, modifier, dockBottomPadding)
        return
    }
    if (tema.esHorizonte) {
        HorizonteCronometro(state, onIniciarInspeccion, onIniciar, onDetener,
            onBorrarUltimo, onNuevoScramble, onCompetencia, modifier, dockBottomPadding)
        return
    }
    if (tema.esTerminal) {
        TerminalCronometro(state, onIniciarInspeccion, onIniciar, onDetener,
            onBorrarUltimo, onNuevoScramble, onCompetencia, modifier, dockBottomPadding)
        return
    }
    if (tema.esDiario) {
        DiarioCronometro(state, onIniciarInspeccion, onIniciar, onDetener,
            onBorrarUltimo, onNuevoScramble, onCompetencia, modifier, dockBottomPadding)
        return
    }
    if (tema.esArcade) {
        ArcadeCronometro(state, onIniciarInspeccion, onIniciar, onDetener,
            onBorrarUltimo, onNuevoScramble, onCompetencia, modifier, dockBottomPadding)
        return
    }
    if (tema.esTicket) {
        TicketCronometro(state, onIniciarInspeccion, onIniciar, onDetener,
            onBorrarUltimo, onNuevoScramble, onCompetencia, modifier, dockBottomPadding)
        return
    }
    if (tema.esPlano) {
        PlanoCronometro(state, onIniciarInspeccion, onIniciar, onDetener,
            onBorrarUltimo, onNuevoScramble, onCompetencia, modifier, dockBottomPadding)
        return
    }
    val retro = LocalModoRetro.current
    val ajustes = state.ajustes
    val sesion = state.sesionActual
    val enCurso = state.timerState.enCurso
    val scrambleListo = state.estadoScramble == EstadoScramble.LISTO && state.scrambleActual.isNotEmpty()

    var borrarId by remember { mutableStateOf<String?>(null) }
    var mostrarPromedios by remember { mutableStateOf(false) }
    var refreshSpins by remember { mutableIntStateOf(0) }
    val refreshRotation by animateFloatAsState(
        targetValue = refreshSpins * 360f,
        animationSpec = MotionSpecs.smoothSpring(),
    )

    val tamanoScrambleSp = ajustes.tamanoScramble.tamanoFuenteAjustado(sesion.categoria)
    val esMezclaLarga = PuzzleCatalog.esMezclaLarga(sesion.categoria)

    var rootTopLeft by remember { mutableStateOf(androidx.compose.ui.geometry.Offset.Zero) }
    val density = LocalDensity.current
    var arribaClasico by remember { mutableStateOf<Float?>(null) }
    var abajoClasico by remember { mutableStateOf<Float?>(null) }
    var retroSlotRect by remember { mutableStateOf<Rect?>(null) }
    val retroChromeAlpha by animateFloatAsState(
        targetValue = if (enCurso) 0f else 1f,
        animationSpec = tween(180),
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .fondoHorizonte(tema)
            .onGloballyPositioned { coords ->
                rootTopLeft = coords.positionInRoot()
            },
    ) {
        val resumenDesplazable = cronometroEnDosColumnas() || maxHeight < 560.dp
        val altoResumen = maxHeight * if (resumenDesplazable) .29f else .40f
        val arriba = arribaClasico
        val abajo = abajoClasico
        val huecoClasico = if (!retro && resumenDesplazable && !enCurso && arriba != null && abajo != null && abajo > arriba) {
            with(density) { (abajo - arriba).toDp() }
        } else null
        val offsetClasico = if (huecoClasico != null && arriba != null) {
            with(density) { (arriba - rootTopLeft.y).toDp() } + (huecoClasico - maxHeight) / 2
        } else 0.dp
        // Área del cronómetro:
        // - En Modo Retro: ocupa 100% de la pantalla para capturar toques en curso, y dibuja el marco
        //   Neo-Brutalista + dígitos exactamente en el hueco central medido (0 px de salto al iniciar).
        // - En Modo Normal: fijado al centro absoluto de toda la pantalla.
        TimerArea(
            timerState = state.timerState,
            inspeccion15s = ajustes.inspeccion15s,
            avisosInspeccion = ajustes.avisosInspeccion,
            precision = ajustes.precision,
            vibracion = ajustes.vibracion,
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
            retroFrameRect = if (retro) retroSlotRect else null,
            retroFrameAlpha = retroChromeAlpha,
            desplazamientoDigitos = offsetClasico,
            altoDigitos = huecoClasico,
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
                            icon = AppIcons.Trophy, contentDescription = textoApp(R.string.practica_competir_42506, "Competir"),
                            onClick = onCompetencia, containerColor = tema.retroCoral,
                            tint = tema.retroTintaOscura, enabled = !enCurso,
                        )
                        Column(Modifier.weight(1f).padding(start = 10.dp)) {
                            Text(
                                text = sesion.categoria.uppercase(),
                                fontFamily = LocalMonoFont.current,
                                fontWeight = FontWeight.Black,
                                fontSize = 21.sp,
                                lineHeight = 23.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = tema.texto,
                            )
                            if (!sesion.nombre.equals(sesion.categoria, ignoreCase = true)) {
                                Text(
                                    text = sesion.nombre.uppercase(),
                                    fontFamily = LocalMonoFont.current,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp,
                                    lineHeight = 17.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    color = tema.textoSecundario,
                                )
                            }
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(start = 10.dp),
                        ) {
                            if (sesion.tiempos.isNotEmpty()) {
                                BrutalIconButton(
                                    icon = AppIcons.Trash,
                                    contentDescription = textoApp(R.string.practica_eliminar_ultimo_tiempo_fcddd, "Eliminar último tiempo"),
                                    onClick = { if (!enCurso) borrarId = sesion.tiempos.lastOrNull()?.id },
                                    containerColor = tema.retroCoral,
                                    tint = tema.retroTintaOscura,
                                    enabled = !enCurso,
                                )
                            }
                            DiagramaAnclado(state, !enCurso && scrambleListo) { abrir ->
                                BrutalIconButton(
                                    icon = AppIcons.CubeDiagram,
                                    contentDescription = textoApp(R.string.practica_ver_diagrama_f8752, "Ver diagrama"),
                                    onClick = abrir,
                                    containerColor = tema.retroAmarillo,
                                    tint = tema.retroTintaOscura,
                                    enabled = !enCurso && scrambleListo,
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateContentSize(MotionSpecs.smoothSpring())
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (!scrambleListo) {
                            EstadoMezcla(state.estadoScramble, onNuevoScramble)
                        } else if (!ajustes.mostrarScramble) {
                            UltimosTiemposBurbujaSuperior(
                                tiempos = sesion.tiempos,
                                categoria = sesion.categoria,
                            )
                        } else {
                            BrutalCard(
                                radius = 20.dp,
                                containerColor = tema.retroLila,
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
                                                    textoApp(R.string.practica_preparando_mezcla_e8da3, "Preparando mezcla…"),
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
                        .padding(horizontal = 16.dp, vertical = if (resumenDesplazable) 4.dp else 10.dp)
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
                        .then(if (resumenDesplazable && !enCurso) Modifier.heightIn(max = altoResumen).verticalScroll(rememberScrollState()) else Modifier)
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
            // Los controles clásicos conservan el centro libre para el cronómetro.
            AnimatedVisibility(
                visible = !enCurso,
                enter = fadeIn(tween(220)) + slideInVertically(MotionSpecs.smoothSpring()) { -it / 2 },
                exit = fadeOut(tween(140)) + slideOutVertically(tween(150)) { -it / 2 },
                modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth()
                    .onGloballyPositioned { arribaClasico = it.positionInRoot().y + it.size.height },
            ) {
                val topBlocker = remember { MutableInteractionSource() }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(interactionSource = topBlocker, indication = null, onClick = {}),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AdaptiveIconButton(
                            icon = AppIcons.Trophy,
                            contentDescription = textoApp(R.string.practica_competir_42506, "Competir"),
                            onClick = onCompetencia,
                            enabled = !enCurso,
                            tint = tema.acento,
                            escala = tema.escalaBotonSuperior,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(tema.superficie.copy(alpha = 0.65f))
                                .border(1.dp, tema.linea.copy(alpha = 0.7f), CircleShape),
                        )
                        Column(
                            modifier = Modifier.weight(1f).padding(start = 10.dp, end = 4.dp),
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Text(
                                text = sesion.nombre,
                                color = tema.texto,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = sesion.categoria,
                                color = tema.textoSecundario,
                                fontSize = 12.sp,
                                maxLines = 1,
                            )
                        }
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(24.dp))
                                .background(tema.superficie.copy(alpha = 0.65f))
                                .border(1.dp, tema.linea.copy(alpha = 0.7f), RoundedCornerShape(24.dp)),
                            horizontalArrangement = Arrangement.spacedBy(0.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            AdaptiveIconButton(
                                icon = AppIcons.Trash, contentDescription = textoApp(R.string.practica_eliminar_ultimo_tiempo_fcddd, "Eliminar último tiempo"),
                                onClick = { borrarId = sesion.tiempos.lastOrNull()?.id }, tint = tema.acento,
                                enabled = sesion.tiempos.isNotEmpty(),
                                escala = tema.escalaBotonSuperior,
                            )
                            DiagramaAnclado(state, scrambleListo) { abrir ->
                                AdaptiveIconButton(
                                    icon = AppIcons.CubeDiagram,
                                    contentDescription = textoApp(R.string.practica_ver_diagrama_f8752, "Ver diagrama"),
                                    onClick = abrir,
                                    enabled = scrambleListo,
                                    tint = tema.acento,
                                    escala = tema.escalaBotonSuperior,
                                )
                            }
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
                        if (!scrambleListo) {
                            EstadoMezcla(state.estadoScramble, onNuevoScramble)
                        } else if (!ajustes.mostrarScramble) {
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
                                        Text(textoApp(R.string.practica_preparando_mezcla_e8da3, "Preparando mezcla…"), color = tema.textoSecundario, fontSize = 13.sp)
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
                    .onGloballyPositioned { abajoClasico = it.positionInRoot().y }
                    .then(if (dockBottomPadding > 0.dp) Modifier.navigationBarsPadding().padding(bottom = dockBottomPadding) else Modifier),
            ) {
                val bottomBlocker = remember { MutableInteractionSource() }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (resumenDesplazable) Modifier.heightIn(max = altoResumen).verticalScroll(rememberScrollState()) else Modifier)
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

    val idPorBorrar = borrarId
    if (idPorBorrar != null) {
        AlertDialog(
            onDismissRequest = { borrarId = null },
            title = { Text(textoApp(R.string.practica_eliminar_ultimo_tiempo_fcddd, "Eliminar último tiempo")) },
            confirmButton = {
                TextButton(onClick = { borrarId = null; onBorrarUltimo(idPorBorrar) }) {
                    Text(textoApp(R.string.practica_eliminar_5b5c9, "Eliminar"), color = tema.colorPeligro)
                }
            },
            dismissButton = {
                TextButton(onClick = { borrarId = null }) {
                    Text(textoApp(R.string.practica_cancelar_84760, "Cancelar"))
                }
            },
        )
    }


}


@Composable
private fun EstadoMezcla(estado: EstadoScramble, onReintentar: () -> Unit) {
    val tema = LocalTemaApp.current
    val color = tema.textoSecundario
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (estado == EstadoScramble.ERROR) {
            Text(textoApp(R.string.practica_no_se_pudo_generar_la_mezcla_92453, "No se pudo generar la mezcla."), color = color, fontSize = 13.sp)
            TextButton(onClick = onReintentar) {
                Text(textoApp(R.string.practica_reintentar_17965, "Reintentar"), color = if (tema.esRetro && !tema.esOscuro) tema.texto else tema.acento)
            }
        } else {
            CircularProgressIndicator(strokeWidth = 2.dp, color = color, modifier = Modifier.width(16.dp).height(16.dp))
            Text(textoApp(R.string.practica_preparando_mezcla_e8da3, "Preparando mezcla…"), color = color, fontSize = 13.sp)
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
        CronometroScreen(state, {}, {}, {}, {}, {})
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
        CronometroScreen(state, {}, {}, {}, {}, {})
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
        CronometroScreen(state, {}, {}, {}, {}, {})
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
        CronometroScreen(state, {}, {}, {}, {}, {})
    }
}
