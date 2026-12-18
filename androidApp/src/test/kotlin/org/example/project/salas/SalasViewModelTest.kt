package org.example.project.salas

import java.io.IOException
import java.security.MessageDigest
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.microseconds
import kotlin.time.TestTimeSource
import org.example.project.cuenta.CuentaSessionStore
import org.example.project.model.PenalizacionTiempo

@OptIn(ExperimentalCoroutinesApi::class)
class SalasViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @Before fun prepararMain() = Dispatchers.setMain(dispatcher)
    @After fun liberarMain() = Dispatchers.resetMain()

    @Test fun elLobbyUsaCategoriaYRolConfirmadosPorElServidor() = runTest(dispatcher) {
        val api = ApiFalsa()
        val vm = SalasViewModel(api, generarScramble = { "R U R'" })
        vm.crearSala("  Dani  ", "Pyraminx")
        runCurrent()

        val conexion = api.conexiones.single()
        assertEquals("Pyraminx", api.categoriaCreada)
        assertEquals("Dani", conexion.nombre)
        assertEquals(TOKEN_ANFITRION, conexion.anfitrion)
        assertTrue(Regex("[a-f0-9]{64}").matches(conexion.jugador))
        assertFalse(vm.uiState.value.esAnfitrion)
        assertNull(vm.uiState.value.categoria)

        conexion.enviarEstado("Pyraminx", rolPropio = "host")
        runCurrent()
        assertEquals(ConexionSala.CONECTADA, vm.uiState.value.conexion)
        assertTrue(vm.uiState.value.esAnfitrion)
        assertEquals("Pyraminx", vm.uiState.value.categoria)

        conexion.enviarEstado("3x3", rolPropio = "guest")
        runCurrent()
        assertFalse(vm.uiState.value.esAnfitrion)
        assertEquals("3x3", vm.uiState.value.categoria)
        assertNotNull(vm.uiState.value.aviso)
        vm.salir()
    }

    @Test fun laCategoriaElegidaEsProvisionalHastaQueElServidorLaConfirma() = runTest(dispatcher) {
        val api = ApiFalsa()
        val anfitrion = SalasViewModel(api)
        anfitrion.crearSala("Ana", "4x4")
        runCurrent()
        val socketAnfitrion = api.conexiones.single()
        socketAnfitrion.enviarEstado(null, rolPropio = "host")
        runCurrent()
        assertEquals("4x4", anfitrion.uiState.value.categoriaProvisional)
        assertNull(anfitrion.uiState.value.categoria)
        assertNull(anfitrion.uiState.value.aviso)
        assertTrue(anfitrion.uiState.value.puedeIniciarRonda)

        socketAnfitrion.enviarEstado("4x4", rolPropio = "host")
        runCurrent()
        assertEquals("4x4", anfitrion.uiState.value.categoria)
        assertNull(anfitrion.uiState.value.categoriaProvisional)
        anfitrion.salir()
    }

    @Test fun conservaLosDistintivosDeLaSalaSinCambiarLosNombresNiLasIdentidades() = runTest(dispatcher) {
        val api = ApiFalsa()
        val vm = SalasViewModel(api)
        vm.crearSala("Moderador", "3x3")
        runCurrent()
        val canal = api.conexiones.single()
        val jugadorA = ParticipanteSala("jugador-a", "Alias largo de prueba", "guest")
        val jugadorB = ParticipanteSala("jugador-b", "Alias largo de prueba", "guest")
        val anfitrion = ParticipanteSala(canal.ronda().jugadores.single().id, "Moderador", "host")
        val estado = EstadoSalaRemoto(1, "room_state", listOf(anfitrion, jugadorA, jugadorB), "3x3",
            aliasTags = mapOf(jugadorA.id to 1, jugadorB.id to 2))
        canal.listener.estado(estado)
        canal.listener.estado(estado.copy(aliasTags = emptyMap()))
        runCurrent()

        val actual = vm.uiState.value
        assertEquals(listOf(anfitrion, jugadorA, jugadorB), actual.participantes)
        assertEquals("#1 Alias largo de prueba", actual.nombreVisible(jugadorA.nombre, jugadorA.id))
        assertEquals("#2 Alias largo de prueba", actual.nombreVisible(jugadorB.nombre, jugadorB.id))
        assertEquals("Moderador", actual.nombreVisible(anfitrion.nombre, anfitrion.id))
        vm.salir()
        assertTrue(vm.uiState.value.aliasTags.isEmpty())
    }

    @Test fun reabreLaSalaConLaMismaCredencialYAceptaElRolDelServidor() = runTest(dispatcher) {
        val almacen = object : CuentaSessionStore {
            var contenido: String? = null
            override suspend fun leer() = contenido
            override suspend fun guardar(token: String) { contenido = token }
            override suspend fun borrar() { contenido = null }
        }
        val transporte = ApiFalsa()
        val api = object : SalasApi by transporte, GestionAnfitrionSala {
            var tokenDeInicio: String? = null
            override suspend fun iniciarRondaComoJugador(codigo: String, jugador: String, categoria: String, scramble: String): RondaSala {
                tokenDeInicio = jugador
                return transporte.iniciarRonda(codigo, jugador, categoria, scramble)
            }
            override suspend fun siguienteRondaComoJugador(codigo: String, jugador: String, categoria: String,
                scramble: String, inspeccion: Boolean, rondaAnterior: String, forzar: Boolean): RondaSala =
                error("No se avanza de ronda en esta prueba")
            override suspend fun cederAnfitrion(codigo: String, jugador: String, destino: String) =
                error("El servidor simula la promoción")
        }
        val primera = SalasViewModel(api, generarScramble = { "R U" }, almacenSala = almacen)
        primera.unirse(CODIGO, "Dani")
        runCurrent()
        val socketOriginal = transporte.conexiones.single()
        socketOriginal.enviarEstado("3x3", rolPropio = "guest", gestionAnfitrion = true)
        runCurrent()

        val reabierta = SalasViewModel(api, dispatcherScramble = dispatcher, generarScramble = { "R U" }, almacenSala = almacen)
        runCurrent()
        assertEquals(CODIGO, reabierta.uiState.value.codigoParaVolver)
        reabierta.volverSalaGuardada()
        runCurrent()
        val socketNuevo = transporte.conexiones.last()
        assertEquals(socketOriginal.jugador, socketNuevo.jugador)
        assertNull(socketNuevo.anfitrion)
        socketNuevo.enviarEstado("3x3", rolPropio = "host", gestionAnfitrion = true)
        runCurrent()
        assertTrue(reabierta.uiState.value.esAnfitrion)

        reabierta.iniciarRonda()
        runCurrent()
        assertEquals(socketNuevo.jugador, api.tokenDeInicio)
        assertNotNull(reabierta.uiState.value.ronda)

        reabierta.salir()
        runCurrent()
        assertNull(reabierta.uiState.value.codigoParaVolver)
        reabierta.unirse(CODIGO, "Dani")
        runCurrent()
        assertEquals(socketOriginal.jugador, transporte.conexiones.last().jugador)
        reabierta.salir()
        runCurrent()
    }

    @Test fun permiteEntrarComoInvitadoEnServidorConCategoriaAusente() = runTest(dispatcher) {
        val api = ApiFalsa()
        val vm = SalasViewModel(api, generarScramble = { "R U R'" })
        vm.unirse("  ab23cd  ", "María 🧩")
        runCurrent()

        assertEquals(CODIGO, api.codigoConsultado)
        val conexion = api.conexiones.single()
        assertEquals("María 🧩", conexion.nombre)
        assertNull(conexion.anfitrion)
        conexion.enviarEstado(null, rolPropio = "guest")
        runCurrent()

        assertEquals(ConexionSala.CONECTADA, vm.uiState.value.conexion)
        assertFalse(vm.uiState.value.esAnfitrion)
        assertNull(vm.uiState.value.categoria)
        assertNull(vm.uiState.value.categoriaProvisional)
        assertNull(vm.uiState.value.aviso)

        conexion.enviarEstado("4x4", rolPropio = "guest")
        conexion.enviarEstado(null, rolPropio = "guest")
        runCurrent()
        assertEquals("4x4", vm.uiState.value.categoria)
        assertNull(vm.uiState.value.aviso)
        vm.salir()
    }

    @Test fun rechazaCodigoInvalidoYNotificaSalaInexistente() = runTest(dispatcher) {
        val api = ApiFalsa().apply { errorConsulta = SalasApiException(404) }
        val vm = SalasViewModel(api, generarScramble = { "R U R'" })
        vm.unirse("ABO123", "Invitado")
        runCurrent()
        assertNull(api.codigoConsultado)
        assertNotNull(vm.uiState.value.aviso)

        vm.unirse(CODIGO, "Invitado")
        runCurrent()
        assertEquals(CODIGO, api.codigoConsultado)
        assertEquals("No se encontró la sala.", vm.uiState.value.aviso)
        assertTrue(api.conexiones.isEmpty())
    }

    @Test fun reconectaConLaMismaIdentidadYDescartaEventosDeSocketsAnteriores() = runTest(dispatcher) {
        val api = ApiFalsa()
        val vm = SalasViewModel(api, generarScramble = { "R U R'" })
        vm.crearSala("Anfitrión", "4x4")
        runCurrent()
        val primera = api.conexiones.single()
        primera.enviarEstado("4x4", rolPropio = "host")
        runCurrent()

        primera.listener.desconectado()
        runCurrent()
        assertEquals(ConexionSala.RECONECTANDO, vm.uiState.value.conexion)
        advanceTimeBy(1100)
        runCurrent()
        val segunda = api.conexiones.last()
        assertEquals(2, api.conexiones.size)
        assertEquals(primera.jugador, segunda.jugador)
        assertEquals(primera.anfitrion, segunda.anfitrion)

        segunda.enviarEstado("4x4", rolPropio = "host")
        primera.enviarEstado("2x2", rolPropio = "guest")
        runCurrent()
        assertEquals("4x4", vm.uiState.value.categoria)
        assertTrue(vm.uiState.value.esAnfitrion)

        vm.salir()
        segunda.enviarEstado("3x3", rolPropio = "host")
        runCurrent()
        assertTrue(segunda.cerrado)
        assertNull(vm.uiState.value.codigo)
    }

    @Test fun reconectaTrasUnCorteProlongadoYReenviaElResultadoUnaVez() = runTest(dispatcher) {
        val api = ApiFalsa()
        val reloj = TestTimeSource()
        val respuestaPerdida = CompletableDeferred<Unit>()
        val vm = SalasViewModel(api, reloj = reloj, almacenResultados = MemoriaSala())
        vm.unirse(CODIGO, "Invitado")
        runCurrent()
        val inicial = api.conexiones.single()
        inicial.enviarRonda()
        runCurrent()
        vm.iniciarCronometro()
        runCurrent()
        reloj += 1420.milliseconds
        inicial.listener.desconectado()
        runCurrent()
        api.errorEnvio = IOException("Sin red")
        api.antesDeEnviarResultado = { respuestaPerdida.await() }
        vm.detenerYRegistrarTiempo()
        runCurrent()

        for (demora in listOf(1000L, 2000L, 4000L, 8000L, 16000L)) {
            val anterior = api.conexiones.last()
            advanceTimeBy(demora + 1)
            runCurrent()
            assertTrue(anterior.cerrado)
            assertTrue(anterior !== api.conexiones.last())
            api.conexiones.last().listener.desconectado()
            runCurrent()
        }

        advanceTimeBy(30_001)
        runCurrent()
        val reconectado = api.conexiones.last()
        assertEquals(7, api.conexiones.size)
        assertTrue(api.conexiones.all { it.jugador == inicial.jugador })
        assertEquals(1, api.conexiones.count { !it.cerrado })
        reconectado.enviarRonda("solving")
        reconectado.enviarRonda("solving")
        runCurrent()
        assertEquals(1, api.envios.size)
        api.errorEnvio = null
        respuestaPerdida.complete(Unit)
        runCurrent()
        assertEquals(listOf<Long?>(1420L, 1420L), api.envios.map { it.third })
        assertEquals(1, api.intentosResultado.distinct().size)
        assertEquals(ConexionSala.CONECTADA, vm.uiState.value.conexion)
        assertFalse(vm.uiState.value.resultadoPendiente)
        assertEquals(1, vm.uiState.value.ronda?.jugadores?.single()?.solveCount)
        vm.salir()
    }

    @Test fun regresarAlFrenteYAvisarQueVolvioLaRedCompartenUnaConexion() = runTest(dispatcher) {
        val api = ApiFalsa()
        val vm = SalasViewModel(api, reloj = TestTimeSource())
        vm.unirse(CODIGO, "Invitado")
        runCurrent()
        api.conexiones.single().enviarRonda()
        runCurrent()
        api.conexiones.single().listener.desconectado()
        runCurrent()
        vm.actualizarPrimerPlano(false)
        vm.conexionRecuperada()
        advanceTimeBy(30_000)
        runCurrent()
        assertEquals(1, api.conexiones.size)

        vm.actualizarPrimerPlano(true)
        vm.conexionRecuperada()
        vm.reintentar()
        runCurrent()
        assertEquals(2, api.conexiones.size)
        api.conexiones.last().enviarRonda()
        runCurrent()
        vm.conexionRecuperada()
        vm.reintentar()
        advanceTimeBy(30_000)
        runCurrent()
        assertEquals(2, api.conexiones.size)

        api.conexiones.last().listener.desconectado()
        runCurrent()
        vm.conexionRecuperada()
        runCurrent()
        assertEquals(3, api.conexiones.size)
        vm.salir()
        advanceTimeBy(60_000)
        runCurrent()
        assertEquals(3, api.conexiones.size)
    }

    @Test fun unSocketSinEstadoPermiteReintentarSinCambiarDeIdentidad() = runTest(dispatcher) {
        val api = ApiFalsa()
        val vm = SalasViewModel(api, generarScramble = { "R U R'" })
        vm.unirse(CODIGO, "Invitado")
        runCurrent()
        val primera = api.conexiones.single()

        advanceTimeBy(19_000L)
        runCurrent()
        assertTrue(primera.cerrado)
        assertEquals(ConexionSala.DESCONECTADA, vm.uiState.value.conexion)
        assertNotNull(vm.uiState.value.aviso)

        vm.reintentar()
        runCurrent()
        assertEquals(2, api.conexiones.size)
        assertEquals(primera.jugador, api.conexiones.last().jugador)
        vm.salir()
    }

    @Test fun conservaResultadoSinRedYReintentaLaMismaOperacionUnaVez() = runTest(dispatcher) {
        val api = ApiFalsa()
        val reloj = TestTimeSource()
        val vm = SalasViewModel(api, generarScramble = { "R U R'" }, reloj = reloj)
        vm.unirse(CODIGO, "Invitado")
        runCurrent()
        val conexion = api.conexiones.single()
        conexion.enviarRonda()
        runCurrent()
        vm.iniciarCronometro(PenalizacionTiempo.NINGUNA)
        runCurrent()
        reloj += 1_234_900.microseconds

        api.errorEnvio = IOException("Red de prueba interrumpida")
        vm.detenerYRegistrarTiempo(9.0)
        vm.detenerYRegistrarTiempo(10.0)
        runCurrent()
        assertTrue(vm.uiState.value.resultadoPendiente)
        assertEquals(1_234L, api.envios.single().third)
        assertNotNull(vm.uiState.value.aviso)

        // Un estado ajeno mientras sigue abierto el socket no provoca otro envío.
        conexion.enviarRonda()
        runCurrent()
        assertEquals(1, api.envios.size)
        api.errorEnvio = null
        vm.reintentarResultado()
        runCurrent()
        assertEquals(listOf(api.envios.first(), api.envios.first()), api.envios)
        assertFalse(vm.uiState.value.resultadoPendiente)
        assertFalse(vm.uiState.value.puedeResolver)
        assertNull(vm.uiState.value.aviso)
        assertEquals("finished", vm.uiState.value.ronda?.jugadores?.single()?.estado)
        vm.salir()
    }

    @Test fun unInvitadoTardioObservaHastaQueEntraEnLaPlantillaSiguiente() = runTest(dispatcher) {
        val api = ApiFalsa()
        val vm = SalasViewModel(api)
        vm.unirse(CODIGO, "Dani")
        runCurrent()
        val socket = api.conexiones.single()
        val rondaLocal = socket.ronda()
        val otro = JugadorRondaSala("otro", "Amigo", "ready")
        socket.emitirRonda(rondaLocal.copy(jugadores = listOf(otro)))
        runCurrent()

        assertTrue(vm.uiState.value.esEspectador)
        assertFalse(vm.uiState.value.puedeResolver)
        assertNull(vm.uiState.value.rondaListaTrasEspectar)
        vm.iniciarCronometro(PenalizacionTiempo.NINGUNA)
        assertFalse(vm.uiState.value.timerState.estaCorriendo)

        val siguiente = rondaLocal.copy(id = "ronda-dos", numero = 2, jugadores = rondaLocal.jugadores + otro)
        socket.emitirRonda(siguiente)
        runCurrent()
        assertFalse(vm.uiState.value.esEspectador)
        assertTrue(vm.uiState.value.puedeResolver)
        assertEquals(siguiente.id, vm.uiState.value.rondaListaTrasEspectar)

        socket.emitirRonda(siguiente.copy(jugadores = siguiente.jugadores.map { it.copy(estado = "finished") }))
        runCurrent()
        assertFalse(vm.uiState.value.esEspectador)
        assertFalse(vm.uiState.value.puedeResolver)
        socket.emitirRonda(siguiente.copy(id = "ronda-tres", numero = 3))
        runCurrent()
        assertNull(vm.uiState.value.rondaListaTrasEspectar)
        vm.salir()
    }

    @Test fun restauraElTiempoPendienteTrasReabrirYLoConfirmaUnaVez() = runTest(dispatcher) {
        val acceso = MemoriaSala()
        val resultados = MemoriaSala()
        val api = ApiFalsa()
        val reloj = TestTimeSource()
        val primero = SalasViewModel(api, reloj = reloj, almacenSala = acceso, almacenResultados = resultados)
        primero.unirse(CODIGO, "Dani")
        runCurrent()
        val socket = api.conexiones.single()
        socket.enviarRonda()
        runCurrent()
        primero.iniciarCronometro(PenalizacionTiempo.NINGUNA)
        reloj += 1234.milliseconds
        api.errorEnvio = IOException("Sin red")
        primero.detenerYRegistrarTiempo()
        runCurrent()
        assertTrue(primero.uiState.value.resultadoPendiente)
        assertNotNull(resultados.contenido)
        val solicitud = api.envios.single()

        val reabierto = SalasViewModel(api, almacenSala = acceso, almacenResultados = resultados)
        runCurrent()
        reabierto.volverSalaGuardada()
        runCurrent()
        val nuevoSocket = api.conexiones.last()
        assertEquals(socket.jugador, nuevoSocket.jugador)
        api.errorEnvio = null
        nuevoSocket.enviarRonda()
        runCurrent()
        assertEquals(listOf(solicitud, solicitud), api.envios)
        assertEquals(List<String?>(2) { api.intentosEnviados.single() }, api.intentosResultado)
        assertFalse(reabierto.uiState.value.resultadoPendiente)
        assertEquals(1.234, reabierto.uiState.value.resultadoLocal?.tiempo)
        assertEquals("{}", resultados.contenido)

        primero.salir()
        reabierto.salir()
        runCurrent()
    }

    private class MemoriaSala : CuentaSessionStore {
        var contenido: String? = null
        override suspend fun leer() = contenido
        override suspend fun guardar(token: String) { contenido = token }
        override suspend fun borrar() { contenido = null }
    }

    @Test fun alReabrirLaRondaRecuperaElResultadoOficialSinReenviarlo() = runTest(dispatcher) {
        val casos = listOf(
            Triple(3_180L, PenalizacionTiempo.NINGUNA, 3.18),
            Triple(3_500L, PenalizacionTiempo.MAS_DOS, 1.5),
            Triple(null, PenalizacionTiempo.DNF, 0.0),
        )
        for ((total, penalizacion, base) in casos) {
            val almacen = MemoriaSala()
            val api = ApiFalsa()
            val original = SalasViewModel(api, almacenSala = almacen)
            original.unirse(CODIGO, "Dani")
            runCurrent()
            val conexion = api.conexiones.single()
            conexion.enviarRonda()
            runCurrent()

            val reabierto = SalasViewModel(api, almacenSala = almacen)
            runCurrent()
            reabierto.volverSalaGuardada()
            runCurrent()
            val socket = api.conexiones.last()
            assertEquals(conexion.jugador, socket.jugador)
            val ronda = socket.ronda("finished")
            val jugador = ronda.jugadores.single().copy(
                milisegundos = total,
                inspectionPlusTwo = penalizacion == PenalizacionTiempo.MAS_DOS,
                solveCount = 2,
                points = 1,
                lastMilliseconds = total,
                lastIsDnf = total == null,
            )
            val oficial = ronda.copy(jugadores = listOf(jugador))
            socket.emitirRonda(oficial)
            runCurrent()

            val estado = reabierto.uiState.value
            val tiempo = assertNotNull(estado.resultadoLocal)
            assertEquals(base, tiempo.tiempo)
            assertEquals(penalizacion, tiempo.penalizacion)
            assertEquals(total?.div(1000.0), tiempo.segundosValidos)
            assertEquals(base, estado.timerState.tiempoTranscurrido)
            assertFalse(estado.timerState.enCurso)
            assertFalse(estado.puedeResolver)
            assertFalse(estado.resultadoPendiente)
            assertEquals(jugador, estado.ronda?.jugadores?.single())

            socket.emitirRonda(oficial)
            runCurrent()
            assertEquals(tiempo, reabierto.uiState.value.resultadoLocal)
            assertTrue(api.envios.isEmpty())

            socket.emitirRonda(oficial.copy(id = "siguiente", numero = 2,
                jugadores = listOf(jugador.copy(estado = "ready", milisegundos = null, inspectionPlusTwo = false))))
            runCurrent()
            assertNull(reabierto.uiState.value.resultadoLocal)
            assertTrue(reabierto.uiState.value.puedeResolver)
            original.salir()
            reabierto.salir()
            runCurrent()
        }
    }

    @Test fun laInstantaneaAtrasadaNoRevierteUnResultadoConfirmado() = runTest(dispatcher) {
        val api = ApiFalsa()
        val reloj = TestTimeSource()
        val vm = SalasViewModel(api, generarScramble = { "R U R'" }, reloj = reloj)
        vm.unirse(CODIGO, "Invitado")
        runCurrent()
        val conexion = api.conexiones.single()
        conexion.enviarRonda()
        runCurrent()
        vm.iniciarCronometro(PenalizacionTiempo.NINGUNA)
        runCurrent()
        reloj += 1_500.milliseconds
        vm.detenerYRegistrarTiempo(1.5)
        runCurrent()

        conexion.enviarRonda(estado = "ready")
        runCurrent()
        assertEquals("finished", vm.uiState.value.ronda?.jugadores?.single()?.estado)
        assertEquals(1, vm.uiState.value.ronda?.jugadores?.single()?.solveCount)
        assertFalse(vm.uiState.value.puedeResolver)
        vm.salir()
    }

    @Test fun unaConfirmacionAntiguaCompletaResumenYUsaElResultadoDelServidor() = runTest(dispatcher) {
        val api = ApiFalsa().apply { errorEnvio = IOException("Respuesta de prueba perdida") }
        val reloj = TestTimeSource()
        val vm = SalasViewModel(api, generarScramble = { "R U R'" }, reloj = reloj)
        vm.unirse(CODIGO, "Invitado")
        runCurrent()
        val conexion = api.conexiones.single()
        conexion.enviarRonda()
        runCurrent()
        vm.iniciarCronometro(PenalizacionTiempo.NINGUNA)
        runCurrent()
        reloj += 1_500.milliseconds
        vm.detenerYRegistrarTiempo(1.5)
        runCurrent()
        assertTrue(vm.uiState.value.resultadoPendiente)

        conexion.enviarRonda(estado = "finished", milisegundos = 1_750L)
        runCurrent()
        val jugador = assertNotNull(vm.uiState.value.ronda?.jugadores?.single())
        assertEquals(1, jugador.solveCount)
        assertEquals(1_750L, jugador.lastMilliseconds)
        assertEquals(1_750L, jugador.averageMilliseconds)
        assertEquals(1.75, vm.uiState.value.resultadoLocal?.segundosValidos)
        assertFalse(vm.uiState.value.resultadoPendiente)
        assertEquals(1, api.envios.size)
        vm.salir()
    }

    @Test fun laInspeccionDeLaSalaEnviaElTiempoConDosSegundosDePenalizacion() = runTest(dispatcher) {
        val api = ApiFalsa()
        val reloj = TestTimeSource()
        val vm = SalasViewModel(api, generarScramble = { "R U R'" }, reloj = reloj)
        vm.unirse(CODIGO, "Invitado")
        runCurrent()
        api.conexiones.single().enviarRonda(inspeccion = true)
        runCurrent()
        vm.iniciarInspeccion()
        runCurrent()
        assertTrue(vm.uiState.value.timerState.enInspeccion)
        reloj += 15_240.milliseconds
        vm.iniciarCronometro(PenalizacionTiempo.MAS_DOS)
        runCurrent()
        reloj += 3_210.milliseconds
        vm.detenerYRegistrarTiempo(3.21)
        runCurrent()

        assertEquals(listOf("inspecting", "solving"), api.estadosEnviados)
        assertEquals(5_210L, api.envios.single().third)
        assertEquals(listOf(true), api.penalizacionesEnviadas)
        assertEquals(PenalizacionTiempo.MAS_DOS, vm.uiState.value.resultadoLocal?.penalizacion)
        vm.salir()
    }

    @Test fun laMarcaMonotonaDeterminaLaPenalizacionAunqueLaVistaEsteAtrasada() = runTest(dispatcher) {
        val api = ApiFalsa()
        val reloj = TestTimeSource()
        val vm = SalasViewModel(api, generarScramble = { "R U R'" }, reloj = reloj)
        vm.unirse(CODIGO, "Invitado")
        runCurrent()
        api.conexiones.single().enviarRonda(inspeccion = true)
        runCurrent()
        vm.iniciarInspeccion()
        reloj += 14_999.milliseconds
        vm.iniciarCronometro(PenalizacionTiempo.MAS_DOS)
        assertEquals(PenalizacionTiempo.NINGUNA, vm.uiState.value.timerState.penalizacionInspeccion)
        vm.salir()
    }

    @Test fun anfitrionConfiguraInspeccionDeLaSiguienteRondaSinCambiarLaActual() = runTest(dispatcher) {
        val api = ApiFalsa()
        val vm = SalasViewModel(api, generarScramble = { "R U R'" }, dispatcherScramble = dispatcher)
        vm.crearSala("Anfitrión", "4x4")
        runCurrent()
        val canal = api.conexiones.single()
        val actual = canal.ronda("finished").copy(inspeccion = false)
        canal.emitirRonda(actual, "host")
        runCurrent()
        vm.configurarInspeccionSiguiente(true)
        assertFalse(vm.uiState.value.ronda!!.inspeccion)
        api.siguienteRespuesta = actual.copy(id = "ronda-dos", numero = 2, inspeccion = true)
        vm.solicitarSiguienteRonda(vm.uiState.value.ronda!!.id)
        runCurrent()
        assertTrue(api.avances.single().inspeccion)
        assertEquals("4x4", api.avances.single().categoria)
        assertTrue(vm.uiState.value.ronda!!.inspeccion)
        vm.salir()
    }

    @Test fun elReintentoConservaLaInspeccionDelAvancePreparado() = runTest(dispatcher) {
        val api = ApiFalsa()
        val vm = SalasViewModel(api, generarScramble = { "R U R'" }, dispatcherScramble = dispatcher)
        vm.crearSala("Anfitrión", "4x4")
        runCurrent()
        val canal = api.conexiones.single()
        val actual = canal.ronda("finished").copy(inspeccion = false)
        canal.emitirRonda(actual, "host")
        runCurrent()
        vm.configurarInspeccionSiguiente(true)
        api.errorSiguiente = SalasApiException(500)
        vm.solicitarSiguienteRonda(vm.uiState.value.ronda!!.id)
        runCurrent()
        assertTrue(vm.uiState.value.inspeccionBloqueada)
        vm.configurarInspeccionSiguiente(false)
        api.errorSiguiente = null
        api.siguienteRespuesta = actual.copy(id = "ronda-dos", numero = 2, inspeccion = true)
        vm.solicitarSiguienteRonda(vm.uiState.value.ronda!!.id)
        runCurrent()
        assertEquals(listOf(true, true), api.avances.map { it.inspeccion })
        assertEquals(api.avances.first().scramble, api.avances.last().scramble)
        assertFalse(vm.uiState.value.inspeccionBloqueada)
        vm.salir()
    }

    @Test fun avanzarConPendientesRequiereConfirmacionYConservaElTiempoDelAnfitrion() = runTest(dispatcher) {
        val api = ApiFalsa()
        val vm = SalasViewModel(api, generarScramble = { "R U R'" }, dispatcherScramble = dispatcher)
        vm.crearSala("Anfitrión", "4x4")
        runCurrent()
        val canal = api.conexiones.single()
        val propio = canal.ronda("finished").jugadores.single().copy(
            milisegundos = 1_250L, solveCount = 1, averageMilliseconds = 1_250L, lastMilliseconds = 1_250L,
        )
        val invitado = JugadorRondaSala("otro-jugador", "Invitado", "ready")
        val ronda = canal.ronda().copy(inspeccion = true, jugadores = listOf(propio, invitado))
        canal.emitirRonda(ronda, "host")
        runCurrent()

        api.siguienteRespuesta = ronda.copy(id = "ronda-dos", numero = 2, scramble = "Rw U", jugadores = listOf(
            propio.copy(estado = "ready", milisegundos = null),
            invitado.copy(solveCount = 1, lastIsDnf = true),
        ))
        vm.solicitarSiguienteRonda(ronda.id)
        runCurrent()
        assertTrue(api.avances.isEmpty())
        vm.solicitarSiguienteRonda(ronda.id, cierreConfirmado = true)
        vm.solicitarSiguienteRonda(ronda.id, cierreConfirmado = true)
        runCurrent()
        vm.solicitarSiguienteRonda(ronda.id, cierreConfirmado = true)
        runCurrent()

        val envio = api.avances.single()
        assertEquals(ronda.id, envio.anterior)
        assertTrue(envio.forzar)
        assertTrue(envio.inspeccion)
        assertEquals("4x4", envio.categoria)
        assertTrue(envio.scramble.isNotBlank())
        val siguiente = assertNotNull(vm.uiState.value.ronda)
        assertEquals(2, siguiente.numero)
        assertEquals(1_250L, siguiente.jugadores.first().lastMilliseconds)
        assertTrue(siguiente.jugadores.last().lastIsDnf)
        assertTrue(vm.uiState.value.puedeResolver)
        vm.salir()
    }

    @Test fun sinPendientesAvanzaTresRondasSinForzar() = runTest(dispatcher) {
        val api = ApiFalsa()
        val vm = SalasViewModel(api, generarScramble = { "R U R'" }, dispatcherScramble = dispatcher)
        vm.crearSala("Anfitrión", "4x4")
        runCurrent()
        val canal = api.conexiones.single()
        val primera = canal.ronda("finished")
        canal.emitirRonda(primera, "host")
        runCurrent()

        val segunda = primera.copy(id = "ronda-dos", numero = 2, scramble = "Rw U")
        val tercera = segunda.copy(id = "ronda-tres", numero = 3, scramble = "L F")
        api.siguienteRespuesta = segunda
        vm.solicitarSiguienteRonda(vm.uiState.value.ronda!!.id)
        runCurrent()
        assertEquals(2, vm.uiState.value.ronda?.numero)
        api.siguienteRespuesta = tercera
        vm.solicitarSiguienteRonda(vm.uiState.value.ronda!!.id)
        runCurrent()
        assertEquals(3, vm.uiState.value.ronda?.numero)
        assertEquals(listOf(primera.id, segunda.id), api.avances.map { it.anterior })
        assertTrue(api.avances.none { it.forzar })
        vm.salir()
    }

    @Test fun unEspectadorConservaClasificacionEHistorialHastaVolverAJugar() = runTest(dispatcher) {
        val api = ApiFalsa()
        val vm = SalasViewModel(api, reloj = TestTimeSource())
        vm.unirse(CODIGO, "Espectador")
        runCurrent()
        val canal = api.conexiones.single()
        val medida = ResultadoHistorialSala(1, 11_500, "4x4")
        api.cargarHistorial = { _, _ -> PaginaHistorialSala(1, listOf(medida)) }
        val local = canal.ronda().jugadores.single().copy(solveCount = 1, averageMilliseconds = 11_500, points = 1)
        val host = JugadorRondaSala("host-id", "Anfitrión", "ready")
        val segunda = canal.ronda().copy(id = "ronda-dos", numero = 2,
            jugadores = listOf(host), jugadoresNoConvocados = listOf(local))
        canal.emitirRonda(segunda)
        runCurrent()

        val durante = vm.uiState.value
        assertTrue(durante.esEspectador)
        assertFalse(durante.puedeResolver)
        assertEquals(listOf(host.id), durante.ronda!!.jugadoresPorPuntos().map { it.id })
        assertEquals(listOf(local.id, host.id), segunda.jugadoresPorPuntos(incluirNoConvocados = true).map { it.id })
        vm.abrirDetalle(local.id)
        runCurrent()
        assertEquals(listOf(medida), vm.uiState.value.detalle?.resultados)
        assertEquals(1, vm.uiState.value.detalle?.jugador?.points)

        canal.emitirRonda(segunda.copy(id = "ronda-tres", numero = 3,
            jugadores = listOf(host, local), jugadoresNoConvocados = emptyList()))
        runCurrent()
        assertFalse(vm.uiState.value.esEspectador)
        assertTrue(vm.uiState.value.puedeResolver)
        assertEquals(1, vm.uiState.value.ronda?.clasificacion?.count { it.id == local.id })
        assertEquals(listOf(medida), vm.uiState.value.detalle?.resultados)
        assertTrue(api.envios.isEmpty())
        vm.salir()
    }

    @Test fun llegadaTardiaEsperaYEmpiezaSinHistorialPropioEnLaSiguiente() = runTest(dispatcher) {
        val api = ApiFalsa()
        val vm = SalasViewModel(api, generarScramble = { "R U R'" })
        vm.unirse(CODIGO, "Llegada tardía")
        runCurrent()
        val canal = api.conexiones.single()
        val anfitrion = JugadorRondaSala("anfitrion", "Anfitrión", "solving", solveCount = 2)
        val primera = canal.ronda().copy(jugadores = listOf(anfitrion))
        canal.emitirRonda(primera)
        runCurrent()
        assertFalse(vm.uiState.value.puedeResolver)
        assertFalse(vm.uiState.value.puedeIniciarSiguienteRonda)
        vm.iniciarCronometro(PenalizacionTiempo.NINGUNA)
        vm.solicitarSiguienteRonda(vm.uiState.value.ronda!!.id)
        assertTrue(api.avances.isEmpty())
        assertFalse(vm.uiState.value.timerState.enCurso)

        val invitado = canal.ronda().jugadores.single()
        val siguiente = primera.copy(id = "después", numero = 2, jugadores = listOf(anfitrion.copy(estado = "ready"), invitado))
        canal.emitirRonda(siguiente)
        canal.emitirRonda(primera)
        runCurrent()
        assertTrue(vm.uiState.value.puedeResolver)
        assertEquals(siguiente.id, vm.uiState.value.ronda?.id)
        assertEquals(0, vm.uiState.value.ronda?.jugadores?.last()?.solveCount)
        vm.salir()
    }

    @Test fun anfitrionEnCeroAvanzaYRecibeDnfComoLosDemasPendientes() = runTest(dispatcher) {
        val api = ApiFalsa()
        val vm = SalasViewModel(api, generarScramble = { "R U R'" }, dispatcherScramble = dispatcher)
        vm.crearSala("Anfitrión", "4x4")
        runCurrent()
        val canal = api.conexiones.single()
        val propia = canal.ronda()
        val invitado = JugadorRondaSala("otro-jugador", "Invitado", "ready")
        val ronda = propia.copy(jugadores = propia.jugadores + invitado)
        canal.emitirRonda(ronda, "host")
        runCurrent()
        assertTrue(vm.uiState.value.puedeIniciarSiguienteRonda)
        vm.actualizarContactoCronometro(ronda.id, true)
        assertFalse(vm.uiState.value.puedeIniciarSiguienteRonda)
        vm.solicitarSiguienteRonda(vm.uiState.value.ronda!!.id)
        runCurrent()
        assertTrue(api.avances.isEmpty())
        vm.actualizarContactoCronometro(ronda.id, false)

        api.siguienteRespuesta = ronda.copy(
            id = "ronda-dos", numero = 2,
            jugadores = ronda.jugadores.map { it.copy(solveCount = 1, lastIsDnf = true) },
        )
        vm.solicitarSiguienteRonda(ronda.id, cierreConfirmado = true)
        runCurrent()
        assertTrue(api.avances.single().forzar)
        assertTrue(assertNotNull(vm.uiState.value.ronda).jugadores.all { it.lastIsDnf })
        vm.salir()
    }

    @Test fun rechazoDelServidorNoFuerzaOtraRondaPorSuCuenta() = runTest(dispatcher) {
        val api = ApiFalsa().apply { errorSiguiente = SalasApiException(409, "round_incomplete") }
        val vm = SalasViewModel(api, generarScramble = { "R U R'" }, dispatcherScramble = dispatcher)
        vm.crearSala("Anfitrión", "4x4")
        runCurrent()
        val canal = api.conexiones.single()
        val anterior = canal.ronda("finished")
        canal.emitirRonda(anterior, "host")
        runCurrent()
        vm.solicitarSiguienteRonda(vm.uiState.value.ronda!!.id)
        runCurrent()
        assertTrue(vm.uiState.value.puedeIniciarSiguienteRonda)
        assertFalse(api.avances.single().forzar)

        canal.emitirRonda(anterior.copy(id = "avance-externo", numero = 2), "host")
        runCurrent()
        assertEquals("avance-externo", vm.uiState.value.ronda?.id)
        runCurrent()
        assertEquals(1, api.avances.size)
        vm.salir()
    }

    @Test fun avanceConResultadoConfirmadoEnLaNuevaRondaNoAvisaDePerdida() = runTest(dispatcher) {
        val api = ApiFalsa().apply { errorEnvio = IOException("Respuesta de prueba perdida") }
        val reloj = TestTimeSource()
        val vm = SalasViewModel(api, generarScramble = { "R U R'" }, reloj = reloj)
        vm.unirse(CODIGO, "Invitado")
        runCurrent()
        val canal = api.conexiones.single()
        canal.enviarRonda()
        runCurrent()
        vm.iniciarCronometro(PenalizacionTiempo.NINGUNA)
        runCurrent()
        reloj += 2_030.milliseconds
        vm.detenerYRegistrarTiempo(2.03)
        runCurrent()
        assertTrue(vm.uiState.value.resultadoPendiente)

        val primera = canal.ronda()
        val jugador = primera.jugadores.single().copy(solveCount = 1, lastMilliseconds = 2_030L)
        canal.emitirRonda(primera.copy(id = "ronda-dos", numero = 2, jugadores = listOf(jugador)))
        runCurrent()

        assertNull(vm.uiState.value.aviso)
        assertFalse(vm.uiState.value.resultadoPendiente)
        assertNull(vm.uiState.value.resultadoLocal)
        assertTrue(vm.uiState.value.puedeResolver)
        assertEquals(2_030L, vm.uiState.value.ronda?.jugadores?.single()?.lastMilliseconds)
        vm.salir()
    }

    @Test fun sieteJugadoresPuedenTenerOrdenesDistintosPorPuntosYPorMedia() {
        val jugadores = listOf(
            JugadorRondaSala("1", "Ana", "ready", averageMilliseconds = 12_000L, points = 1),
            JugadorRondaSala("2", "Bruno", "ready", averageMilliseconds = 15_500L, points = 4),
            JugadorRondaSala("3", "Carla", "ready", averageMilliseconds = 13_000L, points = 2),
            JugadorRondaSala("4", "Dani", "ready", averageMilliseconds = 13_000L, points = 2),
            JugadorRondaSala("5", "Eva", "ready", averageMilliseconds = 16_100L, points = 1),
            JugadorRondaSala("6", "Fabio", "ready", lastIsDnf = true),
            JugadorRondaSala("7", "Gina", "ready", averageMilliseconds = 17_300L),
        )
        val ronda = RondaSala("ronda", "R U", jugadores = jugadores)

        assertEquals(listOf("Bruno", "Carla", "Dani", "Ana", "Eva"), ronda.jugadoresPorPuntos().take(5).map { it.nombre })
        assertEquals(listOf("Ana", "Carla", "Dani", "Bruno", "Eva", "Gina", "Fabio"), ronda.jugadoresPorMedia().map { it.nombre })
    }

    @Test fun muestraEstrellaATodosLosGanadoresSoloMientrasSuVictoriaSigaSiendoElUltimoSolve() {
        val primera = JugadorRondaSala("1", "Ana", "ready", lastMilliseconds = 12_001L, points = 1, lastWinRound = 1,
            recentResults = listOf(ResultadoRecienteSala(1, 12_001L)))
        val segunda = primera.copy(id = "2", nombre = "Bruno", lastMilliseconds = 12_009L,
            recentResults = listOf(ResultadoRecienteSala(1, 12_009L)))
        val ronda = RondaSala("ronda-dos", "R U", numero = 2, jugadores = listOf(primera, segunda), lastScoredRound = 1)

        assertTrue(ronda.esUltimoGanador(primera))
        assertTrue(ronda.esUltimoGanador(segunda))
        assertFalse(ronda.esUltimoGanador(primera.copy(estado = "finished", lastMilliseconds = 12_001L,
            recentResults = listOf(ResultadoRecienteSala(2, 12_001L), ResultadoRecienteSala(1, 12_001L)))))
        assertFalse(ronda.esUltimoGanador(segunda.copy(lastIsDnf = true, lastMilliseconds = null)))
        assertFalse(ronda.copy(lastScoredRound = 2).esUltimoGanador(segunda))
        assertFalse(ronda.copy(lastScoredRound = null).esUltimoGanador(primera))
    }

    @Test fun snapshotAtrasadoYRecuperacionParcialNoReviertenPuntosDeUnaVictoria() = runTest(dispatcher) {
        val api = ApiFalsa()
        val vm = SalasViewModel(api, generarScramble = { "R U R'" })
        vm.unirse(CODIGO, "Invitado")
        runCurrent()
        val canal = api.conexiones.single()
        val primera = canal.ronda("finished")
        val previo = primera.jugadores.single()
        val victoria = previo.copy(milisegundos = 22_100L, solveCount = 1, points = 1, lastWinRound = 1,
            averageMilliseconds = 22_100L, lastMilliseconds = 22_100L,
            recentResults = listOf(ResultadoRecienteSala(1, 22_100L, "4x4")))
        canal.emitirRonda(primera.copy(jugadores = listOf(victoria), lastScoredRound = 1))
        canal.emitirRonda(primera.copy(jugadores = listOf(previo.copy(estado = "ready"))))
        runCurrent()

        val fusionada = assertNotNull(vm.uiState.value.ronda)
        assertEquals(1, fusionada.lastScoredRound)
        assertEquals(1, fusionada.jugadores.single().points)
        assertTrue(fusionada.esUltimoGanador(fusionada.jugadores.single()))

        canal.listener.desconectado()
        runCurrent()
        advanceTimeBy(1100L)
        runCurrent()
        val recuperada = api.conexiones.last()
        recuperada.emitirRonda(primera.copy(id = "ronda-dos", numero = 2, jugadores = listOf(previo.copy(estado = "ready"))))
        runCurrent()
        val siguiente = assertNotNull(vm.uiState.value.ronda)
        assertEquals(2, siguiente.numero)
        assertEquals(1, siguiente.jugadores.single().points)
        assertEquals(22_100L, siguiente.jugadores.single().lastMilliseconds)
        assertTrue(siguiente.esUltimoGanador(siguiente.jugadores.single()))
        vm.salir()
    }

    @Test fun recorrePaginasVaciasConCursorYOrdenaElHistorialSinContarDnfEnExtremos() = runTest(dispatcher) {
        val api = ApiFalsa()
        val vm = SalasViewModel(api, generarScramble = { "R U R'" })
        vm.unirse(CODIGO, "Invitado")
        runCurrent()
        val canal = api.conexiones.single()
        val primera = canal.ronda("finished")
        val jugador = primera.jugadores.single().copy(solveCount = 3, averageMilliseconds = 13_000L)
        canal.emitirRonda(primera.copy(numero = 200, jugadores = listOf(jugador)))
        runCurrent()
        val ultimo = ResultadoHistorialSala(200, 10_000L, "4x4")
        val dnf = ResultadoHistorialSala(199, null, "4x4")
        val antiguo = ResultadoHistorialSala(20, 16_000L, "4x4")
        val otraCategoria = ResultadoHistorialSala(12, 4_000L)
        api.cargarHistorial = { _, cursor -> when (cursor) {
            null -> PaginaHistorialSala(1, listOf(dnf, ultimo), nextBefore = 105)
            105 -> PaginaHistorialSala(1, emptyList(), nextBefore = 21)
            21 -> PaginaHistorialSala(1, listOf(otraCategoria, ultimo, antiguo))
            else -> error("Cursor inesperado: $cursor")
        } }

        vm.abrirDetalle(jugador.id)
        runCurrent()

        assertEquals(listOf(null, 105, 21), api.paginas.map { it.second })
        assertTrue(api.paginas.all { it.first == jugador.id })
        val detalle = assertNotNull(vm.uiState.value.detalle)
        assertTrue(detalle.completo)
        assertEquals(listOf(ultimo, dnf, antiguo, otraCategoria), detalle.resultados)
        assertEquals(10_000L, detalle.mejorMilliseconds)
        assertEquals(16_000L, detalle.peorMilliseconds)
        assertEquals(13_000L, detalle.jugador.averageMilliseconds)
        vm.salir()
    }

    @Test fun reintentoDeHistorialRetomaElCursorYConservaLasFilasCargadas() = runTest(dispatcher) {
        val api = ApiFalsa()
        val vm = SalasViewModel(api, generarScramble = { "R U R'" })
        vm.unirse(CODIGO, "Invitado")
        runCurrent()
        val canal = api.conexiones.single()
        canal.enviarRonda()
        runCurrent()
        val jugador = canal.ronda().jugadores.single()
        val fila = ResultadoHistorialSala(3, 14_000L, "4x4")
        api.cargarHistorial = { _, cursor ->
            if (cursor == null) PaginaHistorialSala(1, listOf(fila), nextBefore = 3)
            else throw IOException("Interrupción de prueba")
        }

        vm.abrirDetalle(jugador.id)
        runCurrent()
        assertEquals(listOf(fila), vm.uiState.value.detalle?.resultados)
        assertNotNull(vm.uiState.value.detalle?.aviso)
        api.cargarHistorial = { _, _ -> PaginaHistorialSala(1, listOf(ResultadoHistorialSala(2, null, "4x4"))) }
        vm.reintentarHistorial()
        runCurrent()

        assertEquals(listOf(null, 3, 3), api.paginas.map { it.second })
        assertEquals(listOf(3, 2), vm.uiState.value.detalle?.resultados?.map { it.numeroRonda })
        assertTrue(vm.uiState.value.detalle?.completo == true)
        assertNull(vm.uiState.value.detalle?.aviso)
        vm.cerrarDetalle()
        assertNull(vm.uiState.value.detalle)
        vm.salir()
    }

    @Test fun recuperaRecientesDePaginasPorCategoriaIncluyendoDnfSinRepetirSolicitudes() = runTest(dispatcher) {
        val api = ApiFalsa()
        val vm = SalasViewModel(api, generarScramble = { "R U R'" })
        vm.unirse(CODIGO, "Invitado")
        runCurrent()
        val canal = api.conexiones.single()
        val ronda = canal.ronda()
        val jugador = ronda.jugadores.single().copy(solveCount = 4,
            recentResults = listOf(ResultadoRecienteSala(9, 9_000, "4x4")))
        canal.emitirRonda(ronda.copy(numero = 9, jugadores = listOf(jugador)))
        runCurrent()
        api.cargarHistorial = { _, cursor -> when (cursor) {
            null -> PaginaHistorialSala(1, listOf(ResultadoHistorialSala(9, 9_001, "4x4"),
                ResultadoHistorialSala(8, null, "4x4"), ResultadoHistorialSala(7, 7_000, "3x3")), 7)
            7 -> PaginaHistorialSala(1, emptyList(), 5)
            5 -> PaginaHistorialSala(1, listOf(ResultadoHistorialSala(5, 5_000, "4x4"),
                ResultadoHistorialSala(4, 4_000, "4x4")), 3)
            else -> error("No debería cargar más páginas")
        } }
        vm.cargarRecientes(jugador.id)
        vm.cargarRecientes(jugador.id)
        runCurrent()
        assertEquals(listOf(null, 7, 5), api.paginas.map { it.second })
        assertEquals(listOf(9, 8, 5, 4), vm.uiState.value.recientesRecuperados[jugador.id]?.resultados?.map { it.roundNumber })
        assertEquals(listOf(9_000L, null, 5_000L, 4_000L), vm.uiState.value.recientesRecuperados[jugador.id]?.resultados?.map { it.milliseconds })
        vm.cargarRecientes(jugador.id)
        runCurrent()
        assertEquals(3, api.paginas.size)
        vm.salir()
    }

    @Test fun noConsultaHistorialSiSnapshotYaContieneTodosLosResultados() = runTest(dispatcher) {
        val api = ApiFalsa()
        val vm = SalasViewModel(api, generarScramble = { "R U R'" })
        vm.unirse(CODIGO, "Invitado")
        runCurrent()
        val canal = api.conexiones.single()
        val ronda = canal.ronda()
        val jugador = ronda.jugadores.single().copy(solveCount = 2, recentResults = listOf(
            ResultadoRecienteSala(2, null, "4x4"), ResultadoRecienteSala(1, 12_000, "4x4")))
        canal.emitirRonda(ronda.copy(jugadores = listOf(jugador)))
        runCurrent()
        vm.cargarRecientes(jugador.id)
        runCurrent()
        assertTrue(api.paginas.isEmpty())
        vm.salir()
    }

    @Test fun limitaLaTablaALosCincoResultadosMasRecientes() = runTest(dispatcher) {
        val api = ApiFalsa()
        val vm = SalasViewModel(api, generarScramble = { "R U R'" })
        vm.unirse(CODIGO, "Invitado")
        runCurrent()
        val canal = api.conexiones.single()
        val ronda = canal.ronda()
        val jugador = ronda.jugadores.single().copy(solveCount = 8,
            recentResults = listOf(ResultadoRecienteSala(8, 8_000, "4x4")))
        canal.emitirRonda(ronda.copy(numero = 8, jugadores = listOf(jugador)))
        runCurrent()
        api.cargarHistorial = { _, _ -> PaginaHistorialSala(1, (8 downTo 1).map { numero ->
            ResultadoHistorialSala(numero, if (numero == 6) null else numero * 1_000L, "4x4")
        }) }
        vm.cargarRecientes(jugador.id)
        runCurrent()
        val resultados = vm.uiState.value.recientesRecuperados[jugador.id]?.resultados
        assertEquals(listOf(8, 7, 6, 5, 4), resultados?.map { it.roundNumber })
        assertNull(resultados?.get(2)?.milliseconds)
        vm.salir()
    }

    @Test fun ignoraRespuestaAntiguaYReintentaAlReconectar() = runTest(dispatcher) {
        val api = ApiFalsa()
        val vm = SalasViewModel(api, generarScramble = { "R U R'" })
        vm.unirse(CODIGO, "Invitado")
        runCurrent()
        val canal = api.conexiones.single()
        val ronda = canal.ronda()
        val jugador = ronda.jugadores.single().copy(solveCount = 2)
        canal.emitirRonda(ronda.copy(jugadores = listOf(jugador)))
        runCurrent()
        val antigua = CompletableDeferred<PaginaHistorialSala>()
        api.cargarHistorial = { _, _ -> withContext(NonCancellable) { antigua.await() } }
        vm.cargarRecientes(jugador.id)
        runCurrent()
        canal.listener.desconectado()
        runCurrent()
        assertEquals(ConexionSala.RECONECTANDO, vm.uiState.value.conexion)
        advanceTimeBy(1_001)
        runCurrent()
        val reconexion = api.conexiones.last()
        reconexion.emitirRonda(ronda.copy(jugadores = listOf(jugador)))
        runCurrent()
        api.cargarHistorial = { _, _ -> PaginaHistorialSala(1, listOf(
            ResultadoHistorialSala(2, 12_000, "4x4"), ResultadoHistorialSala(1, null, "4x4"))) }
        vm.cargarRecientes(jugador.id)
        runCurrent()
        antigua.complete(PaginaHistorialSala(1, listOf(ResultadoHistorialSala(99, 1, "4x4"))))
        runCurrent()
        assertEquals(listOf(2, 1), vm.uiState.value.recientesRecuperados[jugador.id]?.resultados?.map { it.roundNumber })
        vm.salir()
    }

    @Test fun respuestaPendienteNoSustituyeUnSnapshotMasNuevoYSePuedeReintentarUnError() = runTest(dispatcher) {
        val api = ApiFalsa()
        val vm = SalasViewModel(api, generarScramble = { "R U R'" })
        vm.unirse(CODIGO, "Invitado")
        runCurrent()
        val canal = api.conexiones.single()
        val ronda = canal.ronda()
        val jugador = ronda.jugadores.single().copy(solveCount = 2)
        canal.emitirRonda(ronda.copy(jugadores = listOf(jugador)))
        runCurrent()
        val pendiente = CompletableDeferred<PaginaHistorialSala>()
        api.cargarHistorial = { _, _ -> withContext(NonCancellable) { pendiente.await() } }
        vm.cargarRecientes(jugador.id)
        runCurrent()
        val nuevo = jugador.copy(solveCount = 3, recentResults = listOf(ResultadoRecienteSala(3, 9_000, "4x4")))
        canal.emitirRonda(ronda.copy(numero = 3, jugadores = listOf(nuevo)))
        runCurrent()
        api.cargarHistorial = { _, _ -> throw IOException("Error de prueba") }
        vm.cargarRecientes(jugador.id)
        runCurrent()
        pendiente.complete(PaginaHistorialSala(1, listOf(ResultadoHistorialSala(2, 20_000, "4x4"))))
        runCurrent()
        assertNull(vm.uiState.value.recientesRecuperados[jugador.id])
        api.cargarHistorial = { _, _ -> PaginaHistorialSala(1, listOf(
            ResultadoHistorialSala(3, 10_000, "4x4"), ResultadoHistorialSala(2, 20_000, "4x4"),
            ResultadoHistorialSala(1, null, "4x4"))) }
        vm.cargarRecientes(jugador.id)
        runCurrent()
        val resultados = vm.uiState.value.recientesRecuperados[jugador.id]?.resultados
        assertEquals(listOf(3, 2, 1), resultados?.map { it.roundNumber })
        assertEquals(9_000L, resultados?.first()?.milliseconds)
        vm.salir()
    }

    @Test fun abrirEstadisticasDuranteElSolveNoReiniciaLaMedicion() = runTest(dispatcher) {
        val api = ApiFalsa()
        val reloj = TestTimeSource()
        val vm = SalasViewModel(api, generarScramble = { "R U R'" }, reloj = reloj)
        vm.unirse(CODIGO, "Invitado")
        runCurrent()
        val canal = api.conexiones.single()
        canal.enviarRonda()
        runCurrent()
        vm.iniciarCronometro(PenalizacionTiempo.NINGUNA)
        runCurrent()
        reloj += 1_900.milliseconds

        vm.abrirDetalle(canal.ronda().jugadores.single().id)
        runCurrent()
        assertTrue(vm.uiState.value.timerState.estaCorriendo)
        reloj += 1_400.milliseconds
        vm.cerrarDetalle()
        vm.detenerYRegistrarTiempo(1.4)
        runCurrent()

        assertEquals(3_300L, api.envios.single().third)
        vm.salir()
    }

    @Test fun laInspeccionCaducaEnElViewModelAunqueNoEsteLaVistaDelReloj() = runTest(dispatcher) {
        val api = ApiFalsa()
        val reloj = TestTimeSource()
        val vm = SalasViewModel(api, generarScramble = { "R U R'" }, reloj = reloj)
        vm.unirse(CODIGO, "Invitado")
        runCurrent()
        val canal = api.conexiones.single()
        canal.enviarRonda(inspeccion = true)
        runCurrent()
        vm.iniciarInspeccion()
        vm.abrirDetalle(canal.ronda().jugadores.single().id)
        runCurrent()
        reloj += 17_000.milliseconds
        advanceTimeBy(17_001)
        runCurrent()

        assertFalse(vm.uiState.value.timerState.enCurso)
        assertEquals(PenalizacionTiempo.DNF, vm.uiState.value.resultadoLocal?.penalizacion)
        assertEquals(1, api.envios.size)
        assertNull(api.envios.single().third)
        assertEquals("inspection_timeout", api.motivosDnf.single())
        vm.salir()
    }

    @Test fun unaSalidaBreveConservaLaMarcaOriginalDelCronometro() = runTest(dispatcher) {
        val api = ApiFalsa()
        val reloj = TestTimeSource()
        val vm = SalasViewModel(api, reloj = reloj)
        vm.unirse(CODIGO, "Invitado")
        runCurrent()
        api.conexiones.single().enviarRonda()
        runCurrent()

        vm.iniciarCronometro()
        reloj += 1_000.milliseconds
        vm.actualizarPrimerPlano(false)
        reloj += 4_999.milliseconds
        vm.actualizarPrimerPlano(true)
        assertTrue(vm.uiState.value.timerState.estaCorriendo)
        reloj += 1_001.milliseconds
        vm.detenerYRegistrarTiempo()
        runCurrent()

        assertEquals(7_000L, api.envios.single().third)
        assertFalse(vm.uiState.value.intentoInterrumpido)
        vm.salir()
    }

    @Test fun unaSalidaLargaDuranteInspeccionEnviaUnSoloDnfAlVolver() = runTest(dispatcher) {
        val api = ApiFalsa()
        val reloj = TestTimeSource()
        val vm = SalasViewModel(api, reloj = reloj)
        vm.unirse(CODIGO, "Invitado")
        runCurrent()
        api.conexiones.single().enviarRonda(inspeccion = true)
        runCurrent()

        vm.iniciarInspeccion()
        vm.actualizarPrimerPlano(false)
        reloj += 17_100.milliseconds
        advanceTimeBy(17_101)
        assertTrue(api.envios.isEmpty())
        vm.actualizarPrimerPlano(true)
        vm.actualizarPrimerPlano(true)
        vm.iniciarInspeccion()
        runCurrent()

        assertNull(api.envios.single().third)
        assertEquals("interrupted", api.motivosDnf.single())
        assertTrue(vm.uiState.value.intentoInterrumpido)
        assertFalse(vm.uiState.value.puedeResolver)
        vm.salir()
    }

    @Test fun sinConexionBloqueaElInicioPeroPermiteGuardarUnaSolveEnCurso() = runTest(dispatcher) {
        val api = ApiFalsa()
        val reloj = TestTimeSource()
        val resultados = MemoriaSala()
        val vm = SalasViewModel(api, reloj = reloj, almacenResultados = resultados)
        vm.unirse(CODIGO, "Invitado")
        runCurrent()
        val inicial = api.conexiones.single()
        inicial.enviarRonda("ready")
        runCurrent()

        inicial.listener.desconectado()
        runCurrent()
        assertTrue(vm.uiState.value.esperaConexionParaIniciar)
        vm.iniciarCronometro()
        assertFalse(vm.uiState.value.timerState.estaCorriendo)
        assertTrue(api.intentosEnviados.isEmpty())

        advanceTimeBy(1100)
        runCurrent()
        val reconectado = api.conexiones.last()
        reconectado.enviarRonda("ready")
        runCurrent()
        assertFalse(vm.uiState.value.esperaConexionParaIniciar)
        vm.iniciarCronometro()
        runCurrent()
        reloj += 1230.milliseconds

        reconectado.listener.desconectado()
        runCurrent()
        assertTrue(vm.uiState.value.timerState.estaCorriendo)
        assertFalse(vm.uiState.value.esperaConexionParaIniciar)
        api.errorEnvio = IOException("Sin conexión")
        vm.detenerYRegistrarTiempo()
        runCurrent()
        assertFalse(vm.uiState.value.timerState.estaCorriendo)
        assertTrue(vm.uiState.value.resultadoPendiente)
        assertEquals(1230L, api.envios.single().third)
        assertNotNull(resultados.contenido)
        vm.salir()
    }

    @Test fun perderLaRespuestaYReconectarMantieneElIntentoYLaMarca() = runTest(dispatcher) {
        val api = ApiFalsa().apply { errorEstado = IOException("Respuesta de inicio perdida") }
        val reloj = TestTimeSource()
        val vm = SalasViewModel(api, reloj = reloj)
        vm.unirse(CODIGO, "Invitado")
        runCurrent()
        val inicial = api.conexiones.single()
        inicial.enviarRonda("ready")
        runCurrent()
        vm.iniciarCronometro()
        runCurrent()
        assertTrue(vm.uiState.value.timerState.estaCorriendo)
        reloj += 500.milliseconds
        inicial.listener.desconectado()
        runCurrent()
        advanceTimeBy(1100)
        runCurrent()
        val reconectado = api.conexiones.last()
        assertTrue(reconectado !== inicial)
        reconectado.enviarRonda("solving")
        runCurrent()
        assertTrue(vm.uiState.value.timerState.estaCorriendo)
        reloj += 730.milliseconds
        vm.detenerYRegistrarTiempo()
        runCurrent()
        val intento = api.intentosResultado.single()
        assertNotNull(intento)
        assertEquals(listOf(intento, intento), api.intentosEnviados)
        assertEquals(1230L, api.envios.single().third)
        vm.salir()
    }

    @Test fun unaReservaRechazadaDetieneElRelojYBloqueaOtroInicio() = runTest(dispatcher) {
        val api = ApiFalsa().apply { errorEstado = SalasApiException(409, "attempt_conflict") }
        val vm = SalasViewModel(api, reloj = TestTimeSource())
        vm.unirse(CODIGO, "Invitado")
        runCurrent()
        val canal = api.conexiones.single()
        canal.enviarRonda("ready")
        runCurrent()
        vm.iniciarCronometro()
        runCurrent()
        assertFalse(vm.uiState.value.timerState.estaCorriendo)
        assertFalse(vm.uiState.value.puedeResolver)
        assertTrue(vm.uiState.value.intentoInterrumpido)
        canal.enviarRonda("ready")
        runCurrent()
        vm.iniciarCronometro()
        runCurrent()
        assertEquals(1, api.intentosEnviados.size)
        assertTrue(api.envios.isEmpty())
        vm.salir()
    }

    @Test fun volverDesdeUnProcesoNuevoCierraElIntentoQueElServidorAunVeCorriendo() = runTest(dispatcher) {
        val api = ApiFalsa()
        val vm = SalasViewModel(api)
        vm.unirse(CODIGO, "Invitado")
        runCurrent()
        val canal = api.conexiones.single()
        canal.enviarRonda("solving")
        canal.enviarRonda("solving")
        runCurrent()
        vm.iniciarCronometro()

        assertNull(api.envios.single().third)
        assertTrue(vm.uiState.value.intentoInterrumpido)
        assertFalse(vm.uiState.value.timerState.estaCorriendo)
        vm.salir()
    }

    @Test fun unaSalaEnPausaExplicaElPlazoYPermiteOtroCodigo() = runTest(dispatcher) {
        val api = ApiFalsa().apply { errorConsulta = SalasApiException(423, "room_paused", 2_000_000_000_000L) }
        val vm = SalasViewModel(api)
        vm.unirse(CODIGO, "Invitado")
        runCurrent()
        assertTrue(vm.uiState.value.aviso.orEmpty().contains("puede reabrirla hasta"))
        assertFalse(vm.uiState.value.ocupada)
        assertTrue(api.conexiones.isEmpty())
        api.errorConsulta = null
        vm.unirse(CODIGO, "Invitado")
        runCurrent()
        assertEquals(1, api.conexiones.size)
        vm.salir()
    }

    @Test fun laCaducidadAlVolverQuitaLaSalaGuardadaYDevuelveAlFormulario() = runTest(dispatcher) {
        val api = ApiFalsa()
        val almacen = MemoriaSala()
        val vm = SalasViewModel(api, almacenSala = almacen)
        vm.unirse(CODIGO, "Invitado")
        runCurrent()
        api.conexiones.single().enviarRonda()
        runCurrent()
        vm.reintentar()
        runCurrent()
        api.conexiones.last().listener.accesoRechazado(SalasApiException(410, "room_expired"))
        runCurrent()
        assertNull(vm.uiState.value.ronda)
        assertNull(vm.uiState.value.codigo)
        assertNull(vm.uiState.value.codigoParaVolver)
        assertTrue(vm.uiState.value.aviso.orEmpty().contains("Sala caducada"))
        val reabierto = SalasViewModel(api, almacenSala = almacen)
        runCurrent()
        assertNull(reabierto.uiState.value.codigoParaVolver)
    }

    @Test fun conservaCredencialAlVolverPorCodigoDespuesDeJugarEnOtraSala() = runTest(dispatcher) {
        val api = ApiFalsa()
        val almacen = MemoriaSala()
        val vm = SalasViewModel(api, almacenSala = almacen)
        vm.unirse(CODIGO, "Invitado")
        runCurrent()
        val credencial = api.conexiones.single().jugador
        vm.salir()
        runCurrent()
        vm.unirse("AB23CE", "Invitado")
        runCurrent()
        assertTrue(credencial != api.conexiones.last().jugador)
        vm.salir()
        runCurrent()

        val reabierto = SalasViewModel(api, almacenSala = almacen)
        runCurrent()
        reabierto.unirse(CODIGO, "Invitado")
        runCurrent()
        assertEquals(credencial, api.jugadorConsultado)
        assertEquals(credencial, api.conexiones.last().jugador)
        reabierto.salir()
    }

    private data class Avance(val categoria: String, val scramble: String, val inspeccion: Boolean, val anterior: String, val forzar: Boolean)

    private class ApiFalsa : SalasApi {
        var categoriaCreada: String? = null
        var codigoConsultado: String? = null
        var jugadorConsultado: String? = null
        var errorConsulta: Exception? = null
        var errorEnvio: IOException? = null
        var antesDeEnviarResultado: (suspend () -> Unit)? = null
        var errorSiguiente: SalasApiException? = null
        var siguienteRespuesta: RondaSala? = null
        val conexiones = mutableListOf<SocketFalso>()
        val envios = mutableListOf<Triple<String, String, Long?>>()
        val motivosDnf = mutableListOf<String?>()
        val penalizacionesEnviadas = mutableListOf<Boolean>()
        val estadosEnviados = mutableListOf<String>()
        val intentosEnviados = mutableListOf<String>()
        val intentosResultado = mutableListOf<String?>()
        var errorEstado: IOException? = null
        val avances = mutableListOf<Avance>()
        val paginas = mutableListOf<Pair<String, Int?>>()
        var cargarHistorial: suspend (String, Int?) -> PaginaHistorialSala = { _, _ -> PaginaHistorialSala(1, emptyList()) }

        override suspend fun crear(categoria: String): SalaCreada {
            categoriaCreada = categoria
            return SalaCreada(1, CODIGO, TOKEN_ANFITRION)
        }

        override suspend fun comprobar(codigo: String, jugador: String?, anfitrion: String?): String {
            codigoConsultado = codigo
            jugadorConsultado = jugador
            errorConsulta?.let { throw it }
            return codigo
        }

        override suspend fun iniciarRonda(codigo: String, anfitrion: String, categoria: String, scramble: String): RondaSala =
            conexiones.last().ronda().copy(categoria = categoria, scramble = scramble)

        override suspend fun siguienteRonda(codigo: String, anfitrion: String, categoria: String, scramble: String,
            inspeccion: Boolean, rondaAnterior: String, forzar: Boolean): RondaSala {
            avances += Avance(categoria, scramble, inspeccion, rondaAnterior, forzar)
            errorSiguiente?.let { throw it }
            return checkNotNull(siguienteRespuesta)
        }

        override suspend fun avisarEstado(codigo: String, jugador: String, rondaId: String, estado: String, intentoId: String): RondaSala {
            estadosEnviados += estado
            intentosEnviados += intentoId
            errorEstado?.let { throw it }
            return conexiones.last().ronda(estado).copy(id = rondaId)
        }

        override suspend fun enviarResultado(codigo: String, jugador: String, rondaId: String, milisegundos: Long?,
            motivoDnf: String?, intentoId: String?, penalizacionInspeccionMasDos: Boolean): RondaSala {
            envios += Triple(jugador, rondaId, milisegundos)
            motivosDnf += motivoDnf
            penalizacionesEnviadas += penalizacionInspeccionMasDos
            intentosResultado += intentoId
            val error = errorEnvio
            antesDeEnviarResultado?.invoke()
            error?.let { throw it }
            val ronda = conexiones.last().ronda("finished")
            return ronda.copy(id = rondaId, jugadores = ronda.jugadores.map {
                it.copy(milisegundos = milisegundos, solveCount = 1, lastMilliseconds = milisegundos, lastIsDnf = milisegundos == null,
                    inspectionPlusTwo = penalizacionInspeccionMasDos)
            })
        }

        override suspend fun historial(codigo: String, jugador: String, jugadorId: String, antesDe: Int?): PaginaHistorialSala {
            paginas += jugadorId to antesDe
            return cargarHistorial(jugadorId, antesDe)
        }

        override fun conectar(
            codigo: String,
            nombre: String,
            jugador: String,
            anfitrion: String?,
            listener: SalasSocketListener,
        ): ConexionSocketSala = SocketFalso(nombre, jugador, anfitrion, listener).also(conexiones::add)
    }

    private class SocketFalso(
        val nombre: String,
        val jugador: String,
        val anfitrion: String?,
        val listener: SalasSocketListener,
    ) : ConexionSocketSala {
        var cerrado = false
        private var conInspeccion = false
        private val id = MessageDigest.getInstance("SHA-256").digest(jugador.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it.toInt() and 0xff) }

        fun enviarEstado(categoria: String?, rolPropio: String, gestionAnfitrion: Boolean = false) {
            listener.estado(EstadoSalaRemoto(1, "room_state", listOf(ParticipanteSala(id, nombre, rolPropio)),
                categoria, managedHost = gestionAnfitrion))
        }

        fun ronda(estado: String = "ready"): RondaSala = RondaSala(
            id = "una-ronda-de-prueba",
            scramble = "R U R' U'",
            categoria = "4x4",
            inspeccion = conInspeccion,
            jugadores = listOf(JugadorRondaSala(id, nombre, estado)),
        )

        fun enviarRonda(estado: String = "ready", inspeccion: Boolean = false, milisegundos: Long? = null) {
            conInspeccion = inspeccion
            val ronda = ronda(estado)
            val jugadores = ronda.jugadores.map { it.copy(milisegundos = milisegundos) }
            emitirRonda(ronda.copy(jugadores = jugadores))
        }

        fun emitirRonda(ronda: RondaSala, rol: String = "guest") {
            listener.estado(EstadoSalaRemoto(1, "room_state", listOf(ParticipanteSala(id, nombre, rol)), ronda.categoria, ronda))
        }

        override fun cerrar() {
            cerrado = true
        }
    }

    private companion object {
        const val CODIGO = "AB23CD"
        val TOKEN_ANFITRION = "a".repeat(64)
    }
}
