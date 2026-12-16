package org.example.project.ui.cronometro

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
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
import org.example.project.ui.icons.AppIcons
import org.example.project.viewmodel.EstadoScramble
import org.example.project.viewmodel.RubikUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun HorizonteCronometro(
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
    val shape = RoundedCornerShape(10.dp)
    val density = LocalDensity.current
    var huecoDigitos by remember { mutableStateOf<Rect?>(null) }
    var origenY by remember { mutableFloatStateOf(0f) }
    BoxWithConstraints(modifier.fillMaxSize()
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
            desplazamientoDigitos = desplazamientoDisponible ?: (-24).dp,
            elevacionPorMetricas = when {
                !expandido -> 0.dp
                resumenDesplazable -> 8.dp
                else -> 24.dp
            },
            altoDigitos = hueco?.let { with(density) { it.height.toDp() } },
            mostrarRecordPersonal = state.resultadoCronometro?.id?.let {
                it == mejorTiempo(sesion.tiempos)?.id
            } == true,
            destacarResultado = state.resultadoCronometro != null,
            modifier = Modifier.fillMaxSize(),
        )
        if (!enCurso) {
            Column(Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 18.dp)) {
                Row(Modifier.fillMaxWidth().padding(top = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    BotonHorizonte(AppIcons.Trophy, textoApp(R.string.practica_competir_42506, "Competir"), onCompetencia, color = if (tema.esOscuro) androidx.compose.ui.graphics.Color(0xFFFFC75F) else androidx.compose.ui.graphics.Color(0xFF9A4D00))
                    Spacer(Modifier.width(10.dp))
                    Box(Modifier.width(3.dp).height(24.dp).background(Brush.verticalGradient(listOf(tema.acento, if (tema.esOscuro) Color(0xFFFFC75F) else Color(0xFF9A4D00))), RoundedCornerShape(3.dp)))
                    Spacer(Modifier.width(8.dp))
                    Column(Modifier.weight(1f)) {
                        Text(sesion.categoria, fontFamily = tema.familiaTitulos, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = tema.texto, maxLines = 1, overflow = TextOverflow.Ellipsis, lineHeight = 22.sp)
                        if (!sesion.nombre.equals(sesion.categoria, ignoreCase = true)) {
                            Text(sesion.nombre, fontSize = 12.sp, lineHeight = 14.sp, color = tema.textoSecundario, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    if (sesion.tiempos.isNotEmpty()) {
                        BotonHorizonte(AppIcons.Trash, textoApp(R.string.practica_eliminar_ultimo_tiempo_fcddd, "Eliminar último tiempo"), { borrarId = sesion.tiempos.lastOrNull()?.id })
                        Spacer(Modifier.width(8.dp))
                    }
                    DiagramaAnclado(state, listo) { abrir ->
                        BotonHorizonte(AppIcons.CubeDiagram, textoApp(R.string.practica_ver_diagrama_f8752, "Ver diagrama"), abrir, listo, if (tema.esOscuro) androidx.compose.ui.graphics.Color(0xFFD2C4FF) else androidx.compose.ui.graphics.Color(0xFF4D3494))
                    }
                }
                if (ajustes.mostrarScramble || !listo) {
                    Box(Modifier.fillMaxWidth().padding(top = 14.dp).clip(shape).background(tema.superficie.copy(alpha = .92f)).border(1.dp, tema.linea, shape).padding(horizontal = 14.dp, vertical = 9.dp), contentAlignment = Alignment.Center) {
                        MezclaDiseno(state, onNuevoScramble)
                    }
                } else if (sesion.tiempos.isNotEmpty()) {
                    RecientesHorizonte(state, Modifier.padding(top = 26.dp))
                }
                Spacer(Modifier.weight(1f).fillMaxWidth()
                    .onGloballyPositioned { huecoDigitos = it.boundsInRoot() })
                if (ajustes.mostrarScramble && sesion.tiempos.isNotEmpty()) {
                    RecientesHorizonte(state)
                }
                val metricas = listOf(
                    textoApp(R.string.practica_solves_a3b22, "Solves") to sesion.tiempos.size.toString(),
                    textoApp(R.string.practica_media_3b563, "Media") to formatoPromedio(mediaTotal(sesion.tiempos)),
                    textoApp(R.string.practica_mejor_d802d, "Mejor") to (mejorTiempo(sesion.tiempos)?.texto(false) ?: "—"),
                    textoApp(R.string.practica_peor_ea991, "Peor") to (peorTiempo(sesion.tiempos)?.texto(false) ?: "—"),
                )
                Column(Modifier.fillMaxWidth().padding(top = 8.dp).clip(shape).background(tema.superficie.copy(alpha = .94f)).border(1.dp, tema.linea, shape).semantics { stateDescription = estadoResumen }.clickable { expandido = !expandido }.then(if (resumenDesplazable) Modifier.heightIn(max = altoResumen)
                        .animateContentSize(MotionSpecs.smoothSpring())
                        .verticalScroll(rememberScrollState()) else Modifier)) {
                    Box(Modifier.fillMaxWidth().height(2.dp).background(Brush.horizontalGradient(
                        if (tema.esOscuro) listOf(Color(0xFFFF8DA6), Color(0xFFFFC75F), Color(0xFFD2C4FF))
                        else listOf(Color(0xFFB03252), Color(0xFF9A4D00), Color(0xFF4D3494)),
                    )))
                    Spacer(Modifier.height(9.dp))
                    FilaMetricasHorizonte(metricas)
                    if (expandido) FilaMetricasHorizonte(listOf(
                        "Mo3" to formatoPromedio(mo3(sesion.tiempos)),
                        "Ao5" to formatoPromedio(avg(sesion.tiempos, 5)),
                        "Ao12" to formatoPromedio(avg(sesion.tiempos, 12)),
                        "Ao50" to formatoPromedio(avg(sesion.tiempos, 50)),
                    ))
                    Spacer(Modifier.height(8.dp))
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
private fun BotonHorizonte(icono: androidx.compose.ui.graphics.vector.ImageVector, descripcion: String, accion: () -> Unit, habilitado: Boolean = true, color: androidx.compose.ui.graphics.Color? = null) {
    val tema = LocalTemaApp.current
    val forma = RoundedCornerShape(10.dp)
    AdaptiveIconButton(icono, descripcion, accion, enabled = habilitado, tint = color ?: tema.acento,
        modifier = Modifier.clip(forma).background(tema.superficie.copy(alpha = .95f)).border(1.dp, (color ?: tema.acento).copy(alpha = .5f), forma))
}

@Composable
private fun RecientesHorizonte(state: RubikUiState, modifier: Modifier = Modifier) {
    val tema = LocalTemaApp.current
    val tiempos = state.sesionActual.tiempos.takeLast(5)
    val (mejor, peor) = remember(tiempos) { identificarMejorYPeorRecientes(tiempos) }
    val desplazable = recientesDesplazables()
    Row(modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(tema.superficie.copy(alpha = .94f)).border(1.dp, tema.linea, RoundedCornerShape(10.dp)).then(if (desplazable) Modifier.horizontalScroll(rememberScrollState()) else Modifier).height(IntrinsicSize.Min), horizontalArrangement = Arrangement.SpaceEvenly) {
        tiempos.asReversed().forEachIndexed { index, tiempo ->
            if (index > 0) SeparadorVerticalHorizonte()
            val espacio = if (desplazable) Modifier.width(110.dp) else Modifier.weight(1f)
            TextoAjustado(
                text = tiempoCompactoCronometro(tiempo.texto(false)),
                modifier = espacio.padding(horizontal = if (desplazable) 8.dp else 2.dp, vertical = 5.dp),
                fontFamily = tema.familiaTitulos, fontWeight = FontWeight.SemiBold, fontSize = 19f, lineHeight = 22.sp,
                color = when {
                    tiempo.penalizacion == PenalizacionTiempo.DNF -> tema.colorPeligro
                    tiempo.penalizacion == PenalizacionTiempo.MAS_DOS -> tema.colorMasDos
                    tiempo.id in mejor -> tema.colorMejor
                    tiempo.id in peor -> tema.colorPeligro
                    else -> tema.texto
                })
        }
    }
}

@Composable
private fun FilaMetricasHorizonte(metricas: List<Pair<String, String>>) {
    val tema = LocalTemaApp.current
    val escala = escalaMetricasCronometro()
    val filas = if (cronometroEnDosColumnas()) metricas.chunked(2) else listOf(metricas)
    Column {
      filas.forEach { fila ->
       Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.SpaceEvenly) {
        fila.forEachIndexed { index, (titulo, valor) ->
            if (index > 0) SeparadorVerticalHorizonte()
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(titulo.uppercase(), color = tema.textoSecundario, fontSize = 11.5.sp, lineHeight = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                Text(tiempoCompactoCronometro(valor), fontFamily = tema.familiaTitulos, fontWeight = FontWeight.Bold,
                    color = when (titulo) {
                        textoApp(R.string.practica_media_3b563, "Media") -> tema.acento
                        textoApp(R.string.practica_mejor_d802d, "Mejor") -> tema.colorMejor
                        else -> tema.texto
                    }, fontSize = (21f * escala).sp, lineHeight = (24f * escala).sp, maxLines = 1)
            }
        }
       }
      }
    }
}

@Composable
private fun SeparadorVerticalHorizonte() {
    val oscuro = LocalTemaApp.current.esOscuro
    val color = if (oscuro) androidx.compose.ui.graphics.Color(0xFFC9C4FF).copy(alpha = 0.14f)
        else androidx.compose.ui.graphics.Color(0xFF2F234A).copy(alpha = 0.15f)
    Box(Modifier.fillMaxHeight().padding(vertical = 7.dp).width(1.dp).background(color))
}
