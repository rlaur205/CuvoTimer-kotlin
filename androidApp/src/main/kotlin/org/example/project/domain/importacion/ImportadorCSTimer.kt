package org.example.project.domain.importacion

import org.example.project.R
import org.example.project.platform.textoApp
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.longOrNull
import org.example.project.model.PenalizacionTiempo

/**
 * Importador de respaldos completos de csTimer (.txt / .json).
 * Soporta múltiples sesiones, orden por rank, mapeo de scrType y penalizaciones (+2 / DNF).
 */
object ImportadorCSTimer {

    private val ERROR_FORMATO: String
        get() = textoApp(R.string.base_aa8778d299, "El archivo no tiene el formato de un respaldo de csTimer.")

    private fun errorSesion(numero: Int): ImportacionException =
        ImportacionException(textoApp(R.string.base_fmt_error_sesion, "Hay datos de tiempo no válidos en la sesión %1\$s de csTimer.", numero))

    private data class MetadatosSesion(
        val nombre: String?,
        val rank: Int?,
        val scrType: String?,
        val tipoDirecto: String?,
        val scr: String?,
    )

    private data class FuenteSesion(
        val clave: String,
        val numero: Int,
        val orden: Int,
    )

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    fun interpretar(contenido: String): ImportacionTiempos {
        val limpio = contenido.trimStart('\uFEFF').trim()
        val raiz = try {
            json.parseToJsonElement(limpio) as? JsonObject
        } catch (_: Exception) {
            null
        } ?: throw ImportacionException(ERROR_FORMATO)

        val propiedades = raiz["properties"] as? JsonObject
            ?: throw ImportacionException(ERROR_FORMATO)

        val metadatos = parsearMetadatos(propiedades)

        val fuentes = raiz.keys.mapNotNull { clave ->
            if (!clave.startsWith("session")) return@mapNotNull null
            val numero = clave.removePrefix("session").toIntOrNull() ?: return@mapNotNull null
            if (numero <= 0) return@mapNotNull null
            val orden = metadatos[numero.toString()]?.rank ?: numero
            FuenteSesion(clave = clave, numero = numero, orden = orden)
        }.sortedWith(compareBy<FuenteSesion> { it.orden }.thenBy { it.numero }.thenBy { it.clave })

        if (fuentes.isEmpty()) throw ImportacionException(ERROR_FORMATO)

        val sesiones = mutableListOf<SesionImportada>()
        var sesionesOmitidas = 0
        var tiemposOmitidos = 0

        for (fuente in fuentes) {
            val filas = raiz[fuente.clave] as? JsonArray ?: throw errorSesion(fuente.numero)
            val metadato = metadatos[fuente.numero.toString()]
            val tipoScramble = metadato?.scrType ?: metadato?.tipoDirecto ?: metadato?.scr ?: "333"
            val categoria = categoriaPara(tipoScramble)
            if (categoria == null) {
                sesionesOmitidas += 1
                tiemposOmitidos += filas.size
                continue
            }

            val nombre = metadato?.nombre?.takeIf { it.isNotBlank() } ?: fuente.numero.toString()
            val tiempos = ArrayList<RegistroImportado>(filas.size)
            for (elem in filas) {
                val fila = elem as? JsonArray ?: throw errorSesion(fuente.numero)
                tiempos.add(parsearRegistro(fila, fuente.numero))
            }

            if (metadato?.tipoDirecto != null) tiempos.sortBy { it.fechaEpochMillis }

            sesiones.add(
                SesionImportada.crear(
                    fuente = FuenteImportacion.CS_TIMER,
                    indice = fuente.numero,
                    nombre = nombre,
                    categoria = categoria,
                    tiempos = tiempos,
                ),
            )
        }

        return ImportacionTiempos(
            sesiones = sesiones,
            sesionesOmitidas = sesionesOmitidas,
            tiemposOmitidos = tiemposOmitidos,
        )
    }

    private fun parsearMetadatos(propiedades: JsonObject): Map<String, MetadatosSesion> {
        val raw = propiedades["sessionData"] ?: return emptyMap()
        if (raw is JsonNull) return emptyMap()
        val texto = (raw as? JsonPrimitive)?.takeIf { it.isString }?.content
            ?: throw ImportacionException(ERROR_FORMATO)

        val obj = try {
            json.parseToJsonElement(texto) as? JsonObject
        } catch (_: Exception) {
            null
        } ?: throw ImportacionException(ERROR_FORMATO)

        val resultado = HashMap<String, MetadatosSesion>(obj.size)
        for ((clave, valor) in obj) {
            val entry = valor as? JsonObject ?: throw ImportacionException(ERROR_FORMATO)
            val nombreElem = entry["name"]
            val nombre = when (nombreElem) {
                is JsonPrimitive -> if (nombreElem is JsonNull) null else nombreElem.content
                else -> null
            }
            val rank = (entry["rank"] as? JsonPrimitive)?.intOrNull
            val opt = entry["opt"] as? JsonObject
            val scrType = (opt?.get("scrType") as? JsonPrimitive)?.takeIf { it.isString }?.content
            val scr = (entry["scr"] as? JsonPrimitive)?.takeIf { it.isString }?.content
            val tipoDirecto = (entry["scrType"] as? JsonPrimitive)?.takeIf { it.isString }?.content
            resultado[clave] = MetadatosSesion(nombre, rank, scrType, tipoDirecto, scr)
        }
        return resultado
    }

    private fun parsearRegistro(fila: JsonArray, sesion: Int): RegistroImportado {
        if (fila.size < 4) throw errorSesion(sesion)
        val valores = fila[0] as? JsonArray ?: throw errorSesion(sesion)
        if (valores.size < 2) throw errorSesion(sesion)

        val codigoPenalizacion = (valores[0] as? JsonPrimitive)?.intOrNull ?: throw errorSesion(sesion)
        val milisegundos = (valores[1] as? JsonPrimitive)?.intOrNull ?: throw errorSesion(sesion)
        if (milisegundos < 0 || milisegundos >= Int.MAX_VALUE / 2) throw errorSesion(sesion)

        val scramblePrim = fila[1] as? JsonPrimitive ?: throw errorSesion(sesion)
        if (!scramblePrim.isString) throw errorSesion(sesion)
        val scramble = scramblePrim.content

        val segundosUnix = (fila[3] as? JsonPrimitive)?.longOrNull ?: throw errorSesion(sesion)
        if (segundosUnix < 0L || segundosUnix > 253_402_300_799L) throw errorSesion(sesion)

        val penalizacion = when (codigoPenalizacion) {
            0 -> PenalizacionTiempo.NINGUNA
            2000 -> PenalizacionTiempo.MAS_DOS
            -1 -> PenalizacionTiempo.DNF
            else -> throw errorSesion(sesion)
        }

        return RegistroImportado(
            milisegundos = milisegundos,
            fechaEpochMillis = segundosUnix * 1000L,
            scramble = scramble,
            penalizacion = penalizacion,
        )
    }

    private fun categoriaPara(tipo: String): String? = when (tipo) {
        "222so", "222o" -> "2x2"
        "333" -> "3x3"
        "333oh" -> "3x3 OH"
        "333ni", "333bld" -> "3x3 BLD"
        "444wca", "444", "444m" -> "4x4"
        "444bld" -> "4x4 BLD"
        "555wca", "555" -> "5x5"
        "555bld" -> "5x5 BLD"
        "666wca", "666" -> "6x6"
        "777wca", "777" -> "7x7"
        "pyrso", "pyro" -> "Pyraminx"
        "mgmp", "mgmc" -> "Megaminx"
        "skbso", "skbo" -> "Skewb"
        "sqrs", "sq1h", "sq1t" -> "Square 1"
        "ftoso", "fto" -> "FTO"
        else -> null
    }
}
