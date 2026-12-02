package org.example.project.ui.competencia

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import org.example.project.model.ConfiguracionCompetencia
import org.example.project.model.parsearMetaCompetencia
import org.example.project.theme.LocalTemaApp

private fun finalidadMeta(nombres: List<String>, indice: Int): String =
    if (indice == nombres.lastIndex) "Para ganar la final" else when (nombres[indice + 1]) {
        "Segunda ronda" -> "Para pasar a la segunda ronda"
        "Semifinal" -> "Para pasar a la semifinal"
        else -> "Para pasar a la final"
    }

@Composable
fun ConfiguracionCompetenciaScreen(onIniciar: (ConfiguracionCompetencia) -> Unit, modifier: Modifier = Modifier) {
    val tema = LocalTemaApp.current
    val foco = LocalFocusManager.current
    val coloresPrimarios = ButtonDefaults.buttonColors(
        containerColor = tema.rellenoInvertido,
        contentColor = tema.textoInvertido,
    )
    var categoria by remember { mutableStateOf("3x3") }
    var cantidad by remember { mutableIntStateOf(3) }
    val entradas = remember { mutableStateMapOf<String, String>() }
    var error by remember { mutableStateOf(false) }
    var menu by remember { mutableStateOf(false) }
    val nombres = ConfiguracionCompetencia.nombresRondas(cantidad)
    Column(
        modifier.fillMaxSize().background(tema.fondo).verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("Nueva competencia", style = MaterialTheme.typography.headlineSmall, color = tema.texto, fontWeight = FontWeight.Bold)
        SeccionCompetencia("Categoría") {
            Box {
                OutlinedButton(onClick = { menu = true }, modifier = Modifier.fillMaxWidth()) { Text(categoria, color = tema.texto) }
                DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                    ConfiguracionCompetencia.categorias.forEach { opcion ->
                        DropdownMenuItem(text = { Text(opcion) }, onClick = {
                            categoria = opcion
                            menu = false
                        })
                    }
                }
            }
            Text("Formato: ${ConfiguracionCompetencia(categoria, List(cantidad) { 100L }).formato.titulo}", color = tema.texto)
        }
        SeccionCompetencia("Rondas") {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                (1..4).forEach { numero ->
                    if (cantidad == numero) {
                        Button(
                            onClick = { cantidad = numero },
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(0.dp),
                            colors = coloresPrimarios,
                        ) { Text("$numero") }
                    } else {
                        OutlinedButton(onClick = { cantidad = numero }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(0.dp)) { Text("$numero", color = tema.texto) }
                    }
                }
            }
            Text(nombres.joinToString(" · "), color = tema.texto)
        }
        SeccionCompetencia("Metas en segundos") {
            nombres.forEachIndexed { i, _ ->
                val finalidad = finalidadMeta(nombres, i)
                OutlinedTextField(
                    value = entradas[finalidad].orEmpty(),
                    onValueChange = {
                        entradas[finalidad] = it
                        error = false
                    },
                    label = { Text(finalidad) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = if (i == nombres.lastIndex) ImeAction.Done else ImeAction.Next),
                    keyboardActions = KeyboardActions(onNext = { foco.moveFocus(FocusDirection.Next) }, onDone = { foco.clearFocus() }),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        if (error) Text("Escribe una meta positiva por ronda con hasta dos decimales.", color = MaterialTheme.colorScheme.error)
        Button(onClick = {
            foco.clearFocus()
            val metas = nombres.indices.mapNotNull { parsearMetaCompetencia(entradas[finalidadMeta(nombres, it)].orEmpty()) }
            if (metas.size == cantidad) {
                val configuracion = ConfiguracionCompetencia(categoria, metas)
                if (configuracion.esValida) onIniciar(configuracion) else error = true
            } else {
                error = true
            }
        }, modifier = Modifier.fillMaxWidth(), colors = coloresPrimarios) { Text("Iniciar competencia") }
    }
}

@Composable
internal fun SeccionCompetencia(titulo: String, contenido: @Composable ColumnScope.() -> Unit) {
    val tema = LocalTemaApp.current
    val forma = RoundedCornerShape(if (tema.esRetro) 4.dp else 12.dp)
    Column(
        Modifier.fillMaxWidth().border(if (tema.esRetro) 2.dp else 1.dp, tema.linea, forma).background(tema.superficie, forma).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(titulo, color = tema.texto, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        contenido()
    }
}
