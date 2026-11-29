package com.example.localization

import android.content.Context
import android.content.res.Configuration
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.example.R
import java.util.Locale

enum class AppLanguage(
    val code: String,
    @param:StringRes val labelRes: Int,
    val badge: String
) {
    SYSTEM("system", R.string.lang_system, "AUTO"),
    ENGLISH("en", R.string.lang_en, "EN"),
    ITALIAN("it", R.string.lang_it, "IT"),
    SPANISH("es", R.string.lang_es, "ES"),
    FRENCH("fr", R.string.lang_fr, "FR"),
    GERMAN("de", R.string.lang_de, "DE");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: SYSTEM
    }
}

val LocalLocalizedContext = compositionLocalOf<Context?> { null }

fun Context.withAppLanguage(language: AppLanguage): Context {
    if (language == AppLanguage.SYSTEM) return this
    val locale = Locale.forLanguageTag(language.code)
    val config = Configuration(resources.configuration)
    config.setLocale(locale)
    return createConfigurationContext(config)
}

@Composable
fun tr(@StringRes id: Int, vararg formatArgs: Any): String {
    val ctx = LocalLocalizedContext.current ?: LocalContext.current
    return remember(ctx, id, *formatArgs) {
        if (formatArgs.isEmpty()) {
            ctx.getString(id)
        } else {
            ctx.getString(id, *formatArgs)
        }
    }
}
