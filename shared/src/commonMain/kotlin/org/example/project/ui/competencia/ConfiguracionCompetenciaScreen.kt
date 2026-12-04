package org.example.project.ui.competencia

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.model.ConfiguracionCompetencia
import org.example.project.model.parsearMetaCompetencia
import org.example.project.theme.LocalTemaApp
import org.example.project.theme.LocalMonoFont
import org.example.project.ui.icons.AppIcons
import org.example.project.ui.components.AdaptiveCard
import org.example.project.ui.components.BrutalCard

private fun finalidadMeta(nombres: List<String>, indice: Int): String =
    if (indice == nombres.lastIndex) "Para ganar la final" else when (nombres[indice + 1]) {
        "Segunda ronda" -> "Para pasar a la segunda ronda"
        "Semifinal" -> "Para pasar a la semifinal"
        else -> "Para pasar a la final"
    }

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun ConfiguracionCompetenciaScreen(onIniciar: (ConfiguracionCompetencia) -> Unit, modifier: Modifier = Modifier) {
    val tema = LocalTemaApp.current
    val foco = LocalFocusManager.current
    var categoria by remember { mutableStateOf("3x3") }
    var cantidad by remember { mutableIntStateOf(3) }
    val entradas = remember { mutableStateMapOf<String, String>() }
    var error by remember { mutableStateOf(false) }
    var menu by remember { mutableStateOf(false) }
    val nombres = ConfiguracionCompetencia.nombresRondas(cantidad)
    val seleccion = remember(tema.texto) {
        TextSelectionColors(handleColor = tema.texto, backgroundColor = tema.texto.copy(alpha = 0.25f))
    }

    Column(
        modifier.fillMaxSize().background(tema.fondo).verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        BloqueConfiguracion("Categoría", tema.retroLila) {
            Column(Modifier.padding(horizontal = 12.dp, vertical = 4.dp)) {
                Box {
                    Row(
                        Modifier.heightIn(min = 48.dp).clickable { menu = true }.padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(categoria, color = tema.texto, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Normal)
                        CompositionLocalProvider(LocalContentColor provides tema.texto) {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = menu)
                        }
                    }
                    DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                        ConfiguracionCompetencia.categorias.forEach { opcion ->
                            DropdownMenuItem(text = { Text(opcion) }, onClick = { categoria = opcion; menu = false })
                        }
                    }
                }
                Row(Modifier.fillMaxWidth().padding(bottom = 10.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Formato", color = tema.texto, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Normal)
                    Text(ConfiguracionCompetencia(categoria, List(cantidad) { 100L }).formato.titulo, color = tema.texto, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Normal)
                }
            }
        }
        BloqueConfiguracion("Rondas", tema.retroAmarillo) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    (1..4).forEach { numero ->
                        val activo = cantidad == numero
                        FilterChip(
                            selected = activo,
                            onClick = { cantidad = numero },
                            modifier = Modifier.weight(1f),
                            label = { Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { Text("$numero") } },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = tema.superficie,
                                labelColor = tema.texto,
                                selectedContainerColor = tema.rellenoInvertido,
                                selectedLabelColor = tema.textoInvertido,
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true, selected = activo,
                                borderColor = tema.linea, selectedBorderColor = tema.rellenoInvertido,
                            ),
                        )
                    }
                }
                Text(nombres.joinToString(" · "), color = tema.textoSecundario, style = MaterialTheme.typography.bodySmall)
            }
        }
        BloqueConfiguracion("Metas en segundos", tema.retroMenta) {
            Column(Modifier.padding(horizontal = 12.dp, vertical = 4.dp)) {
                CompositionLocalProvider(LocalTextSelectionColors provides seleccion) {
                    nombres.forEachIndexed { i, _ ->
                        val finalidad = finalidadMeta(nombres, i)
                        Row(Modifier.fillMaxWidth().heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(finalidad, modifier = Modifier.weight(1f), color = tema.texto, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Normal)
                            BasicTextField(
                                value = entradas[finalidad].orEmpty(),
                                onValueChange = { entradas[finalidad] = it; error = false },
                                modifier = Modifier.widthIn(min = 76.dp, max = 110.dp).semantics { contentDescription = finalidad },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyLarge.copy(color = tema.texto, textAlign = TextAlign.End, fontWeight = FontWeight.Normal),
                                cursorBrush = SolidColor(tema.texto),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = if (i == nombres.lastIndex) ImeAction.Done else ImeAction.Next),
                                keyboardActions = KeyboardActions(onNext = { foco.moveFocus(FocusDirection.Next) }, onDone = { foco.clearFocus() }),
                                decorationBox = { campo ->
                                    Box(Modifier.fillMaxWidth().heightIn(min = 48.dp), contentAlignment = Alignment.CenterEnd) {
                                        if (entradas[finalidad].isNullOrEmpty()) Text("0.00", color = tema.textoSecundario, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.End)
                                        campo()
                                    }
                                },
                            )
                        }
                    }
                }
            }
        }
        if (error) Text("Escribe una meta positiva por ronda con hasta dos decimales.", color = if (tema.esRetro && !tema.esOscuro) Color(0xFF9B1C1C) else MaterialTheme.colorScheme.error)
        val iniciar = {
            foco.clearFocus()
            val metas = nombres.indices.mapNotNull { parsearMetaCompetencia(entradas[finalidadMeta(nombres, it)].orEmpty()) }
            if (metas.size == cantidad) {
                val configuracion = ConfiguracionCompetencia(categoria, metas)
                if (configuracion.esValida) onIniciar(configuracion) else error = true
            } else error = true
        }
        if (tema.esRetro) {
            BrutalCard(radius = 12.dp, containerColor = tema.retroLima, onClick = iniciar) {
                Row(Modifier.fillMaxWidth().heightIn(min = 48.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    Icon(AppIcons.Play, contentDescription = null, tint = tema.retroTintaOscura, modifier = Modifier.size(18.dp))
                    Text("  Iniciar competencia", color = tema.retroTintaOscura, fontFamily = LocalMonoFont.current, fontWeight = FontWeight.Bold)
                }
            }
        } else {
            Box(Modifier.fillMaxWidth().background(tema.rellenoInvertido, RoundedCornerShape(12.dp)).clickable(onClick = iniciar).heightIn(min = 48.dp), contentAlignment = Alignment.Center) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(AppIcons.Play, contentDescription = null, tint = tema.textoInvertido, modifier = Modifier.size(18.dp))
                    Text("  Iniciar competencia", color = tema.textoInvertido, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun BloqueConfiguracion(titulo: String, colorTag: Color, contenido: @Composable ColumnScope.() -> Unit) {
    val tema = LocalTemaApp.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (tema.esRetro) {
            Text(titulo, modifier = Modifier.background(colorTag, RoundedCornerShape(8.dp)).border(1.5.dp, tema.bordeBrutal, RoundedCornerShape(8.dp)).padding(horizontal = 8.dp, vertical = 3.dp), color = tema.retroTintaOscura, fontFamily = LocalMonoFont.current, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 0.5.sp)
        } else {
            Text(titulo, color = tema.texto, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        }
        AdaptiveCard(radius = 16.dp, content = contenido)
    }
}
