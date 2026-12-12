package org.example.project.platform

import android.content.Context
import android.content.res.Configuration
import android.os.LocaleList
import androidx.annotation.StringRes
import org.example.project.model.AjustesConfig
import org.example.project.model.IdiomaAjuste
import java.util.Locale

/** Applies the persisted language while leaving system language changes to Android. */
fun contextoConIdioma(context: Context): Context {
    val id = context.getSharedPreferences(NOMBRE_PREFERENCIAS, Context.MODE_PRIVATE)
        .getString(AjustesConfig.KEY_IDIOMA, null)
    val tag = IdiomaAjuste.fromId(id).languageTag ?: return context
    val configuration = Configuration()
    val preferido = Locale.forLanguageTag(tag)
    val regional = context.resources.configuration.locales[0]?.takeIf {
        preferido.country.isEmpty() && preferido.script.isEmpty() && it.language == preferido.language
    }
    configuration.setLocales(LocaleList(regional ?: preferido))
    return context.createConfigurationContext(configuration)
}

/** Resolves the current persisted language for ViewModels without holding an Activity. */
fun textoApp(@StringRes id: Int, fallback: String, vararg args: Any): String {
    val context = AndroidPlatformContext.contextOrNull()
    if (context == null) return if (args.isEmpty()) fallback else String.format(fallback, *args)
    val resources = contextoConIdioma(context).resources
    return if (args.isEmpty()) resources.getString(id) else resources.getString(id, *args)
}
