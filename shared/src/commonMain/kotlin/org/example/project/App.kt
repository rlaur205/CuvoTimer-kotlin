package org.example.project

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import org.example.project.model.AjustesConfig
import org.example.project.theme.TemaApp
import org.example.project.ui.ajustes.AjustesScreen
import org.example.project.ui.components.AppTab
import org.example.project.ui.components.BrutalBottomBar
import org.example.project.ui.components.PreviewSampleData
import org.example.project.ui.components.TimeCuberTheme
import org.example.project.ui.cronometro.CronometroScreen
import org.example.project.ui.estadisticas.EstadisticasScreen
import org.example.project.ui.sesiones.SesionesScreen
import org.example.project.ui.tiempos.ListaTiemposScreen
import org.example.project.viewmodel.RubikUiState
import org.example.project.viewmodel.RubikViewModel

@Composable
fun App(
    vm: RubikViewModel = viewModel { RubikViewModel() },
) {
    val state by vm.uiState.collectAsState()
    val sistemaOscuro = isSystemInDarkTheme()
    val temaEfectivo = if (state.ajustes.temaDelSistema) {
        if (sistemaOscuro) TemaApp.OSCURO else TemaApp.CLARO
    } else {
        state.ajustes.temaElegido
    }

    var tabActual by rememberSaveable { mutableStateOf(AppTab.CRONOMETRO) }

    TimeCuberTheme(tema = temaEfectivo) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(temaEfectivo.fondo),
        ) {
            Box(modifier = Modifier.weight(1f)) {
                when (tabActual) {
                    AppTab.CRONOMETRO -> CronometroScreen(
                        state = state,
                        onIniciar = vm::iniciarCronometro,
                        onDetener = vm::detenerYRegistrarTiempo,
                        onBorrarUltimo = vm::borrarUltimoTiempo,
                        onNuevoScramble = vm::nuevoScramble,
                        onPenalizarUltimo = { pen ->
                            state.sesionActual.tiempos.lastOrNull()?.let { ultimo ->
                                vm.establecerPenalizacion(pen, ultimo.id)
                            }
                        },
                    )

                    AppTab.TIEMPOS -> ListaTiemposScreen(
                        tiempos = state.tiemposRecorrer,
                        categoriaSesion = state.sesionActual.categoria,
                        ordenActual = state.ordenActual,
                        onCambiarOrden = vm::cambiarOrden,
                        onPenalizar = vm::establecerPenalizacion,
                        onEliminarUno = vm::eliminarTiempoSeleccionado,
                        onEliminarTodos = vm::eliminarTodosTiempos,
                    )

                    AppTab.ESTADISTICAS -> EstadisticasScreen(
                        tiempos = state.sesionActual.tiempos,
                        nombreSesion = state.sesionActual.nombre,
                    )

                    AppTab.SESIONES -> SesionesScreen(
                        sesiones = state.sesiones,
                        idSesionActual = state.sesionActual.id,
                        onSeleccionar = vm::seleccionarSesion,
                        onCrear = vm::crearSesion,
                        onEliminar = vm::borrarSesion,
                    )

                    AppTab.AJUSTES -> AjustesScreen(
                        ajustes = state.ajustes,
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
                        onPrecision = vm::setPrecision,
                        onVibracion = vm::setVibracion,
                        onSincronizarNube = vm::setSincronizarNube,
                        onRestablecer = vm::restablecerAjustes,
                    )
                }
            }

            AnimatedVisibility(
                visible = !state.timerState.estaCorriendo,
                enter = fadeIn() + slideInVertically { it },
                exit = fadeOut() + slideOutVertically { it },
            ) {
                BrutalBottomBar(
                    selectedTab = tabActual,
                    onSelect = { tabActual = it },
                )
            }
        }
    }
}

@Preview(showBackground = true, heightDp = 820)
@Composable
fun AppBrutalClaroPreview() {
    val sampleState = RubikUiState(
        sesiones = PreviewSampleData.sesionesDemo,
        idSesionActual = PreviewSampleData.sesionesDemo.first().id,
        scrambleActual = "R U2 F' D L2 B R' U D2 F2 L' B2 U R2 D'",
        idTiempoMostrado = PreviewSampleData.tiemposDemo.last().id,
        ajustes = AjustesConfig(temaDelSistema = false, temaElegido = TemaApp.CLARO),
    )
    TimeCuberTheme(TemaApp.CLARO) {
        Column(modifier = Modifier.fillMaxSize().background(TemaApp.CLARO.fondo)) {
            Box(modifier = Modifier.weight(1f)) {
                CronometroScreen(
                    state = sampleState,
                    onIniciar = {},
                    onDetener = {},
                    onBorrarUltimo = {},
                    onNuevoScramble = {},
                    onPenalizarUltimo = {},
                )
            }
            BrutalBottomBar(selectedTab = AppTab.CRONOMETRO, onSelect = {})
        }
    }
}

@Preview(showBackground = true, heightDp = 820)
@Composable
fun AppBrutalOscuroPreview() {
    val sampleState = RubikUiState(
        sesiones = PreviewSampleData.sesionesDemo,
        idSesionActual = PreviewSampleData.sesionesDemo.first().id,
        scrambleActual = "F2 D' L2 U R2 F2 U2 L2 D' B' L D R' U' F",
        idTiempoMostrado = PreviewSampleData.tiemposDemo.last().id,
        ajustes = AjustesConfig(temaDelSistema = false, temaElegido = TemaApp.OSCURO),
    )
    TimeCuberTheme(TemaApp.OSCURO) {
        Column(modifier = Modifier.fillMaxSize().background(TemaApp.OSCURO.fondo)) {
            Box(modifier = Modifier.weight(1f)) {
                CronometroScreen(
                    state = sampleState,
                    onIniciar = {},
                    onDetener = {},
                    onBorrarUltimo = {},
                    onNuevoScramble = {},
                    onPenalizarUltimo = {},
                )
            }
            BrutalBottomBar(selectedTab = AppTab.CRONOMETRO, onSelect = {})
        }
    }
}
