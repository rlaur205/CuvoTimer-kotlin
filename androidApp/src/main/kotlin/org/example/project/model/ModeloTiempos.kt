package org.example.project.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import org.example.project.domain.formatoTiempo
import org.example.project.platform.generateUuid

@Serializable
enum class PenalizacionTiempo(val titulo: String) {
    @SerialName("dnf")
    DNF("DNF"),

    @SerialName("masDos")
    MAS_DOS("+2"),

    @SerialName("ninguna")
    NINGUNA("Sin penalización"),
}

@Serializable
data class Tiempo(
    val id: String = generateUuid(),
    val tiempo: Double,
    val scramble: String,
    val fechaEpochMillis: Long,
    val categoria: String? = null,
    @SerialName("penalizacion")
    private val penalizacionGuardada: PenalizacionTiempo? = null,
) {
    val penalizacion: PenalizacionTiempo
        get() = penalizacionGuardada ?: PenalizacionTiempo.NINGUNA

    val segundosValidos: Double?
        get() = when (penalizacion) {
            PenalizacionTiempo.NINGUNA -> tiempo
            PenalizacionTiempo.MAS_DOS -> tiempo + 2.0
            PenalizacionTiempo.DNF -> null
        }

    val esDnfDeInspeccion: Boolean
        get() = tiempo == 0.0 && penalizacion == PenalizacionTiempo.DNF

    fun conPenalizacion(nueva: PenalizacionTiempo): Tiempo = copy(
        penalizacionGuardada = if (nueva == PenalizacionTiempo.NINGUNA) null else nueva,
    )

    fun texto(largo: Boolean, precision: PrecisionAjuste = PrecisionAjuste.CENTESIMAS): String {
        val completo = formatoTiempo(segundosValidos ?: tiempo)
        val valor = if (precision == PrecisionAjuste.MILESIMAS) completo else completo.dropLast(1)
        return when (penalizacion) {
            PenalizacionTiempo.NINGUNA -> valor
            PenalizacionTiempo.MAS_DOS -> valor + if (largo) "(+2)" else "+"
            PenalizacionTiempo.DNF -> if (largo) "$valor(DNF)" else "DNF"
        }
    }
}

@Serializable
data class Sesion(
    val id: String = generateUuid(),
    val tiempos: List<Tiempo> = emptyList(),
    val nombre: String,
    val categoria: String,
    val fechaCreacionEpochMillis: Long? = null,
)

enum class CriterioTiempos(val titulo: String) {
    FECHA("Fecha"),
    TIEMPO("Tiempo"),
}

enum class CriterioSesiones(val titulo: String) {
    FECHA("Fecha"),
    CATEGORIA("Categoría"),
    CANTIDAD("Cantidad"),
}

data class OrdenLista<C>(val criterio: C, val ascendente: Boolean) {
    fun seleccionar(nuevo: C): OrdenLista<C> =
        OrdenLista(nuevo, if (nuevo == criterio) !ascendente else true)
}

data class TimerState(
    val estaCorriendo: Boolean = false,
    val tiempoTranscurrido: Double = 0.0,
    val enInspeccion: Boolean = false,
    val penalizacionInspeccion: PenalizacionTiempo = PenalizacionTiempo.NINGUNA,
) {
    val enCurso: Boolean
        get() = estaCorriendo || enInspeccion
}

data class EventoOption(
    val id: String,
    val nombre: String,
    val badge: String,
)

data class PuzzleOption(
    val id: String,
    val display: String,
    val eventos: List<EventoOption>,
)

object PuzzleCatalog {
    val puzzles: List<PuzzleOption> = listOf(
        PuzzleOption("2x2", "2×2", listOf(EventoOption("2x2", "Normal", ""))),
        PuzzleOption(
            "3x3",
            "3×3",
            listOf(
                EventoOption("3x3", "Normal", ""),
                EventoOption("3x3 BLD", "A ciegas", "BLD"),
                EventoOption("3x3 OH", "Una mano", "OH"),
            ),
        ),
        PuzzleOption(
            "4x4",
            "4×4",
            listOf(
                EventoOption("4x4", "Normal", ""),
                EventoOption("4x4 BLD", "A ciegas", "BLD"),
            ),
        ),
        PuzzleOption(
            "5x5",
            "5×5",
            listOf(
                EventoOption("5x5", "Normal", ""),
                EventoOption("5x5 BLD", "A ciegas", "BLD"),
            ),
        ),
        PuzzleOption("6x6", "6×6", listOf(EventoOption("6x6", "Normal", ""))),
        PuzzleOption("7x7", "7×7", listOf(EventoOption("7x7", "Normal", ""))),
        PuzzleOption("Pyraminx", "Pyraminx", listOf(EventoOption("Pyraminx", "Normal", ""))),
        PuzzleOption("Megaminx", "Megaminx", listOf(EventoOption("Megaminx", "Normal", ""))),
        PuzzleOption("Skewb", "Skewb", listOf(EventoOption("Skewb", "Normal", ""))),
        PuzzleOption("Square 1", "Square-1", listOf(EventoOption("Square 1", "Normal", ""))),
        PuzzleOption("FTO", "FTO", listOf(EventoOption("FTO", "Normal", ""))),
    )

    fun esMezclaLarga(categoria: String): Boolean =
        categoria in setOf("6x6", "7x7", "Megaminx") || categoria.startsWith("5x5")

    fun sesionesIniciales(): List<Sesion> = listOf(
        Sesion(nombre = "Standard", categoria = "3x3"),
        Sesion(nombre = "Standard2", categoria = "2x2"),
        Sesion(nombre = "Standard4", categoria = "4x4"),
        Sesion(nombre = "Standard3", categoria = "5x5"),
        Sesion(nombre = "Standard6", categoria = "5x5"),
    )
}

private val grafema = Regex("\\X")
internal const val LIMITE_NOMBRE_SESION = 10

internal fun contarCaracteresNombreSesion(nombre: String): Int = grafema.findAll(nombre).count()

internal fun limitarNombreSesion(nombre: String): String {
    val excedente = grafema.findAll(nombre).drop(LIMITE_NOMBRE_SESION).firstOrNull() ?: return nombre
    return nombre.substring(0, excedente.range.first)
}
