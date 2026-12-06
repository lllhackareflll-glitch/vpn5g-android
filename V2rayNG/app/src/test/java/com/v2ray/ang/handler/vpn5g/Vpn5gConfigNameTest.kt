package com.v2ray.ang.handler.vpn5g

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * JVM tests for the app-side config-name rule (v1.1.41, item 5):
 * the same two deterministic forms as the server-side rule in
 * `publish-live-configs.py` (`pick_name()`): SHA-256 of the
 * URI-without-fragment, first byte (unsigned) mod 2.
 */
class Vpn5gConfigNameTest {

    @Test
    fun test_only_two_names_exist() {
        assertEquals(
            listOf("Telegram: VPN5G_IRBOT", "تلگرام | VPN5G_IRBOT"),
            Vpn5gConfigName.BOT_NAMES,
        )
    }

    @Test
    fun test_pick_name_matches_server_rule_vectors() {
        // Vectors computed independently (Python hashlib.sha256):
        // first byte 62 -> 0, 117 -> 1, 90 -> 0, 63 -> 1, 243 -> 1.
        assertEquals(
            "Telegram: VPN5G_IRBOT",
            Vpn5gConfigName.pickName("vless://abc123@1.2.3.4:443?security=tls"),
        )
        assertEquals(
            "تلگرام | VPN5G_IRBOT",
            Vpn5gConfigName.pickName("vmess://eyJhZGQiOiIxMC4wLjAuMSJ9"),
        )
        assertEquals(
            "Telegram: VPN5G_IRBOT",
            Vpn5gConfigName.pickName("trojan://pass@5.6.7.8:443"),
        )
        assertEquals(
            "تلگرام | VPN5G_IRBOT",
            Vpn5gConfigName.pickName("ss://YWVzLTI1Ni1nY206cGFzc0AxLjIuMy40OjgzODg"),
        )
    }

    @Test
    fun test_fragment_is_ignored() {
        // The fragment is the OLD name: the same server keeps its
        // label whatever fragment it arrived with.
        val bare = Vpn5gConfigName.pickName("vless://xyz@9.9.9.9:443?security=reality")
        val withFragment = Vpn5gConfigName.pickName(
            "vless://xyz@9.9.9.9:443?security=reality#OldName"
        )
        assertEquals(bare, withFragment)
        assertEquals("تلگرام | VPN5G_IRBOT", bare)
        assertEquals(
            "vless://xyz@9.9.9.9:443?security=reality",
            Vpn5gConfigName.stripFragment(
                "vless://xyz@9.9.9.9:443?security=reality#OldName"
            ),
        )
    }

    @Test
    fun test_pick_name_is_deterministic_and_mixed() {
        val names = (1..50).map { i ->
            Vpn5gConfigName.pickName("vless://user$i@10.0.0.$i:443")
        }
        assertTrue(names.all { it in Vpn5gConfigName.BOT_NAMES })
        assertTrue(names.contains("Telegram: VPN5G_IRBOT"))
        assertTrue(names.contains("تلگرام | VPN5G_IRBOT"))
        assertEquals(
            names,
            (1..50).map { i ->
                Vpn5gConfigName.pickName("vless://user$i@10.0.0.$i:443")
            },
        )
    }
}
