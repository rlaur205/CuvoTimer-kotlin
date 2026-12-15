package org.example.project.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.example.project.ui.diario.diarioCobalto
import org.example.project.ui.diario.diarioCobaltoFondo
import androidx.compose.ui.unit.sp
import org.example.project.model.OrdenLista
import org.example.project.theme.LocalModoRetro
import org.example.project.theme.LocalMonoFont
import org.example.project.R
import org.example.project.platform.textoApp
import org.example.project.theme.FuenteArcade
import org.example.project.theme.FuenteTicket
import org.example.project.theme.LocalTemaApp
import org.example.project.ui.ticket.ticketBorde
import org.example.project.ui.ticket.ticketIndigo
import org.example.project.ui.ticket.ticketIndigoFondo
import org.example.project.ui.plano.placaChaflanPlano
import org.example.project.ui.plano.planoBorde
import org.example.project.ui.plano.planoCian
import org.example.project.ui.plano.planoCapaFondo
import org.example.project.theme.FuentePlano
import org.example.project.ui.arcade.arcadeCian
import org.example.project.ui.arcade.arcadeCianFondo
import org.example.project.ui.arcade.placaPixelArcade
import org.example.project.ui.icons.AppIcons
import org.example.project.ui.terminal.terminalElevado

/**
 * Botón de orden compartido: ancla un [DropdownMenu] al propio botón y mantiene
 * el menú abierto después de elegir un criterio para poder cambiar la dirección.
 */
@Composable
fun <C : Any> MenuOrden(
    criterios: List<C>,
    ordenActual: OrdenLista<C>,
    tituloCriterio: (C) -> String,
    onCambiarOrden: (C) -> Unit,
    modifier: Modifier = Modifier,
    descripcionBoton: String = textoApp(R.string.practica_ordenar_c8e6e, "Ordenar"),
    retroContainerColor: Color = LocalTemaApp.current.retroLila,
    tint: Color = LocalTemaApp.current.texto,
    escala: Float = 1f,
) {
    val tema = LocalTemaApp.current
    val retro = LocalModoRetro.current
    val monoFont = LocalMonoFont.current
    var expandido by remember { mutableStateOf(false) }

    val criterioActivo = tituloCriterio(ordenActual.criterio)
    val direccion = if (ordenActual.ascendente) textoApp(R.string.practica_ascendente_89146, "ascendente") else textoApp(R.string.practica_descendente_e0e11, "descendente")
    val descripcionAccesible = textoApp(R.string.practica_orden_descripcion, "%1\$s: %2\$s, %3\$s. Toca para elegir otro criterio.", descripcionBoton, criterioActivo, direccion)

    Box(modifier = modifier) {
        AdaptiveIconButton(
            icon = AppIcons.SortArrows,
            contentDescription = descripcionAccesible,
            onClick = { expandido = true },
            retroContainerColor = retroContainerColor,
            tint = tint,
            escala = escala,
        )

        DropdownMenu(
            expanded = expandido,
            onDismissRequest = { expandido = false },
            shape = RoundedCornerShape(if (tema.esTerminal || tema.esArcade) 0.dp else if (tema.esPlano) 4.dp else if (tema.esDiario) 8.dp else if (tema.esTicket) 14.dp else 12.dp),
            containerColor = tema.superficie,
            tonalElevation = 0.dp,
            shadowElevation = if (retro || tema.esTerminal || tema.esDiario || tema.esArcade || tema.esTicket || tema.esPlano) 0.dp else 8.dp,
            border = when {
                retro -> BorderStroke(1.5.dp, tema.bordeBrutal)
                tema.esTerminal -> BorderStroke(1.dp, tema.linea)
                tema.esDiario -> BorderStroke(1.5.dp, tema.linea.copy(alpha = 0.72f))
                tema.esArcade -> BorderStroke(2.dp, tema.linea)
                tema.esTicket -> BorderStroke(1.2.dp, tema.ticketBorde)
                tema.esPlano -> BorderStroke(1.5.dp, tema.planoBorde)
                else -> null
            },
        ) {
            criterios.forEach { criterio ->
                val activo = criterio == ordenActual.criterio
                val textoCriterio = tituloCriterio(criterio)
                val textoVisible = if (retro || tema.esArcade || tema.esTicket || tema.esPlano) textoCriterio.uppercase() else textoCriterio
                val colorTexto = when {
                    activo && retro -> tema.textoInvertido
                    activo && tema.esDiario -> tema.diarioCobalto
                    activo && tema.esArcade -> tema.arcadeCian
                    activo && tema.esTicket -> tema.ticketIndigo
                    activo && tema.esPlano -> tema.planoCian
                    activo -> tema.acento
                    else -> tema.texto
                }
                val formaFila = RoundedCornerShape(if (tema.esTerminal || tema.esArcade) 0.dp else if (tema.esPlano) 4.dp else if (tema.esDiario) 6.dp else if (tema.esTicket) 10.dp else 8.dp)
                val fondoFila = when {
                    activo && retro -> tema.rellenoInvertido
                    activo && tema.esTerminal -> tema.terminalElevado
                    activo && tema.esDiario -> tema.diarioCobaltoFondo
                    activo && tema.esArcade -> Color.Transparent
                    activo && tema.esTicket -> tema.ticketIndigoFondo
                    activo && tema.esPlano -> Color.Transparent
                    activo -> tema.acento.copy(alpha = 0.14f)
                    else -> Color.Transparent
                }

                DropdownMenuItem(
                    text = {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(formaFila)
                                .background(fondoFila)
                                .then(
                                    when {
                                        activo && retro -> Modifier.border(1.dp, tema.bordeBrutal, formaFila)
                                        activo && tema.esTerminal -> Modifier.border(1.dp, tema.acento, formaFila)
                                        activo && tema.esDiario -> Modifier.border(1.dp, tema.diarioCobalto.copy(alpha = 0.65f), formaFila)
                                        activo && tema.esArcade -> Modifier.placaPixelArcade(
                                            fondo = tema.arcadeCianFondo,
                                            borde = tema.arcadeCian,
                                            paso = 2.8.dp,
                                            grosorBorde = 1.4.dp,
                                        )
                                        activo && tema.esTicket -> Modifier.border(1.1.dp, tema.ticketIndigo, formaFila)
                                        activo && tema.esPlano -> Modifier.placaChaflanPlano(
                                            fondo = tema.planoCapaFondo(tema.planoCian),
                                            borde = tema.planoCian,
                                            chaflan = 5.dp,
                                            grosorBorde = 1.3.dp,
                                        )
                                        else -> Modifier
                                    },
                                )
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                                .semantics(mergeDescendants = true) {
                                    contentDescription = if (activo) {
                                        "$textoCriterio, orden $direccion"
                                    } else {
                                        textoCriterio
                                    }
                                },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = textoVisible,
                                color = colorTexto,
                                fontFamily = when {
                                    retro || tema.esTerminal -> monoFont
                                    tema.esDiario -> FontFamily.Serif
                                    tema.esArcade -> FuenteArcade
                                    tema.esTicket -> FuenteTicket
                                    else -> FontFamily.Default
                                },
                                fontSize = if (tema.esTerminal || tema.esArcade) 12.sp else if (tema.esTicket) 15.sp else 14.sp,
                                fontWeight = if (activo) FontWeight.Bold else FontWeight.SemiBold,
                                maxLines = 1,
                            )
                            if (activo) {
                                Icon(
                                    imageVector = if (ordenActual.ascendente) FlechaArribaOrden else FlechaAbajoOrden,
                                    contentDescription = null,
                                    tint = colorTexto,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    },
                    // No se cierra aquí: permite alternar la dirección sin reabrir el menú.
                    onClick = { onCambiarOrden(criterio) },
                )
            }
        }
    }
}

private val FlechaArribaOrden: ImageVector by lazy { flechaOrden("FlechaArribaOrden", haciaArriba = true) }
private val FlechaAbajoOrden: ImageVector by lazy { flechaOrden("FlechaAbajoOrden", haciaArriba = false) }

private fun flechaOrden(nombre: String, haciaArriba: Boolean): ImageVector =
    ImageVector.Builder(
        name = nombre,
        defaultWidth = 18.dp,
        defaultHeight = 18.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 2.2f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            if (haciaArriba) {
                moveTo(12f, 19.5f)
                lineTo(12f, 4.5f)
                moveTo(6f, 10.5f)
                lineTo(12f, 4.5f)
                lineTo(18f, 10.5f)
            } else {
                moveTo(12f, 4.5f)
                lineTo(12f, 19.5f)
                moveTo(6f, 13.5f)
                lineTo(12f, 19.5f)
                lineTo(18f, 13.5f)
            }
        }
    }.build()
