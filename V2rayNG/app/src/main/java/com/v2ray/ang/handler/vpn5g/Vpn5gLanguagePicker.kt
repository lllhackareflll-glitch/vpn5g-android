package com.v2ray.ang.handler.vpn5g

import com.v2ray.ang.enums.Language

/**
 * First-launch language picker (v1.1.41, item 11a).
 *
 * On first startup (no language ever chosen) the app shows a language
 * selection screen FIRST; only after the user picks does the app open,
 * in that language. The choice is remembered in the existing MMKV
 * `PREF_LANGUAGE` store, so it is asked once.
 *
 * The picker lists exactly the languages the app actually ships
 * COMPLETE (item 11b): Persian, English, Azerbaijani. The other
 * locales in resources are half-translated (they lack the 468 vpn5g
 * strings) and are NOT offered — a half-translated language is never
 * presented as a choice.
 *
 * Pure, JVM-tested.
 */
object Vpn5gLanguagePicker {

    /** Locales the picker offers: exactly the complete ones. */
    val OFFERED_LANGUAGES = listOf(
        Language.PERSIAN,
        Language.ENGLISH,
        Language.AZERBAIJANI,
    )

    /** Default suggestion for this user base. */
    val DEFAULT_SUGGESTION: Language = Language.PERSIAN

    /** True on first launch: no language ever chosen (PREF_LANGUAGE missing). */
    fun isFirstLaunch(storedCode: String?): Boolean = storedCode == null

    /**
     * True when the picker must show (v1.1.42, item 6): only when no
     * language was ever CHOSEN. The gate reads the dedicated
     * `KEY_LANGUAGE_CHOSEN` flag, NOT PREF_LANGUAGE — AppLocaleManager's
     * migration pre-writes PREF_LANGUAGE = "fa" on a fresh install, so
     * `isFirstLaunch` above can never be true at launch time. Pure,
     * JVM-tested.
     */
    fun shouldShowPicker(languageChosen: Boolean): Boolean = !languageChosen

    /** True when [code] is a language the picker may offer. */
    fun isOffered(code: String): Boolean =
        OFFERED_LANGUAGES.any { it.code == code }
}
