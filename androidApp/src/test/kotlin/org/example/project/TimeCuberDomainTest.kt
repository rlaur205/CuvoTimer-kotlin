package org.example.project

import org.example.project.domain.NxNCubeState
import org.example.project.domain.PyraminxState
import org.example.project.domain.ResultadoPromedio
import org.example.project.domain.ScrambleGenerator
import org.example.project.domain.ScrambleService
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.time.TestTimeSource
import kotlin.time.Duration.Companion.seconds
import org.example.project.domain.SkewbState
import org.example.project.domain.Square1State
import org.example.project.domain.avg
import org.example.project.domain.desviacion
import org.example.project.domain.extremosDePromedio
import org.example.project.domain.formatoPromedio
import org.example.project.domain.formatoTiempo
import org.example.project.domain.importacion.ImportacionException
import org.example.project.domain.importacion.ImportadorCSTimer
import org.example.project.domain.importacion.ImportadorTwistyTimer
import org.example.project.domain.mediaTotal
import org.example.project.domain.mejorTiempo
import org.example.project.domain.mo3
import org.example.project.domain.pbAvg
import org.example.project.domain.peorTiempo
import org.example.project.model.CriterioTiempos
import org.example.project.model.PenalizacionTiempo
import org.example.project.model.PuzzleCatalog
import org.example.project.model.Tiempo
import org.example.project.platform.InMemoryStorage
import org.example.project.ui.cronometro.identificarMejorYPeorRecientes
import org.example.project.viewmodel.RubikViewModel
import kotlin.math.abs
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class TimeCuberDomainTest {

    private fun t(seg: Double, pen: PenalizacionTiempo = PenalizacionTiempo.NINGUNA) = Tiempo(
        tiempo = seg,
        scramble = "R U R' U'",
        fechaEpochMillis = 1_760_000_000_000L,
        categoria = "3x3",
    ).conPenalizacion(pen)

    @Test
    fun formatoTiempoYPenalizaciones() {
        assertEquals("14.230", formatoTiempo(14.23))
        assertEquals("1:05.040", formatoTiempo(65.04))
        assertEquals("14.23", t(14.23).texto(largo = false))
        assertEquals("16.23+", t(14.23, PenalizacionTiempo.MAS_DOS).texto(largo = false))
        assertEquals("16.23(+2)", t(14.23, PenalizacionTiempo.MAS_DOS).texto(largo = true))
        assertEquals("DNF", t(14.23, PenalizacionTiempo.DNF).texto(largo = false))
        assertEquals("14.23(DNF)", t(14.23, PenalizacionTiempo.DNF).texto(largo = true))
    }

    @Test
    fun estadisticasConPenalizacionesYCasosLimite() {
        // Ejemplo exacto del informe de TimeCuber: 12.00, 13.00, 14.00, DNF, 16.00(+2 => 18.00)
        val tiempos = listOf(
            t(12.0),
            t(13.0),
            t(14.0),
            t(15.0, PenalizacionTiempo.DNF),
            t(16.0, PenalizacionTiempo.MAS_DOS),
        )
        assertEquals("15.00", formatoPromedio(avg(tiempos, 5)))
        assertEquals(ResultadoPromedio.Dnf, mo3(tiempos))
        assertEquals("12.00", mejorTiempo(tiempos)?.texto(largo = true))
        assertEquals("18.00(+2)", peorTiempo(tiempos)?.texto(largo = true))
        assertEquals("14.25", formatoPromedio(mediaTotal(tiempos)))
        assertNotEquals("—", desviacion(tiempos))

        // Dos DNFs en Ao5 => DNF
        val dosDnf = listOf(t(10.0), t(11.0, PenalizacionTiempo.DNF), t(12.0), t(13.0, PenalizacionTiempo.DNF), t(14.0))
        assertEquals(ResultadoPromedio.Dnf, avg(dosDnf, 5))
        assertEquals(dosDnf[1].id, extremosDePromedio(dosDnf).peor?.id)
        assertEquals(dosDnf[0].id, extremosDePromedio(dosDnf).mejor?.id)

        // PB Ao5 encuentra la mejor ventana
        val serie = listOf(t(20.0), t(19.0), t(18.0), t(12.0), t(12.5), t(13.0), t(12.2), t(12.8))
        val pb5 = pbAvg(serie, 5)
        val valorPb5 = pb5.resultado as ResultadoPromedio.Valor
        assertTrue(abs(valorPb5.segundos - 12.5) < 0.001)
    }

    @Test
    fun extremosDePromedioConMasDosYDnf() {
        // a) El +2 convierte 11.5 en 13.5 y lo vuelve el peor del promedio
        val conMasDos = listOf(
            t(10.0),
            t(12.0),
            t(11.5, PenalizacionTiempo.MAS_DOS),
            t(13.0),
            t(11.0),
        )
        val extremosMasDos = extremosDePromedio(conMasDos)
        assertEquals("10.00", extremosMasDos.mejor?.texto(largo = false))
        assertEquals("13.50+", extremosMasDos.peor?.texto(largo = false))
        assertEquals(PenalizacionTiempo.MAS_DOS, extremosMasDos.peor?.penalizacion)

        // b) Con DNF, el peor es el DNF; peorTiempo() sigue devolviendo el peor válido
        val conDnf = listOf(
            t(9.5),
            t(11.0),
            t(9.0, PenalizacionTiempo.DNF),
            t(12.0),
            t(10.5),
        )
        val extremosDnf = extremosDePromedio(conDnf)
        assertEquals("9.50", extremosDnf.mejor?.texto(largo = false))
        assertEquals("DNF", extremosDnf.peor?.texto(largo = false))
        assertEquals(PenalizacionTiempo.DNF, extremosDnf.peor?.penalizacion)
        assertEquals("12.00", peorTiempo(conDnf)?.texto(largo = false))

        // Si hay varios DNF, se usa el primero de la ventana cronológica.
        val dnfAnterior = t(8.0, PenalizacionTiempo.DNF)
        val dnfReciente = t(9.0, PenalizacionTiempo.DNF)
        val conDosDnf = listOf(dnfAnterior, t(9.5), dnfReciente, t(12.0))
        assertEquals(dnfAnterior.id, extremosDePromedio(conDosDnf).peor?.id)

        // c) Todos DNF: no hay mejor y el peor es un DNF
        val todosDnf = listOf(
            t(10.0, PenalizacionTiempo.DNF),
            t(11.0, PenalizacionTiempo.DNF),
        )
        val extremosTodosDnf = extremosDePromedio(todosDnf)
        assertEquals(null, extremosTodosDnf.mejor)
        assertEquals(PenalizacionTiempo.DNF, extremosTodosDnf.peor?.penalizacion)
        assertEquals("DNF", extremosTodosDnf.peor?.texto(largo = false))
    }

    @Test
    fun simuladoresIdentidadDeCiclos() {
        // Cubo 3x3: aplicar cualquier giro 4 veces vuelve a resuelto
        val c3 = NxNCubeState(3)
        c3.applyScramble("R R R R U U U U F F F F L L L L D D D D B B B B")
        for (f in 0 until 6) {
            assertTrue(c3.faces[f].all { it == f }, "Face $f debe estar resuelta")
        }

        // Sexy move × 6 = identidad en 3x3
        val sexy = NxNCubeState(3)
        repeat(6) { sexy.applyScramble("R U R' U'") }
        for (f in 0 until 6) {
            assertTrue(sexy.faces[f].all { it == f })
        }

        // Cubo 5x5 con giros anchos: Rw × 4 = identidad
        val c5 = NxNCubeState(5)
        c5.applyScramble("Rw Rw Rw Rw Uw Uw Uw Uw Fw Fw Fw Fw")
        for (f in 0 until 6) {
            assertTrue(c5.faces[f].all { it == f })
        }

        // Pyraminx: 3 veces cualquier movimiento = identidad
        val pyra = PyraminxState()
        pyra.applyScramble("U U U L L L R R R B B B u u u l l l r r r b b b")
        assertTrue(pyra.faces[0].all { it == pyra.faces[0][0] })

        // Skewb: 3 veces = identidad
        val skewb = SkewbState()
        skewb.applyScramble("U U U R R R L L L B B B")
        for (f in 0 until 6) {
            assertTrue(skewb.faces[f].all { it == f })
        }

        // Square-1: / / = identidad
        val sq1 = Square1State()
        val origTop = sq1.top.copyOf()
        val origBot = sq1.bottom.copyOf()
        sq1.applyScramble("/ /")
        assertTrue(sq1.top.contentEquals(origTop))
        assertTrue(sq1.bottom.contentEquals(origBot))
    }

    @Test
    fun simuladoresConservanLaOrientacionDeLasPegatinas() {
        val pyraminx = PyraminxState()
        assertTrue(pyraminx.applyScramble("U"))
        assertContentEquals(intArrayOf(5, 5, 5, 5, 2, 2, 2, 2, 2), pyraminx.faces[0])

        val skewb = SkewbState()
        assertTrue(skewb.applyScramble("R"))
        assertContentEquals(intArrayOf(3, 1, 3, 3, 3), skewb.faces[1])
        assertContentEquals(intArrayOf(1, 1, 5, 1, 1), skewb.faces[5])

        val square1 = Square1State()
        assertTrue(square1.applyScramble("/"))
        assertContentEquals(intArrayOf(0, 1, 2, 3, 4, 5, 12, 13, 14, 15, 16, 17), square1.top)
        assertTrue(square1.ecuadorInvertido)
        assertEquals(1, Square1State.lateral(square1.top[7]))
        assertEquals(2, Square1State.lateral(square1.top[8]))
    }

    @Test
    fun todasLasCategoriasTienenGeneradorConfigurado() {
        val categorias = PuzzleCatalog.puzzles.flatMap { puzzle -> puzzle.eventos.map { it.id } }
        assertEquals(15, categorias.size)
        categorias.forEach { categoria -> assertTrue(ScrambleGenerator.evento(categoria).isNotBlank()) }
        assertEquals("333bf", ScrambleGenerator.evento("3x3 BLD"))
        assertEquals("444bf", ScrambleGenerator.evento("4x4 BLD"))
        assertEquals("555bf", ScrambleGenerator.evento("5x5 BLD"))
        assertTrue(NxNCubeState(4).applyScramble("Rw Uw' x' y"))
        assertTrue(NxNCubeState(5).applyScramble("Rw Uw' 3Uw2 3Lw'"))
    }

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    @Test
    fun viewModelPersistenciaOrdenYBorradoSesion() = runTest {
        val storage = InMemoryStorage()
        val clock = TestTimeSource()
        fun modelo() = RubikViewModel(storage, ScrambleService(backgroundScope) { "R U R' U'" }, backgroundScope, clock)
        val vm = modelo()

        assertTrue(vm.crearSesion("Practica", "3x3"))
        val practica = vm.uiState.value.sesiones.last()
        vm.seleccionarSesion(practica)
        runCurrent()

        vm.iniciarCronometro()
        vm.detenerYRegistrarTiempo(14.50)
        runCurrent()
        vm.iniciarCronometro()
        vm.detenerYRegistrarTiempo(11.20)
        runCurrent()
        vm.iniciarCronometro()
        vm.detenerYRegistrarTiempo(13.00)
        runCurrent()
        assertEquals(3, vm.uiState.value.sesionActual.tiempos.size)

        // Orden ascendente se mantiene correctamente
        vm.cambiarOrden(CriterioTiempos.TIEMPO)
        assertEquals("11.20", vm.uiState.value.tiemposRecorrer.first().texto(largo = false))

        // Penalización +2
        val mejorId = vm.uiState.value.tiemposRecorrer.first().id
        vm.establecerPenalizacion(PenalizacionTiempo.MAS_DOS, mejorId)
        assertEquals("13.20+", vm.uiState.value.sesionActual.tiempos.first { it.id == mejorId }.texto(largo = false))

        // Borrar sesión persiste en storage (arreglando el bug de iOS)
        val totalAntes = vm.uiState.value.sesiones.size
        vm.borrarSesion(practica)
        assertEquals(totalAntes - 1, vm.uiState.value.sesiones.size)

        // Recargar nuevo VM desde el mismo storage confirma persistencia
        val vm2 = modelo()
        assertEquals(totalAntes - 1, vm2.uiState.value.sesiones.size)

        // Modo Retro y Tema Retro persisten correctamente
        vm2.setModoRetro(false)
        vm2.setTemaRetro(org.example.project.model.TemaRetro.OSCURO)
        vm2.setInspeccion15s(true)
        vm2.setOcultarTiempoCorriendo(true)
        val vm3 = modelo()
        runCurrent()
        assertEquals(false, vm3.uiState.value.ajustes.modoRetro)
        assertEquals(org.example.project.model.TemaRetro.OSCURO, vm3.uiState.value.ajustes.temaRetro)
        assertEquals(true, vm3.uiState.value.ajustes.inspeccion15s)
        assertEquals(true, vm3.uiState.value.ajustes.ocultarTiempoCorriendo)

        // Flujo de inspección 15 s: normal, +2 (entre 15 y 17 s) y DNF (> 17 s)
        vm3.iniciarInspeccion()
        assertTrue(vm3.uiState.value.timerState.enInspeccion)
        assertTrue(vm3.uiState.value.timerState.enCurso)

        clock += 15.seconds
        vm3.iniciarCronometro(PenalizacionTiempo.MAS_DOS)
        assertTrue(vm3.uiState.value.timerState.estaCorriendo)
        assertEquals(false, vm3.uiState.value.timerState.enInspeccion)
        vm3.detenerYRegistrarTiempo(10.0)
        assertEquals("12.00+", vm3.uiState.value.resultadoCronometro?.texto(largo = false))

        runCurrent()
        vm3.iniciarInspeccion()
        clock += 17.seconds
        vm3.registrarDnfPorInspeccion()
        assertEquals(false, vm3.uiState.value.timerState.enCurso)
        assertEquals("DNF", vm3.uiState.value.resultadoCronometro?.texto(largo = false))
    }

    @Test
    fun importadorCSTimerMultiplesSesionesPenalizacionesYOmisiones() {
        val respaldo = """
            {
              "session1": [
                [[0, 5260], "L' B' L B'", "", 1712011019],
                [[2000, 10000], "R U R' U'", "", 1712011100],
                [[-1, 8500], "F R U' R'", "", 1712011200]
              ],
              "session2": [
                [[0, 12340], "U2 R2 F2", "", 1712012000]
              ],
              "session3": [
                [[0, 4500], "UR2+ DR1-", "", 1712013000]
              ],
              "properties": {
                "sessionData": "{\"1\":{\"name\":1,\"opt\":{\"scrType\":\"pyrso\"},\"rank\":2},\"2\":{\"name\":\"Main 3x3\",\"opt\":{},\"rank\":1},\"3\":{\"name\":\"Clock\",\"opt\":{\"scrType\":\"clkwca\"},\"rank\":3}}"
              }
            }
        """.trimIndent()

        val resultado = ImportadorCSTimer.interpretar(respaldo)
        assertEquals(2, resultado.sesiones.size)
        assertEquals(1, resultado.sesionesOmitidas)
        assertEquals(1, resultado.tiemposOmitidos)

        // Ordenadas por rank: session2 (rank 1) primero, luego session1 (rank 2)
        assertEquals("Main 3x3", resultado.sesiones[0].nombre)
        assertEquals("3x3", resultado.sesiones[0].categoria)
        assertEquals(1, resultado.sesiones[0].tiempos.size)

        val pyra = resultado.sesiones[1]
        assertEquals("1", pyra.nombre)
        assertEquals("Pyraminx", pyra.categoria)
        assertEquals(3, pyra.tiempos.size)
        assertEquals(PenalizacionTiempo.NINGUNA, pyra.tiempos[0].penalizacion)
        assertEquals(5260, pyra.tiempos[0].milisegundos)
        assertEquals(1712011019_000L, pyra.tiempos[0].fechaEpochMillis)
        assertEquals(PenalizacionTiempo.MAS_DOS, pyra.tiempos[1].penalizacion)
        assertEquals(PenalizacionTiempo.DNF, pyra.tiempos[2].penalizacion)

        // Deduplicación al importar dos veces el mismo respaldo en RubikViewModel
        val storage = InMemoryStorage()
        val vm = rubikDePrueba(storage = storage)
        val antes = vm.uiState.value.sesiones.size
        assertEquals(2, vm.importarSesiones(resultado.sesiones))
        assertEquals(antes + 2, vm.uiState.value.sesiones.size)
        assertEquals(0, vm.importarSesiones(resultado.sesiones))
        assertEquals(antes + 2, vm.uiState.value.sesiones.size)
    }

    @Test
    fun importadorTwistyTimerFormatoFechasDnfYNombreDuplicado() {
        val contenido = """
            "2.67";"B L' B R' U";"2026-06-14T13:57:29.233-05:00"
            "1:05.42";"R U ""doble"" F";"2026-06-14T13:58:00Z"
            "--";"U' L R'";"2026-06-14T14:00:00+02:00";"DNF"
            "1h 02:03.04";"R2 U2";"2026-06-14T14:05:00.5-05:00";"DNF"
        """.trimIndent()

        val resultado = ImportadorTwistyTimer.interpretar(
            contenido = contenido,
            nombreArchivo = "Solves_pyra_Normal_2026-11-21_12-28 (1).txt",
        )
        assertEquals(1, resultado.sesiones.size)
        assertEquals(0, resultado.sesionesOmitidas)
        val sesion = resultado.sesiones.first()
        assertEquals("Normal", sesion.nombre)
        assertEquals("Pyraminx", sesion.categoria)
        assertEquals(4, sesion.tiempos.size)

        assertEquals(2670, sesion.tiempos[0].milisegundos)
        assertEquals(PenalizacionTiempo.NINGUNA, sesion.tiempos[0].penalizacion)
        assertEquals(65_420, sesion.tiempos[1].milisegundos)
        assertEquals("R U \"doble\" F", sesion.tiempos[1].scramble)
        assertEquals(0, sesion.tiempos[2].milisegundos)
        assertEquals(PenalizacionTiempo.DNF, sesion.tiempos[2].penalizacion)
        assertEquals(3_723_040, sesion.tiempos[3].milisegundos)
        assertEquals(PenalizacionTiempo.DNF, sesion.tiempos[3].penalizacion)

        // Nombre modificado sin prefijo Solves_ lanza error claro
        var falloNombre = false
        try {
            ImportadorTwistyTimer.interpretar(contenido, "mi_respaldo.txt")
        } catch (e: ImportacionException) {
            falloNombre = e.message?.contains("nombre original") == true
        }
        assertTrue(falloNombre)
    }

    @Test
    fun recientesMarcanCadaDnfYLosExtremosEmpatados() {
        val dnfA = t(10.0, PenalizacionTiempo.DNF)
        val dnfB = t(12.0, PenalizacionTiempo.DNF)
        val a = t(8.5)
        val b = t(8.5)
        val c = t(15.0)
        val d = t(15.0)
        assertEquals(setOf(a.id, b.id) to setOf(dnfA.id, dnfB.id),
            identificarMejorYPeorRecientes(listOf(c, a, dnfA, b, dnfB)))
        assertEquals(setOf(a.id, b.id) to setOf(c.id, d.id),
            identificarMejorYPeorRecientes(listOf(a, d, b, c)))
        assertEquals(setOf(a.id, b.id) to emptySet(), identificarMejorYPeorRecientes(listOf(a, b)))
        assertEquals(setOf(a.id) to emptySet(), identificarMejorYPeorRecientes(listOf(a)))
        assertEquals(emptySet<String>() to setOf(dnfA.id), identificarMejorYPeorRecientes(listOf(dnfA)))
    }

    @Test
    fun twistyTimerSoportaMasDosPrefijosYEvitaOverflow() {
        val contenido = """
            "14.34+";"R U";"2026-06-14T13:57:29.233-05:00"
            "1:02.50+";"U' R'";"2026-06-14T13:58:00Z"
        """.trimIndent()
        val res = ImportadorTwistyTimer.interpretar(
            contenido = contenido,
            nombreArchivo = "3A82632935DD1018F339-0ea59d9c-Solves_pyra_Normal_2026_11_21_12_28.txt",
        )
        val sesion = res.sesiones.single()
        assertEquals("Pyraminx", sesion.categoria)
        assertEquals("Normal", sesion.nombre)
        assertEquals(PenalizacionTiempo.MAS_DOS, sesion.tiempos[0].penalizacion)
        assertEquals(12_340, sesion.tiempos[0].milisegundos)
        assertEquals(PenalizacionTiempo.MAS_DOS, sesion.tiempos[1].penalizacion)
        assertEquals(60_500, sesion.tiempos[1].milisegundos)

        var falloOverflow = false
        try {
            ImportadorTwistyTimer.interpretar(
                contenido = "\"999999h 00:00.00\";\"R\";\"2026-06-14T13:57:29Z\"",
                nombreArchivo = "Solves_333_Normal_2026-11-21_12-28.txt",
            )
        } catch (_: ImportacionException) {
            falloOverflow = true
        }
        assertTrue(falloOverflow)
    }

    @Test
    fun lecturaConLimiteRechazaArchivosExcesivos() {
        val ok = org.example.project.platform.leerTextoConLimite("hola".byteInputStream(), maxBytes = 10)
        assertEquals("hola", ok)

        var fallo = false
        try {
            org.example.project.platform.leerTextoConLimite("12345678901".byteInputStream(), maxBytes = 10)
        } catch (_: IllegalArgumentException) {
            fallo = true
        }
        assertTrue(fallo)
    }

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    @Test
    fun rubikViewModelRespaldaArchivoCorruptoYPersisteEnSegundoPlano() = runTest {
        var respaldado = false
        val base = InMemoryStorage().apply {
            putString("savedSesiones", "{corrupto")
        }
        val storage = object : org.example.project.platform.KeyValueStorage by base {
            override fun backupCorruptLargeText(key: String) {
                respaldado = true
            }
        }
        val dispatcher = kotlinx.coroutines.test.StandardTestDispatcher(testScheduler)
        val vm = RubikViewModel(
            storage = storage,
            scrambleService = ScrambleService(backgroundScope) { "R U" },
            scope = backgroundScope,
            reloj = TestTimeSource(),
            dispatcherPersistencia = dispatcher,
        )
        assertTrue(respaldado)
        runCurrent()
        vm.iniciarCronometro()
        vm.detenerYRegistrarTiempo(9.85)
        runCurrent()
        assertEquals(1, vm.uiState.value.sesionActual.tiempos.size)
        val recargado = rubikDePrueba(storage)
        assertEquals(1, recargado.uiState.value.sesionActual.tiempos.size)
    }
}
