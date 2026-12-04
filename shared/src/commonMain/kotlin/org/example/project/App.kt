package org.example.project

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import org.example.project.model.AjustesConfig
import org.example.project.model.TemaRetro
import org.example.project.platform.GuardarTextoExportable
import org.example.project.theme.LocalTemaApp
import org.example.project.theme.TemaApp
import org.example.project.theme.TemaVisual
import org.example.project.ui.ajustes.AjustesScreen
import org.example.project.ui.components.AdaptiveBottomBar
import org.example.project.ui.components.AdaptiveActionButton
import org.example.project.ui.components.AdaptiveCard
import org.example.project.ui.components.AppTab
import org.example.project.ui.components.MotionSpecs
import org.example.project.ui.components.PreviewSampleData
import org.example.project.ui.components.TimeCuberTheme
import org.example.project.ui.cronometro.CronometroScreen
import org.example.project.ui.competencia.CompetenciaScreen
import org.example.project.viewmodel.CompetenciaViewModel
import org.example.project.ui.estadisticas.EstadisticasScreen
import org.example.project.ui.sesiones.SesionesScreen
import org.example.project.ui.tiempos.ListaTiemposScreen
import org.example.project.viewmodel.RubikUiState
import org.example.project.viewmodel.RubikViewModel

@Composable
fun App(
    vm: RubikViewModel = viewModel { RubikViewModel() },
    guardarArchivo: GuardarTextoExportable? = null,
) {
    val state by vm.uiState.collectAsState()
    val competenciaVm: CompetenciaViewModel = viewModel { CompetenciaViewModel() }
    val competenciaState by competenciaVm.uiState.collectAsState()
    var mostrarCompetencia by rememberSaveable { mutableStateOf(false) }
    var preguntarCompetencia by rememberSaveable { mutableStateOf(false) }
    val sistemaOscuro = isSystemInDarkTheme()
    val ajustes = state.ajustes

    val temaEfectivo: TemaVisual = if (ajustes.modoRetro) {
        when (ajustes.temaRetro) {
            TemaRetro.CLARO -> TemaVisual.RetroClaro
            TemaRetro.OSCURO -> TemaVisual.RetroOscuro
            TemaRetro.SISTEMA -> if (sistemaOscuro) TemaVisual.RetroOscuro else TemaVisual.RetroClaro
        }
    } else {
        val temaNormal = if (ajustes.temaDelSistema) {
            if (sistemaOscuro) TemaApp.OSCURO else TemaApp.CLARO
        } else {
            ajustes.temaElegido
        }
        TemaVisual.fromNormal(temaNormal)
    }

    var tabActual by rememberSaveable { mutableStateOf(AppTab.CRONOMETRO) }

    TimeCuberTheme(tema = temaEfectivo, modoRetro = ajustes.modoRetro) {
        val temaAnimado = LocalTemaApp.current
        val dockReservation = 72.dp
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(temaAnimado.fondo),
        ) {
            if (mostrarCompetencia) {
                CompetenciaScreen(competenciaVm, ajustes, onCerrar = { mostrarCompetencia = false })
            } else {
            // Transición direccional suave al cambiar de pestaña sin redimensionar el cronómetro
            AnimatedContent(
                targetState = tabActual,
                transitionSpec = {
                    val forward = targetState.ordinal > initialState.ordinal
                    val enter = slideInHorizontally(MotionSpecs.smoothSpring()) { full ->
                        if (forward) full / 7 else -full / 7
                    } + fadeIn(tween(200))
                    val exit = slideOutHorizontally(MotionSpecs.smoothSpring()) { full ->
                        if (forward) -full / 9 else full / 9
                    } + fadeOut(tween(150))
                    enter togetherWith exit
                },
                label = "tab-transition",
                modifier = Modifier.fillMaxSize(),
            ) { tab ->
                when (tab) {
                    AppTab.CRONOMETRO -> CronometroScreen(
                        state = state,
                        onIniciarInspeccion = vm::iniciarInspeccion,
                        onIniciar = vm::iniciarCronometro,
                        onInspeccionDnf = vm::registrarDnfPorInspeccion,
                        onDetener = vm::detenerYRegistrarTiempo,
                        onBorrarUltimo = vm::borrarUltimoTiempo,
                        onNuevoScramble = vm::nuevoScramble,
                        dockBottomPadding = dockReservation,
                        onCompetencia = { preguntarCompetencia = true },
                    )

                    AppTab.TIEMPOS -> ListaTiemposScreen(
                        tiempos = state.tiemposRecorrer,
                        categoriaSesion = state.sesionActual.categoria,
                        ordenActual = state.ordenActual,
                        onCambiarOrden = vm::cambiarOrden,
                        onPenalizar = vm::establecerPenalizacion,
                        onEliminarUno = vm::eliminarTiempoSeleccionado,
                        onEliminarTodos = vm::eliminarTodosTiempos,
                        nombreSesion = state.sesionActual.nombre,
                        modifier = Modifier.navigationBarsPadding().padding(bottom = dockReservation),
                    )

                    AppTab.ESTADISTICAS -> EstadisticasScreen(
                        tiempos = state.sesionActual.tiempos,
                        nombreSesion = state.sesionActual.nombre,
                        categoriaSesion = state.sesionActual.categoria,
                        modifier = Modifier.navigationBarsPadding().padding(bottom = dockReservation),
                    )

                    AppTab.SESIONES -> SesionesScreen(
                        sesiones = state.sesionesRecorrer,
                        ordenActual = state.ordenSesiones,
                        onCambiarOrden = vm::cambiarOrdenSesiones,
                        idSesionActual = state.sesionActual.id,
                        onSeleccionar = vm::seleccionarSesion,
                        onCrear = vm::crearSesion,
                        onEliminar = vm::borrarSesion,
                        modifier = Modifier.navigationBarsPadding().padding(bottom = dockReservation),
                    )

                    AppTab.AJUSTES -> AjustesScreen(
                        ajustes = ajustes,
                        onModoRetro = vm::setModoRetro,
                        onTemaRetro = vm::setTemaRetro,
                        onTemaDelSistema = vm::setTemaDelSistema,
                        onTemaElegido = vm::setTemaElegido,
                        onMostrarScramble = vm::setMostrarScramble,
                        onTamanoScramble = vm::setTamanoScramble,
                        onFuenteScramble = vm::setFuenteScramble,
                        onTamanoTimer = vm::setTamanoTimer,
                        onFuenteTimer = vm::setFuenteTimer,
                        onMantenerParaIniciar = vm::setMantenerParaIniciar,
                        onTiempoEspera = vm::setTiempoEspera,
                        onColorListo = vm::setColorListo,
                        onIdioma = vm::setIdioma,
                        onInspeccion15s = vm::setInspeccion15s,
                        onAvisosInspeccion = vm::setAvisosInspeccion,
                        onOcultarTiempoCorriendo = vm::setOcultarTiempoCorriendo,
                        onPrecision = vm::setPrecision,
                        onVibracion = vm::setVibracion,
                        onSincronizarNube = vm::setSincronizarNube,
                        onRestablecer = vm::restablecerAjustes,
                        idsSesionesExistentes = state.sesiones.map { it.id }.toSet(),
                        onImportarSesiones = vm::importarSesiones,
                        sesionesExportables = state.sesiones,
                        guardarArchivo = guardarArchivo,
                        modifier = Modifier.navigationBarsPadding().padding(bottom = dockReservation),
                    )
                }
            }

            AnimatedVisibility(
                visible = !state.timerState.enCurso && !mostrarCompetencia,
                enter = fadeIn(tween(220)) + slideInVertically(MotionSpecs.smoothSpring()) { it },
                exit = fadeOut(tween(140)) + slideOutVertically(MotionSpecs.snappySpring()) { it },
                modifier = Modifier.align(Alignment.BottomCenter),
            ) {
                AdaptiveBottomBar(
                    selectedTab = tabActual,
                    onSelect = { tabActual = it },
                )
            }
            }
        }
        if (preguntarCompetencia) {
            val activa = competenciaState.activa != null
            Dialog(onDismissRequest = { preguntarCompetencia = false; competenciaVm.limpiarAviso() }) {
                AdaptiveCard(radius = 18.dp, containerColor = temaAnimado.superficie) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            if (activa) "¿Qué hacemos con la competencia en curso?" else "¿Quieres iniciar una competencia simulada?",
                            color = temaAnimado.texto,
                            style = MaterialTheme.typography.titleMedium,
                        )
                        competenciaState.aviso?.let { aviso ->
                            Text(aviso, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        }
                        TextButton(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { preguntarCompetencia = false; mostrarCompetencia = true },
                        ) {
                            Text(if (activa) "Reanudar" else "Configurar competencia", color = temaAnimado.texto)
                        }
                        if (activa) AdaptiveActionButton(
                            texto = "Empezar de cero",
                            containerColor = androidx.compose.ui.graphics.Color(0xFFE45B52),
                            textColor = temaAnimado.textoSobre(androidx.compose.ui.graphics.Color(0xFFE45B52)),
                            onClick = {
                                if (competenciaVm.descartarActiva()) {
                                    preguntarCompetencia = false
                                    mostrarCompetencia = true
                                }
                            },
                        )
                        TextButton(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { preguntarCompetencia = false; competenciaVm.limpiarAviso() },
                        ) { Text("Cancelar", color = temaAnimado.texto) }
                    }
                }
            }

        }
    }
}

@Preview(showBackground = true, heightDp = 820)
@Composable
fun AppRetroClaroPreview() {
    val sampleState = RubikUiState(
        sesiones = PreviewSampleData.sesionesDemo,
        idSesionActual = PreviewSampleData.sesionesDemo.first().id,
        scrambleActual = "R U2 F' D L2 B R' U D2 F2 L' B2 U R2 D'",
        idTiempoMostrado = PreviewSampleData.tiemposDemo.last().id,
        ajustes = AjustesConfig(modoRetro = true, temaRetro = TemaRetro.CLARO),
    )
    TimeCuberTheme(TemaVisual.RetroClaro) {
        Box(modifier = Modifier.fillMaxSize().background(TemaVisual.RetroClaro.fondo)) {
            CronometroScreen(sampleState, {}, {}, {}, {}, {}, {}, dockBottomPadding = 72.dp)
            AdaptiveBottomBar(AppTab.CRONOMETRO, {}, modifier = Modifier.align(Alignment.BottomCenter))
        }
    }
}

@Preview(showBackground = true, heightDp = 820)
@Composable
fun AppRetroOscuroPreview() {
    val sampleState = RubikUiState(
        sesiones = PreviewSampleData.sesionesDemo,
        idSesionActual = PreviewSampleData.sesionesDemo.first().id,
        scrambleActual = "F2 D' L2 U R2 F2 U2 L2 D' B' L D R' U' F",
        idTiempoMostrado = PreviewSampleData.tiemposDemo.last().id,
        ajustes = AjustesConfig(modoRetro = true, temaRetro = TemaRetro.OSCURO),
    )
    TimeCuberTheme(TemaVisual.RetroOscuro) {
        Box(modifier = Modifier.fillMaxSize().background(TemaVisual.RetroOscuro.fondo)) {
            CronometroScreen(sampleState, {}, {}, {}, {}, {}, {}, dockBottomPadding = 72.dp)
            AdaptiveBottomBar(AppTab.CRONOMETRO, {}, modifier = Modifier.align(Alignment.BottomCenter))
        }
    }
}

@Preview(showBackground = true, heightDp = 820)
@Composable
fun AppNormalNochePreview() {
    val sampleState = RubikUiState(
        sesiones = PreviewSampleData.sesionesDemo,
        idSesionActual = PreviewSampleData.sesionesDemo.first().id,
        scrambleActual = "R U2 F' D L2 B R' U D2 F2 L' B2 U R2 D'",
        idTiempoMostrado = PreviewSampleData.tiemposDemo.last().id,
        ajustes = AjustesConfig(modoRetro = false, temaDelSistema = false, temaElegido = TemaApp.AZUL_NOCHE),
    )
    TimeCuberTheme(TemaApp.AZUL_NOCHE) {
        Box(modifier = Modifier.fillMaxSize().background(TemaApp.AZUL_NOCHE.fondo)) {
            CronometroScreen(sampleState, {}, {}, {}, {}, {}, {}, dockBottomPadding = 72.dp)
            AdaptiveBottomBar(AppTab.CRONOMETRO, {}, modifier = Modifier.align(Alignment.BottomCenter))
        }
    }
}
