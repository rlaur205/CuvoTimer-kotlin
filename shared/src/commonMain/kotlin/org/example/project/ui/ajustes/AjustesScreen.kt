package org.example.project.ui.ajustes

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.domain.formatoUnDecimal
import org.example.project.model.AjustesConfig
import org.example.project.model.ColorListoAjuste
import org.example.project.model.FuenteScrambleAjuste
import org.example.project.model.FuenteTimerAjuste
import org.example.project.model.IdiomaAjuste
import org.example.project.model.PrecisionAjuste
import org.example.project.model.TamanoScramble
import org.example.project.platform.appVersionString
import org.example.project.theme.LocalTemaApp
import org.example.project.theme.TemaApp
import org.example.project.ui.components.BrutalActionButton
import org.example.project.ui.components.BrutalCard
import org.example.project.ui.components.BrutalIconBadge
import org.example.project.ui.components.BrutalPillTag
import org.example.project.ui.components.BrutalSegmentedControl
import org.example.project.ui.components.BrutalSwitch
import org.example.project.ui.components.BrutalTopBar
import org.example.project.ui.components.TimeCuberTheme
import org.example.project.ui.components.brutalShadow
import org.example.project.ui.icons.AppIcons
import kotlin.math.roundToInt

private data class AvisoFuturo(val titulo: String, val mensaje: String)

@Composable
fun AjustesScreen(
    ajustes: AjustesConfig,
    onTemaDelSistema: (Boolean) -> Unit,
    onTemaElegido: (TemaApp) -> Unit,
    onMostrarScramble: (Boolean) -> Unit,
    onTamanoScramble: (TamanoScramble) -> Unit,
    onFuenteScramble: (FuenteScrambleAjuste) -> Unit,
    onTamanoTimer: (Double) -> Unit,
    onFuenteTimer: (FuenteTimerAjuste) -> Unit,
    onMantenerParaIniciar: (Boolean) -> Unit,
    onTiempoEspera: (Double) -> Unit,
    onColorListo: (ColorListoAjuste) -> Unit,
    onIdioma: (IdiomaAjuste) -> Unit,
    onInspeccion15s: (Boolean) -> Unit,
    onPrecision: (PrecisionAjuste) -> Unit,
    onVibracion: (Boolean) -> Unit,
    onSincronizarNube: (Boolean) -> Unit,
    onRestablecer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current

    var mostrarSelectorTema by remember { mutableStateOf(false) }
    var mostrarSelectorIdioma by remember { mutableStateOf(false) }
    var mostrarSelectorFuenteScramble by remember { mutableStateOf(false) }
    var mostrarSelectorFuenteTimer by remember { mutableStateOf(false) }
    var mostrarLicencias by remember { mutableStateOf(false) }
    var confirmarRestablecer by remember { mutableStateOf(false) }
    var avisoFuturo by remember { mutableStateOf<AvisoFuturo?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(tema.fondo),
    ) {
        BrutalTopBar(title = "Ajustes", subtitle = "TIMECUBER · PREFERENCIAS")

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            // APARIENCIA (estilo Droplert Settings: Appearance card)
            item(key = "apariencia") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    BrutalPillTag(texto = "APARIENCIA")
                    BrutalCard(radius = 16.dp) {
                        FilaValorBrutal(
                            titulo = "Idioma",
                            valor = ajustes.idioma.nombre,
                            chevron = true,
                            onClick = { mostrarSelectorIdioma = true },
                        )
                        DivisorBrutal()
                        FilaToggleBrutal(
                            titulo = "Tema del sistema",
                            subtitulo = "Sigue el modo claro/oscuro del teléfono",
                            icon = AppIcons.Settings,
                            badgeColor = Color(0xFF2563EB),
                            checked = ajustes.temaDelSistema,
                            onCheckedChange = onTemaDelSistema,
                        )
                        DivisorBrutal()
                        FilaValorBrutal(
                            titulo = "Tema de la app",
                            valor = if (ajustes.temaDelSistema) "Sistema" else ajustes.temaElegido.nombre,
                            bloqueada = ajustes.temaDelSistema,
                            chevron = !ajustes.temaDelSistema,
                            onClick = { if (!ajustes.temaDelSistema) mostrarSelectorTema = true },
                        )
                    }
                }
            }

            // TEXTO
            item(key = "texto") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    BrutalPillTag(texto = "TEXTO · SCRAMBLE")
                    BrutalCard(radius = 16.dp) {
                        FilaToggleBrutal(
                            titulo = "Mostrar scramble",
                            subtitulo = "Si se oculta, se consulta en el diagrama",
                            icon = AppIcons.CubeDiagram,
                            badgeColor = Color(0xFF0E7C4D),
                            checked = ajustes.mostrarScramble,
                            onCheckedChange = onMostrarScramble,
                        )
                        DivisorBrutal()
                        FilaValorBrutal(
                            titulo = "Fuente del scramble",
                            valor = ajustes.fuenteScramble.nombre,
                            chevron = true,
                            onClick = { mostrarSelectorFuenteScramble = true },
                        )
                        DivisorBrutal()
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = "TAMAÑO DEL SCRAMBLE",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.8.sp,
                                color = tema.textoSecundario,
                            )
                            // Botones táctiles Neo-Brutalistas (Pequeño / Mediano / Grande)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                TamanoScramble.entries.forEach { t ->
                                    val activo = t == ajustes.tamanoScramble
                                    val shape = RoundedCornerShape(10.dp)
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .brutalShadow(radius = 10.dp, shadowColor = tema.sombraBrutal, offsetX = 2.dp, offsetY = 2.dp)
                                            .clip(shape)
                                            .background(if (activo) tema.rellenoInvertido else tema.fondo)
                                            .border(1.5.dp, tema.bordeBrutal, shape)
                                            .clickable { onTamanoScramble(t) }
                                            .padding(vertical = 9.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = t.nombre,
                                            color = if (activo) tema.textoInvertido else tema.texto,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                        )
                                    }
                                }
                            }
                            // Vista previa del scramble
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(tema.fondo)
                                    .border(1.5.dp, tema.bordeBrutal, RoundedCornerShape(10.dp))
                                    .padding(12.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "R U2 F′ D L2 B R′ U",
                                    style = ajustes.fuenteScramble.textStyle(
                                        sizeSp = ajustes.tamanoScramble.tamanoFuenteAjustado("3x3"),
                                    ),
                                    color = tema.texto,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                )
                            }
                        }
                    }
                }
            }

            // TEMPORIZADOR
            item(key = "temporizador") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    BrutalPillTag(texto = "TEMPORIZADOR")
                    BrutalCard(radius = 16.dp) {
                        // Tamaño del timer + vista previa
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "TAMAÑO DEL TIMER",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.8.sp,
                                    color = tema.textoSecundario,
                                )
                                Text(
                                    text = "${ajustes.tamanoTimer.roundToInt()} PT",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black,
                                    color = tema.texto,
                                )
                            }
                            Slider(
                                value = ajustes.tamanoTimer.toFloat(),
                                onValueChange = { onTamanoTimer(it.toDouble()) },
                                valueRange = 40f..100f,
                                colors = brutalSliderColors(tema),
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(tema.fondo)
                                    .border(1.5.dp, tema.bordeBrutal, RoundedCornerShape(10.dp))
                                    .padding(vertical = 10.dp, horizontal = 8.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                val previewSize = ajustes.tamanoTimer.toFloat().coerceAtMost(70f)
                                Text(
                                    text = ajustes.precision.ejemplo,
                                    style = ajustes.fuenteTimer.textStyle(sizeSp = previewSize),
                                    color = tema.texto,
                                    maxLines = 1,
                                )
                            }
                        }
                        DivisorBrutal()
                        FilaValorBrutal(
                            titulo = "Fuente del timer",
                            valor = ajustes.fuenteTimer.nombre,
                            chevron = true,
                            onClick = { mostrarSelectorFuenteTimer = true },
                        )
                        DivisorBrutal()
                        FilaToggleBrutal(
                            titulo = "Inspección de 15 s",
                            subtitulo = "Cuenta regresiva antes de iniciar",
                            icon = AppIcons.Stopwatch,
                            badgeColor = Color(0xFFDC5449),
                            checked = ajustes.inspeccion15s,
                            onCheckedChange = onInspeccion15s,
                        )
                        DivisorBrutal()
                        FilaToggleBrutal(
                            titulo = "Mantener para iniciar",
                            subtitulo = "Requiere pulsación prolongada",
                            icon = AppIcons.Grid,
                            badgeColor = Color(0xFFD97706),
                            checked = ajustes.mantenerParaIniciar,
                            onCheckedChange = onMantenerParaIniciar,
                        )
                        DivisorBrutal()
                        // Tiempo de espera
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .alpha(if (ajustes.mantenerParaIniciar) 1f else 0.45f)
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "TIEMPO DE ESPERA",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.8.sp,
                                    color = tema.textoSecundario,
                                )
                                Text(
                                    text = "${formatoUnDecimal(ajustes.tiempoEspera)} s",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black,
                                    color = tema.texto,
                                )
                            }
                            Slider(
                                value = ajustes.tiempoEspera.toFloat(),
                                onValueChange = { onTiempoEspera(it.toDouble()) },
                                valueRange = 0.3f..1.5f,
                                steps = 11,
                                enabled = ajustes.mantenerParaIniciar,
                                colors = brutalSliderColors(tema),
                            )
                        }
                        DivisorBrutal()
                        // Color al estar listo (estilo Droplert ACCENT COLOR circles con check!)
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Text(
                                text = "COLOR AL ESTAR LISTO",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.8.sp,
                                color = tema.textoSecundario,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                            ) {
                                ColorListoAjuste.entries.forEach { opcion ->
                                    val selected = opcion == ajustes.colorListo
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(opcion.color(tema.esOscuro))
                                            .border(
                                                width = if (selected) 2.6.dp else 1.5.dp,
                                                color = tema.bordeBrutal,
                                                shape = CircleShape,
                                            )
                                            .clickable { onColorListo(opcion) },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        if (selected) {
                                            Icon(
                                                imageVector = AppIcons.Check,
                                                contentDescription = "Seleccionado",
                                                tint = Color(0xFF141414),
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        DivisorBrutal()
                        // Precisión
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = "PRECISIÓN",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.8.sp,
                                color = tema.textoSecundario,
                            )
                            BrutalSegmentedControl(
                                items = PrecisionAjuste.entries,
                                selected = ajustes.precision,
                                onSelect = onPrecision,
                                modifier = Modifier.fillMaxWidth(),
                            ) { p, selected ->
                                Text(
                                    text = p.titulo,
                                    fontFamily = FontFamily.Monospace,
                                    color = if (selected) tema.textoInvertido else tema.texto,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Black,
                                )
                            }
                        }
                        DivisorBrutal()
                        FilaToggleBrutal(
                            titulo = "Vibración",
                            subtitulo = "Respuesta háptica del temporizador",
                            icon = AppIcons.TrendUp,
                            badgeColor = Color(0xFFC0267A),
                            checked = ajustes.vibracion,
                            onCheckedChange = onVibracion,
                        )
                    }
                }
            }

            // DATOS
            item(key = "datos") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    BrutalPillTag(texto = "DATOS")
                    BrutalCard(radius = 16.dp) {
                        FilaToggleBrutal(
                            titulo = "Sincronizar en la nube",
                            subtitulo = "Guarda tus sesiones en tu cuenta",
                            icon = AppIcons.Sessions,
                            badgeColor = Color(0xFF0284C7),
                            checked = ajustes.sincronizarNube,
                            onCheckedChange = { activo ->
                                onSincronizarNube(activo)
                                if (activo) {
                                    avisoFuturo = AvisoFuturo(
                                        titulo = "Función disponible próximamente",
                                        mensaje = "La sincronización en la nube estará disponible en una próxima versión. Este interruptor no guarda ni sincroniza ningún dato.",
                                    )
                                }
                            },
                        )
                        DivisorBrutal()
                        FilaValorBrutal(
                            titulo = "Exportar tiempos",
                            valor = "JSON",
                            chevron = true,
                            onClick = {
                                avisoFuturo = AvisoFuturo(
                                    titulo = "Función disponible próximamente",
                                    mensaje = "Exportar tiempos estará disponible en una próxima versión. Por ahora no se genera ningún archivo ni se modifican tus datos.",
                                )
                            },
                        )
                        DivisorBrutal()
                        FilaValorBrutal(
                            titulo = "Importar tiempos",
                            valor = "",
                            chevron = true,
                            onClick = {
                                avisoFuturo = AvisoFuturo(
                                    titulo = "Función disponible próximamente",
                                    mensaje = "Importar tiempos estará disponible en una próxima versión. Por ahora no se lee ningún archivo ni se modifican tus datos.",
                                )
                            },
                        )
                    }
                    Text(
                        text = "Al importar se combinan los tiempos sin borrar los actuales.",
                        fontFamily = FontFamily.Monospace,
                        color = tema.textoSecundario,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 4.dp),
                    )
                }
            }

            // ACERCA DE
            item(key = "acerca") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    BrutalPillTag(texto = "ACERCA DE")
                    BrutalCard(radius = 16.dp) {
                        FilaValorBrutal(
                            titulo = "Versión",
                            valor = appVersionString(),
                            onClick = null,
                        )
                        DivisorBrutal()
                        FilaValorBrutal(
                            titulo = "Licencias de terceros",
                            valor = "",
                            chevron = true,
                            onClick = { mostrarLicencias = true },
                        )
                    }
                    BrutalActionButton(
                        texto = "Restablecer ajustes",
                        containerColor = tema.colorPeligroFondoSuave,
                        textColor = tema.colorPeligro,
                        onClick = { confirmarRestablecer = true },
                    )
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }

    if (mostrarSelectorTema) {
        TemaSelectorSheet(
            temaElegido = ajustes.temaElegido,
            onSelect = onTemaElegido,
            onDismiss = { mostrarSelectorTema = false },
        )
    }

    if (mostrarSelectorIdioma) {
        IdiomaSelectorSheet(
            idiomaActual = ajustes.idioma,
            onSelect = onIdioma,
            onDismiss = { mostrarSelectorIdioma = false },
        )
    }

    if (mostrarSelectorFuenteScramble) {
        FuenteSelectorSheet(
            titulo = "Fuente del scramble",
            opciones = FuenteScrambleAjuste.entries,
            seleccion = ajustes.fuenteScramble,
            ejemplo = "R U2 F′",
            onSelect = onFuenteScramble,
            onDismiss = { mostrarSelectorFuenteScramble = false },
        )
    }

    if (mostrarSelectorFuenteTimer) {
        FuenteSelectorSheet(
            titulo = "Fuente del timer",
            opciones = FuenteTimerAjuste.entries,
            seleccion = ajustes.fuenteTimer,
            ejemplo = ajustes.precision.ejemplo,
            onSelect = onFuenteTimer,
            onDismiss = { mostrarSelectorFuenteTimer = false },
        )
    }

    if (mostrarLicencias) {
        LicenciasSheet(onDismiss = { mostrarLicencias = false })
    }

    val aviso = avisoFuturo
    if (aviso != null) {
        AlertDialog(
            onDismissRequest = { avisoFuturo = null },
            containerColor = tema.superficie,
            titleContentColor = tema.texto,
            textContentColor = tema.textoSecundario,
            title = { Text(aviso.titulo.uppercase(), fontWeight = FontWeight.Black) },
            text = { Text(aviso.mensaje) },
            confirmButton = {
                TextButton(onClick = { avisoFuturo = null }) {
                    Text("ENTENDIDO", color = tema.acento, fontWeight = FontWeight.Black)
                }
            },
        )
    }

    if (confirmarRestablecer) {
        AlertDialog(
            onDismissRequest = { confirmarRestablecer = false },
            containerColor = tema.superficie,
            titleContentColor = tema.texto,
            textContentColor = tema.textoSecundario,
            title = { Text("¿RESTABLECER AJUSTES?", fontWeight = FontWeight.Black) },
            text = { Text("Se restaurarán los valores predeterminados de esta pantalla. No se modifican tus tiempos ni tus sesiones.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onRestablecer()
                        confirmarRestablecer = false
                    },
                ) {
                    Text("RESTABLECER", color = tema.colorPeligro, fontWeight = FontWeight.Black)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmarRestablecer = false }) {
                    Text("CANCELAR", color = tema.textoSecundario, fontWeight = FontWeight.Bold)
                }
            },
        )
    }
}

@Composable
private fun FilaToggleBrutal(
    titulo: String,
    subtitulo: String?,
    icon: ImageVector,
    badgeColor: Color,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val tema = LocalTemaApp.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        BrutalIconBadge(icon = icon, backgroundColor = badgeColor)
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(titulo, color = tema.texto, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
            if (subtitulo != null) {
                Text(subtitulo, color = tema.textoSecundario, fontSize = 12.sp)
            }
        }
        BrutalSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            activeTrackColor = tema.acento,
        )
    }
}

@Composable
private fun FilaValorBrutal(
    titulo: String,
    valor: String,
    bloqueada: Boolean = false,
    chevron: Boolean = false,
    onClick: (() -> Unit)?,
) {
    val tema = LocalTemaApp.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (bloqueada) 0.48f else 1f)
            .then(if (onClick != null && !bloqueada) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(titulo, color = tema.texto, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
        if (valor.isNotEmpty()) {
            Text(
                text = valor,
                fontFamily = FontFamily.Monospace,
                color = tema.textoSecundario,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        if (bloqueada) {
            Icon(
                imageVector = AppIcons.Lock,
                contentDescription = "Bloqueado",
                tint = tema.textoTerciario,
                modifier = Modifier.size(14.dp),
            )
        }
        if (chevron) {
            Icon(
                imageVector = AppIcons.ChevronRight,
                contentDescription = null,
                tint = tema.texto,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
private fun DivisorBrutal() {
    val tema = LocalTemaApp.current
    HorizontalDivider(
        color = tema.bordeBrutal.copy(alpha = 0.16f),
        thickness = 1.dp,
    )
}

@Composable
private fun brutalSliderColors(tema: TemaApp) = SliderDefaults.colors(
    thumbColor = tema.rellenoInvertido,
    activeTrackColor = tema.acento,
    inactiveTrackColor = tema.bordeBrutal.copy(alpha = 0.2f),
)

@Preview(showBackground = true, heightDp = 920)
@Composable
private fun AjustesBrutalLightPreview() {
    TimeCuberTheme(TemaApp.CLARO) {
        AjustesScreen(
            ajustes = AjustesConfig(temaDelSistema = false, temaElegido = TemaApp.CLARO),
            onTemaDelSistema = {},
            onTemaElegido = {},
            onMostrarScramble = {},
            onTamanoScramble = {},
            onFuenteScramble = {},
            onTamanoTimer = {},
            onFuenteTimer = {},
            onMantenerParaIniciar = {},
            onTiempoEspera = {},
            onColorListo = {},
            onIdioma = {},
            onInspeccion15s = {},
            onPrecision = {},
            onVibracion = {},
            onSincronizarNube = {},
            onRestablecer = {},
        )
    }
}

@Preview(showBackground = true, heightDp = 920)
@Composable
private fun AjustesBrutalDarkPreview() {
    TimeCuberTheme(TemaApp.OSCURO) {
        AjustesScreen(
            ajustes = AjustesConfig(temaDelSistema = false, temaElegido = TemaApp.OSCURO),
            onTemaDelSistema = {},
            onTemaElegido = {},
            onMostrarScramble = {},
            onTamanoScramble = {},
            onFuenteScramble = {},
            onTamanoTimer = {},
            onFuenteTimer = {},
            onMantenerParaIniciar = {},
            onTiempoEspera = {},
            onColorListo = {},
            onIdioma = {},
            onInspeccion15s = {},
            onPrecision = {},
            onVibracion = {},
            onSincronizarNube = {},
            onRestablecer = {},
        )
    }
}
