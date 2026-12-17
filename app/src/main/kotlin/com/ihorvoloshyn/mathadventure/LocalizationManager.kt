package com.ihorvoloshyn.mathadventure

import android.content.Context
import org.json.JSONObject
import java.util.Locale
import java.util.IllegalFormatException

/**
 * Offline localization catalog and diagnostics.
 *
 * The catalog is the source of normal UI/game text. Embedded English values are
 * an emergency-only fallback so a missing or damaged asset cannot block startup.
 */
object LocalizationManager {
    private const val ASSET_PATH = "localization/localization.json"
    private const val PREFS = "math_adventure_localization_diagnostics"
    private const val DIAGNOSTICS_KEY = "aggregated_events"
    private const val MAX_DIAGNOSTIC_KEYS = 100
    private const val CATALOG_VERSION = "1"
    private val APP_VERSION = BuildConfig.VERSION_NAME

    private lateinit var appContext: Context
    private var catalog: JSONObject? = null
    private var catalogLoadFailed = false
    private val sessionEvents = mutableSetOf<String>()

    private val emergencyEnglish = mapOf(
        "ui.app_name" to "Math Adventure",
        "ui.language_name_en" to "English",
        "ui.language_name_pl" to "Polski",
        "ui.language_name_uk" to "Українська",
        "ui.language_picker_title" to "Choose language",
        "ui.reset_progress_button" to "↻ Reset",
        "ui.reset_progress_title" to "Reset all progress?",
        "ui.reset_progress_message" to "This will erase completed locations, quests, learning mastery, statistics, XP, coins and inventory. Your selected language will stay unchanged. This cannot be undone.",
        "ui.reset_progress_confirm" to "Reset",
        "ui.language_button" to "Language: %1\$s",
        "ui.location_home" to "Home",
        "ui.location_village" to "Village",
        "ui.location_forest" to "Deep Forest",
        "ui.clearing_title" to "Monster Clearing",
        "ui.home_description" to "Quest: Travel to the village.",
        "ui.village_description" to "Quest: Travel from the village into the Deep Forest.",
        "ui.forest_description" to "Quest: Defeat the monster in the Deep Forest.",
        "ui.forest_cleared" to "The monster is defeated. The forest is open to explore.",
        "ui.go_village" to "→ Village",
        "ui.go_forest" to "→ Deep Forest",
        "ui.go_clearing" to "→ Monster Clearing",
        "ui.back_home" to "← Home",
        "ui.back_village" to "← Village",
        "ui.hearts" to "HEARTS  %1\$s",
        "ui.feedback_try_again" to "💡 Try again",
        "ui.feedback_incorrect" to "❌ Incorrect answer. Hearts left: %1\$d. The same task remains.",
        "ui.mastery_maximum" to "Maximum",
        "ui.mastery_medium" to "Medium",
        "ui.mastery_minimum" to "Minimum",
        "ui.task_solved_maximum" to "★★★  TASK SOLVED\nMaximum",
        "ui.task_solved_medium" to "★★☆  TASK SOLVED\nMedium",
        "ui.task_solved_minimum" to "★☆☆  TASK SOLVED\nMinimum",
        "ui.victory_title" to "Victory!",
        "ui.victory_message" to "Task solved in %1\$d attempt(s). Mastery: %2\$s.",
        "ui.return_to_location" to "↩ Return to location",
        "ui.defeat_title" to "Battle lost",
        "ui.defeat_message" to "All 3 hearts are lost. The quest is not complete — you can try the clearing again.",
        "ui.cancel" to "Cancel",
        "ui.localization_diagnostics_title" to "Localization diagnostics",
        "ui.copy" to "Copy",
        "ui.close" to "Close"
    )

    @Synchronized
    fun initialize(context: Context) {
        if (::appContext.isInitialized) return
        appContext = context.applicationContext
        try {
            val raw = appContext.assets.open(ASSET_PATH).bufferedReader(Charsets.UTF_8).use { it.readText() }
            catalog = JSONObject(raw)
            val version = catalog?.optInt("schemaVersion", -1) ?: -1
            if (version != 1) throw IllegalStateException("Unsupported localization schema version: $version")
        } catch (_: Exception) {
            catalogLoadFailed = true
            record("LOCALIZATION_CATALOG_LOAD_ERROR", ASSET_PATH, AppLocale.currentCode(appContext), "en")
        }
    }

    fun text(key: String, vararg args: Any?): String {
        if (!::appContext.isInitialized) {
            throw IllegalStateException("LocalizationManager.initialize(context) must be called before text()")
        }
        val requestedLocale = AppLocale.currentCode(appContext)
        val leaf = findLeaf(key)
        val selected = leaf?.optString(requestedLocale)?.takeIf { it.isNotBlank() && it != "null" }
        val english = leaf?.optString("en")?.takeIf { it.isNotBlank() && it != "null" }
        if (leaf != null && english == null) {
            record("LOCALIZATION_MISSING_DEFAULT", key, requestedLocale, "en")
        }

        val template = when {
            selected != null -> selected
            requestedLocale != "en" && english != null -> {
                record("LOCALIZATION_FALLBACK", key, requestedLocale, "en")
                english
            }
            leaf == null -> {
                if (!catalogLoadFailed) record("LOCALIZATION_MISSING_KEY", key, requestedLocale, "en")
                emergencyEnglish[key] ?: "Text unavailable"
            }
            else -> {
                record("LOCALIZATION_MISSING_DEFAULT", key, requestedLocale, "en")
                emergencyEnglish[key] ?: "Text unavailable"
            }
        }

        if (args.isEmpty()) return template
        return try {
            String.format(Locale.forLanguageTag(if (selected != null) requestedLocale else "en"), template, *args)
        } catch (_: IllegalFormatException) {
            record("LOCALIZATION_FORMAT_ERROR", key, requestedLocale, if (selected != null) requestedLocale else "en")
            template
        }
    }

    private fun findLeaf(key: String): JSONObject? {
        if (catalog == null) return null
        val parts = key.split('.')
        var node = catalog
        for (part in parts) {
            node = node?.optJSONObject(part) ?: return null
        }
        return node
    }

    @Synchronized
    private fun record(event: String, key: String, requested: String, actual: String) {
        if (!::appContext.isInitialized) return
        val identity = listOf(event, key, requested, actual, APP_VERSION, CATALOG_VERSION).joinToString("|")
        if (!sessionEvents.add(identity)) return

        val prefs = appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val stored = try { JSONObject(prefs.getString(DIAGNOSTICS_KEY, "{}") ?: "{}") } catch (_: Exception) { JSONObject() }
        val existing = stored.optJSONObject(identity) ?: JSONObject().apply {
            put("event", event)
            put("key", key)
            put("requested_locale", requested)
            put("actual_locale", actual)
            put("app_version", APP_VERSION)
            put("catalog_version", CATALOG_VERSION)
            put("count", 0)
        }
        existing.put("count", existing.optInt("count", 0) + 1)
        stored.put(identity, existing)
        while (stored.length() > MAX_DIAGNOSTIC_KEYS) {
            val oldest = stored.keys().asSequence().firstOrNull() ?: break
            stored.remove(oldest)
        }
        prefs.edit().putString(DIAGNOSTICS_KEY, stored.toString()).apply()
    }

    fun diagnosticsSummary(): String {
        if (!::appContext.isInitialized) return "Localization diagnostics are not initialized."
        val stored = try {
            JSONObject(appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getString(DIAGNOSTICS_KEY, "{}") ?: "{}")
        } catch (_: Exception) { JSONObject() }
        if (stored.length() == 0) return "No localization diagnostics recorded."
        return stored.keys().asSequence().mapNotNull { key ->
            stored.optJSONObject(key)?.let { event ->
                "${event.optString("event")}: ${event.optString("key")} " +
                    "(${event.optString("requested_locale")} → ${event.optString("actual_locale")}), " +
                    "count=${event.optInt("count")}"
            }
        }.joinToString("\n")
    }
}
