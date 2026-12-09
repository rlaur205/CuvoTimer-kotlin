package org.example.project.ui.salas

import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.vector.ImageVector
import org.example.project.theme.LocalModoRetro
import org.example.project.theme.LocalTemaApp
import org.example.project.theme.TemaApp
import org.example.project.ui.ajustes.TemaSelectorSheet
import org.example.project.ui.components.AdaptiveCard
import org.example.project.ui.icons.AppIcons

internal enum class PestanaSala { CRONOMETRO, ESTADISTICAS, AJUSTES }
internal enum class TemaSala { CRONOMETRO, CLARO, OSCURO, SISTEMA, PERSONALIZADO }

@Composable
internal fun NavegacionSala(actual: PestanaSala, onSeleccionar: (PestanaSala) -> Unit) {
    val tema = LocalTemaApp.current
    val retro = LocalModoRetro.current
    val iconos = listOf(AppIcons.Stopwatch, AppIcons.ChartBar, AppIcons.Settings)
    val nombres = listOf("Cronómetro", "Estadísticas", "Ajustes")
    if (retro) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
                .background(tema.superficie, RoundedCornerShape(16.dp))
                .border(2.dp, tema.bordeBrutal, RoundedCornerShape(16.dp)).padding(4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            nombres.forEachIndexed { indice, nombre ->
                val pestana = PestanaSala.entries[indice]
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier.weight(1f).background(if (actual == pestana) tema.retroLima else tema.superficie, RoundedCornerShape(10.dp))
                        .selectable(selected = actual == pestana, role = Role.Tab) { onSeleccionar(pestana) }.padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(iconos[indice], contentDescription = nombre, tint = if (actual == pestana) tema.textoSobre(tema.retroLima) else tema.texto)
                }
            }
        }
    } else {
        NavigationBar(containerColor = tema.superficie) {
            nombres.forEachIndexed { indice, nombre ->
                val pestana = PestanaSala.entries[indice]
                NavigationBarItem(selected = actual == pestana, onClick = { onSeleccionar(pestana) }, icon = {
                    Icon(iconos[indice], contentDescription = null)
                }, label = { Text(nombre) })
            }
        }
    }
}

@Composable
internal fun AjustesSalaScreen(
    seleccionTema: TemaSala,
    temaPersonalizado: TemaApp,
    onSeleccionTema: (TemaSala) -> Unit,
    onTemaPersonalizado: (TemaApp) -> Unit,
    mostrarScramble: Boolean,
    onMostrarScramble: (Boolean) -> Unit,
    codigo: String,
    categoria: String?,
    inspeccionSiguiente: Boolean,
    puedeCambiarInspeccion: Boolean,
    onInspeccionSiguiente: (Boolean) -> Unit,
    onCopiar: () -> Unit,
    onCompartir: () -> Unit,
    onSalir: () -> Unit,
) {
    val tema = LocalTemaApp.current
    val retro = LocalModoRetro.current
    var mostrarSelector by rememberSaveable { mutableStateOf(false) }
    Column(
        Modifier.fillMaxSize().background(tema.fondo).statusBarsPadding().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Ajustes", color = tema.texto, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        AdaptiveCard(radius = 18.dp) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                TituloAjusteSala("Apariencia", AppIcons.Settings)
                Text("Tema de la sala", color = tema.texto)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf(TemaSala.CLARO to "Claro", TemaSala.OSCURO to "Oscuro", TemaSala.SISTEMA to "Sistema").forEach { (id, nombre) ->
                        val seleccionado = seleccionTema == id
                        val fondo = if (seleccionado) { if (retro) tema.retroLima else tema.acento.copy(alpha = .14f) } else tema.superficie
                        OutlinedButton(
                            onClick = { onSeleccionTema(id) }, modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(if (retro) 1.5.dp else 1.dp, if (retro) tema.bordeBrutal else tema.linea),
                            colors = ButtonDefaults.outlinedButtonColors(containerColor = fondo),
                            contentPadding = PaddingValues(horizontal = 4.dp),
                        ) {
                            Text(if (seleccionado) "✓ $nombre" else nombre, color = if (retro && seleccionado) tema.textoSobre(fondo) else tema.texto, maxLines = 1, fontSize = 12.sp)
                        }
                    }
                }
                TextButton(onClick = { onSeleccionTema(TemaSala.CRONOMETRO) }) {
                    Text(if (seleccionTema == TemaSala.CRONOMETRO) "✓ Tema del cronómetro" else "Tema del cronómetro", color = tema.texto)
                }
                if (!retro) TextButton(onClick = { mostrarSelector = true }) {
                    Text("Más temas" + if (seleccionTema == TemaSala.PERSONALIZADO) ": ${temaPersonalizado.nombre}" else "", color = tema.texto)
                }
            }
        }
        AdaptiveCard(radius = 18.dp) {
            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                TituloAjusteSala("Cronómetro", AppIcons.Stopwatch)
                Row(
                    Modifier.fillMaxWidth().toggleable(value = mostrarScramble, role = Role.Switch, onValueChange = onMostrarScramble),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Mostrar scramble", color = tema.texto, modifier = Modifier.weight(1f))
                    Switch(checked = mostrarScramble, onCheckedChange = null)
                }
            }
        }
        AdaptiveCard(radius = 18.dp) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                TituloAjusteSala("Reglas de la sala", AppIcons.CubeDiagram)
                Text("Categoría · ${categoria ?: "Pendiente de confirmar"}", color = tema.texto)
                Row(
                    Modifier.fillMaxWidth().toggleable(
                        value = inspeccionSiguiente,
                        enabled = puedeCambiarInspeccion,
                        role = Role.Switch,
                        onValueChange = onInspeccionSiguiente,
                    ),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Inspección", color = tema.texto, modifier = Modifier.weight(1f))
                    Switch(checked = inspeccionSiguiente, onCheckedChange = null, enabled = puedeCambiarInspeccion)
                }
                Text("Los cambios se aplican en la siguiente ronda.", color = tema.textoSecundario, fontSize = 12.sp)
            }
        }
        AdaptiveCard(radius = 18.dp) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                TituloAjusteSala("Invitar amigos", AppIcons.User)
                Text("Código de sala", color = tema.textoSecundario)
                Text(codigo, color = tema.texto, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Row {
                    TextButton(onClick = onCopiar) { Text("Copiar código", color = tema.texto) }
                    TextButton(onClick = onCompartir) { Text("Compartir", color = tema.texto) }
                }
            }
        }
        OutlinedButton(onClick = onSalir, modifier = Modifier.fillMaxWidth()) { Text("Salir de la sala") }
    }
    if (mostrarSelector) TemaSelectorSheet(
        temaElegido = temaPersonalizado.takeIf { seleccionTema == TemaSala.PERSONALIZADO },
        onSelect = { if (it != null) onTemaPersonalizado(it) else onSeleccionTema(TemaSala.SISTEMA); mostrarSelector = false },
        onDismiss = { mostrarSelector = false },
        enIngles = false,
    )
}

@Composable
private fun TituloAjusteSala(titulo: String, icono: ImageVector) {
    val tema = LocalTemaApp.current
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Icon(icono, contentDescription = null, tint = if (LocalModoRetro.current) tema.texto else tema.acento)
        Text(titulo, color = tema.texto, fontSize = 19.sp, fontWeight = FontWeight.Bold)
    }
}
