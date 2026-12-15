package org.example.project.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextGeometricTransform
import androidx.compose.ui.unit.sp
import org.example.project.R
import org.example.project.model.FuenteTimerAjuste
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
 * Catálogo de los 27 temas curados del Modo Normal (idénticos al proyecto original iOS).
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
    LIMON(
        id = "limon", nombre = "Limón",
        fondo = Color(0xFFF8EFC1), superficie = Color(0xFFFFF9DE), linea = Color(0xFFC8B361),
        acento = Color(0xFF755500), texto = Color(0xFF28200A), esOscuro = false,
        paletaBloques = listOf(0xFFFBF4CE to 0xFF705100, 0xFFEEF3D1 to 0xFF455E1E, 0xFFFAECD4 to 0xFF874B1A, 0xFFE8F1DC to 0xFF2F5F48),
    ),
    MELOCOTON(
        id = "melocoton", nombre = "Melocotón",
        fondo = Color(0xFFF7DBCA), superficie = Color(0xFFFFF0E5), linea = Color(0xFFD1A08B),
        acento = Color(0xFF983F25), texto = Color(0xFF2A1811), esOscuro = false,
        paletaBloques = listOf(0xFFFCE9DC to 0xFF923B22, 0xFFFBEEDB to 0xFF734410, 0xFFF9E3E5 to 0xFF8E344B, 0xFFECEFE4 to 0xFF3A5E49),
    ),
    SALVIA(
        id = "salvia", nombre = "Salvia",
        fondo = Color(0xFFDBE3CE), superficie = Color(0xFFF1F4E8), linea = Color(0xFFA5B195),
        acento = Color(0xFF425D32), texto = Color(0xFF171F14), esOscuro = false,
        paletaBloques = listOf(0xFFE8EEE0 to 0xFF3B552C, 0xFFE2ECEA to 0xFF255956, 0xFFEFECE0 to 0xFF6A4E23, 0xFFE5E9F0 to 0xFF3A4F73),
    ),
    JACINTO(
        id = "jacinto", nombre = "Jacinto",
        fondo = Color(0xFFDCE1FC), superficie = Color(0xFFF0F2FF), linea = Color(0xFFA1ACDE),
        acento = Color(0xFF3548A0), texto = Color(0xFF151C34), esOscuro = false,
        paletaBloques = listOf(0xFFE9ECFF to 0xFF33469B, 0xFFEFE8FC to 0xFF623B94, 0xFFE3EFFB to 0xFF245387, 0xFFE3F1F0 to 0xFF225B63),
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
    ),
    COBALTO(
        id = "cobalto", nombre = "Cobalto",
        fondo = Color(0xFF14275C), superficie = Color(0xFF203978), linea = Color(0xFF506BB1),
        acento = Color(0xFFFFC38A), texto = Color(0xFFF3F5FF), esOscuro = true,
        paletaBloques = listOf(0xFF1D3570 to 0xFFFFC58F, 0xFF193A6E to 0xFF8FD4FF, 0xFF283273 to 0xFFD2B8FF, 0xFF183D65 to 0xFF8CE3C8),
    ),
    PIZARRA(
        id = "pizarra", nombre = "Pizarra",
        fondo = Color(0xFF243537), superficie = Color(0xFF314649), linea = Color(0xFF617D80),
        acento = Color(0xFFF6ACC8), texto = Color(0xFFF0F6F5), esOscuro = true,
        paletaBloques = listOf(0xFF2A3D40 to 0xFFF7B0CB, 0xFF294148 to 0xFF99D9EA, 0xFF333C48 to 0xFFCBBCEB, 0xFF2A413B to 0xFFA1DFC3),
    ),
    OLIVA(
        id = "oliva", nombre = "Oliva",
        fondo = Color(0xFF2E2D17), superficie = Color(0xFF403D21), linea = Color(0xFF77734C),
        acento = Color(0xFFB9D9F5), texto = Color(0xFFF6F4E4), esOscuro = true,
        paletaBloques = listOf(0xFF3B391E to 0xFFBDDCF7, 0xFF383C20 to 0xFFC9E09E, 0xFF453B21 to 0xFFF3CF95, 0xFF323D2B to 0xFF9EE0C5),
    ),
    TERRACOTA(
        id = "terracota", nombre = "Terracota",
        fondo = Color(0xFF39221A), superficie = Color(0xFF503027), linea = Color(0xFF946859),
        acento = Color(0xFF9DE2D2), texto = Color(0xFFFFF0E9), esOscuro = true,
        paletaBloques = listOf(0xFF4B2D24 to 0xFFA3E6D6, 0xFF523426 to 0xFFF9C99B, 0xFF502B30 to 0xFFF7B0BF, 0xFF3E3228 to 0xFFC9DE9B),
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
 * - En Modo Normal: deriva de cualquiera de los 27 temas de [TemaApp].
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
    val esHorizonte: Boolean = false,
    val esPlumon: Boolean = false,
    val esTerminal: Boolean = false,
    val esDiario: Boolean = false,
    val esArcade: Boolean = false,
    val esTicket: Boolean = false,
    val esPlano: Boolean = false,
) {
    val textoSecundario: Color
        get() = when {
            esPlumon -> if (esOscuro) Color(0xFFB5B5B0) else Color(0xFF525252)
            esHorizonte -> if (esOscuro) Color(0xFFD0D4F0) else Color(0xFF3E3554)
            esTerminal -> if (esOscuro) Color(0xFF7F8694) else Color(0xFF696C77)
            esDiario -> if (esOscuro) Color(0xFFB0A596) else Color(0xFF5E554B)
            esArcade -> if (esOscuro) Color(0xFF9EAAE6) else Color(0xFF384070)
            esTicket -> if (esOscuro) Color(0xFFA69EC0) else Color(0xFF47605A)
            esPlano -> if (esOscuro) Color(0xFF9AC2FA) else Color(0xFF3B5C96)
            else -> texto.copy(alpha = .62f)
        }
    val textoTerciario: Color
        get() = when {
            esTerminal -> if (esOscuro) Color(0xFF4B5263) else Color(0xFFA0A1A7)
            esDiario -> if (esOscuro) Color(0xFF7D7366) else Color(0xFF8A8074)
            esArcade -> if (esOscuro) Color(0xFF5E69A8) else Color(0xFF737CA8)
            esTicket -> if (esOscuro) Color(0xFF6E6787) else Color(0xFF7A938C)
            esPlano -> if (esOscuro) Color(0xFF5D85C4) else Color(0xFF7796C7)
            else -> texto.copy(alpha = 0.42f)
        }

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
            esPlumon -> if (esOscuro) Color(0xFF4ADE80) else Color(0xFF15803D)
            esHorizonte -> if (esOscuro) Color(0xFF6EF0C2) else Color(0xFF0F6350)
            esTerminal -> if (esOscuro) Color(0xFF98C379) else Color(0xFF50A14F)
            esDiario -> if (esOscuro) Color(0xFF56C288) else Color(0xFF1F7A4D)
            esArcade -> if (esOscuro) Color(0xFF39E75F) else Color(0xFF15A345)
            esTicket -> if (esOscuro) Color(0xFF2EE6A6) else Color(0xFF0B8E69)
            esPlano -> if (esOscuro) Color(0xFF3CE89E) else Color(0xFF059669)
            esOscuro -> Color(0xFF6CD995)
            else -> Color(0xFF147D48)
        }

    val colorMejorFondoSuave: Color
        get() = if (esRetro) retroMenta else if (esOscuro) Color(0xFF0B3527) else Color(0xFFB8F2D6)

    val colorPeligro: Color
        get() = when {
            esRetro -> retroCoral
            esPlumon -> if (esOscuro) Color(0xFFFF5C5C) else Color(0xFFD92B2B)
            esHorizonte -> if (esOscuro) Color(0xFFFF8DA1) else Color(0xFFA81D3A)
            esTerminal -> if (esOscuro) Color(0xFFE06C75) else Color(0xFFE45649)
            esDiario -> if (esOscuro) Color(0xFFEF6455) else Color(0xFFC9382B)
            esArcade -> if (esOscuro) Color(0xFFFF4D4D) else Color(0xFFE32B2B)
            esTicket -> if (esOscuro) Color(0xFFFF5C7A) else Color(0xFFE63956)
            esPlano -> if (esOscuro) Color(0xFFFF6B7A) else Color(0xFFE11D48)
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
        get() = contrasteWcag(acento, exacto = !esRetro)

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

        val PlumonClaro = TemaVisual(
            fondo = Color(0xFFFFFFFF), superficie = Color(0xFFFFFFFF), linea = Color(0xFF111111).copy(alpha = 0.42f),
            acento = Color(0xFF1B5FD9), texto = Color(0xFF111111), esOscuro = false, esRetro = false, esPlumon = true,
            bloques = listOf(EstiloBloqueTema(Color.White, Color(0xFFD92B2B)), EstiloBloqueTema(Color.White, Color(0xFF1B5FD9)), EstiloBloqueTema(Color.White, Color(0xFF15803D)), EstiloBloqueTema(Color.White, Color(0xFF9A6700))),
        )
        val PlumonOscuro = TemaVisual(
            fondo = Color.Black, superficie = Color(0xFF0D0D0D), linea = Color(0xFFF5F5F2).copy(alpha = 0.50f),
            acento = Color(0xFF60A5FA), texto = Color(0xFFF5F5F2), esOscuro = true, esRetro = false, esPlumon = true,
            bloques = listOf(EstiloBloqueTema(Color(0xFF0D0D0D), Color(0xFFFF5C5C)), EstiloBloqueTema(Color(0xFF0D0D0D), Color(0xFF60A5FA)), EstiloBloqueTema(Color(0xFF0D0D0D), Color(0xFF4ADE80)), EstiloBloqueTema(Color(0xFF0D0D0D), Color(0xFFFFD43B))),
        )
        val HorizonteClaro = TemaVisual(
            fondo = Color(0xFFF5D2B5), superficie = Color(0xFFFFFBF7),
            linea = Color(0xFF2F234A).copy(alpha = 0.28f), acento = Color(0xFFA82442),
            texto = Color(0xFF17142E), esOscuro = false, esRetro = false,
            bloques = listOf(EstiloBloqueTema(Color(0xFFFFFBF7), Color(0xFFA82442)), EstiloBloqueTema(Color(0xFFFFFBF7), Color(0xFF0F6350)), EstiloBloqueTema(Color(0xFFFFFBF7), Color(0xFF4D3494)), EstiloBloqueTema(Color(0xFFFFFBF7), Color(0xFF1E508A))),
            esHorizonte = true,
        )
        val HorizonteOscuro = TemaVisual(
            fondo = Color(0xFF10153B), superficie = Color(0xFF14193D),
            linea = Color(0xFFC9C4FF).copy(alpha = 0.26f), acento = Color(0xFFFFC75F),
            texto = Color(0xFFFAF6EC), esOscuro = true, esRetro = false,
            bloques = listOf(EstiloBloqueTema(Color(0xFF14193D), Color(0xFFFFC75F)), EstiloBloqueTema(Color(0xFF14193D), Color(0xFF6EF0C2)), EstiloBloqueTema(Color(0xFF14193D), Color(0xFFD2C4FF)), EstiloBloqueTema(Color(0xFF14193D), Color(0xFF8ED0FF))),
            esHorizonte = true,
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

        val TerminalOscuro = TemaVisual(
            fondo = Color(0xFF282C34),
            superficie = Color(0xFF21252B),
            linea = Color(0xFF3A3F4B),
            acento = Color(0xFF61AFEF),
            texto = Color(0xFFDCDFE4),
            esOscuro = true,
            esRetro = false,
            esTerminal = true,
            bloques = listOf(
                EstiloBloqueTema(Color(0xFF21252B), Color(0xFF61AFEF)),
                EstiloBloqueTema(Color(0xFF21252B), Color(0xFF56B6C2)),
                EstiloBloqueTema(Color(0xFF21252B), Color(0xFFE5C07B)),
                EstiloBloqueTema(Color(0xFF21252B), Color(0xFF98C379)),
            ),
        )

        val TerminalClaro = TemaVisual(
            fondo = Color(0xFFFAFAFA),
            superficie = Color(0xFFEAEAEB),
            linea = Color(0xFFCFD2D9),
            acento = Color(0xFF4078F2),
            texto = Color(0xFF24272E),
            esOscuro = false,
            esRetro = false,
            esTerminal = true,
            bloques = listOf(
                EstiloBloqueTema(Color(0xFFEAEAEB), Color(0xFF4078F2)),
                EstiloBloqueTema(Color(0xFFEAEAEB), Color(0xFF0184BC)),
                EstiloBloqueTema(Color(0xFFEAEAEB), Color(0xFFC18401)),
                EstiloBloqueTema(Color(0xFFEAEAEB), Color(0xFF50A14F)),
            ),
        )

        val DiarioClaro = TemaVisual(
            fondo = Color(0xFFE7E3D8),
            superficie = Color(0xFFF7F5EE),
            linea = Color(0xFF1F1915),
            acento = Color(0xFFD93829),
            texto = Color(0xFF171310),
            esOscuro = false,
            esRetro = false,
            esDiario = true,
            bloques = listOf(
                EstiloBloqueTema(Color(0xFFFFEFC4), Color(0xFFD98E04)),
                EstiloBloqueTema(Color(0xFFDCE8FF), Color(0xFF1E56C5)),
                EstiloBloqueTema(Color(0xFFD6F4E7), Color(0xFF147D54)),
                EstiloBloqueTema(Color(0xFFFCE0DC), Color(0xFFD93829)),
            ),
        )

        val DiarioOscuro = TemaVisual(
            fondo = Color(0xFF181614),
            superficie = Color(0xFF25211D),
            linea = Color(0xFF564B41),
            acento = Color(0xFFFF6B5B),
            texto = Color(0xFFF7EFE2),
            esOscuro = true,
            esRetro = false,
            esDiario = true,
            bloques = listOf(
                EstiloBloqueTema(Color(0xFF3A2D15), Color(0xFFFFC247)),
                EstiloBloqueTema(Color(0xFF1B2B44), Color(0xFF6EA8FF)),
                EstiloBloqueTema(Color(0xFF173428), Color(0xFF45D49B)),
                EstiloBloqueTema(Color(0xFF3C201D), Color(0xFFFF6B5B)),
            ),
        )

        val ArcadeOscuro = TemaVisual(
            fondo = Color(0xFF050924),
            superficie = Color(0xFF0C1445),
            linea = Color(0xFF2B55FF),
            acento = Color(0xFFFFD93B),
            texto = Color(0xFFFFFFFF),
            esOscuro = true,
            esRetro = false,
            esArcade = true,
            bloques = listOf(
                EstiloBloqueTema(Color(0xFF241D0B), Color(0xFFFFD93B)),
                EstiloBloqueTema(Color(0xFF072438), Color(0xFF00F0FF)),
                EstiloBloqueTema(Color(0xFF07291A), Color(0xFF2DFF6B)),
                EstiloBloqueTema(Color(0xFF2E0B18), Color(0xFFFF3B4E)),
            ),
        )

        val ArcadeClaro = TemaVisual(
            fondo = Color(0xFFCFE6FF),
            superficie = Color(0xFFFFFDF2),
            linea = Color(0xFF1A2B7A),
            acento = Color(0xFFFFB800),
            texto = Color(0xFF0E1642),
            esOscuro = false,
            esRetro = false,
            esArcade = true,
            bloques = listOf(
                EstiloBloqueTema(Color(0xFFFFF5CC), Color(0xFFE59F00)),
                EstiloBloqueTema(Color(0xFFD6F5FF), Color(0xFF0086B8)),
                EstiloBloqueTema(Color(0xFFD5F7E0), Color(0xFF10963E)),
                EstiloBloqueTema(Color(0xFFFFDCE0), Color(0xFFDC2638)),
            ),
        )

        val TicketClaro = TemaVisual(
            fondo = Color(0xFFD7EBE4),
            superficie = Color(0xFFFFFFFF),
            linea = Color(0xFF7D9C92),
            acento = Color(0xFFE63956),
            texto = Color(0xFF121A2B),
            esOscuro = false,
            esRetro = false,
            esTicket = true,
            bloques = listOf(
                EstiloBloqueTema(Color(0xFFFDECEF), Color(0xFFE63956)),
                EstiloBloqueTema(Color(0xFFEEF1FD), Color(0xFF2E44C8)),
                EstiloBloqueTema(Color(0xFFE6F8F2), Color(0xFF0B8E69)),
                EstiloBloqueTema(Color(0xFFFEF5E7), Color(0xFFD9820B)),
            ),
        )

        val TicketOscuro = TemaVisual(
            fondo = Color(0xFF110E19),
            superficie = Color(0xFF1B1826),
            linea = Color(0xFF3E3854),
            acento = Color(0xFFFF5C7A),
            texto = Color(0xFFF8F7FC),
            esOscuro = true,
            esRetro = false,
            esTicket = true,
            bloques = listOf(
                EstiloBloqueTema(Color(0xFF321824), Color(0xFFFF5C7A)),
                EstiloBloqueTema(Color(0xFF1C203D), Color(0xFF7B8FFF)),
                EstiloBloqueTema(Color(0xFF112C24), Color(0xFF2EE6A6)),
                EstiloBloqueTema(Color(0xFF2E2212), Color(0xFFFFB830)),
            ),
        )

        val PlanoOscuro = TemaVisual(
            fondo = Color(0xFF0A214A),
            superficie = Color(0xFF0F2D63),
            linea = Color(0xFF4A8FF5),
            acento = Color(0xFF38E8FF),
            texto = Color(0xFFF0F7FF),
            esOscuro = true,
            esRetro = false,
            esPlano = true,
            bloques = listOf(
                EstiloBloqueTema(Color(0xFF0C365E), Color(0xFF38E8FF)),
                EstiloBloqueTema(Color(0xFF2B2C1B), Color(0xFFFFD84D)),
                EstiloBloqueTema(Color(0xFF0C3635), Color(0xFF3CE89E)),
                EstiloBloqueTema(Color(0xFF361A2B), Color(0xFFFF6B7A)),
            ),
        )

        val PlanoClaro = TemaVisual(
            fondo = Color(0xFFE6F0FC),
            superficie = Color(0xFFF7FBFF),
            linea = Color(0xFF1A56C4),
            acento = Color(0xFF0E56D8),
            texto = Color(0xFF0B2252),
            esOscuro = false,
            esRetro = false,
            esPlano = true,
            bloques = listOf(
                EstiloBloqueTema(Color(0xFFDDF3FF), Color(0xFF0284C7)),
                EstiloBloqueTema(Color(0xFFFFF4D6), Color(0xFFD97706)),
                EstiloBloqueTema(Color(0xFFDDF7EC), Color(0xFF059669)),
                EstiloBloqueTema(Color(0xFFFFE4EA), Color(0xFFE11D48)),
            ),
        )
    }
}

private fun contrasteWcag(color: Color, exacto: Boolean = false): Color {
    fun linealizar(c: Float): Double {
        val v = min(max(c.toDouble(), 0.0), 1.0)
        return if (v <= 0.04045) v / 12.92 else ((v + 0.055) / 1.055).pow(2.4)
    }
    val lum = 0.2126 * linealizar(color.red) + 0.7152 * linealizar(color.green) + 0.0722 * linealizar(color.blue)
    val contrasteBlanco = 1.05 / (lum + 0.05)
    val contrasteNegro = (lum + 0.05) / 0.05
    return if (contrasteNegro > contrasteBlanco) {
        if (exacto) Color.Black else Color(0xFF1D2520)
    } else {
        if (exacto) Color.White else Color(0xFFF6F0DD)
    }
}

val LocalTemaApp = staticCompositionLocalOf { TemaVisual.fromNormal(TemaApp.CLARO) }
val LocalModoRetro = staticCompositionLocalOf { false }
val LocalMonoFont = staticCompositionLocalOf<FontFamily> { FontFamily.Monospace }

internal val FuenteRedondeada = FontFamily(
    Font(R.font.nunito_medium, FontWeight.Medium),
    Font(R.font.nunito_bold, FontWeight.Bold),
    Font(R.font.nunito_extrabold, FontWeight.ExtraBold),
)

internal val FuenteMonoCuvo = FontFamily(
    Font(R.font.jetbrains_mono_medium, FontWeight.Medium),
    Font(R.font.jetbrains_mono_semibold, FontWeight.SemiBold),
    Font(R.font.jetbrains_mono_bold, FontWeight.Bold),
    Font(R.font.jetbrains_mono_extrabold, FontWeight.ExtraBold),
    Font(R.font.jetbrains_mono_extrabold, FontWeight.Black),
)

internal val FuenteArcade = FontFamily(
    Font(R.font.silkscreen_regular, FontWeight.Normal),
    Font(R.font.silkscreen_bold, FontWeight.Bold),
    Font(R.font.silkscreen_bold, FontWeight.ExtraBold),
    Font(R.font.silkscreen_bold, FontWeight.Black),
)

internal val FuenteTicket = FontFamily(
    Font(R.font.barlow_condensed_bold, FontWeight.Bold),
    Font(R.font.barlow_condensed_bold, FontWeight.ExtraBold),
    Font(R.font.barlow_condensed_bold, FontWeight.Black),
)

internal val FuentePlano = FontFamily(
    Font(R.font.jost_medium, FontWeight.Normal),
    Font(R.font.jost_medium, FontWeight.Medium),
    Font(R.font.jost_medium, FontWeight.SemiBold),
    Font(R.font.barlow_bold, FontWeight.Bold),
    Font(R.font.barlow_bold, FontWeight.ExtraBold),
    Font(R.font.barlow_bold, FontWeight.Black),
)

internal val TemaVisual.familiaTitulos: FontFamily
    get() = when {
        esPlumon -> FuenteRedondeada
        esHorizonte || esDiario -> FontFamily.Serif
        esTerminal -> FuenteMonoCuvo
        esArcade -> FuenteArcade
        esTicket -> FuenteTicket
        esPlano -> FuentePlano
        else -> FontFamily.Default
    }


internal val TemaVisual.tamanoTituloPantalla
    get() = when {
        esHorizonte -> 36.sp
        esPlumon -> 35.sp
        esRetro -> 35.sp
        esDiario -> 32.sp
        esTerminal -> 28.sp
        esArcade -> 28.sp
        esTicket -> 34.sp
        esPlano -> 32.sp
        else -> 34.sp
    }

internal val TemaVisual.pesoTituloPantalla
    get() = when {
        esPlumon -> FontWeight.ExtraBold
        esRetro || esDiario -> FontWeight.Black
        esTerminal || esArcade || esTicket || esPlano -> FontWeight.Bold
        else -> FontWeight.Bold
    }

internal val TemaVisual.colorMasDos: Color
    get() = when {
        esPlumon -> if (esOscuro) Color(0xFFFFD43B) else Color(0xFF9A6700)
        esHorizonte -> if (esOscuro) Color(0xFFFFC55C) else Color(0xFF964A00)
        esTerminal -> if (esOscuro) Color(0xFFE5C07B) else Color(0xFFC18401)
        esDiario -> if (esOscuro) Color(0xFFEBB34A) else Color(0xFFB87A14)
        esArcade -> if (esOscuro) Color(0xFFFFD83D) else Color(0xFFD98200)
        esTicket -> if (esOscuro) Color(0xFFFFB830) else Color(0xFFD9820B)
        esPlano -> if (esOscuro) Color(0xFFFFD84D) else Color(0xFFD97706)
        else -> acento
    }

internal fun FuenteTimerAjuste.estiloCronometro(
    tema: TemaVisual,
    tamano: Float,
    mono: FontFamily,
): TextStyle {
    val base = textStyle(tamano, monoFontOverride = mono)
    if (tema.esRetro && this == FuenteTimerAjuste.SAN_FRANCISCO) {
        return base.copy(
            fontSize = (tamano * 1.04f).sp,
            textGeometricTransform = TextGeometricTransform(scaleX = 1.11f),
        )
    }
    if (this != FuenteTimerAjuste.PREDETERMINADO) return base
    return when {
        tema.esPlumon -> base.copy(
            fontFamily = FuenteRedondeada,
            fontSize = (tamano * 1.06f).sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.sp,
            textGeometricTransform = TextGeometricTransform(scaleX = 1.11f),
        )
        tema.esHorizonte -> base.copy(
            fontFamily = FontFamily.Serif,
            fontSize = (tamano * 1.03f).sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.sp,
        )
        tema.esRetro -> base.copy(
            fontFamily = mono,
            fontSize = (tamano * 1.03f).sp,
            fontWeight = FontWeight.Black,
            fontFeatureSettings = "tnum, zero",
            letterSpacing = 0.sp,
            textGeometricTransform = TextGeometricTransform(scaleX = 1.08f),
        )
        tema.esTerminal -> base.copy(
            fontFamily = mono,
            fontSize = (tamano * 1.04f).sp,
            fontWeight = FontWeight.Bold,
            fontFeatureSettings = "tnum, zero",
            letterSpacing = (-1.5).sp,
        )
        tema.esDiario -> base.copy(
            fontFamily = FontFamily.Serif,
            fontSize = (tamano * 1.05f).sp,
            fontWeight = FontWeight.Bold,
            fontFeatureSettings = "tnum",
            letterSpacing = (-0.8).sp,
        )
        tema.esArcade -> base.copy(
            fontFamily = FuenteArcade,
            fontSize = (tamano * 0.96f).sp,
            fontWeight = FontWeight.Bold,
            fontFeatureSettings = "tnum",
            letterSpacing = (-1.0).sp,
        )
        tema.esTicket -> base.copy(
            fontFamily = FuenteTicket,
            fontSize = (tamano * 1.18f).sp,
            fontWeight = FontWeight.Bold,
            fontFeatureSettings = "tnum",
            letterSpacing = 0.8.sp,
        )
        tema.esPlano -> base.copy(
            fontFamily = FuentePlano,
            fontSize = (tamano * 1.10f).sp,
            fontWeight = FontWeight.Bold,
            fontFeatureSettings = "tnum",
            letterSpacing = 0.6.sp,
        )
        else -> base.copy(
            fontFamily = FuenteRedondeada,
            fontSize = (tamano * 1.06f).sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.sp,
            textGeometricTransform = TextGeometricTransform(scaleX = 1.08f),
        )
    }
}
