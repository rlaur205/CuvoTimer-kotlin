package org.example.project.domain.exportacion

import org.example.project.R
import org.example.project.platform.textoApp
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import org.example.project.model.PenalizacionTiempo
import org.example.project.model.Sesion
import kotlin.math.roundToLong
import kotlin.time.Instant

enum class FormatoExportacion {
    CS_TIMER,
    CSV,
    TWISTY_TIMER,
}

class ExportacionException(message: String) : Exception(message)

/**
 * Exportación de historial en los mismos formatos que la referencia de Swift.
 * Toda la lógica es común (sin Foundation, sin acceso a plataforma).
 */
object ExportadorTiempos {

    private val ERROR_DATOS: String
        get() = textoApp(R.string.base_ffd48fd3a8, "El historial incluye datos que el formato elegido no admite.")
    private const val MAX_SEGUNDOS_CS_TIMER = 253_402_300_799L
    private const val MAX_MILIS_TWISTY = Int.MAX_VALUE.toLong()
    private const val MAX_MILIS_CS_TIMER = Int.MAX_VALUE.toLong() / 2 - 1
    private const val CABECERA_TWISTY =
        "Puzzle,Category,Time(millis),Date(millis),Scramble,Penalty,Comment"

    private val json = Json

    private val puzzlesCSTimer = mapOf(
        "2x2" to "222so",
        "3x3" to "333",
        "3x3 OH" to "333oh",
        "3x3 BLD" to "333ni",
        "4x4" to "444wca",
        "4x4 BLD" to "444bld",
        "5x5" to "555wca",
        "5x5 BLD" to "555bld",
        "6x6" to "666wca",
        "7x7" to "777wca",
        "Pyraminx" to "pyrso",
        "Megaminx" to "mgmp",
        "Skewb" to "skbso",
        "Square 1" to "sqrs",
        "FTO" to "ftoso",
    )

    private val puzzlesTwistyTimer = mapOf(
        "2x2" to "222",
        "3x3" to "333",
        "3x3 OH" to "333",
        "3x3 BLD" to "333",
        "4x4" to "444",
        "4x4 BLD" to "444",
        "5x5" to "555",
        "5x5 BLD" to "555",
        "6x6" to "666",
        "7x7" to "777",
        "Pyraminx" to "pyra",
        "Megaminx" to "mega",
        "Skewb" to "skewb",
        "Square 1" to "sq1",
    )

    fun generar(formato: FormatoExportacion, sesiones: List<Sesion>): String = when (formato) {
        FormatoExportacion.CS_TIMER -> jsonCSTimer(sesiones)
        FormatoExportacion.CSV -> csvGeneral(sesiones)
        FormatoExportacion.TWISTY_TIMER -> respaldoTwistyTimer(sesiones)
    }

    fun cantidadOmitidaTwistyTimer(sesiones: List<Sesion>): Int = sesiones.sumOf { sesion ->
        if (sesion.categoria !in puzzlesTwistyTimer) sesion.tiempos.size else 0
    }

    private fun jsonCSTimer(sesiones: List<Sesion>): String {
        val bloques = ArrayList<String>(sesiones.size + 1)
        val metadatos = LinkedHashMap<String, JsonElement>()

        sesiones.forEachIndexed { indice, sesion ->
            val numero = indice + 1
            val puzzle = puzzlesCSTimer[sesion.categoria] ?: throw errorDatos()

            metadatos[numero.toString()] = jsonObjectOrdenado(
                "name" to JsonPrimitive(sesion.nombre),
                "opt" to jsonObjectOrdenado("scrType" to JsonPrimitive(puzzle)),
                "rank" to JsonPrimitive(numero),
            )

            val intentos = JsonArray(sesion.tiempos.map { tiempo ->
                val duracion = enteroRedondeado(tiempo.tiempo * 1_000.0, MAX_MILIS_CS_TIMER)
                val fecha = enteroFechaSegundos(tiempo.fechaEpochMillis)
                val penalizacion = when (tiempo.penalizacion) {
                    PenalizacionTiempo.NINGUNA -> 0L
                    PenalizacionTiempo.MAS_DOS -> 2_000L
                    PenalizacionTiempo.DNF -> -1L
                }
                JsonArray(
                    listOf(
                        JsonArray(
                            listOf(
                                JsonPrimitive(penalizacion),
                                JsonPrimitive(duracion),
                            ),
                        ),
                        JsonPrimitive(tiempo.scramble),
                        JsonPrimitive(""),
                        JsonPrimitive(fecha),
                    ),
                )
            })

            bloques += "\"session$numero\":${json.encodeToString(JsonElement.serializer(), intentos)}"
        }

        val propiedades = jsonObjectOrdenado(
            "sessionN" to JsonPrimitive(sesiones.size),
            "session" to JsonPrimitive(1),
            "sessionData" to JsonPrimitive(
                json.encodeToString(JsonElement.serializer(), JsonObject(metadatos)),
            ),
        )
        bloques += "\"properties\":${json.encodeToString(JsonElement.serializer(), propiedades)}"

        return bloques.joinToString(separator = ",", prefix = "{", postfix = "}")
    }

    private fun csvGeneral(sesiones: List<Sesion>): String {
        val filas = ArrayList<String>()
        filas += "Session,Event,Raw time (s),Final time (s),Penalty,Date,Scramble"

        for (sesion in sesiones) {
            for (tiempo in sesion.tiempos) {
                val penalizacion = when (tiempo.penalizacion) {
                    PenalizacionTiempo.NINGUNA -> ""
                    PenalizacionTiempo.MAS_DOS -> "+2"
                    PenalizacionTiempo.DNF -> "DNF"
                }
                filas += filaCsv(
                    listOf(
                        sesion.nombre,
                        sesion.categoria,
                        tiempo.tiempo.toString(),
                        tiempo.segundosValidos?.toString().orEmpty(),
                        penalizacion,
                        Instant.fromEpochMilliseconds(tiempo.fechaEpochMillis).toString(),
                        tiempo.scramble,
                    ),
                    separador = ",",
                )
            }
        }

        return filas.joinToString("\r\n")
    }

    private fun respaldoTwistyTimer(sesiones: List<Sesion>): String {
        val filas = ArrayList<String>()
        filas += CABECERA_TWISTY
        val nombresPorPuzzle = HashMap<String, MutableSet<String>>()

        for (sesion in sesiones) {
            if (sesion.tiempos.isEmpty()) continue
            val puzzle = puzzlesTwistyTimer[sesion.categoria] ?: continue

            val variante = sesion.categoria.split(' ').lastOrNull { it.isNotEmpty() }.orEmpty()
            val nombreBase = if (variante == "OH" || variante == "BLD") {
                "${sesion.nombre} ($variante)"
            } else {
                sesion.nombre
            }

            // Twisty Timer identifica la sesión por puzzle + nombre; evita colisiones.
            val usados = nombresPorPuzzle.getOrPut(puzzle) { HashSet() }
            var nombre = nombreBase
            var copia = 2
            while (!usados.add(nombre)) {
                nombre = "$nombreBase ($copia)"
                copia++
            }

            for (tiempo in sesion.tiempos) {
                val penalizacion = when (tiempo.penalizacion) {
                    PenalizacionTiempo.NINGUNA -> 0
                    PenalizacionTiempo.MAS_DOS -> 1
                    PenalizacionTiempo.DNF -> 2
                }
                val segundos = tiempo.segundosValidos ?: tiempo.tiempo
                val duracion = enteroRedondeado(segundos * 1_000.0, MAX_MILIS_TWISTY)
                val fecha = tiempo.fechaEpochMillis
                if (fecha < 0L) throw errorDatos()

                val campos = listOf(
                    puzzle,
                    nombre,
                    duracion.toString(),
                    fecha.toString(),
                    tiempo.scramble,
                    penalizacion.toString(),
                    "",
                )
                val escapados = campos.map { it.replace("\\", "\\\\") }
                filas += filaCsv(escapados, separador = ";")
            }
        }

        return filas.joinToString("\n")
    }

    private fun filaCsv(campos: List<String>, separador: String): String =
        campos.joinToString(separador) { "\"" + it.replace("\"", "\"\"") + "\"" }

    private fun jsonObjectOrdenado(vararg pares: Pair<String, JsonElement>): JsonObject =
        JsonObject(pares.toMap())

    private fun enteroRedondeado(valor: Double, maximo: Long): Long {
        if (!valor.isFinite() || valor < 0.0) throw errorDatos()
        return valor.roundToLong().takeIf { it <= maximo } ?: throw errorDatos()
    }

    private fun enteroFechaSegundos(epochMillis: Long): Long {
        if (epochMillis < 0L) throw errorDatos()
        val segundos = epochMillis / 1_000L
        if (segundos < 0L || segundos > MAX_SEGUNDOS_CS_TIMER) throw errorDatos()
        return segundos
    }

    private fun errorDatos(): ExportacionException = ExportacionException(ERROR_DATOS)

}
