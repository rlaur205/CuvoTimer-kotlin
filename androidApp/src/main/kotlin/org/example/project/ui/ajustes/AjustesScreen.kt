package org.example.project.ui.ajustes

import org.example.project.R
import org.example.project.platform.textoApp
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import org.example.project.ui.plumon.marcoPlumon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.domain.formatoUnDecimal
import org.example.project.domain.importacion.SesionImportada
import org.example.project.model.AjustesConfig
import org.example.project.model.ColorListoAjuste
import org.example.project.model.FuenteScrambleAjuste
import org.example.project.model.FuenteTimerAjuste
import org.example.project.model.IdiomaAjuste
import org.example.project.model.Sesion
import org.example.project.platform.GuardarTextoExportable
import org.example.project.model.PrecisionAjuste
import org.example.project.model.TamanoScramble
import org.example.project.model.TemaRetro
import org.example.project.platform.appVersionString
import org.example.project.theme.LocalModoRetro
import org.example.project.theme.LocalMonoFont
import org.example.project.theme.estiloCronometro
import org.example.project.theme.familiaTitulos
import org.example.project.theme.pesoTituloPantalla
import org.example.project.theme.tamanoTituloPantalla
import org.example.project.theme.LocalTemaApp
import org.example.project.theme.TemaApp
import org.example.project.theme.TemaVisual
import org.example.project.ui.components.EncabezadoClasico
import org.example.project.ui.components.AdaptiveActionButton
import org.example.project.ui.components.AdaptiveCard
import org.example.project.ui.components.AdaptiveSectionHeader
import org.example.project.ui.components.EtiquetaHorizonte
import org.example.project.ui.plumon.trazoPlumon
import org.example.project.theme.BloqueTema
import org.example.project.ui.components.AdaptiveSegmentedControl
import org.example.project.ui.components.AdaptiveSwitch
import org.example.project.ui.components.BrutalCard
import org.example.project.ui.components.MotionSpecs
import org.example.project.ui.components.TimeCuberTheme
import org.example.project.ui.components.rememberBrutalPressOffset
import org.example.project.ui.components.tactilePressScale
import org.example.project.ui.icons.AppIcons
import kotlin.math.roundToInt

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
    onAvisosInspeccion: (Boolean) -> Unit = {},
    sesionesExportables: List<Sesion> = emptyList(),
    guardarArchivo: GuardarTextoExportable? = null,
    cuenta: (@Composable () -> Unit)? = null,
    onModoPlumon: () -> Unit = {},
    onTemaPlumon: (TemaRetro) -> Unit = {},
    onModoHorizonte: () -> Unit = {},
    onTemaHorizonte: (TemaRetro) -> Unit = {},
    dockContentPadding: Dp = 0.dp,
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
    var mostrarExportarTiempos by remember { mutableStateOf(false) }

    val tituloTema = textoApp(R.string.base_tema_app, "Tema de la app")
    val temaSeleccionado = if (retro) {
        when (ajustes.temaRetro) {
            TemaRetro.SISTEMA -> null
            TemaRetro.CLARO -> TemaApp.CLARO
            TemaRetro.OSCURO -> TemaApp.OSCURO
        }
    } else {
        ajustes.temaElegido.takeUnless { ajustes.temaDelSistema }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .then(if (tema.esHorizonte) Modifier else Modifier.background(tema.fondo)),
    ) {
        if (retro) {
            Text(
                text = textoApp(R.string.base_9b8c5566f1, "Ajustes"),
                color = tema.texto,
                fontSize = tema.tamanoTituloPantalla,
                fontWeight = tema.pesoTituloPantalla,
                letterSpacing = (-0.8).sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            )
        } else if (tema.esPlumon || tema.esHorizonte) {
            Text(
                text = textoApp(R.string.base_9b8c5566f1, "Ajustes"),
                color = tema.texto,
                fontSize = tema.tamanoTituloPantalla,
                fontFamily = tema.familiaTitulos,
                fontWeight = tema.pesoTituloPantalla,
                letterSpacing = (-0.6).sp,
                maxLines = 1,
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 10.dp)
                    .then(if (tema.esPlumon) Modifier.drawBehind {
                        drawLine(
                            color = if (tema.esOscuro) Color(0xFF60A5FA) else Color(0xFF1B5FD9),
                            start = Offset(2.dp.toPx(), 6.dp.toPx()),
                            end = Offset(2.dp.toPx(), size.height - 6.dp.toPx()),
                            strokeWidth = 3.dp.toPx(), cap = StrokeCap.Round,
                        )
                    }.padding(start = 12.dp) else Modifier),
            )
        } else {
            EncabezadoClasico(textoApp(R.string.base_9b8c5566f1, "Ajustes"))
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 6.dp + dockContentPadding),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            if (cuenta != null) {
                item(key = "cuenta") { cuenta() }
            }
            // APARIENCIA
            item(key = "apariencia") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    val tono = tema.estilo(BloqueTema.RECORDS).acento
                    EncabezadoAjustes(textoApp(R.string.base_b5807b0dd8, "APARIENCIA"), tono, tema.retroLima)
                    TarjetaAjustes(tono) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateContentSize(MotionSpecs.smoothSpring())
                                .then(if (retro) Modifier.padding(16.dp) else Modifier),
                            verticalArrangement = Arrangement.spacedBy(if (retro) 16.dp else 0.dp),
                        ) {
                            // 1. Idioma
                            FilaValorAdaptive(
                                titulo = textoApp(R.string.base_d62a3259ec, "Idioma"),
                                valor = nombreIdioma(ajustes.idioma),
                                chevron = true,
                                onClick = { mostrarSelectorIdioma = true },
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
                                    text = textoApp(R.string.base_fb7a5a7d48, "Diseño de la app"),
                                    color = tema.texto,
                                    fontSize = 15.sp,
                                    fontWeight = if (retro) FontWeight.ExtraBold else FontWeight.SemiBold,
                                )
                                val configuracion = LocalConfiguration.current
                                val columnas = if (configuracion.fontScale >= 1.3f || configuracion.screenWidthDp < 350) 1 else 2
                                val oscuroSistema = isSystemInDarkTheme()
                                val nombres = listOf(textoApp(R.string.base_64811355f3, "Clásico"), "Retro", "Horizonte", "Plumón")
                                val seleccionadas = listOf(!ajustes.modoRetro && !ajustes.modoHorizonte && !ajustes.modoPlumon, ajustes.modoRetro, ajustes.modoHorizonte, ajustes.modoPlumon)
                                val acciones: List<() -> Unit> = listOf({ onModoRetro(false) }, { onModoRetro(true) }, onModoHorizonte, onModoPlumon)
                                val oscuras = listOf(
                                    if (ajustes.temaDelSistema) oscuroSistema else ajustes.temaElegido.esOscuro,
                                    when (ajustes.temaRetro) { TemaRetro.SISTEMA -> oscuroSistema; TemaRetro.OSCURO -> true; TemaRetro.CLARO -> false },
                                    when (ajustes.temaHorizonte) { TemaRetro.SISTEMA -> oscuroSistema; TemaRetro.OSCURO -> true; TemaRetro.CLARO -> false },
                                    when (ajustes.temaPlumon) { TemaRetro.SISTEMA -> oscuroSistema; TemaRetro.OSCURO -> true; TemaRetro.CLARO -> false },
                                )
                                nombres.indices.chunked(columnas).forEach { indices ->
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        indices.forEach { indice ->
                                            DisenoPreviewCard(
                                                titulo = nombres[indice],
                                                esRetroCard = indice == 1,
                                                esHorizonteCard = indice == 2,
                                                esPlumonCard = indice == 3,
                                                oscura = oscuras[indice],
                                                seleccionada = seleccionadas[indice],
                                                onClick = acciones[indice],
                                                modifier = Modifier.weight(1f),
                                            )
                                        }
                                    }
                                }
                            }
                            if (!retro) DivisorAdaptive()

                            when {
                                ajustes.modoPlumon -> SelectorVarianteTema(
                                    textoApp(R.string.base_apariencia_plumon, "Apariencia de Plumón"),
                                    ajustes.temaPlumon,
                                    onTemaPlumon,
                                )
                                ajustes.modoHorizonte -> SelectorVarianteTema(tituloTema, ajustes.temaHorizonte, onTemaHorizonte)
                                ajustes.modoRetro -> SelectorVarianteTema(tituloTema, ajustes.temaRetro, onTemaRetro)
                                else -> FilaValorAdaptive(
                                    titulo = tituloTema,
                                    valor = nombreTema(temaSeleccionado),
                                    chevron = true,
                                    onClick = { mostrarSelectorTema = true },
                                )
                            }
                        }
                    }
                }
            }

            // TEXTO
            item(key = "texto") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    val tono = if (tema.esOscuro) Color(0xFFFFC75F) else Color(0xFF9A4D00)
                    EncabezadoAjustes(textoApp(R.string.base_134e6ba128, "TEXTO"), tono, tema.retroLila)
                    TarjetaAjustes(tono) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(if (retro) Modifier.padding(16.dp) else Modifier),
                            verticalArrangement = Arrangement.spacedBy(if (retro) 16.dp else 0.dp),
                        ) {
                            FilaToggleAdaptive(
                                titulo = textoApp(R.string.base_bd6d0f9706, "Mostrar scramble"),
                                subtitulo = null,
                                checked = ajustes.mostrarScramble,
                                onCheckedChange = onMostrarScramble,
                            )
                            if (!retro) DivisorAdaptive()
                            FilaValorAdaptive(
                                titulo = textoApp(R.string.base_2354b5dc51, "Fuente del scramble"),
                                valor = nombreFuente(ajustes.fuenteScramble),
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
                                    text = textoApp(R.string.base_de46b45704, "Tamaño del scramble"),
                                    color = tema.texto,
                                    fontSize = 15.sp,
                                    fontWeight = if (retro) FontWeight.ExtraBold else FontWeight.SemiBold,
                                )
                                if (retro) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        TamanoScramble.entries.forEach { t ->
                                            BrutalOptionChip(
                                                label = nombreTamano(t),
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
                                                text = nombreTamano(t),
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
                    val tono = tema.estilo(BloqueTema.PROMEDIOS).acento
                    EncabezadoAjustes(textoApp(R.string.base_0f53992d46, "TEMPORIZADOR"), tono, tema.retroMenta)
                    TarjetaAjustes(tono) {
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
                                        text = textoApp(R.string.base_71fcf6236c, "Tamaño del timer"),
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
                                        style = ajustes.fuenteTimer.estiloCronometro(tema, animatedTimerPreviewSp, monoFont),
                                        color = tema.texto,
                                        maxLines = 1,
                                    )
                                }
                            }
                            if (!retro) DivisorAdaptive()
                            FilaValorAdaptive(
                                titulo = textoApp(R.string.base_0e640267cc, "Fuente del timer"),
                                valor = nombreFuente(ajustes.fuenteTimer),
                                chevron = true,
                                onClick = { mostrarSelectorFuenteTimer = true },
                            )
                            if (!retro) DivisorAdaptive()
                            FilaToggleAdaptive(
                                titulo = textoApp(R.string.base_7432bd76df, "Inspección de 15 s"),
                                subtitulo = null,
                                checked = ajustes.inspeccion15s,
                                onCheckedChange = onInspeccion15s,
                            )
                            if (ajustes.inspeccion15s) {
                                if (!retro) DivisorAdaptive()
                                FilaToggleAdaptive(
                                    titulo = textoApp(R.string.base_0d66f0371e, "Avisos visuales a los 8 y 12 s"),
                                    subtitulo = null,
                                    checked = ajustes.avisosInspeccion,
                                    onCheckedChange = onAvisosInspeccion,
                                )
                            }
                            if (!retro) DivisorAdaptive()
                            FilaToggleAdaptive(
                                titulo = textoApp(R.string.base_8855d39eb3, "Ocultar tiempo al correr"),
                                subtitulo = null,
                                checked = ajustes.ocultarTiempoCorriendo,
                                onCheckedChange = onOcultarTiempoCorriendo,
                            )
                            if (!retro) DivisorAdaptive()
                            FilaToggleAdaptive(
                                titulo = textoApp(R.string.base_79bc11a259, "Mantener para iniciar"),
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
                                        text = textoApp(R.string.base_4b23419cfd, "Tiempo de espera"),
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
                                    text = textoApp(R.string.base_9041d7e36c, "Color al estar listo"),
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
                                    text = textoApp(R.string.base_precision, "Precisión"),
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
                                titulo = textoApp(R.string.base_vibracion, "Vibración"),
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
                    val tono = tema.estilo(BloqueTema.PROGRESO).acento
                    EncabezadoAjustes(textoApp(R.string.base_5c3513f661, "DATOS"), tono, tema.retroCielo)
                    TarjetaAjustes(tono) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(if (retro) Modifier.padding(16.dp) else Modifier),
                            verticalArrangement = Arrangement.spacedBy(if (retro) 14.dp else 0.dp),
                        ) {
                            if (guardarArchivo != null) {
                                FilaValorAdaptive(
                                    titulo = textoApp(R.string.base_8c1e61c21a, "Exportar tiempos"),
                                    valor = "JSON, CSV",
                                    chevron = true,
                                    onClick = { mostrarExportarTiempos = true },
                                )
                                if (!retro) DivisorAdaptive()
                            }
                            FilaValorAdaptive(
                                titulo = textoApp(R.string.base_163047ff71, "Importar tiempos"),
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
                    val tono = tema.estilo(BloqueTema.RECORDS).acento
                    EncabezadoAjustes(textoApp(R.string.base_fd34968016, "ACERCA DE"), tono, tema.retroCoral)
                    TarjetaAjustes(tono) {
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
                                    Text(textoApp(R.string.base_cc72c727a5, "Versión"), color = tema.texto, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                                    Text(
                                        text = appVersionString(),
                                        fontFamily = LocalMonoFont.current,
                                        color = tema.textoSecundario,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                FilaValorAdaptive(
                                    titulo = textoApp(R.string.base_361116e169, "Licencias de terceros"),
                                    valor = "",
                                    chevron = true,
                                    onClick = { mostrarLicencias = true },
                                )
                            } else {
                                FilaValorAdaptive(titulo = textoApp(R.string.base_cc72c727a5, "Versión"), valor = appVersionString(), onClick = null)
                                DivisorAdaptive()
                                FilaValorAdaptive(titulo = textoApp(R.string.base_361116e169, "Licencias de terceros"), valor = "", chevron = true, onClick = { mostrarLicencias = true })
                                DivisorAdaptive()
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { confirmarRestablecer = true }
                                        .padding(horizontal = 16.dp, vertical = 15.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(textoApp(R.string.base_1d5b15487c, "Restablecer ajustes"), color = tema.colorPeligro, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                    if (retro) {
                        AdaptiveActionButton(
                            texto = textoApp(R.string.base_1d5b15487c, "Restablecer ajustes"),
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

    if (mostrarSelectorTema) {
        TemaSelectorSheet(
            temaElegido = if (ajustes.modoHorizonte) when (ajustes.temaHorizonte) { TemaRetro.SISTEMA -> null; TemaRetro.CLARO -> TemaApp.CLARO; TemaRetro.OSCURO -> TemaApp.OSCURO } else temaSeleccionado,
            onSelect = { opcion ->
                if (ajustes.modoHorizonte) {
                    onTemaHorizonte(when (opcion) { null -> TemaRetro.SISTEMA; TemaApp.OSCURO -> TemaRetro.OSCURO; else -> TemaRetro.CLARO })
                } else if (retro) {
                    onTemaRetro(when (opcion) {
                        null -> TemaRetro.SISTEMA
                        TemaApp.OSCURO -> TemaRetro.OSCURO
                        else -> TemaRetro.CLARO
                    })
                } else {
                    opcion?.let(onTemaElegido)
                    onTemaDelSistema(opcion == null)
                }
            },
            onDismiss = { mostrarSelectorTema = false },
        )
    }
    if (mostrarSelectorIdioma) {
        IdiomaSelectorSheet(ajustes.idioma, onIdioma) { mostrarSelectorIdioma = false }
    }
    if (mostrarSelectorFuenteScramble) {
        FuenteSelectorSheet(textoApp(R.string.base_2354b5dc51, "Fuente del scramble"), FuenteScrambleAjuste.entries, ajustes.fuenteScramble, "R U2 F′", onFuenteScramble) { mostrarSelectorFuenteScramble = false }
    }
    if (mostrarSelectorFuenteTimer) {
        FuenteSelectorSheet(textoApp(R.string.base_0e640267cc, "Fuente del timer"), FuenteTimerAjuste.entries, ajustes.fuenteTimer, ajustes.precision.ejemplo, onFuenteTimer) { mostrarSelectorFuenteTimer = false }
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

    if (mostrarExportarTiempos && guardarArchivo != null) {
        ExportarTiemposSheet(sesionesExportables, guardarArchivo) { mostrarExportarTiempos = false }
    }

    if (confirmarRestablecer) {
        AlertDialog(
            onDismissRequest = { confirmarRestablecer = false },
            containerColor = tema.superficie,
            titleContentColor = tema.texto,
            textContentColor = tema.textoSecundario,
            title = { Text(textoApp(R.string.base_fd3986c38a, "¿Restablecer los ajustes?"), fontWeight = FontWeight.Bold) },
            text = { Text(textoApp(R.string.base_9df05bb866, "Se restaurarán los valores predeterminados de esta pantalla. No se modifican tus tiempos ni tus sesiones.")) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onRestablecer()
                        confirmarRestablecer = false
                    },
                ) {
                    Text(textoApp(R.string.base_7c0341a497, "Restablecer"), color = tema.colorPeligro, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmarRestablecer = false }) {
                    Text(textoApp(R.string.base_847607d75e, "Cancelar"), color = tema.textoSecundario)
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
    esHorizonteCard: Boolean = false,
    esPlumonCard: Boolean = false,
    oscura: Boolean,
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
            seleccionada && tema.esPlumon -> if (tema.esOscuro) Color(0xFF60A5FA) else Color(0xFF1761D9)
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
            .selectable(selected = seleccionada, role = Role.RadioButton, interactionSource = interactionSource, indication = null, onClick = onClick),
    ) {
        // Ilustración superior
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(5.dp)
                .aspectRatio(1.55f)
                .clip(RoundedCornerShape(10.dp))
                .clearAndSetSemantics {},
        ) {
            if (esPlumonCard) {
                val ink = if (oscura) Color(0xFFF5F5F2) else Color(0xFF111111)
                val verde = if (oscura) Color(0xFF42D682) else Color(0xFF128044)
                val rojo = if (oscura) Color(0xFFFF595C) else Color(0xFFD92B2B)
                val azul = if (oscura) Color(0xFF60A5FA) else Color(0xFF1B5FD9)
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRect(if (oscura) Color.Black else Color.White)
                    val stroke = Stroke(width = 2.dp.toPx())
                    drawRoundRect(ink, topLeft = Offset(size.width * .1f, size.height * .12f),
                        size = Size(size.width * .8f, size.height * .18f), cornerRadius = CornerRadius(8.dp.toPx()), style = stroke)
                    drawRoundRect(ink, topLeft = Offset(size.width * .11f, size.height * .73f),
                        size = Size(size.width * .78f, size.height * .18f), cornerRadius = CornerRadius(8.dp.toPx()), style = stroke)
                    drawOval(verde, topLeft = Offset(size.width * .23f, size.height * .35f),
                        size = Size(size.width * .42f, size.height * .31f), style = stroke)
                    drawOval(azul, topLeft = Offset(size.width * .15f, size.height * .77f),
                        size = Size(size.width * .1f, size.height * .1f), style = Stroke(width = 1.6.dp.toPx()))
                    drawLine(rojo, Offset(size.width * .67f, size.height * .63f), Offset(size.width * .81f, size.height * .63f), strokeWidth = 2.dp.toPx())
                }
                Row(Modifier.align(Alignment.Center), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("8.42", color = verde, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text("9.15", color = rojo, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            } else if (esHorizonteCard) {
                val textura = ImageBitmap.imageResource(R.drawable.horizonte_textura_pincel)
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRect(brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                        if (oscura) listOf(Color(0xFF0B112E), Color(0xFF18133B), Color(0xFF241242))
                        else listOf(Color(0xFFF0B9A7), Color(0xFFE3C6CB), Color(0xFFC6B0DC)),
                    ))
                    val destino = IntSize(size.width.toInt().coerceAtLeast(1), size.height.toInt().coerceAtLeast(1))
                    drawImage(textura, dstSize = destino, alpha = if (oscura) .86f else .72f,
                        blendMode = BlendMode.Overlay, filterQuality = FilterQuality.Medium)
                    drawImage(textura, dstSize = destino, alpha = if (oscura) .62f else .52f,
                        blendMode = BlendMode.Softlight, filterQuality = FilterQuality.Medium)
                    drawCircle(if (oscura) Color(0xFFFFC75F) else Color(0xFF9A4D00), radius = 10.dp.toPx(), center = Offset(size.width * .74f, size.height * .62f), alpha = .78f)
                    val lejano = Path().apply {
                        moveTo(0f, size.height); lineTo(0f, size.height * .74f)
                        quadraticTo(size.width * .45f, size.height * .56f, size.width, size.height * .68f)
                        lineTo(size.width, size.height); close()
                    }
                    drawPath(lejano, if (oscura) Color(0xFFD2C4FF) else Color(0xFF4D3494), alpha = .48f)
                    val cercano = Path().apply {
                        moveTo(0f, size.height); lineTo(0f, size.height * .82f)
                        quadraticTo(size.width * .62f, size.height * .70f, size.width, size.height * .84f)
                        lineTo(size.width, size.height); close()
                    }
                    drawPath(cercano, if (oscura) Color(0xFF0C102B) else Color(0xFF262B52), alpha = .58f)
                }
                Text("8.42", modifier = Modifier.align(Alignment.Center).offset(y = (-14).dp), color = if (oscura) Color(0xFFFAF6EC) else Color(0xFF17142E), fontSize = 20.sp, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold)
            } else if (!esRetroCard) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(if (oscura) Color(0xFF141A29) else Color(0xFFDEE8F2)),
                ) {
                    val padX = size.width * 0.13f
                    val padY = size.height * 0.15f
                    val cardW = size.width - padX * 2f
                    val cardH = size.height - padY * 2f
                    drawRoundRect(
                        color = if (oscura) Color(0xFF212B40) else Color(0xFFF0F5FA),
                        topLeft = Offset(padX, padY),
                        size = Size(cardW, cardH),
                        cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
                    )
                    drawRoundRect(
                        color = if (oscura) Color(0xFF3D4F6B) else Color(0xFFB8CADB),
                        topLeft = Offset(padX, padY),
                        size = Size(cardW, cardH),
                        cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
                        style = Stroke(width = 1.2.dp.toPx()),
                    )
                    val waveColors = if (oscura) listOf(Color(0xFF3D4F6B), Color(0xFF9EB8D9), Color(0xFF5E85B8)) else listOf(Color(0xFFB8CADB), Color(0xFF2E4566), Color(0xFF4D7DB3))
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
                val canvasBg = if (oscura) Color(0xFF050505) else Color(0xFFF6F0DD)
                val dotColor = if (oscura) Color(0xFF282828) else Color(0xFFDDD5BC)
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
                        color = if (oscura) Color(0xFF363636) else ink,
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
                        color = if (oscura) Color(0xFF363636) else ink,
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
                tema.esPlumon -> if (tema.esOscuro) Color(0xFF60A5FA) else Color(0xFF1761D9)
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
                fontSize = if (tema.esPlumon || tema.esHorizonte) 16.sp else 15.sp,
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
private fun SelectorVarianteTema(titulo: String, actual: TemaRetro, onSelect: (TemaRetro) -> Unit) {
    val tema = LocalTemaApp.current
    val forma = RoundedCornerShape(9.dp)
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(titulo, color = tema.texto, fontWeight = FontWeight.SemiBold)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            listOf(TemaRetro.CLARO, TemaRetro.OSCURO, TemaRetro.SISTEMA).forEach { opcion ->
                val activo = actual == opcion
                val nombre = when (opcion) {
                    TemaRetro.CLARO -> nombreTema(TemaApp.CLARO)
                    TemaRetro.OSCURO -> nombreTema(TemaApp.OSCURO)
                    TemaRetro.SISTEMA -> textoApp(R.string.base_idioma_sistema, "Sistema")
                }
                val relleno = when {
                    !activo || tema.esPlumon -> tema.superficie
                    tema.esRetro -> tema.retroLima
                    else -> tema.acento
                }
                val borde = when {
                    tema.esRetro -> tema.bordeBrutal
                    activo -> tema.acento
                    else -> tema.linea
                }
                val tinta = when {
                    !activo -> tema.texto
                    tema.esPlumon -> tema.acento
                    tema.esRetro -> tema.retroTintaOscura
                    else -> tema.textoSobreAcento
                }
                Box(
                    Modifier.weight(1f)
                        .heightIn(min = 44.dp)
                        .background(relleno, forma)
                        .then(if (tema.esPlumon) Modifier.marcoPlumon(borde, 2.dp, 9.dp)
                        else Modifier.border(if (tema.esRetro) 1.7.dp else 1.dp, borde, forma))
                        .clip(forma)
                        .selectable(selected = activo, role = Role.RadioButton) { onSelect(opcion) }
                        .padding(horizontal = 3.dp, vertical = 5.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (LocalDensity.current.fontScale < 1.3f) {
                            val icono = when (opcion) {
                                TemaRetro.CLARO -> AppIcons.Sun
                                TemaRetro.OSCURO -> AppIcons.Moon
                                TemaRetro.SISTEMA -> AppIcons.SystemAppearance
                            }
                            Icon(icono, contentDescription = null, tint = tinta, modifier = Modifier.size(14.dp))
                        }
                        Text(nombre, color = tinta, textAlign = TextAlign.Center, fontWeight = FontWeight.SemiBold,
                            maxLines = 2, fontSize = if (tema.esPlumon || tema.esHorizonte) 14.sp else 13.sp)
                    }
                }
            }
        }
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
                fontSize = if (tema.esPlumon || tema.esHorizonte) 16.sp else 15.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
            )
            if (valor.isNotEmpty()) {
                Text(
                    text = valor,
                    color = tema.textoSecundario,
                    fontSize = if (tema.esPlumon || tema.esHorizonte) 15.sp else 14.sp,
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
internal fun EncabezadoAjustes(titulo: String, tono: Color, colorRetro: Color) {
    val tema = LocalTemaApp.current
    when {
        tema.esHorizonte -> EtiquetaHorizonte(titulo, tono)
        tema.esPlumon -> Text(
            titulo.lowercase().replaceFirstChar { it.titlecase() },
            color = tema.texto,
            fontSize = 19.sp,
            fontWeight = FontWeight.ExtraBold,
            fontFamily = tema.familiaTitulos,
        )
        tema.esRetro -> AdaptiveSectionHeader(titulo, retroContainerColor = colorRetro)
        else -> Text(
            titulo.uppercase(),
            modifier = Modifier.padding(start = 20.dp),
            color = tema.texto,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
internal fun TarjetaAjustes(
    tono: Color,
    onClick: (() -> Unit)? = null,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit,
) {
    val tema = LocalTemaApp.current
    AdaptiveCard(
        modifier = if (tema.esHorizonte) Modifier.clip(RoundedCornerShape(11.dp)).drawWithContent {
            drawContent()
            drawRect(tono.copy(alpha = .64f), size = Size(size.width, 2.dp.toPx()))
        } else Modifier,
        radius = if (tema.esHorizonte) 11.dp else if (tema.esRetro) 24.dp else 18.dp,
        onClick = onClick,
        content = content,
    )
}

@Composable
private fun DivisorAdaptive() {
    val tema = LocalTemaApp.current
    if (tema.esPlumon) {
        Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(5.dp).trazoPlumon(tema.linea, 1.35.dp))
    } else {
        HorizontalDivider(
            color = tema.linea.copy(alpha = if (tema.esHorizonte) .32f else .6f),
            modifier = Modifier.padding(horizontal = 16.dp),
        )
    }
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
