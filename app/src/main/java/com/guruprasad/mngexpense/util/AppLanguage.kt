package com.guruprasad.mngexpense.util

import android.app.Activity
import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.LocaleList
import androidx.core.content.edit
import java.util.Locale

/** A language the app can be shown in. [tag] is empty for "follow the phone". */
enum class Language(val tag: String, val nativeName: String?) {
    SYSTEM("", null),
    ENGLISH("en", "English"),
    MARATHI("mr", "मराठी"),
    HINDI("hi", "हिंदी");

    companion object {
        fun fromTag(tag: String?): Language =
            entries.firstOrNull { it != SYSTEM && tag != null && Locale.forLanguageTag(tag).language == it.tag } ?: SYSTEM
    }
}

/**
 * The app's own language, independent of the phone's.
 *
 * - **Android 13+**: Android's per-app language. It's also in the phone's Settings → Apps →
 *   MngExpense → Language, and Android applies it to the whole app (screens, notifications,
 *   widget) and recreates the screen by itself.
 * - **Android 7–12**: saved here and applied by hand: to each screen ([wrap], from
 *   attachBaseContext) and to the app's own resources ([applyToApp]), which notifications, the
 *   widget and background work use.
 *
 * Numbers are always written 1 2 3: Marathi would use Devanagari digits by default, which make
 * amounts harder to read and type. The "-u-nu-latn" extension asks for Latin digits.
 */
object AppLanguage {
    private const val PREFS = "language_prefs"
    private const val KEY_TAG = "tag"
    private const val LATIN_DIGITS = "-u-nu-latn"

    private val perAppLocales get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

    fun current(context: Context): Language =
        if (perAppLocales) {
            val locales = context.getSystemService(LocaleManager::class.java).applicationLocales
            if (locales.isEmpty) Language.SYSTEM else Language.fromTag(locales[0].toLanguageTag())
        } else {
            Language.fromTag(prefs(context).getString(KEY_TAG, null))
        }

    /** Switches the app to [language]; the screen is recreated in it. */
    fun set(activity: Activity, language: Language) {
        if (perAppLocales) {
            activity.getSystemService(LocaleManager::class.java).applicationLocales =
                if (language == Language.SYSTEM) LocaleList.getEmptyLocaleList()
                else LocaleList.forLanguageTags(language.tag + LATIN_DIGITS)
        } else {
            prefs(activity).edit { putString(KEY_TAG, language.tag) }
            applyToApp(activity.applicationContext)
            activity.recreate()
        }
    }

    /**
     * Android 13+: a language picked in the phone's Settings comes without the Latin-digits
     * extension; adds it (once — this recreates the screen). Call when the app starts.
     */
    fun ensureLatinDigits(context: Context) {
        if (!perAppLocales) return
        val manager = context.getSystemService(LocaleManager::class.java)
        val locales = manager.applicationLocales
        if (locales.isEmpty) return
        val tag = locales[0].toLanguageTag()
        if (!tag.contains("-u-")) manager.applicationLocales = LocaleList.forLanguageTags(tag + LATIN_DIGITS)
    }

    /** The locale chosen in the app, or null to follow the phone (Android 7–12 only). */
    private fun chosenLocale(context: Context): Locale? {
        if (perAppLocales) return null
        val language = current(context)
        return if (language == Language.SYSTEM) null else Locale.forLanguageTag(language.tag + LATIN_DIGITS)
    }

    /** Android 7–12: [base] in the chosen language, for Activity.attachBaseContext. */
    fun wrap(base: Context): Context {
        val locale = chosenLocale(base) ?: return base
        val config = Configuration(base.resources.configuration).apply { setLocales(LocaleList(locale)) }
        return base.createConfigurationContext(config)
    }

    /**
     * Android 7–12: puts the app's own resources (and the default locale, used for dates) in
     * the chosen language. Call at start, after a switch, and after any configuration change
     * (which resets them to the phone's language).
     */
    @Suppress("DEPRECATION") // the only way to change the application's own resources before Android 13
    fun applyToApp(app: Context) {
        if (perAppLocales) return
        val locale = chosenLocale(app) ?: systemLocale()
        Locale.setDefault(locale)
        val res = app.resources
        val config = Configuration(res.configuration).apply { setLocales(LocaleList(locale)) }
        res.updateConfiguration(config, res.displayMetrics)
    }

    private fun systemLocale(): Locale = android.content.res.Resources.getSystem().configuration.locales[0]

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
