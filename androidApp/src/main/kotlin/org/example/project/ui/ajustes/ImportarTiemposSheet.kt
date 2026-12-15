package org.example.project.ui.ajustes

import org.example.project.R
import org.example.project.platform.textoApp
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.example.project.domain.importacion.FuenteImportacion
import org.example.project.domain.importacion.ImportacionTiempos
import org.example.project.domain.importacion.SesionImportada
import org.example.project.platform.rememberTextFilePicker
import org.example.project.ui.ticket.ticketBorde
import org.example.project.ui.plano.planoBorde
import org.example.project.theme.LocalModoRetro
import org.example.project.theme.LocalMonoFont
import org.example.project.theme.LocalTemaApp
import org.example.project.ui.arcade.arcadeCian
import org.example.project.ui.arcade.arcadeSuperficieProfunda
import org.example.project.theme.TemaApp
import org.example.project.theme.TemaVisual
import org.example.project.ui.components.AdaptiveActionButton
import org.example.project.ui.components.AdaptiveCard
import org.example.project.ui.components.AdaptiveSectionHeader
import org.example.project.ui.components.BrutalCard
import org.example.project.ui.components.BrutalIconButton
import org.example.project.ui.components.BrutalPillTag
import org.example.project.ui.components.TimeCuberTheme
import org.example.project.ui.icons.AppIcons
import org.example.project.ui.icons.IconoPuzzle
import org.example.project.ui.diario.DiarioDragHandle
import org.example.project.ui.diario.diarioReglaSuave
import org.example.project.ui.terminal.terminalDivisorSuave

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImportarTiemposSheet(
    idsSesionesExistentes: Set<String>,
    onImportarSesiones: (List<SesionImportada>) -> Int,
    onDismiss: () -> Unit,
) {
    val tema = LocalTemaApp.current
    val retro = LocalModoRetro.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = RoundedCornerShape(if (tema.esTerminal || tema.esArcade) 0.dp else if (tema.esPlano) 8.dp else if (tema.esDiario) 12.dp else if (tema.esTicket) 16.dp else 28.dp),
        containerColor = if (retro || tema.esTerminal || tema.esDiario || tema.esTicket || tema.esArcade || tema.esPlano) tema.fondo else tema.superficie,
        contentColor = tema.texto,
        dragHandle = {
            if (tema.esTerminal || tema.esArcade) {
                Box(
                    Modifier.fillMaxWidth().background(if (tema.esArcade) tema.arcadeSuperficieProfunda else tema.superficie).padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(Modifier.size(40.dp, 4.dp).background(if (tema.esArcade) tema.arcadeCian else tema.linea))
                }
            } else if (tema.esTicket || tema.esPlano) {
                Box(
                    Modifier.fillMaxWidth().background(tema.fondo).padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(Modifier.size(40.dp, 4.dp).background(if (tema.esPlano) tema.planoBorde else tema.ticketBorde, RoundedCornerShape(2.dp)))
                }
            } else if (tema.esDiario) {
                DiarioDragHandle()
            } else {
                androidx.compose.material3.BottomSheetDefaults.DragHandle()
            }
        },
    ) {
        ImportarTiemposContent(
            idsSesionesExistentes = idsSesionesExistentes,
            onImportarSesiones = onImportarSesiones,
            onDismiss = onDismiss,
        )
    }
}

@Composable
fun ImportarTiemposContent(
    idsSesionesExistentes: Set<String>,
    onImportarSesiones: (List<SesionImportada>) -> Int,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    val retro = LocalModoRetro.current
    val scope = rememberCoroutineScope()

    var fuente by remember { mutableStateOf(FuenteImportacion.CS_TIMER) }
    var importacion by remember { mutableStateOf<ImportacionTiempos?>(null) }
    var leyendo by remember { mutableStateOf(false) }
    var guardando by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var sesionesCreadas by remember { mutableStateOf<Int?>(null) }

    val abrirPicker = rememberTextFilePicker(
        onFileLoaded = { archivo ->
            error = null
            importacion = null
            leyendo = true
            scope.launch {
                try {
                    val resultado = withContext(Dispatchers.Default) {
                        fuente.interpretar(archivo.contenido, archivo.nombreArchivo)
                    }
                    importacion = resultado
                } catch (e: Exception) {
                    error = e.message ?: textoApp(R.string.base_e73e2989f0, "No se pudo leer el archivo seleccionado.")
                } finally {
                    leyendo = false
                }
            }
        },
        onError = { mensaje ->
            leyendo = false
            error = mensaje
        },
    )

    val sesionesNuevas = remember(importacion, idsSesionesExistentes) {
        importacion?.sesiones?.filter { it.id !in idsSesionesExistentes } ?: emptyList()
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Cabecera
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = textoApp(R.string.base_163047ff71, "Importar tiempos"),
                color = tema.texto,
                fontSize = if (retro) 28.sp else 20.sp,
                fontWeight = if (retro) FontWeight.Black else FontWeight.Bold,
                letterSpacing = if (retro) (-0.7).sp else 0.sp,
            )
            if (retro) {
                BrutalIconButton(
                    icon = AppIcons.Close,
                    contentDescription = textoApp(R.string.base_92eb39a140, "Cerrar"),
                    onClick = onDismiss,
                    containerColor = tema.retroAmarillo,
                    tint = tema.retroTintaOscura,
                    size = 44.dp,
                )
            } else {
                TextButton(onClick = onDismiss) {
                    Text(textoApp(R.string.base_92eb39a140, "Cerrar"), color = tema.acento, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        val creadas = sesionesCreadas
        val resultado = importacion

        when {
            creadas != null -> {
                if (retro) {
                    BrutalCard(radius = 20.dp, containerColor = tema.retroMenta) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = textoApp(R.string.base_8da0ba8783, "IMPORTACIÓN COMPLETADA"),
                                fontFamily = LocalMonoFont.current,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = tema.retroTintaOscura.copy(alpha = 0.78f),
                            )
                            Text(
                                text = textoApp(R.string.base_fmt_sesiones_creadas, "Sesiones creadas: %1\$s", formatoEntero(creadas)),
                                fontFamily = LocalMonoFont.current,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black,
                                color = tema.retroTintaOscura,
                            )
                        }
                    }
                } else {
                    AdaptiveCard(radius = 16.dp) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = textoApp(R.string.base_fmt_sesiones_creadas, "Sesiones creadas: %1\$s", formatoEntero(creadas)),
                                color = tema.texto,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = textoApp(R.string.base_ab29d0db64, "Ya puedes seleccionarlas en la pestaña Sesiones."),
                                color = tema.textoSecundario,
                                fontSize = 13.sp,
                            )
                        }
                    }
                }

                AdaptiveActionButton(
                    texto = textoApp(R.string.base_8ddd8d8839, "Listo"),
                    containerColor = if (retro) tema.retroLima else tema.acento,
                    textColor = if (retro) tema.retroTintaOscura else tema.textoSobreAcento,
                    onClick = onDismiss,
                )
            }

            leyendo || guardando -> {
                AdaptiveCard(radius = if (retro) 20.dp else 16.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(22.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally),
                    ) {
                        CircularProgressIndicator(
                            strokeWidth = 2.5.dp,
                            color = if (retro) tema.texto else tema.acento,
                            modifier = Modifier.size(22.dp),
                        )
                        Text(
                            text = if (guardando) textoApp(R.string.base_ae03adc316, "Guardando sesiones…") else textoApp(R.string.base_503083ca00, "Leyendo respaldo…"),
                            fontFamily = if (retro) LocalMonoFont.current else FontFamily.Default,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = tema.texto,
                        )
                    }
                }
            }

            resultado != null -> {
                val repetidas = resultado.sesiones.size - sesionesNuevas.size
                val cantidadTiempos = remember(sesionesNuevas) { sesionesNuevas.sumOf { it.tiempos.size } }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    AdaptiveSectionHeader(
                        titulo = textoApp(R.string.base_fmt_archivo_de, "Archivo de %1\$s", fuente.titulo),
                        retroContainerColor = tema.retroCielo,
                    )
                    AdaptiveCard(radius = if (retro) 22.dp else 16.dp) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            FilaResumenImportacion(textoApp(R.string.base_783144380e, "Sesiones nuevas"), formatoEntero(sesionesNuevas.size))
                            FilaResumenImportacion(textoApp(R.string.base_9374fb4a80, "Tiempos a importar"), formatoEntero(cantidadTiempos))
                            if (resultado.sesionesOmitidas > 0) {
                                FilaResumenImportacion(textoApp(R.string.base_4b4eba8cfd, "Puzzles no compatibles"), formatoEntero(resultado.sesionesOmitidas))
                                FilaResumenImportacion(textoApp(R.string.base_80a75aabe0, "Tiempos omitidos"), formatoEntero(resultado.tiemposOmitidos))
                            }
                            if (repetidas > 0) {
                                FilaResumenImportacion(textoApp(R.string.base_b9eb77abe7, "Sesiones ya importadas"), formatoEntero(repetidas))
                            }
                        }
                    }

                    if (fuente == FuenteImportacion.TWISTY_TIMER && sesionesNuevas.isNotEmpty()) {
                        Text(
                            text = textoApp(R.string.base_ba7483b93b, "Twisty Timer exporta los +2 incluidos en el tiempo final."),
                            fontFamily = if (retro) LocalMonoFont.current else FontFamily.Default,
                            color = tema.textoSecundario,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 4.dp),
                        )
                    }
                }

                // Botones de acción
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    AdaptiveActionButton(
                        enabled = sesionesNuevas.isNotEmpty(),
                        texto = textoApp(R.string.base_05f95a53b5, "Importar sesiones"),
                        containerColor = if (retro) tema.retroLima else tema.acento,
                        textColor = if (retro) tema.retroTintaOscura else tema.textoSobreAcento,
                        onClick = {
                            guardando = true
                            error = null
                            scope.launch {
                                try {
                                    val total = withContext(Dispatchers.Default) {
                                        onImportarSesiones(sesionesNuevas)
                                    }
                                    sesionesCreadas = total
                                } catch (e: Exception) {
                                    error = textoApp(R.string.base_fmt_guardar_sesiones_error, "No se pudieron guardar las sesiones. %1\$s", e.message.orEmpty()).trim()
                                } finally {
                                    guardando = false
                                }
                            }
                        },
                    )

                    if (retro) {
                        BrutalCard(
                            radius = 14.dp,
                            containerColor = tema.superficie,
                            shadowX = 2.dp,
                            shadowY = 3.dp,
                            onClick = { abrirPicker() },
                        ) {
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 13.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = textoApp(R.string.base_e0a0233e09, "ELEGIR OTRO ARCHIVO"),
                                    fontFamily = LocalMonoFont.current,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Black,
                                    color = tema.texto,
                                )
                            }
                        }
                    } else if (tema.esTerminal) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .background(tema.superficie)
                                .border(1.dp, tema.linea)
                                .clickable { abrirPicker() },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = textoApp(R.string.base_c0298c1d9d, "Elegir otro archivo").uppercase(),
                                fontFamily = LocalMonoFont.current,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = tema.acento,
                            )
                        }
                    } else {
                        TextButton(
                            onClick = { abrirPicker() },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(textoApp(R.string.base_c0298c1d9d, "Elegir otro archivo"), color = tema.acento, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                // Lista previa de sesiones detectadas
                if (sesionesNuevas.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        AdaptiveSectionHeader(
                            titulo = textoApp(R.string.base_fmt_sesiones, "Sesiones (%1\$s)", sesionesNuevas.size),
                            retroContainerColor = tema.retroLila,
                        )
                        AdaptiveCard(radius = if (retro) 22.dp else 16.dp) {
                            LazyColumn(
                                modifier = Modifier.fillMaxWidth().heightIn(max = 280.dp),
                            ) {
                                itemsIndexed(sesionesNuevas, key = { _, s -> s.id }) { idx, sesion ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    ) {
                                        if (retro) {
                                            Box(
                                                modifier = Modifier
                                                    .size(38.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(tema.retroLila)
                                                    .border(1.4.dp, tema.bordeBrutal, RoundedCornerShape(10.dp)),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                IconoPuzzle(categoria = sesion.categoria, size = 22.dp, tint = tema.retroTintaOscura)
                                            }
                                        } else {
                                            IconoPuzzle(categoria = sesion.categoria, size = 24.dp, tint = tema.acento)
                                        }
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(
                                                text = sesion.nombre,
                                                color = tema.texto,
                                                fontSize = 15.sp,
                                                fontWeight = if (retro) FontWeight.ExtraBold else FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                text = sesion.categoria,
                                                fontFamily = if (retro) LocalMonoFont.current else FontFamily.Default,
                                                color = tema.textoSecundario,
                                                fontSize = 12.sp,
                                                fontWeight = if (retro) FontWeight.Bold else FontWeight.SemiBold,
                                            )
                                        }
                                        Text(
                                            text = formatoEntero(sesion.tiempos.size),
                                            style = TextStyle(
                                                fontFamily = LocalMonoFont.current,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Black,
                                                fontFeatureSettings = "tnum",
                                            ),
                                            color = tema.texto,
                                        )
                                    }
                                    if (idx < sesionesNuevas.lastIndex) {
                                        HorizontalDivider(color = if (tema.esTerminal) tema.terminalDivisorSuave else if (tema.esDiario) tema.diarioReglaSuave else tema.linea.copy(alpha = if (retro) 0.18f else 0.45f))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            else -> {
                // Paso 1: Elegir origen (csTimer, CubeTime, Twisty Timer)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    AdaptiveSectionHeader(
                        titulo = textoApp(R.string.base_ef027c2eb7, "Importar desde"),
                        retroContainerColor = tema.retroLima,
                    )
                    if (retro) {
                        BrutalCard(radius = 22.dp, containerColor = tema.superficie) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                FuenteImportacion.entries.forEach { opcion ->
                                    FilaFuenteRetro(
                                        opcion = opcion,
                                        onClick = {
                                            fuente = opcion
                                            error = null
                                            abrirPicker()
                                        },
                                    )
                                }
                            }
                        }
                    } else {
                        AdaptiveCard(radius = 16.dp) {
                            FuenteImportacion.entries.forEachIndexed { idx, opcion ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .alpha(if (opcion.disponible) 1f else 0.48f)
                                        .then(
                                            if (opcion.disponible) {
                                                Modifier.clickable {
                                                    fuente = opcion
                                                    error = null
                                                    abrirPicker()
                                                }
                                            } else Modifier,
                                        )
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Text(
                                        text = opcion.titulo,
                                        color = tema.texto,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.weight(1f),
                                    )
                                    if (opcion.disponible) {
                                        Icon(AppIcons.Folder, null, tint = tema.acento, modifier = Modifier.size(20.dp))
                                    } else {
                                        Text(textoApp(R.string.base_6be60f8255, "Próximamente"), color = tema.textoSecundario, fontSize = 12.sp)
                                    }
                                }
                                if (idx < FuenteImportacion.entries.lastIndex) {
                                    HorizontalDivider(
                                        color = if (tema.esTerminal) tema.terminalDivisorSuave else tema.linea.copy(alpha = 0.45f),
                                        modifier = if (tema.esTerminal) Modifier else Modifier.padding(start = 16.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        val err = error
        if (err != null) {
            if (retro) {
                BrutalCard(radius = 16.dp, containerColor = tema.retroCoral) {
                    Text(
                        text = err,
                        fontFamily = LocalMonoFont.current,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = tema.retroTintaOscura,
                        lineHeight = 18.sp,
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                    )
                }
            } else {
                Text(
                    text = err,
                    color = tema.colorPeligro,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
            }
        }
    }
}

@Composable
private fun FilaFuenteRetro(
    opcion: FuenteImportacion,
    onClick: () -> Unit,
) {
    val tema = LocalTemaApp.current
    val bg = when {
        !opcion.disponible -> tema.superficie
        opcion == FuenteImportacion.CS_TIMER -> tema.retroAmarillo
        else -> tema.retroLila
    }
    val fg = if (opcion.disponible) tema.retroTintaOscura else tema.texto
    BrutalCard(
        radius = 14.dp,
        containerColor = bg,
        shadowX = if (opcion.disponible) 2.dp else 0.dp,
        shadowY = if (opcion.disponible) 3.dp else 0.dp,
        onClick = if (opcion.disponible) onClick else null,
        modifier = Modifier.alpha(if (opcion.disponible) 1f else 0.52f),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = opcion.titulo,
                fontFamily = LocalMonoFont.current,
                fontSize = 15.sp,
                fontWeight = FontWeight.Black,
                color = fg,
                modifier = Modifier.weight(1f),
            )
            if (opcion.disponible) {
                Icon(AppIcons.Folder, textoApp(R.string.base_922b4e32db, "Seleccionar archivo"), tint = fg, modifier = Modifier.size(20.dp))
            } else {
                BrutalPillTag(
                    texto = textoApp(R.string.base_pronto, "PRONTO"),
                    containerColor = tema.superficie,
                    textColor = tema.textoSecundario,
                )
            }
        }
    }
}

@Composable
private fun FilaResumenImportacion(
    etiqueta: String,
    valor: String,
) {
    val tema = LocalTemaApp.current
    val retro = LocalModoRetro.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = etiqueta,
            color = tema.textoSecundario,
            fontSize = 14.sp,
            fontWeight = if (retro) FontWeight.Bold else FontWeight.SemiBold,
        )
        Text(
            text = valor,
            style = TextStyle(
                fontFamily = if (retro) LocalMonoFont.current else FontFamily.Default,
                fontSize = 15.sp,
                fontWeight = FontWeight.Black,
                fontFeatureSettings = "tnum",
            ),
            color = tema.texto,
        )
    }
}

private fun formatoEntero(valor: Int): String {
    val s = valor.toString()
    val sb = StringBuilder(s.length + s.length / 3)
    var count = 0
    for (i in s.lastIndex downTo 0) {
        if (count > 0 && count % 3 == 0) sb.append(',')
        sb.append(s[i])
        count++
    }
    return sb.reverse().toString()
}

@Preview(showBackground = true)
@Composable
private fun ImportarTiemposRetroPreview() {
    TimeCuberTheme(TemaVisual.RetroClaro) {
        Column(modifier = Modifier.background(TemaVisual.RetroClaro.fondo).padding(top = 12.dp)) {
            ImportarTiemposContent(emptySet(), { it.size }, {})
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ImportarTiemposNormalPreview() {
    TimeCuberTheme(TemaApp.AZUL_NOCHE) {
        Column(modifier = Modifier.background(TemaApp.AZUL_NOCHE.superficie).padding(top = 12.dp)) {
            ImportarTiemposContent(emptySet(), { it.size }, {})
        }
    }
}
