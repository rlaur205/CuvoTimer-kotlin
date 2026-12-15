package org.example.project.model

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import org.example.project.R
import org.example.project.theme.FuenteMonoCuvo
import org.example.project.theme.FuenteRedondeada
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import org.example.project.theme.TemaApp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.round

enum class TemaRetro(val id: String, val nombre: String) {
    SISTEMA("sistema", "Sistema"),
    CLARO("claro", "Claro"),
    OSCURO("oscuro", "Oscuro");

    companion object {
        fun fromId(id: String?): TemaRetro =
            entries.firstOrNull { it.id == id } ?: SISTEMA
    }
}

enum class IdiomaAjuste(val id: String, val nombre: String, val detalle: String?) {
    SISTEMA("sistema", "Sistema", "Usa el idioma del dispositivo"),
    ESPANOL("espanol", "Español", null),
    ENGLISH("english", "English", null),
    CHINO_SIMPLIFICADO("zh-Hans", "简体中文", null),
    CHINO_TRADICIONAL("zh-Hant", "繁體中文", null),
    PORTUGUES("pt-BR", "Português", null),
    FRANCES("fr", "Français", null);

    val languageTag: String?
        get() = when (this) {
            SISTEMA -> null
            ESPANOL -> "es"
            ENGLISH -> "en"
            else -> id
        }

    companion object {
        fun fromId(id: String?): IdiomaAjuste = when (id) {
            "es" -> ESPANOL
            "en" -> ENGLISH
            else -> entries.firstOrNull { it.id == id } ?: SISTEMA
        }
    }
}

enum class TamanoScramble(val indice: Int, val nombre: String, val tamanoFuenteBase: Float) {
    PEQUENO(0, "Pequeño", 15f),
    MEDIANO(1, "Mediano", 19f),
    GRANDE(2, "Grande", 24f);

    fun tamanoFuenteAjustado(categoria: String): Float {
        val factor = when {
            categoria == "Megaminx" -> 15f / 24f
            categoria == "7x7" -> 16f / 24f
            categoria == "6x6" -> 17f / 24f
            categoria.startsWith("5x5") -> 18f / 24f
            categoria.startsWith("4x4") -> 20f / 24f
            else -> 1f
        }
        return max(tamanoFuenteBase * factor, 11f)
    }

    companion object {
        fun fromIndex(index: Int): TamanoScramble =
            entries.firstOrNull { it.indice == index } ?: MEDIANO
    }
}

interface FuenteAjuste {
    val id: String
    val nombre: String
    val fontFamily: FontFamily
    val weight: FontWeight
    val letterSpacingSp: Float
    val fontStyle: FontStyle
    val escalaHorizontal: Float get() = 1f

    fun textStyle(
        sizeSp: Float,
        weightOverride: FontWeight? = null,
        monoFontOverride: FontFamily? = null,
    ): TextStyle {
        val resolvedFamily = if (id == "predeterminado" && fontFamily == FontFamily.Monospace && monoFontOverride != null) {
            monoFontOverride
        } else {
            fontFamily
        }
        return TextStyle(
            fontFamily = resolvedFamily,
            fontWeight = weightOverride ?: weight,
            textGeometricTransform = androidx.compose.ui.text.style.TextGeometricTransform(scaleX = escalaHorizontal),
            fontStyle = fontStyle,
            fontSize = sizeSp.sp,
            letterSpacing = if (letterSpacingSp == 0f) TextUnit.Unspecified else letterSpacingSp.sp,
            fontFeatureSettings = "tnum",
        )
    }
}

private val fuenteGeometrica = FontFamily(Font(R.font.jost_medium, FontWeight.Medium))
private val fuenteBarlow = FontFamily(Font(R.font.barlow_bold, FontWeight.Bold))
private val fuenteCondensada = FontFamily(Font(R.font.barlow_condensed_bold, FontWeight.Bold))
private val fuenteSansCuvo = FontFamily(Font(R.font.google_sans_medium, FontWeight.Medium))

enum class FuenteTimerAjuste(
    override val id: String,
    override val nombre: String,
    override val fontFamily: FontFamily,
    override val weight: FontWeight,
    override val letterSpacingSp: Float = 0f,
    override val fontStyle: FontStyle = FontStyle.Normal,
    override val escalaHorizontal: Float = 1f,
) : FuenteAjuste {
    PREDETERMINADO("predeterminado", "Predeterminado", FontFamily.SansSerif, FontWeight.Bold, -1.0f),
    SAN_FRANCISCO("sanFrancisco", "Sans Moderna", FontFamily.SansSerif, FontWeight.Bold, 0f),
    SF_LIGERA("sfLigera", "Sans Ligera", FontFamily.SansSerif, FontWeight.Light, 0.5f),
    SF_REDONDEADA_MEDIA("sfRedondeadaMedia", "Sans Media", FuenteRedondeada, FontWeight.Medium, -0.5f),
    SF_MONO("sfMono", "Mono Negrita", FontFamily.Monospace, FontWeight.Bold, -0.5f),
    NEW_YORK("newYork", "Serif Editorial", FontFamily.Serif, FontWeight.Bold, 0f),
    DIN_ALTERNATE("dinAlternate", "Geométrica Fuerte", fuenteBarlow, FontWeight.Bold, -.6f),
    DIN_CONDENSED("dinCondensed", "Condensada", fuenteCondensada, FontWeight.Bold, -.4f),
    AVENIR_NEXT("avenirNext", "Avenir Bold", fuenteSansCuvo, FontWeight.Bold, .3f),
    AVENIR_NEXT_MEDIA("avenirNextMedia", "Avenir Media", fuenteSansCuvo, FontWeight.Medium, .2f),
    AVENIR_CONDENSED("avenirCondensed", "Avenir Compacta", fuenteSansCuvo, FontWeight.Bold, -.5f, escalaHorizontal = .85f),
    FUTURA("futura", "Futura", fuenteGeometrica, FontWeight.Medium, .5f),
    HELVETICA_NEUE("helveticaNeue", "Helvetica Bold", FontFamily.Default, FontWeight.Bold, -0.4f),
    HELVETICA_FINA("helveticaFina", "Helvetica Fina", FontFamily.Default, FontWeight.ExtraLight, 0.4f),
    MENLO("menlo", "Menlo Mono", FontFamily.Monospace, FontWeight.SemiBold, 0f);

    companion object {
        fun fromId(id: String?): FuenteTimerAjuste =
            entries.firstOrNull { it.id == id } ?: PREDETERMINADO
    }
}

enum class FuenteScrambleAjuste(
    override val id: String,
    override val nombre: String,
    override val fontFamily: FontFamily,
    override val weight: FontWeight,
    override val letterSpacingSp: Float = 0f,
    override val fontStyle: FontStyle = FontStyle.Normal,
    override val escalaHorizontal: Float = 1f,
) : FuenteAjuste {
    PREDETERMINADO("predeterminado", "Predeterminado", FontFamily.Monospace, FontWeight.Bold, 0f),
    SF_MONO_REGULAR("sfMonoRegular", "Mono Regular", FuenteMonoCuvo, FontWeight.Normal, 0f),
    SF_MONO_MEDIA("sfMonoMedia", "Mono Media", FuenteMonoCuvo, FontWeight.Medium, 0f),
    SF_MONO_SEMINEGRITA("sfMonoSeminegrita", "Mono Seminegrita", FuenteMonoCuvo, FontWeight.SemiBold, 0f),
    MENLO("menlo", "Menlo", FontFamily.Monospace, FontWeight.Normal, 0.4f),
    MENLO_NEGRITA("menloNegrita", "Menlo Negrita", FontFamily.Monospace, FontWeight.Bold, 0.4f),
    COURIER_NEW("courierNew", "Courier", FontFamily.Monospace, FontWeight.Light, 0.6f),
    COURIER_NEW_NEGRITA("courierNewNegrita", "Courier Negrita", FontFamily.Monospace, FontWeight.ExtraBold, 0.4f),
    TYPEWRITER("typewriter", "Typewriter", FontFamily.Serif, FontWeight.SemiBold, 0.3f),
    TYPEWRITER_COMPACTA("typewriterCompacta", "Typewriter Compacta", FontFamily.Serif, FontWeight.Bold, -0.3f),
    SAN_FRANCISCO("sanFrancisco", "Sans Limpia", FontFamily.SansSerif, FontWeight.SemiBold, 0.2f),
    SF_REDONDEADA("sfRedondeada", "Sans Suave", FuenteRedondeada, FontWeight.Medium, 0.5f),
    AVENIR_NEXT("avenirNext", "Avenir Next", fuenteSansCuvo, FontWeight.SemiBold, .3f),
    AVENIR_COMPACTA("avenirCompacta", "Avenir Compacta", fuenteSansCuvo, FontWeight.Bold, -.4f, escalaHorizontal = .85f),
    HELVETICA_NEUE("helveticaNeue", "Helvetica", FontFamily.Default, FontWeight.Medium, 0.1f);

    companion object {
        fun fromId(id: String?): FuenteScrambleAjuste =
            entries.firstOrNull { it.id == id } ?: PREDETERMINADO
    }
}

enum class ColorListoAjuste(val id: String, val nombre: String) {
    VERDE("verde", "Verde"),
    AZUL("azul", "Azul"),
    AMARILLO("amarillo", "Amarillo"),
    NARANJA("naranja", "Naranja"),
    MORADO("morado", "Morado");

    fun color(esOscuro: Boolean): Color = when (this) {
        VERDE -> if (esOscuro) Color(0xFF4ADE80) else Color(0xFF16A34A)
        AZUL -> if (esOscuro) Color(0xFF60A5FA) else Color(0xFF2563EB)
        AMARILLO -> if (esOscuro) Color(0xFFFFCA66) else Color(0xFF9C5D00)
        NARANJA -> if (esOscuro) Color(0xFFFB923C) else Color(0xFFEA580C)
        MORADO -> if (esOscuro) Color(0xFFC084FC) else Color(0xFF9333EA)
    }

    companion object {
        fun fromId(id: String?): ColorListoAjuste =
            entries.firstOrNull { it.id == id } ?: AMARILLO
    }
}

enum class PrecisionAjuste(val id: String, val titulo: String, val ejemplo: String) {
    CENTESIMAS("centesimas", "0.00", "12.34"),
    MILESIMAS("milesimas", "0.000", "12.345");

    companion object {
        fun fromId(@Suppress("UNUSED_PARAMETER") id: String?): PrecisionAjuste = CENTESIMAS
    }
}

data class AjustesConfig(
    // Modo de diseño (Retro Neo-Brutalismo vs Normal Minimalista)
    val modoRetro: Boolean = false,
    val modoPlumon: Boolean = false,
    val temaPlumon: TemaRetro = TemaRetro.SISTEMA,
    val modoHorizonte: Boolean = false,
    val temaHorizonte: TemaRetro = TemaRetro.SISTEMA,
    val modoTerminal: Boolean = false,
    val temaTerminal: TemaRetro = TemaRetro.SISTEMA,
    val modoDiario: Boolean = false,
    val temaDiario: TemaRetro = TemaRetro.SISTEMA,
    val modoArcade: Boolean = false,
    val temaArcade: TemaRetro = TemaRetro.SISTEMA,
    val modoTicket: Boolean = false,
    val temaTicket: TemaRetro = TemaRetro.SISTEMA,
    val modoPlano: Boolean = false,
    val temaPlano: TemaRetro = TemaRetro.SISTEMA,
    val temaRetro: TemaRetro = TemaRetro.SISTEMA,
    // Temas del modo Normal
    val temaDelSistema: Boolean = true,
    val temaElegido: TemaApp = TemaApp.CLARO,
    // Texto & Temporizador persistidos
    val mostrarScramble: Boolean = false,
    val tamanoScramble: TamanoScramble = TamanoScramble.MEDIANO,
    val fuenteScramble: FuenteScrambleAjuste = FuenteScrambleAjuste.PREDETERMINADO,
    val tamanoTimer: Double = 70.0,
    val fuenteTimer: FuenteTimerAjuste = FuenteTimerAjuste.PREDETERMINADO,
    val mantenerParaIniciar: Boolean = true,
    val tiempoEspera: Double = 0.5,
    val colorListo: ColorListoAjuste = ColorListoAjuste.AMARILLO,
    // Preferencias locales & temporizador adicionales
    val idioma: IdiomaAjuste = IdiomaAjuste.SISTEMA,
    val inspeccion15s: Boolean = false,
    val avisosInspeccion: Boolean = false,
    val ocultarTiempoCorriendo: Boolean = false,
    val precision: PrecisionAjuste = PrecisionAjuste.CENTESIMAS,
    val vibracion: Boolean = true,
    val sincronizarNube: Boolean = false,
    val mostrarTiemposEnCuadricula: Boolean = false,
) {
    companion object {
        const val KEY_IDIOMA = "idiomaApp"
        const val KEY_MODO_RETRO = "modoRetro"
        const val KEY_MODO_PLUMON = "modoPlumon"
        const val KEY_TEMA_PLUMON = "variantePlumon"
        const val KEY_MODO_HORIZONTE = "modoHorizonte"
        const val KEY_TEMA_HORIZONTE = "varianteHorizonte"
        const val KEY_MODO_TERMINAL = "modoTerminal"
        const val KEY_TEMA_TERMINAL = "varianteTerminal"
        const val KEY_MODO_DIARIO = "modoDiario"
        const val KEY_TEMA_DIARIO = "varianteDiario"
        const val KEY_MODO_ARCADE = "modoArcade"
        const val KEY_TEMA_ARCADE = "varianteArcade"
        const val KEY_MODO_TICKET = "modoTicket"
        const val KEY_TEMA_TICKET = "varianteTicket"
        const val KEY_MODO_PLANO = "modoPlano"
        const val KEY_TEMA_PLANO = "variantePlano"
        const val KEY_TEMA_RETRO = "temaRetro"
        const val KEY_TEMA_APP = "temaApp"
        const val KEY_TEMA_SISTEMA = "temaDelSistema"
        const val KEY_MANTENER = "mantenerParaIniciar"
        const val KEY_TIEMPO_ESPERA = "tiempoEspera"
        const val KEY_COLOR_LISTO = "colorListo"
        const val KEY_TAMANO_SCRAMBLE = "tamanoScramble"
        const val KEY_MOSTRAR_SCRAMBLE = "mostrarScramble"
        const val KEY_TAMANO_TIMER = "tamanoTimer"
        const val KEY_FUENTE_TIMER = "fuenteTimer"
        const val KEY_FUENTE_SCRAMBLE = "fuenteScramble"
        const val KEY_INSPECCION_15S = "inspeccion15s"
        const val KEY_AVISOS_INSPECCION = "avisosVisualesInspeccion"
        const val KEY_OCULTAR_TIEMPO = "ocultarTiempoCorriendo"
        const val KEY_PRECISION = "precision"
        const val KEY_VIBRACION = "vibracion"
        const val KEY_TIEMPOS_CUADRICULA = "mostrarTiemposEnCuadricula"

        val RANGO_ESPERA = 0.3..1.5
        val RANGO_TAMANO_TIMER = 40.0..100.0

        fun esperaValida(valor: Double): Double =
            min(max(round(valor * 10.0) / 10.0, RANGO_ESPERA.start), RANGO_ESPERA.endInclusive)

        fun tamanoTimerValido(valor: Double): Double =
            min(max(round(valor), RANGO_TAMANO_TIMER.start), RANGO_TAMANO_TIMER.endInclusive)
    }
}
