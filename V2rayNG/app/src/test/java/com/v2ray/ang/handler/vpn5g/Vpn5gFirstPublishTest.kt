package com.v2ray.ang.handler.vpn5g

import com.v2ray.ang.dto.entities.ProfileItem
import com.v2ray.ang.enums.EConfigType
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** JVM tests for the v1.1.40 publish-first list (pure Kotlin). */
class Vpn5gFirstPublishTest {

    private fun profile(
        host: String,
        port: String = "443",
        password: String = "pw",
        country: String = "US",
    ) = ProfileItem(
        configType = EConfigType.VLESS,
        server = host,
        serverPort = port,
        password = password,
        method = null,
        flow = null,
        network = "tcp",
        path = null,
        serviceName = null,
        security = "tls",
        sni = "example.com",
        insecure = null,
        pinnedCA256 = null,
        publicKey = null,
        shortId = null,
    ).also { it.country = country }

    private fun key(profile: ProfileItem) =
        Vpn5gServerValidator.dedupeKey(profile)

    private fun resultKeys(result: List<Triple<ProfileItem, Long, String>>) =
        result.map { (profile, _, _) -> key(profile) }

    private fun resultDelay(
        result: List<Triple<ProfileItem, Long, String>>,
        profile: ProfileItem,
    ) = result.first { (p, _, _) -> key(p) == key(profile) }.second

    @Test
    fun test_new_candidates_enter_unmeasured() {
        // Fetched candidates the store does not know yet enter with
        // delay 0 — shown with "—", never free, never auto-picked.
        val freshA = profile("1.1.1.1")
        val freshB = profile("2.2.2.2")
        val result = Vpn5gSync.firstPublishList(
            unique = listOf(freshA, freshB),
            stored = emptyMap(),
        )
        assertEquals(2, result.size)
        assertEquals(listOf(key(freshA), key(freshB)), resultKeys(result))
        assertEquals(0L, resultDelay(result, freshA))
        assertEquals(0L, resultDelay(result, freshB))
    }

    @Test
    fun test_stored_candidate_keeps_stored_delay() {
        // A fetched candidate already in the store keeps its stored
        // delay — the fresh fetch must NOT reset it to 0.
        val storedA = profile("1.1.1.1")
        val stored = mapOf(key(storedA) to (storedA to 200L))
        val freshA = profile("1.1.1.1")
        val result = Vpn5gSync.firstPublishList(
            unique = listOf(freshA),
            stored = stored,
        )
        assertEquals(1, result.size)
        assertEquals(200L, resultDelay(result, freshA))
    }

    @Test
    fun test_stored_dead_never_revived() {
        // A stored server whose delay was withdrawn to -1 (real-probe
        // failure) stays out even when this round's fetch returns it.
        val storedDead = profile("1.1.1.1")
        val stored = mapOf(key(storedDead) to (storedDead to -1L))
        val freshDead = profile("1.1.1.1")
        val result = Vpn5gSync.firstPublishList(
            unique = listOf(freshDead),
            stored = stored,
        )
        assertTrue(result.isEmpty())
    }

    @Test
    fun test_stored_servers_absent_from_fetch_are_kept() {
        // The user's case: the fetch returned 2 new servers, the store
        // holds 3 older ones — the first publish shows all 5.
        val storedA = profile("1.1.1.1")
        val storedB = profile("2.2.2.2")
        val storedC = profile("3.3.3.3")
        val stored = mapOf(
            key(storedA) to (storedA to 100L),
            key(storedB) to (storedB to 200L),
            key(storedC) to (storedC to 300L),
        )
        val freshD = profile("4.4.4.4")
        val freshE = profile("5.5.5.5")
        val result = Vpn5gSync.firstPublishList(
            unique = listOf(freshD, freshE),
            stored = stored,
        )
        assertEquals(5, result.size)
        assertEquals(
            setOf(
                key(storedA), key(storedB), key(storedC),
                key(freshD), key(freshE),
            ),
            resultKeys(result).toSet(),
        )
        assertEquals(100L, resultDelay(result, storedA))
        assertEquals(0L, resultDelay(result, freshD))
    }

    @Test
    fun test_empty_fetch_keeps_all_stored() {
        val storedA = profile("1.1.1.1")
        val storedB = profile("2.2.2.2")
        val stored = mapOf(
            key(storedA) to (storedA to 100L),
            key(storedB) to (storedB to 200L),
        )
        val result = Vpn5gSync.firstPublishList(
            unique = emptyList(),
            stored = stored,
        )
        assertEquals(listOf(key(storedA), key(storedB)), resultKeys(result))
    }

    @Test
    fun test_empty_stored_all_new_unmeasured() {
        val freshA = profile("1.1.1.1")
        val freshB = profile("2.2.2.2")
        val result = Vpn5gSync.firstPublishList(
            unique = listOf(freshA, freshB),
            stored = emptyMap(),
        )
        assertEquals(2, result.size)
        assertTrue(result.all { (_, delay, _) -> delay == 0L })
    }

    @Test
    fun test_no_duplicate_keys() {
        val storedA = profile("1.1.1.1")
        val stored = mapOf(key(storedA) to (storedA to 500L))
        val freshA = profile("1.1.1.1")
        val freshB = profile("2.2.2.2")
        val result = Vpn5gSync.firstPublishList(
            unique = listOf(freshA, freshB),
            stored = stored,
        )
        assertEquals(2, result.size)
        assertEquals(resultKeys(result).size, resultKeys(result).toSet().size)
        assertEquals(500L, resultDelay(result, freshA))
        assertEquals(0L, resultDelay(result, freshB))
    }

    @Test
    fun test_kept_entry_keeps_stored_country() {
        val storedA = profile("1.1.1.1", country = "DE")
        val stored = mapOf(key(storedA) to (storedA to 100L))
        val result = Vpn5gSync.firstPublishList(
            unique = emptyList(),
            stored = stored,
        )
        assertEquals(1, result.size)
        assertEquals("DE", result.single().third)
    }
}
