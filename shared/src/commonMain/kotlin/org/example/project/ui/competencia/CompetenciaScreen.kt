package org.example.project.ui.competencia

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.model.*
import org.example.project.theme.LocalTemaApp
import org.example.project.ui.cronometro.TimerArea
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
    Box(Modifier.fillMaxSize().background(tema.fondo).statusBarsPadding().navigationBarsPadding()) {
        when {
            historial -> HistorialCompetenciasScreen(
                historial = state.historial,
                onEliminar = vm::borrarHistorial,
                onRepetir = { config -> if (vm.iniciar(config)) historial = false },
                modifier = Modifier.fillMaxSize().padding(top = 52.dp),
            )
            activa == null && state.resumen == null -> ConfiguracionCompetenciaScreen(
                onIniciar = { vm.iniciar(it) }, modifier = Modifier.fillMaxSize().padding(top = 52.dp),
            )
            activa != null -> {
                val ronda = activa.rondaActual
                if (state.scrambleListo && !activa.listaParaConfirmar && state.intentoPendiente == null) {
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
                }
                if (!state.timerState.enCurso) {
                    Column(Modifier.fillMaxWidth().clickable(indication = null, interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }) {}.padding(top = 52.dp, start = 20.dp, end = 20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (ronda != null) {
                            Text("${activa.configuracion.nombresRondas[ronda.indice]} · ${activa.configuracion.categoria}", color = tema.texto)
                            Text("Meta", color = tema.textoSecundario)
                            Text(textoMarcaCompetencia(activa.configuracion.metas[ronda.indice]), fontSize = 24.sp, color = tema.texto)
                            Text("Intento ${minOf(ronda.intentos.size + 1, activa.configuracion.formato.cantidadIntentos)} de ${activa.configuracion.formato.cantidadIntentos}", color = tema.textoSecundario)
                            val guia = when (val meta = activa.metaUltimoIntento) {
                                MetaUltimoIntento.Asegurada -> "Meta asegurada"
                                MetaUltimoIntento.Inalcanzable -> "Meta inalcanzable"
                                is MetaUltimoIntento.Marca -> "Necesitas ${textoMarcaCompetencia(meta.centesimas)} o menos"
                                null -> null
                            }
                            if (guia != null) Text(guia, color = tema.texto, textAlign = TextAlign.Center)
                        }
                        if (ajustes.mostrarScramble) Text(activa.scramblePendiente ?: if (state.generandoScramble) "Preparando mezcla…" else "", style = ajustes.fuenteScramble.textStyle(sizeSp = ajustes.tamanoScramble.tamanoFuenteAjustado(activa.configuracion.categoria)), color = tema.texto, textAlign = TextAlign.Center)
                        if (activa.scramblePendiente != null) TextButton(onClick = { mostrarDiagrama = true }) { Text("Ver mezcla y diagrama", color = tema.texto) }
                        if (state.scrambleError) TextButton(onClick = vm::reintentarScramble) { Text("Reintentar mezcla", color = tema.texto) }
                        if (state.intentoPendiente != null) TextButton(onClick = vm::reintentarGuardado) { Text("Reintentar guardado", color = tema.texto) }
                    }
                }
            }
        }
        if (!state.timerState.enCurso) Row(Modifier.fillMaxWidth().align(Alignment.TopCenter), horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton(onClick = ::salir) { Text(
                when {
                    historial -> "Volver"
                    activa != null -> "Pausar"
                    else -> "Cerrar"
                },
                color = tema.texto,
            ) }
            if (!historial) TextButton(onClick = { historial = true }) { Text("Historial", color = tema.texto) }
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
