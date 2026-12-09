package org.example.project.ui.competencia

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.model.*
import org.example.project.theme.LocalTemaApp
import org.example.project.ui.components.BrutalBox
import org.example.project.ui.components.BrutalIconButton
import org.example.project.ui.cronometro.TimerArea
import org.example.project.ui.icons.AppIcons
import org.example.project.ui.icons.ScrambleDiagramaCanvas
import org.example.project.viewmodel.CompetenciaViewModel

@Composable
fun CompetenciaScreen(vm: CompetenciaViewModel, ajustes: AjustesConfig, onCerrar: () -> Unit) {
    val state by vm.uiState.collectAsState()
    var historial by remember { mutableStateOf(false) }
    var mostrarDiagrama by remember { mutableStateOf(false) }
    DisposableEffect(Unit) { onDispose { vm.cancelarIntentoEnCurso() } }
    val activa = state.activa
    val tema = LocalTemaApp.current
    fun salir() {
        if (historial) historial = false else {
            if (state.timerState.enCurso) vm.cancelarIntentoEnCurso()
            onCerrar()
        }
    }
    CompetenciaBackHandler { salir() }
    Column(Modifier.fillMaxSize().background(tema.fondo).statusBarsPadding().navigationBarsPadding().imePadding()) {
        when {
            historial -> {
                Box(Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 16.dp), contentAlignment = Alignment.CenterStart) {
                    BotonCompetencia(AppIcons.Back, "Volver", tema.retroAmarillo, onClick = ::salir)
                }
                HistorialCompetenciasScreen(
                    historial = state.historial,
                    onEliminar = vm::borrarHistorial,
                    onRepetir = { config -> if (vm.iniciar(config)) historial = false },
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                )
            }
            activa == null -> {
                Box(Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 16.dp), contentAlignment = Alignment.Center) {
                    Text("Competencia", color = tema.texto, fontWeight = if (tema.esRetro) FontWeight.Black else FontWeight.Bold, fontSize = 18.sp)
                    Box(Modifier.align(Alignment.CenterStart)) {
                        if (tema.esRetro) BotonCompetencia(AppIcons.Close, "Cerrar", tema.retroAmarillo, onClick = ::salir)
                        else TextButton(onClick = ::salir) { Text("Cerrar", color = tema.texto) }
                    }
                    Box(Modifier.align(Alignment.CenterEnd)) {
                        BotonCompetencia(AppIcons.ClockHistory, "Historial", tema.retroLila) { historial = true }
                    }
                }
                if (state.resumen == null) ConfiguracionCompetenciaScreen(onIniciar = { vm.iniciar(it) }, modifier = Modifier.weight(1f))
            }
            else -> {
                val ronda = activa.rondaActual
                val listo = state.scrambleListo && !activa.listaParaConfirmar && state.intentoPendiente == null
                Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
                    if (!state.timerState.enCurso) {
                        Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            BotonCompetencia(AppIcons.Close, "Pausar", tema.retroAmarillo, onClick = ::salir)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                BotonCompetencia(AppIcons.ClockHistory, "Historial", tema.retroLila) { historial = true }
                                BotonCompetencia(AppIcons.CubeDiagram, "Ver mezcla y diagrama", tema.retroAmarillo, enabled = activa.scramblePendiente != null) { mostrarDiagrama = true }
                            }
                        }
                        if (ronda != null) {
                            val forma = RoundedCornerShape(if (tema.esRetro) 10.dp else 12.dp)
                            Row(
                                Modifier.fillMaxWidth().background(tema.superficie, forma)
                                    .then(if (tema.esRetro) Modifier.border(1.5.dp, tema.bordeBrutal, forma) else Modifier)
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(activa.configuracion.nombresRondas[ronda.indice], color = tema.texto, fontSize = 20.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                    Text("${activa.configuracion.categoria}  ·  ${activa.configuracion.formato.titulo}", color = tema.texto, fontSize = 14.sp)
                                    Text("Intento ${minOf(ronda.intentos.size + 1, activa.configuracion.formato.cantidadIntentos)}/${activa.configuracion.formato.cantidadIntentos}", color = tema.texto, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("Meta", color = tema.textoSecundario, fontSize = 12.sp)
                                    Text(textoMarcaCompetencia(activa.configuracion.metas[ronda.indice]), color = tema.texto, fontWeight = FontWeight.SemiBold)
                                }
                            }
                            val guia = when (val meta = activa.metaUltimoIntento) {
                                MetaUltimoIntento.Asegurada -> "Meta asegurada"
                                MetaUltimoIntento.Inalcanzable -> "Meta inalcanzable"
                                is MetaUltimoIntento.Marca -> "Necesitas ${textoMarcaCompetencia(meta.centesimas)} o menos"
                                null -> null
                            }
                            if (guia != null) Text(guia, Modifier.fillMaxWidth().padding(top = 4.dp), color = tema.texto, textAlign = TextAlign.Center)
                            if (ronda.intentos.isNotEmpty()) {
                                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    ronda.intentos.forEach { intento ->
                                        Text(intento.texto(largo = false), Modifier.background(tema.superficie, RoundedCornerShape(8.dp)).padding(horizontal = 8.dp, vertical = 4.dp), color = tema.texto, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                        if (ajustes.mostrarScramble && (activa.scramblePendiente != null || state.generandoScramble)) {
                            Text(activa.scramblePendiente ?: "Preparando mezcla…", Modifier.fillMaxWidth().padding(top = 6.dp), style = ajustes.fuenteScramble.textStyle(sizeSp = ajustes.tamanoScramble.tamanoFuenteAjustado(activa.configuracion.categoria)), color = tema.texto, textAlign = TextAlign.Center)
                        } else if (state.generandoScramble) {
                            Text("Preparando mezcla…", Modifier.fillMaxWidth().padding(top = 6.dp), color = tema.textoSecundario, textAlign = TextAlign.Center)
                        }
                        if (state.scrambleError) TextButton(onClick = vm::reintentarScramble) { Text("Reintentar mezcla", color = tema.texto) }
                        if (state.intentoPendiente != null) TextButton(onClick = vm::reintentarGuardado) { Text("Reintentar guardado", color = tema.texto) }
                    }
                    Box(Modifier.weight(1f).fillMaxWidth().padding(top = 12.dp, bottom = 16.dp)) {
                        if (tema.esRetro && !state.timerState.enCurso) {
                            BrutalBox(Modifier.fillMaxSize().padding(end = 3.dp, bottom = 4.dp), radius = 20.dp, borderWidth = 1.8.dp, shadowX = 3.dp, shadowY = 4.dp) {}
                        }
                        TimerArea(
                            timerState = state.timerState, inspeccion15s = true, avisosInspeccion = true,
                            ocultarTiempoCorriendo = ajustes.ocultarTiempoCorriendo,
                            mantenerParaIniciar = ajustes.mantenerParaIniciar,
                            tiempoEspera = AjustesConfig.esperaValida(ajustes.tiempoEspera),
                            colorListo = ajustes.colorListo.color(tema.esOscuro),
                            tamanoTimer = AjustesConfig.tamanoTimerValido(ajustes.tamanoTimer),
                            fuenteTimer = ajustes.fuenteTimer, resultadoEnReposo = state.resultadoCronometro,
                            onIniciarInspeccion = vm::iniciarInspeccion, onIniciar = vm::iniciarCronometro,
                            onInspeccionDnf = vm::registrarDnfPorInspeccion, onDetener = vm::detenerYRegistrarTiempo,
                            modifier = Modifier.fillMaxSize(),
                        )
                        if (listo && !state.timerState.enCurso) Text("Toca para iniciar la inspección", Modifier.align(Alignment.Center).offset(y = 62.dp), color = tema.textoSecundario, fontSize = 13.sp, textAlign = TextAlign.Center)
                        if (!listo && !state.timerState.enCurso) Box(Modifier.fillMaxSize().pointerInput(Unit) { awaitPointerEventScope { while (true) { awaitPointerEvent().changes.forEach { it.consume() } } } })
                    }
                }
            }
        }
    }
    if (mostrarDiagrama && activa != null) AlertDialog(
        onDismissRequest = { mostrarDiagrama = false }, title = { Text("Mezcla · ${activa.configuracion.categoria}") },
        text = { Column { Text(activa.scramblePendiente ?: ""); ScrambleDiagramaCanvas(scramble = activa.scramblePendiente ?: "", categoria = activa.configuracion.categoria, modifier = Modifier.fillMaxWidth().height(210.dp)) } },
        confirmButton = { TextButton(onClick = { mostrarDiagrama = false }) { Text("Cerrar", color = tema.texto) } },
    )
    if (!historial && activa != null && activa.listaParaConfirmar) {
        DialogoRondaCompetencia(competencia = activa, onPenalizar = vm::penalizar, onConfirmar = vm::confirmarRonda, onPausar = onCerrar)
    }
    if (!historial && state.resumen != null) {
        DialogoResumenCompetencia(competencia = state.resumen!!, onCerrar = vm::cerrarResumen, onRepetir = { val config = state.resumen!!.configuracion; vm.cerrarResumen(); vm.iniciar(config) })
    }
    if (state.aviso != null) AlertDialog(onDismissRequest = vm::limpiarAviso, title = { Text("Competencia") }, text = { Text(state.aviso ?: "") }, confirmButton = { TextButton(onClick = vm::limpiarAviso) { Text("Aceptar", color = tema.texto) } })
}

@Composable
private fun BotonCompetencia(icono: ImageVector, descripcion: String, colorRetro: androidx.compose.ui.graphics.Color, enabled: Boolean = true, onClick: () -> Unit) {
    val tema = LocalTemaApp.current
    if (tema.esRetro) {
        BrutalIconButton(icon = icono, contentDescription = descripcion, onClick = onClick, containerColor = colorRetro, tint = tema.retroTintaOscura, enabled = enabled, size = 42.dp)
    } else {
        BotonIconoCompetencia(icono, descripcion, enabled = enabled, onClick = onClick)
    }
}

@Composable
private fun BotonIconoCompetencia(icono: ImageVector, descripcion: String, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    val tema = LocalTemaApp.current
    IconButton(onClick = onClick, modifier = modifier, enabled = enabled) {
        Icon(icono, descripcion, tint = if (enabled) tema.texto else tema.textoTerciario, modifier = Modifier.size(21.dp))
    }
}
