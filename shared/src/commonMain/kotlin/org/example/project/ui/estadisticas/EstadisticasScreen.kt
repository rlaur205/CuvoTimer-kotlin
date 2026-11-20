package org.example.project.ui.estadisticas

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.domain.ResultadoPB
import org.example.project.domain.avg
import org.example.project.domain.desviacion
import org.example.project.domain.formatoPromedio
import org.example.project.domain.mediaTotal
import org.example.project.domain.mejorTiempo
import org.example.project.domain.mo3
import org.example.project.domain.pbAvg
import org.example.project.domain.pbMo3
import org.example.project.domain.peorTiempo
import org.example.project.model.Tiempo
import org.example.project.theme.LocalTemaApp
import org.example.project.theme.TemaApp
import org.example.project.ui.components.BrutalCard
import org.example.project.ui.components.BrutalEmptyState
import org.example.project.ui.components.BrutalPillTag
import org.example.project.ui.components.BrutalTopBar
import org.example.project.ui.components.PreviewSampleData
import org.example.project.ui.components.TimeCuberTheme
import org.example.project.ui.icons.AppIcons

private data class DetallePromedioState(
    val titulo: String,
    val tiempos: List<Tiempo>,
)

private data class MetricaBrutalItem(
    val titulo: String,
    val valor: String,
    val valueColor: Color? = null,
    val disponible: Boolean = false,
    val onClick: (() -> Unit)? = null,
)

private val VentanasAo = listOf(5, 12, 25, 50, 100, 200, 500, 1000)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EstadisticasScreen(
    tiempos: List<Tiempo>,
    nombreSesion: String,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    var detalleHoja by remember { mutableStateOf<DetallePromedioState?>(null) }

    val mejorStr = remember(tiempos) { mejorTiempo(tiempos)?.texto(largo = true) ?: "—" }
    val peorStr = remember(tiempos) { peorTiempo(tiempos)?.texto(largo = true) ?: "—" }
    val mediaStr = remember(tiempos) { formatoPromedio(mediaTotal(tiempos)) }
    val desviacionStr = remember(tiempos) { desviacion(tiempos) }

    val promediosActuales = remember(tiempos) {
        buildList {
            add(MetricaBrutalItem("ÚLTIMO", tiempos.lastOrNull()?.texto(largo = false) ?: "—"))
            add(
                MetricaBrutalItem(
                    titulo = "MO3",
                    valor = formatoPromedio(mo3(tiempos)),
                    disponible = tiempos.size >= 3,
                    onClick = { detalleHoja = DetallePromedioState("Tiempos de Mo3", tiempos.takeLast(3)) },
                ),
            )
            VentanasAo.forEach { n ->
                add(
                    MetricaBrutalItem(
                        titulo = "AO$n",
                        valor = formatoPromedio(avg(tiempos, n)),
                        disponible = tiempos.size >= n,
                        onClick = { detalleHoja = DetallePromedioState("Tiempos de Ao$n", tiempos.takeLast(n)) },
                    ),
                )
            }
        }
    }

    val pbsCalculados: List<Pair<String, ResultadoPB>> = remember(tiempos) {
        buildList {
            add("MO3" to pbMo3(tiempos))
            VentanasAo.forEach { n -> add("AO$n" to pbAvg(tiempos, n)) }
        }
    }

    val recordsMetricas = remember(pbsCalculados) {
        pbsCalculados.map { (titulo, pb) ->
            MetricaBrutalItem(
                titulo = "PB $titulo",
                valor = formatoPromedio(pb.resultado),
                disponible = pb.tiempos.isNotEmpty(),
                onClick = { detalleHoja = DetallePromedioState("Récord · $titulo", pb.tiempos) },
            )
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(tema.fondo),
    ) {
        BrutalTopBar(
            title = "Estadísticas",
            subtitle = "SESIÓN · $nombreSesion",
        )

        if (tiempos.isEmpty()) {
            BrutalEmptyState(
                icon = AppIcons.LineChart,
                titulo = "Aún no hay estadísticas",
                descripcion = "Registra tu primer tiempo en el cronómetro para desbloquear promedios, récords y gráfica.",
                modifier = Modifier.weight(1f),
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                // 1. GRÁFICA DE PROGRESO (Hero Droplert Price History style)
                item(key = "progreso") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        BrutalPillTag(texto = "PROGRESO · ${tiempos.size} SOLVES")
                        BrutalCard(radius = 16.dp) {
                            GraficoProgresoCanvas(tiempos = tiempos)
                        }
                    }
                }

                // 2. RESUMEN / INSIGHTS (Hero green PB card + 2×2 pill cards estilo Droplert)
                item(key = "resumen") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        BrutalPillTag(texto = "INSIGHTS · RESUMEN")

                        // Hero banner verde para Mejor Tiempo (PB)
                        BrutalCard(
                            radius = 16.dp,
                            containerColor = tema.colorMejor,
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(
                                        text = "MEJOR TIEMPO · PB",
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 1.sp,
                                        color = tema.textoSobreMejor.copy(alpha = 0.85f),
                                    )
                                    Text(
                                        text = mejorStr,
                                        style = TextStyle(
                                            fontSize = 30.sp,
                                            fontWeight = FontWeight.Black,
                                            fontFeatureSettings = "tnum",
                                        ),
                                        color = tema.textoSobreMejor,
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "${tiempos.size} solves",
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = tema.textoSobreMejor.copy(alpha = 0.9f),
                                    )
                                    Text(
                                        text = "MEDIA $mediaStr",
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = tema.textoSobreMejor.copy(alpha = 0.78f),
                                    )
                                }
                            }
                        }

                        // 2×2 tarjetas resumen (Peor, Media, Desviación, Solves)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            ResumenMiniCard("PEOR", peorStr, tema.colorPeligro, Modifier.weight(1f))
                            ResumenMiniCard("MEDIA", mediaStr, tema.texto, Modifier.weight(1f))
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            ResumenMiniCard("DESVIACIÓN", desviacionStr, tema.texto, Modifier.weight(1f))
                            ResumenMiniCard("SOLVES", "${tiempos.size}", tema.acento, Modifier.weight(1f))
                        }
                    }
                }

                // 3. PROMEDIOS ACTUALES
                item(key = "promedios") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        BrutalPillTag(texto = "PROMEDIOS ACTUALES")
                        GridBrutalDosColumnas(promediosActuales)
                    }
                }

                // 4. RÉCORDS PERSONALES
                item(key = "records") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        BrutalPillTag(texto = "RÉCORDS PERSONALES")
                        GridBrutalDosColumnas(recordsMetricas)
                    }
                }

                item { Spacer(Modifier.height(12.dp)) }
            }
        }
    }

    val hoja = detalleHoja
    if (hoja != null) {
        ModalBottomSheet(
            onDismissRequest = { detalleHoja = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false),
            containerColor = tema.fondo,
            contentColor = tema.texto,
        ) {
            DetalleTiemposPromedioBrutalContent(
                titulo = hoja.titulo,
                tiempos = hoja.tiempos,
                onDismiss = { detalleHoja = null },
            )
        }
    }
}

@Composable
private fun ResumenMiniCard(
    etiqueta: String,
    valor: String,
    valorColor: Color,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    BrutalCard(radius = 12.dp, shadowX = 2.dp, shadowY = 2.5.dp, modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = etiqueta,
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.7.sp,
                color = tema.textoSecundario,
                maxLines = 1,
            )
            Text(
                text = valor,
                style = TextStyle(
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Black,
                    fontFeatureSettings = "tnum",
                ),
                color = valorColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun GridBrutalDosColumnas(items: List<MetricaBrutalItem>) {
    val tema = LocalTemaApp.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                pair.forEach { item ->
                    BrutalCard(
                        radius = 13.dp,
                        shadowX = 2.dp,
                        shadowY = 2.5.dp,
                        onClick = if (item.disponible) item.onClick else null,
                        modifier = Modifier.weight(1f),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = item.titulo,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.7.sp,
                                    color = tema.textoSecundario,
                                )
                                Text(
                                    text = item.valor,
                                    style = TextStyle(
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Black,
                                        fontFeatureSettings = "tnum",
                                    ),
                                    color = item.valueColor ?: if (item.valor == "—") tema.textoTerciario else tema.texto,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            if (item.disponible) {
                                Icon(
                                    imageVector = AppIcons.ChevronRight,
                                    contentDescription = "Ver tiempos",
                                    tint = tema.acento,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun DetalleTiemposPromedioBrutalContent(
    titulo: String,
    tiempos: List<Tiempo>,
    onDismiss: () -> Unit,
) {
    val tema = LocalTemaApp.current
    val ordenadosRecientes = remember(tiempos) { tiempos.asReversed() }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BrutalPillTag(texto = titulo)
            Spacer(Modifier.weight(1f))
            TextButton(onClick = onDismiss) {
                Text("LISTO", color = tema.acento, fontWeight = FontWeight.Black)
            }
        }

        BrutalCard(radius = 16.dp) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(vertical = 4.dp),
            ) {
                itemsIndexed(ordenadosRecientes) { index, tiempo ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "#${index + 1}",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = tema.textoSecundario,
                        )
                        Text(
                            text = tiempo.texto(largo = true),
                            style = TextStyle(
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                fontFeatureSettings = "tnum",
                            ),
                            color = tema.texto,
                        )
                    }
                    if (index < ordenadosRecientes.lastIndex) {
                        HorizontalDivider(color = tema.bordeBrutal.copy(alpha = 0.18f))
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, heightDp = 840)
@Composable
private fun EstadisticasBrutalLightPreview() {
    TimeCuberTheme(TemaApp.CLARO) {
        EstadisticasScreen(
            tiempos = PreviewSampleData.tiemposDemo,
            nombreSesion = "Standard",
        )
    }
}

@Preview(showBackground = true, heightDp = 840)
@Composable
private fun EstadisticasBrutalDarkPreview() {
    TimeCuberTheme(TemaApp.OSCURO) {
        EstadisticasScreen(
            tiempos = PreviewSampleData.tiemposDemo,
            nombreSesion = "Standard",
        )
    }
}
