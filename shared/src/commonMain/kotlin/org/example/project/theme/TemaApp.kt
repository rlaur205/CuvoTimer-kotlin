package org.example.project.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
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
    val borde: Color get() = acento.copy(alpha = 0.24f)
}

/**
 * Catálogo de los 19 temas curados del Modo Normal (idénticos al proyecto original iOS).
 * El orden de las entradas coincide con TemaApp.swift; Carbón conserva el ID "grafito".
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
        fondo = Color(0xFFF2F2F7), superficie = Color(0xFFFFFFFF), linea = Color(0xFFD1D1D6),
        acento = Color(0xFF32ADE6), texto = Color(0xFF000000), esOscuro = false,
        paletaBloques = listOf(0xFFEAF4FC to 0xFF2F6F9C, 0xFFEAF5F0 to 0xFF2E7163, 0xFFF2EDF9 to 0xFF78589D, 0xFFFCF3E7 to 0xFF94642C),
    ),
    TITANIO(
        id = "titanio", nombre = "Titanio",
        fondo = Color(0xFFD1DAE5), superficie = Color(0xFFE5EBF3), linea = Color(0xFF929FB2),
        acento = Color(0xFF3E506B), texto = Color(0xFF101722), esOscuro = false,
        paletaBloques = listOf(0xFFEAF0F5 to 0xFF3A4D67, 0xFFE2E8E5 to 0xFF315752, 0xFFE7E0E7 to 0xFF643F60, 0xFFEEE7E0 to 0xFF694D38),
    ),
    ARENA(
        id = "arena", nombre = "Arena",
        fondo = Color(0xFFF6EFE3), superficie = Color(0xFFFFFBF3), linea = Color(0xFFDCCBB0),
        acento = Color(0xFFC2703A), texto = Color(0xFF2B2118), esOscuro = false,
        paletaBloques = listOf(0xFFFCF0DF to 0xFF8C5C31, 0xFFECF0E0 to 0xFF5D703D, 0xFFF4E6DF to 0xFF965E4E, 0xFFE6EEF0 to 0xFF466B77),
    ),
    GLACIAR(
        id = "glaciar", nombre = "Glaciar",
        fondo = Color(0xFFD2EAF8), superficie = Color(0xFFEDF8FF), linea = Color(0xFF9DC8DF),
        acento = Color(0xFF23668C), texto = Color(0xFF152F43), esOscuro = false,
        paletaBloques = listOf(0xFFC9E3F5 to 0xFF245B82, 0xFFD8EEE9 to 0xFF32675A, 0xFFE4E7F8 to 0xFF55528A, 0xFFD3E9F1 to 0xFF276270),
    ),
    LAVANDA(
        id = "lavanda", nombre = "Lavanda",
        fondo = Color(0xFFEAE0F5), superficie = Color(0xFFF8F1FE), linea = Color(0xFFCDB7DF),
        acento = Color(0xFF77488F), texto = Color(0xFF33243F), esOscuro = false,
        paletaBloques = listOf(0xFFE5D5F1 to 0xFF6E4183, 0xFFF0E0EB to 0xFF874765, 0xFFEAE2F5 to 0xFF5E518E, 0xFFE5E9F5 to 0xFF485D80),
    ),
    SAKURA(
        id = "sakura", nombre = "Sakura",
        fondo = Color(0xFFFBF0F3), superficie = Color(0xFFFFFFFF), linea = Color(0xFFF0CCD7),
        acento = Color(0xFFD6457A), texto = Color(0xFF331620), esOscuro = false,
        paletaBloques = listOf(0xFFF8E1E9 to 0xFF993052, 0xFFF5E7EF to 0xFF82456D, 0xFFF9EADD to 0xFF8A523F, 0xFFF0E7F5 to 0xFF6E4B87),
    ),
    MENTA(
        id = "menta", nombre = "Menta",
        fondo = Color(0xFFEEF7F3), superficie = Color(0xFFFFFFFF), linea = Color(0xFFC8E3D6),
        acento = Color(0xFF1FA37A), texto = Color(0xFF12261E), esOscuro = false,
        paletaBloques = listOf(0xFFDCF2E8 to 0xFF256B53, 0xFFE3F1F2 to 0xFF276775, 0xFFEDF0E0 to 0xFF58652F, 0xFFE6F0F7 to 0xFF3C6180),
    ),
    OSCURO(
        id = "oscuro", nombre = "Oscuro",
        fondo = Color(0xFF000000), superficie = Color(0xFF1C1C1E), linea = Color(0xFF3A3A3C),
        acento = Color(0xFF32ADE6), texto = Color(0xFFFFFFFF), esOscuro = true,
        paletaBloques = listOf(0xFF172B37 to 0xFF78B8D5, 0xFF192E2B to 0xFF7CB6A5, 0xFF2A2236 to 0xFFB39ACF, 0xFF332A20 to 0xFFD2B080),
    ),
    CARBON(
        id = "grafito", nombre = "Carbón",
        fondo = Color(0xFF2B2F35), superficie = Color(0xFF383D45), linea = Color(0xFF4C525B),
        acento = Color(0xFFF3C16F), texto = Color(0xFFF2F4F7), esOscuro = true,
        paletaBloques = listOf(0xFF3A3124 to 0xFFF3C16F, 0xFF303841 to 0xFFB2CBE3, 0xFF37313C to 0xFFD4C1DF, 0xFF2C3934 to 0xFFB8D8C9),
    ),
    AZUL_NOCHE(
        id = "azulNoche", nombre = "Noche",
        fondo = Color(0xFF02050E), superficie = Color(0xFF080F20), linea = Color(0xFF20365B),
        acento = Color(0xFF5AA9FF), texto = Color(0xFFE8EEFF), esOscuro = true,
        paletaBloques = listOf(0xFF0B1732 to 0xFF83B8F0, 0xFF17383F to 0xFF78BCB6, 0xFF302A49 to 0xFFB7A1D8, 0xFF202E43 to 0xFF9AAEC9),
    ),
    OCEANO(
        id = "oceano", nombre = "Océano",
        fondo = Color(0xFF06202B), superficie = Color(0xFF0C3445), linea = Color(0xFF1E6A80),
        acento = Color(0xFF2DD4BF), texto = Color(0xFFE0F7FA), esOscuro = true,
        paletaBloques = listOf(0xFF103B4A to 0xFF81C3D5, 0xFF123D37 to 0xFF84C6AF, 0xFF203451 to 0xFF9BAFDC, 0xFF3A382B to 0xFFD1C18E),
    ),
    BOSQUE(
        id = "bosque", nombre = "Bosque",
        fondo = Color(0xFF0F1F17), superficie = Color(0xFF183327), linea = Color(0xFF2F6B4A),
        acento = Color(0xFF5FD38D), texto = Color(0xFFE6F4EA), esOscuro = true,
        paletaBloques = listOf(0xFF193B2D to 0xFF7AC79D, 0xFF303B25 to 0xFFA9BE79, 0xFF3B3322 to 0xFFD3B67C, 0xFF1B3538 to 0xFF80B6B8),
    ),
    NEON(
        id = "neon", nombre = "Neón",
        fondo = Color(0xFF151B09), superficie = Color(0xFF222C11), linea = Color(0xFF4D5D25),
        acento = Color(0xFFCEFA52), texto = Color(0xFFF2F7DD), esOscuro = true,
        paletaBloques = listOf(0xFF303C16 to 0xFFDCFF73, 0xFF263B24 to 0xFFB4F39D, 0xFF3C391C to 0xFFFFE08C, 0xFF243B32 to 0xFFA2EAD3),
    ),
    COSMICO(
        id = "cosmico", nombre = "Cósmico",
        fondo = Color(0xFF0A0618), superficie = Color(0xFF1A0F33), linea = Color(0xFF5B2FB8),
        acento = Color(0xFFC77DFF), texto = Color(0xFFF1E9FF), esOscuro = true,
        paletaBloques = listOf(0xFF281944 to 0xFFC2A0E6, 0xFF1C2B43 to 0xFF8FAED8, 0xFF3A2440 to 0xFFD5A0C3, 0xFF19343E to 0xFF82BDC7),
    ),
    AURORA(
        id = "aurora", nombre = "Aurora",
        fondo = Color(0xFF211D38), superficie = Color(0xFF312A49), linea = Color(0xFF56466F),
        acento = Color(0xFFA9DFC3), texto = Color(0xFFF3EEFC), esOscuro = true,
        paletaBloques = listOf(0xFF332C50 to 0xFFC7B5F6, 0xFF263C3D to 0xFF9AD8BE, 0xFF453146 to 0xFFE1B0D7, 0xFF303A51 to 0xFFA7C5F2),
    ),
    CEREZA(
        id = "cereza", nombre = "Cereza",
        fondo = Color(0xFF250D1A), superficie = Color(0xFF3B1728), linea = Color(0xFF6C2D4C),
        acento = Color(0xFFFF79AC), texto = Color(0xFFFFEAF2), esOscuro = true,
        paletaBloques = listOf(0xFF4A1C34 to 0xFFFF92BC, 0xFF42213E to 0xFFE7A8EA, 0xFF46282F to 0xFFF6AF9E, 0xFF342844 to 0xFFCFBDFB),
    ),
    ECLIPSE(
        id = "eclipse", nombre = "Eclipse",
        fondo = Color(0xFF221819), superficie = Color(0xFF352728), linea = Color(0xFF684741),
        acento = Color(0xFFEAAE83), texto = Color(0xFFFCEDE3), esOscuro = true,
        paletaBloques = listOf(0xFF402E2B to 0xFFE9AF8D, 0xFF3A2839 to 0xFFDCA7C9, 0xFF423627 to 0xFFE0C488, 0xFF2B3539 to 0xFF9BC2CA),
    ),
    ATARDECER(
        id = "atardecer", nombre = "Atardecer",
        fondo = Color(0xFF493518), superficie = Color(0xFF594321), linea = Color(0xFF8A6A32),
        acento = Color(0xFFF5C66C), texto = Color(0xFFFFF1D5), esOscuro = true,
        paletaBloques = listOf(0xFF5E4527 to 0xFFF9D58A, 0xFF544138 to 0xFFF4BAA5, 0xFF594C30 to 0xFFF6DCA3, 0xFF45483A to 0xFFD2D7A3),
    ),
    VOLCAN(
        id = "volcan", nombre = "Volcán",
        fondo = Color(0xFF1A0B0B), superficie = Color(0xFF2E1414), linea = Color(0xFF7A2A1E),
        acento = Color(0xFFFF5A36), texto = Color(0xFFFFE8E2), esOscuro = true,
        paletaBloques = listOf(0xFF431C18 to 0xFFFFA086, 0xFF3B231C to 0xFFE9AE82, 0xFF40232E to 0xFFE9A1B6, 0xFF3B2B20 to 0xFFF4C48B),
    );

    /** Colores usados por la miniatura del selector (Carbón conserva la miniatura anterior). */
    val fondoMiniatura: Color get() = if (this == CARBON) Color(0xFF1E2125) else fondo
    val superficieMiniatura: Color get() = if (this == CARBON) Color(0xFF2C3036) else superficie

    fun estilo(rol: BloqueTema): EstiloBloqueTema {
        val (sup, acc) = paletaBloques[rol.index]
        return EstiloBloqueTema(Color(sup), Color(acc))
    }

    companion object {
        fun fromId(id: String?): TemaApp =
            entries.firstOrNull { it.id == id } ?: CLARO
    }
}

/**
 * Paleta visual efectiva resuelta para toda la interfaz.
 * - En Modo Normal: deriva de cualquiera de los 19 temas de [TemaApp].
 * - En Modo Retro: usa EXCLUSIVAMENTE las 2 paletas curadas Neo-Brutalistas (Claro papel crema y Oscuro negro mate).
 */
@Immutable
data class TemaVisual(
    val fondo: Color,
    val superficie: Color,
    val linea: Color,
    val acento: Color,
    val texto: Color,
    val esOscuro: Boolean,
    val esRetro: Boolean,
    val bloques: List<EstiloBloqueTema>,
) {
    val textoSecundario: Color get() = texto.copy(alpha = 0.62f)
    val textoTerciario: Color get() = texto.copy(alpha = 0.42f)

    val bordeBrutal: Color get() = linea

    val sombraBrutal: Color
        get() = if (esOscuro) Color(0xFF363636) else Color(0xFF1D2520)

    val retroTintaOscura: Color get() = Color(0xFF1D2520)
    val retroLima: Color get() = Color(0xFFD9F369)
    val retroAmarillo: Color get() = Color(0xFFFFD269)
    val retroMenta: Color get() = Color(0xFFA8E7CB)
    val retroCoral: Color get() = Color(0xFFFF907F)
    val retroNaranja: Color get() = Color(0xFFF7A56D)
    val retroLila: Color get() = Color(0xFFD9CEFF)
    val retroCielo: Color get() = Color(0xFFABD3F7)
    val retroRosa: Color get() = Color(0xFFFAB7C4)
    val retroSalvia: Color get() = Color(0xFFC1E0AD)
    val retroDurazno: Color get() = Color(0xFFEFCC9E)

    val retroPaletaPromedios: List<Color>
        get() = listOf(
            retroNaranja,
            retroLila,
            retroCielo,
            retroRosa,
            retroSalvia,
            retroDurazno,
            retroLima,
            retroAmarillo,
            retroMenta,
            retroCoral,
        )

    val rellenoInvertido: Color
        get() = if (esRetro) retroLima else if (esOscuro) Color(0xFFEBE8DE) else Color(0xFF141414)

    val textoInvertido: Color
        get() = if (esRetro) retroTintaOscura else if (esOscuro) Color(0xFF121212) else Color(0xFFFAF7EE)

    val colorMejor: Color
        get() = when {
            esRetro -> retroMenta
            esOscuro -> Color(0xFF6CD995)
            else -> Color(0xFF147D48)
        }

    val colorMejorFondoSuave: Color
        get() = if (esRetro) retroMenta else if (esOscuro) Color(0xFF0B3527) else Color(0xFFB8F2D6)

    val colorPeligro: Color
        get() = when {
            esRetro -> retroCoral
            esOscuro -> Color(0xFFFF8086)
            else -> Color(0xFFB4232C)
        }

    val colorPeligroFondoSuave: Color
        get() = if (esRetro) retroCoral else if (esOscuro) Color(0xFF3B151D) else Color(0xFFFFD2CE)

    val colorAmarilloBrutal: Color
        get() = retroAmarillo

    val colorAmarilloBrutalSuave: Color
        get() = retroAmarillo

    val colorAzulBrutal: Color
        get() = retroCielo

    val colorAzulBrutalSuave: Color
        get() = retroCielo

    val colorMoradoBrutal: Color
        get() = retroLila

    val colorMoradoBrutalSuave: Color
        get() = retroLila

    val colorLilaScramble: Color
        get() = retroLila

    val textoSobreAcento: Color
        get() = contrasteWcag(acento)

    val textoSobreMejor: Color
        get() = contrasteWcag(colorMejor)

    fun textoSobre(color: Color): Color = contrasteWcag(color)

    fun estilo(rol: BloqueTema): EstiloBloqueTema = bloques[rol.index]

    companion object {
        fun fromNormal(tema: TemaApp): TemaVisual = TemaVisual(
            fondo = tema.fondo,
            superficie = tema.superficie,
            linea = tema.linea,
            acento = tema.acento,
            texto = tema.texto,
            esOscuro = tema.esOscuro,
            esRetro = false,
            bloques = BloqueTema.entries.map { tema.estilo(it) },
        )

        val RetroClaro = TemaVisual(
            fondo = Color(0xFFF6F0DD),
            superficie = Color(0xFFFFFBEE),
            linea = Color(0xFF1D2520),
            acento = Color(0xFFD9F369),
            texto = Color(0xFF1D2520),
            esOscuro = false,
            esRetro = true,
            bloques = listOf(
                EstiloBloqueTema(Color(0xFFFFFBEE), Color(0xFFD9F369)),
                EstiloBloqueTema(Color(0xFFFFFBEE), Color(0xFFFFD269)),
                EstiloBloqueTema(Color(0xFFFFFBEE), Color(0xFFA8E7CB)),
                EstiloBloqueTema(Color(0xFFFFFBEE), Color(0xFFD9CEFF)),
            ),
        )

        val RetroOscuro = TemaVisual(
            fondo = Color(0xFF000000),
            superficie = Color(0xFF191919),
            linea = Color(0xFFB7B7B7),
            acento = Color(0xFFD9F369),
            texto = Color(0xFFF6F0DD),
            esOscuro = true,
            esRetro = true,
            bloques = listOf(
                EstiloBloqueTema(Color(0xFF191919), Color(0xFFD9F369)),
                EstiloBloqueTema(Color(0xFF191919), Color(0xFFFFD269)),
                EstiloBloqueTema(Color(0xFF191919), Color(0xFFA8E7CB)),
                EstiloBloqueTema(Color(0xFF191919), Color(0xFFD9CEFF)),
            ),
        )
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
    return if (contrasteNegro > contrasteBlanco) Color(0xFF1D2520) else Color(0xFFF6F0DD)
}

val LocalTemaApp = staticCompositionLocalOf { TemaVisual.fromNormal(TemaApp.CLARO) }
val LocalModoRetro = staticCompositionLocalOf { false }
val LocalMonoFont = staticCompositionLocalOf<FontFamily> { FontFamily.Monospace }
