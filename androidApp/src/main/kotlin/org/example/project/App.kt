package org.example.project

import org.example.project.R
import org.example.project.platform.textoApp
import android.content.Intent
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.widget.Toast
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.key
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import org.example.project.cuenta.CuentaHttpApi
import org.example.project.cuenta.CuentaKeystoreSessionStore
import org.example.project.cuenta.CuentaViewModel
import org.example.project.cuenta.diagnosticarCuenta
import org.example.project.cuenta.limpiarCredencialGoogle
import org.example.project.cuenta.obtenerTokenGoogle
import org.example.project.model.AjustesConfig
import org.example.project.model.TemaRetro
import org.example.project.ui.horizonte.fondoHorizonte
import org.example.project.ui.terminal.fondoTerminal
import org.example.project.platform.GuardarTextoExportable
import org.example.project.platform.KeepScreenOnEffect
import org.example.project.platform.OcultarBarraEstado
import org.example.project.salas.SalasHttpApi
import org.example.project.salas.SalasViewModel
import org.example.project.theme.LocalTemaApp
import org.example.project.theme.TemaApp
import org.example.project.theme.TemaVisual
import org.example.project.ui.ajustes.AjustesScreen
import org.example.project.ui.ajustes.CuentaAjustesCard
import org.example.project.ui.ajustes.CuentaScreen
import org.example.project.ui.components.AdaptiveBottomBar
import org.example.project.ui.components.AdaptiveActionButton
import org.example.project.ui.components.AdaptiveCard
import org.example.project.ui.components.AppTab
import org.example.project.ui.components.MotionSpecs
import org.example.project.ui.components.PreviewSampleData
import org.example.project.ui.components.TimeCuberTheme
import org.example.project.ui.cronometro.CronometroScreen
import org.example.project.ui.competencia.CompetenciaScreen
import org.example.project.viewmodel.CompetenciaViewModel
import org.example.project.ui.estadisticas.EstadisticasScreen
import org.example.project.ui.salas.CompetirScreen
import org.example.project.ui.salas.EstadisticasSalaScreen
import org.example.project.ui.salas.RondaSalaScreen
import org.example.project.ui.salas.SalasScreen
import org.example.project.ui.salas.AjustesSalaScreen
import org.example.project.ui.salas.NavegacionSala
import org.example.project.ui.salas.PestanaSala
import org.example.project.ui.salas.TemaSala
import org.example.project.ui.sesiones.SesionesScreen
import org.example.project.ui.tiempos.ListaTiemposScreen
import org.example.project.viewmodel.RubikUiState
import org.example.project.viewmodel.RubikViewModel

@Composable
fun App(
    vm: RubikViewModel = viewModel { RubikViewModel() },
    guardarArchivo: GuardarTextoExportable? = null,
) {
    val state by vm.uiState.collectAsState()
    val competenciaVm: CompetenciaViewModel = viewModel { CompetenciaViewModel() }
    val competenciaState by competenciaVm.uiState.collectAsState()
    val contexto = LocalContext.current
    val actividad = LocalActivity.current
    val vistaPrevia = LocalInspectionMode.current
    val salasVm: SalasViewModel = viewModel {
        val url = BuildConfig.ROOMS_BASE_URL.trim()
        val api = if (vistaPrevia || url.isEmpty()) null else try {
            SalasHttpApi(url)
        } catch (_: IllegalArgumentException) {
            null
        }
        SalasViewModel(api,
            almacenSala = api?.let { CuentaKeystoreSessionStore(contexto, "salas:$url") },
            almacenResultados = api?.let { CuentaKeystoreSessionStore(contexto, "resultados-salas:$url") },
            intentos = api?.let { contexto.applicationContext.getSharedPreferences("intento-sala", Context.MODE_PRIVATE) })
    }
    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) { salasVm.actualizarPrimerPlano(false) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { salasVm.actualizarPrimerPlano(true) }
    val sala by salasVm.uiState.collectAsStateWithLifecycle()
    val enSala = sala.codigo != null
    DisposableEffect(contexto, salasVm, enSala) {
        val conectividad = contexto.getSystemService(ConnectivityManager::class.java)
        if (enSala && conectividad != null) {
            val callback = object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) = salasVm.conexionRecuperada()
            }
            conectividad.registerDefaultNetworkCallback(callback)
            onDispose { conectividad.unregisterNetworkCallback(callback) }
        } else {
            onDispose {}
        }
    }
    val cuentaVm: CuentaViewModel = viewModel {
        val url = BuildConfig.ACCOUNTS_BASE_URL.trim().trimEnd('/')
        val api = if (vistaPrevia || url.isEmpty() || BuildConfig.GOOGLE_WEB_CLIENT_ID.isBlank()) {
            null
        } else {
            try {
                CuentaHttpApi(url)
            } catch (_: IllegalArgumentException) {
                null
            }
        }
        val sesiones = api?.let { CuentaKeystoreSessionStore(contexto.applicationContext, "${BuildConfig.BUILD_TYPE}\n$url") }
        val contextoApp = contexto.applicationContext
        CuentaViewModel(
            api, sesiones,
            diagnostico = ::diagnosticarCuenta,
            limpiarCredencial = { limpiarCredencialGoogle(contextoApp) },
        )
    }
    var mostrarCompetencia by rememberSaveable { mutableStateOf(false) }
    var mostrarCuenta by rememberSaveable { mutableStateOf(false) }
    var mostrarMenuCompetir by rememberSaveable { mutableStateOf(false) }
    var mostrarSalas by rememberSaveable { mutableStateOf(false) }
    var pestanaSala by rememberSaveable { mutableStateOf(PestanaSala.CRONOMETRO) }
    var salirAlFormularioSala by rememberSaveable { mutableStateOf(false) }
    var confirmarSalidaSala by rememberSaveable { mutableStateOf(false) }
    var preguntarCompetencia by rememberSaveable { mutableStateOf(false) }
    val sistemaOscuro = isSystemInDarkTheme()
    val ajustes = state.ajustes

    val temaEfectivo: TemaVisual = if (ajustes.modoPlumon) {
        val oscuro = when (ajustes.temaPlumon) {
            TemaRetro.CLARO -> false
            TemaRetro.OSCURO -> true
            TemaRetro.SISTEMA -> sistemaOscuro
        }
        if (oscuro) TemaVisual.PlumonOscuro else TemaVisual.PlumonClaro
    } else if (ajustes.modoHorizonte) {
        val oscuro = when (ajustes.temaHorizonte) {
            TemaRetro.CLARO -> false
            TemaRetro.OSCURO -> true
            TemaRetro.SISTEMA -> sistemaOscuro
        }
        if (oscuro) TemaVisual.HorizonteOscuro else TemaVisual.HorizonteClaro
    } else if (ajustes.modoTerminal) {
        val oscuro = when (ajustes.temaTerminal) {
            TemaRetro.CLARO -> false
            TemaRetro.OSCURO -> true
            TemaRetro.SISTEMA -> sistemaOscuro
        }
        if (oscuro) TemaVisual.TerminalOscuro else TemaVisual.TerminalClaro
    } else if (ajustes.modoDiario) {
        val oscuro = when (ajustes.temaDiario) {
            TemaRetro.CLARO -> false
            TemaRetro.OSCURO -> true
            TemaRetro.SISTEMA -> sistemaOscuro
        }
        if (oscuro) TemaVisual.DiarioOscuro else TemaVisual.DiarioClaro
    } else if (ajustes.modoArcade) {
        val oscuro = when (ajustes.temaArcade) {
            TemaRetro.CLARO -> false
            TemaRetro.OSCURO -> true
            TemaRetro.SISTEMA -> sistemaOscuro
        }
        if (oscuro) TemaVisual.ArcadeOscuro else TemaVisual.ArcadeClaro
    } else if (ajustes.modoTicket) {
        val oscuro = when (ajustes.temaTicket) {
            TemaRetro.CLARO -> false
            TemaRetro.OSCURO -> true
            TemaRetro.SISTEMA -> sistemaOscuro
        }
        if (oscuro) TemaVisual.TicketOscuro else TemaVisual.TicketClaro
    } else if (ajustes.modoPlano) {
        val oscuro = when (ajustes.temaPlano) {
            TemaRetro.CLARO -> false
            TemaRetro.OSCURO -> true
            TemaRetro.SISTEMA -> sistemaOscuro
        }
        if (oscuro) TemaVisual.PlanoOscuro else TemaVisual.PlanoClaro
    } else if (ajustes.modoRetro) {
        when (ajustes.temaRetro) {
            TemaRetro.CLARO -> TemaVisual.RetroClaro
            TemaRetro.OSCURO -> TemaVisual.RetroOscuro
            TemaRetro.SISTEMA -> if (sistemaOscuro) TemaVisual.RetroOscuro else TemaVisual.RetroClaro
        }
    } else {
        val temaNormal = if (ajustes.temaDelSistema) {
            if (sistemaOscuro) TemaApp.OSCURO else TemaApp.CLARO
        } else {
            ajustes.temaElegido
        }
        TemaVisual.fromNormal(temaNormal)
    }

    var tabActual by rememberSaveable { mutableStateOf(AppTab.CRONOMETRO) }

    var temaSala by rememberSaveable(sala.codigo) { mutableStateOf(TemaSala.CRONOMETRO) }
    var temaPersonalizadoSala by rememberSaveable(sala.codigo) { mutableStateOf(TemaApp.CLARO) }
    var mostrarScrambleSala by rememberSaveable(sala.codigo) { mutableStateOf(true) }
    val temaActivo = if (mostrarSalas && sala.codigo != null && temaSala != TemaSala.CRONOMETRO) {
        val oscuro = when (temaSala) {
            TemaSala.OSCURO -> true
            TemaSala.SISTEMA -> sistemaOscuro
            else -> false
        }
        if (ajustes.modoPlumon) {
            if (oscuro) TemaVisual.PlumonOscuro else TemaVisual.PlumonClaro
        } else if (ajustes.modoHorizonte) {
            if (oscuro) TemaVisual.HorizonteOscuro else TemaVisual.HorizonteClaro
        } else if (ajustes.modoTerminal) {
            if (oscuro) TemaVisual.TerminalOscuro else TemaVisual.TerminalClaro
        } else if (ajustes.modoDiario) {
            if (oscuro) TemaVisual.DiarioOscuro else TemaVisual.DiarioClaro
        } else if (ajustes.modoArcade) {
            if (oscuro) TemaVisual.ArcadeOscuro else TemaVisual.ArcadeClaro
        } else if (ajustes.modoTicket) {
            if (oscuro) TemaVisual.TicketOscuro else TemaVisual.TicketClaro
        } else if (ajustes.modoPlano) {
            if (oscuro) TemaVisual.PlanoOscuro else TemaVisual.PlanoClaro
        } else if (ajustes.modoRetro) {
            if (oscuro) TemaVisual.RetroOscuro else TemaVisual.RetroClaro
        } else {
            TemaVisual.fromNormal(if (temaSala == TemaSala.PERSONALIZADO) temaPersonalizadoSala else if (oscuro) TemaApp.OSCURO else TemaApp.CLARO)
        }
    } else temaEfectivo

    TimeCuberTheme(tema = temaActivo) {
        val cerrarSala = {
            salasVm.salir()
            if (!salirAlFormularioSala) mostrarSalas = false
            pestanaSala = PestanaSala.CRONOMETRO
            salirAlFormularioSala = false
            confirmarSalidaSala = false
        }
        val volverDeSalas = {
            salirAlFormularioSala = false
            if (sala.codigo != null) confirmarSalidaSala = true else cerrarSala()
        }
        val volverDeEstadisticasSala = {
            if (sala.detalle != null) salasVm.cerrarDetalle() else pestanaSala = PestanaSala.CRONOMETRO
        }
        val compartirCodigoSala: (String) -> Unit = { codigo ->
            val mensaje = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, textoApp(R.string.base_fmt_sala_invitacion, "Únete a mi sala de CuvoTimer con el código %1\$s", codigo))
            }
            contexto.startActivity(Intent.createChooser(mensaje, textoApp(R.string.base_ba58e3808e, "Compartir código de sala")))
        }
        BackHandler(enabled = mostrarCuenta || mostrarMenuCompetir || mostrarSalas) {
            when {
                mostrarCuenta -> mostrarCuenta = false
                mostrarSalas && sala.vistaCronometroActiva -> Unit
                mostrarSalas && pestanaSala == PestanaSala.ESTADISTICAS && sala.ronda != null -> volverDeEstadisticasSala()
                mostrarSalas && pestanaSala == PestanaSala.AJUSTES && sala.ronda != null -> pestanaSala = PestanaSala.CRONOMETRO
                mostrarSalas -> volverDeSalas()
                else -> mostrarMenuCompetir = false
            }
        }
        val temaAnimado = LocalTemaApp.current
        val rondaSalaId = sala.ronda?.id
        val dockReservation = when {
            temaAnimado.esTerminal || temaAnimado.esDiario -> 76.dp
            temaAnimado.esHorizonte || temaAnimado.esRetro || temaAnimado.esArcade || temaAnimado.esTicket || temaAnimado.esPlano -> 78.dp
            else -> 74.dp
        }
        val dockContentPadding = dockReservation + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        val tabModifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Horizontal))
        Box(
            modifier = Modifier
                .fillMaxSize()
                .fondoHorizonte(temaAnimado, intentoActivo = !mostrarCompetencia && !mostrarSalas && state.timerState.enCurso)
                .fondoTerminal(temaAnimado, intentoActivo = !mostrarCompetencia && !mostrarSalas && state.timerState.enCurso),
        ) {
            if (mostrarCuenta) {
                val cuenta by cuentaVm.uiState.collectAsStateWithLifecycle()
                val autenticarGoogle: suspend (String) -> String? = { nonce ->
                    actividad?.let { obtenerTokenGoogle(it, BuildConfig.GOOGLE_WEB_CLIENT_ID, nonce) }
                }
                CuentaScreen(
                    state = cuenta,
                    onVolver = { mostrarCuenta = false },
                    onGoogle = {
                        if (actividad != null) cuentaVm.iniciarGoogle(autenticarGoogle)
                    },
                    onVincularGoogle = {
                        if (actividad != null) cuentaVm.vincularGoogle(autenticarGoogle)
                    },
                    onRetry = cuentaVm::reintentarRestauracion,
                    onGuardarNombre = cuentaVm::guardarNombre,
                    onCerrarSesion = cuentaVm::cerrarSesion,
                )
            } else if (mostrarCompetencia) {
                CompetenciaScreen(competenciaVm, ajustes, onCerrar = { mostrarCompetencia = false })
            } else if (mostrarSalas && rondaSalaId != null) {
                OcultarBarraEstado(sala.vistaCronometroActiva)
                Column(Modifier.fillMaxSize()) {
                    Box(Modifier.weight(1f)) {
                        when (pestanaSala) {
                            PestanaSala.AJUSTES -> {
                                KeepScreenOnEffect(enabled = sala.timerState.enCurso)
                                AjustesSalaScreen(
                                    seleccionTema = temaSala,
                                    temaPersonalizado = temaPersonalizadoSala,
                                    onSeleccionTema = { temaSala = it },
                                    onTemaPersonalizado = { temaPersonalizadoSala = it; temaSala = TemaSala.PERSONALIZADO },
                                    mostrarScramble = mostrarScrambleSala,
                                    onMostrarScramble = { mostrarScrambleSala = it },
                                    codigo = sala.codigo.orEmpty(),
                                    categoria = sala.categoria,
                                    inspeccionSiguiente = if (sala.esAnfitrion) sala.inspeccionSiguiente ?: sala.ronda?.inspeccion ?: false else sala.ronda?.inspeccion ?: false,
                                    puedeCambiarInspeccion = sala.esAnfitrion && !sala.iniciandoRonda && !sala.inspeccionBloqueada,
                                    onInspeccionSiguiente = salasVm::configurarInspeccionSiguiente,
                                    candidatosAnfitrion = sala.candidatosAnfitrion,
                                    cediendoAnfitrion = sala.cediendoAnfitrion,
                                    aviso = sala.aviso,
                                    onCederAnfitrion = salasVm::cederAnfitrion,
                                    nombreVisible = sala::nombreVisible,
                                    onCopiar = {
                                        val clipboard = contexto.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        clipboard.setPrimaryClip(ClipData.newPlainText(textoApp(R.string.base_f19fd478b3, "Código de sala"), sala.codigo.orEmpty()))
                                        Toast.makeText(contexto, textoApp(R.string.base_57d419ef8c, "Código copiado"), Toast.LENGTH_SHORT).show()
                                    },
                                    onCompartir = { compartirCodigoSala(sala.codigo.orEmpty()) },
                                    onSalir = volverDeSalas,
                                )
                            }
                            PestanaSala.ESTADISTICAS -> {
                                KeepScreenOnEffect(enabled = sala.timerState.enCurso)
                                EstadisticasSalaScreen(
                                    state = sala,
                                    onAbrirDetalle = salasVm::abrirDetalle,
                                    onCerrarDetalle = salasVm::cerrarDetalle,
                                    onReintentarHistorial = salasVm::reintentarHistorial,
                                    onVolver = volverDeEstadisticasSala,
                                    onCargarRecientes = salasVm::cargarRecientes,
                                    onDetenerCargaRecientes = salasVm::detenerCargaRecientes,
                                )
                            }
                            PestanaSala.CRONOMETRO -> key(rondaSalaId) {
                                RondaSalaScreen(
                                    state = sala,
                                    ajustes = ajustes,
                                    mostrarScramble = mostrarScrambleSala,
                                    onIniciarInspeccion = salasVm::iniciarInspeccion,
                                    onIniciar = { salasVm.iniciarCronometro() },
                                    onDetener = salasVm::detenerYRegistrarTiempo,
                                    onReintentarResultado = salasVm::reintentarResultado,
                                    onReconectar = salasVm::reintentar,
                                    onSalir = volverDeSalas,
                                    onSiguienteRonda = salasVm::solicitarSiguienteRonda,
                                    onContacto = { contacto -> salasVm.actualizarContactoCronometro(rondaSalaId, contacto) },
                                )
                            }
                        }
                    }
                    if (!sala.vistaCronometroActiva) {
                        Box(Modifier.navigationBarsPadding()) {
                            NavegacionSala(actual = pestanaSala, onSeleccionar = { seleccion ->
                                if (seleccion != PestanaSala.ESTADISTICAS) salasVm.cerrarDetalle()
                                pestanaSala = seleccion
                            })
                        }
                    }
                }
            } else if (mostrarSalas) {
                val cuenta by cuentaVm.uiState.collectAsStateWithLifecycle()
                SalasScreen(
                    state = sala,
                    nombreSugerido = cuenta.usuario?.username.orEmpty(),
                    onCrear = salasVm::crearSala,
                    onUnirse = salasVm::unirse,
                    onVolverSalaGuardada = salasVm::volverSalaGuardada,
                    onCederAnfitrion = salasVm::cederAnfitrion,
                    onReconectar = salasVm::reintentar,
                    onSalir = {
                        salirAlFormularioSala = true
                        confirmarSalidaSala = true
                    },
                    onIniciarRonda = salasVm::iniciarRonda,
                    onCompartir = compartirCodigoSala,
                    onVolver = volverDeSalas,
                )
            } else if (mostrarMenuCompetir) {
                CompetirScreen(
                    torneoActivo = competenciaState.activa != null,
                    onAmigos = { mostrarSalas = true },
                    onTorneo = {
                        if (competenciaState.activa != null) preguntarCompetencia = true
                        else {
                            mostrarMenuCompetir = false
                            mostrarCompetencia = true
                        }
                    },
                    onVolver = { mostrarMenuCompetir = false },
                )
            } else {
            // Transición direccional suave al cambiar de pestaña sin redimensionar el cronómetro
            AnimatedContent(
                targetState = tabActual,
                transitionSpec = {
                    val forward = targetState.ordinal > initialState.ordinal
                    val enter = slideInHorizontally(MotionSpecs.smoothSpring()) { full ->
                        if (forward) full / 7 else -full / 7
                    } + fadeIn(tween(200))
                    val exit = slideOutHorizontally(MotionSpecs.smoothSpring()) { full ->
                        if (forward) -full / 9 else full / 9
                    } + fadeOut(tween(150))
                    enter togetherWith exit
                },
                label = "tab-transition",
                modifier = Modifier.fillMaxSize(),
            ) { tab ->
                when (tab) {
                    AppTab.CRONOMETRO -> CronometroScreen(
                        state = state,
                        onIniciarInspeccion = vm::iniciarInspeccion,
                        onIniciar = { vm.iniciarCronometro() },
                        onDetener = vm::detenerYRegistrarTiempo,
                        onBorrarUltimo = vm::borrarUltimoTiempo,
                        onNuevoScramble = vm::nuevoScramble,
                        dockBottomPadding = dockReservation,
                        onCompetencia = { mostrarMenuCompetir = true },
                    )

                    AppTab.TIEMPOS -> ListaTiemposScreen(
                        tiempos = state.tiemposRecorrer,
                        tiemposSesion = state.sesionActual.tiempos,
                        categoriaSesion = state.sesionActual.categoria,
                        fuenteTimer = state.ajustes.fuenteTimer,
                        ordenActual = state.ordenActual,
                        onCambiarOrden = vm::cambiarOrden,
                        onPenalizar = vm::establecerPenalizacion,
                        onEliminarUno = vm::eliminarTiempoSeleccionado,
                        onEliminarTodos = vm::eliminarTodosTiempos,
                        vistaCuadricula = state.ajustes.mostrarTiemposEnCuadricula,
                        onCambiarVista = vm::setMostrarTiemposEnCuadricula,
                        nombreSesion = state.sesionActual.nombre,
                        modifier = tabModifier,
                        dockContentPadding = dockContentPadding,
                    )

                    AppTab.ESTADISTICAS -> EstadisticasScreen(
                        tiempos = state.sesionActual.tiempos,
                        nombreSesion = state.sesionActual.nombre,
                        categoriaSesion = state.sesionActual.categoria,
                        fuenteTimer = state.ajustes.fuenteTimer,
                        modifier = tabModifier,
                        dockContentPadding = dockContentPadding,
                    )

                    AppTab.SESIONES -> SesionesScreen(
                        sesiones = state.sesionesRecorrer,
                        ordenActual = state.ordenSesiones,
                        onCambiarOrden = vm::cambiarOrdenSesiones,
                        idSesionActual = state.sesionActual.id,
                        onSeleccionar = vm::seleccionarSesion,
                        onCrear = vm::crearSesion,
                        onEliminar = vm::borrarSesion,
                        modifier = tabModifier,
                        dockContentPadding = dockContentPadding,
                    )

                    AppTab.AJUSTES -> AjustesScreen(
                        ajustes = ajustes,
                        onModoRetro = vm::setModoRetro,
                        onModoPlumon = vm::setModoPlumon,
                        onTemaPlumon = vm::setTemaPlumon,
                        onModoHorizonte = vm::setModoHorizonte,
                        onTemaHorizonte = vm::setTemaHorizonte,
                        onModoTerminal = vm::setModoTerminal,
                        onTemaTerminal = vm::setTemaTerminal,
                        onModoDiario = vm::setModoDiario,
                        onTemaDiario = vm::setTemaDiario,
                        onModoArcade = vm::setModoArcade,
                        onTemaArcade = vm::setTemaArcade,
                        onModoTicket = vm::setModoTicket,
                        onTemaTicket = vm::setTemaTicket,
                        onModoPlano = vm::setModoPlano,
                        onTemaPlano = vm::setTemaPlano,
                        onTemaRetro = vm::setTemaRetro,
                        onTemaDelSistema = vm::setTemaDelSistema,
                        onTemaElegido = vm::setTemaElegido,
                        onMostrarScramble = vm::setMostrarScramble,
                        onTamanoScramble = vm::setTamanoScramble,
                        onFuenteScramble = vm::setFuenteScramble,
                        onTamanoTimer = vm::setTamanoTimer,
                        onFuenteTimer = vm::setFuenteTimer,
                        onMantenerParaIniciar = vm::setMantenerParaIniciar,
                        onTiempoEspera = vm::setTiempoEspera,
                        onIdioma = { idioma ->
                            if (idioma != ajustes.idioma) {
                                vm.setIdioma(idioma)
                                actividad?.recreate()
                            }
                        },
                        onInspeccion15s = vm::setInspeccion15s,
                        onOcultarTiempoCorriendo = vm::setOcultarTiempoCorriendo,
                        onVibracion = vm::setVibracion,
                        onSincronizarNube = vm::setSincronizarNube,
                        onRestablecer = vm::restablecerAjustes,
                        idsSesionesExistentes = state.sesiones.map { it.id }.toSet(),
                        onImportarSesiones = vm::importarSesiones,
                        sesionesExportables = state.sesiones,
                        guardarArchivo = guardarArchivo,
                        cuenta = {
                            val cuenta by cuentaVm.uiState.collectAsStateWithLifecycle()
                            CuentaAjustesCard(
                                state = cuenta,
                                onAbrir = { mostrarCuenta = true },
                            )
                        },
                        modifier = tabModifier,
                        dockContentPadding = dockContentPadding,
                    )
                }
            }

            if (!state.timerState.enCurso && !mostrarCompetencia) {
                AdaptiveBottomBar(
                    selectedTab = tabActual,
                    onSelect = { tabActual = it },
                    modifier = Modifier.align(Alignment.BottomCenter),
                )
            }
            }
        }
        if (confirmarSalidaSala) {
            AlertDialog(
                onDismissRequest = { confirmarSalidaSala = false },
                shape = androidx.compose.foundation.shape.RoundedCornerShape(if (temaAnimado.esTerminal || temaAnimado.esArcade) 0.dp else if (temaAnimado.esPlano) 6.dp else if (temaAnimado.esDiario) 12.dp else if (temaAnimado.esTicket) 14.dp else 28.dp),
                containerColor = temaAnimado.superficie,
                titleContentColor = temaAnimado.texto,
                textContentColor = temaAnimado.textoSecundario,
                title = { Text(textoApp(R.string.base_d126b13032, "¿Salir de la sala?")) },
                text = { Text(if (sala.resultadoPendiente) textoApp(R.string.salas_salida_pendiente, "Tu tiempo seguirá pendiente para cuando vuelvas a esta sala.") else textoApp(R.string.base_1d55f9d04e, "Saldrás de esta sala.")) },
                confirmButton = { TextButton(onClick = cerrarSala) { Text(textoApp(R.string.base_9151c0eb84, "Salir"), color = temaAnimado.colorPeligro) } },
                dismissButton = { TextButton(onClick = { confirmarSalidaSala = false }) { Text(textoApp(R.string.base_quedarme, "Quedarme"), color = temaAnimado.texto) } },
            )
        }
        if (preguntarCompetencia) {
            val activa = competenciaState.activa != null
            Dialog(onDismissRequest = { preguntarCompetencia = false; competenciaVm.limpiarAviso() }) {
                AdaptiveCard(radius = if (temaAnimado.esTerminal || temaAnimado.esArcade) 0.dp else if (temaAnimado.esPlano) 6.dp else if (temaAnimado.esDiario) 8.dp else if (temaAnimado.esTicket) 14.dp else 18.dp, containerColor = temaAnimado.superficie) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            if (activa) textoApp(R.string.base_5f91532a78, "¿Qué hacemos con la competencia en curso?") else textoApp(R.string.base_b846422bcf, "¿Quieres iniciar una competencia simulada?"),
                            color = temaAnimado.texto,
                            style = MaterialTheme.typography.titleMedium,
                        )
                        competenciaState.aviso?.let { aviso ->
                            Text(aviso, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        }
                        TextButton(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                preguntarCompetencia = false
                                mostrarMenuCompetir = false
                                mostrarCompetencia = true
                            },
                        ) {
                            Text(if (activa) textoApp(R.string.base_8f0ae32d71, "Reanudar") else textoApp(R.string.base_ccae617593, "Configurar competencia"), color = temaAnimado.texto)
                        }
                        if (activa) AdaptiveActionButton(
                            texto = textoApp(R.string.base_30ec296347, "Empezar de cero"),
                            containerColor = androidx.compose.ui.graphics.Color(0xFFE45B52),
                            textColor = temaAnimado.textoSobre(androidx.compose.ui.graphics.Color(0xFFE45B52)),
                            onClick = {
                                if (competenciaVm.descartarActiva()) {
                                    preguntarCompetencia = false
                                    mostrarMenuCompetir = false
                                    mostrarCompetencia = true
                                }
                            },
                        )
                        TextButton(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { preguntarCompetencia = false; competenciaVm.limpiarAviso() },
                        ) { Text(textoApp(R.string.base_847607d75e, "Cancelar"), color = temaAnimado.texto) }
                    }
                }
            }

        }
    }
}

@Preview(showBackground = true, heightDp = 820)
@Composable
fun AppRetroClaroPreview() {
    val sampleState = RubikUiState(
        sesiones = PreviewSampleData.sesionesDemo,
        idSesionActual = PreviewSampleData.sesionesDemo.first().id,
        scrambleActual = "R U2 F' D L2 B R' U D2 F2 L' B2 U R2 D'",
        idTiempoMostrado = PreviewSampleData.tiemposDemo.last().id,
        ajustes = AjustesConfig(modoRetro = true, temaRetro = TemaRetro.CLARO),
    )
    TimeCuberTheme(TemaVisual.RetroClaro) {
        Box(modifier = Modifier.fillMaxSize().background(TemaVisual.RetroClaro.fondo)) {
            CronometroScreen(sampleState, {}, {}, {}, {}, {}, dockBottomPadding = 72.dp)
            AdaptiveBottomBar(AppTab.CRONOMETRO, {}, modifier = Modifier.align(Alignment.BottomCenter))
        }
    }
}

@Preview(showBackground = true, heightDp = 820)
@Composable
fun AppRetroOscuroPreview() {
    val sampleState = RubikUiState(
        sesiones = PreviewSampleData.sesionesDemo,
        idSesionActual = PreviewSampleData.sesionesDemo.first().id,
        scrambleActual = "F2 D' L2 U R2 F2 U2 L2 D' B' L D R' U' F",
        idTiempoMostrado = PreviewSampleData.tiemposDemo.last().id,
        ajustes = AjustesConfig(modoRetro = true, temaRetro = TemaRetro.OSCURO),
    )
    TimeCuberTheme(TemaVisual.RetroOscuro) {
        Box(modifier = Modifier.fillMaxSize().background(TemaVisual.RetroOscuro.fondo)) {
            CronometroScreen(sampleState, {}, {}, {}, {}, {}, dockBottomPadding = 72.dp)
            AdaptiveBottomBar(AppTab.CRONOMETRO, {}, modifier = Modifier.align(Alignment.BottomCenter))
        }
    }
}

@Preview(showBackground = true, heightDp = 820)
@Composable
fun AppNormalNochePreview() {
    val sampleState = RubikUiState(
        sesiones = PreviewSampleData.sesionesDemo,
        idSesionActual = PreviewSampleData.sesionesDemo.first().id,
        scrambleActual = "R U2 F' D L2 B R' U D2 F2 L' B2 U R2 D'",
        idTiempoMostrado = PreviewSampleData.tiemposDemo.last().id,
        ajustes = AjustesConfig(modoRetro = false, temaDelSistema = false, temaElegido = TemaApp.AZUL_NOCHE),
    )
    TimeCuberTheme(TemaApp.AZUL_NOCHE) {
        Box(modifier = Modifier.fillMaxSize().background(TemaApp.AZUL_NOCHE.fondo)) {
            CronometroScreen(sampleState, {}, {}, {}, {}, {}, dockBottomPadding = 72.dp)
            AdaptiveBottomBar(AppTab.CRONOMETRO, {}, modifier = Modifier.align(Alignment.BottomCenter))
        }
    }
}
