package org.example.project.ui.ajustes

import org.example.project.R
import org.example.project.platform.textoApp
import org.example.project.theme.TemaApp
import org.example.project.model.TamanoScramble
import org.example.project.model.FuenteAjuste

private val nombresTema = mapOf(
    "claro" to R.string.base_tema_claro,
    "titanio" to R.string.base_tema_titanio,
    "arena" to R.string.base_tema_arena,
    "glaciar" to R.string.base_tema_glaciar,
    "lavanda" to R.string.base_tema_lavanda,
    "sakura" to R.string.base_tema_sakura,
    "menta" to R.string.base_tema_menta,
    "limon" to R.string.base_tema_limon,
    "melocoton" to R.string.base_tema_melocoton,
    "salvia" to R.string.base_tema_salvia,
    "jacinto" to R.string.base_tema_jacinto,
    "oscuro" to R.string.base_tema_oscuro,
    "grafito" to R.string.base_tema_grafito,
    "azulNoche" to R.string.base_tema_azulnoche,
    "oceano" to R.string.base_tema_oceano,
    "bosque" to R.string.base_tema_bosque,
    "neon" to R.string.base_tema_neon,
    "cosmico" to R.string.base_tema_cosmico,
    "aurora" to R.string.base_tema_aurora,
    "cereza" to R.string.base_tema_cereza,
    "eclipse" to R.string.base_tema_eclipse,
    "atardecer" to R.string.base_tema_atardecer,
    "volcan" to R.string.base_tema_volcan,
    "cobalto" to R.string.base_tema_cobalto,
    "pizarra" to R.string.base_tema_pizarra,
    "oliva" to R.string.base_tema_oliva,
    "terracota" to R.string.base_tema_terracota,
)

internal fun nombreTema(tema: TemaApp?): String {
    if (tema == null) return textoApp(R.string.base_idioma_sistema, "Sistema")
    val recurso = nombresTema[tema.id] ?: return tema.nombre
    return textoApp(recurso, tema.nombre)
}

internal fun nombreTamano(tamano: TamanoScramble): String = when (tamano) {
    TamanoScramble.PEQUENO -> textoApp(R.string.base_tamano_pequeno, "Pequeño")
    TamanoScramble.MEDIANO -> textoApp(R.string.base_tamano_mediano, "Mediano")
    TamanoScramble.GRANDE -> textoApp(R.string.base_tamano_grande, "Grande")
}

private val nombresFuente = mapOf(
    "Predeterminado" to R.string.base_font_predeterminado,
    "Sans Moderna" to R.string.base_font_sans_moderna,
    "Sans Ligera" to R.string.base_font_sans_ligera,
    "Sans Media" to R.string.base_font_sans_media,
    "Mono Negrita" to R.string.base_font_mono_negrita,
    "Geométrica Fuerte" to R.string.base_font_geometrica_fuerte,
    "Condensada" to R.string.base_font_condensada,
    "Avenir Media" to R.string.base_font_avenir_media,
    "Avenir Compacta" to R.string.base_font_avenir_compacta,
    "Helvetica Fina" to R.string.base_font_helvetica_fina,
    "Mono Media" to R.string.base_font_mono_media,
    "Mono Seminegrita" to R.string.base_font_mono_seminegrita,
    "Menlo Negrita" to R.string.base_font_menlo_negrita,
    "Courier Negrita" to R.string.base_font_courier_negrita,
    "Typewriter Compacta" to R.string.base_font_typewriter_compacta,
    "Sans Limpia" to R.string.base_font_sans_limpia,
    "Sans Suave" to R.string.base_font_sans_suave,
)

internal fun nombreFuente(fuente: FuenteAjuste): String {
    val recurso = nombresFuente[fuente.nombre] ?: return fuente.nombre
    return textoApp(recurso, fuente.nombre)
}
