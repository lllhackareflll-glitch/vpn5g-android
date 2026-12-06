package com.v2ray.ang.handler.vpn5g

import java.io.File
import java.util.Locale
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * JVM tests for the startup-screen format-string crash (v1.1.41,
 * item 9, release-blocker): `"%1$d%"` throws
 * UnknownFormatConversionException at runtime. Every string in
 * every offered locale that carries a format specifier is formatted
 * here with sample args, so this class of crash can never ship
 * again. Only strings WITH a specifier are formatted — a bare
 * literal percent in a label that is never passed args is not a
 * format string and is not exercised.
 *
 * Limitation: sample args are chosen by specifier type (%d -> Int,
 * %s -> String, %f -> Double), so this catches malformed specifiers
 * (the 1.1.40 crash), not a wrong-typed arg at a production call
 * site.
 */
class Vpn5gFormatStringsTest {

    private val locales = listOf("values", "values-fa", "values-en", "values-az")

    private fun stringsFile(locale: String): File {
        val candidates = listOf(
            "app/src/main/res/$locale/strings.xml",
            "V2rayNG/app/src/main/res/$locale/strings.xml",
            "src/main/res/$locale/strings.xml",
        )
        val found = candidates.map { File(it) }.firstOrNull { it.isFile }
        requireNotNull(found) {
            "$locale strings.xml not found (tried ${candidates.joinToString()})"
        }
        return found
    }

    private fun unescapeXml(value: String): String =
        value
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&apos;", "'")
            .replace("\\'", "'")
            .replace("\\\"", "\"")

    /** Sample args for one string value, by specifier type. */
    private fun sampleArgs(value: String): Array<Any>? {
        val specifier = Regex("%(?:(\\d+)\\$)?([dsf])")
        val matches = specifier.findAll(value).toList()
        if (matches.isEmpty()) return null
        val args = mutableListOf<Any>()
        for (match in matches) {
            val index = match.groupValues[1].toIntOrNull()
            val conversion = match.groupValues[2]
            val sample: Any = when (conversion) {
                "d" -> 42
                "f" -> 1.5
                else -> "x"
            }
            if (index != null) {
                while (args.size < index) args.add("x")
                args[index - 1] = sample
            } else {
                args.add(sample)
            }
        }
        return args.toTypedArray()
    }

    @Test
    fun test_every_format_string_formats_in_every_locale() {
        for (locale in locales) {
            val xml = stringsFile(locale).readText()
            val string = Regex(
                "<string name=\"([^\"]+)\">(.*?)</string>",
                RegexOption.DOT_MATCHES_ALL,
            )
            var formatted = 0
            for (match in string.findAll(xml)) {
                val name = match.groupValues[1]
                val value = unescapeXml(match.groupValues[2])
                val args = sampleArgs(value) ?: continue
                formatted++
                try {
                    String.format(Locale.ROOT, value, *args)
                } catch (e: Exception) {
                    throw AssertionError(
                        "$locale:$name formats as \"$value\" with args " +
                            args.joinToString() + " but threw: $e",
                        e,
                    )
                }
            }
            assertTrue(formatted > 0, "no format strings found in $locale")
        }
    }

    @Test
    fun test_startup_percent_formats_in_every_locale() {
        // The exact 1.1.40 crash: vpn5g_startup_percent with an Int.
        for (locale in locales) {
            val xml = stringsFile(locale).readText()
            val value = Regex("<string name=\"vpn5g_startup_percent\">(.*?)</string>")
                .find(xml)?.groupValues?.get(1)
                ?: error("vpn5g_startup_percent missing in $locale")
            String.format(Locale.ROOT, unescapeXml(value), 42)
        }
    }
}
