package org.example.project

import kotlinx.serialization.json.Json
import org.example.project.domain.exportacion.ExportadorTiempos
import org.example.project.domain.exportacion.FormatoExportacion
import org.example.project.domain.importacion.FuenteImportacion
import org.example.project.domain.sesionesOrdenadas
import org.example.project.domain.tiemposOrdenados
import org.example.project.model.AjustesConfig
import org.example.project.model.CriterioSesiones
import org.example.project.model.CriterioTiempos
import org.example.project.model.OrdenLista
import org.example.project.model.PenalizacionTiempo
import org.example.project.model.Sesion
import org.example.project.model.Tiempo
import org.example.project.platform.InMemoryStorage
import org.example.project.theme.TemaApp
import org.example.project.viewmodel.RubikViewModel
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ParidadAndroidTest {

    @Test
    fun vistaDeTiemposSeConservaAlRecrearYRestablecerAjustes() {
        val storage = InMemoryStorage()
        val vm = rubikDePrueba(storage)
        assertFalse(vm.uiState.value.ajustes.mostrarTiemposEnCuadricula)

        vm.setMostrarTiemposEnCuadricula(true)
        val restaurado = rubikDePrueba(storage)
        assertTrue(restaurado.uiState.value.ajustes.mostrarTiemposEnCuadricula)
        restaurado.restablecerAjustes()
        assertTrue(restaurado.uiState.value.ajustes.mostrarTiemposEnCuadricula)
        assertTrue(rubikDePrueba(storage).uiState.value.ajustes.mostrarTiemposEnCuadricula)

        restaurado.setMostrarTiemposEnCuadricula(false)
        assertFalse(rubikDePrueba(storage).uiState.value.ajustes.mostrarTiemposEnCuadricula)
    }
    @Test
    fun cubeTimeConservaEventoPenalizacionesCronologiaYDeduplicacion() {
        val archivo = """
            {"properties":{"sessionData":"{\"1\":{\"name\":\"Cubo\",\"scrType\":\"444wca\"},\"2\":{\"name\":\"Ciegas\",\"scrType\":\"333bld\"}}"},"session1":[[[2000,31020],"R U","",20],[[-1,26000],"U R","",10]],"session2":[]}
        """.trimIndent()
        val cubeTime = FuenteImportacion.CUBE_TIMER.interpretar(archivo, "CubeTime.json")
        val csTimer = FuenteImportacion.CS_TIMER.interpretar(archivo, "CubeTime.json")
        assertEquals(csTimer, cubeTime)
        assertEquals(listOf("4x4", "3x3 BLD"), cubeTime.sesiones.map { it.categoria })
        val intentos = cubeTime.sesiones.first().tiempos
        assertEquals(listOf(10_000L, 20_000L), intentos.map { it.fechaEpochMillis })
        assertEquals(listOf(PenalizacionTiempo.DNF, PenalizacionTiempo.MAS_DOS), intentos.map { it.penalizacion })
    }

    @Test
    fun exportadoresConservanLaInformacionDeLosIntentos() {
        val masDos = Tiempo(tiempo = 12.345, scramble = "R U \"F\"", fechaEpochMillis = 1_700_000_000_125L)
            .conPenalizacion(PenalizacionTiempo.MAS_DOS)
        val dnf = Tiempo(tiempo = 30.0, scramble = "L", fechaEpochMillis = 1_700_000_001_000L)
            .conPenalizacion(PenalizacionTiempo.DNF)
        val sesiones = listOf(
            Sesion(nombre = "A; B", categoria = "3x3 OH", tiempos = listOf(masDos, dnf)),
            Sesion(nombre = "A; B", categoria = "3x3 OH", tiempos = listOf(masDos)),
            Sesion(nombre = "Octaedro", categoria = "FTO", tiempos = listOf(dnf)),
        )
        val json = ExportadorTiempos.generar(FormatoExportacion.CS_TIMER, sesiones)
        assertTrue(json.startsWith("{\"session1\":"))
        val importados = FuenteImportacion.CS_TIMER.interpretar(json, "CuvoTimer.txt").sesiones
        assertEquals(sesiones.map { it.categoria }, importados.map { it.categoria })
        assertEquals(listOf(12_345, 30_000), importados.first().tiempos.map { it.milisegundos })
        assertEquals(listOf(PenalizacionTiempo.MAS_DOS, PenalizacionTiempo.DNF), importados.first().tiempos.map { it.penalizacion })

        val csv = ExportadorTiempos.generar(FormatoExportacion.CSV, sesiones)
        assertContains(csv, "\"12.345\",\"14.345\",\"+2\",\"2023-11-14T22:13:20.125Z\",\"R U \"\"F\"\"\"")
        val twisty = ExportadorTiempos.generar(FormatoExportacion.TWISTY_TIMER, sesiones)
        assertContains(twisty, "\"333\";\"A; B (OH)\";\"14345\";\"1700000000125\"")
        assertContains(twisty, "\"333\";\"A; B (OH) (2)\"")
        assertContains(twisty, "\"30000\";\"1700000001000\";\"L\";\"2\"")
        assertEquals(1, ExportadorTiempos.cantidadOmitidaTwistyTimer(sesiones))

        val reimportado = org.example.project.domain.importacion.ImportadorTwistyTimer.interpretar(twisty, "CuvoTimer.txt")
        assertEquals(2, reimportado.sesiones.size)
        assertEquals(listOf("3x3 OH", "3x3 OH"), reimportado.sesiones.map { it.categoria })
        assertEquals(listOf("A; B", "A; B (2)"), reimportado.sesiones.map { it.nombre })
        val tiemposReimportados = reimportado.sesiones.first().tiempos
        assertEquals(listOf(12_345, 30_000), tiemposReimportados.map { it.milisegundos })
        assertEquals(listOf(PenalizacionTiempo.MAS_DOS, PenalizacionTiempo.DNF), tiemposReimportados.map { it.penalizacion })
        assertEquals("R U \"F\"", tiemposReimportados.first().scramble)
    }

    @Test
    fun ordenReversibleYCompatibilidadConSesionesSinFecha() {
        val antigua = Json.decodeFromString<Sesion>("""{"id":"anterior","nombre":"Anterior","categoria":"Skewb"}""")
        val rapido = Tiempo(tiempo = 10.0, scramble = "", fechaEpochMillis = 20)
        val lento = Tiempo(tiempo = 12.0, scramble = "", fechaEpochMillis = 10)
        val nueva = Sesion(nombre = "Nueva", categoria = "3x3", fechaCreacionEpochMillis = 500, tiempos = listOf(rapido, lento))
        val sesiones = listOf(antigua, nueva)
        val fecha = OrdenLista(CriterioSesiones.FECHA, true)
        assertEquals(sesiones, sesionesOrdenadas(sesiones, fecha))
        assertEquals(sesiones.reversed(), sesionesOrdenadas(sesiones, fecha.seleccionar(CriterioSesiones.FECHA)))
        assertEquals(sesiones.reversed(), sesionesOrdenadas(sesiones, fecha.seleccionar(CriterioSesiones.CATEGORIA)))
        assertEquals(sesiones, sesionesOrdenadas(sesiones, fecha.seleccionar(CriterioSesiones.CANTIDAD)))

        val fechaTiempos = OrdenLista(CriterioTiempos.FECHA, false)
        assertEquals(listOf(rapido, lento), tiemposOrdenados(nueva.tiempos, fechaTiempos))
        assertEquals(listOf(lento, rapido), tiemposOrdenados(nueva.tiempos, fechaTiempos.seleccionar(CriterioTiempos.FECHA)))
        val duracion = fechaTiempos.seleccionar(CriterioTiempos.TIEMPO)
        assertEquals(listOf(rapido, lento), tiemposOrdenados(nueva.tiempos, duracion))
        assertEquals(listOf(lento, rapido), tiemposOrdenados(nueva.tiempos, duracion.seleccionar(CriterioTiempos.TIEMPO)))
    }

    @Test
    fun preferenciasYNuevasPaletas() {
        val storage = InMemoryStorage()
        val vm = rubikDePrueba(storage = storage)
        assertFalse(vm.uiState.value.ajustes.mostrarScramble)
        assertFalse(vm.uiState.value.ajustes.avisosInspeccion)
        vm.setMostrarScramble(true)
        vm.setAvisosInspeccion(true)
        val recargado = rubikDePrueba(storage = storage)
        assertTrue(recargado.uiState.value.ajustes.mostrarScramble)
        assertTrue(recargado.uiState.value.ajustes.avisosInspeccion)
        recargado.restablecerAjustes()
        assertFalse(storage.getBoolean(AjustesConfig.KEY_MOSTRAR_SCRAMBLE, true))
        assertFalse(storage.getBoolean(AjustesConfig.KEY_AVISOS_INSPECCION, true))
        assertEquals(27, TemaApp.entries.size)
        assertTrue(TemaApp.entries.take(11).none { it.esOscuro })
        assertTrue(TemaApp.entries.drop(11).all { it.esOscuro })
        assertEquals("Carbón", TemaApp.fromId("grafito").nombre)
    }
}
