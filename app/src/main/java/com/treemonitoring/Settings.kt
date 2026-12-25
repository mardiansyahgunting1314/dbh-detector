package com.treemonitoring

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

/** The choices the app remembers, and which data was last saved outside it. */
class Settings(context: Context) {
    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    var introSeen: Boolean
        get() = prefs.getBoolean("intro_seen", false)
        set(v) = prefs.edit().putBoolean("intro_seen", v).apply()

    /** "in" or "en"; null follows the phone. */
    var language: String?
        get() = prefs.getString("language", null)
        set(v) = prefs.edit().putString("language", v).apply()

    /** The fingerprint of the trees in the last checked export, and that file's name. */
    var exportMark: String?
        get() = prefs.getString("export_mark", null)
        set(v) = prefs.edit().putString("export_mark", v).apply()

    var exportFile: String?
        get() = prefs.getString("export_file", null)
        set(v) = prefs.edit().putString("export_file", v).apply()
}

/** The same context, in the language chosen in the app. */
fun Context.inChosenLanguage(): Context {
    val chosen = Settings(this).language ?: return this
    // Font scale 0 means "not set", so the phone's text size stays.
    val change = Configuration().apply { fontScale = 0f; setLocale(Locale(chosen)) }
    return createConfigurationContext(change)
}
