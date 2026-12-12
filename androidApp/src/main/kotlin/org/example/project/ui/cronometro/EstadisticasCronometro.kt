package org.example.project.ui.cronometro

import org.example.project.R
import org.example.project.platform.textoApp

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import org.example.project.theme.FuenteRedondeada
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import org.example.project.domain.avg
import org.example.project.domain.formatoPromedio
import org.example.project.domain.tiempoCompactoCronometro
import org.example.project.domain.mediaTotal
import org.example.project.domain.mejorTiempo
import org.example.project.domain.mo3
import org.example.project.domain.peorTiempo
import org.example.project.model.Tiempo
import org.example.project.theme.BloqueTema
import org.example.project.theme.LocalModoRetro
import org.example.project.theme.LocalMonoFont
import org.example.project.theme.LocalTemaApp
import org.example.project.theme.TemaApp
import org.example.project.theme.TemaVisual
import org.example.project.ui.components.BloqueEstadisticoCard
import org.example.project.ui.components.BrutalBox
import org.example.project.ui.components.BrutalCard
import org.example.project.ui.components.MotionSpecs
import org.example.project.ui.components.PreviewSampleData
import org.example.project.ui.components.TimeCuberTheme
import org.example.project.ui.components.tactilePressScale
import org.example.project.ui.icons.IconoPuzzle

@Composable
fun EstadisticasCronometro(
    tiempos: List<Tiempo>,
    mostrarPromedios: Boolean,
    onTogglePromedios: () -> Unit,
    modifier: Modifier = Modifier,
    mostrarRecientes: Boolean = true,
) {
    if (LocalModoRetro.current) {
        EstadisticasCronometroRetro(tiempos, mostrarPromedios, onTogglePromedios, mostrarRecientes, modifier)
    } else {
        EstadisticasCronometroNormal(tiempos, mostrarPromedios, onTogglePromedios, mostrarRecientes, modifier)
    }
}

/**
 * Burbuja superior con los últimos 5 tiempos cuando el usuario oculta el scramble.
 * - Modo Retro: agrupados dentro de una BrutalCard compacta.
 * - Modo Normal: agrupados dentro de la misma burbuja BloqueEstadisticoCard que las stats inferiores.
 */
/**
 * Determina como máximo un único ID para el mejor tiempo y un único ID para el peor tiempo
 * dentro de los últimos 5 tiempos mostrados:
 * - Si hay uno o más DNF, el peor es únicamente el último DNF (más reciente).
 * - Si no hay DNF y hay más de 1 tiempo, el peor es el mayor tiempo válido (en empate, el más reciente).
 * - El mejor es el menor tiempo válido distinto del peor (en empate, el más reciente).
 */
internal fun identificarMejorYPeorRecientes(ultimos: List<Tiempo>): Pair<Set<String>, Set<String>> {
    val validos = ultimos.mapNotNull { it.segundosValidos }
    val mejor = validos.minOrNull()
    val peor = validos.maxOrNull()
    val hayDnf = validos.size != ultimos.size
    val mejores = mutableSetOf<String>()
    val peores = mutableSetOf<String>()
    for (tiempo in ultimos) {
        val segundos = tiempo.segundosValidos
        when {
            segundos == null -> peores.add(tiempo.id)
            segundos == mejor -> mejores.add(tiempo.id)
            !hayDnf && segundos == peor -> peores.add(tiempo.id)
        }
    }
    return mejores to peores
}

@Composable
fun UltimosTiemposBurbujaSuperior(
    tiempos: List<Tiempo>,
    categoria: String,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    val retro = LocalModoRetro.current
    val ultimos = remember(tiempos) { tiempos.takeLast(5) }
    val (mejores, peores) = remember(ultimos) { identificarMejorYPeorRecientes(ultimos) }

    if (retro) {
        if (ultimos.isEmpty()) {
            BrutalCard(radius = 18.dp, modifier = modifier) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    IconoPuzzle(categoria = categoria, size = 20.dp, tint = tema.textoSecundario)
                    Text(
                        text = textoApp(R.string.practica_ultimos_5_1_s_11856, "Últimos 5 · %1\$s", categoria).uppercase(),
                        fontFamily = LocalMonoFont.current,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp,
                        color = tema.textoSecundario,
                    )
                }
            }
        } else {
            FilaRecientesRetro(
                ultimos = ultimos,
                mejores = mejores,
                peores = peores,
                modifier = modifier,
            )
        }
    } else if (ultimos.isNotEmpty()) {
        BurbujaRecientesClasico(ultimos, mejores, peores, modifier)
    }
}

@Composable
internal fun recientesDesplazables(): Boolean = LocalConfiguration.current.fontScale >= 1.3f

@Composable
internal fun cronometroEnDosColumnas(): Boolean =
    recientesDesplazables() || LocalConfiguration.current.screenWidthDp < 320

@Composable
internal fun escalaMetricasCronometro(): Float {
    // Android usa una curva de escala no lineal para fuentes grandes. Da más espacio
    // visual a las cifras del resumen sin cambiar el tamaño elegido para el cronómetro.
    val escalaSistema = LocalConfiguration.current.fontScale
    return (1f + (escalaSistema - 1.3f) * .50f).coerceIn(1f, 1.4f)
}

@Composable
private fun BurbujaRecientesClasico(
    ultimos: List<Tiempo>,
    mejores: Set<String>,
    peores: Set<String>,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    val desplazable = recientesDesplazables()
    val tamanoTexto = 19f * 0.85f
    val altoSeparador = with(LocalDensity.current) { (tamanoTexto * 1.12f).sp.toDp() }
    BloqueEstadisticoCard(
        estilo = tema.estilo(BloqueTema.RESUMEN),
        radius = 20.dp,
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp).then(
                if (desplazable) Modifier.horizontalScroll(rememberScrollState()) else Modifier,
            ),
            horizontalArrangement = Arrangement.spacedBy(3.5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ultimos.asReversed().forEachIndexed { indice, tiempo ->
                if (indice > 0) {
                    Box(Modifier.width(1.dp).height(altoSeparador).background(tema.texto.copy(alpha = .18f)))
                }

                val color by animateColorAsState(
                    targetValue = when (tiempo.id) {
                        in peores -> tema.colorPeligro
                        in mejores -> tema.colorMejor
                        else -> tema.texto
                    },
                    animationSpec = MotionSpecs.colorTween(),
                )
                TextoAjustado(
                    text = tiempoCompactoCronometro(tiempo.texto(largo = false)),
                    color = color,
                    fontSize = tamanoTexto,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FuenteRedondeada,
                    modifier = if (desplazable) Modifier.width(94.dp) else Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun FilaRecientesRetro(
    ultimos: List<Tiempo>,
    mejores: Set<String>,
    peores: Set<String>,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    val desplazable = recientesDesplazables()
    Row(
        modifier = modifier.fillMaxWidth().then(
            if (desplazable) Modifier.horizontalScroll(rememberScrollState()) else Modifier,
        ),
        horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        ultimos.asReversed().forEach { tiempo ->
            val isPeor = tiempo.id in peores
            val isMejor = tiempo.id in mejores
            val bg by animateColorAsState(
                targetValue = when {
                    isPeor -> tema.retroCoral
                    isMejor -> tema.retroAmarillo
                    else -> tema.superficie
                },
                animationSpec = MotionSpecs.colorTween(),
            )
            val fg by animateColorAsState(
                targetValue = when {
                    isPeor || isMejor -> tema.retroTintaOscura
                    else -> tema.texto
                },
                animationSpec = MotionSpecs.colorTween(),
            )
            Box(
                modifier = (if (desplazable) Modifier.width(94.dp) else Modifier.weight(1f))
                    .clip(RoundedCornerShape(11.dp))
                    .background(bg)
                    .border(1.6.dp, tema.bordeBrutal, RoundedCornerShape(11.dp))
                    .padding(vertical = 7.dp, horizontal = 3.dp),
                contentAlignment = Alignment.Center,
            ) {
                TextoAjustado(
                    text = tiempoCompactoCronometro(tiempo.texto(largo = false)),
                    color = fg,
                    fontSize = 15.5f,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = LocalMonoFont.current,
                )
            }
        }
    }
}

@Composable
private fun EstadisticasCronometroRetro(
    tiempos: List<Tiempo>,
    mostrarPromedios: Boolean,
    onTogglePromedios: () -> Unit,
    mostrarRecientes: Boolean,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    val ultimos = remember(tiempos) { tiempos.takeLast(5) }
    val (mejores, peores) = remember(ultimos) { identificarMejorYPeorRecientes(ultimos) }

    val base = remember(tiempos) {
        listOf(
            textoApp(R.string.practica_solves_a3b22, "Solves") to "${tiempos.size}",
            textoApp(R.string.practica_media_3b563, "Media") to formatoPromedio(mediaTotal(tiempos)),
            textoApp(R.string.practica_mejor_d802d, "Mejor") to (mejorTiempo(tiempos)?.texto(largo = false) ?: "—"),
            textoApp(R.string.practica_peor_ea991, "Peor") to (peorTiempo(tiempos)?.texto(largo = false) ?: "—"),
        )
    }
    val extra = remember(tiempos) {
        listOf(
            "Mo3" to formatoPromedio(mo3(tiempos)),
            "Ao5" to formatoPromedio(avg(tiempos, 5)),
            "Ao12" to formatoPromedio(avg(tiempos, 12)),
            "Ao50" to formatoPromedio(avg(tiempos, 50)),
        )
    }

    val estadoResumen = if (mostrarPromedios) textoApp(R.string.timer_a11y_expanded, "Expandido") else textoApp(R.string.timer_a11y_collapsed, "Contraído")
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (mostrarRecientes && ultimos.isNotEmpty()) {
            FilaRecientesRetro(
                ultimos = ultimos,
                mejores = mejores,
                peores = peores,
            )
        }

        BrutalCard(
            modifier = Modifier.semantics { stateDescription = estadoResumen },
            radius = 22.dp,
            containerColor = tema.retroMenta,
            shadowX = 2.dp,
            shadowY = 4.dp,
            onClick = onTogglePromedios,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(MotionSpecs.smoothSpring())
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                FilaMetricasRetroMenta(base, tema.retroTintaOscura)
                AnimatedVisibility(
                    visible = mostrarPromedios,
                    enter = fadeIn(tween(200)) + expandVertically(MotionSpecs.smoothSpring()),
                    exit = fadeOut(tween(150)) + shrinkVertically(MotionSpecs.smoothSpring()),
                ) {
                    FilaMetricasRetroMenta(extra, tema.retroTintaOscura)
                }
            }
        }
    }
}

@Composable
private fun FilaMetricasRetroMenta(
    metricas: List<Pair<String, String>>,
    inkColor: Color,
) {
    val escala = escalaMetricasCronometro()
    val porFila = if (cronometroEnDosColumnas()) 2 else 4
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        metricas.chunked(porFila).forEach { fila ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                fila.forEach { (titulo, valor) ->
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Text(
                            text = titulo,
                            color = inkColor,
                            fontSize = (12.5f * escala).sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                        )
                        TextoAjustado(
                            text = tiempoCompactoCronometro(valor),
                            color = inkColor,
                            fontSize = 18f * escala,
                            fontWeight = FontWeight.Black,
                            fontFamily = LocalMonoFont.current,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EstadisticasCronometroNormal(
    tiempos: List<Tiempo>,
    mostrarPromedios: Boolean,
    onTogglePromedios: () -> Unit,
    mostrarRecientes: Boolean,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    val estiloResumen = tema.estilo(BloqueTema.RESUMEN)

    val ultimos = remember(tiempos) { tiempos.takeLast(5) }
    val (mejores, peores) = remember(ultimos) { identificarMejorYPeorRecientes(ultimos) }

    val metricasBase = remember(tiempos) {
        listOf(
            textoApp(R.string.practica_solves_a3b22, "Solves") to "${tiempos.size}",
            textoApp(R.string.practica_media_3b563, "Media") to formatoPromedio(mediaTotal(tiempos)),
            textoApp(R.string.practica_mejor_d802d, "Mejor") to (mejorTiempo(tiempos)?.texto(largo = false) ?: "—"),
            textoApp(R.string.practica_peor_ea991, "Peor") to (peorTiempo(tiempos)?.texto(largo = false) ?: "—"),
        )
    }
    val metricasExtra = remember(tiempos) {
        listOf(
            "Mo3" to formatoPromedio(mo3(tiempos)),
            "Ao5" to formatoPromedio(avg(tiempos, 5)),
            "Ao12" to formatoPromedio(avg(tiempos, 12)),
            "Ao50" to formatoPromedio(avg(tiempos, 50)),
        )
    }

    val estadoResumen = if (mostrarPromedios) textoApp(R.string.timer_a11y_expanded, "Expandido") else textoApp(R.string.timer_a11y_collapsed, "Contraído")
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.4.dp),
    ) {
        if (mostrarRecientes && ultimos.isNotEmpty()) {
            BurbujaRecientesClasico(ultimos, mejores, peores)
        }

        val normalCardSource = remember { MutableInteractionSource() }
        BloqueEstadisticoCard(
            estilo = estiloResumen,
            radius = 20.dp,
            modifier = Modifier
                .semantics { stateDescription = estadoResumen }
                .tactilePressScale(0.98f, normalCardSource)
                .clickable(
                    interactionSource = normalCardSource,
                    indication = null,
                    onClick = onTogglePromedios,
                ),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(MotionSpecs.smoothSpring())
                    .padding(horizontal = 12.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                FilaMetricasNormal(metricasBase)
                AnimatedVisibility(
                    visible = mostrarPromedios,
                    enter = fadeIn(tween(200)) + expandVertically(MotionSpecs.smoothSpring()),
                    exit = fadeOut(tween(150)) + shrinkVertically(MotionSpecs.smoothSpring()),
                ) {
                    FilaMetricasNormal(metricasExtra)
                }
            }
        }
    }
}

@Composable
private fun FilaMetricasNormal(metricas: List<Pair<String, String>>) {
    val tema = LocalTemaApp.current
    val escala = escalaMetricasCronometro()
    val porFila = if (cronometroEnDosColumnas()) 2 else 4
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        metricas.chunked(porFila).forEach { fila ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                fila.forEach { (titulo, valor) ->
                    val valorColor = when {
                        titulo == textoApp(R.string.practica_mejor_d802d, "Mejor") -> tema.colorMejor
                        titulo == textoApp(R.string.practica_peor_ea991, "Peor") -> tema.colorPeligro
                        titulo.startsWith("Ao") -> tema.acento
                        else -> tema.texto
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        TextoAjustado(titulo, tema.textoSecundario, 13.8f * escala, FontWeight.SemiBold)
                        TextoAjustado(tiempoCompactoCronometro(valor), valorColor, 19f * escala, FontWeight.Bold, fontFamily = FuenteRedondeada)
                    }
                }
            }
        }
    }
}

/** Mantiene cada valor completo dentro de su columna incluso con fuentes ampliadas. */
@Composable
internal fun TextoAjustado(
    text: String,
    color: Color,
    fontSize: Float,
    fontWeight: FontWeight,
    modifier: Modifier = Modifier,
    fontFamily: FontFamily = FontFamily.Default,
    lineHeight: TextUnit = TextUnit.Unspecified,
    ocupaAncho: Boolean = true,
) {
    BasicText(
        text = text,
        modifier = if (ocupaAncho) modifier.fillMaxWidth() else modifier,
        style = TextStyle(
            color = color,
            fontSize = fontSize.sp,
            lineHeight = lineHeight,
            fontFamily = fontFamily,
            fontWeight = fontWeight,
            fontFeatureSettings = "tnum",
            textAlign = TextAlign.Center,
        ),
        maxLines = 1,
        softWrap = false,
        autoSize = TextAutoSize.StepBased(
            minFontSize = 1.sp,
            maxFontSize = fontSize.sp,
            stepSize = .5.sp,
        ),
    )
}

@Preview(showBackground = true)
@Composable
private fun EstadisticasCronometroRetroPreview() {
    TimeCuberTheme(TemaVisual.RetroClaro) {
        Box(modifier = Modifier.background(TemaVisual.RetroClaro.fondo).padding(16.dp)) {
            EstadisticasCronometro(PreviewSampleData.tiemposDemo, true, {})
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun EstadisticasCronometroNormalPreview() {
    TimeCuberTheme(TemaApp.AZUL_NOCHE) {
        Box(modifier = Modifier.background(TemaApp.AZUL_NOCHE.fondo).padding(16.dp)) {
            EstadisticasCronometro(PreviewSampleData.tiemposDemo, true, {})
        }
    }
}
