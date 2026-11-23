package org.example.project.ui.ajustes

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.domain.formatoUnDecimal
import org.example.project.domain.importacion.SesionImportada
import org.example.project.model.AjustesConfig
import org.example.project.model.ColorListoAjuste
import org.example.project.model.FuenteScrambleAjuste
import org.example.project.model.FuenteTimerAjuste
import org.example.project.model.IdiomaAjuste
import org.example.project.model.PrecisionAjuste
import org.example.project.model.TamanoScramble
import org.example.project.model.TemaRetro
import org.example.project.platform.appVersionString
import org.example.project.theme.LocalModoRetro
import org.example.project.theme.LocalMonoFont
import org.example.project.theme.LocalTemaApp
import org.example.project.theme.TemaApp
import org.example.project.theme.TemaVisual
import org.example.project.ui.components.AdaptiveActionButton
import org.example.project.ui.components.AdaptiveCard
import org.example.project.ui.components.AdaptiveSectionHeader
import org.example.project.ui.components.AdaptiveSegmentedControl
import org.example.project.ui.components.AdaptiveSwitch
import org.example.project.ui.components.AdaptiveTopBar
import org.example.project.ui.components.BrutalCard
import org.example.project.ui.components.MotionSpecs
import org.example.project.ui.components.TimeCuberTheme
import org.example.project.ui.components.rememberBrutalPressOffset
import org.example.project.ui.components.tactilePressScale
import org.example.project.ui.icons.AppIcons
import kotlin.math.roundToInt

private data class AvisoFuturo(val titulo: String, val mensaje: String)

@Composable
fun AjustesScreen(
    ajustes: AjustesConfig,
    onModoRetro: (Boolean) -> Unit,
    onTemaRetro: (TemaRetro) -> Unit,
    onTemaDelSistema: (Boolean) -> Unit,
    onTemaElegido: (TemaApp) -> Unit,
    onMostrarScramble: (Boolean) -> Unit,
    onTamanoScramble: (TamanoScramble) -> Unit,
    onFuenteScramble: (FuenteScrambleAjuste) -> Unit,
    onTamanoTimer: (Double) -> Unit,
    onFuenteTimer: (FuenteTimerAjuste) -> Unit,
    onMantenerParaIniciar: (Boolean) -> Unit,
    onTiempoEspera: (Double) -> Unit,
    onColorListo: (ColorListoAjuste) -> Unit,
    onIdioma: (IdiomaAjuste) -> Unit,
    onInspeccion15s: (Boolean) -> Unit,
    onOcultarTiempoCorriendo: (Boolean) -> Unit,
    onPrecision: (PrecisionAjuste) -> Unit,
    onVibracion: (Boolean) -> Unit,
    onSincronizarNube: (Boolean) -> Unit,
    onRestablecer: () -> Unit,
    modifier: Modifier = Modifier,
    idsSesionesExistentes: Set<String> = emptySet(),
    onImportarSesiones: (List<SesionImportada>) -> Int = { 0 },
) {
    val tema = LocalTemaApp.current
    val retro = LocalModoRetro.current

    var mostrarSelectorTema by remember { mutableStateOf(false) }
    var mostrarSelectorIdioma by remember { mutableStateOf(false) }
    var mostrarSelectorFuenteScramble by remember { mutableStateOf(false) }
    var mostrarSelectorFuenteTimer by remember { mutableStateOf(false) }
    var mostrarImportarTiempos by remember { mutableStateOf(false) }
    var mostrarLicencias by remember { mutableStateOf(false) }
    var confirmarRestablecer by remember { mutableStateOf(false) }
    var avisoFuturo by remember { mutableStateOf<AvisoFuturo?>(null) }

    val seguirSistemaActivo = if (ajustes.modoRetro) {
        ajustes.temaRetro == TemaRetro.SISTEMA
    } else {
        ajustes.temaDelSistema
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(tema.fondo),
    ) {
        if (retro) {
            Text(
                text = "Ajustes",
                color = tema.texto,
                fontSize = 33.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = (-0.8).sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            )
        } else {
            AdaptiveTopBar(title = "Ajustes")
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            // APARIENCIA
            item(key = "apariencia") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    AdaptiveSectionHeader("APARIENCIA", retroContainerColor = tema.retroLima)
                    AdaptiveCard(radius = if (retro) 24.dp else 18.dp) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateContentSize(MotionSpecs.smoothSpring())
                                .then(if (retro) Modifier.padding(16.dp) else Modifier),
                            verticalArrangement = Arrangement.spacedBy(if (retro) 16.dp else 0.dp),
                        ) {
                            // 1. Idioma
                            FilaValorAdaptive(
                                titulo = "Idioma",
                                valor = ajustes.idioma.nombre,
                                chevron = true,
                                onClick = { mostrarSelectorIdioma = true },
                            )
                            if (!retro) DivisorAdaptive()

                            // 2. Tema del sistema
                            FilaToggleAdaptive(
                                titulo = "Tema del sistema",
                                subtitulo = null,
                                checked = seguirSistemaActivo,
                                onCheckedChange = { activo ->
                                    if (ajustes.modoRetro) {
                                        onTemaRetro(
                                            if (activo) TemaRetro.SISTEMA
                                            else if (tema.esOscuro) TemaRetro.OSCURO else TemaRetro.CLARO,
                                        )
                                    } else {
                                        onTemaDelSistema(activo)
                                    }
                                },
                            )
                            if (!retro) DivisorAdaptive()

                            // 3. Diseño de la app (Clásico vs Retro con tarjetas visuales)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .then(if (retro) Modifier else Modifier.padding(horizontal = 16.dp, vertical = 14.dp)),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(
                                    text = "Diseño de la app",
                                    color = tema.texto,
                                    fontSize = 15.sp,
                                    fontWeight = if (retro) FontWeight.ExtraBold else FontWeight.SemiBold,
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    DisenoPreviewCard(
                                        titulo = "Clásico",
                                        esRetroCard = false,
                                        seleccionada = !ajustes.modoRetro,
                                        onClick = { onModoRetro(false) },
                                        modifier = Modifier.weight(1f),
                                    )
                                    DisenoPreviewCard(
                                        titulo = "Retro",
                                        esRetroCard = true,
                                        seleccionada = ajustes.modoRetro,
                                        onClick = { onModoRetro(true) },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                            if (!retro) DivisorAdaptive()

                            // 4. Tema de la app (bloqueado en Retro o cuando sigue tema del sistema)
                            val temaBloqueado = ajustes.modoRetro || ajustes.temaDelSistema
                            if (retro) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .alpha(0.42f)
                                        .padding(vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = "Tema de la app",
                                        color = tema.texto,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Icon(
                                        imageVector = AppIcons.Lock,
                                        contentDescription = "Bloqueado en Modo Retro",
                                        tint = tema.texto,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            } else {
                                FilaValorAdaptive(
                                    titulo = "Tema de la app",
                                    valor = if (ajustes.temaDelSistema) "Sistema" else ajustes.temaElegido.nombre,
                                    bloqueada = temaBloqueado,
                                    chevron = !temaBloqueado,
                                    onClick = { if (!temaBloqueado) mostrarSelectorTema = true },
                                )
                            }

                            // 5. Apariencia Retro (Claro / Oscuro)
                            AnimatedVisibility(
                                visible = ajustes.modoRetro,
                                enter = fadeIn(tween(200)) + expandVertically(MotionSpecs.smoothSpring()),
                                exit = fadeOut(tween(150)) + shrinkVertically(MotionSpecs.smoothSpring()),
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Text(
                                        text = "Apariencia Retro",
                                        color = tema.texto,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        BrutalOptionChip(
                                            label = "Claro",
                                            activo = !tema.esOscuro,
                                            onClick = { onTemaRetro(TemaRetro.CLARO) },
                                            modifier = Modifier.weight(1f),
                                        )
                                        BrutalOptionChip(
                                            label = "Oscuro",
                                            activo = tema.esOscuro,
                                            onClick = { onTemaRetro(TemaRetro.OSCURO) },
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // TEXTO
            item(key = "texto") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    AdaptiveSectionHeader("TEXTO", retroContainerColor = tema.retroLila)
                    AdaptiveCard(radius = if (retro) 24.dp else 18.dp) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(if (retro) Modifier.padding(16.dp) else Modifier),
                            verticalArrangement = Arrangement.spacedBy(if (retro) 16.dp else 0.dp),
                        ) {
                            FilaToggleAdaptive(
                                titulo = "Mostrar scramble",
                                subtitulo = null,
                                checked = ajustes.mostrarScramble,
                                onCheckedChange = onMostrarScramble,
                            )
                            if (!retro) DivisorAdaptive()
                            FilaValorAdaptive(
                                titulo = "Fuente del scramble",
                                valor = ajustes.fuenteScramble.nombre,
                                chevron = true,
                                onClick = { mostrarSelectorFuenteScramble = true },
                            )
                            if (!retro) DivisorAdaptive()
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .then(if (retro) Modifier else Modifier.padding(horizontal = 16.dp, vertical = 14.dp)),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(
                                    text = "Tamaño del scramble",
                                    color = tema.texto,
                                    fontSize = 15.sp,
                                    fontWeight = if (retro) FontWeight.ExtraBold else FontWeight.SemiBold,
                                )
                                if (retro) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        TamanoScramble.entries.forEach { t ->
                                            BrutalOptionChip(
                                                label = t.nombre,
                                                activo = t == ajustes.tamanoScramble,
                                                onClick = { onTamanoScramble(t) },
                                                modifier = Modifier.weight(1f),
                                            )
                                        }
                                    }
                                } else {
                                    Slider(
                                        value = ajustes.tamanoScramble.indice.toFloat(),
                                        onValueChange = { onTamanoScramble(TamanoScramble.fromIndex(it.roundToInt())) },
                                        valueRange = 0f..2f,
                                        steps = 1,
                                        colors = adaptiveSliderColors(tema, retro),
                                    )
                                    Row(modifier = Modifier.fillMaxWidth()) {
                                        TamanoScramble.entries.forEach { t ->
                                            val activo = t == ajustes.tamanoScramble
                                            Text(
                                                text = t.nombre,
                                                color = if (activo) tema.acento else tema.textoSecundario,
                                                fontSize = 12.sp,
                                                fontWeight = if (activo) FontWeight.SemiBold else FontWeight.SemiBold,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.weight(1f),
                                            )
                                        }
                                    }
                                }
                                val animatedScrambleSp by animateFloatAsState(
                                    targetValue = ajustes.tamanoScramble.tamanoFuenteAjustado("3x3"),
                                    animationSpec = MotionSpecs.smoothSpring(),
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .animateContentSize(MotionSpecs.smoothSpring())
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (retro) tema.retroLila else tema.fondo.copy(alpha = 0.7f))
                                        .then(if (retro) Modifier.border(1.6.dp, tema.bordeBrutal, RoundedCornerShape(14.dp)) else Modifier)
                                        .padding(12.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = "R U2 F′ D L2 B R′ U",
                                        style = ajustes.fuenteScramble.textStyle(
                                            sizeSp = animatedScrambleSp,
                                            monoFontOverride = LocalMonoFont.current,
                                        ),
                                        color = if (retro) tema.retroTintaOscura else tema.texto,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // TEMPORIZADOR
            item(key = "temporizador") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    AdaptiveSectionHeader("TEMPORIZADOR", retroContainerColor = tema.retroMenta)
                    AdaptiveCard(radius = if (retro) 24.dp else 18.dp) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(if (retro) Modifier.padding(16.dp) else Modifier),
                            verticalArrangement = Arrangement.spacedBy(if (retro) 16.dp else 0.dp),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .then(if (retro) Modifier else Modifier.padding(horizontal = 16.dp, vertical = 14.dp)),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(
                                        text = "Tamaño del timer",
                                        color = tema.texto,
                                        fontSize = 15.sp,
                                        fontWeight = if (retro) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    )
                                    Text(
                                        text = "${ajustes.tamanoTimer.roundToInt()} pt",
                                        style = TextStyle(
                                            fontFamily = if (retro) LocalMonoFont.current else FontFamily.Default,
                                            fontSize = 13.sp,
                                            fontWeight = if (retro) FontWeight.Black else FontWeight.SemiBold,
                                            fontFeatureSettings = "tnum",
                                        ),
                                        color = if (retro) tema.texto else tema.textoSecundario,
                                    )
                                }
                                Slider(
                                    value = ajustes.tamanoTimer.toFloat(),
                                    onValueChange = { onTamanoTimer(it.toDouble()) },
                                    valueRange = 40f..100f,
                                    colors = adaptiveSliderColors(tema, retro),
                                )
                                val animatedTimerPreviewSp by animateFloatAsState(
                                    targetValue = ajustes.tamanoTimer.toFloat().coerceAtMost(70f),
                                    animationSpec = MotionSpecs.snappySpring(),
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .animateContentSize(MotionSpecs.smoothSpring())
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (retro) tema.fondo else tema.fondo.copy(alpha = 0.7f))
                                        .then(if (retro) Modifier.border(1.6.dp, tema.bordeBrutal, RoundedCornerShape(14.dp)) else Modifier)
                                        .padding(vertical = 10.dp, horizontal = 8.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    val monoFont = LocalMonoFont.current
                                    Text(
                                        text = ajustes.precision.ejemplo,
                                        style = ajustes.fuenteTimer.textStyle(
                                            sizeSp = animatedTimerPreviewSp,
                                            monoFontOverride = monoFont,
                                        ).let { base ->
                                            if (retro && ajustes.fuenteTimer == FuenteTimerAjuste.PREDETERMINADO) {
                                                base.copy(fontFamily = monoFont, fontWeight = FontWeight.ExtraBold)
                                            } else base
                                        },
                                        color = tema.texto,
                                        maxLines = 1,
                                    )
                                }
                            }
                            if (!retro) DivisorAdaptive()
                            FilaValorAdaptive(
                                titulo = "Fuente del timer",
                                valor = ajustes.fuenteTimer.nombre,
                                chevron = true,
                                onClick = { mostrarSelectorFuenteTimer = true },
                            )
                            if (!retro) DivisorAdaptive()
                            FilaToggleAdaptive(
                                titulo = "Inspección de 15 s",
                                subtitulo = null,
                                checked = ajustes.inspeccion15s,
                                onCheckedChange = onInspeccion15s,
                            )
                            if (!retro) DivisorAdaptive()
                            FilaToggleAdaptive(
                                titulo = "Ocultar tiempo al correr",
                                subtitulo = null,
                                checked = ajustes.ocultarTiempoCorriendo,
                                onCheckedChange = onOcultarTiempoCorriendo,
                            )
                            if (!retro) DivisorAdaptive()
                            FilaToggleAdaptive(
                                titulo = "Mantener para iniciar",
                                subtitulo = null,
                                checked = ajustes.mantenerParaIniciar,
                                onCheckedChange = onMantenerParaIniciar,
                            )
                            if (!retro) DivisorAdaptive()
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .alpha(if (ajustes.mantenerParaIniciar) 1f else 0.45f)
                                    .then(if (retro) Modifier else Modifier.padding(horizontal = 16.dp, vertical = 14.dp)),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(
                                        text = "Tiempo de espera",
                                        color = tema.texto,
                                        fontSize = 15.sp,
                                        fontWeight = if (retro) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    )
                                    Text(
                                        text = "${formatoUnDecimal(ajustes.tiempoEspera)} s",
                                        style = TextStyle(
                                            fontFamily = if (retro) LocalMonoFont.current else FontFamily.Default,
                                            fontSize = 13.sp,
                                            fontWeight = if (retro) FontWeight.Black else FontWeight.SemiBold,
                                            fontFeatureSettings = "tnum",
                                        ),
                                        color = if (retro) tema.texto else tema.textoSecundario,
                                    )
                                }
                                Slider(
                                    value = ajustes.tiempoEspera.toFloat(),
                                    onValueChange = { onTiempoEspera(it.toDouble()) },
                                    valueRange = 0.3f..1.5f,
                                    steps = 11,
                                    enabled = ajustes.mantenerParaIniciar,
                                    colors = adaptiveSliderColors(tema, retro),
                                )
                            }
                            if (!retro) DivisorAdaptive()
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .then(if (retro) Modifier else Modifier.padding(horizontal = 16.dp, vertical = 14.dp)),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Text(
                                    text = "Color al estar listo",
                                    color = tema.texto,
                                    fontSize = 15.sp,
                                    fontWeight = if (retro) FontWeight.ExtraBold else FontWeight.SemiBold,
                                )
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                                    ColorListoAjuste.entries.forEach { opcion ->
                                        val selected = opcion == ajustes.colorListo
                                        val circleSource = remember { MutableInteractionSource() }
                                        val circleScale by animateFloatAsState(
                                            targetValue = if (selected) 1.12f else 1f,
                                            animationSpec = MotionSpecs.bouncySpring(),
                                        )
                                        if (retro) {
                                            Box(
                                                modifier = Modifier
                                                    .graphicsLayer {
                                                        scaleX = circleScale
                                                        scaleY = circleScale
                                                    }
                                                    .tactilePressScale(0.90f, circleSource)
                                                    .size(40.dp)
                                                    .clip(CircleShape)
                                                    .background(opcion.color(tema.esOscuro))
                                                    .border(if (selected) 2.5.dp else 1.6.dp, tema.bordeBrutal, CircleShape)
                                                    .clickable(
                                                        interactionSource = circleSource,
                                                        indication = null,
                                                    ) { onColorListo(opcion) },
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                androidx.compose.animation.AnimatedVisibility(
                                                    visible = selected,
                                                    enter = scaleIn(MotionSpecs.bouncySpring()) + fadeIn(tween(140)),
                                                    exit = scaleOut(tween(110)) + fadeOut(tween(110)),
                                                ) {
                                                    Icon(AppIcons.Check, null, tint = tema.retroTintaOscura, modifier = Modifier.size(18.dp))
                                                }
                                            }
                                        } else {
                                            val ringColor by animateColorAsState(
                                                targetValue = if (selected) tema.acento else Color.Transparent,
                                                animationSpec = MotionSpecs.colorTween(),
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .graphicsLayer {
                                                        scaleX = circleScale
                                                        scaleY = circleScale
                                                    }
                                                    .tactilePressScale(0.90f, circleSource)
                                                    .size(40.dp)
                                                    .clip(CircleShape)
                                                    .border(2.5.dp, ringColor, CircleShape)
                                                    .clickable(
                                                        interactionSource = circleSource,
                                                        indication = null,
                                                    ) { onColorListo(opcion) },
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(28.dp)
                                                        .clip(CircleShape)
                                                        .background(opcion.color(tema.esOscuro))
                                                        .border(1.dp, Color.Black.copy(alpha = 0.08f), CircleShape),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            if (!retro) DivisorAdaptive()
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .then(if (retro) Modifier else Modifier.padding(horizontal = 16.dp, vertical = 14.dp)),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(
                                    text = "Precisión",
                                    color = tema.texto,
                                    fontSize = 15.sp,
                                    fontWeight = if (retro) FontWeight.ExtraBold else FontWeight.SemiBold,
                                )
                                AdaptiveSegmentedControl(
                                    items = PrecisionAjuste.entries,
                                    selected = ajustes.precision,
                                    onSelect = onPrecision,
                                    modifier = Modifier.fillMaxWidth(),
                                ) { p, selected ->
                                    Text(
                                        text = p.titulo,
                                        fontFamily = if (retro) LocalMonoFont.current else FontFamily.Default,
                                        color = if (selected) {
                                            if (retro) tema.retroTintaOscura else tema.textoSobreAcento
                                        } else tema.texto,
                                        fontSize = 13.sp,
                                        fontWeight = if (retro) FontWeight.Black else FontWeight.SemiBold,
                                    )
                                }
                            }
                            if (!retro) DivisorAdaptive()
                            FilaToggleAdaptive(
                                titulo = "Vibración",
                                subtitulo = null,
                                checked = ajustes.vibracion,
                                onCheckedChange = onVibracion,
                            )
                        }
                    }
                }
            }

            // DATOS
            item(key = "datos") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    AdaptiveSectionHeader("DATOS", retroContainerColor = tema.retroCielo)
                    AdaptiveCard(radius = if (retro) 24.dp else 18.dp) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(if (retro) Modifier.padding(16.dp) else Modifier),
                            verticalArrangement = Arrangement.spacedBy(if (retro) 14.dp else 0.dp),
                        ) {
                            FilaValorAdaptive(
                                titulo = "Exportar tiempos",
                                valor = "JSON",
                                chevron = true,
                                onClick = {
                                    avisoFuturo = AvisoFuturo(
                                        titulo = "Función disponible próximamente",
                                        mensaje = "Exportar tiempos estará disponible en una próxima versión. Por ahora no se genera ningún archivo ni se modifican tus datos.",
                                    )
                                },
                            )
                            if (!retro) DivisorAdaptive()
                            FilaValorAdaptive(
                                titulo = "Importar tiempos",
                                valor = "",
                                chevron = true,
                                onClick = { mostrarImportarTiempos = true },
                            )
                        }
                    }
                }
            }

            // ACERCA DE
            item(key = "acerca") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    AdaptiveSectionHeader("ACERCA DE", retroContainerColor = tema.retroCoral)
                    AdaptiveCard(radius = if (retro) 24.dp else 18.dp) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(if (retro) Modifier.padding(16.dp) else Modifier),
                            verticalArrangement = Arrangement.spacedBy(if (retro) 14.dp else 0.dp),
                        ) {
                            if (retro) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text("Versión", color = tema.texto, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                                    Text(
                                        text = appVersionString(),
                                        fontFamily = LocalMonoFont.current,
                                        color = tema.textoSecundario,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                FilaValorAdaptive(
                                    titulo = "Licencias de terceros",
                                    valor = "",
                                    chevron = true,
                                    onClick = { mostrarLicencias = true },
                                )
                            } else {
                                FilaValorAdaptive(titulo = "Versión", valor = appVersionString(), onClick = null)
                                DivisorAdaptive()
                                FilaValorAdaptive(titulo = "Licencias de terceros", valor = "", chevron = true, onClick = { mostrarLicencias = true })
                                DivisorAdaptive()
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { confirmarRestablecer = true }
                                        .padding(horizontal = 16.dp, vertical = 15.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text("Restablecer ajustes", color = tema.colorPeligro, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                    if (retro) {
                        AdaptiveActionButton(
                            texto = "Restablecer ajustes",
                            containerColor = tema.retroCoral,
                            textColor = tema.retroTintaOscura,
                            onClick = { confirmarRestablecer = true },
                        )
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }

    if (mostrarSelectorTema && !ajustes.modoRetro) {
        TemaSelectorSheet(
            temaElegido = ajustes.temaElegido,
            onSelect = onTemaElegido,
            onDismiss = { mostrarSelectorTema = false },
        )
    }
    if (mostrarSelectorIdioma) {
        IdiomaSelectorSheet(ajustes.idioma, onIdioma) { mostrarSelectorIdioma = false }
    }
    if (mostrarSelectorFuenteScramble) {
        FuenteSelectorSheet("Fuente del scramble", FuenteScrambleAjuste.entries, ajustes.fuenteScramble, "R U2 F′", onFuenteScramble) { mostrarSelectorFuenteScramble = false }
    }
    if (mostrarSelectorFuenteTimer) {
        FuenteSelectorSheet("Fuente del timer", FuenteTimerAjuste.entries, ajustes.fuenteTimer, ajustes.precision.ejemplo, onFuenteTimer) { mostrarSelectorFuenteTimer = false }
    }
    if (mostrarLicencias) {
        LicenciasSheet { mostrarLicencias = false }
    }
    if (mostrarImportarTiempos) {
        ImportarTiemposSheet(
            idsSesionesExistentes = idsSesionesExistentes,
            onImportarSesiones = onImportarSesiones,
            onDismiss = { mostrarImportarTiempos = false },
        )
    }

    val aviso = avisoFuturo
    if (aviso != null) {
        AlertDialog(
            onDismissRequest = { avisoFuturo = null },
            containerColor = tema.superficie,
            titleContentColor = tema.texto,
            textContentColor = tema.textoSecundario,
            title = { Text(aviso.titulo, fontWeight = FontWeight.Bold) },
            text = { Text(aviso.mensaje) },
            confirmButton = {
                TextButton(onClick = { avisoFuturo = null }) {
                    Text("Entendido", color = if (retro) tema.texto else tema.acento, fontWeight = FontWeight.SemiBold)
                }
            },
        )
    }

    if (confirmarRestablecer) {
        AlertDialog(
            onDismissRequest = { confirmarRestablecer = false },
            containerColor = tema.superficie,
            titleContentColor = tema.texto,
            textContentColor = tema.textoSecundario,
            title = { Text("¿Restablecer los ajustes?", fontWeight = FontWeight.Bold) },
            text = { Text("Se restaurarán los valores predeterminados de esta pantalla. No se modifican tus tiempos ni tus sesiones.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onRestablecer()
                        confirmarRestablecer = false
                    },
                ) {
                    Text("Restablecer", color = tema.colorPeligro, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmarRestablecer = false }) {
                    Text("Cancelar", color = tema.textoSecundario)
                }
            },
        )
    }
}

/**
 * Tarjeta visual de previsualización de diseño ("Clásico" vs "Retro") con ilustración vectorial
 * fiel al diseño de referencia.
 */
@Composable
private fun DisenoPreviewCard(
    titulo: String,
    esRetroCard: Boolean,
    seleccionada: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    val retro = LocalModoRetro.current
    val shape = RoundedCornerShape(14.dp)
    val interactionSource = remember { MutableInteractionSource() }

    val borderColor by animateColorAsState(
        targetValue = when {
            seleccionada && retro && tema.esOscuro -> tema.retroLima
            seleccionada && retro -> tema.retroTintaOscura
            seleccionada -> tema.acento
            retro -> tema.bordeBrutal.copy(alpha = 0.7f)
            else -> tema.linea.copy(alpha = 0.75f)
        },
        animationSpec = MotionSpecs.colorTween(),
    )
    val borderWidth = if (seleccionada) 2.2.dp else 1.2.dp
    val footerBg = when {
        seleccionada && retro && tema.esOscuro -> Color(0xFF232919)
        seleccionada && retro -> Color(0xFFF3EFE0)
        retro -> tema.superficie
        else -> tema.superficie
    }

    Column(
        modifier = modifier
            .tactilePressScale(0.96f, interactionSource)
            .clip(shape)
            .background(footerBg)
            .border(borderWidth, borderColor, shape)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick),
    ) {
        // Ilustración superior
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp)
                .padding(5.dp)
                .clip(RoundedCornerShape(10.dp)),
        ) {
            if (!esRetroCard) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF0E172A)),
                ) {
                    val padX = size.width * 0.13f
                    val padY = size.height * 0.15f
                    val cardW = size.width - padX * 2f
                    val cardH = size.height - padY * 2f
                    drawRoundRect(
                        color = Color(0xFF1A2842),
                        topLeft = Offset(padX, padY),
                        size = Size(cardW, cardH),
                        cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
                    )
                    drawRoundRect(
                        color = Color(0xFF334B73),
                        topLeft = Offset(padX, padY),
                        size = Size(cardW, cardH),
                        cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
                        style = Stroke(width = 1.2.dp.toPx()),
                    )
                    val waveColors = listOf(Color(0xFF4F7AB5), Color(0xFF8AB4E8), Color(0xFF6B98D1))
                    waveColors.forEachIndexed { idx, col ->
                        val baseY = size.height * (0.38f + idx * 0.12f)
                        val leftX = padX + cardW * 0.17f
                        val rightX = padX + cardW * 0.83f
                        val span = rightX - leftX
                        val p = Path().apply {
                            moveTo(leftX, baseY)
                            cubicTo(
                                leftX + span * 0.28f, baseY - 10.dp.toPx(),
                                leftX + span * 0.48f, baseY + 11.dp.toPx(),
                                leftX + span * 0.72f, baseY - 4.dp.toPx(),
                            )
                            quadraticTo(
                                leftX + span * 0.88f, baseY - 10.dp.toPx(),
                                rightX, baseY - 1.dp.toPx(),
                            )
                        }
                        drawPath(
                            path = p,
                            color = col,
                            style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round),
                        )
                    }
                }
            } else {
                val canvasBg = if (tema.esOscuro) Color(0xFF050505) else Color(0xFFF6F0DD)
                val dotColor = if (tema.esOscuro) Color(0xFF282828) else Color(0xFFDDD5BC)
                val ink = Color(0xFF1D2520)
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(canvasBg),
                ) {
                    // Patrón sutil de puntos
                    val step = 11.dp.toPx()
                    var y = step / 2f
                    while (y < size.height) {
                        var x = step / 2f
                        while (x < size.width) {
                            drawCircle(color = dotColor, radius = 1.dp.toPx(), center = Offset(x, y))
                            x += step
                        }
                        y += step
                    }
                    val strokeW = 2.dp.toPx()
                    val r = 8.dp.toPx()

                    // Tarjeta lila con barras
                    val lx = size.width * 0.14f
                    val ly = size.height * 0.22f
                    val lw = size.width * 0.48f
                    val lh = size.height * 0.60f
                    drawRoundRect(
                        color = if (tema.esOscuro) Color(0xFF363636) else ink,
                        topLeft = Offset(lx + 2.dp.toPx(), ly + 2.5.dp.toPx()),
                        size = Size(lw, lh),
                        cornerRadius = CornerRadius(r, r),
                    )
                    drawRoundRect(
                        color = Color(0xFFD9CEFF),
                        topLeft = Offset(lx, ly),
                        size = Size(lw, lh),
                        cornerRadius = CornerRadius(r, r),
                    )
                    drawRoundRect(
                        color = ink,
                        topLeft = Offset(lx, ly),
                        size = Size(lw, lh),
                        cornerRadius = CornerRadius(r, r),
                        style = Stroke(width = strokeW),
                    )
                    // 3 barras dentro de la tarjeta lila
                    val barW = 4.dp.toPx()
                    val barBaseY = ly + lh * 0.80f
                    listOf(0.24f to 0.25f, 0.42f to 0.48f, 0.60f to 0.34f).forEach { (fx, fh) ->
                        drawRoundRect(
                            color = ink,
                            topLeft = Offset(lx + lw * fx, barBaseY - lh * fh),
                            size = Size(barW, lh * fh),
                            cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx()),
                        )
                    }

                    // Tarjeta naranja con "+"
                    val ox = size.width * 0.50f
                    val oy = size.height * 0.30f
                    val ow = size.width * 0.36f
                    val oh = size.height * 0.52f
                    drawRoundRect(
                        color = if (tema.esOscuro) Color(0xFF363636) else ink,
                        topLeft = Offset(ox + 2.dp.toPx(), oy + 2.5.dp.toPx()),
                        size = Size(ow, oh),
                        cornerRadius = CornerRadius(r, r),
                    )
                    drawRoundRect(
                        color = Color(0xFFF7A56D),
                        topLeft = Offset(ox, oy),
                        size = Size(ow, oh),
                        cornerRadius = CornerRadius(r, r),
                    )
                    drawRoundRect(
                        color = ink,
                        topLeft = Offset(ox, oy),
                        size = Size(ow, oh),
                        cornerRadius = CornerRadius(r, r),
                        style = Stroke(width = strokeW),
                    )
                    val cx = ox + ow / 2f
                    val cy = oy + oh / 2f
                    val arm = 5.5.dp.toPx()
                    drawLine(ink, Offset(cx - arm, cy), Offset(cx + arm, cy), strokeWidth = 2.2.dp.toPx(), cap = StrokeCap.Round)
                    drawLine(ink, Offset(cx, cy - arm), Offset(cx, cy + arm), strokeWidth = 2.2.dp.toPx(), cap = StrokeCap.Round)

                    // Pestaña lima superior derecha
                    val tx = size.width * 0.60f
                    val ty = size.height * 0.16f
                    val tw = size.width * 0.28f
                    val th = size.height * 0.20f
                    drawRoundRect(
                        color = Color(0xFFD9F369),
                        topLeft = Offset(tx, ty),
                        size = Size(tw, th),
                        cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx()),
                    )
                    drawRoundRect(
                        color = ink,
                        topLeft = Offset(tx, ty),
                        size = Size(tw, th),
                        cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx()),
                        style = Stroke(width = strokeW),
                    )
                }
            }
        }

        // Pie de tarjeta con título + check/radio
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = titulo,
                color = tema.texto,
                fontSize = 14.sp,
                fontWeight = if (seleccionada || retro) FontWeight.ExtraBold else FontWeight.SemiBold,
            )
            val checkFill = when {
                !seleccionada -> Color.Transparent
                retro && tema.esOscuro -> tema.retroLima
                retro -> tema.retroTintaOscura
                else -> tema.acento
            }
            val checkTint = when {
                retro && tema.esOscuro -> tema.retroTintaOscura
                retro -> Color(0xFFFFFBEE)
                else -> tema.textoSobreAcento
            }
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(checkFill)
                    .then(
                        if (!seleccionada) Modifier.border(1.6.dp, tema.bordeBrutal.copy(alpha = 0.8f), CircleShape)
                        else Modifier,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (seleccionada) {
                    Icon(AppIcons.Check, null, tint = checkTint, modifier = Modifier.size(12.dp))
                }
            }
        }
    }
}

@Composable
private fun BrutalOptionChip(
    label: String,
    activo: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    val shape = RoundedCornerShape(14.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val (pressX, pressY) = rememberBrutalPressOffset(interactionSource, 2.dp, 3.dp)
    val bg by animateColorAsState(
        targetValue = if (activo) tema.retroLima else tema.superficie,
        animationSpec = MotionSpecs.colorTween(),
    )
    val fg by animateColorAsState(
        targetValue = if (activo) tema.retroTintaOscura else tema.texto,
        animationSpec = MotionSpecs.colorTween(),
    )

    Box(
        modifier = modifier
            .padding(end = 2.dp, bottom = 3.dp)
            .drawBehind {
                val r = 14.dp.toPx()
                drawRoundRect(
                    color = tema.sombraBrutal,
                    topLeft = Offset(2.dp.toPx(), 3.dp.toPx()),
                    size = size,
                    cornerRadius = CornerRadius(r, r),
                )
            },
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .offset(x = pressX, y = pressY)
                .clip(shape)
                .background(bg)
                .border(1.6.dp, tema.bordeBrutal, shape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick,
                )
                .padding(vertical = 13.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                fontFamily = LocalMonoFont.current,
                color = fg,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun FilaToggleAdaptive(
    titulo: String,
    subtitulo: String?,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val tema = LocalTemaApp.current
    val retro = LocalModoRetro.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) { onCheckedChange(!checked) }
            .then(if (retro) Modifier.padding(vertical = 2.dp) else Modifier.padding(horizontal = 16.dp, vertical = 12.dp)),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = titulo,
                color = tema.texto,
                fontSize = 15.sp,
                fontWeight = if (retro) FontWeight.ExtraBold else FontWeight.SemiBold,
            )
            if (subtitulo != null) {
                Text(
                    text = subtitulo,
                    fontFamily = if (retro) LocalMonoFont.current else FontFamily.Default,
                    color = tema.textoSecundario,
                    fontSize = 12.sp,
                )
            }
        }
        AdaptiveSwitch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun FilaValorAdaptive(
    titulo: String,
    valor: String,
    bloqueada: Boolean = false,
    chevron: Boolean = false,
    onClick: (() -> Unit)?,
) {
    val tema = LocalTemaApp.current
    val retro = LocalModoRetro.current
    if (retro) {
        BrutalCard(
            radius = 14.dp,
            containerColor = tema.superficie,
            shadowX = 2.dp,
            shadowY = 3.dp,
            onClick = if (!bloqueada) onClick else null,
            modifier = Modifier.alpha(if (bloqueada) 0.45f else 1f),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = titulo,
                    fontFamily = LocalMonoFont.current,
                    color = tema.texto,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.weight(1f),
                )
                if (valor.isNotEmpty()) {
                    Text(
                        text = valor,
                        fontFamily = LocalMonoFont.current,
                        color = tema.textoSecundario,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
                if (bloqueada) {
                    Icon(AppIcons.Lock, "Bloqueado", tint = tema.textoTerciario, modifier = Modifier.size(15.dp))
                }
                if (chevron) {
                    Icon(AppIcons.ArrowUpRight, null, tint = tema.texto, modifier = Modifier.size(15.dp))
                }
            }
        }
    } else {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .alpha(if (bloqueada) 0.48f else 1f)
                .then(if (onClick != null && !bloqueada) Modifier.clickable(onClick = onClick) else Modifier)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = titulo,
                color = tema.texto,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
            )
            if (valor.isNotEmpty()) {
                Text(
                    text = valor,
                    color = tema.textoSecundario,
                    fontSize = 14.sp,
                )
            }
            if (bloqueada) {
                Icon(AppIcons.Lock, "Bloqueado", tint = tema.textoTerciario, modifier = Modifier.size(14.dp))
            }
            if (chevron) {
                Icon(AppIcons.ChevronRight, null, tint = tema.textoTerciario, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun DivisorAdaptive() {
    val tema = LocalTemaApp.current
    HorizontalDivider(
        color = tema.linea.copy(alpha = 0.45f),
        modifier = Modifier.padding(start = 16.dp),
    )
}

@Composable
private fun adaptiveSliderColors(tema: TemaVisual, retro: Boolean) = SliderDefaults.colors(
    thumbColor = if (retro) tema.retroLima else tema.acento,
    activeTrackColor = if (retro) tema.retroLima else tema.acento,
    inactiveTrackColor = tema.linea.copy(alpha = if (retro) 0.25f else 0.55f),
)

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun AjustesRetroPreview() {
    TimeCuberTheme(TemaVisual.RetroClaro) {
        AjustesScreen(
            ajustes = AjustesConfig(modoRetro = true, temaRetro = TemaRetro.CLARO),
            onModoRetro = {}, onTemaRetro = {}, onTemaDelSistema = {}, onTemaElegido = {},
            onMostrarScramble = {}, onTamanoScramble = {}, onFuenteScramble = {},
            onTamanoTimer = {}, onFuenteTimer = {}, onMantenerParaIniciar = {},
            onTiempoEspera = {}, onColorListo = {}, onIdioma = {}, onInspeccion15s = {},
            onOcultarTiempoCorriendo = {},
            onPrecision = {}, onVibracion = {}, onSincronizarNube = {}, onRestablecer = {},
        )
    }
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun AjustesRetroOscuroPreview() {
    TimeCuberTheme(TemaVisual.RetroOscuro) {
        AjustesScreen(
            ajustes = AjustesConfig(modoRetro = true, temaRetro = TemaRetro.OSCURO),
            onModoRetro = {}, onTemaRetro = {}, onTemaDelSistema = {}, onTemaElegido = {},
            onMostrarScramble = {}, onTamanoScramble = {}, onFuenteScramble = {},
            onTamanoTimer = {}, onFuenteTimer = {}, onMantenerParaIniciar = {},
            onTiempoEspera = {}, onColorListo = {}, onIdioma = {}, onInspeccion15s = {},
            onOcultarTiempoCorriendo = {},
            onPrecision = {}, onVibracion = {}, onSincronizarNube = {}, onRestablecer = {},
        )
    }
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun AjustesNormalPreview() {
    TimeCuberTheme(TemaApp.AZUL_NOCHE) {
        AjustesScreen(
            ajustes = AjustesConfig(modoRetro = false, temaDelSistema = false, temaElegido = TemaApp.AZUL_NOCHE),
            onModoRetro = {}, onTemaRetro = {}, onTemaDelSistema = {}, onTemaElegido = {},
            onMostrarScramble = {}, onTamanoScramble = {}, onFuenteScramble = {},
            onTamanoTimer = {}, onFuenteTimer = {}, onMantenerParaIniciar = {},
            onTiempoEspera = {}, onColorListo = {}, onIdioma = {}, onInspeccion15s = {},
            onOcultarTiempoCorriendo = {},
            onPrecision = {}, onVibracion = {}, onSincronizarNube = {}, onRestablecer = {},
        )
    }
}
