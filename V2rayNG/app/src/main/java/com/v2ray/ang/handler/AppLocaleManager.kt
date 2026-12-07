package com.v2ray.ang.handler

import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.app.LocaleManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.os.ConfigurationCompat
import com.v2ray.ang.AppConfig
import com.v2ray.ang.enums.Language

/**
 * Keeps the legacy in-app language preference synchronized with Android's per-app locale APIs.
 */
object AppLocaleManager {

    /**
     * Migrates the existing MMKV language preference and restores it before the first activity.
     */
    fun initialize(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Api33.prepareMigration(context)
        } else {
            initializeCompat(context)
        }
    }

    /**
     * Completes the one-time handoff after AppCompat has attached the activity context.
     */
    fun onActivityCreated(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Api33.completeMigration(context)
        } else {
            syncLegacyPreference(AppCompatDelegate.getApplicationLocales().get(0)?.toLanguageTag())
        }
    }

    /**
     * Applies a language selected in the app and lets AppCompat recreate the current activity.
     */
    fun setApplicationLanguage(languageCode: String) {
        val language = Language.fromCode(languageCode)
        persistLegacyPreference(language)
        AppCompatDelegate.setApplicationLocales(language.toLocaleList())
    }

    /**
     * Returns a context suitable for resource access outside AppCompatActivity.
     */
    fun localizedContext(context: Context): Context {
        val localizedContext = ContextCompat.getContextForLanguage(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU || localizedContext !== context) {
            return localizedContext
        }

        // During the one-time upgrade from the old picker, AppCompat has not written its locale
        // record yet. Use the still-current MMKV value for non-activity contexts on that launch.
        val language = storedLanguage()
        language.locale ?: return context
        val configuration = Configuration(context.resources.configuration)
        ConfigurationCompat.setLocales(configuration, language.toLocaleList())
        return context.createConfigurationContext(configuration)
    }

    private fun initializeCompat(context: Context) {
        val storedLocales = LocaleManagerCompat.getApplicationLocales(context)
        if (storedLocales.isEmpty) {
            // v1.1.42 (item 6): only a STORED preference is applied —
            // the defaulted language (storedLanguage() → PERSIAN when
            // missing) must never be persisted, or the first-launch
            // picker gate (which reads "was anything chosen") can never
            // fire. A fresh install leaves AppCompat locales untouched
            // until the user picks.
            val legacyLanguage = storedLanguageOrNull() ?: return
            if (legacyLanguage != Language.AUTO) {
                AppCompatDelegate.setApplicationLocales(legacyLanguage.toLocaleList())
            }
        } else {
            syncLegacyPreference(storedLocales.get(0)?.toLanguageTag())
        }
    }

    /**
     * Stored language (v1.1.22): the default is PERSIAN, not the
     * system locale — the app is Persian-first (Aref 2026-11-25).
     * An explicit "auto" choice is still honoured: only a MISSING
     * preference defaults to fa.
     */
    private fun storedLanguage(): Language = Language.fromCode(
        MmkvManager.decodeSettingsString(AppConfig.PREF_LANGUAGE) ?: Language.PERSIAN.code
    )

    /**
     * Stored language, or null when no preference was ever written
     * (v1.1.42, item 6): unlike [storedLanguage], this never defaults —
     * the migration must be able to tell "missing" from "chosen".
     */
    private fun storedLanguageOrNull(): Language? =
        MmkvManager.decodeSettingsString(AppConfig.PREF_LANGUAGE)
            ?.let { Language.fromCode(it) }

    private fun syncLegacyPreference(languageTag: String?) {
        // v1.1.42 (item 6): a missing framework/AppCompat locale means
        // "no user setting" — syncing it would persist "auto" and
        // destroy the first-launch picker's "nothing chosen" signal.
        if (languageTag.isNullOrBlank()) return
        persistLegacyPreference(Language.fromLanguageTag(languageTag))
    }

    private fun persistLegacyPreference(language: Language) {
        val current = MmkvManager.decodeSettingsString(AppConfig.PREF_LANGUAGE)
        if (current != language.code) {
            MmkvManager.encodeSettings(AppConfig.PREF_LANGUAGE, language.code)
            SettingsChangeManager.notifySettingChanged(AppConfig.PREF_LANGUAGE)
        }
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private object Api33 {
        fun prepareMigration(context: Context) {
            if (MmkvManager.decodeSettingsBool(AppConfig.PREF_APP_LOCALE_MIGRATED, false)) {
                return
            }

            val localeManager = context.getSystemService(LocaleManager::class.java)
            val applicationLocales = localeManager.applicationLocales
            if (!applicationLocales.isEmpty) {
                syncLegacyPreference(applicationLocales.get(0)?.toLanguageTag())
                return
            }

            // v1.1.42 (item 6): only a STORED preference is applied —
            // the defaulted language must never reach the framework
            // record, or completeMigration below would persist it.
            val legacyLanguage = storedLanguageOrNull() ?: return
            if (legacyLanguage != Language.AUTO) {
                // Make application and service contexts correct even before the first activity.
                localeManager.applicationLocales = android.os.LocaleList(
                    requireNotNull(legacyLanguage.locale)
                )
            }
        }

        fun completeMigration(context: Context) {
            val localeManager = context.getSystemService(LocaleManager::class.java)
            if (!MmkvManager.decodeSettingsBool(AppConfig.PREF_APP_LOCALE_MIGRATED, false)) {
                val frameworkTag = localeManager.applicationLocales.get(0)?.toLanguageTag()
                val frameworkLanguage = Language.fromLanguageTag(frameworkTag)
                val stored = MmkvManager.decodeSettingsString(AppConfig.PREF_LANGUAGE)
                val language = frameworkLanguage.takeUnless { it == Language.AUTO }
                    ?: stored?.let { Language.fromCode(it) }
                    ?: storedLanguage()

                // Android's migration guidance requires this one-time AppCompat handoff after
                // Activity.onCreate(), including on Android 13 and newer.
                AppCompatDelegate.setApplicationLocales(language.toLocaleList())
                // v1.1.42 (item 6): persist only when a real choice
                // exists — a stored preference or a non-AUTO framework
                // locale. Persisting the defaulted fallback would
                // destroy the first-launch picker's signal.
                if (stored != null || frameworkLanguage != Language.AUTO) {
                    persistLegacyPreference(language)
                }
                MmkvManager.encodeSettings(AppConfig.PREF_APP_LOCALE_MIGRATED, true)
                return
            }

            syncLegacyPreference(localeManager.applicationLocales.get(0)?.toLanguageTag())
        }
    }
}
