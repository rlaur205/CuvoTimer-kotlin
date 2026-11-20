package org.example.project.ui.cronometro

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.model.AjustesConfig
import org.example.project.model.PenalizacionTiempo
import org.example.project.model.PuzzleCatalog
import org.example.project.theme.LocalTemaApp
import org.example.project.theme.TemaApp
import org.example.project.ui.components.BrutalBox
import org.example.project.ui.components.BrutalCard
import org.example.project.ui.components.BrutalIconButton
import org.example.project.ui.components.BrutalPillTag
import org.example.project.ui.components.BrutalStampBadge
import org.example.project.ui.components.PreviewSampleData
import org.example.project.ui.components.TimeCuberTheme
import org.example.project.ui.icons.AppIcons
import org.example.project.ui.icons.IconoPuzzle
import org.example.project.ui.icons.ScrambleDiagramaCanvas
import org.example.project.viewmodel.RubikUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CronometroScreen(
    state: RubikUiState,
    onIniciar: () -> Unit,
    onDetener: (Double) -> Unit,
    onBorrarUltimo: () -> Unit,
    onNuevoScramble: () -> Unit,
    onPenalizarUltimo: (PenalizacionTiempo) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    val ajustes = state.ajustes
    val sesion = state.sesionActual
    val corriendo = state.timerState.estaCorriendo

    var mostrarDiagrama by remember { mutableStateOf(false) }
    var mostrarPromedios by remember { mutableStateOf(false) }
    var mostrarPenalizacion by remember { mutableStateOf(false) }

    val tamanoScrambleSp = ajustes.tamanoScramble.tamanoFuenteAjustado(sesion.categoria)
    val esMezclaLarga = PuzzleCatalog.esMezclaLarga(sesion.categoria)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(tema.fondo),
    ) {
        // Barra superior Neo-Brutalista estilo Droplert (sello de sesión + botones cuadrados con sombra dura)
        AnimatedVisibility(
            visible = !corriendo,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                BrutalStampBadge(
                    texto = "${sesion.categoria} · ${sesion.nombre}",
                    backgroundColor = tema.acento,
                    textColor = tema.textoSobreAcento,
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BrutalIconButton(
                        icon = AppIcons.Trash,
                        contentDescription = "Eliminar último tiempo",
                        onClick = onBorrarUltimo,
                        tint = tema.colorPeligro,
                        enabled = sesion.tiempos.isNotEmpty(),
                    )
                    BrutalIconButton(
                        icon = AppIcons.Refresh,
                        contentDescription = "Nuevo scramble",
                        onClick = onNuevoScramble,
                        tint = tema.texto,
                    )
                    BrutalIconButton(
                        icon = AppIcons.CubeDiagram,
                        contentDescription = if (ajustes.mostrarScramble) "Ver diagrama" else "Ver scramble y diagrama",
                        onClick = { if (state.scrambleActual.isNotEmpty()) mostrarDiagrama = true },
                        containerColor = tema.colorAmarilloBrutal,
                        tint = androidx.compose.ui.graphics.Color(0xFF141414),
                    )
                }
            }
        }

        // Tarjeta de scramble Neo-Brutalista
        AnimatedVisibility(
            visible = !corriendo,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (!ajustes.mostrarScramble) {
                    BrutalBox(
                        radius = 14.dp,
                        containerColor = tema.superficie,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            IconoPuzzle(categoria = sesion.categoria, size = 32.dp, tint = tema.texto)
                            Text(
                                text = sesion.categoria.uppercase(),
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp,
                                color = tema.texto,
                            )
                        }
                    }
                } else {
                    BrutalCard(radius = 16.dp) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            if (state.scrambleActual.isEmpty()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    CircularProgressIndicator(
                                        strokeWidth = 2.dp,
                                        color = tema.acento,
                                        modifier = Modifier.width(16.dp).height(16.dp),
                                    )
                                    Text(
                                        text = "PREPARANDO MEZCLA…",
                                        fontFamily = FontFamily.Monospace,
                                        color = tema.textoSecundario,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            } else {
                                val scrollModifier = if (mostrarPromedios && esMezclaLarga) {
                                    Modifier.heightIn(max = 136.dp).verticalScroll(rememberScrollState())
                                } else {
                                    Modifier
                                }
                                Box(modifier = scrollModifier) {
                                    SelectionContainer {
                                        Text(
                                            text = state.scrambleActual,
                                            style = ajustes.fuenteScramble.textStyle(
                                                sizeSp = tamanoScrambleSp,
                                                weightOverride = if (ajustes.fuenteScramble.id == "predeterminado") FontWeight.Bold else null,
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

        // Área central del cronómetro
        TimerArea(
            timerState = state.timerState,
            mantenerParaIniciar = ajustes.mantenerParaIniciar,
            tiempoEspera = AjustesConfig.esperaValida(ajustes.tiempoEspera),
            colorListo = ajustes.colorListo.color(tema.esOscuro),
            tamanoTimer = AjustesConfig.tamanoTimerValido(ajustes.tamanoTimer),
            fuenteTimer = ajustes.fuenteTimer,
            resultadoEnReposo = state.resultadoCronometro,
            onIniciar = onIniciar,
            onDetener = onDetener,
            onAbrirPenalizacion = if (sesion.tiempos.isEmpty()) null else {
                { mostrarPenalizacion = true }
            },
            modifier = Modifier.weight(1f),
        )

        // Resumen inferior y últimos 5 tiempos
        AnimatedVisibility(
            visible = !corriendo,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            EstadisticasCronometro(
                tiempos = sesion.tiempos,
                mostrarPromedios = mostrarPromedios,
                onTogglePromedios = { mostrarPromedios = !mostrarPromedios },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            )
        }
    }

    // Hoja del diagrama 2D
    if (mostrarDiagrama) {
        ModalBottomSheet(
            onDismissRequest = { mostrarDiagrama = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = tema.fondo,
            contentColor = tema.texto,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                BrutalPillTag(texto = "DIAGRAMA · ${sesion.categoria}")
                if (!ajustes.mostrarScramble) {
                    BrutalCard(radius = 14.dp) {
                        SelectionContainer {
                            Text(
                                text = state.scrambleActual,
                                style = ajustes.fuenteScramble.textStyle(sizeSp = tamanoScrambleSp),
                                color = tema.texto,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                            )
                        }
                    }
                }
                BrutalCard(radius = 16.dp) {
                    ScrambleDiagramaCanvas(
                        scramble = state.scrambleActual,
                        categoria = sesion.categoria,
                        modifier = Modifier.fillMaxWidth().height(210.dp).padding(12.dp),
                    )
                }
            }
        }
    }

    // Diálogo de penalización
    val ultimoTiempo = sesion.tiempos.lastOrNull()
    if (mostrarPenalizacion && ultimoTiempo != null) {
        AlertDialog(
            onDismissRequest = { mostrarPenalizacion = false },
            containerColor = tema.superficie,
            titleContentColor = tema.texto,
            textContentColor = tema.texto,
            title = {
                Text(
                    text = "PENALIZACIÓN",
                    fontWeight = FontWeight.Black,
                    fontSize = 17.sp,
                    letterSpacing = 0.8.sp,
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PenalizacionTiempo.entries.forEach { pen ->
                        val activa = ultimoTiempo.penalizacion == pen
                        val shape = RoundedCornerShape(10.dp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(shape)
                                .background(if (activa) tema.rellenoInvertido else tema.fondo)
                                .border(1.5.dp, tema.bordeBrutal, shape)
                                .clickable {
                                    onPenalizarUltimo(pen)
                                    mostrarPenalizacion = false
                                }
                                .padding(horizontal = 14.dp, vertical = 13.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = pen.titulo.uppercase(),
                                color = if (activa) tema.textoInvertido else if (pen == PenalizacionTiempo.DNF) tema.colorPeligro else tema.texto,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp,
                                letterSpacing = 0.8.sp,
                                modifier = Modifier.weight(1f),
                            )
                            if (activa) {
                                Text(
                                    "ACTIVA",
                                    fontFamily = FontFamily.Monospace,
                                    color = tema.textoInvertido.copy(alpha = 0.8f),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { mostrarPenalizacion = false }) {
                    Text("CERRAR", color = tema.textoSecundario, fontWeight = FontWeight.Bold)
                }
            },
        )
    }
}

@Preview(showBackground = true, heightDp = 780)
@Composable
private fun CronometroBrutalLightPreview() {
    val sampleState = RubikUiState(
        sesiones = PreviewSampleData.sesionesDemo,
        idSesionActual = PreviewSampleData.sesionesDemo.first().id,
        scrambleActual = "R U2 F' D L2 B R' U D2 F2 L' B2 U R2 D'",
        idTiempoMostrado = PreviewSampleData.tiemposDemo.last().id,
    )
    TimeCuberTheme(TemaApp.CLARO) {
        CronometroScreen(
            state = sampleState,
            onIniciar = {},
            onDetener = {},
            onBorrarUltimo = {},
            onNuevoScramble = {},
            onPenalizarUltimo = {},
        )
    }
}

@Preview(showBackground = true, heightDp = 780)
@Composable
private fun CronometroBrutalDarkPreview() {
    val sampleState = RubikUiState(
        sesiones = PreviewSampleData.sesionesDemo,
        idSesionActual = PreviewSampleData.sesionesDemo.first().id,
        scrambleActual = "F2 D' L2 U R2 F2 U2 L2 D' B' L D R' U' F L2",
        idTiempoMostrado = PreviewSampleData.tiemposDemo.last().id,
    )
    TimeCuberTheme(TemaApp.OSCURO) {
        CronometroScreen(
            state = sampleState,
            onIniciar = {},
            onDetener = {},
            onBorrarUltimo = {},
            onNuevoScramble = {},
            onPenalizarUltimo = {},
        )
    }
}
