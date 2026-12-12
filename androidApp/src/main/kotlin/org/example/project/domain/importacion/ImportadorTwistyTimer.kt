package org.example.project.domain.importacion

import org.example.project.R
import org.example.project.platform.textoApp
import org.example.project.model.PenalizacionTiempo

/**
 * Importador de exportaciones por sesión de Twisty Timer (.txt / .csv).
 * Extrae el puzzle y nombre de sesión desde el nombre del archivo original `Solves_<puzzle>_<sesion>_<fecha>.txt`.
 */
object ImportadorTwistyTimer {

    private val ERROR_NOMBRE_ARCHIVO: String
        get() = textoApp(R.string.base_2cf4d18428, "Conserva el nombre original del archivo Solves de Twisty Timer. Ahí vienen el puzzle y la sesión.")
    private val ERROR_FORMATO: String
        get() = textoApp(R.string.base_a9f4a07b50, "Elige una exportación de una sesión de Twisty Timer con tiempos.")

    private fun errorFila(numero: Int): ImportacionException =
        ImportacionException(textoApp(R.string.base_fmt_error_linea, "El tiempo de la línea %1\$s del archivo de Twisty Timer no es válido.", numero))

    // Archivos puede añadir « (1)» al descargar una segunda copia.
    private val PATRON_NOMBRE =
        Regex("""Solves_([^_]+)_(.*)_\d{4}-\d{2}-\d{2}_\d{2}-\d{2}(?: \(\d+\))?""")

    private val PATRON_LINEA =
        Regex("""^"([^"]*)";"((?:[^"]|"")*)";"([^"]*)"(?:;"(DNF)")?$""")

    private val PATRON_DURACION =
        Regex("""^(?:(\d{1,6})h )?(?:(\d{1,2}):)?(\d{1,2})\.(\d{2})$""")

    private val PATRON_ISO8601 =
        Regex("""^(\d{4})-(\d{2})-(\d{2})T(\d{2}):(\d{2}):(\d{2})(?:\.(\d{1,9}))?(Z|[+-]\d{2}:?\d{2})$""")

    fun interpretar(contenido: String, nombreArchivo: String): ImportacionTiempos {
        val texto = contenido.trimStart('\uFEFF')
        val lineas = texto.lineSequence()
            .map { it.trimEnd('\r') }
            .filter { it.isNotEmpty() }
            .toList()

        val primera = lineas.firstOrNull()
        if (primera == null || !primera.startsWith("\"")) {
            throw ImportacionException(ERROR_FORMATO)
        }

        val baseNombre = extraerNombreSinExtension(nombreArchivo)
        val matchNombre = PATRON_NOMBRE.matchEntire(baseNombre)
            ?: throw ImportacionException(ERROR_NOMBRE_ARCHIVO)

        val codigoPuzzle = matchNombre.groupValues[1]
        val nombreSesionRaw = matchNombre.groupValues[2]

        val categoria = categoriaPara(codigoPuzzle)
            ?: return ImportacionTiempos(
                sesiones = emptyList(),
                sesionesOmitidas = 1,
                tiemposOmitidos = lineas.size,
            )

        val tiempos = ArrayList<RegistroImportado>(lineas.size)
        for ((idx, linea) in lineas.withIndex()) {
            tiempos.add(parsearRegistro(linea, numero = idx + 1))
        }

        val nombreSesion = nombreSesionRaw.trim().ifEmpty { categoria }
        val sesion = SesionImportada.crear(
            fuente = FuenteImportacion.TWISTY_TIMER,
            indice = 1,
            nombre = nombreSesion,
            categoria = categoria,
            tiempos = tiempos,
        )
        return ImportacionTiempos(
            sesiones = listOf(sesion),
            sesionesOmitidas = 0,
            tiemposOmitidos = 0,
        )
    }

    private fun extraerNombreSinExtension(nombreArchivo: String): String {
        val sinRuta = nombreArchivo.substringAfterLast('/').substringAfterLast('\\')
        val punto = sinRuta.lastIndexOf('.')
        return if (punto > 0) sinRuta.substring(0, punto) else sinRuta
    }

    private fun parsearRegistro(linea: String, numero: Int): RegistroImportado {
        val campos = PATRON_LINEA.matchEntire(linea) ?: throw errorFila(numero)
        val tiempoTexto = campos.groupValues[1]
        val scrambleRaw = campos.groupValues[2]
        val fechaTexto = campos.groupValues[3]
        val dnfTexto = campos.groupValues[4]

        val fechaEpochMillis = parseIso8601ToEpochMillis(fechaTexto) ?: throw errorFila(numero)
        val esDnf = dnfTexto.isNotEmpty()
        val duracion = when {
            esDnf && (tiempoTexto == "--" || tiempoTexto == "DNF") -> 0
            else -> parsearMilisegundos(tiempoTexto) ?: throw errorFila(numero)
        }

        return RegistroImportado(
            milisegundos = duracion,
            fechaEpochMillis = fechaEpochMillis,
            scramble = scrambleRaw.replace("\"\"", "\""),
            penalizacion = if (esDnf) PenalizacionTiempo.DNF else PenalizacionTiempo.NINGUNA,
        )
    }

    private fun parsearMilisegundos(texto: String): Int? {
        val partes = PATRON_DURACION.matchEntire(texto) ?: return null
        val horas = partes.groupValues[1].takeIf { it.isNotEmpty() }?.toIntOrNull() ?: 0
        val minutos = partes.groupValues[2].takeIf { it.isNotEmpty() }?.toIntOrNull() ?: 0
        val segundos = partes.groupValues[3].toIntOrNull() ?: return null
        val centesimas = partes.groupValues[4].toIntOrNull() ?: return null
        if (minutos >= 60 || segundos >= 60) return null
        return ((horas * 60 + minutos) * 60 + segundos) * 1000 + centesimas * 10
    }

    private fun categoriaPara(tipo: String): String? = when (tipo) {
        "222" -> "2x2"
        "333" -> "3x3"
        "444" -> "4x4"
        "555" -> "5x5"
        "666" -> "6x6"
        "777" -> "7x7"
        "pyra" -> "Pyraminx"
        "mega" -> "Megaminx"
        "skewb" -> "Skewb"
        "sq1" -> "Square 1"
        "fto" -> "FTO"
        else -> null
    }

    /**
     * Parser ISO-8601 puro en Kotlin Multiplatform (compatible con Android API 24+ e iOS).
     * Soporta fracciones de segundo y zonas horarios (`Z`, `+HH:MM`, `-HH:MM`, `+HHMM`).
     */
    internal fun parseIso8601ToEpochMillis(texto: String): Long? {
        val m = PATRON_ISO8601.matchEntire(texto.trim()) ?: return null
        val year = m.groupValues[1].toIntOrNull() ?: return null
        val month = m.groupValues[2].toIntOrNull() ?: return null
        val day = m.groupValues[3].toIntOrNull() ?: return null
        val hour = m.groupValues[4].toIntOrNull() ?: return null
        val minute = m.groupValues[5].toIntOrNull() ?: return null
        val second = m.groupValues[6].toIntOrNull() ?: return null
        val fracRaw = m.groupValues[7]
        val tzRaw = m.groupValues[8]

        if (month !in 1..12) return null
        val maxDay = daysInMonth(year, month)
        if (day !in 1..maxDay) return null
        if (hour !in 0..23 || minute !in 0..59 || second !in 0..59) return null

        val millis = if (fracRaw.isEmpty()) {
            0L
        } else {
            val padded = (fracRaw + "000").substring(0, 3)
            padded.toLongOrNull() ?: return null
        }

        val offsetSeconds = if (tzRaw == "Z") {
            0L
        } else {
            val sign = if (tzRaw[0] == '-') -1L else 1L
            val clean = tzRaw.substring(1).replace(":", "")
            if (clean.length != 4) return null
            val tzH = clean.substring(0, 2).toIntOrNull() ?: return null
            val tzM = clean.substring(2, 4).toIntOrNull() ?: return null
            if (tzH > 23 || tzM > 59) return null
            sign * (tzH * 3600L + tzM * 60L)
        }

        val epochDays = daysFromCivil(year, month, day)
        val localEpochSec = epochDays * 86_400L + hour * 3600L + minute * 60L + second
        val utcEpochSec = localEpochSec - offsetSeconds
        return utcEpochSec * 1000L + millis
    }

    private fun isLeapYear(year: Int): Boolean =
        (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)

    private fun daysInMonth(year: Int, month: Int): Int = when (month) {
        1, 3, 5, 7, 8, 10, 12 -> 31
        4, 6, 9, 11 -> 30
        2 -> if (isLeapYear(year)) 29 else 28
        else -> 0
    }

    // Howard Hinnant's civil-from-days inverse algorithm (exact for all proleptic Gregorian dates)
    private fun daysFromCivil(year: Int, month: Int, day: Int): Long {
        val y = year.toLong() - if (month <= 2) 1L else 0L
        val era = if (y >= 0) y / 400 else (y - 399) / 400
        val yoe = y - era * 400
        val mp = month + if (month > 2) -3 else 9
        val doy = (153L * mp + 2L) / 5L + day - 1L
        val doe = yoe * 365L + yoe / 4L - yoe / 100L + doy
        return era * 146_097L + doe - 719_468L
    }
}
