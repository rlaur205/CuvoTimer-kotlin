package org.example.project.ui.tiempos

import org.example.project.ui.plumon.marcoPlumon
import org.example.project.ui.plumon.divisorPlumon
import org.example.project.ui.plumon.trazoPlumon

import org.example.project.R
import org.example.project.platform.textoApp

import android.widget.Toast

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import org.example.project.model.FuenteTimerAjuste
import org.example.project.model.PenalizacionTiempo
import org.example.project.model.Tiempo
import org.example.project.platform.fechaHistorial
import org.example.project.theme.LocalModoRetro
import org.example.project.theme.LocalMonoFont
import org.example.project.theme.familiaTitulos
import org.example.project.theme.estiloCronometro
import org.example.project.theme.colorMasDos
import org.example.project.theme.LocalTemaApp
import org.example.project.theme.TemaApp
import org.example.project.theme.TemaVisual
import org.example.project.ui.compartir.compartirImagenTiempo
import org.example.project.ui.components.AdaptiveCard
import org.example.project.ui.components.AdaptiveIconButton
import org.example.project.ui.components.AdaptiveSectionHeader
import org.example.project.ui.components.BrutalCard
import org.example.project.ui.components.BrutalPillTag
import org.example.project.ui.components.MotionSpecs
import org.example.project.ui.components.PreviewSampleData
import org.example.project.ui.components.TimeCuberTheme
import org.example.project.ui.components.rememberBrutalPressOffset
import org.example.project.ui.components.tactilePressScale
import org.example.project.ui.horizonte.fondoHorizonte
import org.example.project.ui.icons.AppIcons
import org.example.project.ui.icons.ScrambleDiagramaCanvas

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TiempoDetalleSheet(
    tiempo: Tiempo,
    categoria: String,
    onAplicarPenalizacion: (PenalizacionTiempo) -> Unit = {},
    onEliminar: () -> Unit = {},
    onDismiss: () -> Unit,
    soloLectura: Boolean = false,
    fuenteTimer: FuenteTimerAjuste = FuenteTimerAjuste.PREDETERMINADO,
) {
    val tema = LocalTemaApp.current
    val retro = LocalModoRetro.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = tema.fondo,
        contentColor = tema.texto,
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
        dragHandle = {
            BottomSheetDefaults.DragHandle(
                color = if (retro) tema.bordeBrutal.copy(alpha = 0.45f) else tema.textoSecundario.copy(alpha = 0.35f),
            )
        },
    ) {
        TiempoDetalleContent(
            tiempo = tiempo,
            fuenteTimer = fuenteTimer,
            categoria = categoria,
            onAplicarPenalizacion = onAplicarPenalizacion,
            onEliminar = onEliminar,
            soloLectura = soloLectura,
            onCerrar = onDismiss,
        )
    }
}

@Composable
fun TiempoDetalleContent(
    tiempo: Tiempo,
    categoria: String,
    onAplicarPenalizacion: (PenalizacionTiempo) -> Unit = {},
    onEliminar: () -> Unit = {},
    soloLectura: Boolean = false,
    modifier: Modifier = Modifier,
    onCerrar: (() -> Unit)? = null,
    fuenteTimer: FuenteTimerAjuste = FuenteTimerAjuste.PREDETERMINADO,
) {
    val tema = LocalTemaApp.current
    val retro = LocalModoRetro.current
    val contexto = LocalContext.current
    val scope = rememberCoroutineScope()
    var compartiendo by remember(tiempo.id) { mutableStateOf(false) }
    val compartir: () -> Unit = {
        if (!compartiendo) {
            compartiendo = true
            scope.launch {
                try {
                    compartirImagenTiempo(contexto, tiempo, categoria, tema, fuenteTimer)
                } catch (cancelada: CancellationException) {
                    throw cancelada
                } catch (_: Exception) {
                    Toast.makeText(contexto, textoApp(R.string.practica_no_se_pudo_compartir_el_tiempo_intentalo_de_nuevo_d7455, "No se pudo compartir el tiempo. Inténtalo de nuevo."), Toast.LENGTH_LONG).show()
                } finally {
                    compartiendo = false
                }
            }
        }
    }

    if (retro) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(top = 2.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = compartir, enabled = !compartiendo) {
                    Text(textoApp(R.string.practica_compartir_fba5b, "Compartir"), color = tema.texto, fontWeight = FontWeight.Bold)
                }
            }
            val heroBg by animateColorAsState(
                targetValue = when (tiempo.penalizacion) {
                    PenalizacionTiempo.DNF -> tema.retroCoral
                    PenalizacionTiempo.MAS_DOS -> tema.retroAmarillo
                    PenalizacionTiempo.NINGUNA -> tema.retroAmarillo
                },
                animationSpec = MotionSpecs.colorTween(),
            )
            BrutalCard(radius = 20.dp, containerColor = heroBg) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    AnimatedContent(
                        targetState = tiempo.texto(largo = true),
                        transitionSpec = {
                            (fadeIn(tween(180)) + scaleIn(initialScale = 0.9f, animationSpec = MotionSpecs.bouncySpring()))
                                .togetherWith(fadeOut(tween(120)) + scaleOut(targetScale = 0.94f))
                        },
                        label = "detalleTimeTextRetro",
                    ) { formatted ->
                        Text(
                            text = formatted,
                            style = TextStyle(
                                fontFamily = LocalMonoFont.current,
                                fontSize = 36.sp,
                                fontWeight = FontWeight.Black,
                                fontFeatureSettings = "tnum",
                            ),
                            color = tema.retroTintaOscura,
                        )
                    }
                    Text(
                        text = fechaHistorial(tiempo.fechaEpochMillis),
                        fontFamily = LocalMonoFont.current,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = tema.retroTintaOscura.copy(alpha = 0.85f),
                    )
                }
            }

            if (tiempo.scramble.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    BrutalPillTag(
                        texto = textoApp(R.string.practica_scramble_aaead, "SCRAMBLE"),
                        containerColor = tema.retroLila,
                        textColor = tema.retroTintaOscura,
                    )
                    BrutalCard(radius = 20.dp, containerColor = tema.superficie) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            SelectionContainer {
                                Text(
                                    text = tiempo.scramble,
                                    fontFamily = LocalMonoFont.current,
                                    fontSize = 16.2.sp,
                                    fontWeight = FontWeight.Bold,
                                    lineHeight = 24.sp,
                                    color = tema.texto,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                            ScrambleDiagramaCanvas(
                                scramble = tiempo.scramble,
                                categoria = categoria,
                                modifier = Modifier.fillMaxWidth().height(190.dp),
                            )
                        }
                    }
                }
            }

            if (!soloLectura) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    BrutalPillTag(
                        texto = textoApp(R.string.practica_penalizacion_79dfc, "PENALIZACIÓN"),
                        containerColor = tema.retroMenta,
                        textColor = tema.retroTintaOscura,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        BrutalCard(
                            radius = 20.dp,
                            containerColor = tema.superficie,
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                listOf(
                                    PenalizacionTiempo.DNF,
                                    PenalizacionTiempo.MAS_DOS,
                                    PenalizacionTiempo.NINGUNA,
                                ).forEach { pen ->
                                    val selected = tiempo.penalizacion == pen
                                    val btnBg by animateColorAsState(
                                        targetValue = when {
                                            selected && pen == PenalizacionTiempo.DNF -> tema.retroCoral
                                            selected && pen == PenalizacionTiempo.MAS_DOS -> tema.retroAmarillo
                                            selected -> tema.retroLima
                                            else -> tema.superficie
                                        },
                                        animationSpec = MotionSpecs.colorTween(),
                                    )
                                    val btnFg = if (selected) tema.retroTintaOscura else tema.texto
                                    val shape = RoundedCornerShape(13.dp)
                                    val src = remember { MutableInteractionSource() }
                                    val (px, py) = rememberBrutalPressOffset(src, 1.5.dp, 2.dp)
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(end = 1.5.dp, bottom = 2.dp)
                                            .drawBehind {
                                                val r = 13.dp.toPx()
                                                drawRoundRect(
                                                    color = tema.sombraBrutal,
                                                    topLeft = Offset(1.5.dp.toPx(), 2.dp.toPx()),
                                                    size = size,
                                                    cornerRadius = CornerRadius(r, r),
                                                )
                                            },
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .offset(x = px, y = py)
                                                .height(46.dp)
                                                .clip(shape)
                                                .background(btnBg)
                                                .border(1.6.dp, tema.bordeBrutal, shape)
                                                .clickable(interactionSource = src, indication = null, enabled = !tiempo.esDnfDeInspeccion) {
                                                    onAplicarPenalizacion(pen)
                                                },
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            when (pen) {
                                                PenalizacionTiempo.DNF -> Text("DNF", fontFamily = LocalMonoFont.current, color = btnFg, fontSize = 14.sp, fontWeight = FontWeight.Black)
                                                PenalizacionTiempo.MAS_DOS -> Text("+2", fontFamily = LocalMonoFont.current, color = btnFg, fontSize = 14.sp, fontWeight = FontWeight.Black)
                                                PenalizacionTiempo.NINGUNA -> Icon(AppIcons.Check, textoApp(R.string.practica_sin_penalizacion_5df5d, "Sin penalización"), tint = btnFg, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Botón de papelera fuera del marco de penalización, alineado arriba y abajo con él
                        val delSrc = remember { MutableInteractionSource() }
                        val (dx, dy) = rememberBrutalPressOffset(delSrc, 2.dp, 3.5.dp)
                        val delShape = RoundedCornerShape(20.dp)
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .width(66.dp)
                                .padding(end = 2.dp, bottom = 3.5.dp)
                                .drawBehind {
                                    val r = 20.dp.toPx()
                                    drawRoundRect(
                                        color = tema.sombraBrutal,
                                        topLeft = Offset(2.dp.toPx(), 3.5.dp.toPx()),
                                        size = size,
                                        cornerRadius = CornerRadius(r, r),
                                    )
                                },
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .fillMaxHeight()
                                    .offset(x = dx, y = dy)
                                    .clip(delShape)
                                    .background(tema.retroCoral)
                                    .border(1.7.dp, tema.bordeBrutal, delShape)
                                    .clickable(interactionSource = delSrc, indication = null, onClick = onEliminar),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = AppIcons.Trash,
                                    contentDescription = textoApp(R.string.practica_eliminar_tiempo_b9cf2, "Eliminar tiempo"),
                                    tint = tema.retroTintaOscura,
                                    modifier = Modifier.size(31.5.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
        return
    }

    if (tema.esPlumon || tema.esHorizonte) {
        TiempoDetalleIlustrado(
            tiempo, categoria, fuenteTimer, compartir, compartiendo, onAplicarPenalizacion,
            onEliminar, onCerrar, soloLectura, modifier,
        )
        return
    }

    // Modo Clásico
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 2.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                val valorColor by animateColorAsState(
                    targetValue = when (tiempo.penalizacion) {
                        PenalizacionTiempo.DNF -> tema.colorPeligro
                        PenalizacionTiempo.MAS_DOS -> tema.acento
                        PenalizacionTiempo.NINGUNA -> tema.texto
                    },
                    animationSpec = MotionSpecs.colorTween(),
                )
                AnimatedContent(
                    targetState = tiempo.texto(largo = true),
                    transitionSpec = {
                        (fadeIn(tween(180)) + scaleIn(initialScale = 0.9f, animationSpec = MotionSpecs.bouncySpring()))
                            .togetherWith(fadeOut(tween(120)) + scaleOut(targetScale = 0.94f))
                    },
                    label = "detalleTimeText",
                ) { formatted ->
                    Text(
                        text = formatted,
                        style = TextStyle(
                            fontSize = 36.sp,
                            fontFamily = tema.familiaTitulos,
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum",
                            letterSpacing = (-1).sp,
                        ),
                        color = valorColor,
                    )
                }
                Text(
                    text = fechaHistorial(tiempo.fechaEpochMillis),
                    color = tema.textoSecundario,
                    fontSize = 14.sp,
                )
            }
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(tema.acento.copy(alpha = 0.12f))
                    .clickable(enabled = !compartiendo, onClick = compartir),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    AppIcons.Share,
                    contentDescription = textoApp(R.string.practica_compartir_fba5b, "Compartir"),
                    tint = tema.acento,
                    modifier = Modifier.size(22.dp),
                )
            }
        }

        if (tiempo.scramble.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    textoApp(R.string.practica_scramble_8a789, "Scramble"),
                    color = tema.texto,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                SelectionContainer {
                    Text(
                        text = tiempo.scramble,
                        fontFamily = LocalMonoFont.current,
                        fontSize = 17.sp,
                        lineHeight = 25.sp,
                        color = tema.texto,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            ScrambleDiagramaCanvas(
                scramble = tiempo.scramble,
                categoria = categoria,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .padding(12.dp),
            )
        }

        if (!soloLectura) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(tema.texto.copy(alpha = if (tema.esOscuro) 0.16f else 0.08f))
                        .padding(2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    listOf(PenalizacionTiempo.DNF, PenalizacionTiempo.MAS_DOS, PenalizacionTiempo.NINGUNA).forEach { pen ->
                        val selected = tiempo.penalizacion == pen
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) tema.superficie else androidx.compose.ui.graphics.Color.Transparent)
                                .selectable(selected = selected, role = Role.RadioButton, enabled = !tiempo.esDnfDeInspeccion, onClick = { onAplicarPenalizacion(pen) }),
                            contentAlignment = Alignment.Center,
                        ) {
                            when (pen) {
                                PenalizacionTiempo.DNF -> Text("DNF", color = tema.texto, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                PenalizacionTiempo.MAS_DOS -> Text("+2", color = tema.texto, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                PenalizacionTiempo.NINGUNA -> Icon(AppIcons.Check, textoApp(R.string.practica_sin_penalizacion_5df5d, "Sin penalización"), tint = tema.texto, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                val delSrc = remember { MutableInteractionSource() }
                val delShape = RoundedCornerShape(12.dp)
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .tactilePressScale(0.92f, delSrc)
                        .clip(delShape)
                        .background(tema.colorPeligroFondoSuave)
                        .border(1.dp, tema.colorPeligro.copy(alpha = 0.3f), delShape)
                        .clickable(interactionSource = delSrc, indication = null, onClick = onEliminar),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = AppIcons.Trash,
                        contentDescription = textoApp(R.string.practica_eliminar_tiempo_b9cf2, "Eliminar tiempo"),
                        tint = tema.colorPeligro,
                        modifier = Modifier.size(19.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun TiempoDetalleIlustrado(
    tiempo: Tiempo,
    categoria: String,
    fuenteTimer: FuenteTimerAjuste,
    onCompartir: () -> Unit,
    compartiendo: Boolean,
    onPenalizar: (PenalizacionTiempo) -> Unit,
    onEliminar: () -> Unit,
    onCerrar: (() -> Unit)?,
    soloLectura: Boolean,
    modifier: Modifier,
) {
    val tema = LocalTemaApp.current
    val colorAccion = tema.acento
    val forma = RoundedCornerShape(12.dp)
    val panel = Modifier.fillMaxWidth().background(if (tema.esPlumon) tema.fondo else tema.superficie.copy(alpha = .92f), forma).then(
        if (tema.esPlumon) Modifier.marcoPlumon(tema.texto, 2.8.dp, 12.dp)
        else Modifier.border(1.dp, tema.linea, forma),
    )
    Column(
        modifier.fillMaxWidth().fondoHorizonte(tema)
            .verticalScroll(rememberScrollState()).padding(start = 18.dp, end = 18.dp, bottom = 22.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                val colorTiempo = when (tiempo.penalizacion) {
                    PenalizacionTiempo.DNF -> tema.colorPeligro
                    PenalizacionTiempo.MAS_DOS -> tema.colorMasDos
                    PenalizacionTiempo.NINGUNA -> tema.texto
                }
                Text(
                    tiempo.texto(largo = true),
                    style = fuenteTimer.estiloCronometro(tema, if (tema.esPlumon) 44f else 42f, LocalMonoFont.current),
                    color = colorTiempo,
                )
                if (tema.esPlumon) {
                    val colorTrazo = if (tiempo.penalizacion == PenalizacionTiempo.NINGUNA) tema.acento else colorTiempo
                    Box(Modifier.size(96.dp, 5.dp).trazoPlumon(colorTrazo, 3.4.dp))
                }
                Text("$categoria · ${fechaHistorial(tiempo.fechaEpochMillis)}", color = tema.textoSecundario, fontSize = 13.sp)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                AdaptiveIconButton(
                    AppIcons.Share, textoApp(R.string.practica_compartir_fba5b, "Compartir"), onCompartir,
                    enabled = !compartiendo, tint = if (tema.esPlumon) colorAccion else tema.textoSobreAcento,
                    modifier = if (tema.esPlumon) Modifier.marcoPlumon(colorAccion, 2.4.dp, 10.dp)
                    else Modifier.background(colorAccion, forma),
                )
                if (onCerrar != null) {
                    AdaptiveIconButton(
                        AppIcons.Close, textoApp(R.string.base_92eb39a140, "Cerrar"), onCerrar,
                        modifier = if (tema.esPlumon) Modifier.marcoPlumon(tema.texto, 2.4.dp, 10.dp)
                        else Modifier.border(1.dp, tema.linea, forma).background(tema.superficie, forma),
                    )
                }
            }
        }
        if (tiempo.scramble.isNotEmpty()) {
            Text(textoApp(R.string.practica_scramble_8a789, "Scramble"), color = tema.textoSecundario, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Column(panel.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SelectionContainer {
                    Text(tiempo.scramble, fontFamily = LocalMonoFont.current, fontSize = 16.sp, lineHeight = 22.sp, color = tema.texto)
                }
                if (tema.esPlumon) {
                    Box(Modifier.fillMaxWidth().height(10.dp).divisorPlumon(tema.linea, tiempo.id.hashCode()))
                }
                ScrambleDiagramaCanvas(tiempo.scramble, categoria, Modifier.fillMaxWidth().height(192.dp))
            }
        }
        if (!soloLectura) {
            Text(textoApp(R.string.competir_81ec86338a, "Penalización"), color = tema.textoSecundario, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Row(panel.padding(3.dp).height(IntrinsicSize.Min), verticalAlignment = Alignment.CenterVertically) {
                val opciones = listOf(PenalizacionTiempo.DNF, PenalizacionTiempo.MAS_DOS, PenalizacionTiempo.NINGUNA)
                opciones.forEachIndexed { indice, pen ->
                    if (tema.esPlumon && indice > 0) {
                        Box(Modifier.width(7.dp).fillMaxHeight().padding(vertical = 8.dp).trazoPlumon(tema.linea, 1.6.dp, vertical = true))
                    }
                    val seleccionado = tiempo.penalizacion == pen
                    val color = when (pen) {
                        PenalizacionTiempo.DNF -> tema.colorPeligro
                        PenalizacionTiempo.MAS_DOS -> tema.colorMasDos
                        PenalizacionTiempo.NINGUNA -> tema.colorMejor
                    }
                    Box(
                        Modifier.weight(1f).heightIn(min = if (tema.esPlumon) 50.dp else 44.dp).clip(forma)
                            .background(if (seleccionado) color.copy(alpha = .14f) else Color.Transparent)
                            .selectable(selected = seleccionado, role = Role.RadioButton, enabled = !tiempo.esDnfDeInspeccion) { onPenalizar(pen) }
                            .padding(horizontal = 3.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            when (pen) {
                                PenalizacionTiempo.DNF -> "DNF"
                                PenalizacionTiempo.MAS_DOS -> "+2"
                                PenalizacionTiempo.NINGUNA -> if (tema.esPlumon) textoApp(R.string.practica_opcion_normal, "Normal")
                                    else textoApp(R.string.practica_sin_penalizacion_5df5d, "Sin penalización")
                            },
                            color = if (seleccionado) color else tema.textoSecundario,
                            fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
            val peligro = tema.colorPeligro
            Button(
                onClick = onEliminar,
                modifier = Modifier.fillMaxWidth().then(
                    if (tema.esPlumon) Modifier.marcoPlumon(peligro, 2.4.dp, 10.dp) else Modifier,
                ),
                shape = forma,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (tema.esPlumon) Color.Transparent else peligro,
                    contentColor = if (tema.esPlumon) peligro else tema.textoSobre(peligro),
                ),
            ) {
                Icon(AppIcons.Trash, contentDescription = null, modifier = Modifier.size(17.dp))
                Text(textoApp(R.string.practica_eliminar_tiempo_b9cf2, "Eliminar tiempo"), Modifier.padding(start = 6.dp))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TiempoDetalleRetroPreview() {
    TimeCuberTheme(TemaVisual.RetroClaro) {
        Column(modifier = Modifier.background(TemaVisual.RetroClaro.fondo).padding(top = 16.dp)) {
            TiempoDetalleContent(PreviewSampleData.tiemposDemo[4], "3x3", {}, {})
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TiempoDetalleNormalPreview() {
    TimeCuberTheme(TemaApp.AZUL_NOCHE) {
        Column(modifier = Modifier.background(TemaApp.AZUL_NOCHE.superficie).padding(top = 16.dp)) {
            TiempoDetalleContent(PreviewSampleData.tiemposDemo[4], "3x3", {}, {})
        }
    }
}
