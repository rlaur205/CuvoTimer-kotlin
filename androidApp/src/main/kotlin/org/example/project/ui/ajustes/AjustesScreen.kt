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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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
import org.example.project.model.TamanoScramble
import org.example.project.model.TemaRetro
import org.example.project.platform.appVersionString
import org.example.project.theme.FuenteArcade
import org.example.project.theme.LocalModoRetro
import org.example.project.theme.LocalMonoFont
import org.example.project.theme.estiloCronometro
import org.example.project.theme.familiaTitulos
import org.example.project.theme.pesoTituloPantalla
import org.example.project.theme.tamanoTituloPantalla
import org.example.project.theme.LocalTemaApp
import org.example.project.theme.FuenteTicket
import org.example.project.theme.TemaApp
import org.example.project.theme.TemaVisual
import org.example.project.ui.ticket.TicketDivisorPunteado
import org.example.project.ui.ticket.TicketSeparadorCorte
import org.example.project.ui.ticket.TicketTopHeader
import org.example.project.ui.ticket.colorearScrambleTicket
import org.example.project.ui.ticket.crearPathTiraRifaHorizontal
import org.example.project.ui.ticket.fondoTicket
import org.example.project.ui.ticket.reciboDentadoDoble
import org.example.project.ui.ticket.tarjetaBoletoPerforado
import org.example.project.ui.ticket.ticketBorde
import org.example.project.ui.ticket.ticketCoral
import org.example.project.ui.ticket.ticketIndigoFondo
import org.example.project.ui.ticket.ticketSombra
import org.example.project.ui.ticket.ticketTalon
import org.example.project.ui.ticket.ticketTextoContraste
import org.example.project.ui.arcade.ArcadeDivisorPellets
import org.example.project.ui.arcade.ArcadeEncabezadoPellet
import org.example.project.ui.arcade.ArcadeTopHeader
import org.example.project.ui.arcade.arcadeAmarillo
import org.example.project.ui.arcade.arcadeSombra
import org.example.project.ui.arcade.arcadeSuperficieProfunda
import org.example.project.ui.arcade.arcadeTextoContraste
import org.example.project.ui.arcade.colorearScrambleArcade
import org.example.project.ui.arcade.fondoArcade
import org.example.project.ui.arcade.placaPixelArcade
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
import org.example.project.ui.diario.DiarioEncabezadoSeccion
import org.example.project.ui.diario.DiarioTopMasthead
import org.example.project.ui.diario.colorearScrambleDiario
import org.example.project.ui.diario.diarioOcre
import org.example.project.ui.diario.diarioReglaSuave
import org.example.project.ui.diario.diarioTextoSobreOcre
import org.example.project.ui.diario.diarioTextoSobreTinta
import org.example.project.ui.diario.fondoPapelDiario
import org.example.project.ui.icons.AppIcons
import org.example.project.ui.terminal.TerminalPaneHeader
import org.example.project.ui.terminal.TerminalTopTabBar
import org.example.project.ui.terminal.colorearScrambleOneDark
import org.example.project.ui.terminal.terminalDivisorSuave
import org.example.project.ui.terminal.terminalElevado
import org.example.project.ui.plano.CotaSeccionPlano
import org.example.project.ui.plano.PlanoDivisorTecnico
import org.example.project.ui.plano.PlanoTopHeader
import org.example.project.ui.plano.colorearScramblePlano
import org.example.project.ui.plano.fondoPlano
import org.example.project.ui.plano.marcoCrucePlano
import org.example.project.ui.plano.placaChaflanPlano
import org.example.project.ui.plano.planoBorde
import org.example.project.ui.plano.planoCian
import org.example.project.ui.plano.planoHeroFondo
import org.example.project.ui.plano.planoSuperficieProfunda
import org.example.project.theme.FuentePlano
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
    onModoTerminal: () -> Unit = {},
    onTemaTerminal: (TemaRetro) -> Unit = {},
    onModoDiario: () -> Unit = {},
    onTemaDiario: (TemaRetro) -> Unit = {},
    onModoArcade: () -> Unit = {},
    onTemaArcade: (TemaRetro) -> Unit = {},
    onModoTicket: () -> Unit = {},
    onTemaTicket: (TemaRetro) -> Unit = {},
    onModoPlano: () -> Unit = {},
    onTemaPlano: (TemaRetro) -> Unit = {},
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
            .then(
                when {
                    tema.esDiario -> Modifier.fondoPapelDiario(tema)
                    tema.esTicket -> Modifier.fondoTicket(tema)
                    tema.esArcade -> Modifier.fondoArcade(tema)
                    tema.esPlano -> Modifier.fondoPlano(tema)
                    tema.esHorizonte || tema.esTerminal -> Modifier
                    else -> Modifier.background(tema.fondo)
                },
            ),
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
        } else if (tema.esTerminal) {
            TerminalTopTabBar(
                titulo = textoApp(R.string.base_9b8c5566f1, "Ajustes"),
            )
        } else if (tema.esDiario) {
            DiarioTopMasthead(
                titulo = textoApp(R.string.base_9b8c5566f1, "Ajustes"),
            )
        } else if (tema.esTicket) {
            TicketTopHeader(
                titulo = textoApp(R.string.base_9b8c5566f1, "Ajustes"),
            )
        } else if (tema.esArcade) {
            ArcadeTopHeader(
                titulo = textoApp(R.string.base_9b8c5566f1, "Ajustes"),
            )
        } else if (tema.esPlano) {
            PlanoTopHeader(
                titulo = textoApp(R.string.base_9b8c5566f1, "Ajustes"),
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
                                val columnas = if (configuracion.fontScale >= 1.35f || configuracion.screenWidthDp < 320) 2 else 3
                                val compacto = columnas == 3
                                val oscuroSistema = isSystemInDarkTheme()
                                val clasicoOscuro = if (ajustes.temaDelSistema) oscuroSistema else ajustes.temaElegido.esOscuro
                                val retroOscuro = when (ajustes.temaRetro) { TemaRetro.SISTEMA -> oscuroSistema; TemaRetro.OSCURO -> true; TemaRetro.CLARO -> false }
                                val horizonteOscuro = when (ajustes.temaHorizonte) { TemaRetro.SISTEMA -> oscuroSistema; TemaRetro.OSCURO -> true; TemaRetro.CLARO -> false }
                                val plumonOscuro = when (ajustes.temaPlumon) { TemaRetro.SISTEMA -> oscuroSistema; TemaRetro.OSCURO -> true; TemaRetro.CLARO -> false }
                                val terminalOscuro = when (ajustes.temaTerminal) { TemaRetro.SISTEMA -> oscuroSistema; TemaRetro.OSCURO -> true; TemaRetro.CLARO -> false }
                                val diarioOscuro = when (ajustes.temaDiario) { TemaRetro.SISTEMA -> oscuroSistema; TemaRetro.OSCURO -> true; TemaRetro.CLARO -> false }
                                val arcadeOscuro = when (ajustes.temaArcade) { TemaRetro.SISTEMA -> oscuroSistema; TemaRetro.OSCURO -> true; TemaRetro.CLARO -> false }
                                val ticketOscuro = when (ajustes.temaTicket) { TemaRetro.SISTEMA -> oscuroSistema; TemaRetro.OSCURO -> true; TemaRetro.CLARO -> false }
                                val planoOscuro = when (ajustes.temaPlano) { TemaRetro.SISTEMA -> oscuroSistema; TemaRetro.OSCURO -> true; TemaRetro.CLARO -> false }
                                val opciones = listOf(
                                    OpcionDisenoPreview(TipoDisenoPreview.CLASICO, textoApp(R.string.base_64811355f3, "Clásico"), clasicoOscuro, !ajustes.modoRetro && !ajustes.modoHorizonte && !ajustes.modoPlumon && !ajustes.modoTerminal && !ajustes.modoDiario && !ajustes.modoArcade && !ajustes.modoTicket && !ajustes.modoPlano, true) { onModoRetro(false) },
                                    OpcionDisenoPreview(TipoDisenoPreview.RETRO, "Retro", retroOscuro, ajustes.modoRetro, true) { onModoRetro(true) },
                                    OpcionDisenoPreview(TipoDisenoPreview.HORIZONTE, "Horizonte", horizonteOscuro, ajustes.modoHorizonte, true, onModoHorizonte),
                                    OpcionDisenoPreview(TipoDisenoPreview.PLUMON, "Plumón", plumonOscuro, ajustes.modoPlumon, true, onModoPlumon),
                                    OpcionDisenoPreview(TipoDisenoPreview.DIARIO, "Diario", diarioOscuro, ajustes.modoDiario, true, onModoDiario),
                                    OpcionDisenoPreview(TipoDisenoPreview.TICKET, "Ticket", ticketOscuro, ajustes.modoTicket, true, onModoTicket),
                                    OpcionDisenoPreview(TipoDisenoPreview.ARCADE, "Arcade", arcadeOscuro, ajustes.modoArcade, true, onModoArcade),
                                    OpcionDisenoPreview(TipoDisenoPreview.PLANO, "Plano", planoOscuro, ajustes.modoPlano, true, onModoPlano),
                                    OpcionDisenoPreview(TipoDisenoPreview.TERMINAL, "Terminal", terminalOscuro, ajustes.modoTerminal, true, onModoTerminal),
                                )
                                opciones.chunked(columnas).forEach { fila ->
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                        fila.forEach { opcion ->
                                            DisenoPreviewCard(
                                                opcion = opcion,
                                                compacto = compacto,
                                                modifier = Modifier.weight(1f),
                                            )
                                        }
                                        repeat(columnas - fila.size) {
                                            Spacer(Modifier.weight(1f))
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
                                ajustes.modoTerminal -> SelectorVarianteTema(tituloTema, ajustes.temaTerminal, onTemaTerminal)
                                ajustes.modoDiario -> SelectorVarianteTema(tituloTema, ajustes.temaDiario, onTemaDiario)
                                ajustes.modoArcade -> SelectorVarianteTema(tituloTema, ajustes.temaArcade, onTemaArcade)
                                ajustes.modoTicket -> SelectorVarianteTema(tituloTema, ajustes.temaTicket, onTemaTicket)
                                ajustes.modoPlano -> SelectorVarianteTema(tituloTema, ajustes.temaPlano, onTemaPlano)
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
                                        .then(
                                            when {
                                                tema.esTicket -> Modifier.reciboDentadoDoble(
                                                    fondo = tema.ticketTalon,
                                                    borde = tema.ticketBorde,
                                                    sombra = tema.ticketSombra,
                                                    altoDiente = 5.dp,
                                                )
                                                tema.esPlano -> Modifier.marcoCrucePlano(
                                                    fondo = tema.planoSuperficieProfunda,
                                                    borde = tema.planoBorde,
                                                    colorEscuadra = tema.planoCian,
                                                    overshoot = 6.dp,
                                                    largoEscuadra = 11.dp,
                                                    grosorBorde = 1.2.dp,
                                                )
                                                retro -> Modifier
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .background(tema.retroLila)
                                                    .border(1.6.dp, tema.bordeBrutal, RoundedCornerShape(14.dp))
                                                tema.esArcade -> Modifier.placaPixelArcade(
                                                    fondo = tema.arcadeSuperficieProfunda,
                                                    borde = tema.linea,
                                                    paso = 3.5.dp,
                                                )
                                                tema.esTerminal -> Modifier
                                                    .background(tema.fondo)
                                                    .border(1.dp, tema.linea)
                                                tema.esDiario -> Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(tema.fondo)
                                                    .border(1.2.dp, tema.linea.copy(alpha = 0.65f), RoundedCornerShape(6.dp))
                                                else -> Modifier
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .background(tema.fondo.copy(alpha = 0.7f))
                                            },
                                        )
                                        .padding(12.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (tema.esTerminal) {
                                        Text(
                                            text = colorearScrambleOneDark("R U2 F' D L2 B R' U", tema),
                                            style = ajustes.fuenteScramble.textStyle(
                                                sizeSp = animatedScrambleSp,
                                                monoFontOverride = LocalMonoFont.current,
                                            ),
                                            textAlign = TextAlign.Center,
                                            maxLines = 2,
                                        )
                                    } else if (tema.esTicket) {
                                        Text(
                                            text = colorearScrambleTicket("R U2 F' D L2 B R' U", tema),
                                            style = ajustes.fuenteScramble.textStyle(
                                                sizeSp = animatedScrambleSp,
                                                weightOverride = FontWeight.Bold,
                                                monoFontOverride = LocalMonoFont.current,
                                            ),
                                            textAlign = TextAlign.Center,
                                            maxLines = 2,
                                        )
                                    } else if (tema.esPlano) {
                                        Text(
                                            text = colorearScramblePlano("R U2 F' D L2 B R' U", tema),
                                            style = ajustes.fuenteScramble.textStyle(
                                                sizeSp = animatedScrambleSp,
                                                weightOverride = FontWeight.Bold,
                                                monoFontOverride = LocalMonoFont.current,
                                            ),
                                            textAlign = TextAlign.Center,
                                            maxLines = 2,
                                        )
                                    } else if (tema.esArcade) {
                                        Text(
                                            text = colorearScrambleArcade("R U2 F' D L2 B R' U", tema),
                                            style = ajustes.fuenteScramble.textStyle(
                                                sizeSp = animatedScrambleSp,
                                                weightOverride = FontWeight.Bold,
                                                monoFontOverride = LocalMonoFont.current,
                                            ),
                                            textAlign = TextAlign.Center,
                                            maxLines = 2,
                                        )
                                    } else if (tema.esDiario) {
                                        Text(
                                            text = colorearScrambleDiario("R U2 F' D L2 B R' U", tema),
                                            style = ajustes.fuenteScramble.textStyle(
                                                sizeSp = animatedScrambleSp,
                                                weightOverride = FontWeight.Bold,
                                                monoFontOverride = LocalMonoFont.current,
                                            ),
                                            textAlign = TextAlign.Center,
                                            maxLines = 2,
                                        )
                                    } else {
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
                                        .then(
                                            when {
                                                tema.esTicket -> Modifier.tarjetaBoletoPerforado(
                                                    fondo = tema.ticketTalon,
                                                    borde = tema.ticketBorde,
                                                    sombra = tema.ticketSombra,
                                                    radio = 8.dp,
                                                    muesca = 4.dp,
                                                )
                                                tema.esPlano -> Modifier.marcoCrucePlano(
                                                    fondo = tema.planoSuperficieProfunda,
                                                    borde = tema.planoBorde,
                                                    colorEscuadra = tema.planoCian,
                                                    overshoot = 6.dp,
                                                    largoEscuadra = 11.dp,
                                                    grosorBorde = 1.2.dp,
                                                )
                                                retro -> Modifier
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .background(tema.fondo)
                                                    .border(1.6.dp, tema.bordeBrutal, RoundedCornerShape(14.dp))
                                                tema.esArcade -> Modifier.placaPixelArcade(
                                                    fondo = tema.arcadeSuperficieProfunda,
                                                    borde = tema.linea,
                                                    paso = 3.5.dp,
                                                )
                                                tema.esTerminal -> Modifier
                                                    .background(tema.fondo)
                                                    .border(1.dp, tema.linea)
                                                tema.esDiario -> Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(tema.fondo)
                                                    .border(1.2.dp, tema.linea.copy(alpha = 0.65f), RoundedCornerShape(6.dp))
                                                else -> Modifier
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .background(tema.fondo.copy(alpha = 0.7f))
                                            },
                                        )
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
                                                    .size(if (tema.esTerminal) 34.dp else 40.dp)
                                                    .clip(if (tema.esTerminal) RoundedCornerShape(0.dp) else CircleShape)
                                                    .border(
                                                        if (tema.esTerminal) 2.dp else 2.5.dp,
                                                        if (tema.esTerminal) { if (selected) tema.texto else Color.Transparent } else ringColor,
                                                        if (tema.esTerminal) RoundedCornerShape(0.dp) else CircleShape,
                                                    )
                                                    .clickable(
                                                        interactionSource = circleSource,
                                                        indication = null,
                                                    ) { onColorListo(opcion) },
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(if (tema.esTerminal) 26.dp else 28.dp)
                                                        .clip(if (tema.esTerminal) RoundedCornerShape(0.dp) else CircleShape)
                                                        .background(opcion.color(tema.esOscuro))
                                                        .border(
                                                            1.dp,
                                                            if (tema.esTerminal) tema.linea else Color.Black.copy(alpha = 0.08f),
                                                            if (tema.esTerminal) RoundedCornerShape(0.dp) else CircleShape,
                                                        ),
                                                )
                                            }
                                        }
                                    }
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
            shape = RoundedCornerShape(if (tema.esTerminal || tema.esArcade) 0.dp else if (tema.esPlano) 6.dp else if (tema.esDiario) 12.dp else if (tema.esTicket) 14.dp else 28.dp),
            containerColor = tema.superficie,
            titleContentColor = tema.texto,
            textContentColor = tema.textoSecundario,
            title = {
                Text(
                    if (tema.esArcade || tema.esTicket || tema.esPlano) textoApp(R.string.base_fd3986c38a, "¿Restablecer los ajustes?").uppercase() else textoApp(R.string.base_fd3986c38a, "¿Restablecer los ajustes?"),
                    fontFamily = when {
                        tema.esArcade -> FuenteArcade
                        tema.esTicket -> FuenteTicket
                        tema.esPlano -> FuentePlano
                        else -> FontFamily.Default
                    },
                    fontWeight = FontWeight.Bold,
                )
            },
            text = { Text(textoApp(R.string.base_9df05bb866, "Se restaurarán los valores predeterminados de esta pantalla. No se modifican tus tiempos ni tus sesiones.")) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onRestablecer()
                        confirmarRestablecer = false
                    },
                ) {
                    Text(
                        if (tema.esArcade || tema.esTicket || tema.esPlano) textoApp(R.string.base_7c0341a497, "Restablecer").uppercase() else textoApp(R.string.base_7c0341a497, "Restablecer"),
                        color = tema.colorPeligro,
                        fontFamily = when {
                            tema.esArcade -> FuenteArcade
                            tema.esTicket -> FuenteTicket
                            tema.esPlano -> FuentePlano
                            else -> FontFamily.Default
                        },
                        fontWeight = FontWeight.Bold,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmarRestablecer = false }) {
                    Text(
                        if (tema.esArcade || tema.esTicket || tema.esPlano) textoApp(R.string.base_847607d75e, "Cancelar").uppercase() else textoApp(R.string.base_847607d75e, "Cancelar"),
                        color = tema.textoSecundario,
                        fontFamily = when {
                            tema.esArcade -> FuenteArcade
                            tema.esTicket -> FuenteTicket
                            tema.esPlano -> FuentePlano
                            else -> FontFamily.Default
                        },
                    )
                }
            },
        )
    }
}

private enum class TipoDisenoPreview {
    CLASICO, RETRO, HORIZONTE, PLUMON, DIARIO, TICKET, ARCADE, PLANO, TERMINAL
}

private data class OpcionDisenoPreview(
    val tipo: TipoDisenoPreview,
    val titulo: String,
    val oscura: Boolean,
    val seleccionada: Boolean,
    val disponible: Boolean,
    val onClick: () -> Unit,
)

/**
 * Tarjeta visual de previsualización de diseño en formato cuadrícula 3×3.
 */
@Composable
private fun DisenoPreviewCard(
    opcion: OpcionDisenoPreview,
    compacto: Boolean,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    val retro = LocalModoRetro.current
    val seleccionada = opcion.seleccionada
    val oscura = opcion.oscura
    val shape = RoundedCornerShape(if (tema.esTerminal || tema.esArcade) 0.dp else if (tema.esDiario) 6.dp else if (compacto) 12.dp else 14.dp)
    val interactionSource = remember { MutableInteractionSource() }

    val borderColor by animateColorAsState(
        targetValue = when {
            seleccionada && retro && tema.esOscuro -> tema.retroLima
            seleccionada && retro -> tema.retroTintaOscura
            seleccionada && tema.esPlumon -> if (tema.esOscuro) Color(0xFF60A5FA) else Color(0xFF1761D9)
            seleccionada -> tema.acento
            !opcion.disponible -> tema.linea.copy(alpha = 0.45f)
            retro -> tema.bordeBrutal.copy(alpha = 0.7f)
            tema.esTerminal || tema.esArcade -> tema.linea
            else -> tema.linea.copy(alpha = 0.75f)
        },
        animationSpec = MotionSpecs.colorTween(),
    )
    val borderWidth = if (seleccionada) 2.2.dp else 1.1.dp
    val footerBg = when {
        seleccionada && retro && tema.esOscuro -> Color(0xFF232919)
        seleccionada && retro -> Color(0xFFF3EFE0)
        seleccionada && tema.esTerminal -> tema.terminalElevado
        else -> tema.superficie
    }

    Column(
        modifier = modifier
            .then(if (opcion.disponible) Modifier.tactilePressScale(0.96f, interactionSource) else Modifier)
            .clip(shape)
            .background(footerBg)
            .border(borderWidth, borderColor, shape)
            .selectable(
                selected = seleccionada,
                enabled = opcion.disponible,
                role = Role.RadioButton,
                interactionSource = interactionSource,
                indication = null,
                onClick = opcion.onClick,
            ),
    ) {
        // Ilustración superior
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(if (compacto) 4.dp else 5.dp)
                .aspectRatio(if (compacto) 1.42f else 1.55f)
                .clip(RoundedCornerShape(if (compacto) 8.dp else 10.dp))
                .clearAndSetSemantics {},
        ) {
            when (opcion.tipo) {
                TipoDisenoPreview.PLUMON -> {
                    val ink = if (oscura) Color(0xFFF5F5F2) else Color(0xFF111111)
                    val verde = if (oscura) Color(0xFF42D682) else Color(0xFF128044)
                    val rojo = if (oscura) Color(0xFFFF595C) else Color(0xFFD92B2B)
                    val azul = if (oscura) Color(0xFF60A5FA) else Color(0xFF1B5FD9)
                    val trazoDp = if (compacto) 1.5.dp else 2.dp
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawRect(if (oscura) Color.Black else Color.White)
                        val stroke = Stroke(width = trazoDp.toPx())
                        drawRoundRect(ink, topLeft = Offset(size.width * .1f, size.height * .12f),
                            size = Size(size.width * .8f, size.height * .18f), cornerRadius = CornerRadius(6.dp.toPx()), style = stroke)
                        drawRoundRect(ink, topLeft = Offset(size.width * .11f, size.height * .73f),
                            size = Size(size.width * .78f, size.height * .18f), cornerRadius = CornerRadius(6.dp.toPx()), style = stroke)
                        drawOval(verde, topLeft = Offset(size.width * .21f, size.height * .34f),
                            size = Size(size.width * .45f, size.height * .32f), style = stroke)
                        drawOval(azul, topLeft = Offset(size.width * .15f, size.height * .77f),
                            size = Size(size.width * .1f, size.height * .1f), style = Stroke(width = (trazoDp - 0.3.dp).toPx()))
                        drawLine(rojo, Offset(size.width * .68f, size.height * .63f), Offset(size.width * .82f, size.height * .63f), strokeWidth = trazoDp.toPx())
                    }
                    Row(Modifier.align(Alignment.Center), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("8.42", color = verde, fontSize = if (compacto) 12.sp else 17.sp, fontWeight = FontWeight.Bold)
                        Text("9.15", color = rojo, fontSize = if (compacto) 7.sp else 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
                TipoDisenoPreview.HORIZONTE -> {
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
                        drawCircle(if (oscura) Color(0xFFFFC75F) else Color(0xFF9A4D00), radius = (if (compacto) 7.dp else 10.dp).toPx(), center = Offset(size.width * .74f, size.height * .62f), alpha = .78f)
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
                    Text(
                        "8.42",
                        modifier = Modifier.align(Alignment.Center).offset(y = if (compacto) (-9).dp else (-14).dp),
                        color = if (oscura) Color(0xFFFAF6EC) else Color(0xFF17142E),
                        fontSize = if (compacto) 13.5.sp else 20.sp,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                    )
                }
                TipoDisenoPreview.CLASICO -> {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(if (oscura) Color(0xFF141A29) else Color(0xFFDEE8F2)),
                    ) {
                        val padX = size.width * 0.13f
                        val padY = size.height * 0.15f
                        val cardW = size.width - padX * 2f
                        val cardH = size.height - padY * 2f
                        val r = (if (compacto) 10.dp else 14.dp).toPx()
                        drawRoundRect(
                            color = if (oscura) Color(0xFF212B40) else Color(0xFFF0F5FA),
                            topLeft = Offset(padX, padY),
                            size = Size(cardW, cardH),
                            cornerRadius = CornerRadius(r, r),
                        )
                        drawRoundRect(
                            color = if (oscura) Color(0xFF3D4F6B) else Color(0xFFB8CADB),
                            topLeft = Offset(padX, padY),
                            size = Size(cardW, cardH),
                            cornerRadius = CornerRadius(r, r),
                            style = Stroke(width = 1.1.dp.toPx()),
                        )
                        val waveColors = if (oscura) listOf(Color(0xFF3D4F6B), Color(0xFF9EB8D9), Color(0xFF5E85B8)) else listOf(Color(0xFFB8CADB), Color(0xFF2E4566), Color(0xFF4D7DB3))
                        waveColors.forEachIndexed { idx, col ->
                            val baseY = size.height * (0.38f + idx * 0.12f)
                            val leftX = padX + cardW * 0.17f
                            val rightX = padX + cardW * 0.83f
                            val span = rightX - leftX
                            val amp = if (compacto) 7.dp.toPx() else 10.dp.toPx()
                            val p = Path().apply {
                                moveTo(leftX, baseY)
                                cubicTo(
                                    leftX + span * 0.28f, baseY - amp,
                                    leftX + span * 0.48f, baseY + amp * 1.1f,
                                    leftX + span * 0.72f, baseY - amp * 0.4f,
                                )
                                quadraticTo(
                                    leftX + span * 0.88f, baseY - amp,
                                    rightX, baseY - 1.dp.toPx(),
                                )
                            }
                            drawPath(
                                path = p,
                                color = col,
                                style = Stroke(width = (if (compacto) 2.dp else 2.6.dp).toPx(), cap = StrokeCap.Round),
                            )
                        }
                    }
                }
                TipoDisenoPreview.RETRO -> {
                    val canvasBg = if (oscura) Color(0xFF050505) else Color(0xFFF6F0DD)
                    val dotColor = if (oscura) Color(0xFF282828) else Color(0xFFDDD5BC)
                    val ink = Color(0xFF1D2520)
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(canvasBg),
                    ) {
                        val step = (if (compacto) 8.5.dp else 11.dp).toPx()
                        var y = step / 2f
                        while (y < size.height) {
                            var x = step / 2f
                            while (x < size.width) {
                                drawCircle(color = dotColor, radius = 0.9.dp.toPx(), center = Offset(x, y))
                                x += step
                            }
                            y += step
                        }
                        val strokeW = (if (compacto) 1.5.dp else 2.dp).toPx()
                        val r = (if (compacto) 6.dp else 8.dp).toPx()

                        val lx = size.width * 0.14f
                        val ly = size.height * 0.22f
                        val lw = size.width * 0.48f
                        val lh = size.height * 0.60f
                        drawRoundRect(
                            color = if (oscura) Color(0xFF363636) else ink,
                            topLeft = Offset(lx + 1.8.dp.toPx(), ly + 2.dp.toPx()),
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
                        val barW = (if (compacto) 3.dp else 4.dp).toPx()
                        val barBaseY = ly + lh * 0.80f
                        listOf(0.24f to 0.25f, 0.42f to 0.48f, 0.60f to 0.34f).forEach { (fx, fh) ->
                            drawRoundRect(
                                color = ink,
                                topLeft = Offset(lx + lw * fx, barBaseY - lh * fh),
                                size = Size(barW, lh * fh),
                                cornerRadius = CornerRadius(1.2.dp.toPx(), 1.2.dp.toPx()),
                            )
                        }

                        val ox = size.width * 0.50f
                        val oy = size.height * 0.30f
                        val ow = size.width * 0.36f
                        val oh = size.height * 0.52f
                        drawRoundRect(
                            color = if (oscura) Color(0xFF363636) else ink,
                            topLeft = Offset(ox + 1.8.dp.toPx(), oy + 2.dp.toPx()),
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
                        val arm = (if (compacto) 4.dp else 5.5.dp).toPx()
                        drawLine(ink, Offset(cx - arm, cy), Offset(cx + arm, cy), strokeWidth = strokeW, cap = StrokeCap.Round)
                        drawLine(ink, Offset(cx, cy - arm), Offset(cx, cy + arm), strokeWidth = strokeW, cap = StrokeCap.Round)

                        val tx = size.width * 0.60f
                        val ty = size.height * 0.16f
                        val tw = size.width * 0.28f
                        val th = size.height * 0.20f
                        drawRoundRect(
                            color = Color(0xFFD9F369),
                            topLeft = Offset(tx, ty),
                            size = Size(tw, th),
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                        )
                        drawRoundRect(
                            color = ink,
                            topLeft = Offset(tx, ty),
                            size = Size(tw, th),
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                            style = Stroke(width = strokeW),
                        )
                    }
                }
                TipoDisenoPreview.DIARIO -> {
                    val papel = if (oscura) Color(0xFF181614) else Color(0xFFE7E3D8)
                    val tinta = if (oscura) Color(0xFFF7EFE2) else Color(0xFF171310)
                    val bermellon = if (oscura) Color(0xFFFF6B5B) else Color(0xFFD93829)
                    val ocre = if (oscura) Color(0xFFFFC247) else Color(0xFFD98E04)
                    val esmeralda = if (oscura) Color(0xFF45D49B) else Color(0xFF147D54)
                    val cobalto = if (oscura) Color(0xFF6EA8FF) else Color(0xFF1E56C5)
                    val esmBg = if (oscura) Color(0xFF173428) else Color(0xFFD6F4E7)
                    val cobBg = if (oscura) Color(0xFF1B2B44) else Color(0xFFDCE8FF)
                    Canvas(modifier = Modifier.fillMaxSize().background(papel)) {
                        val mx = size.width * 0.09f
                        // Regla superior de periódico (grueso sobre fino)
                        drawLine(tinta.copy(alpha = 0.7f), Offset(mx, size.height * 0.07f), Offset(size.width - mx, size.height * 0.07f), 1.5.dp.toPx())
                        // Bandera bermellón de cabecera (3.dp)
                        drawRoundRect(
                            bermellon,
                            topLeft = Offset(mx, size.height * 0.12f),
                            size = Size(size.width * 0.25f, size.height * 0.09f),
                            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
                        )
                        // Barra CMYK de registro + filete
                        val regY = size.height * 0.25f
                        val segW = (size.width - mx * 2f - 4.5.dp.toPx()) / 4f
                        val gap = 1.5.dp.toPx()
                        val cols = listOf(bermellon, ocre, esmeralda, cobalto)
                        cols.forEachIndexed { idx, col ->
                            drawRoundRect(
                                col,
                                topLeft = Offset(mx + idx * (segW + gap), regY),
                                size = Size(segW, 2.dp.toPx()),
                                cornerRadius = CornerRadius(1.dp.toPx(), 1.dp.toPx()),
                            )
                        }
                        drawLine(
                            tinta.copy(alpha = 0.45f),
                            Offset(mx, regY + 4.dp.toPx()),
                            Offset(size.width - mx, regY + 4.dp.toPx()),
                            strokeWidth = 0.8.dp.toPx(),
                        )
                        // Dos recortes con banda de color y sombra punteada
                        val cardY = size.height * 0.69f
                        val cardH = size.height * 0.21f
                        val cardW = (size.width - mx * 2f - 6.dp.toPx()) / 2f
                        val cr = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                        val sh = 2.dp.toPx()
                        drawRoundRect(tinta.copy(alpha = 0.22f), Offset(mx + sh, cardY + sh), Size(cardW, cardH), cr)
                        drawRoundRect(esmBg, Offset(mx, cardY), Size(cardW, cardH), cr)
                        drawRoundRect(esmeralda, Offset(mx, cardY), Size(cardW, 3.dp.toPx()), cr)
                        drawRoundRect(tinta.copy(alpha = 0.22f), Offset(mx + cardW + 6.dp.toPx() + sh, cardY + sh), Size(cardW, cardH), cr)
                        drawRoundRect(cobBg, Offset(mx + cardW + 6.dp.toPx(), cardY), Size(cardW, cardH), cr)
                        drawRoundRect(cobalto, Offset(mx + cardW + 6.dp.toPx(), cardY), Size(cardW, 3.dp.toPx()), cr)
                    }
                    Text(
                        "8.42",
                        modifier = Modifier.align(Alignment.Center),
                        color = tinta,
                        fontSize = if (compacto) 14.sp else 19.sp,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Black,
                    )
                }
                TipoDisenoPreview.TICKET -> {
                    val fondo = if (oscura) Color(0xFF110E19) else Color(0xFFD7EBE4)
                    val papel = if (oscura) Color(0xFF1B1826) else Color(0xFFFFFFFF)
                    val coral = if (oscura) Color(0xFFFF5C7A) else Color(0xFFE63956)
                    val indigo = if (oscura) Color(0xFF7B8FFF) else Color(0xFF2E44C8)
                    val linea = if (oscura) Color(0xFF3E3854) else Color(0xFF7D9C92)
                    val tinta = if (oscura) Color(0xFFF8F7FC) else Color(0xFF121A2B)
                    Canvas(modifier = Modifier.fillMaxSize().background(fondo)) {
                        val left = size.width * 0.14f
                        val right = size.width * 0.86f
                        val top = size.height * 0.09f
                        val bottom = size.height * 0.91f
                        val w = right - left
                        val dientes = 9
                        val paso = w / dientes
                        val dienteH = 3.dp.toPx()
                        val ruta = Path().apply {
                            moveTo(left, top + dienteH)
                            for (i in 0 until dientes) {
                                lineTo(left + (i + 0.5f) * paso, top)
                                lineTo(left + (i + 1) * paso, top + dienteH)
                            }
                            lineTo(right, bottom - dienteH)
                            for (i in dientes - 1 downTo 0) {
                                lineTo(left + (i + 0.5f) * paso, bottom)
                                lineTo(left + i * paso, bottom - dienteH)
                            }
                            close()
                        }
                        drawPath(ruta, papel)
                        drawRect(coral, topLeft = Offset(left + 4.dp.toPx(), top + dienteH + 2.dp.toPx()), size = Size(w - 8.dp.toPx(), 4.dp.toPx()))
                        drawPath(ruta, linea, style = Stroke(width = 1.dp.toPx()))
                        val tearY = size.height * 0.29f
                        var dx = left + 4.dp.toPx()
                        while (dx < right - 4.dp.toPx()) {
                            drawLine(indigo.copy(alpha = 0.6f), Offset(dx, tearY), Offset(dx + 2.5.dp.toPx(), tearY), strokeWidth = 1.dp.toPx())
                            dx += 4.5.dp.toPx()
                        }
                        val barTop = size.height * 0.69f
                        val barH = size.height * 0.12f
                        var bx = left + w * 0.16f
                        val pesos = floatArrayOf(1.2f, 2.2f, 1.0f, 1.8f, 1.0f, 2.4f, 1.1f, 1.6f, 2.0f, 1.0f)
                        for (pw in pesos) {
                            if (bx + pw.dp.toPx() > right - w * 0.14f) break
                            drawRect(tinta.copy(alpha = 0.80f), topLeft = Offset(bx, barTop), size = Size(pw.dp.toPx(), barH))
                            bx += (pw + 1.8f).dp.toPx()
                        }
                    }
                    Text(
                        "8.42",
                        modifier = Modifier.align(Alignment.Center).offset(y = (-1).dp),
                        color = tinta,
                        fontSize = if (compacto) 14.5.sp else 18.sp,
                        fontFamily = org.example.project.theme.FuenteTicket,
                        fontWeight = FontWeight.Bold,
                    )
                }
                TipoDisenoPreview.ARCADE -> {
                    val fondo = if (oscura) Color(0xFF050924) else Color(0xFFCFE6FF)
                    val pantalla = if (oscura) Color(0xFF03061A) else Color(0xFFE6F2FF)
                    val borde = if (oscura) Color(0xFF2B55FF) else Color(0xFF1A2B7A)
                    val rojo = if (oscura) Color(0xFFFF3B4E) else Color(0xFFDC2638)
                    val oro = if (oscura) Color(0xFFFFD93B) else Color(0xFFE59F00)
                    val cian = if (oscura) Color(0xFF00F0FF) else Color(0xFF0086B8)
                    val digitos = if (oscura) Color(0xFFFFFFFF) else Color(0xFF0E1642)
                    Canvas(modifier = Modifier.fillMaxSize().background(fondo)) {
                        // Marco CRT pixelado de doble riel (0dp, sin curvas suaves)
                        val padX = size.width * 0.11f
                        val padTop = size.height * 0.12f
                        val crtW = size.width - padX * 2
                        val crtH = size.height * 0.56f
                        drawRect(pantalla, topLeft = Offset(padX, padTop), size = Size(crtW, crtH))
                        drawRect(borde, topLeft = Offset(padX, padTop), size = Size(crtW, crtH), style = Stroke(width = 1.8.dp.toPx()))
                        val ins = 3.dp.toPx()
                        drawRect(borde.copy(alpha = 0.42f), topLeft = Offset(padX + ins, padTop + ins), size = Size(crtW - ins * 2, crtH - ins * 2), style = Stroke(width = 0.9.dp.toPx()))
                        // 3 pulsadores pixelados 8-bit en la base
                        val btnY = size.height * 0.77f
                        val bSize = 7.5.dp.toPx()
                        val lip = 1.8.dp.toPx()
                        listOf(size.width * 0.24f to rojo, size.width * 0.46f to oro, size.width * 0.68f to cian).forEach { (bx, col) ->
                            drawRect(Color.Black.copy(alpha = 0.6f), topLeft = Offset(bx, btnY + lip), size = Size(bSize, bSize))
                            drawRect(col, topLeft = Offset(bx, btnY), size = Size(bSize, bSize))
                            drawRect(Color.White.copy(alpha = 0.5f), topLeft = Offset(bx + 1.5.dp.toPx(), btnY + 1.5.dp.toPx()), size = Size(2.dp.toPx(), 2.dp.toPx()))
                        }
                    }
                    Text(
                        "8.42",
                        modifier = Modifier.align(Alignment.Center).offset(y = (-5).dp),
                        color = digitos,
                        fontSize = if (compacto) 12.5.sp else 16.sp,
                        fontFamily = org.example.project.theme.FuenteArcade,
                        fontWeight = FontWeight.Bold,
                    )
                }
                TipoDisenoPreview.PLANO -> {
                    val fondo = if (oscura) Color(0xFF0A214A) else Color(0xFFE6F0FC)
                    val linea = if (oscura) Color(0xFF4A8FF5) else Color(0xFF1A56C4)
                    val cian = if (oscura) Color(0xFF38E8FF) else Color(0xFF1246A6)
                    val ambar = if (oscura) Color(0xFFFFD84D) else Color(0xFFD97706)
                    val esmeralda = if (oscura) Color(0xFF3CE89E) else Color(0xFF059669)
                    val digitos = if (oscura) Color(0xFFF0F7FF) else Color(0xFF0B2252)
                    Canvas(modifier = Modifier.fillMaxSize().background(fondo)) {
                        val paso = (if (compacto) 9.dp else 12.dp).toPx()
                        var x = paso
                        while (x < size.width) {
                            drawLine(linea.copy(alpha = 0.22f), Offset(x, 0f), Offset(x, size.height), strokeWidth = 0.7.dp.toPx())
                            x += paso
                        }
                        var y = paso
                        while (y < size.height) {
                            drawLine(linea.copy(alpha = 0.22f), Offset(0f, y), Offset(size.width, y), strokeWidth = 0.7.dp.toPx())
                            y += paso
                        }
                        val mx = size.width * 0.13f
                        val my = size.height * 0.17f
                        val ov = 4.dp.toPx()
                        // Líneas de extensión arquitectónicas
                        drawLine(linea.copy(alpha = 0.75f), Offset(mx - ov, my), Offset(size.width - mx + ov, my), strokeWidth = 1.dp.toPx())
                        drawLine(linea.copy(alpha = 0.75f), Offset(mx - ov, size.height - my), Offset(size.width - mx + ov, size.height - my), strokeWidth = 1.dp.toPx())
                        drawLine(linea.copy(alpha = 0.75f), Offset(mx, my - ov), Offset(mx, size.height - my + ov), strokeWidth = 1.dp.toPx())
                        drawLine(linea.copy(alpha = 0.75f), Offset(size.width - mx, my - ov), Offset(size.width - mx, size.height - my + ov), strokeWidth = 1.dp.toPx())
                        // Escuadras CAD
                        val esc = 5.dp.toPx()
                        drawLine(cian, Offset(mx, my), Offset(mx + esc, my), strokeWidth = 1.8.dp.toPx())
                        drawLine(cian, Offset(mx, my), Offset(mx, my + esc), strokeWidth = 1.8.dp.toPx())
                        drawLine(ambar, Offset(size.width - mx, my), Offset(size.width - mx - esc, my), strokeWidth = 1.8.dp.toPx())
                        drawLine(ambar, Offset(size.width - mx, my), Offset(size.width - mx, my + esc), strokeWidth = 1.8.dp.toPx())
                        drawLine(esmeralda, Offset(mx, size.height - my), Offset(mx + esc, size.height - my), strokeWidth = 1.8.dp.toPx())
                        drawLine(esmeralda, Offset(mx, size.height - my), Offset(mx, size.height - my - esc), strokeWidth = 1.8.dp.toPx())
                        val cotaY = size.height * 0.76f
                        drawLine(cian.copy(alpha = 0.85f), Offset(size.width * 0.22f, cotaY), Offset(size.width * 0.78f, cotaY), strokeWidth = 1.dp.toPx())
                    }
                    Text(
                        "8.42",
                        modifier = Modifier.align(Alignment.Center).offset(y = (-3).dp),
                        color = digitos,
                        fontSize = if (compacto) 13.5.sp else 17.sp,
                        fontFamily = org.example.project.theme.FuentePlano,
                        fontWeight = FontWeight.Bold,
                    )
                }
                TipoDisenoPreview.TERMINAL -> {
                    val fondo = if (oscura) Color(0xFF282C34) else Color(0xFFFAFAFA)
                    val barra = if (oscura) Color(0xFF21252B) else Color(0xFFEAEAEB)
                    val linea = if (oscura) Color(0xFF3A3F4B) else Color(0xFFCFD2D9)
                    val azul = if (oscura) Color(0xFF61AFEF) else Color(0xFF4078F2)
                    val purpura = if (oscura) Color(0xFFC678DD) else Color(0xFFA626A4)
                    val oro = if (oscura) Color(0xFFE5C07B) else Color(0xFFC18401)
                    val digitos = if (oscura) Color(0xFFDCDFE4) else Color(0xFF24272E)
                    Canvas(modifier = Modifier.fillMaxSize().background(fondo)) {
                        val tabH = size.height * 0.22f
                        drawRect(barra, topLeft = Offset.Zero, size = Size(size.width, tabH))
                        drawRect(fondo, topLeft = Offset.Zero, size = Size(size.width * 0.44f, tabH))
                        drawRect(azul, topLeft = Offset.Zero, size = Size(size.width * 0.44f, 2.dp.toPx()))
                        drawLine(linea, Offset(0f, tabH), Offset(size.width, tabH), strokeWidth = 1.dp.toPx())
                        drawLine(purpura, Offset(size.width * 0.16f, size.height * 0.74f), Offset(size.width * 0.44f, size.height * 0.74f), strokeWidth = 2.dp.toPx())
                        drawLine(oro, Offset(size.width * 0.48f, size.height * 0.74f), Offset(size.width * 0.74f, size.height * 0.74f), strokeWidth = 2.dp.toPx())
                        drawLine(azul, Offset(size.width * 0.16f, size.height * 0.85f), Offset(size.width * 0.58f, size.height * 0.85f), strokeWidth = 2.dp.toPx())
                    }
                    Text(
                        "8.42",
                        modifier = Modifier.align(Alignment.Center).offset(y = (-2).dp),
                        color = digitos,
                        fontSize = if (compacto) 12.5.sp else 16.sp,
                        fontFamily = LocalMonoFont.current,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }

        // Pie de tarjeta con título + check/radio
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .alpha(if (opcion.disponible) 1f else 0.58f)
                .padding(horizontal = if (compacto) 7.dp else 10.dp, vertical = if (compacto) 7.dp else 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = opcion.titulo,
                color = tema.texto,
                fontSize = if (compacto) 11.5.sp else 14.sp,
                fontWeight = if (seleccionada || retro) FontWeight.ExtraBold else FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(4.dp))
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
            val indicadorSize = if (compacto) 16.dp else 20.dp
            Box(
                modifier = Modifier
                    .size(indicadorSize)
                    .clip(if (tema.esTerminal) RoundedCornerShape(0.dp) else CircleShape)
                    .background(checkFill)
                    .then(
                        if (!seleccionada) {
                            Modifier.border(
                                if (compacto) 1.3.dp else 1.6.dp,
                                if (tema.esTerminal) tema.linea else tema.bordeBrutal.copy(alpha = if (opcion.disponible) 0.8f else 0.4f),
                                if (tema.esTerminal) RoundedCornerShape(0.dp) else CircleShape,
                            )
                        } else Modifier,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (seleccionada) {
                    Icon(AppIcons.Check, null, tint = checkTint, modifier = Modifier.size(if (compacto) 10.dp else 12.dp))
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
    if (tema.esPlano) {
        val opciones = listOf(TemaRetro.CLARO, TemaRetro.OSCURO, TemaRetro.SISTEMA)
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                titulo.uppercase(),
                color = tema.texto,
                fontFamily = FuentePlano,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                letterSpacing = 0.7.sp,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .placaChaflanPlano(
                        fondo = tema.planoSuperficieProfunda,
                        borde = tema.planoBorde,
                        chaflan = 7.dp,
                        grosorBorde = 1.4.dp,
                    )
                    .padding(3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                opciones.forEach { opcion ->
                    val activo = actual == opcion
                    val nombre = when (opcion) {
                        TemaRetro.CLARO -> nombreTema(TemaApp.CLARO)
                        TemaRetro.OSCURO -> nombreTema(TemaApp.OSCURO)
                        TemaRetro.SISTEMA -> textoApp(R.string.base_idioma_sistema, "Sistema")
                    }
                    Box(
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .then(
                                if (activo) {
                                    Modifier.placaChaflanPlano(
                                        fondo = tema.planoHeroFondo,
                                        borde = tema.planoCian,
                                        chaflan = 5.dp,
                                        grosorBorde = 1.2.dp,
                                    )
                                } else Modifier,
                            )
                            .selectable(selected = activo, role = Role.RadioButton) { onSelect(opcion) }
                            .padding(horizontal = 4.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = nombre.uppercase(),
                            color = if (activo) Color.White else tema.textoSecundario,
                            fontFamily = FuentePlano,
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontSize = 13.sp,
                            letterSpacing = 0.4.sp,
                        )
                    }
                }
            }
        }
        return
    }
    if (tema.esTicket) {
        val opciones = listOf(TemaRetro.CLARO, TemaRetro.OSCURO, TemaRetro.SISTEMA)
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                titulo.uppercase(),
                color = tema.texto,
                fontFamily = FuenteTicket,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                letterSpacing = 0.6.sp,
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .drawBehind {
                        val path = crearPathTiraRifaHorizontal(
                            size = size,
                            teethPerSide = 6,
                            toothDepthPx = 3.dp.toPx(),
                            segmentos = opciones.size,
                            notchRadiusPx = 3.5.dp.toPx(),
                        )
                        drawPath(path, color = tema.ticketTalon)
                        val slotW = size.width / opciones.size
                        clipPath(path) {
                            opciones.forEachIndexed { idx, opcion ->
                                if (actual == opcion) {
                                    drawRect(
                                        color = tema.ticketIndigoFondo,
                                        topLeft = Offset(slotW * idx, 0f),
                                        size = Size(slotW, size.height),
                                    )
                                }
                            }
                        }
                        drawPath(path, color = tema.ticketBorde, style = Stroke(width = 1.25.dp.toPx()))
                    },
            ) {
                Row(
                    Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    opciones.forEach { opcion ->
                        val activo = actual == opcion
                        val nombre = when (opcion) {
                            TemaRetro.CLARO -> nombreTema(TemaApp.CLARO)
                            TemaRetro.OSCURO -> nombreTema(TemaApp.OSCURO)
                            TemaRetro.SISTEMA -> textoApp(R.string.base_idioma_sistema, "Sistema")
                        }
                        Box(
                            Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .selectable(selected = activo, role = Role.RadioButton) { onSelect(opcion) }
                                .padding(horizontal = 4.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = nombre.uppercase(),
                                color = if (activo) tema.ticketTextoContraste(tema.ticketIndigoFondo) else tema.textoSecundario,
                                fontFamily = FuenteTicket,
                                textAlign = TextAlign.Center,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                fontSize = 13.sp,
                                letterSpacing = 0.4.sp,
                            )
                        }
                    }
                }
            }
        }
        return
    }
    if (tema.esTerminal) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(titulo, color = tema.texto, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .background(tema.superficie)
                    .border(1.dp, tema.linea),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                listOf(TemaRetro.CLARO, TemaRetro.OSCURO, TemaRetro.SISTEMA).forEachIndexed { idx, opcion ->
                    if (idx > 0) {
                        Box(Modifier.width(1.dp).fillMaxHeight().background(tema.terminalDivisorSuave))
                    }
                    val activo = actual == opcion
                    val nombre = when (opcion) {
                        TemaRetro.CLARO -> nombreTema(TemaApp.CLARO)
                        TemaRetro.OSCURO -> nombreTema(TemaApp.OSCURO)
                        TemaRetro.SISTEMA -> textoApp(R.string.base_idioma_sistema, "Sistema")
                    }
                    val tinta = if (activo) tema.acento else tema.textoSecundario
                    Box(
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(if (activo) tema.fondo else tema.superficie)
                            .drawBehind {
                                if (activo) {
                                    drawRect(color = tema.acento, size = Size(size.width, 2.dp.toPx()))
                                }
                            }
                            .selectable(selected = activo, role = Role.RadioButton) { onSelect(opcion) }
                            .padding(horizontal = 4.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = nombre,
                            color = tinta,
                            textAlign = TextAlign.Center,
                            fontWeight = if (activo) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontSize = 12.sp,
                        )
                    }
                }
            }
        }
        return
    }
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
        tema.esTerminal -> TerminalPaneHeader(titulo, acento = tono)
        tema.esDiario -> DiarioEncabezadoSeccion(
            titulo = titulo,
            colorAcento = tono,
            colorTextoTab = if (tono == tema.diarioOcre) tema.diarioTextoSobreOcre else tema.diarioTextoSobreTinta,
        )
        tema.esTicket -> TicketSeparadorCorte(
            titulo = titulo,
            colorAcento = tono,
        )
        tema.esArcade -> ArcadeEncabezadoPellet(
            titulo = titulo,
            colorAcento = tono,
            colorTexto = tema.arcadeTextoContraste(tono),
        )
        tema.esPlano -> CotaSeccionPlano(
            titulo = titulo,
            colorAcento = tono,
        )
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
    } else if (tema.esTerminal) {
        HorizontalDivider(color = tema.terminalDivisorSuave)
    } else if (tema.esDiario) {
        HorizontalDivider(color = tema.diarioReglaSuave, modifier = Modifier.padding(horizontal = 16.dp))
    } else if (tema.esTicket) {
        TicketDivisorPunteado(modifier = Modifier.padding(horizontal = 16.dp))
    } else if (tema.esArcade) {
        ArcadeDivisorPellets(modifier = Modifier.padding(horizontal = 16.dp))
    } else if (tema.esPlano) {
        PlanoDivisorTecnico(modifier = Modifier.padding(horizontal = 16.dp))
    } else {
        HorizontalDivider(
            color = tema.linea.copy(alpha = if (tema.esHorizonte) .32f else .6f),
            modifier = Modifier.padding(horizontal = 16.dp),
        )
    }
}

@Composable
private fun adaptiveSliderColors(tema: TemaVisual, retro: Boolean) = SliderDefaults.colors(
    thumbColor = when {
        retro -> tema.retroLima
        tema.esTicket -> tema.ticketCoral
        tema.esArcade -> tema.arcadeAmarillo
        tema.esPlano -> tema.planoCian
        else -> tema.acento
    },
    activeTrackColor = when {
        retro -> tema.retroLima
        tema.esTicket -> tema.ticketCoral
        tema.esArcade -> tema.arcadeAmarillo
        tema.esPlano -> tema.planoCian
        else -> tema.acento
    },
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
            onVibracion = {}, onSincronizarNube = {}, onRestablecer = {},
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
            onVibracion = {}, onSincronizarNube = {}, onRestablecer = {},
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
            onVibracion = {}, onSincronizarNube = {}, onRestablecer = {},
        )
    }
}
