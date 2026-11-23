package org.example.project.ui.cronometro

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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.domain.avg
import org.example.project.domain.formatoPromedio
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
internal fun identificarMejorYPeorRecientes(ultimos: List<Tiempo>): Pair<String?, String?> {
    if (ultimos.isEmpty()) return null to null

    val ultimoDnf = ultimos.lastOrNull { it.segundosValidos == null }
    val peorId: String? = when {
        ultimoDnf != null -> ultimoDnf.id
        ultimos.size > 1 -> {
            var maxVal = Double.NEGATIVE_INFINITY
            var maxId: String? = null
            for (t in ultimos) {
                val seg = t.segundosValidos ?: continue
                if (seg >= maxVal) {
                    maxVal = seg
                    maxId = t.id
                }
            }
            maxId
        }
        else -> null
    }

    val mejorId: String? = if (ultimos.size > 1) {
        var minVal = Double.POSITIVE_INFINITY
        var minId: String? = null
        for (t in ultimos) {
            if (t.id == peorId) continue
            val seg = t.segundosValidos ?: continue
            if (seg <= minVal) {
                minVal = seg
                minId = t.id
            }
        }
        minId
    } else null

    return mejorId to peorId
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
    val (mejorId, peorId) = remember(ultimos) { identificarMejorYPeorRecientes(ultimos) }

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
                        text = "  ÚLTIMOS 5 · ${categoria.uppercase()}",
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
                mejorId = mejorId,
                peorId = peorId,
                modifier = modifier,
            )
        }
    } else {
        BloqueEstadisticoCard(
            estilo = tema.estilo(BloqueTema.RESUMEN),
            radius = 20.dp,
            modifier = modifier,
        ) {
            if (ultimos.isEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 13.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    IconoPuzzle(categoria = categoria, size = 20.dp, tint = tema.textoSecundario)
                    Text(
                        text = "  Últimos 5 tiempos · $categoria",
                        color = tema.textoSecundario,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 13.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ultimos.asReversed().forEach { tiempo ->
                        val color by animateColorAsState(
                            targetValue = when (tiempo.id) {
                                peorId -> tema.colorPeligro
                                mejorId -> tema.colorMejor
                                else -> tema.texto
                            },
                            animationSpec = MotionSpecs.colorTween(),
                        )
                        Text(
                            text = tiempo.texto(largo = false),
                            style = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Bold, fontFeatureSettings = "tnum"),
                            color = color,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FilaRecientesRetro(
    ultimos: List<Tiempo>,
    mejorId: String?,
    peorId: String?,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        ultimos.asReversed().forEach { tiempo ->
            val isPeor = tiempo.id == peorId
            val isMejor = tiempo.id == mejorId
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
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(11.dp))
                    .background(bg)
                    .border(1.6.dp, tema.bordeBrutal, RoundedCornerShape(11.dp))
                    .padding(vertical = 8.dp, horizontal = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = tiempo.texto(largo = false),
                    style = TextStyle(
                        fontFamily = LocalMonoFont.current,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = fg,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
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
    val (mejorId, peorId) = remember(ultimos) { identificarMejorYPeorRecientes(ultimos) }

    val base = remember(tiempos) {
        listOf(
            "Solves" to "${tiempos.size}",
            "Media" to formatoPromedio(mediaTotal(tiempos)),
            "Mejor" to (mejorTiempo(tiempos)?.texto(largo = false) ?: "—"),
            "Peor" to (peorTiempo(tiempos)?.texto(largo = false) ?: "—"),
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

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (mostrarRecientes && ultimos.isNotEmpty()) {
            FilaRecientesRetro(
                ultimos = ultimos,
                mejorId = mejorId,
                peorId = peorId,
            )
        }

        BrutalCard(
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
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        metricas.forEach { (titulo, valor) ->
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = titulo,
                    color = inkColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                )
                Text(
                    text = valor,
                    style = TextStyle(
                        fontFamily = LocalMonoFont.current,
                        fontSize = 16.5.sp,
                        fontWeight = FontWeight.Black,
                        fontFeatureSettings = "tnum",
                    ),
                    color = inkColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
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
    val (mejorId, peorId) = remember(ultimos) { identificarMejorYPeorRecientes(ultimos) }

    val metricasBase = remember(tiempos) {
        listOf(
            "Solves" to "${tiempos.size}",
            "Media" to formatoPromedio(mediaTotal(tiempos)),
            "Mejor" to (mejorTiempo(tiempos)?.texto(largo = false) ?: "—"),
            "Peor" to (peorTiempo(tiempos)?.texto(largo = false) ?: "—"),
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

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (mostrarRecientes && ultimos.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                ultimos.asReversed().forEach { tiempo ->
                    val color by animateColorAsState(
                        targetValue = when (tiempo.id) {
                            peorId -> tema.colorPeligro
                            mejorId -> tema.colorMejor
                            else -> tema.texto
                        },
                        animationSpec = MotionSpecs.colorTween(),
                    )
                    Text(
                        text = tiempo.texto(largo = false),
                        style = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Bold, fontFeatureSettings = "tnum"),
                        color = color,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        val normalCardSource = remember { MutableInteractionSource() }
        BloqueEstadisticoCard(
            estilo = estiloResumen,
            radius = 20.dp,
            modifier = Modifier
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
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        metricas.forEach { (titulo, valor) ->
            val valorColor = when {
                titulo == "Mejor" -> tema.colorMejor
                titulo == "Peor" -> tema.colorPeligro
                titulo.startsWith("Ao") -> tema.acento
                else -> tema.texto
            }
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(titulo, color = tema.textoSecundario, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                Text(
                    text = valor,
                    style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold, fontFeatureSettings = "tnum"),
                    color = valorColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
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
