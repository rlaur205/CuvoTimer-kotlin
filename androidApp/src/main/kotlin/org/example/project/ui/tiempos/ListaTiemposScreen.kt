package org.example.project.ui.tiempos

import org.example.project.ui.plumon.marcoPlumon

import org.example.project.R
import org.example.project.platform.textoApp
import org.example.project.ui.components.tituloCriterio

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.text.BasicText
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.domain.mejorTiempo
import org.example.project.model.FuenteTimerAjuste
import org.example.project.model.CriterioTiempos
import org.example.project.model.OrdenLista
import org.example.project.model.PenalizacionTiempo
import org.example.project.model.Tiempo
import org.example.project.platform.fechaHistorial
import org.example.project.theme.LocalModoRetro
import org.example.project.theme.LocalMonoFont
import org.example.project.theme.FuenteRedondeada
import org.example.project.theme.familiaTitulos
import org.example.project.theme.pesoTituloPantalla
import org.example.project.theme.tamanoTituloPantalla
import org.example.project.theme.colorMasDos
import org.example.project.ui.plumon.circuloPlumon
import org.example.project.ui.plumon.trazoPlumon
import org.example.project.ui.plumon.divisorPlumon
import org.example.project.theme.LocalTemaApp
import org.example.project.theme.TemaApp
import org.example.project.theme.TemaVisual
import org.example.project.ui.components.AdaptiveEmptyState
import org.example.project.ui.components.AdaptiveIconButton
import org.example.project.ui.components.AdaptiveTopBar
import org.example.project.ui.components.BrutalCard
import org.example.project.ui.components.BrutalIconButton
import org.example.project.ui.components.BrutalPillTag
import org.example.project.ui.components.MenuOrden
import org.example.project.ui.components.MinimalCard
import org.example.project.ui.components.MotionSpecs
import org.example.project.ui.components.PreviewSampleData
import org.example.project.ui.components.TimeCuberTheme
import org.example.project.ui.components.rememberBrutalPressOffset
import org.example.project.ui.components.tactilePressScale
import org.example.project.ui.icons.AppIcons

@Composable
fun ListaTiemposScreen(
    tiempos: List<Tiempo>,
    categoriaSesion: String,
    ordenActual: OrdenLista<CriterioTiempos>,
    onCambiarOrden: (CriterioTiempos) -> Unit,
    onPenalizar: (PenalizacionTiempo, String) -> Unit,
    onEliminarUno: (String) -> Unit,
    onEliminarTodos: () -> Unit,
    modifier: Modifier = Modifier,
    nombreSesion: String = "",
    vistaCuadricula: Boolean = false,
    onCambiarVista: (Boolean) -> Unit = {},
    tiemposSesion: List<Tiempo> = tiempos,
    fuenteTimer: FuenteTimerAjuste = FuenteTimerAjuste.PREDETERMINADO,
) {
    val tema = LocalTemaApp.current
    val retro = LocalModoRetro.current
    val mejorId = remember(tiemposSesion, tema.esPlumon) { if (tema.esPlumon) mejorTiempo(tiemposSesion)?.id else null }
    val ultimoId = remember(tiemposSesion, tema.esPlumon) { if (tema.esPlumon) tiemposSesion.lastOrNull()?.id else null }
    var confirmarEliminarTodos by remember { mutableStateOf(false) }
    var confirmarEliminarUnoId by remember { mutableStateOf<String?>(null) }
    var detalleId by remember { mutableStateOf<String?>(null) }

    val tiempoDetalle = remember(detalleId, tiempos) {
        detalleId?.let { id -> tiempos.firstOrNull { it.id == id } }
    }

    Column(
        modifier = modifier
            .fillMaxSize(),
    ) {
        if (retro) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    TituloHistorial(Modifier.weight(1f, fill = false))
                    BrutalPillTag(
                        texto = "${tiempos.size}",
                        containerColor = tema.retroAmarillo,
                        textColor = tema.retroTintaOscura,
                        shadowX = 1.8.dp,
                        shadowY = 2.5.dp,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BrutalIconButton(
                        icon = if (vistaCuadricula) AppIcons.ListBullets else AppIcons.Grid3x3,
                        contentDescription = if (vistaCuadricula) textoApp(R.string.practica_vista_de_lista_4da8d, "Vista de lista") else textoApp(R.string.practica_vista_de_cuadricula_f3d13, "Vista de cuadrícula"),
                        onClick = { onCambiarVista(!vistaCuadricula) },
                        containerColor = tema.retroAmarillo,
                        tint = tema.retroTintaOscura,
                    )
                    MenuOrden(
                        criterios = CriterioTiempos.entries,
                        ordenActual = ordenActual,
                        tituloCriterio = { tituloCriterio(it) },
                        onCambiarOrden = onCambiarOrden,
                        descripcionBoton = textoApp(R.string.practica_ordenar_tiempos_66bdd, "Ordenar tiempos"),
                        retroContainerColor = tema.retroLila,
                        tint = tema.retroTintaOscura,
                    )
                    BrutalIconButton(
                        icon = AppIcons.Trash,
                        contentDescription = textoApp(R.string.practica_eliminar_todos_los_tiempos_91729, "Eliminar todos los tiempos"),
                        onClick = { confirmarEliminarTodos = true },
                        containerColor = tema.retroCoral,
                        tint = tema.retroTintaOscura,
                        enabled = tiempos.isNotEmpty(),
                    )
                }
            }
        } else if (tema.esHorizonte || tema.esPlumon) {
            Row(Modifier.fillMaxWidth().statusBarsPadding().padding(start = 18.dp, end = 18.dp, top = 17.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically) {
                if (tema.esPlumon) Box(Modifier.padding(end = 5.dp).size(5.dp, 25.dp).trazoPlumon(tema.acento, 2.7.dp, vertical = true))
                Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TituloHistorial(Modifier.weight(1f, fill = false))
                    Text(tiempos.size.toString(), color = tema.acento, fontSize = 12.sp, fontWeight = tema.pesoTituloPantalla,
                        modifier = if (tema.esPlumon) Modifier else Modifier.clip(RoundedCornerShape(7.dp)).background(tema.superficie)
                            .border(1.dp, tema.linea, RoundedCornerShape(7.dp)).padding(horizontal = 6.dp, vertical = 2.dp))
                }
                Spacer(Modifier.width(8.dp))
                AdaptiveIconButton(if (vistaCuadricula) AppIcons.ListBullets else AppIcons.Grid3x3,
                    if (vistaCuadricula) textoApp(R.string.practica_vista_de_lista_4da8d, "Vista de lista") else textoApp(R.string.practica_vista_de_cuadricula_f3d13, "Vista de cuadrícula"),
                    { onCambiarVista(!vistaCuadricula) }, tint = if (tema.esPlumon) tema.texto else if (tema.esOscuro) Color(0xFFD2C4FF) else Color(0xFF4D3494),
                    modifier = if (tema.esPlumon) Modifier.size(45.dp).marcoPlumon(tema.texto, 2.8.dp, 12.dp) else Modifier.clip(RoundedCornerShape(10.dp)).background(tema.superficie).border(1.dp, tema.linea, RoundedCornerShape(10.dp)))
                Spacer(Modifier.width(8.dp))
                MenuOrden(CriterioTiempos.entries, ordenActual, { tituloCriterio(it) }, onCambiarOrden,
                    descripcionBoton = textoApp(R.string.practica_ordenar_tiempos_66bdd, "Ordenar tiempos"), tint = if (tema.esPlumon) { if (tema.esOscuro) Color(0xFF60A5FA) else Color(0xFF1761D9) } else if (tema.esOscuro) Color(0xFFFFC75F) else Color(0xFF9A4D00),
                    modifier = if (tema.esPlumon) Modifier.size(45.dp).marcoPlumon(tema.acento, 2.8.dp, 12.dp) else Modifier.clip(RoundedCornerShape(10.dp)).background(tema.superficie).border(1.dp, tema.linea, RoundedCornerShape(10.dp)))
                Spacer(Modifier.width(8.dp))
                AdaptiveIconButton(AppIcons.Trash, textoApp(R.string.practica_eliminar_todos_los_tiempos_91729, "Eliminar todos los tiempos"),
                    { confirmarEliminarTodos = true }, enabled = tiempos.isNotEmpty(), tint = tema.colorPeligro,
                    modifier = if (tema.esPlumon) Modifier.size(45.dp).marcoPlumon(tema.colorPeligro, 2.8.dp, 12.dp) else Modifier.clip(RoundedCornerShape(10.dp)).background(tema.superficie).border(1.dp, tema.linea, RoundedCornerShape(10.dp)))
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(top = 14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.End,
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(24.dp))
                            .background(tema.superficie.copy(alpha = 0.65f))
                            .border(1.dp, tema.linea.copy(alpha = 0.7f), RoundedCornerShape(24.dp)),
                        horizontalArrangement = Arrangement.spacedBy(0.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AdaptiveIconButton(
                            icon = if (vistaCuadricula) AppIcons.ListBullets else AppIcons.Grid3x3,
                            contentDescription = if (vistaCuadricula) textoApp(R.string.practica_vista_de_lista_4da8d, "Vista de lista") else textoApp(R.string.practica_vista_de_cuadricula_f3d13, "Vista de cuadrícula"),
                            onClick = { onCambiarVista(!vistaCuadricula) },
                            tint = tema.acento,
                        )
                        MenuOrden(
                            criterios = CriterioTiempos.entries,
                            ordenActual = ordenActual,
                            tituloCriterio = { tituloCriterio(it) },
                            onCambiarOrden = onCambiarOrden,
                            descripcionBoton = textoApp(R.string.practica_ordenar_tiempos_66bdd, "Ordenar tiempos"),
                            tint = tema.acento,
                        )
                        AdaptiveIconButton(
                            icon = AppIcons.Trash,
                            contentDescription = textoApp(R.string.practica_eliminar_todos_los_tiempos_91729, "Eliminar todos los tiempos"),
                            onClick = { confirmarEliminarTodos = true },
                            tint = tema.acento,
                            enabled = tiempos.isNotEmpty(),
                        )
                    }
                }
                Text(
                    text = textoApp(R.string.practica_tiempos_ac0ac, "Tiempos"),
                    modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 2.dp),
                    color = tema.texto,
                    fontSize = tema.tamanoTituloPantalla,
                    fontFamily = tema.familiaTitulos,
                    fontWeight = tema.pesoTituloPantalla,
                    letterSpacing = (-0.6).sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        AnimatedContent(
            targetState = tiempos.isEmpty(),
            transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(160)) },
            modifier = Modifier.weight(1f).fillMaxWidth(),
            label = "tiemposEmptyOrList",
        ) { vacio ->
            if (vacio) {
                AdaptiveEmptyState(
                    icon = AppIcons.Stopwatch,
                    titulo = textoApp(R.string.practica_aun_no_hay_tiempos_007c6, "Aún no hay tiempos"),
                    descripcion = textoApp(R.string.practica_tus_tiempos_apareceran_aqui_despues_de_tu_primera__4b286, "Tus tiempos aparecerán aquí después de tu primera resolución."),
                    modifier = Modifier.fillMaxSize(),
                )
            } else if (vistaCuadricula) {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val escalaTexto = with(LocalDensity.current) { 20.sp.toDp() / 20.dp }
                    val anchoMinimo = 92.dp * escalaTexto
                    val columnas = (((maxWidth - 32.dp + 10.dp) / (anchoMinimo + 10.dp)).toInt()).coerceIn(1, 3)
                    val filas = remember(tiempos, columnas) { tiempos.chunked(columnas) }
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        itemsIndexed(filas, key = { idx, fila -> "${idx}_${fila.first().id}" }) { _, fila ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                fila.forEach { tiempo ->
                                    if (retro) {
                                        TiempoGridRetroCard(
                                            tiempo = tiempo,
                                            modifier = Modifier.weight(1f),
                                            onOpenDetalle = { detalleId = tiempo.id },
                                        )
                                    } else {
                                        TiempoGridNormalCard(
                                            tiempo = tiempo,
                                            modifier = Modifier.weight(1f),
                                            onOpenDetalle = { detalleId = tiempo.id },
                                        )
                                    }
                                }
                                repeat(columnas - fila.size) { Spacer(Modifier.weight(1f)) }
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(if (retro || tema.esHorizonte) 12.dp else 0.dp),
                ) {
                    itemsIndexed(tiempos, key = { _, t -> t.id }) { index, tiempo ->
                        val itemAnim = Modifier.animateItem(
                            fadeInSpec = tween(220),
                            placementSpec = MotionSpecs.smoothSpring(),
                            fadeOutSpec = tween(180),
                        )
                        if (retro) {
                            TiempoRowRetroCard(tiempo, modifier = itemAnim) { detalleId = tiempo.id }
                        } else {
                            TiempoRowNormalCard(
                                tiempo = tiempo,
                                modifier = itemAnim,
                                esMejor = tiempo.id == mejorId,
                                esUltimo = tiempo.id == ultimoId,
                                primera = index == 0,
                                ultima = index == tiempos.lastIndex,
                                agrupada = !(tema.esHorizonte || tema.esPlumon),
                                onOpenDetalle = { detalleId = tiempo.id },
                            )
                        }
                    }
                }
            }
        }
    }

    if (tiempoDetalle != null) {
        TiempoDetalleSheet(
            tiempo = tiempoDetalle,
            fuenteTimer = fuenteTimer,
            categoria = tiempoDetalle.categoria ?: categoriaSesion,
            onAplicarPenalizacion = { pen -> onPenalizar(pen, tiempoDetalle.id) },
            onEliminar = {
                if (tema.esPlumon || tema.esHorizonte) {
                    confirmarEliminarUnoId = tiempoDetalle.id
                } else {
                    onEliminarUno(tiempoDetalle.id)
                    detalleId = null
                }
            },
            onDismiss = { detalleId = null },
        )
    }

    val tiempoPorEliminar = tiempos.firstOrNull { it.id == confirmarEliminarUnoId }
    if (tiempoPorEliminar != null) {
        AlertDialog(
            onDismissRequest = { confirmarEliminarUnoId = null },
            containerColor = tema.superficie,
            titleContentColor = tema.texto,
            textContentColor = tema.textoSecundario,
            title = { Text(textoApp(R.string.practica_eliminar_tiempo_b9cf2, "Eliminar tiempo")) },
            text = { Text(tiempoPorEliminar.texto(largo = true)) },
            confirmButton = {
                TextButton(onClick = {
                    onEliminarUno(tiempoPorEliminar.id)
                    detalleId = null
                    confirmarEliminarUnoId = null
                }) {
                    Text(textoApp(R.string.practica_eliminar_5b5c9, "Eliminar"), color = tema.colorPeligro)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmarEliminarUnoId = null }) {
                    Text(textoApp(R.string.practica_cancelar_84760, "Cancelar"))
                }
            },
        )
    }

    if (confirmarEliminarTodos) {
        AlertDialog(
            onDismissRequest = { confirmarEliminarTodos = false },
            containerColor = tema.superficie,
            titleContentColor = tema.texto,
            textContentColor = tema.textoSecundario,
            title = { Text(if (retro) textoApp(R.string.practica_eliminar_tiempos_faa19, "Eliminar tiempos").uppercase() else textoApp(R.string.practica_eliminar_tiempos_faa19, "Eliminar tiempos"), fontWeight = FontWeight.Bold) },
            text = { Text(textoApp(R.string.practica_seguro_que_quieres_eliminar_todos_los_tiempos_de_e_5dd14, "¿Seguro que quieres eliminar TODOS los tiempos de esta sesión?")) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onEliminarTodos()
                        confirmarEliminarTodos = false
                    },
                ) {
                    Text(if (retro) textoApp(R.string.practica_eliminar_5b5c9, "Eliminar").uppercase() else textoApp(R.string.practica_eliminar_5b5c9, "Eliminar"), color = tema.colorPeligro, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmarEliminarTodos = false }) {
                    Text(if (retro) textoApp(R.string.practica_cancelar_84760, "Cancelar").uppercase() else textoApp(R.string.practica_cancelar_84760, "Cancelar"), color = tema.textoSecundario)
                }
            },
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun TiempoRowRetroCard(
    tiempo: Tiempo,
    modifier: Modifier = Modifier,
    onOpenDetalle: () -> Unit,
) {
    val tema = LocalTemaApp.current
    val shape = RoundedCornerShape(22.dp)
    val pillBg = when (tiempo.penalizacion) {
        PenalizacionTiempo.DNF -> tema.retroCoral
        PenalizacionTiempo.MAS_DOS -> tema.retroAmarillo
        PenalizacionTiempo.NINGUNA -> tema.retroNaranja
    }
    val interactionSource = remember { MutableInteractionSource() }
    val (pressX, pressY) = rememberBrutalPressOffset(interactionSource, 2.dp, 3.5.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(end = 2.dp, bottom = 3.5.dp)
            .drawBehind {
                val r = 22.dp.toPx()
                drawRoundRect(
                    color = tema.sombraBrutal,
                    topLeft = Offset(2.dp.toPx(), 3.5.dp.toPx()),
                    size = size,
                    cornerRadius = CornerRadius(r, r),
                )
            },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .offset(x = pressX, y = pressY)
                .clip(shape)
                .background(tema.superficie)
                .border(1.7.dp, tema.bordeBrutal, shape)
                .combinedClickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onOpenDetalle,
                    onLongClick = onOpenDetalle,
                )
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(pillBg)
                        .border(1.6.dp, tema.bordeBrutal, RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                ) {
                    Text(
                        text = tiempo.texto(largo = true),
                        style = TextStyle(
                            fontFamily = LocalMonoFont.current,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Black,
                            fontFeatureSettings = "tnum",
                        ),
                        color = tema.retroTintaOscura,
                        maxLines = 1,
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = fechaHistorial(tiempo.fechaEpochMillis),
                        fontFamily = LocalMonoFont.current,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = tema.textoSecundario,
                    )
                    Icon(
                        imageVector = AppIcons.ArrowUpRight,
                        contentDescription = textoApp(R.string.practica_ver_detalle_c09c2, "Ver detalle"),
                        tint = tema.texto,
                        modifier = Modifier.size(15.dp),
                    )
                }
            }

            if (tiempo.scramble.isNotEmpty()) {
                Text(
                    text = tiempo.scramble,
                    fontFamily = LocalMonoFont.current,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 17.sp,
                    color = tema.textoSecundario,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun TiempoGridRetroCard(
    tiempo: Tiempo,
    modifier: Modifier = Modifier,
    onOpenDetalle: () -> Unit,
) {
    val tema = LocalTemaApp.current
    val bg = when (tiempo.penalizacion) {
        PenalizacionTiempo.DNF -> tema.retroCoral
        PenalizacionTiempo.MAS_DOS -> tema.retroAmarillo
        PenalizacionTiempo.NINGUNA -> tema.superficie
    }
    val fg = when (tiempo.penalizacion) {
        PenalizacionTiempo.DNF, PenalizacionTiempo.MAS_DOS -> tema.retroTintaOscura
        PenalizacionTiempo.NINGUNA -> tema.texto
    }
    val fechaCorta = fechaHistorial(tiempo.fechaEpochMillis, soloDia = true)
    val valorTexto = remember(tiempo) { tiempo.texto(largo = false) }
    val tamanoValor = if (valorTexto.length >= 7) 15.5.sp else 19.sp

    BrutalCard(
        radius = 16.dp,
        containerColor = bg,
        shadowX = 2.dp,
        shadowY = 3.dp,
        onClick = onOpenDetalle,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 78.dp)
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = fechaCorta,
                fontFamily = LocalMonoFont.current,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = fg.copy(alpha = 0.68f),
                maxLines = 1,
            )
            Text(
                text = valorTexto,
                style = TextStyle(
                    fontFamily = LocalMonoFont.current,
                    fontSize = tamanoValor,
                    fontWeight = FontWeight.Black,
                    fontFeatureSettings = "tnum",
                ),
                color = fg,
                textAlign = TextAlign.Center,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth(),
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TiempoGridNormalCard(
    tiempo: Tiempo,
    modifier: Modifier = Modifier,
    onOpenDetalle: () -> Unit,
) {
    val tema = LocalTemaApp.current
    val valorColor = when (tiempo.penalizacion) {
        PenalizacionTiempo.DNF -> tema.colorPeligro
        PenalizacionTiempo.MAS_DOS -> tema.acento
        PenalizacionTiempo.NINGUNA -> tema.texto
    }
    val fechaCorta = fechaHistorial(tiempo.fechaEpochMillis, soloDia = true)
    val valorTexto = remember(tiempo) { tiempo.texto(largo = false) }
    val tamanoValor = if (valorTexto.length >= 7) 16.sp else 20.sp
    val interactionSource = remember { MutableInteractionSource() }

    MinimalCard(
        radius = 18.dp,
        borderColor = tema.linea.copy(alpha = 0.65f),
        modifier = modifier
            .tactilePressScale(0.96f, interactionSource)
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onOpenDetalle,
                onLongClick = onOpenDetalle,
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 78.dp)
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = fechaCorta,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = tema.textoSecundario,
                maxLines = 1,
            )
            Text(
                text = valorTexto,
                style = TextStyle(
                    fontSize = tamanoValor,
                    fontWeight = FontWeight.ExtraBold,
                    fontFeatureSettings = "tnum",
                ),
                color = valorColor,
                textAlign = TextAlign.Center,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun TituloHistorial(modifier: Modifier) {
    val tema = LocalTemaApp.current
    val tamano = tema.tamanoTituloPantalla
    BasicText(
        text = textoApp(R.string.practica_tiempos_ac0ac, "Tiempos"),
        modifier = modifier,
        style = TextStyle(
            color = tema.texto,
            fontSize = tamano,
            fontFamily = tema.familiaTitulos,
            fontWeight = tema.pesoTituloPantalla,
        ),
        autoSize = TextAutoSize.StepBased(minFontSize = tamano * .70f, maxFontSize = tamano),
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Ellipsis,
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun TiempoRowNormalCard(
    tiempo: Tiempo,
    modifier: Modifier = Modifier,
    primera: Boolean = true,
    ultima: Boolean = true,
    agrupada: Boolean = false,
    esMejor: Boolean = false,
    esUltimo: Boolean = false,
    onOpenDetalle: () -> Unit,
) {
    val tema = LocalTemaApp.current
    val valorColor = when (tiempo.penalizacion) {
        PenalizacionTiempo.DNF -> tema.colorPeligro
        PenalizacionTiempo.MAS_DOS -> tema.colorMasDos
        PenalizacionTiempo.NINGUNA -> if (tema.esPlumon && esMejor) tema.colorMejor else tema.texto
    }
    val textoGrande = LocalDensity.current.fontScale >= 1.3f
    val estadoTiempo = when {
        tema.esPlumon && esMejor -> textoApp(R.string.practica_mejor_d802d, "Mejor")
        tema.esPlumon && esUltimo -> textoApp(R.string.practica_ultimo_476ee, "Último")
        else -> null
    }
    val interactionSource = remember { MutableInteractionSource() }

    val shape = RoundedCornerShape(
        topStart = if (!agrupada) 14.dp else if (primera) 28.dp else 0.dp,
        topEnd = if (!agrupada) 14.dp else if (primera) 28.dp else 0.dp,
        bottomStart = if (!agrupada) 14.dp else if (ultima) 28.dp else 0.dp,
        bottomEnd = if (!agrupada) 14.dp else if (ultima) 28.dp else 0.dp,
    )
    val rowModifier = Modifier
        .fillMaxWidth()
        .then(if (tema.esPlumon) Modifier else Modifier.clip(shape).background(tema.superficie))
        .then(if (tema.esPlumon || agrupada) Modifier else Modifier.border(1.dp, tema.linea.copy(alpha = 0.55f), shape))
        .drawBehind {
            if (agrupada && !tema.esPlumon && !ultima) {
                drawLine(
                    color = tema.linea,
                    start = Offset(16.dp.toPx(), size.height - 0.5.dp.toPx()),
                    end = Offset(size.width - 16.dp.toPx(), size.height - 0.5.dp.toPx()),
                    strokeWidth = 1.dp.toPx(),
                )
            }
        }
        .tactilePressScale(0.975f, interactionSource)
        .then(if (estadoTiempo != null) Modifier.semantics { stateDescription = estadoTiempo } else Modifier)
        .combinedClickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = onOpenDetalle,
            onLongClick = onOpenDetalle,
        )
    Column(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = rowModifier.padding(horizontal = if (tema.esPlumon) 4.dp else 13.dp, vertical = when {
                    tema.esPlumon -> 12.dp
                    tema.esHorizonte -> 13.dp
                    else -> 21.dp
                }),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                val ilustrado = tema.esPlumon || tema.esHorizonte
                val tamano = if (tema.esPlumon) 30.sp else 29.sp
                Row(
                    modifier = Modifier.weight(if (ilustrado) 1.65f else 1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Column(Modifier.weight(1f, fill = false)) {
                        BasicText(
                            text = tiempo.texto(largo = true),
                            modifier = if (tema.esPlumon && esMejor) {
                                Modifier.circuloPlumon(tema.colorMejor, 2.4.dp)
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            } else Modifier,
                            style = TextStyle(
                                color = if (agrupada) tema.texto else valorColor,
                                fontSize = tamano,
                                fontFamily = if (ilustrado) tema.familiaTitulos else FuenteRedondeada,
                                fontWeight = if (tema.esPlumon) FontWeight.ExtraBold else FontWeight.Bold,
                                fontFeatureSettings = "tnum",
                                letterSpacing = (-0.45).sp,
                            ),
                            maxLines = 1,
                            softWrap = false,
                            autoSize = TextAutoSize.StepBased(minFontSize = tamano * .65f, maxFontSize = tamano),
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (tema.esPlumon && esUltimo) {
                            Box(Modifier.size(44.dp, 4.dp).trazoPlumon(tema.acento, 2.7.dp))
                        }
                    }
                    if (ilustrado && tiempo.penalizacion != PenalizacionTiempo.NINGUNA) {
                        InsigniaPenalizacionHistorial(tiempo.penalizacion, valorColor)
                    }
                }
                if (!textoGrande) {
                    Text(
                        text = fechaHistorial(tiempo.fechaEpochMillis),
                        modifier = Modifier.weight(1f),
                        style = TextStyle(fontSize = if (tema.esPlumon || tema.esHorizonte) 12.sp else 14.sp, fontFeatureSettings = "tnum"),
                        color = tema.textoSecundario,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.End,
                    )
                }
                if (tema.esPlumon || tema.esHorizonte) {
                    Icon(AppIcons.ChevronRight, contentDescription = null, tint = tema.textoTerciario,
                        modifier = Modifier.padding(start = 5.dp).size(14.dp))
                }
            }
            if (textoGrande) {
                Text(
                    text = fechaHistorial(tiempo.fechaEpochMillis),
                    style = TextStyle(fontSize = if (tema.esPlumon || tema.esHorizonte) 12.sp else 14.sp, fontFeatureSettings = "tnum"),
                    color = tema.textoSecundario,
                )
            }
            if (tiempo.scramble.isNotEmpty()) {
                Text(
                    text = tiempo.scramble,
                    fontFamily = LocalMonoFont.current,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    color = tema.textoSecundario,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (tema.esPlumon && !ultima) {
            Box(Modifier.fillMaxWidth().height(11.dp).divisorPlumon(tema.linea, tiempo.id.hashCode()))
        }
    }
}


@Composable
private fun InsigniaPenalizacionHistorial(penalizacion: PenalizacionTiempo, color: Color) {
    val tema = LocalTemaApp.current
    val dnf = penalizacion == PenalizacionTiempo.DNF
    val forma = RoundedCornerShape(5.dp)
    Column(
        modifier = Modifier.clearAndSetSemantics {}.then(
            if (tema.esHorizonte) Modifier.background(color.copy(alpha = .12f), forma)
                .border(1.dp, color.copy(alpha = .28f), forma)
                .padding(horizontal = 5.dp, vertical = 2.dp) else Modifier,
        ),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(if (dnf) "× DNF" else "+2", color = color, fontSize = 10.sp,
            fontWeight = FontWeight.ExtraBold, maxLines = 1)
        if (tema.esPlumon && !dnf) {
            Box(Modifier.size(16.dp, 3.dp).trazoPlumon(color, 1.65.dp))
        }
    }
}

@Preview(showBackground = true, heightDp = 760)
@Composable
private fun ListaTiemposRetroPreview() {
    TimeCuberTheme(TemaVisual.RetroClaro) {
        ListaTiemposScreen(PreviewSampleData.tiemposDemo.reversed(), "3x3", OrdenLista(CriterioTiempos.FECHA, false), {}, { _, _ -> }, {}, {})
    }
}

@Preview(showBackground = true, heightDp = 760)
@Composable
private fun ListaTiemposNormalPreview() {
    TimeCuberTheme(TemaApp.AZUL_NOCHE) {
        ListaTiemposScreen(PreviewSampleData.tiemposDemo.reversed(), "3x3", OrdenLista(CriterioTiempos.FECHA, false), {}, { _, _ -> }, {}, {})
    }
}
