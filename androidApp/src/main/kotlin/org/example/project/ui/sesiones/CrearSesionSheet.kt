package org.example.project.ui.sesiones

import org.example.project.ui.plumon.marcoPlumon

import org.example.project.R
import org.example.project.model.LIMITE_NOMBRE_SESION
import org.example.project.model.contarCaracteresNombreSesion
import org.example.project.model.limitarNombreSesion
import org.example.project.platform.textoApp
import org.example.project.ui.components.nombreEvento

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.model.PuzzleCatalog
import org.example.project.model.PuzzleOption
import org.example.project.theme.FuenteArcade
import org.example.project.theme.FuenteTicket
import org.example.project.theme.familiaTitulos
import org.example.project.ui.ticket.TicketBotonAccion
import org.example.project.ui.ticket.TicketSeparadorCorte
import org.example.project.ui.ticket.reciboDentadoDoble
import org.example.project.ui.ticket.tarjetaBoletoCine
import org.example.project.ui.ticket.ticketBorde
import org.example.project.ui.ticket.ticketCoral
import org.example.project.ui.ticket.ticketCoralFondo
import org.example.project.ui.ticket.ticketIndigo
import org.example.project.ui.ticket.ticketSombra
import org.example.project.ui.ticket.ticketTeal
import org.example.project.ui.ticket.ticketTextoContraste
import org.example.project.theme.LocalModoRetro
import org.example.project.theme.LocalMonoFont
import org.example.project.theme.FuentePlano
import org.example.project.ui.plano.CotaSeccionPlano
import org.example.project.ui.plano.PlanoBotonAccion
import org.example.project.ui.plano.marcoCrucePlano
import org.example.project.ui.plano.placaChaflanPlano
import org.example.project.ui.plano.planoBorde
import org.example.project.ui.plano.planoCapaColor
import org.example.project.ui.plano.planoCapaFondo
import org.example.project.ui.plano.planoCian
import org.example.project.ui.plano.planoHeroFondo
import org.example.project.ui.plano.planoSuperficieProfunda
import org.example.project.theme.LocalTemaApp
import org.example.project.theme.TemaApp
import org.example.project.theme.TemaVisual
import org.example.project.ui.arcade.ArcadeBotonTextoPixel
import org.example.project.ui.arcade.ArcadeEncabezadoPellet
import org.example.project.ui.arcade.arcadeAmarillo
import org.example.project.ui.arcade.arcadeAmarilloFondo
import org.example.project.ui.arcade.arcadeCian
import org.example.project.ui.arcade.arcadeSombra
import org.example.project.ui.arcade.arcadeSuperficieProfunda
import org.example.project.ui.arcade.arcadeTextoContraste
import org.example.project.ui.arcade.arcadeVerde
import org.example.project.ui.arcade.marcoPixelArcade
import org.example.project.ui.components.AdaptiveActionButton
import org.example.project.ui.components.AdaptiveIconButton
import org.example.project.ui.components.AdaptiveSectionHeader
import org.example.project.ui.components.BrutalCard
import org.example.project.ui.components.BrutalIconButton
import org.example.project.ui.components.BrutalPillTag
import org.example.project.ui.components.MotionSpecs
import org.example.project.ui.components.TimeCuberTheme
import org.example.project.ui.components.brutalShadow
import org.example.project.ui.diario.DiarioDragHandle
import org.example.project.ui.diario.DiarioEncabezadoSeccion
import org.example.project.ui.diario.diarioBermellon
import org.example.project.ui.diario.diarioBermellonFondo
import org.example.project.ui.diario.diarioCobalto
import org.example.project.ui.diario.diarioEsmeralda
import org.example.project.ui.diario.diarioTextoSobreTinta
import org.example.project.ui.diario.recortePrensaDiario
import org.example.project.ui.components.rememberBrutalPressOffset
import org.example.project.ui.components.tactilePressScale
import org.example.project.ui.horizonte.fondoHorizonte
import org.example.project.ui.icons.AppIcons
import org.example.project.ui.icons.IconoPuzzle
import org.example.project.ui.terminal.TerminalPaneHeader
import org.example.project.ui.terminal.TerminalToolbarButton
import org.example.project.ui.terminal.terminalDivisorSuave
import org.example.project.ui.terminal.terminalOro

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CrearSesionSheet(
    onCrear: (nombre: String, categoria: String) -> Boolean,
    onDismiss: () -> Unit,
) {
    val tema = LocalTemaApp.current
    val retro = LocalModoRetro.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = tema.fondo,
        contentColor = tema.texto,
        shape = RoundedCornerShape(if (tema.esTerminal || tema.esArcade) 0.dp else if (tema.esPlano) 8.dp else if (tema.esDiario) 12.dp else if (tema.esTicket) 16.dp else 28.dp),
        dragHandle = {
            if (tema.esTerminal || tema.esArcade) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (tema.esArcade) tema.arcadeSuperficieProfunda else tema.superficie)
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(Modifier.size(width = 40.dp, height = 4.dp).background(if (tema.esArcade) tema.arcadeCian else tema.linea))
                }
            } else if (tema.esDiario) {
                DiarioDragHandle()
            } else {
                androidx.compose.material3.BottomSheetDefaults.DragHandle(
                    color = if (tema.esPlano) tema.planoBorde.copy(alpha = 0.65f) else if (tema.esTicket) tema.ticketBorde.copy(alpha = 0.65f) else tema.textoSecundario.copy(alpha = 0.35f),
                )
            }
        },
    ) {
        CrearSesionContent(onCrear = onCrear, onDismiss = onDismiss)
    }
}

@Composable
fun CrearSesionContent(
    onCrear: (nombre: String, categoria: String) -> Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    val retro = LocalModoRetro.current
    var nombre by remember { mutableStateOf("") }
    var puzzleIdx by remember { mutableIntStateOf(1) }
    var eventoId by remember { mutableStateOf("3x3") }
    var menuPuzzle by remember { mutableStateOf<Int?>(null) }
    var mostrarAlertaInvalido by remember { mutableStateOf(false) }

    val puzzleActual = PuzzleCatalog.puzzles[puzzleIdx]
    val ilustrado = tema.esPlumon || tema.esHorizonte

    if (tema.esTerminal) {
        CrearSesionTerminal(
            nombre = nombre,
            onNombreChange = { nombre = limitarNombreSesion(it) },
            puzzleIdx = puzzleIdx,
            eventoId = eventoId,
            onSelectPuzzle = { idx ->
                if (puzzleIdx != idx) {
                    puzzleIdx = idx
                    eventoId = PuzzleCatalog.puzzles[idx].eventos.first().id
                }
            },
            onSelectEvento = { eventoId = it },
            onCrear = {
                if (onCrear(nombre, eventoId)) onDismiss() else mostrarAlertaInvalido = true
            },
            onDismiss = onDismiss,
            modifier = modifier,
        )
    } else if (tema.esDiario) {
        CrearSesionDiario(
            nombre = nombre,
            onNombreChange = { nombre = limitarNombreSesion(it) },
            puzzleIdx = puzzleIdx,
            eventoId = eventoId,
            onSelectPuzzle = { idx ->
                if (puzzleIdx != idx) {
                    puzzleIdx = idx
                    eventoId = PuzzleCatalog.puzzles[idx].eventos.first().id
                }
            },
            onSelectEvento = { eventoId = it },
            onCrear = {
                if (onCrear(nombre, eventoId)) onDismiss() else mostrarAlertaInvalido = true
            },
            modifier = modifier,
        )
    } else if (tema.esArcade) {
        CrearSesionArcade(
            nombre = nombre,
            onNombreChange = { nombre = limitarNombreSesion(it) },
            puzzleIdx = puzzleIdx,
            eventoId = eventoId,
            onSelectPuzzle = { idx ->
                if (puzzleIdx != idx) {
                    puzzleIdx = idx
                    eventoId = PuzzleCatalog.puzzles[idx].eventos.first().id
                }
            },
            onSelectEvento = { eventoId = it },
            onCrear = {
                if (onCrear(nombre, eventoId)) onDismiss() else mostrarAlertaInvalido = true
            },
            modifier = modifier,
        )
    } else if (tema.esTicket) {
        CrearSesionTicket(
            nombre = nombre,
            onNombreChange = { nombre = limitarNombreSesion(it) },
            puzzleIdx = puzzleIdx,
            eventoId = eventoId,
            onSelectPuzzle = { idx ->
                if (puzzleIdx != idx) {
                    puzzleIdx = idx
                    eventoId = PuzzleCatalog.puzzles[idx].eventos.first().id
                }
            },
            onSelectEvento = { eventoId = it },
            onCrear = {
                if (onCrear(nombre, eventoId)) onDismiss() else mostrarAlertaInvalido = true
            },
            modifier = modifier,
        )
    } else if (tema.esPlano) {
        CrearSesionPlano(
            nombre = nombre,
            onNombreChange = { nombre = limitarNombreSesion(it) },
            puzzleIdx = puzzleIdx,
            eventoId = eventoId,
            onSelectPuzzle = { idx ->
                if (puzzleIdx != idx) {
                    puzzleIdx = idx
                    eventoId = PuzzleCatalog.puzzles[idx].eventos.first().id
                }
            },
            onSelectEvento = { eventoId = it },
            onCrear = {
                if (onCrear(nombre, eventoId)) onDismiss() else mostrarAlertaInvalido = true
            },
            modifier = modifier,
        )
    } else if (retro) {
        val puedeCrear = nombre.trim().isNotEmpty()
        Column(
            modifier = modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .animateContentSize(MotionSpecs.smoothSpring())
                .padding(horizontal = 18.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = textoApp(R.string.practica_nueva_sesion_96a92, "Nueva sesión"),
                    color = tema.texto,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-0.7).sp,
                )
                BrutalIconButton(
                    icon = AppIcons.Close,
                    contentDescription = textoApp(R.string.practica_cerrar_92eb3, "Cerrar"),
                    onClick = onDismiss,
                    containerColor = tema.retroAmarillo,
                    tint = tema.retroTintaOscura,
                    size = 44.dp,
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                BrutalPillTag(textoApp(R.string.practica_nombre_c5afe, "NOMBRE"), containerColor = tema.retroAmarillo, textColor = tema.retroTintaOscura)
                BrutalCard(radius = 20.dp, containerColor = tema.superficie) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        val inputShape = RoundedCornerShape(14.dp)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(inputShape)
                                .background(tema.superficie)
                                .border(1.6.dp, tema.bordeBrutal, inputShape)
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                        ) {
                            if (nombre.isEmpty()) {
                                Text(
                                    textoApp(R.string.practica_nombre_de_la_sesion_3e80d, "Nombre de la sesión"),
                                    fontFamily = LocalMonoFont.current,
                                    color = tema.textoTerciario,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            BasicTextField(
                                value = nombre,
                                onValueChange = { nuevo -> nombre = limitarNombreSesion(nuevo) },
                                singleLine = true,
                                textStyle = TextStyle(
                                    fontFamily = LocalMonoFont.current,
                                    color = tema.texto,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                                cursorBrush = SolidColor(tema.retroLima),
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        Text(
                            text = "${contarCaracteresNombreSesion(nombre)}/$LIMITE_NOMBRE_SESION",
                            fontFamily = LocalMonoFont.current,
                            color = if (contarCaracteresNombreSesion(nombre) >= LIMITE_NOMBRE_SESION) tema.retroCoral else tema.textoSecundario,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.align(Alignment.End),
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                BrutalPillTag(textoApp(R.string.practica_puzzle_78947, "PUZZLE"), containerColor = tema.retroLila, textColor = tema.retroTintaOscura)
                BrutalCard(radius = 20.dp, containerColor = tema.superficie) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            PuzzleCatalog.puzzles.chunked(4).forEachIndexed { rowIndex, fila ->
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    fila.forEachIndexed { colIndex, puzzle ->
                                        val idx = rowIndex * 4 + colIndex
                                        PuzzleGridCellRetro(
                                            puzzle = puzzle,
                                            selected = idx == puzzleIdx,
                                            onClick = {
                                                if (puzzleIdx != idx) {
                                                    puzzleIdx = idx
                                                    eventoId = puzzle.eventos.first().id
                                                }
                                            },
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                    repeat(4 - fila.size) { Spacer(Modifier.weight(1f)) }
                                }
                            }
                        }

                        AnimatedVisibility(
                            visible = puzzleActual.eventos.size > 1,
                            enter = fadeIn(tween(200)) + expandVertically(MotionSpecs.smoothSpring()),
                            exit = fadeOut(tween(150)) + shrinkVertically(MotionSpecs.smoothSpring()),
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                puzzleActual.eventos.forEach { ev ->
                                    val activo = ev.id == eventoId
                                    val evShape = RoundedCornerShape(14.dp)
                                    val bg by animateColorAsState(
                                        targetValue = if (activo) tema.retroMenta else tema.superficie,
                                        animationSpec = MotionSpecs.colorTween(),
                                    )
                                    val fg = if (activo) tema.retroTintaOscura else tema.texto
                                    val src = remember { MutableInteractionSource() }
                                    val (px, py) = rememberBrutalPressOffset(src, 1.5.dp, 2.5.dp)

                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(end = 1.5.dp, bottom = 2.5.dp)
                                            .drawBehind {
                                                val r = 14.dp.toPx()
                                                drawRoundRect(
                                                    color = tema.sombraBrutal,
                                                    topLeft = Offset(1.5.dp.toPx(), 2.5.dp.toPx()),
                                                    size = size,
                                                    cornerRadius = CornerRadius(r, r),
                                                )
                                            },
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .offset(x = px, y = py)
                                                .clip(evShape)
                                                .background(bg)
                                                .border(1.6.dp, tema.bordeBrutal, evShape)
                                                .clickable(interactionSource = src, indication = null) { eventoId = ev.id }
                                                .padding(horizontal = 14.dp, vertical = 13.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Text(
                                                text = nombreEvento(ev),
                                                fontFamily = LocalMonoFont.current,
                                                color = fg,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                            )
                                            if (activo) {
                                                Icon(AppIcons.Check, null, tint = fg, modifier = Modifier.size(18.dp))
                                            } else if (ev.badge.isNotEmpty()) {
                                                Text(
                                                    text = ev.badge,
                                                    fontFamily = LocalMonoFont.current,
                                                    color = fg,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Botón Crear sesión
            val btnShape = RoundedCornerShape(14.dp)
            val btnSrc = remember { MutableInteractionSource() }
            val (bx, by) = rememberBrutalPressOffset(btnSrc, 2.dp, 3.dp, enabled = puedeCrear)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 2.dp, bottom = 3.dp)
                    .drawBehind {
                        val r = 14.dp.toPx()
                        drawRoundRect(
                            color = if (puedeCrear) tema.sombraBrutal else tema.sombraBrutal.copy(alpha = 0.45f),
                            topLeft = Offset(2.dp.toPx(), 3.dp.toPx()),
                            size = size,
                            cornerRadius = CornerRadius(r, r),
                        )
                    },
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset(x = bx, y = by)
                        .height(52.dp)
                        .clip(btnShape)
                        .background(if (puedeCrear) tema.retroLima else tema.retroLima.copy(alpha = 0.45f))
                        .border(1.7.dp, if (puedeCrear) tema.bordeBrutal else tema.bordeBrutal.copy(alpha = 0.45f), btnShape)
                        .clickable(interactionSource = btnSrc, indication = null) {
                            if (onCrear(nombre, eventoId)) onDismiss() else mostrarAlertaInvalido = true
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = textoApp(R.string.practica_crear_sesion_69479, "Crear sesión"),
                        fontFamily = LocalMonoFont.current,
                        color = if (puedeCrear) tema.retroTintaOscura else tema.retroTintaOscura.copy(alpha = 0.6f),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                    )
                }
            }
        }
    } else {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .fondoHorizonte(tema)
                .verticalScroll(rememberScrollState())
                .animateContentSize(MotionSpecs.smoothSpring())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = textoApp(R.string.practica_nueva_sesion_96a92, "Nueva sesión"),
                    modifier = Modifier.weight(1f),
                    color = tema.texto, fontSize = if (ilustrado) 27.sp else 22.sp,
                    fontFamily = tema.familiaTitulos, fontWeight = FontWeight.Bold,
                )
                AdaptiveIconButton(
                    AppIcons.Close, textoApp(R.string.practica_cerrar_92eb3, "Cerrar"), onDismiss,
                    modifier = if (tema.esPlumon) Modifier.marcoPlumon(tema.texto, 2.4.dp, 12.dp) else Modifier,
                )
            }

            val formaSeccion = RoundedCornerShape(14.dp)
            val seccion = when {
                tema.esPlumon -> Modifier.marcoPlumon(tema.texto, 2.8.dp, 14.dp)
                tema.esHorizonte -> Modifier.background(tema.superficie, formaSeccion)
                    .border(1.dp, tema.linea, formaSeccion)
                else -> Modifier
            }.then(if (ilustrado) Modifier.padding(10.dp) else Modifier)

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                AdaptiveSectionHeader(textoApp(R.string.practica_nombre_4777b, "Nombre"))
                Column(Modifier.fillMaxWidth().then(seccion), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    val inputShape = RoundedCornerShape(12.dp)
                    Box(
                        Modifier.fillMaxWidth().clip(inputShape)
                            .background(tema.fondo.copy(alpha = .60f))
                            .then(if (tema.esPlumon) Modifier.marcoPlumon(tema.texto, 2.1.dp, 12.dp)
                                else Modifier.border(1.dp, tema.linea, inputShape))
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                    ) {
                        if (nombre.isEmpty()) {
                            Text(textoApp(R.string.practica_nombre_de_la_sesion_3e80d, "Nombre de la sesión"),
                                color = tema.textoTerciario, fontSize = 15.sp)
                        }
                        BasicTextField(
                            value = nombre,
                            onValueChange = { nuevo -> nombre = limitarNombreSesion(nuevo) },
                            singleLine = true,
                            textStyle = TextStyle(color = tema.texto, fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
                            cursorBrush = SolidColor(tema.acento),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    Text(
                        text = "${contarCaracteresNombreSesion(nombre)}/$LIMITE_NOMBRE_SESION",
                        modifier = Modifier.align(Alignment.End).padding(end = 4.dp),
                        color = if (contarCaracteresNombreSesion(nombre) >= LIMITE_NOMBRE_SESION) tema.colorPeligro else tema.textoSecundario,
                        fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            // Puzzles
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                AdaptiveSectionHeader(textoApp(R.string.practica_puzzle_2b1b7, "Puzzle"))
                Column(Modifier.fillMaxWidth().then(seccion), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    BoxWithConstraints {
                        val columnas = if (ilustrado) ((maxWidth + 8.dp) / 77.dp).toInt().coerceIn(3, 6) else 4
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            PuzzleCatalog.puzzles.chunked(columnas).forEachIndexed { rowIndex, fila ->
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    fila.forEachIndexed { colIndex, puzzle ->
                                        val idx = rowIndex * columnas + colIndex
                                        Box(modifier = Modifier.weight(1f)) {
                                            PuzzleGridCellAdaptive(
                                                puzzle = puzzle,
                                                selected = idx == puzzleIdx,
                                                eventoSeleccionado = eventoId,
                                                onClick = {
                                                    if (puzzleIdx != idx) {
                                                        puzzleIdx = idx
                                                        eventoId = puzzle.eventos.first().id
                                                    }
                                                    menuPuzzle = if (!ilustrado && puzzle.eventos.size > 1) idx else null
                                                },
                                            )
                                            DropdownMenu(
                                                expanded = menuPuzzle == idx,
                                                onDismissRequest = { menuPuzzle = null },
                                                containerColor = tema.fondo,
                                            ) {
                                                Text(
                                                    textoApp(R.string.practica_evento_1_s_2e20d, "Evento · %1\$s", puzzle.display),
                                                    color = tema.textoSecundario,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                                                )
                                                puzzle.eventos.forEach { evento ->
                                                    DropdownMenuItem(
                                                        text = {
                                                            Text(
                                                                if (evento.badge.isEmpty()) nombreEvento(evento)
                                                                else "${nombreEvento(evento)} (${evento.badge})",
                                                                color = tema.texto,
                                                            )
                                                        },
                                                        trailingIcon = if (evento.id == eventoId) {
                                                            { Icon(AppIcons.Check, null, tint = tema.acento, modifier = Modifier.size(18.dp)) }
                                                        } else null,
                                                        onClick = {
                                                            eventoId = evento.id
                                                            menuPuzzle = null
                                                        },
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    repeat(columnas - fila.size) { Spacer(Modifier.weight(1f)) }
                                }
                            }
                        }
                    }
                    if (ilustrado && puzzleActual.eventos.size > 1) {
                        puzzleActual.eventos.forEach { evento ->
                            val seleccionado = evento.id == eventoId
                            val forma = RoundedCornerShape(12.dp)
                            val colorTexto = when {
                                !seleccionado -> tema.texto
                                tema.esPlumon -> tema.acento
                                else -> tema.textoSobreAcento
                            }
                            Row(
                                Modifier.fillMaxWidth().heightIn(min = 44.dp)
                                    .background(if (seleccionado && tema.esHorizonte) tema.acento else tema.superficie, forma)
                                    .then(if (tema.esPlumon) Modifier.marcoPlumon(colorTexto, 2.1.dp, 12.dp)
                                        else Modifier.border(1.dp, tema.linea, forma))
                                    .clip(forma)
                                    .selectable(seleccionado, role = Role.RadioButton) { eventoId = evento.id }
                                    .padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(nombreEvento(evento), Modifier.weight(1f), color = colorTexto, fontWeight = FontWeight.SemiBold)
                                if (evento.badge.isNotEmpty()) Text(evento.badge, color = colorTexto, fontSize = 12.sp)
                                if (seleccionado) Icon(AppIcons.Check, null, tint = colorTexto, modifier = Modifier.size(17.dp))
                            }
                        }
                    }
                }
            }

            val crear = { if (onCrear(nombre, eventoId)) onDismiss() else mostrarAlertaInvalido = true }
            val textoCrear = textoApp(R.string.practica_crear_sesion_69479, "Crear sesión")
            if (tema.esPlumon) {
                val tinta = if (nombre.isNotBlank()) tema.acento else tema.textoTerciario
                Box(Modifier.fillMaxWidth().heightIn(min = 48.dp).marcoPlumon(tinta, 2.6.dp, 12.dp)
                    .clickable(enabled = nombre.isNotBlank(), onClick = crear), contentAlignment = Alignment.Center) {
                    Text(textoCrear, color = tinta, fontWeight = FontWeight.Bold)
                }
            } else {
                AdaptiveActionButton(texto = textoCrear, onClick = crear)
            }
        }
    }

    if (mostrarAlertaInvalido) {
        AlertDialog(
            onDismissRequest = { mostrarAlertaInvalido = false },
            shape = RoundedCornerShape(if (tema.esTerminal || tema.esArcade) 0.dp else if (tema.esPlano) 6.dp else if (tema.esDiario) 12.dp else if (tema.esTicket) 14.dp else 28.dp),
            containerColor = tema.superficie,
            titleContentColor = tema.texto,
            textContentColor = tema.textoSecundario,
            title = {
                Text(
                    if (tema.esArcade || tema.esTicket || tema.esPlano) textoApp(R.string.practica_nombre_invalido_1c9cd, "Nombre inválido").uppercase() else textoApp(R.string.practica_nombre_invalido_1c9cd, "Nombre inválido"),
                    fontFamily = if (tema.esArcade) FuenteArcade else if (tema.esTicket) FuenteTicket else if (tema.esPlano) FuentePlano else FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                )
            },
            text = { Text(textoApp(R.string.practica_el_nombre_no_puede_estar_vacio_y_tiene_un_maximo_d_4b704, "El nombre no puede estar vacío y tiene un máximo de 10 caracteres.")) },
            confirmButton = {
                TextButton(onClick = { mostrarAlertaInvalido = false }) {
                    Text(
                        if (tema.esArcade || tema.esTicket || tema.esPlano) textoApp(R.string.practica_aceptar_d1cdc, "Aceptar").uppercase() else textoApp(R.string.practica_aceptar_d1cdc, "Aceptar"),
                        color = tema.acento,
                        fontFamily = if (tema.esArcade) FuenteArcade else if (tema.esTicket) FuenteTicket else if (tema.esPlano) FuentePlano else FontFamily.Default,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            },
        )
    }
}

@Composable
private fun PuzzleGridCellRetro(
    puzzle: PuzzleOption,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    val bg by animateColorAsState(
        targetValue = if (selected) tema.retroLima else tema.superficie,
        animationSpec = MotionSpecs.colorTween(),
    )
    val fg by animateColorAsState(
        targetValue = if (selected) tema.retroTintaOscura else tema.texto,
        animationSpec = MotionSpecs.colorTween(),
    )
    val shape = RoundedCornerShape(14.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val (px, py) = rememberBrutalPressOffset(interactionSource, 1.5.dp, 2.dp)

    Box(
        modifier = modifier
            .padding(end = 1.5.dp, bottom = 2.dp)
            .drawBehind {
                val r = 14.dp.toPx()
                drawRoundRect(
                    color = tema.sombraBrutal,
                    topLeft = Offset(1.5.dp.toPx(), 2.dp.toPx()),
                    size = size,
                    cornerRadius = CornerRadius(r, r),
                )
            },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .offset(x = px, y = py)
                .height(72.dp)
                .clip(shape)
                .background(bg)
                .border(1.6.dp, tema.bordeBrutal, shape)
                .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
                .padding(horizontal = 4.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterVertically),
        ) {
            IconoPuzzle(categoria = puzzle.id, size = 26.dp, tint = fg)
            Text(
                text = if (puzzle.display.firstOrNull()?.isDigit() == true) {
                    puzzle.display.replace("x", "×")
                } else {
                    puzzle.display
                },
                color = fg,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun PuzzleGridCellAdaptive(
    puzzle: PuzzleOption,
    selected: Boolean,
    eventoSeleccionado: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    val retro = LocalModoRetro.current
    val bg by animateColorAsState(
        targetValue = when {
            selected && retro -> tema.rellenoInvertido
            tema.esPlumon -> tema.fondo
            selected -> tema.acento
            retro -> tema.superficie
            else -> tema.fondo.copy(alpha = 0.55f)
        },
        animationSpec = MotionSpecs.colorTween(),
    )
    val fg by animateColorAsState(
        targetValue = when {
            selected && retro -> tema.textoInvertido
            selected && tema.esPlumon -> tema.acento
            selected -> tema.textoSobreAcento
            else -> tema.texto
        },
        animationSpec = MotionSpecs.colorTween(),
    )
    val iconCat = if (selected) eventoSeleccionado else puzzle.id
    val label = if (selected && !tema.esPlumon && !tema.esHorizonte) {
        val ev = puzzle.eventos.firstOrNull { it.id == eventoSeleccionado } ?: puzzle.eventos.first()
        if (ev.badge.isEmpty()) puzzle.display else "${puzzle.display} ${ev.badge}"
    } else puzzle.display

    val shape = RoundedCornerShape(if (retro) 11.dp else 14.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val (pressX, pressY) = rememberBrutalPressOffset(interactionSource, 2.dp, 2.5.dp, enabled = retro)

    Box(
        modifier = modifier
            .then(
                if (retro) {
                    Modifier
                        .padding(end = 2.dp, bottom = 2.5.dp)
                        .drawBehind {
                            val r = 11.dp.toPx()
                            drawRoundRect(
                                color = tema.sombraBrutal,
                                topLeft = Offset(2.dp.toPx(), 2.5.dp.toPx()),
                                size = size,
                                cornerRadius = CornerRadius(r, r),
                            )
                        }
                } else {
                    Modifier.tactilePressScale(0.93f, interactionSource)
                },
            ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .offset(x = pressX, y = pressY)
                .height(64.dp)
                .clip(shape)
                .background(bg)
                .then(
                    if (retro) Modifier.border(1.6.dp, tema.bordeBrutal, shape)
                    else if (tema.esPlumon) Modifier.marcoPlumon(fg, if (selected) 2.8.dp else 2.dp, 12.dp)
                    else if (!selected) Modifier.border(1.dp, tema.linea.copy(alpha = 0.7f), shape)
                    else Modifier,
                )
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(horizontal = 4.dp),
            ) {
                IconoPuzzle(categoria = iconCat, size = 24.dp, tint = fg)
                Text(
                    text = label,
                    color = fg,
                    fontSize = 10.sp,
                    fontWeight = if (selected || retro) FontWeight.Bold else FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (puzzle.eventos.size > 1 && !selected && !tema.esPlumon && !tema.esHorizonte) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(5.dp)
                        .size(5.5.dp)
                        .clip(CircleShape)
                        .background(tema.acento),
                )
            }
        }
    }
}

@Composable
private fun CrearSesionTerminal(
    nombre: String,
    onNombreChange: (String) -> Unit,
    puzzleIdx: Int,
    eventoId: String,
    onSelectPuzzle: (Int) -> Unit,
    onSelectEvento: (String) -> Unit,
    onCrear: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    val mono = LocalMonoFont.current
    val puzzleActual = PuzzleCatalog.puzzles[puzzleIdx]
    val puedeCrear = nombre.trim().isNotEmpty()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .animateContentSize(MotionSpecs.smoothSpring())
            .background(tema.fondo)
            .padding(bottom = 24.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
                .background(tema.superficie),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = textoApp(R.string.practica_nueva_sesion_96a92, "Nueva sesión"),
                fontFamily = mono,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = tema.texto,
                modifier = Modifier.weight(1f).padding(horizontal = 14.dp),
            )
            Box(Modifier.size(width = 1.dp, height = 46.dp).background(tema.linea))
            TerminalToolbarButton(
                icon = AppIcons.Close,
                contentDescription = textoApp(R.string.practica_cerrar_92eb3, "Cerrar"),
                onClick = onDismiss,
                tint = tema.texto,
            )
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(tema.linea))

        TerminalPaneHeader(
            titulo = textoApp(R.string.practica_nombre_c5afe, "Nombre"),
            acento = tema.terminalOro,
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(tema.superficie)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(tema.fondo)
                    .border(1.dp, tema.linea)
                    .padding(horizontal = 12.dp, vertical = 12.dp),
            ) {
                if (nombre.isEmpty()) {
                    Text(
                        text = textoApp(R.string.practica_nombre_de_la_sesion_3e80d, "Nombre de la sesión"),
                        fontFamily = mono,
                        fontSize = 14.sp,
                        color = tema.textoTerciario,
                    )
                }
                BasicTextField(
                    value = nombre,
                    onValueChange = onNombreChange,
                    singleLine = true,
                    textStyle = TextStyle(
                        fontFamily = mono,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = tema.texto,
                    ),
                    cursorBrush = SolidColor(tema.acento),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Text(
                text = "${contarCaracteresNombreSesion(nombre)}/$LIMITE_NOMBRE_SESION",
                fontFamily = mono,
                fontSize = 11.sp,
                color = if (contarCaracteresNombreSesion(nombre) >= LIMITE_NOMBRE_SESION) tema.colorPeligro else tema.textoSecundario,
                modifier = Modifier.align(Alignment.End),
            )
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(tema.linea))

        TerminalPaneHeader(
            titulo = textoApp(R.string.practica_puzzle_78947, "Puzzle"),
            acento = tema.acento,
        )
        Column(modifier = Modifier.fillMaxWidth().background(tema.superficie)) {
            PuzzleCatalog.puzzles.chunked(4).forEachIndexed { rowIndex, fila ->
                if (rowIndex > 0) {
                    Box(Modifier.fillMaxWidth().height(1.dp).background(tema.terminalDivisorSuave))
                }
                Row(modifier = Modifier.fillMaxWidth()) {
                    for (col in 0 until 4) {
                        if (col > 0) {
                            Box(Modifier.size(width = 1.dp, height = 66.dp).background(tema.terminalDivisorSuave))
                        }
                        val puzzle = fila.getOrNull(col)
                        if (puzzle != null) {
                            val idx = rowIndex * 4 + col
                            val selected = idx == puzzleIdx
                            val label = if (puzzle.display.firstOrNull()?.isDigit() == true) {
                                puzzle.display.replace("x", "×")
                            } else {
                                puzzle.display
                            }
                            val fg = if (selected) tema.acento else tema.texto
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(66.dp)
                                    .background(if (selected) tema.fondo else tema.superficie)
                                    .drawBehind {
                                        if (selected) {
                                            drawRect(
                                                color = tema.acento,
                                                size = androidx.compose.ui.geometry.Size(size.width, 2.dp.toPx()),
                                            )
                                        }
                                    }
                                    .clickable { onSelectPuzzle(idx) }
                                    .padding(horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
                            ) {
                                IconoPuzzle(categoria = puzzle.id, size = 22.dp, tint = fg)
                                Text(
                                    text = label,
                                    fontFamily = mono,
                                    fontSize = 10.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = fg,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        } else {
                            Box(Modifier.weight(1f).height(66.dp).background(tema.superficie))
                        }
                    }
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(tema.linea))

        AnimatedVisibility(
            visible = puzzleActual.eventos.size > 1,
            enter = fadeIn(tween(180)) + expandVertically(MotionSpecs.smoothSpring()),
            exit = fadeOut(tween(140)) + shrinkVertically(MotionSpecs.smoothSpring()),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth().height(44.dp).background(tema.superficie)) {
                    puzzleActual.eventos.forEachIndexed { index, ev ->
                        if (index > 0) {
                            Box(Modifier.size(width = 1.dp, height = 44.dp).background(tema.linea))
                        }
                        val activo = ev.id == eventoId
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .background(if (activo) tema.fondo else tema.superficie)
                                .drawBehind {
                                    if (activo) {
                                        drawRect(
                                            color = tema.terminalOro,
                                            size = androidx.compose.ui.geometry.Size(size.width, 2.dp.toPx()),
                                        )
                                    }
                                }
                                .clickable { onSelectEvento(ev.id) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = nombreEvento(ev),
                                fontFamily = mono,
                                fontSize = 12.sp,
                                fontWeight = if (activo) FontWeight.Bold else FontWeight.Medium,
                                color = if (activo) tema.terminalOro else tema.textoSecundario,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
                Box(Modifier.fillMaxWidth().height(1.dp).background(tema.linea))
            }
        }

        Spacer(Modifier.height(16.dp))
        AdaptiveActionButton(
            texto = textoApp(R.string.practica_crear_sesion_69479, "Crear sesión"),
            onClick = onCrear,
            enabled = puedeCrear,
            modifier = Modifier.padding(horizontal = 14.dp),
        )
    }
}

@Composable
private fun CrearSesionDiario(
    nombre: String,
    onNombreChange: (String) -> Unit,
    puzzleIdx: Int,
    eventoId: String,
    onSelectPuzzle: (Int) -> Unit,
    onSelectEvento: (String) -> Unit,
    onCrear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    val mono = LocalMonoFont.current
    val puzzleActual = PuzzleCatalog.puzzles[puzzleIdx]
    val puedeCrear = nombre.trim().isNotEmpty()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 6.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = textoApp(R.string.practica_nueva_sesion_96a92, "Nueva sesión"),
            fontFamily = FontFamily.Serif,
            fontSize = 24.sp,
            fontWeight = FontWeight.Black,
            color = tema.texto,
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            DiarioEncabezadoSeccion(
                titulo = textoApp(R.string.practica_nombre_de_la_sesion_3e80d, "Nombre de la sesión"),
                colorAcento = tema.diarioCobalto,
                colorTextoTab = tema.diarioTextoSobreTinta,
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .recortePrensaDiario(tema, radio = 6.dp)
                    .padding(horizontal = 14.dp, vertical = 14.dp),
            ) {
                BasicTextField(
                    value = nombre,
                    onValueChange = onNombreChange,
                    singleLine = true,
                    textStyle = TextStyle(
                        fontFamily = FontFamily.Serif,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = tema.texto,
                    ),
                    cursorBrush = SolidColor(tema.diarioBermellon),
                    decorationBox = { inner ->
                        if (nombre.isEmpty()) {
                            Text(
                                text = textoApp(R.string.practica_nombre_4777b, "Nombre"),
                                fontFamily = FontFamily.Serif,
                                fontSize = 16.sp,
                                color = tema.textoTerciario,
                            )
                        }
                        inner()
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            DiarioEncabezadoSeccion(
                titulo = textoApp(R.string.practica_puzzle_78947, "Puzzle"),
                colorAcento = tema.diarioBermellon,
                colorTextoTab = tema.diarioTextoSobreTinta,
            )
            val filas = PuzzleCatalog.puzzles.chunked(3)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                filas.forEach { fila ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        fila.forEach { puzzle ->
                            val idx = PuzzleCatalog.puzzles.indexOf(puzzle)
                            val sel = idx == puzzleIdx
                            val shape = RoundedCornerShape(6.dp)
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(shape)
                                    .background(if (sel) tema.diarioBermellonFondo else tema.superficie)
                                    .border(
                                        width = if (sel) 1.5.dp else 1.dp,
                                        color = if (sel) tema.diarioBermellon else tema.linea.copy(alpha = 0.45f),
                                        shape = shape,
                                    )
                                    .clickable { onSelectPuzzle(idx) }
                                    .padding(vertical = 10.dp, horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                IconoPuzzle(
                                    categoria = puzzle.eventos.first().id,
                                    size = 24.dp,
                                    tint = if (sel) tema.diarioBermellon else tema.texto,
                                    multiplicadorTrazo = 1.25f,
                                )
                                Text(
                                    text = puzzle.display.let { if (it.firstOrNull()?.isDigit() == true) it.replace("x", "×") else it },
                                    fontFamily = mono,
                                    fontSize = 10.5.sp,
                                    fontWeight = if (sel) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    color = if (sel) tema.diarioBermellon else tema.texto,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        repeat(3 - fila.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }

        if (puzzleActual.eventos.size > 1) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                DiarioEncabezadoSeccion(
                    titulo = textoApp(R.string.practica_evento_1_s_2e20d, "Evento").substringBefore("·").trim(),
                    colorAcento = tema.diarioEsmeralda,
                    colorTextoTab = tema.diarioTextoSobreTinta,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    puzzleActual.eventos.forEach { ev ->
                        val sel = ev.id == eventoId
                        val shape = RoundedCornerShape(6.dp)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                                .clip(shape)
                                .background(if (sel) tema.diarioEsmeralda else tema.superficie)
                                .border(
                                    width = 1.3.dp,
                                    color = if (sel) tema.diarioEsmeralda else tema.linea.copy(alpha = 0.45f),
                                    shape = shape,
                                )
                                .clickable { onSelectEvento(ev.id) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = ev.nombre,
                                fontFamily = mono,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (sel) tema.diarioTextoSobreTinta else tema.texto,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }

        AdaptiveActionButton(
            texto = textoApp(R.string.practica_crear_sesion_69479, "Crear sesión"),
            onClick = onCrear,
            enabled = puedeCrear,
            containerColor = tema.diarioBermellon,
            textColor = tema.diarioTextoSobreTinta,
        )
    }
}

@Composable
private fun CrearSesionArcade(
    nombre: String,
    onNombreChange: (String) -> Unit,
    puzzleIdx: Int,
    eventoId: String,
    onSelectPuzzle: (Int) -> Unit,
    onSelectEvento: (String) -> Unit,
    onCrear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    val mono = LocalMonoFont.current
    val puzzleActual = PuzzleCatalog.puzzles[puzzleIdx]
    val puedeCrear = nombre.trim().isNotEmpty()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 6.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = textoApp(R.string.practica_nueva_sesion_96a92, "Nueva sesión").uppercase(),
            fontFamily = FuenteArcade,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = tema.texto,
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ArcadeEncabezadoPellet(
                titulo = textoApp(R.string.practica_nombre_de_la_sesion_3e80d, "Nombre de la sesión"),
                colorAcento = tema.arcadeCian,
                colorTexto = tema.arcadeTextoContraste(tema.arcadeCian),
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .marcoPixelArcade(
                        fondo = tema.arcadeSuperficieProfunda,
                        borde = tema.linea,
                        sombra = tema.arcadeSombra,
                        paso = 4.dp,
                        dobleLinea = false,
                    )
                    .padding(horizontal = 14.dp, vertical = 14.dp),
            ) {
                BasicTextField(
                    value = nombre,
                    onValueChange = onNombreChange,
                    singleLine = true,
                    textStyle = TextStyle(
                        fontFamily = mono,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = tema.texto,
                    ),
                    cursorBrush = SolidColor(tema.arcadeAmarillo),
                    decorationBox = { inner ->
                        if (nombre.isEmpty()) {
                            Text(
                                text = textoApp(R.string.practica_nombre_4777b, "Nombre"),
                                fontFamily = mono,
                                fontSize = 16.sp,
                                color = tema.textoTerciario,
                            )
                        }
                        inner()
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ArcadeEncabezadoPellet(
                titulo = textoApp(R.string.practica_puzzle_78947, "Puzzle"),
                colorAcento = tema.arcadeAmarillo,
                colorTexto = tema.arcadeTextoContraste(tema.arcadeAmarillo),
            )
            val filas = PuzzleCatalog.puzzles.chunked(3)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                filas.forEach { fila ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        fila.forEach { puzzle ->
                            val idx = PuzzleCatalog.puzzles.indexOf(puzzle)
                            val sel = idx == puzzleIdx
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .marcoPixelArcade(
                                        fondo = if (sel) tema.arcadeAmarilloFondo else tema.arcadeSuperficieProfunda,
                                        borde = if (sel) tema.arcadeAmarillo else tema.linea,
                                        sombra = tema.arcadeSombra,
                                        paso = 3.5.dp,
                                        dobleLinea = false,
                                        offsetSombraX = 1.5.dp,
                                        offsetSombraY = if (sel) 3.dp else 2.dp,
                                    )
                                    .clickable { onSelectPuzzle(idx) }
                                    .padding(vertical = 10.dp, horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                IconoPuzzle(
                                    categoria = puzzle.eventos.first().id,
                                    size = 24.dp,
                                    tint = if (sel) tema.arcadeAmarillo else tema.texto,
                                    multiplicadorTrazo = 1.25f,
                                )
                                Text(
                                    text = puzzle.display.let { if (it.firstOrNull()?.isDigit() == true) it.replace("x", "×") else it },
                                    fontFamily = FuenteArcade,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (sel) tema.arcadeAmarillo else tema.texto,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        repeat(3 - fila.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }

        if (puzzleActual.eventos.size > 1) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ArcadeEncabezadoPellet(
                    titulo = textoApp(R.string.practica_evento_1_s_2e20d, "Evento").substringBefore("·").trim(),
                    colorAcento = tema.arcadeVerde,
                    colorTexto = tema.arcadeTextoContraste(tema.arcadeVerde),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    puzzleActual.eventos.forEach { ev ->
                        val sel = ev.id == eventoId
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .marcoPixelArcade(
                                    fondo = if (sel) tema.arcadeVerde else tema.arcadeSuperficieProfunda,
                                    borde = if (sel) tema.arcadeSombra else tema.linea,
                                    sombra = tema.arcadeSombra,
                                    paso = 3.dp,
                                    dobleLinea = false,
                                    offsetSombraX = 1.5.dp,
                                    offsetSombraY = 2.dp,
                                )
                                .height(38.dp)
                                .clickable { onSelectEvento(ev.id) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = ev.nombre.uppercase(),
                                fontFamily = FuenteArcade,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (sel) tema.arcadeTextoContraste(tema.arcadeVerde) else tema.texto,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }

        ArcadeBotonTextoPixel(
            texto = textoApp(R.string.practica_crear_sesion_69479, "Crear sesión"),
            onClick = onCrear,
            enabled = puedeCrear,
            containerColor = tema.arcadeAmarillo,
            textColor = tema.arcadeTextoContraste(tema.arcadeAmarillo),
        )
    }
}

@Composable
private fun CrearSesionTicket(
    nombre: String,
    onNombreChange: (String) -> Unit,
    puzzleIdx: Int,
    eventoId: String,
    onSelectPuzzle: (Int) -> Unit,
    onSelectEvento: (String) -> Unit,
    onCrear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    val mono = LocalMonoFont.current
    val puzzleActual = PuzzleCatalog.puzzles[puzzleIdx]
    val puedeCrear = nombre.trim().isNotEmpty()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 6.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = textoApp(R.string.practica_nueva_sesion_96a92, "Nueva sesión").uppercase(),
            fontFamily = FuenteTicket,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = tema.texto,
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            TicketSeparadorCorte(
                titulo = textoApp(R.string.practica_nombre_de_la_sesion_3e80d, "Nombre de la sesión"),
                colorAcento = tema.ticketIndigo,
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .reciboDentadoDoble(
                        fondo = tema.superficie,
                        borde = tema.ticketBorde,
                        sombra = tema.ticketSombra,
                        franjaSuperior = tema.ticketIndigo,
                    )
                    .padding(start = 14.dp, end = 14.dp, top = 16.dp, bottom = 14.dp),
            ) {
                BasicTextField(
                    value = nombre,
                    onValueChange = onNombreChange,
                    singleLine = true,
                    textStyle = TextStyle(
                        fontFamily = mono,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = tema.texto,
                    ),
                    cursorBrush = SolidColor(tema.ticketCoral),
                    decorationBox = { inner ->
                        if (nombre.isEmpty()) {
                            Text(
                                text = textoApp(R.string.practica_nombre_4777b, "Nombre"),
                                fontFamily = mono,
                                fontSize = 16.sp,
                                color = tema.textoTerciario,
                            )
                        }
                        inner()
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            TicketSeparadorCorte(
                titulo = textoApp(R.string.practica_puzzle_78947, "Puzzle"),
                colorAcento = tema.ticketCoral,
            )
            val filas = PuzzleCatalog.puzzles.chunked(3)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                filas.forEach { fila ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        fila.forEach { puzzle ->
                            val idx = PuzzleCatalog.puzzles.indexOf(puzzle)
                            val sel = idx == puzzleIdx
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .tarjetaBoletoCine(
                                        fondo = if (sel) tema.ticketCoralFondo else tema.superficie,
                                        borde = if (sel) tema.ticketCoral else tema.ticketBorde,
                                        sombra = tema.ticketSombra,
                                        muesca = 4.5.dp,
                                        grosorBorde = if (sel) 1.5.dp else 1.1.dp,
                                        offsetSombraX = 1.dp,
                                        offsetSombraY = if (sel) 3.dp else 2.dp,
                                    )
                                    .clickable { onSelectPuzzle(idx) }
                                    .padding(vertical = 10.dp, horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                IconoPuzzle(
                                    categoria = puzzle.eventos.first().id,
                                    size = 24.dp,
                                    tint = if (sel) tema.ticketCoral else tema.texto,
                                    multiplicadorTrazo = 1.25f,
                                )
                                Text(
                                    text = puzzle.display.let { if (it.firstOrNull()?.isDigit() == true) it.replace("x", "×") else it },
                                    fontFamily = FuenteTicket,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (sel) tema.ticketCoral else tema.texto,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        repeat(3 - fila.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }

        if (puzzleActual.eventos.size > 1) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TicketSeparadorCorte(
                    titulo = textoApp(R.string.practica_evento_1_s_2e20d, "Evento").substringBefore("·").trim(),
                    colorAcento = tema.ticketTeal,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    puzzleActual.eventos.forEach { ev ->
                        val sel = ev.id == eventoId
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .tarjetaBoletoCine(
                                    fondo = if (sel) tema.ticketTeal else tema.superficie,
                                    borde = if (sel) tema.ticketTeal else tema.ticketBorde,
                                    sombra = tema.ticketSombra,
                                    muesca = 4.dp,
                                    grosorBorde = 1.1.dp,
                                    offsetSombraX = 1.dp,
                                    offsetSombraY = 2.dp,
                                )
                                .height(38.dp)
                                .clickable { onSelectEvento(ev.id) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = ev.nombre.uppercase(),
                                fontFamily = FuenteTicket,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (sel) tema.ticketTextoContraste(tema.ticketTeal) else tema.texto,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }

        TicketBotonAccion(
            texto = textoApp(R.string.practica_crear_sesion_69479, "Crear sesión"),
            onClick = onCrear,
            enabled = puedeCrear,
            containerColor = tema.ticketCoral,
            contentColor = tema.ticketTextoContraste(tema.ticketCoral),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun CrearSesionPlano(
    nombre: String,
    onNombreChange: (String) -> Unit,
    puzzleIdx: Int,
    eventoId: String,
    onSelectPuzzle: (Int) -> Unit,
    onSelectEvento: (String) -> Unit,
    onCrear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    val mono = LocalMonoFont.current
    val puzzleActual = PuzzleCatalog.puzzles[puzzleIdx]
    val puedeCrear = nombre.trim().isNotEmpty()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .animateContentSize(MotionSpecs.smoothSpring())
            .padding(horizontal = 18.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = textoApp(R.string.practica_nueva_sesion_96a92, "Nueva sesión").uppercase(),
            fontFamily = FuentePlano,
            fontWeight = FontWeight.Bold,
            fontSize = 26.sp,
            letterSpacing = 0.8.sp,
            color = tema.texto,
        )

        CotaSeccionPlano(
            titulo = textoApp(R.string.practica_nombre_de_la_sesion_3e80d, "Nombre de la sesión"),
            colorAcento = tema.planoCian,
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .marcoCrucePlano(
                    fondo = tema.superficie,
                    borde = tema.planoBorde,
                    colorEscuadra = tema.planoCian,
                    overshoot = 6.dp,
                    largoEscuadra = 12.dp,
                    grosorBorde = 1.4.dp,
                )
                .padding(horizontal = 14.dp, vertical = 14.dp),
        ) {
            androidx.compose.foundation.text.BasicTextField(
                value = nombre,
                onValueChange = onNombreChange,
                singleLine = true,
                textStyle = TextStyle(
                    fontFamily = mono,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = tema.texto,
                ),
                cursorBrush = SolidColor(tema.planoCian),
                decorationBox = { inner ->
                    if (nombre.isEmpty()) {
                        Text(
                            text = textoApp(R.string.practica_nombre_4777b, "Nombre"),
                            fontFamily = mono,
                            fontSize = 17.sp,
                            color = tema.textoTerciario,
                        )
                    }
                    inner()
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }

        CotaSeccionPlano(
            titulo = textoApp(R.string.practica_puzzle_78947, "Puzzle"),
            colorAcento = tema.planoCian,
        )

        val filas = remember { PuzzleCatalog.puzzles.chunked(3) }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            filas.forEachIndexed { rIdx, fila ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    fila.forEachIndexed { cIdx, puzzle ->
                        val idx = rIdx * 3 + cIdx
                        val activo = idx == puzzleIdx
                        val colorCapa = tema.planoCapaColor(idx)
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .placaChaflanPlano(
                                    fondo = if (activo) tema.planoHeroFondo else tema.superficie,
                                    borde = if (activo) tema.planoCian else tema.planoBorde,
                                    chaflan = 7.dp,
                                    grosorBorde = if (activo) 1.6.dp else 1.2.dp,
                                )
                                .selectable(selected = activo, role = Role.RadioButton) { onSelectPuzzle(idx) }
                                .padding(horizontal = 8.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            IconoPuzzle(
                                categoria = puzzle.eventos.first().id,
                                size = 24.dp,
                                tint = if (activo) androidx.compose.ui.graphics.Color.White else colorCapa,
                            )
                            Text(
                                text = puzzle.display.let { if (it.firstOrNull()?.isDigit() == true) it.replace("x", "×") else it },
                                fontFamily = FuentePlano,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp,
                                color = if (activo) androidx.compose.ui.graphics.Color.White else tema.texto,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    repeat(3 - fila.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }

        if (puzzleActual.eventos.size > 1) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                puzzleActual.eventos.forEach { ev ->
                    val activo = ev.id == eventoId
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .placaChaflanPlano(
                                fondo = if (activo) tema.planoCian else tema.planoSuperficieProfunda,
                                borde = if (activo) tema.planoCian else tema.planoBorde,
                                chaflan = 6.dp,
                                grosorBorde = 1.3.dp,
                            )
                            .selectable(selected = activo, role = Role.RadioButton) { onSelectEvento(ev.id) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = ev.id.uppercase(),
                            fontFamily = FuentePlano,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp,
                            color = if (activo) tema.textoSobre(tema.planoCian) else tema.texto,
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        PlanoBotonAccion(
            texto = textoApp(R.string.practica_crear_sesion_69479, "Crear sesión"),
            onClick = onCrear,
            enabled = puedeCrear,
            containerColor = tema.planoCian,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CrearSesionRetroPreview() {
    TimeCuberTheme(TemaVisual.RetroClaro) {
        Column(modifier = Modifier.background(TemaVisual.RetroClaro.fondo).padding(top = 16.dp)) {
            CrearSesionContent({ _, _ -> true }, {})
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CrearSesionNormalPreview() {
    TimeCuberTheme(TemaApp.AZUL_NOCHE) {
        Column(modifier = Modifier.background(TemaApp.AZUL_NOCHE.superficie).padding(top = 16.dp)) {
            CrearSesionContent({ _, _ -> true }, {})
        }
    }
}
