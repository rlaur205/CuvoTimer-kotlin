package org.example.project.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

enum class BloqueTema(val index: Int) {
    RESUMEN(0),
    PROMEDIOS(1),
    RECORDS(2),
    PROGRESO(3),
}

@Immutable
data class EstiloBloqueTema(
    val superficie: Color,
    val acento: Color,
) {
    val borde: Color get() = acento.copy(alpha = 0.35f)
}

/**
 * 16 temas curados adaptados al lenguaje Neo-Brutalista / Retro Editorial:
 * - Claro: papel crema cálido (#EDEAE0) + tarjetas marfil (#FAF7EE) + tinta negra (#161616) + acento coral (#DC5449)
 * - Oscuro: negro mate (#0C0C0C) + carbón (#151515) + bordes ceniza nítidos (#B8B5AA) + acento cielo (#5EB8E5)
 * - 14 paletas temáticas adicionales conservando bordes sólidos y sombras duras de alto contraste.
 */
enum class TemaApp(
    val id: String,
    val nombre: String,
    val fondo: Color,
    val superficie: Color,
    val linea: Color,
    val acento: Color,
    val texto: Color,
    val esOscuro: Boolean,
    private val paletaBloques: List<Pair<Long, Long>>,
) {
    CLARO(
        id = "claro", nombre = "Claro",
        fondo = Color(0xFFEDEAE0), superficie = Color(0xFFFAF7EE), linea = Color(0xFF161616),
        acento = Color(0xFFDC5449), texto = Color(0xFF141414), esOscuro = false,
        paletaBloques = listOf(0xFFFAF7EE to 0xFF0E7C4D, 0xFFFAF7EE to 0xFFDC5449, 0xFFFAF7EE to 0xFFD4A216, 0xFFFAF7EE to 0xFF0E7C4D),
    ),
    OSCURO(
        id = "oscuro", nombre = "Oscuro",
        fondo = Color(0xFF0C0C0C), superficie = Color(0xFF151515), linea = Color(0xFFB5B2A8),
        acento = Color(0xFF5EB8E5), texto = Color(0xFFF3F0E6), esOscuro = true,
        paletaBloques = listOf(0xFF151515 to 0xFF5EB8E5, 0xFF151515 to 0xFF34D399, 0xFF151515 to 0xFFFACC15, 0xFF151515 to 0xFF34D399),
    ),
    AZUL_NOCHE(
        id = "azulNoche", nombre = "Noche",
        fondo = Color(0xFF070B16), superficie = Color(0xFF10172B), linea = Color(0xFF7FA6E0),
        acento = Color(0xFF5AA9FF), texto = Color(0xFFEDF2FF), esOscuro = true,
        paletaBloques = listOf(0xFF10172B to 0xFF5AA9FF, 0xFF10172B to 0xFF4ADE80, 0xFF10172B to 0xFFC084FC, 0xFF10172B to 0xFF60A5FA),
    ),
    BOSQUE(
        id = "bosque", nombre = "Bosque",
        fondo = Color(0xFF0D1A13), superficie = Color(0xFF15291E), linea = Color(0xFF69B589),
        acento = Color(0xFF5FD38D), texto = Color(0xFFEAF7EE), esOscuro = true,
        paletaBloques = listOf(0xFF15291E to 0xFF5FD38D, 0xFF15291E to 0xFFBEF264, 0xFF15291E to 0xFFFDE047, 0xFF15291E to 0xFF5EEAD4),
    ),
    ATARDECER(
        id = "atardecer", nombre = "Atardecer",
        fondo = Color(0xFF2B1D0E), superficie = Color(0xFF3B2814), linea = Color(0xFFD9A65B),
        acento = Color(0xFFF5C66C), texto = Color(0xFFFFF4DE), esOscuro = true,
        paletaBloques = listOf(0xFF3B2814 to 0xFFF5C66C, 0xFF3B2814 to 0xFFFB923C, 0xFF3B2814 to 0xFFFDE047, 0xFF3B2814 to 0xFF86EFAC),
    ),
    COSMICO(
        id = "cosmico", nombre = "Cósmico",
        fondo = Color(0xFF0F091F), superficie = Color(0xFF1B1136), linea = Color(0xFFA77DF0),
        acento = Color(0xFFC77DFF), texto = Color(0xFFF4EEFF), esOscuro = true,
        paletaBloques = listOf(0xFF1B1136 to 0xFFC77DFF, 0xFF1B1136 to 0xFF60A5FA, 0xFF1B1136 to 0xFFF472B6, 0xFF1B1136 to 0xFF2DD4BF),
    ),
    OCEANO(
        id = "oceano", nombre = "Océano",
        fondo = Color(0xFF071A24), superficie = Color(0xFF0E2B3A), linea = Color(0xFF5AB8CC),
        acento = Color(0xFF2DD4BF), texto = Color(0xFFE6FAFC), esOscuro = true,
        paletaBloques = listOf(0xFF0E2B3A to 0xFF2DD4BF, 0xFF0E2B3A to 0xFF38BDF8, 0xFF0E2B3A to 0xFFFACC15, 0xFF0E2B3A to 0xFF34D399),
    ),
    ARENA(
        id = "arena", nombre = "Arena",
        fondo = Color(0xFFF1E7D5), superficie = Color(0xFFFFFBF0), linea = Color(0xFF261C12),
        acento = Color(0xFFC86428), texto = Color(0xFF211810), esOscuro = false,
        paletaBloques = listOf(0xFFFFFBF0 to 0xFFC86428, 0xFFFFFBF0 to 0xFF15803D, 0xFFFFFBF0 to 0xFFB45309, 0xFFFFFBF0 to 0xFF0F766E),
    ),
    GLACIAR(
        id = "glaciar", nombre = "Glaciar",
        fondo = Color(0xFFD6EBF7), superficie = Color(0xFFF4FAFF), linea = Color(0xFF132A3C),
        acento = Color(0xFF1D6FA5), texto = Color(0xFF102536), esOscuro = false,
        paletaBloques = listOf(0xFFF4FAFF to 0xFF1D6FA5, 0xFFF4FAFF to 0xFF0F766E, 0xFFF4FAFF to 0xFF4F46E5, 0xFFF4FAFF to 0xFF0369A1),
    ),
    LAVANDA(
        id = "lavanda", nombre = "Lavanda",
        fondo = Color(0xFFE8DDF4), superficie = Color(0xFFFAF5FF), linea = Color(0xFF281936),
        acento = Color(0xFF7B3FA0), texto = Color(0xFF241630), esOscuro = false,
        paletaBloques = listOf(0xFFFAF5FF to 0xFF7B3FA0, 0xFFFAF5FF to 0xFFBE185D, 0xFFFAF5FF to 0xFF4338CA, 0xFFFAF5FF to 0xFF0F766E),
    ),
    AURORA(
        id = "aurora", nombre = "Aurora",
        fondo = Color(0xFF18152C), superficie = Color(0xFF252040), linea = Color(0xFF9385C7),
        acento = Color(0xFF9DE2C0), texto = Color(0xFFF4F0FC), esOscuro = true,
        paletaBloques = listOf(0xFF252040 to 0xFF9DE2C0, 0xFF252040 to 0xFFC4B5FD, 0xFF252040 to 0xFFF9A8D4, 0xFF252040 to 0xFF93C5FD),
    ),
    ECLIPSE(
        id = "eclipse", nombre = "Eclipse",
        fondo = Color(0xFF1C1314), superficie = Color(0xFF2B1E1F), linea = Color(0xFFC49282),
        acento = Color(0xFFEAAE83), texto = Color(0xFFFDF0E8), esOscuro = true,
        paletaBloques = listOf(0xFF2B1E1F to 0xFFEAAE83, 0xFF2B1E1F to 0xFFF472B6, 0xFF2B1E1F to 0xFFFDE047, 0xFF2B1E1F to 0xFF67E8F9),
    ),
    SAKURA(
        id = "sakura", nombre = "Sakura",
        fondo = Color(0xFFF9E6EC), superficie = Color(0xFFFFF8FA), linea = Color(0xFF2B121B),
        acento = Color(0xFFD63B72), texto = Color(0xFF291019), esOscuro = false,
        paletaBloques = listOf(0xFFFFF8FA to 0xFFD63B72, 0xFFFFF8FA to 0xFF0E7C4D, 0xFFFFF8FA to 0xFF9333EA, 0xFFFFF8FA to 0xFFD63B72),
    ),
    MENTA(
        id = "menta", nombre = "Menta",
        fondo = Color(0xFFE2F2EA), superficie = Color(0xFFF7FCF9), linea = Color(0xFF10261D),
        acento = Color(0xFF0E8A5F), texto = Color(0xFF0F241B), esOscuro = false,
        paletaBloques = listOf(0xFFF7FCF9 to 0xFF0E8A5F, 0xFFF7FCF9 to 0xFF0369A1, 0xFFF7FCF9 to 0xFFB45309, 0xFFF7FCF9 to 0xFF0E8A5F),
    ),
    GRAFITO(
        id = "grafito", nombre = "Grafito",
        fondo = Color(0xFF2B2B2F), superficie = Color(0xFF39393F), linea = Color(0xFFC4C4CC),
        acento = Color(0xFFFFB020), texto = Color(0xFFF5F5F7), esOscuro = true,
        paletaBloques = listOf(0xFF39393F to 0xFFFFB020, 0xFF39393F to 0xFF60A5FA, 0xFF39393F to 0xFFC084FC, 0xFF39393F to 0xFF4ADE80),
    ),
    VOLCAN(
        id = "volcan", nombre = "Volcán",
        fondo = Color(0xFF170909), superficie = Color(0xFF291111), linea = Color(0xFFD47462),
        acento = Color(0xFFFF5A36), texto = Color(0xFFFFECE8), esOscuro = true,
        paletaBloques = listOf(0xFF291111 to 0xFFFF5A36, 0xFF291111 to 0xFFFACC15, 0xFF291111 to 0xFFF472B6, 0xFF291111 to 0xFFFB923C),
    );

    val textoSecundario: Color get() = texto.copy(alpha = 0.62f)
    val textoTerciario: Color get() = texto.copy(alpha = 0.44f)

    /** Borde brutalista nítido (tinta negra en claro, borde ceniza/tinte brillante en oscuro). */
    val bordeBrutal: Color get() = linea

    /** Sombra dura sólida sin difuminado (offset neo-brutalista). */
    val sombraBrutal: Color
        get() = if (esOscuro) linea.copy(alpha = 0.34f) else linea

    /** Relleno invertido para chips seleccionados (negro en claro, crema claro en oscuro). */
    val rellenoInvertido: Color
        get() = if (esOscuro) Color(0xFFEBE8DE) else Color(0xFF141414)

    val textoInvertido: Color
        get() = if (esOscuro) Color(0xFF121212) else Color(0xFFFAF7EE)

    /** Colores semánticos estilo Droplert Neo-Brutalismo. */
    val colorMejor: Color
        get() = if (esOscuro) Color(0xFF10B981) else Color(0xFF0E7C4D)

    val colorMejorFondoSuave: Color
        get() = if (esOscuro) Color(0xFF0D2E22) else Color(0xFFC9F0DD)

    val colorPeligro: Color
        get() = if (esOscuro) Color(0xFFFF6B6B) else Color(0xFFC9352B)

    val colorPeligroFondoSuave: Color
        get() = if (esOscuro) Color(0xFF331515) else Color(0xFFFAD9D6)

    val colorAmarilloBrutal: Color
        get() = if (esOscuro) Color(0xFFFACC15) else Color(0xFFE0B822)

    val textoSobreAcento: Color
        get() = contrasteWcag(acento)

    val textoSobreMejor: Color
        get() = contrasteWcag(colorMejor)

    fun estilo(rol: BloqueTema): EstiloBloqueTema {
        val (sup, acc) = paletaBloques[rol.index]
        return EstiloBloqueTema(Color(sup), Color(acc))
    }

    companion object {
        fun fromId(id: String?): TemaApp =
            entries.firstOrNull { it.id == id } ?: CLARO
    }
}

private fun contrasteWcag(color: Color): Color {
    fun linealizar(c: Float): Double {
        val v = min(max(c.toDouble(), 0.0), 1.0)
        return if (v <= 0.04045) v / 12.92 else ((v + 0.055) / 1.055).pow(2.4)
    }
    val lum = 0.2126 * linealizar(color.red) + 0.7152 * linealizar(color.green) + 0.0722 * linealizar(color.blue)
    val contrasteBlanco = 1.05 / (lum + 0.05)
    val contrasteNegro = (lum + 0.05) / 0.05
    return if (contrasteNegro > contrasteBlanco) Color(0xFF121212) else Color(0xFFFAF7EE)
}

val LocalTemaApp = staticCompositionLocalOf { TemaApp.CLARO }
