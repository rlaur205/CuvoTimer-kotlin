package org.example.project.model

import kotlinx.serialization.Serializable
import org.example.project.platform.currentEpochMillis
import org.example.project.platform.generateUuid
import kotlin.math.floor

private const val MAX_META = Long.MAX_VALUE / 8

enum class FormatoCompetencia(val titulo: String, val cantidadIntentos: Int) {
    AO5("Ao5", 5), MO3("Mo3", 3);

    fun promedio(marcas: List<Long?>): PromedioCompetencia {
        if (marcas.size != cantidadIntentos) return PromedioCompetencia.Pendiente
        val ordenadas = marcas.sortedWith(compareBy { it ?: Long.MAX_VALUE })
        val cuentan = if (this == AO5) ordenadas.subList(1, 4) else ordenadas
        if (cuentan.any { it == null }) return PromedioCompetencia.Dnf
        return PromedioCompetencia.Marca((cuentan.filterNotNull().sum() + 1) / 3)
    }
}

@Serializable
data class ConfiguracionCompetencia(val categoria: String, val metas: List<Long>) {
    val esValida: Boolean get() = categoria in categorias && metas.size in 1..4 && metas.all { it in 1..MAX_META }
    val formato: FormatoCompetencia get() = if (categoria in listOf("6x6", "7x7")) FormatoCompetencia.MO3 else FormatoCompetencia.AO5
    val nombresRondas: List<String> get() = nombresRondas(metas.size)
    companion object {
        val categorias: List<String> = PuzzleCatalog.puzzles.flatMap { it.eventos }.filter { it.badge != "BLD" }.map { it.id }
        fun nombresRondas(cantidad: Int): List<String> = when (cantidad) {
            1 -> listOf("Final")
            2 -> listOf("Semifinal", "Final")
            3 -> listOf("Primera ronda", "Semifinal", "Final")
            4 -> listOf("Primera ronda", "Segunda ronda", "Semifinal", "Final")
            else -> emptyList()
        }
    }
}

sealed class PromedioCompetencia {
    open val centesimas: Long? get() = null
    data object Pendiente : PromedioCompetencia()
    data object Dnf : PromedioCompetencia()
    data class Marca(override val centesimas: Long) : PromedioCompetencia()
    fun texto(): String = when (this) {
        Pendiente -> "—"
        Dnf -> "DNF"
        is Marca -> textoMarcaCompetencia(centesimas)
    }
}

private fun marcaCompetencia(tiempo: Tiempo): Long? {
    val valor = tiempo.segundosValidos ?: return null
    if (!valor.isFinite() || valor < 0 || valor * 100 >= MAX_META.toDouble()) return null
    // nextUp compensa la representación binaria igual que el modelo de iOS.
    val centesimas = valor * 100
    val siguiente = if (centesimas == 0.0) Double.MIN_VALUE else Double.fromBits(centesimas.toBits() + 1)
    return floor(siguiente).toLong()
}

@Serializable
data class RondaCompetencia(val indice: Int, val intentos: List<Tiempo> = emptyList(), val confirmada: Boolean = false) {
    fun promedio(formato: FormatoCompetencia): PromedioCompetencia = formato.promedio(intentos.map(::marcaCompetencia))
    fun descartes(formato: FormatoCompetencia): Set<String> {
        if (formato != FormatoCompetencia.AO5 || intentos.size != formato.cantidadIntentos) return emptySet()
        val ordenados = intentos.withIndex().sortedWith(compareBy({ marcaCompetencia(it.value) ?: Long.MAX_VALUE }, { it.index }))
        return setOf(ordenados.first().value.id, ordenados.last().value.id)
    }
}

enum class ResultadoCompetencia { CAMPEON, FINALISTA, ELIMINADO }
sealed class MetaUltimoIntento {
    data object Asegurada : MetaUltimoIntento()
    data object Inalcanzable : MetaUltimoIntento()
    data class Marca(val centesimas: Long) : MetaUltimoIntento()
}

@Serializable
data class CompetenciaSimulada(
    val configuracion: ConfiguracionCompetencia,
    val id: String = generateUuid(),
    val fechaEpochMillis: Long = currentEpochMillis(),
    val rondas: List<RondaCompetencia> = listOf(RondaCompetencia(0)),
    val scramblePendiente: String? = null,
) {
    val rondaActual: RondaCompetencia? get() = rondas.lastOrNull()?.takeUnless { it.confirmada }
    val listaParaConfirmar: Boolean get() = rondaActual?.intentos?.size == configuracion.formato.cantidadIntentos
    val resultado: ResultadoCompetencia? get() {
        val ultima = rondas.lastOrNull()?.takeIf { it.confirmada } ?: return null
        if (ultima.indice == configuracion.metas.lastIndex) return if (clasifica(ultima)) ResultadoCompetencia.CAMPEON else ResultadoCompetencia.FINALISTA
        return if (clasifica(ultima)) null else ResultadoCompetencia.ELIMINADO
    }
    fun clasifica(ronda: RondaCompetencia): Boolean = ronda.promedio(configuracion.formato).centesimas?.let { promedio -> configuracion.metas.getOrNull(ronda.indice)?.let { promedio < it } } ?: false
    private val tiempos: List<Tiempo> get() = rondas.flatMap { it.intentos }
    val mejorTiempo: Tiempo? get() = tiempos.filter { it.segundosValidos != null }.minByOrNull { it.segundosValidos!! }
    val peorTiempo: Tiempo? get() = tiempos.filter { it.segundosValidos != null }.maxByOrNull { it.segundosValidos!! }
    val mejorPromedio: Long? get() = rondas.mapNotNull { it.promedio(configuracion.formato).centesimas }.minOrNull()
    val cantidadDNF: Int get() = tiempos.count { it.penalizacion == PenalizacionTiempo.DNF }
    val metaUltimoIntento: MetaUltimoIntento? get() {
        val ronda = rondaActual ?: return null
        val formato = configuracion.formato
        if (ronda.intentos.size != formato.cantidadIntentos - 1) return null
        val corte = configuracion.metas.getOrNull(ronda.indice)?.takeIf { it in 1..MAX_META } ?: return null
        val marcas = ronda.intentos.map(::marcaCompetencia)
        fun alcanza(siguiente: Long?): Boolean = formato.promedio(marcas + siguiente).centesimas?.let { it < corte } ?: false
        if (alcanza(null)) return MetaUltimoIntento.Asegurada
        if (!alcanza(1)) return MetaUltimoIntento.Inalcanzable
        var inferior = 1L
        var superior = corte * 3
        while (inferior < superior) {
            val medio = inferior + (superior - inferior + 1) / 2
            if (alcanza(medio)) inferior = medio else superior = medio - 1
        }
        return MetaUltimoIntento.Marca(inferior)
    }
    val esValida: Boolean get() {
        if (!configuracion.esValida || rondas.size !in 1..configuracion.metas.size) return false
        for ((indice, ronda) in rondas.withIndex()) {
            if (ronda.indice != indice || ronda.intentos.size > configuracion.formato.cantidadIntentos ||
                (ronda.confirmada && ronda.intentos.size != configuracion.formato.cantidadIntentos) ||
                (indice != rondas.lastIndex && (!ronda.confirmada || !clasifica(ronda)))) return false
        }
        if (scramblePendiente != null && (scramblePendiente.isEmpty() || rondaActual == null || listaParaConfirmar)) return false
        return rondaActual != null || resultado != null
    }
}

fun parsearMetaCompetencia(texto: String): Long? {
    val reloj = texto.trim().replace(',', '.').split(':')
    if (reloj.size !in 1..2) return null
    fun entero(s: String): Long? = if (s.isNotEmpty() && s.all { it in '0'..'9' }) s.toLongOrNull() else null
    val partes = reloj.last().split('.')
    if (partes.size !in 1..2) return null
    val segundos = entero(partes[0]) ?: return null
    val minutos = if (reloj.size == 2) entero(reloj[0]) ?: return null else 0L
    if (reloj.size == 2 && segundos >= 60) return null
    val fraccion = if (partes.size == 2) {
        if (partes[1].length !in 1..2) return null
        (entero(partes[1]) ?: return null) * if (partes[1].length == 1) 10 else 1
    } else 0L
    if (minutos > MAX_META / 6000 || segundos > MAX_META / 100) return null
    val totalSegundos = minutos * 60 + segundos
    if (totalSegundos > (MAX_META - fraccion) / 100) return null
    return (totalSegundos * 100 + fraccion).takeIf { it > 0 }
}

fun textoMarcaCompetencia(centesimas: Long): String {
    val segundos = centesimas / 100
    val fraccion = (centesimas % 100).toString().padStart(2, '0')
    return if (segundos < 60) "$segundos.$fraccion" else "${segundos / 60}:${(segundos % 60).toString().padStart(2, '0')}.$fraccion"
}
fun textoIntentoCompetencia(tiempo: Tiempo): String {
    val marca = marcaCompetencia(tiempo) ?: return "DNF"
    return textoMarcaCompetencia(marca) + if (tiempo.penalizacion == PenalizacionTiempo.MAS_DOS) " (+2)" else ""
}
