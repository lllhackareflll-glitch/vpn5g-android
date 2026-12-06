package com.v2ray.ang.handler.vpn5g

import java.security.MessageDigest

/**
 * App-side config-name rule (v1.1.41, item 5).
 *
 * No name except the user's own bot may appear on a config. The two
 * deterministic forms, exactly as the server-side rule in
 * `publish-live-configs.py` (`pick_name()`):
 *
 *  - "Telegram: VPN5G_IRBOT" (note the SPACE before the colon)
 *  - "تلگرام | VPN5G_IRBOT"
 *
 * The form is picked by SHA-256 of the URI-without-fragment, first byte
 * (unsigned) mod 2 — the same rule as the live list, so the same config
 * gets the same name in the app as on the server. (The Windows app uses
 * SHA-1 first-byte parity for the same two forms and may disagree
 * per-config; Android matches the server-side SHA-256 rule.)
 *
 * The app parses URIs into profiles, so the remark IS the name: the
 * caller sets `profile.remarks = pickName(uri)` after deriving the
 * country from the RAW remark first (see `Vpn5gSync`). No URI-text
 * rewriting is needed app-side — the rebuilt URI takes the remark as
 * its fragment/`ps`, exactly like the server-side neutralised URI.
 *
 * Pure, JVM-tested.
 */
object Vpn5gConfigName {

    /** The only two names a config may carry. */
    val BOT_NAMES = listOf("Telegram: VPN5G_IRBOT", "تلگرام | VPN5G_IRBOT")

    /** URI without its `#fragment` (the fragment is the old name). */
    fun stripFragment(uri: String): String = uri.substringBefore("#")

    /**
     * Deterministic name for [uri]: SHA-256 of the URI-without-fragment,
     * first byte (unsigned) mod 2. The same server keeps its label
     * across refreshes; the pool mixes ~50/50.
     */
    fun pickName(uri: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(stripFragment(uri).toByteArray(Charsets.UTF_8))
        val firstByte = digest[0].toInt() and 0xFF
        return BOT_NAMES[firstByte % BOT_NAMES.size]
    }
}
