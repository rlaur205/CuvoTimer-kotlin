package org.example.project.ui.cronometro

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import org.example.project.theme.LocalTemaApp
import org.example.project.theme.TemaApp
import org.example.project.ui.components.BrutalBox
import org.example.project.ui.components.BrutalCard
import org.example.project.ui.components.PreviewSampleData
import org.example.project.ui.components.TimeCuberTheme

@Composable
fun EstadisticasCronometro(
    tiempos: List<Tiempo>,
    mostrarPromedios: Boolean,
    onTogglePromedios: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current

    val ultimos = remember(tiempos) { tiempos.takeLast(5) }
    val validosUltimos = remember(ultimos) { ultimos.mapNotNull { it.segundosValidos } }
    val mejorReciente = remember(validosUltimos) { validosUltimos.minOrNull() }
    val peorReciente = remember(validosUltimos) { validosUltimos.maxOrNull() }

    val solves = "${tiempos.size}"
    val media = remember(tiempos) { formatoPromedio(mediaTotal(tiempos)) }
    val mejor = remember(tiempos) { mejorTiempo(tiempos)?.texto(largo = false) ?: "—" }
    val peor = remember(tiempos) { peorTiempo(tiempos)?.texto(largo = false) ?: "—" }

    val extra = remember(tiempos) {
        listOf(
            "MO3" to formatoPromedio(mo3(tiempos)),
            "AO5" to formatoPromedio(avg(tiempos, 5)),
            "AO12" to formatoPromedio(avg(tiempos, 12)),
            "AO50" to formatoPromedio(avg(tiempos, 50)),
        )
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Fila de últimos 5 tiempos en cápsulas Neo-Brutalistas
        if (ultimos.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                ultimos.asReversed().forEach { tiempo ->
                    val seg = tiempo.segundosValidos
                    val isDnf = seg == null
                    val isPeor = validosUltimos.size > 1 && seg == peorReciente
                    val isMejor = validosUltimos.size > 1 && seg == mejorReciente

                    val bg = when {
                        isDnf || isPeor -> tema.colorPeligroFondoSuave
                        isMejor -> tema.colorMejorFondoSuave
                        else -> tema.superficie
                    }
                    val fg = when {
                        isDnf || isPeor -> tema.colorPeligro
                        isMejor -> tema.colorMejor
                        else -> tema.texto
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(bg)
                            .border(1.4.dp, tema.bordeBrutal, RoundedCornerShape(8.dp))
                            .padding(vertical = 5.dp, horizontal = 3.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = tiempo.texto(largo = false),
                            style = TextStyle(
                                fontSize = 12.sp,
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

        // Tarjeta resumen estilo Droplert (4 bloques KPI coloridos + fila expandible)
        BrutalCard(
            radius = 16.dp,
            onClick = onTogglePromedios,
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    KpiChipBrutal(
                        valor = solves,
                        etiqueta = "SOLVES",
                        bg = tema.fondo,
                        fg = tema.texto,
                        modifier = Modifier.weight(1f),
                    )
                    KpiChipBrutal(
                        valor = media,
                        etiqueta = "MEDIA",
                        bg = tema.colorMejorFondoSuave,
                        fg = tema.colorMejor,
                        modifier = Modifier.weight(1f),
                    )
                    KpiChipBrutal(
                        valor = mejor,
                        etiqueta = "MEJOR",
                        bg = tema.colorMejor,
                        fg = tema.textoSobreMejor,
                        modifier = Modifier.weight(1f),
                    )
                    KpiChipBrutal(
                        valor = peor,
                        etiqueta = "PEOR",
                        bg = tema.colorPeligroFondoSuave,
                        fg = tema.colorPeligro,
                        modifier = Modifier.weight(1f),
                    )
                }

                AnimatedVisibility(
                    visible = mostrarPromedios,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically(),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                    ) {
                        extra.forEach { (titulo, valor) ->
                            val esAo = titulo.startsWith("AO")
                            KpiChipBrutal(
                                valor = valor,
                                etiqueta = titulo,
                                bg = if (esAo && valor != "—") tema.rellenoInvertido else tema.fondo,
                                fg = if (esAo && valor != "—") tema.textoInvertido else tema.texto,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KpiChipBrutal(
    valor: String,
    etiqueta: String,
    bg: Color,
    fg: Color,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    BrutalBox(
        modifier = modifier,
        radius = 10.dp,
        containerColor = bg,
        borderColor = tema.bordeBrutal,
        shadowColor = tema.sombraBrutal,
        borderWidth = 1.4.dp,
        shadowX = 1.8.dp,
        shadowY = 2.dp,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = valor,
                style = TextStyle(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    fontFeatureSettings = "tnum",
                ),
                color = fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = etiqueta,
                fontFamily = FontFamily.Monospace,
                fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.7.sp,
                color = fg.copy(alpha = 0.8f),
                maxLines = 1,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun EstadisticasCronometroBrutalLightPreview() {
    TimeCuberTheme(TemaApp.CLARO) {
        Box(modifier = Modifier.background(TemaApp.CLARO.fondo).padding(16.dp)) {
            EstadisticasCronometro(
                tiempos = PreviewSampleData.tiemposDemo,
                mostrarPromedios = true,
                onTogglePromedios = {},
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun EstadisticasCronometroBrutalDarkPreview() {
    TimeCuberTheme(TemaApp.OSCURO) {
        Box(modifier = Modifier.background(TemaApp.OSCURO.fondo).padding(16.dp)) {
            EstadisticasCronometro(
                tiempos = PreviewSampleData.tiemposDemo,
                mostrarPromedios = false,
                onTogglePromedios = {},
            )
        }
    }
}
