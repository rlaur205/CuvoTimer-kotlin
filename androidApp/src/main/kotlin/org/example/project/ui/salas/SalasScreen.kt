package org.example.project.ui.salas

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.model.PuzzleCatalog
import org.example.project.salas.ConexionSala
import org.example.project.salas.SalasUiState
import org.example.project.salas.codigoSalaValido
import org.example.project.theme.LocalModoRetro
import org.example.project.theme.LocalTemaApp
import org.example.project.ui.components.AdaptiveCard
import org.example.project.ui.components.AdaptiveIconButton
import org.example.project.ui.icons.AppIcons
import java.util.Locale

@Composable
internal fun CompetirScreen(
    torneoActivo: Boolean,
    onAmigos: () -> Unit,
    onTorneo: () -> Unit,
    onVolver: () -> Unit,
) {
    val tema = LocalTemaApp.current
    PantallaSala("Competir", onVolver) {
        OpcionCompetir("Jugar con amigos", AppIcons.User, tema.retroMenta, onAmigos)
        OpcionCompetir("Simular torneo", AppIcons.Trophy, tema.retroNaranja, onTorneo, if (torneoActivo) "Torneo en curso" else null)
    }
}

@Composable
private fun OpcionCompetir(titulo: String, icono: ImageVector, color: Color, onClick: () -> Unit, subtitulo: String? = null) {
    val tema = LocalTemaApp.current
    val retro = LocalModoRetro.current
    AdaptiveCard(radius = 18.dp, onClick = onClick) {
        Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            IconoSala(icono, if (retro) color else tema.acento.copy(alpha = .12f))
            Column(Modifier.weight(1f)) {
                Text(titulo, color = tema.texto, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                if (subtitulo != null) Text(subtitulo, color = tema.textoSecundario, fontSize = 12.sp)
            }
            Icon(AppIcons.ChevronRight, contentDescription = null, tint = tema.textoSecundario)
        }
    }
}

@Composable
private fun IconoSala(icono: ImageVector, fondo: Color) {
    val tema = LocalTemaApp.current
    val retro = LocalModoRetro.current
    Box(
        Modifier.size(46.dp).background(fondo, RoundedCornerShape(12.dp))
            .then(if (retro) Modifier.border(1.5.dp, tema.bordeBrutal, RoundedCornerShape(12.dp)) else Modifier),
        contentAlignment = Alignment.Center,
    ) { Icon(icono, contentDescription = null, tint = if (retro) tema.textoSobre(fondo) else tema.acento, modifier = Modifier.size(23.dp)) }
}

@Composable
internal fun SalasScreen(
    state: SalasUiState,
    nombreSugerido: String,
    onCrear: (String, String) -> Unit,
    onUnirse: (String, String) -> Unit,
    onReconectar: () -> Unit,
    onSalir: () -> Unit,
    onCompartir: (String) -> Unit,
    onIniciarRonda: () -> Unit,
    onVolver: () -> Unit,
) {
    var nombreEditado by rememberSaveable { mutableStateOf<String?>(null) }
    val nombre = nombreEditado ?: nombreSugerido
    var categoria by rememberSaveable { mutableStateOf("3x3") }
    var codigo by rememberSaveable { mutableStateOf("") }
    var intentoCodigo by rememberSaveable { mutableStateOf(false) }
    var unirse by rememberSaveable { mutableStateOf(false) }
    var desplegado by rememberSaveable { mutableStateOf(false) }
    val tema = LocalTemaApp.current
    val nombreLimpio = nombre.trim()
    val nombreValido = nombreLimpio.isNotEmpty() && nombreLimpio.codePointCount(0, nombreLimpio.length) <= 30 &&
        nombreLimpio.none { it <= '\u001f' || it == '\u007f' }
    val codigoValido = codigoSalaValido(codigo.trim().uppercase(Locale.ROOT))
    val codigoSala = state.codigo

    PantallaSala(if (codigoSala == null) "Jugar con amigos" else "Sala privada", onVolver) {
        if (codigoSala == null) {
            AdaptiveCard(radius = 18.dp) {
                Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        IconoSala(AppIcons.User, if (LocalModoRetro.current) tema.retroMenta else tema.acento.copy(alpha = .12f))
                        Text("Jugar con amigos", color = tema.texto, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                    Text("Comparte una sala con tus amigos.", color = tema.textoSecundario)
                    OutlinedTextField(
                        value = nombre,
                        onValueChange = { nombreEditado = it },
                        label = { Text("Tu nombre") },
                        supportingText = {
                            Text(if (nombre.isNotEmpty() && !nombreValido) "Introduce un nombre válido de hasta 30 caracteres." else "Hasta 30 caracteres")
                        },
                        isError = nombre.isNotEmpty() && !nombreValido,
                        singleLine = true,
                        enabled = !state.ocupada,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (unirse) {
                        OutlinedTextField(
                            value = codigo,
                            onValueChange = { codigo = it },
                            label = { Text("Código de sala") },
                            isError = intentoCodigo && !codigoValido,
                            supportingText = {
                                if (intentoCodigo && !codigoValido) Text("Introduce un código de sala válido.")
                            },
                            singleLine = true,
                            enabled = !state.ocupada,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        AccionSala("Unirse", state.configurada && !state.ocupada && nombreValido, {
                            intentoCodigo = true
                            onUnirse(codigo, nombreLimpio)
                        })
                        OutlinedButton(onClick = { unirse = false }, enabled = !state.ocupada, modifier = Modifier.fillMaxWidth()) { Text("Cancelar") }
                    } else {
                        Box {
                            OutlinedButton(onClick = { desplegado = true }, enabled = !state.ocupada) {
                                Text("Categoría: $categoria")
                            }
                            DropdownMenu(expanded = desplegado, onDismissRequest = { desplegado = false }) {
                                PuzzleCatalog.puzzles.flatMap { it.eventos }.forEach { evento ->
                                    DropdownMenuItem(text = { Text(evento.id) }, onClick = {
                                        categoria = evento.id
                                        desplegado = false
                                    })
                                }
                            }
                        }
                        AccionSala("Crear sala", state.configurada && !state.ocupada && nombreValido, { onCrear(nombreLimpio, categoria) })
                        OutlinedButton(onClick = { unirse = true }, enabled = !state.ocupada, modifier = Modifier.fillMaxWidth()) { Text("Unirse con código") }
                    }
                    if (!state.configurada) Text("Las salas aún no están configuradas.", color = tema.textoSecundario)
                    if (state.ocupada) CircularProgressIndicator()
                    state.aviso?.takeUnless { intentoCodigo && !codigoValido && it == "Introduce un código de sala válido." }
                        ?.let { Text(it, color = tema.colorPeligro) }
                }
            }
        } else {
            AdaptiveCard(radius = 18.dp) {
                Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Código de sala", color = tema.texto, fontWeight = FontWeight.Bold)
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(codigoSala, color = tema.texto, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp)
                        TextButton(onClick = { onCompartir(codigoSala) }) { Text("Compartir", color = tema.texto) }
                    }
                }
            }
            AdaptiveCard(radius = 18.dp) {
                Row(Modifier.fillMaxWidth().padding(18.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(AppIcons.CubeDiagram, contentDescription = null, tint = tema.texto)
                    Text(state.categoria ?: "Categoría pendiente de confirmar", color = tema.texto, fontWeight = FontWeight.SemiBold)
                }
            }
            AdaptiveCard(radius = 18.dp) {
                Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Jugadores", color = tema.texto, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    state.participantes.forEach { jugador ->
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            IconoSala(AppIcons.User, if (LocalModoRetro.current) tema.retroLila else tema.acento.copy(alpha = .12f))
                            Column {
                                Text(jugador.nombre, color = tema.texto, fontWeight = FontWeight.SemiBold)
                                Text(if (jugador.esAnfitrion) "Anfitrión" else "Invitado", color = tema.textoSecundario, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
            val conexion = when (state.conexion) {
                ConexionSala.DESCONECTADA -> "Desconectado"
                ConexionSala.CONECTANDO -> "Conectando"
                ConexionSala.CONECTADA -> "Conectado"
                ConexionSala.RECONECTANDO -> "Reconectando"
            }
            Text(conexion, color = tema.textoSecundario)
            state.aviso?.let { Text(it, color = tema.colorPeligro) }
            if (state.conexion == ConexionSala.DESCONECTADA) {
                OutlinedButton(onClick = onReconectar, enabled = !state.ocupada, modifier = Modifier.fillMaxWidth()) { Text("Reconectar") }
            }
            if (state.esAnfitrion) AccionSala("Empezar ronda", state.puedeIniciarRonda, onIniciarRonda)
            OutlinedButton(onClick = onSalir, modifier = Modifier.fillMaxWidth()) { Text("Salir de la sala") }
        }
    }
}

@Composable
private fun PantallaSala(titulo: String, onVolver: () -> Unit, content: @Composable () -> Unit) {
    val tema = LocalTemaApp.current
    Column(Modifier.fillMaxSize().background(tema.fondo).statusBarsPadding().navigationBarsPadding().imePadding()) {
        Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp), contentAlignment = Alignment.Center) {
            AdaptiveIconButton(AppIcons.Back, "Volver", onVolver, modifier = Modifier.align(Alignment.CenterStart), retroContainerColor = tema.retroNaranja)
            Text(titulo, color = tema.texto, fontWeight = FontWeight.Bold, fontSize = 20.sp)
        }
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) { content() }
    }
}

@Composable
private fun AccionSala(texto: String, enabled: Boolean, onClick: () -> Unit) {
    val tema = LocalTemaApp.current
    val retro = LocalModoRetro.current
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        shape = RoundedCornerShape(if (retro) 10.dp else 12.dp),
        border = if (retro) androidx.compose.foundation.BorderStroke(1.5.dp, tema.bordeBrutal) else null,
        colors = ButtonDefaults.buttonColors(containerColor = if (retro) tema.retroNaranja else tema.acento, contentColor = if (retro) tema.textoSobre(tema.retroNaranja) else tema.textoSobreAcento),
    ) { Text(texto, fontWeight = FontWeight.Bold) }
}
