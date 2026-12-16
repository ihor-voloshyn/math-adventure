package com.ihorvoloshyn.mathadventure

import android.content.Context
import android.content.res.Configuration
import java.text.Collator
import java.util.Locale

/**
 * Presentation-only locale selection. The selected language is stored separately
 * from all game and learning progress stores.
 */
object AppLocale {
    private const val PREFERENCES = "math_adventure_settings"
    private const val LANGUAGE_KEY = "app_language"

    data class SupportedLanguage(val code: String, val displayName: String)

    private val languages = listOf(
        SupportedLanguage("en", "English"),
        SupportedLanguage("pl", "Polski"),
        SupportedLanguage("uk", "Українська")
    )

    fun wrap(context: Context): Context {
        val preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
        val saved = preferences.getString(LANGUAGE_KEY, null)
        val selected = saved ?: supportedDeviceLanguage(context).also {
            preferences.edit().putString(LANGUAGE_KEY, it).apply()
        }
        val locale = Locale.forLanguageTag(if (selected in languages.map { it.code }) selected else "en")
        Locale.setDefault(locale)
        val configuration = Configuration(context.resources.configuration)
        configuration.setLocale(locale)
        configuration.setLayoutDirection(locale)
        return context.createConfigurationContext(configuration)
    }

    fun currentCode(context: Context): String =
        context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
            .getString(LANGUAGE_KEY, supportedDeviceLanguage(context))
            ?.takeIf { code -> languages.any { it.code == code } } ?: "en"

    fun setLanguage(context: Context, code: String) {
        require(languages.any { it.code == code }) { "Unsupported application language: $code" }
        context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
            .edit()
            .putString(LANGUAGE_KEY, code)
            .apply()
    }

    fun available(context: Context): List<SupportedLanguage> {
        val nameKeys = mapOf(
            "en" to "ui.language_name_en",
            "pl" to "ui.language_name_pl",
            "uk" to "ui.language_name_uk"
        )
        val displayLanguages = languages.map { language ->
            val localizedName = runCatching {
                LocalizationManager.text(nameKeys.getValue(language.code))
            }.getOrDefault(language.displayName)
            language.copy(displayName = localizedName)
        }
        val collator = Collator.getInstance(Locale.forLanguageTag(currentCode(context)))
        return displayLanguages.sortedWith { left, right ->
            val byName = collator.compare(left.displayName, right.displayName)
            if (byName != 0) byName else left.code.compareTo(right.code)
        }
    }

    private fun supportedDeviceLanguage(context: Context): String {
        val deviceLanguage = context.resources.configuration.locales[0]?.language
        return languages.firstOrNull { it.code == deviceLanguage }?.code ?: "en"
    }
}
