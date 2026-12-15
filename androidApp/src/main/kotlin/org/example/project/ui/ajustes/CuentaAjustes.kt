package org.example.project.ui.ajustes

import org.example.project.platform.textoApp
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.Image
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.border
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.cuenta.CuentaUiState
import org.example.project.R
import org.example.project.theme.FuenteArcade
import org.example.project.theme.FuenteTicket
import org.example.project.theme.LocalModoRetro
import org.example.project.theme.LocalTemaApp
import org.example.project.ui.ticket.TicketBotonIcono
import org.example.project.ui.ticket.TicketDivisorPunteado
import org.example.project.ui.ticket.TicketTopHeader
import org.example.project.ui.ticket.fondoTicket
import org.example.project.ui.ticket.tarjetaBoletoCine
import org.example.project.ui.ticket.ticketBorde
import org.example.project.ui.ticket.ticketCoral
import org.example.project.ui.ticket.ticketIndigo
import org.example.project.ui.ticket.ticketIndigoFondo
import org.example.project.ui.ticket.ticketSombra
import org.example.project.ui.ticket.ticketTextoContraste
import org.example.project.ui.plano.PlanoBotonHerramienta
import org.example.project.ui.plano.PlanoDivisorTecnico
import org.example.project.ui.plano.PlanoTopHeader
import org.example.project.ui.plano.fondoPlano
import org.example.project.ui.plano.placaChaflanPlano
import org.example.project.ui.plano.planoBorde
import org.example.project.ui.plano.planoCapaFondo
import org.example.project.ui.plano.planoCian
import org.example.project.ui.plano.planoCoral
import org.example.project.theme.FuentePlano
import org.example.project.ui.arcade.ArcadeBotonPixelCircular
import org.example.project.ui.arcade.ArcadeDivisorPellets
import org.example.project.ui.arcade.ArcadeTopHeader
import org.example.project.ui.arcade.arcadeCian
import org.example.project.ui.arcade.arcadeCianFondo
import org.example.project.ui.arcade.arcadeRojo
import org.example.project.ui.arcade.arcadeSombra
import org.example.project.ui.arcade.arcadeSuperficieProfunda
import org.example.project.ui.arcade.arcadeTextoContraste
import org.example.project.ui.arcade.fondoArcade
import org.example.project.ui.arcade.marcoPixelArcade
import org.example.project.ui.components.BotonTextoSuperior
import org.example.project.ui.components.AdaptiveCard
import org.example.project.ui.components.BrutalCard
import org.example.project.theme.LocalMonoFont
import org.example.project.ui.components.AdaptiveIconButton
import org.example.project.ui.diario.DiarioSelloPrensa
import org.example.project.ui.diario.DiarioTopMasthead
import org.example.project.ui.diario.diarioBermellon
import org.example.project.ui.diario.diarioCobalto
import org.example.project.ui.diario.diarioCobaltoFondo
import org.example.project.ui.diario.diarioReglaSuave
import org.example.project.ui.diario.fondoPapelDiario
import org.example.project.ui.icons.AppIcons
import org.example.project.ui.terminal.TerminalToolbarTextButton
import org.example.project.ui.terminal.TerminalTopTabBar

@Composable
internal fun CuentaAjustesCard(state: CuentaUiState, onAbrir: () -> Unit) {
    val tema = LocalTemaApp.current
    val titulo = state.usuario?.username?.takeIf { it.isNotBlank() }
        ?: textoApp(R.string.base_2eea080f34, "Iniciar sesión")
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        EncabezadoAjustes(textoApp(R.string.base_fb53d56f06, "CUENTA"), tema.acento, tema.retroLila)
        if (tema.esRetro) {
            TarjetaAjustes(tema.acento) {
                BrutalCard(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    radius = 12.dp,
                    shadowX = 2.dp,
                    shadowY = 3.dp,
                    onClick = onAbrir,
                ) {
                    Row(
                        Modifier.fillMaxWidth().heightIn(min = 44.dp).padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(titulo, Modifier.weight(1f), color = tema.texto, fontFamily = LocalMonoFont.current,
                            fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                        Icon(AppIcons.ArrowUpRight, null, tint = tema.texto, modifier = Modifier.size(16.dp))
                    }
                }
            }
        } else if (tema.esTerminal) {
            TarjetaAjustes(tema.acento, onClick = onAbrir) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .background(tema.fondo)
                            .border(1.dp, tema.acento),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(AppIcons.User, contentDescription = null, tint = tema.acento, modifier = Modifier.size(18.dp))
                    }
                    Text(
                        titulo,
                        modifier = Modifier.weight(1f),
                        color = tema.texto,
                        fontFamily = LocalMonoFont.current,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.5.sp,
                    )
                    Icon(AppIcons.ChevronRight, contentDescription = null, tint = tema.textoSecundario, modifier = Modifier.size(15.dp))
                }
            }
        } else {
            TarjetaAjustes(tema.acento, onClick = onAbrir) {
                Row(
                    modifier = Modifier.fillMaxWidth()
                        .heightIn(min = if (tema.esPlumon || tema.esHorizonte) 68.dp else 54.dp)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    val tinta = if (tema.esPlumon || tema.esHorizonte) tema.acento else tema.texto
                    Icon(AppIcons.User, contentDescription = null, tint = tinta, modifier = Modifier.size(22.dp))
                    Text(titulo, modifier = Modifier.weight(1f), color = tema.texto,
                        fontWeight = if (tema.esPlumon) FontWeight.ExtraBold else FontWeight.Medium, fontSize = 16.sp)
                    Icon(AppIcons.ChevronRight, contentDescription = null, tint = tema.textoSecundario, modifier = Modifier.size(15.dp))
                }
            }
        }
    }
}

@Composable
internal fun CuentaScreen(
    state: CuentaUiState,
    onVolver: () -> Unit,
    onGoogle: () -> Unit,
    onVincularGoogle: () -> Unit,
    onRetry: () -> Unit,
    onGuardarNombre: (String) -> Unit,
    onCerrarSesion: () -> Unit,
) {
    val tema = LocalTemaApp.current
    val retro = LocalModoRetro.current
    var nombre by rememberSaveable(state.usuario?.id) { mutableStateOf("") }
    var editandoNombre by rememberSaveable(state.usuario?.id) { mutableStateOf(false) }
    var versionObservada by rememberSaveable(state.usuario?.id) { mutableLongStateOf(state.nombreGuardadoVersion) }
    val usuario = state.usuario
    LaunchedEffect(state.nombreGuardadoVersion, usuario?.id) {
        if (state.nombreGuardadoVersion != versionObservada) {
            editandoNombre = false
            versionObservada = state.nombreGuardadoVersion
        }
    }
    val nombreLimpio = nombre.trim()
    val nombreDemasiadoLargo = nombreLimpio.codePointCount(0, nombreLimpio.length) > 30
    val nombreConControles = nombreLimpio.any { it <= '\u001f' || it == '\u007f' }
    val nombreValido = nombreLimpio.isNotEmpty() && !nombreDemasiadoLargo && !nombreConControles

    Column(
        modifier = Modifier
            .fillMaxSize()
            .then(
                when {
                    tema.esDiario -> Modifier.fondoPapelDiario(tema)
                    tema.esTicket -> Modifier.fondoTicket(tema)
                    tema.esArcade -> Modifier.fondoArcade(tema)
                    tema.esPlano -> Modifier.fondoPlano(tema)
                    else -> Modifier.background(tema.fondo)
                },
            )
            .then(if (tema.esTerminal || tema.esDiario || tema.esTicket || tema.esArcade || tema.esPlano) Modifier else Modifier.statusBarsPadding())
            .navigationBarsPadding()
            .imePadding(),
    ) {
        if (tema.esTerminal) {
            TerminalTopTabBar(
                titulo = textoApp(R.string.base_d1ef184f21, "Cuenta"),
                trailing = {
                    TerminalToolbarTextButton(
                        texto = textoApp(R.string.base_92eb39a140, "Cerrar"),
                        onClick = onVolver,
                        tint = tema.acento,
                    )
                },
            )
        } else if (tema.esDiario) {
            DiarioTopMasthead(
                titulo = textoApp(R.string.base_d1ef184f21, "Cuenta"),
                trailing = {
                    DiarioSelloPrensa(
                        icon = AppIcons.Close,
                        contentDescription = textoApp(R.string.base_92eb39a140, "Cerrar"),
                        tint = tema.diarioBermellon,
                        fillColor = tema.superficie,
                        onClick = onVolver,
                    )
                },
            )
        } else if (tema.esTicket) {
            TicketTopHeader(
                titulo = textoApp(R.string.base_d1ef184f21, "Cuenta"),
                trailing = {
                    TicketBotonIcono(
                        icon = AppIcons.Close,
                        contentDescription = textoApp(R.string.base_92eb39a140, "Cerrar"),
                        containerColor = tema.ticketCoral,
                        tint = tema.ticketTextoContraste(tema.ticketCoral),
                        onClick = onVolver,
                    )
                },
            )
        } else if (tema.esArcade) {
            ArcadeTopHeader(
                titulo = textoApp(R.string.base_d1ef184f21, "Cuenta"),
                trailing = {
                    ArcadeBotonPixelCircular(
                        icon = AppIcons.Close,
                        contentDescription = textoApp(R.string.base_92eb39a140, "Cerrar"),
                        colorBoton = tema.arcadeRojo,
                        colorIcono = tema.arcadeTextoContraste(tema.arcadeRojo),
                        onClick = onVolver,
                    )
                },
            )
        } else if (tema.esPlano) {
            PlanoTopHeader(
                titulo = textoApp(R.string.base_d1ef184f21, "Cuenta"),
                trailing = {
                    PlanoBotonHerramienta(
                        icon = AppIcons.Close,
                        contentDescription = textoApp(R.string.base_92eb39a140, "Cerrar"),
                        colorAcento = tema.planoCoral,
                        enabled = true,
                        onClick = onVolver,
                    )
                },
            )
        } else {
            Box(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    textoApp(R.string.base_d1ef184f21, "Cuenta"),
                    color = tema.texto,
                    fontSize = if (retro) 30.sp else 22.sp,
                    fontWeight = if (retro) FontWeight.Black else FontWeight.Bold,
                    modifier = Modifier.align(if (retro) Alignment.CenterStart else Alignment.Center),
                )
                if (retro) {
                    AdaptiveIconButton(
                        AppIcons.Close,
                        textoApp(R.string.base_92eb39a140, "Cerrar"),
                        onVolver,
                        modifier = Modifier.align(Alignment.CenterEnd),
                        retroContainerColor = tema.colorAmarilloBrutal,
                    )
                } else {
                    BotonTextoSuperior(
                        textoApp(R.string.base_92eb39a140, "Cerrar"),
                        onClick = onVolver,
                        modifier = Modifier.align(Alignment.CenterStart),
                    )
                }
            }
        }
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 20.dp),
        ) {
            AdaptiveCard(radius = if (tema.esTerminal || tema.esArcade) 0.dp else if (tema.esPlano) 6.dp else if (tema.esDiario) 8.dp else if (tema.esTicket) 12.dp else 18.dp) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (usuario == null) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .then(
                                        when {
                                            tema.esTicket -> Modifier.tarjetaBoletoCine(
                                                fondo = tema.ticketIndigoFondo,
                                                borde = tema.ticketIndigo,
                                                sombra = tema.ticketSombra,
                                                muesca = 3.dp,
                                            )
                                            tema.esPlano -> Modifier.placaChaflanPlano(
                                                fondo = tema.planoCapaFondo(tema.planoCian),
                                                borde = tema.planoCian,
                                                chaflan = 7.dp,
                                                grosorBorde = 1.4.dp,
                                            )
                                            tema.esArcade -> Modifier.marcoPixelArcade(
                                                fondo = tema.arcadeCianFondo,
                                                borde = tema.arcadeCian,
                                                sombra = tema.arcadeSombra,
                                                paso = 3.5.dp,
                                                dobleLinea = false,
                                                offsetSombraX = 1.5.dp,
                                                offsetSombraY = 2.dp,
                                            )
                                            else -> Modifier
                                                .clip(RoundedCornerShape(if (tema.esTerminal) 0.dp else if (tema.esDiario) 6.dp else 12.dp))
                                                .background(if (retro) tema.retroLila else if (tema.esTerminal) tema.fondo else if (tema.esDiario) tema.diarioCobaltoFondo else tema.acento.copy(alpha = 0.13f))
                                                .then(
                                                    when {
                                                        tema.esTerminal -> Modifier.border(1.dp, tema.acento)
                                                        tema.esDiario -> Modifier.border(1.2.dp, tema.diarioCobalto.copy(alpha = 0.65f), RoundedCornerShape(6.dp))
                                                        else -> Modifier
                                                    },
                                                )
                                        },
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = AppIcons.User,
                                    contentDescription = null,
                                    tint = if (retro) tema.textoSobre(tema.retroLila) else if (tema.esPlano) tema.planoCian else if (tema.esTicket) tema.ticketIndigo else if (tema.esArcade) tema.arcadeCian else tema.acento,
                                    modifier = Modifier.size(26.dp),
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                        }
                        Text(
                            text = if (usuario == null) textoApp(R.string.base_2eea080f34, "Iniciar sesión") else textoApp(R.string.base_74190d4b6b, "Tu cuenta"),
                            color = tema.texto,
                            fontFamily = when {
                                tema.esArcade -> FuenteArcade
                                tema.esTicket -> FuenteTicket
                                tema.esPlano -> FuentePlano
                                else -> FontFamily.Default
                            },
                            fontSize = if (tema.esArcade) 16.sp else if (tema.esTicket || tema.esPlano) 20.sp else 18.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    if (usuario == null) {
                        Text(textoApp(R.string.base_963f97a48b, "Usa tu cuenta de Google para entrar o crear tu cuenta."), color = tema.textoSecundario)
                        Button(
                            onClick = {},
                            enabled = false,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                            shape = RoundedCornerShape(if (tema.esTerminal) 0.dp else if (tema.esPlano) 6.dp else if (tema.esDiario) 6.dp else if (tema.esTicket) 10.dp else 12.dp),
                            colors = ButtonDefaults.buttonColors(
                                disabledContainerColor = Color.Black,
                                disabledContentColor = Color.White,
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Image(
                                    painter = painterResource(R.drawable.apple_sign_in_logo),
                                    contentDescription = null,
                                    modifier = Modifier.size(48.dp),
                                )
                                Text(textoApp(R.string.base_18a66fb5ba, "Continuar con Apple"), fontWeight = FontWeight.SemiBold)
                            }
                        }
                        Text(textoApp(R.string.base_0f174c48d0, "Apple estará disponible próximamente."), color = tema.textoSecundario, fontSize = 12.sp)
                        BotonGoogle(
                            texto = textoApp(R.string.base_81e754bba3, "Continuar con Google"),
                            enabled = state.configurada && !state.ocupada && !state.permiteReintentar,
                            onClick = onGoogle,
                        )
                    } else if (usuario.username.isNullOrBlank() || editandoNombre) {
                        Text(
                            if (editandoNombre) textoApp(R.string.base_f4bc75e5f3, "Editar nombre público") else textoApp(R.string.base_8460af1713, "Elige un nombre público para tu cuenta."),
                            color = tema.textoSecundario,
                        )
                        OutlinedTextField(
                            value = nombre,
                            onValueChange = { nombre = it },
                            label = { Text(textoApp(R.string.base_53155f203d, "Nombre público")) },
                            supportingText = {
                                Text(when {
                                    nombreConControles -> textoApp(R.string.base_daa84033c3, "El nombre no puede contener caracteres de control.")
                                    nombreDemasiadoLargo -> textoApp(R.string.base_1c92ac4a64, "El nombre puede tener hasta 30 caracteres.")
                                    else -> textoApp(R.string.base_6923d75440, "Hasta 30 caracteres.")
                                })
                            },
                            isError = nombreConControles || nombreDemasiadoLargo,
                            singleLine = true,
                            enabled = !state.ocupada,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Button(
                            onClick = { onGuardarNombre(nombreLimpio) },
                            enabled = nombreValido && nombreLimpio != usuario.username && !state.ocupada,
                            modifier = Modifier.fillMaxWidth(),
                        ) { Text(textoApp(R.string.base_fa695addd7, "Guardar nombre")) }
                        if (editandoNombre) {
                            OutlinedButton(
                                onClick = { editandoNombre = false; nombre = usuario.username.orEmpty() },
                                enabled = !state.ocupada,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(if (tema.esTerminal || tema.esArcade) 0.dp else if (tema.esPlano) 6.dp else if (tema.esDiario) 6.dp else if (tema.esTicket) 10.dp else if (retro) 8.dp else 50.dp),
                                border = BorderStroke(1.dp, if (retro) tema.bordeBrutal else if (tema.esTicket) tema.ticketBorde else if (tema.esPlano) tema.planoBorde else if (tema.esTerminal || tema.esDiario || tema.esArcade) tema.linea else tema.textoSecundario),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = tema.texto),
                            ) { Text(textoApp(R.string.base_847607d75e, "Cancelar")) }
                        }
                    } else {
                        val inicial = usuario.username.trim().split(Regex("\\s+"))
                            .filter { it.isNotEmpty() }.take(2)
                            .joinToString("") { String(Character.toChars(it.codePointAt(0))) }.uppercase()
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(76.dp)
                                    .then(
                                        when {
                                            tema.esTicket -> Modifier.tarjetaBoletoCine(
                                                fondo = tema.ticketIndigoFondo,
                                                borde = tema.ticketIndigo,
                                                sombra = tema.ticketSombra,
                                                muesca = 4.dp,
                                            )
                                            tema.esPlano -> Modifier.placaChaflanPlano(
                                                fondo = tema.planoCapaFondo(tema.planoCian),
                                                borde = tema.planoCian,
                                                chaflan = 8.dp,
                                                grosorBorde = 1.6.dp,
                                            )
                                            tema.esArcade -> Modifier.marcoPixelArcade(
                                                fondo = tema.arcadeCianFondo,
                                                borde = tema.arcadeCian,
                                                sombra = tema.arcadeSombra,
                                                paso = 4.5.dp,
                                                dobleLinea = false,
                                                offsetSombraX = 2.dp,
                                                offsetSombraY = 3.dp,
                                            )
                                            else -> Modifier
                                                .then(if (retro) Modifier.drawBehind {
                                                    drawRoundRect(tema.sombraBrutal, topLeft = Offset(4.dp.toPx(), 4.dp.toPx()), cornerRadius = CornerRadius(12.dp.toPx()))
                                                } else Modifier)
                                                .clip(if (retro) RoundedCornerShape(12.dp) else if (tema.esTerminal) RoundedCornerShape(0.dp) else if (tema.esDiario) RoundedCornerShape(6.dp) else CircleShape)
                                                .background(if (retro) tema.retroNaranja else if (tema.esTerminal) tema.fondo else if (tema.esDiario) tema.diarioCobaltoFondo else tema.acento.copy(alpha = 0.13f))
                                                .then(
                                                    when {
                                                        retro -> Modifier.border(1.8.dp, tema.bordeBrutal, RoundedCornerShape(12.dp))
                                                        tema.esTerminal -> Modifier.border(1.dp, tema.acento)
                                                        tema.esDiario -> Modifier.border(1.3.dp, tema.diarioCobalto.copy(alpha = 0.65f), RoundedCornerShape(6.dp))
                                                        else -> Modifier
                                                    },
                                                )
                                        },
                                    )
                                    .clearAndSetSemantics {},
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    inicial,
                                    color = if (retro) tema.textoSobre(tema.retroNaranja) else if (tema.esPlano) tema.planoCian else if (tema.esTicket) tema.ticketIndigo else if (tema.esArcade) tema.arcadeCian else tema.acento,
                                    fontFamily = when {
                                        tema.esArcade -> FuenteArcade
                                        tema.esTicket -> FuenteTicket
                                        tema.esPlano -> FuentePlano
                                        else -> FontFamily.Default
                                    },
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Black,
                                )
                            }
                            Text(
                                usuario.username,
                                color = tema.texto,
                                fontFamily = when {
                                    tema.esArcade -> FuenteArcade
                                    tema.esTicket -> FuenteTicket
                                    tema.esPlano -> FuentePlano
                                    else -> FontFamily.Default
                                },
                                fontSize = if (tema.esTicket || tema.esPlano) 22.sp else 20.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            OutlinedButton(
                                onClick = { nombre = usuario.username; editandoNombre = true },
                                enabled = !state.ocupada,
                                shape = RoundedCornerShape(if (tema.esTerminal || tema.esArcade) 0.dp else if (tema.esPlano) 6.dp else if (tema.esDiario) 6.dp else if (tema.esTicket) 10.dp else if (retro) 8.dp else 12.dp),
                                border = BorderStroke(1.dp, if (retro) tema.bordeBrutal else if (tema.esPlano) tema.planoCian else tema.acento),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = if (retro) tema.texto else if (tema.esPlano) tema.planoCian else tema.acento),
                            ) { Text(textoApp(R.string.base_3f6587b76c, "Editar nombre")) }
                        }
                        if (tema.esTicket) {
                            TicketDivisorPunteado()
                        } else if (tema.esPlano) {
                            PlanoDivisorTecnico()
                        } else if (tema.esArcade) {
                            ArcadeDivisorPellets()
                        } else {
                            HorizontalDivider(color = if (tema.esDiario) tema.diarioReglaSuave else tema.texto.copy(alpha = if (retro) 0.7f else 0.15f))
                        }
                        val correo = usuario.email?.trim()?.takeIf {
                            it.isNotEmpty() && !it.endsWith("@identity.invalid", ignoreCase = true)
                        }
                        if (correo != null) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(textoApp(R.string.base_f04c541055, "Correo electrónico"), color = tema.textoSecundario, fontSize = 12.sp)
                                Text(correo, color = tema.texto, fontSize = 14.sp)
                            }
                        }
                        Text(textoApp(R.string.base_2e42932fbf, "Vincular otra cuenta"), color = tema.texto, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        BotonGoogle(
                            texto = textoApp(R.string.base_254df76822, "Vincular con Google"),
                            enabled = !state.ocupada,
                            onClick = onVincularGoogle,
                        )
                    }

                    if (usuario != null && !editandoNombre) {
                        OutlinedButton(
                            onClick = onCerrarSesion,
                            enabled = !state.ocupada,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                            shape = RoundedCornerShape(if (tema.esTerminal || tema.esArcade) 0.dp else if (tema.esPlano) 6.dp else if (tema.esDiario) 6.dp else if (tema.esTicket) 10.dp else if (retro) 8.dp else 12.dp),
                            border = BorderStroke(1.dp, if (retro) tema.bordeBrutal else if (tema.esTicket) tema.ticketBorde else if (tema.esPlano) tema.planoBorde else if (tema.esTerminal || tema.esDiario || tema.esArcade) tema.linea else tema.textoSecundario),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = tema.texto),
                        ) { Text(textoApp(R.string.base_0daed4d439, "Cerrar sesión")) }
                    }

                    if (state.ocupada) {
                        CircularProgressIndicator()
                    }
                    val aviso = state.aviso ?: if (!state.configurada) textoApp(R.string.base_521d2cbe2d, "El acceso con Google aún no está configurado.") else null
                    if (aviso != null) {
                        Text(aviso, color = tema.textoSecundario)
                    }
                    if (state.permiteReintentar) {
                        OutlinedButton(onClick = onRetry, enabled = !state.ocupada) {
                            Text(textoApp(R.string.base_17965461c2, "Reintentar"))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BotonGoogle(texto: String, enabled: Boolean, onClick: () -> Unit) {
    val tema = LocalTemaApp.current
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        shape = RoundedCornerShape(if (tema.esTerminal || tema.esArcade) 0.dp else if (tema.esPlano) 6.dp else if (tema.esDiario) 6.dp else if (tema.esTicket) 10.dp else 50.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.White,
            contentColor = Color(0xFF1F1F1F),
            disabledContainerColor = Color.White,
            disabledContentColor = Color(0xFF747775),
        ),
        border = BorderStroke(1.dp, Color(0xFF747775)),
        contentPadding = PaddingValues(horizontal = 12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(R.drawable.google_g),
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(10.dp))
            Text(
                texto,
                fontFamily = FontFamily(Font(R.font.google_sans_medium, FontWeight.Medium)),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}
