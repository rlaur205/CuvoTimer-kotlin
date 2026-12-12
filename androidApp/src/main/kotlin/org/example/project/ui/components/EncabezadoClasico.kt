package org.example.project.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.theme.LocalTemaApp
import org.example.project.theme.TemaVisual
import org.example.project.theme.familiaTitulos
import org.example.project.theme.pesoTituloPantalla
import org.example.project.theme.tamanoTituloPantalla

internal val TemaVisual.escalaBotonSuperior: Float
    get() = if (esRetro || esHorizonte || esPlumon) 1f else 1.15f

@Composable
internal fun EncabezadoClasico(
    titulo: String,
    acciones: @Composable () -> Unit = {},
) {
    val tema = LocalTemaApp.current
    Row(
        modifier = Modifier.fillMaxWidth().statusBarsPadding()
            .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 6.dp)
            .heightIn(min = (40.dp * tema.escalaBotonSuperior)),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        BasicText(
            text = titulo,
            modifier = Modifier.weight(1f),
            style = LocalTextStyle.current.copy(
                color = tema.texto,
                fontSize = tema.tamanoTituloPantalla,
                fontFamily = tema.familiaTitulos,
                fontWeight = tema.pesoTituloPantalla,
                letterSpacing = (-0.6).sp,
                lineHeight = TextUnit.Unspecified,
            ),
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            autoSize = TextAutoSize.StepBased(minFontSize = 19.sp, maxFontSize = tema.tamanoTituloPantalla),
        )
        acciones()
    }
}

@Composable
internal fun BotonTextoSuperior(texto: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val tema = LocalTemaApp.current
    val escala = tema.escalaBotonSuperior
    val estilo = MaterialTheme.typography.labelLarge
    TextButton(
        onClick = onClick,
        modifier = modifier.then(if (escala > 1f) Modifier.heightIn(min = 48.dp * escala) else Modifier),
    ) {
        Text(texto, color = tema.texto, fontSize = if (escala > 1f) estilo.fontSize * escala else TextUnit.Unspecified)
    }
}
