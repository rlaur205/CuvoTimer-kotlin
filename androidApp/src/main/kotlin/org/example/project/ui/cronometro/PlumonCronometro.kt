package org.example.project.ui.cronometro

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.R
import org.example.project.domain.avg
import org.example.project.domain.formatoPromedio
import org.example.project.domain.tiempoCompactoCronometro
import org.example.project.domain.mediaTotal
import org.example.project.domain.mejorTiempo
import org.example.project.domain.mo3
import org.example.project.domain.peorTiempo
import org.example.project.model.AjustesConfig
import org.example.project.model.PenalizacionTiempo
import org.example.project.platform.textoApp
import org.example.project.theme.LocalTemaApp
import org.example.project.theme.familiaTitulos
import org.example.project.theme.colorMasDos
import org.example.project.ui.components.AdaptiveIconButton
import org.example.project.ui.components.MotionSpecs
import org.example.project.ui.plumon.marcoPlumon
import org.example.project.ui.plumon.circuloPlumon
import org.example.project.ui.plumon.trazoPlumon
import org.example.project.ui.icons.AppIcons
import org.example.project.viewmodel.EstadoScramble
import org.example.project.viewmodel.RubikUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PlumonCronometro(
    state: RubikUiState,
    onIniciarInspeccion: () -> Unit,
    onIniciar: () -> Unit,
    onDetener: () -> Unit,
    onBorrarUltimo: (String) -> Unit,
    onNuevoScramble: () -> Unit,
    onCompetencia: () -> Unit,
    modifier: Modifier,
    dockBottomPadding: Dp,
) {
    val tema = LocalTemaApp.current
    val ajustes = state.ajustes
    val sesion = state.sesionActual
    val enCurso = state.timerState.enCurso
    val listo = state.estadoScramble == EstadoScramble.LISTO && state.scrambleActual.isNotBlank()
    var borrarId by remember { mutableStateOf<String?>(null) }
    var expandido by remember { mutableStateOf(false) }
    val estadoResumen = if (expandido) textoApp(R.string.timer_a11y_expanded, "Expandido") else textoApp(R.string.timer_a11y_collapsed, "Contraído")
    val shape = RoundedCornerShape(18.dp)
    val density = LocalDensity.current
    var huecoDigitos by remember { mutableStateOf<Rect?>(null) }
    var origenY by remember { mutableFloatStateOf(0f) }
    BoxWithConstraints(modifier.fillMaxSize().background(tema.fondo)
        .onGloballyPositioned { origenY = it.positionInRoot().y }) {
        val resumenDesplazable = cronometroEnDosColumnas() || maxHeight < 560.dp
        val altoResumen = maxHeight * if (resumenDesplazable) .32f else .40f
        val hueco = huecoDigitos?.takeIf { resumenDesplazable && !enCurso && it.height > 0f }
        val desplazamientoDisponible = hueco?.let {
            with(density) { (it.center.y - origenY).toDp() } - maxHeight / 2
        }
        TimerArea(
            timerState = state.timerState,
            inspeccion15s = ajustes.inspeccion15s,
            precision = ajustes.precision,
            vibracion = ajustes.vibracion,
            ocultarTiempoCorriendo = ajustes.ocultarTiempoCorriendo,
            mantenerParaIniciar = ajustes.mantenerParaIniciar,
            tiempoEspera = AjustesConfig.esperaValida(ajustes.tiempoEspera),

            tamanoTimer = AjustesConfig.tamanoTimerValido(ajustes.tamanoTimer),
            fuenteTimer = ajustes.fuenteTimer,
            resultadoEnReposo = state.resultadoCronometro,
            onIniciarInspeccion = onIniciarInspeccion,
            onIniciar = onIniciar,
            onDetener = onDetener,
            marcaInspeccionExterna = state.marcaInspeccion,
            marcaResolucionExterna = state.marcaResolucion,
            gestosHabilitados = listo || state.timerState.estaCorriendo,
            desplazamientoDigitos = desplazamientoDisponible ?: if (enCurso) 0.dp else -(dockBottomPadding / 2 + 29.dp),
            elevacionPorMetricas = when {
                !expandido -> 0.dp
                resumenDesplazable -> 8.dp
                else -> 24.dp
            },
            altoDigitos = hueco?.let { with(density) { it.height.toDp() } },
            mostrarRecordPersonal = state.resultadoCronometro?.id?.let { it == mejorTiempo(sesion.tiempos)?.id } == true,
            modifier = Modifier.fillMaxSize(),
        )
        if (!enCurso) {
            Column(Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 18.dp)) {
                Row(Modifier.fillMaxWidth().padding(top = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    BotonPlumon(AppIcons.Trophy, textoApp(R.string.practica_competir_42506, "Competir"), onCompetencia, color = tema.texto)
                    Spacer(Modifier.width(10.dp))
                    Box(Modifier.size(6.dp, 26.dp).trazoPlumon(tema.acento, 3.2.dp, vertical = true))
                    Spacer(Modifier.width(8.dp))
                    Column(Modifier.weight(1f)) {
                        Text(sesion.categoria, fontFamily = tema.familiaTitulos, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = tema.texto, maxLines = 1, overflow = TextOverflow.Ellipsis, lineHeight = 22.sp)
                        if (!sesion.nombre.equals(sesion.categoria, ignoreCase = true)) {
                            Text(sesion.nombre, fontSize = 12.sp, lineHeight = 14.sp, color = tema.textoSecundario, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    if (sesion.tiempos.isNotEmpty()) {
                        BotonPlumon(AppIcons.Trash, textoApp(R.string.practica_eliminar_ultimo_tiempo_fcddd, "Eliminar último tiempo"), { borrarId = sesion.tiempos.lastOrNull()?.id }, color = tema.colorPeligro)
                        Spacer(Modifier.width(8.dp))
                    }
                    DiagramaAnclado(state, listo) { abrir ->
                        BotonPlumon(AppIcons.CubeDiagram, textoApp(R.string.practica_ver_diagrama_f8752, "Ver diagrama"), abrir, listo, tema.texto)
                    }
                }
                if (ajustes.mostrarScramble || !listo) {
                    Box(Modifier.fillMaxWidth().padding(top = 12.dp).background(tema.fondo, shape).marcoPlumon(tema.texto, 3.4.dp, 16.dp).padding(horizontal = 18.dp, vertical = 14.dp), contentAlignment = Alignment.Center) {
                        MezclaDiseno(state, onNuevoScramble)
                    }
                } else if (sesion.tiempos.isNotEmpty()) {
                    RecientesPlumon(state, Modifier.padding(top = 20.dp))
                }
                Spacer(Modifier.weight(1f).fillMaxWidth()
                    .onGloballyPositioned { huecoDigitos = it.boundsInRoot() })
                if (ajustes.mostrarScramble && sesion.tiempos.isNotEmpty()) {
                    RecientesPlumon(state)
                }
                val metricas = listOf(
                    textoApp(R.string.practica_solves_a3b22, "Solves") to sesion.tiempos.size.toString(),
                    textoApp(R.string.practica_media_3b563, "Media") to formatoPromedio(mediaTotal(sesion.tiempos)),
                    textoApp(R.string.practica_mejor_d802d, "Mejor") to (mejorTiempo(sesion.tiempos)?.texto(false) ?: "—"),
                    textoApp(R.string.practica_peor_ea991, "Peor") to (peorTiempo(sesion.tiempos)?.texto(false) ?: "—"),
                )
                Column(Modifier.fillMaxWidth().padding(top = 8.dp).background(tema.fondo, shape).marcoPlumon(tema.texto, 3.6.dp, 18.dp).clip(shape).semantics { stateDescription = estadoResumen }.clickable { expandido = !expandido }
                    .then(if (resumenDesplazable) Modifier.heightIn(max = altoResumen)
                        .animateContentSize(MotionSpecs.smoothSpring())
                        .verticalScroll(rememberScrollState()) else Modifier)
                    .padding(horizontal = 10.dp, vertical = 14.dp)) {
                    FilaMetricasPlumon(metricas)
                    if (expandido) {
                        Box(Modifier.fillMaxWidth().height(8.dp).trazoPlumon(tema.linea, 1.5.dp))
                        FilaMetricasPlumon(listOf(
                            "Mo3" to formatoPromedio(mo3(sesion.tiempos)),
                            "Ao5" to formatoPromedio(avg(sesion.tiempos, 5)),
                            "Ao12" to formatoPromedio(avg(sesion.tiempos, 12)),
                            "Ao50" to formatoPromedio(avg(sesion.tiempos, 50)),
                        ), promedios = true)
                    }
                }
                Spacer(Modifier.navigationBarsPadding().height(dockBottomPadding + 1.dp))
            }
        }
    }
    val idPorBorrar = borrarId
    if (idPorBorrar != null) AlertDialog(
        onDismissRequest = { borrarId = null },
        title = { Text(textoApp(R.string.practica_eliminar_ultimo_tiempo_fcddd, "Eliminar último tiempo")) },
        confirmButton = { TextButton(onClick = { borrarId = null; onBorrarUltimo(idPorBorrar) }) { Text(textoApp(R.string.practica_eliminar_5b5c9, "Eliminar")) } },
        dismissButton = { TextButton(onClick = { borrarId = null }) { Text(textoApp(R.string.practica_cancelar_84760, "Cancelar")) } },
    )
}

@Composable
private fun BotonPlumon(icono: androidx.compose.ui.graphics.vector.ImageVector, descripcion: String, accion: () -> Unit, habilitado: Boolean = true, color: androidx.compose.ui.graphics.Color? = null) {
    val tema = LocalTemaApp.current
    AdaptiveIconButton(icono, descripcion, accion, enabled = habilitado, tint = color ?: tema.texto,
        modifier = Modifier.size(46.dp).background(tema.fondo, RoundedCornerShape(12.dp)).marcoPlumon(color ?: tema.texto, 3.1.dp, 12.dp))
}

@Composable
private fun RecientesPlumon(state: RubikUiState, modifier: Modifier = Modifier) {
    val tema = LocalTemaApp.current
    val tiempos = state.sesionActual.tiempos.takeLast(5)
    val desplazable = recientesDesplazables()
    val tamanoTexto = 21f
    val altoSeparador = with(LocalDensity.current) { (tamanoTexto * 1.06f).sp.toDp() }
    val colorSeparador = tema.linea.copy(alpha = tema.linea.alpha * 0.975f)
    val (mejor, peor) = remember(tiempos) { identificarMejorYPeorRecientes(tiempos) }
    Row(
        modifier.fillMaxWidth().then(if (desplazable) Modifier.horizontalScroll(rememberScrollState()) else Modifier).padding(vertical = 7.dp),
        horizontalArrangement = Arrangement.spacedBy(.5.dp),
    ) {
        tiempos.asReversed().forEachIndexed { indice, tiempo ->
            if (indice > 0) {
                Box(
                    Modifier.padding(top = 7.dp).width(3.dp).height(altoSeparador)
                        .trazoPlumon(colorSeparador, 1.15.dp, vertical = true),
                )
            }

            val esMejor = tiempo.id in mejor
            val esPeor = tiempo.id in peor && tiempo.penalizacion != PenalizacionTiempo.MAS_DOS
            val color = when {
                tiempo.penalizacion == PenalizacionTiempo.DNF -> tema.colorPeligro
                tiempo.penalizacion == PenalizacionTiempo.MAS_DOS -> tema.colorMasDos
                esMejor -> tema.colorMejor
                esPeor -> tema.colorPeligro
                else -> tema.texto
            }
            val etiqueta = tiempo.texto(largo = true)
            val estado = when {
                esMejor -> textoApp(R.string.practica_mejor_d802d, "Mejor")
                esPeor -> textoApp(R.string.practica_peor_ea991, "Peor")
                else -> null
            }
            Column(
                modifier = (if (desplazable) Modifier.width(110.dp) else Modifier.weight(1f)).clearAndSetSemantics {
                    contentDescription = etiqueta
                    if (estado != null) stateDescription = estado
                },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                val texto = when (tiempo.penalizacion) {
                    PenalizacionTiempo.DNF -> "×DNF"
                    PenalizacionTiempo.MAS_DOS -> tiempo.texto(false).removeSuffix("+")
                    else -> tiempo.texto(false)
                }
                TextoAjustado(
                    text = tiempoCompactoCronometro(texto),
                    modifier = Modifier.then(if (esMejor) Modifier.circuloPlumon(tema.colorMejor, 2.4.dp) else Modifier)
                        .padding(horizontal = if (esMejor) 6.dp else 3.dp, vertical = 5.dp),
                    fontFamily = tema.familiaTitulos,
                    fontWeight = FontWeight.Bold,
                    fontSize = tamanoTexto,
                    lineHeight = 23.sp,
                    ocupaAncho = false,
                    color = color,
                )
                if (esPeor) {
                    Box(Modifier.size(28.dp, 4.dp).trazoPlumon(tema.colorPeligro, 2.8.dp))
                }
                if (tiempo.penalizacion == PenalizacionTiempo.MAS_DOS) {
                    Text("+2", color = color, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun FilaMetricasPlumon(metricas: List<Pair<String, String>>, promedios: Boolean = false) {
    val tema = LocalTemaApp.current
    val escala = escalaMetricasCronometro()
    val textoGrande = cronometroEnDosColumnas()
    val filas = if (textoGrande) metricas.chunked(2) else listOf(metricas)
    Column {
        filas.forEach { fila ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                fila.forEach { (titulo, valor) ->
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(titulo, color = tema.textoSecundario, fontSize = 11.5.sp, lineHeight = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                        Text(tiempoCompactoCronometro(valor), fontFamily = tema.familiaTitulos, fontWeight = FontWeight.Bold,
                            color = if (valor == "—") tema.textoTerciario else if (promedios) tema.acento else when (titulo) {
                                textoApp(R.string.practica_media_3b563, "Media") -> tema.acento
                                textoApp(R.string.practica_mejor_d802d, "Mejor") -> tema.colorMejor
                                textoApp(R.string.practica_peor_ea991, "Peor") -> tema.colorPeligro
                                else -> tema.texto
                            }, fontSize = (21f * escala).sp, lineHeight = (25f * escala).sp, maxLines = 1)
                    }
                }
            }
        }
    }
}
