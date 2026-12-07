package com.v2ray.ang.handler.vpn5g

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * JVM tests for the first-launch language picker (v1.1.41, item 11):
 * asked once, offers exactly the complete locales, Persian is the
 * default suggestion, and no half-translated language is offered.
 */
class Vpn5gLanguagePickerTest {

    @Test
    fun test_first_launch_only_when_nothing_stored() {
        assertTrue(Vpn5gLanguagePicker.isFirstLaunch(null))
        assertFalse(Vpn5gLanguagePicker.isFirstLaunch("fa"))
        assertFalse(Vpn5gLanguagePicker.isFirstLaunch("en"))
        assertFalse(Vpn5gLanguagePicker.isFirstLaunch("auto"))
        assertFalse(Vpn5gLanguagePicker.isFirstLaunch(""))
    }

    @Test
    fun test_offered_languages_are_exactly_fa_en_az() {
        assertEquals(
            listOf("fa", "en", "az"),
            Vpn5gLanguagePicker.OFFERED_LANGUAGES.map { it.code },
        )
    }

    @Test
    fun test_half_translated_locales_are_not_offered() {
        for (code in listOf("ar", "bn", "bqi-rIR", "ru", "vi", "zh-rCN", "zh-rTW", "auto")) {
            assertFalse(Vpn5gLanguagePicker.isOffered(code), code)
        }
        for (code in listOf("fa", "en", "az")) {
            assertTrue(Vpn5gLanguagePicker.isOffered(code), code)
        }
    }

    @Test
    fun test_default_suggestion_is_persian() {
        assertEquals("fa", Vpn5gLanguagePicker.DEFAULT_SUGGESTION.code)
    }

    @Test
    fun test_picker_shows_only_when_nothing_chosen() {
        // v1.1.42 (item 6): the gate reads the dedicated "chosen" flag,
        // not PREF_LANGUAGE (which the locale migration pre-writes).
        assertTrue(Vpn5gLanguagePicker.shouldShowPicker(false))
        assertFalse(Vpn5gLanguagePicker.shouldShowPicker(true))
    }
}
