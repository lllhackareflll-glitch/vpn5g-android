package com.v2ray.ang.handler.vpn5g

import com.v2ray.ang.dto.entities.ProfileItem
import com.v2ray.ang.enums.EConfigType
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** JVM tests for the v1.1.39 no-shrink merge (pure Kotlin). */
class Vpn5gNoShrinkMergeTest {

    private fun profile(
        host: String,
        port: String = "443",
        password: String = "pw",
        country: String? = "US",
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
    fun test_partial_fetch_keeps_stored_servers() {
        // The user's case: a slow fetch measured 1 live server out of a
        // stored pool of 3 — the published list keeps all 3 stored ones.
        val storedA = profile("1.1.1.1")
        val storedB = profile("2.2.2.2")
        val storedC = profile("3.3.3.3")
        val stored = mapOf(
            key(storedA) to (storedA to 100L),
            key(storedB) to (storedB to 200L),
            key(storedC) to (storedC to 300L),
        )
        val liveD = profile("4.4.4.4")
        val result = Vpn5gSync.mergeKeptServers(
            live = listOf(Triple(liveD, 50L, "US")),
            stored = stored,
            droppedKeys = emptySet(),
        )
        assertEquals(4, result.size)
        assertEquals(
            setOf(key(storedA), key(storedB), key(storedC), key(liveD)),
            resultKeys(result).toSet(),
        )
        // Fresh first, kept after, stored delays preserved.
        assertEquals(key(liveD), resultKeys(result).first())
        assertEquals(100L, resultDelay(result, storedA))
        assertEquals(300L, resultDelay(result, storedC))
    }

    @Test
    fun test_proven_dead_this_round_drops() {
        val storedA = profile("1.1.1.1")
        val storedB = profile("2.2.2.2")
        val stored = mapOf(
            key(storedA) to (storedA to 100L),
            key(storedB) to (storedB to 200L),
        )
        val liveC = profile("3.3.3.3")
        val result = Vpn5gSync.mergeKeptServers(
            live = listOf(Triple(liveC, 50L, "US")),
            stored = stored,
            droppedKeys = setOf(key(storedB)),
        )
        assertEquals(listOf(key(liveC), key(storedA)), resultKeys(result))
    }

    @Test
    fun test_fresh_measurement_wins() {
        val storedA = profile("1.1.1.1")
        val stored = mapOf(key(storedA) to (storedA to 500L))
        val freshA = profile("1.1.1.1")
        val result = Vpn5gSync.mergeKeptServers(
            live = listOf(Triple(freshA, 80L, "US")),
            stored = stored,
            droppedKeys = emptySet(),
        )
        assertEquals(listOf(key(freshA)), resultKeys(result))
        assertEquals(80L, resultDelay(result, freshA))
    }

    @Test
    fun test_stored_dead_never_resurrected() {
        // A stored server whose delay was withdrawn to -1 (real-probe
        // failure) stays dead even when the round proved nothing new.
        val storedDead = profile("1.1.1.1")
        val stored = mapOf(key(storedDead) to (storedDead to -1L))
        val result = Vpn5gSync.mergeKeptServers(
            live = emptyList(),
            stored = stored,
            droppedKeys = emptySet(),
        )
        assertTrue(result.isEmpty())
    }

    @Test
    fun test_new_live_servers_merge_in() {
        val liveA = profile("1.1.1.1")
        val liveB = profile("2.2.2.2")
        val result = Vpn5gSync.mergeKeptServers(
            live = listOf(Triple(liveA, 50L, "US"), Triple(liveB, 60L, "DE")),
            stored = emptyMap(),
            droppedKeys = emptySet(),
        )
        assertEquals(listOf(key(liveA), key(liveB)), resultKeys(result))
    }

    @Test
    fun test_empty_live_keeps_all_stored() {
        val storedA = profile("1.1.1.1")
        val storedB = profile("2.2.2.2")
        val stored = mapOf(
            key(storedA) to (storedA to 100L),
            key(storedB) to (storedB to 200L),
        )
        val result = Vpn5gSync.mergeKeptServers(
            live = emptyList(),
            stored = stored,
            droppedKeys = emptySet(),
        )
        assertEquals(listOf(key(storedA), key(storedB)), resultKeys(result))
    }

    @Test
    fun test_no_duplicate_keys() {
        val storedA = profile("1.1.1.1")
        val storedB = profile("2.2.2.2")
        val stored = mapOf(
            key(storedA) to (storedA to 500L),
            key(storedB) to (storedB to 200L),
        )
        val freshA = profile("1.1.1.1")
        val result = Vpn5gSync.mergeKeptServers(
            live = listOf(Triple(freshA, 80L, "US")),
            stored = stored,
            droppedKeys = emptySet(),
        )
        assertEquals(2, result.size)
        assertEquals(resultKeys(result).size, resultKeys(result).toSet().size)
        assertEquals(80L, resultDelay(result, freshA))
        assertEquals(200L, resultDelay(result, storedB))
    }

    @Test
    fun test_kept_entry_keeps_stored_country() {
        val storedA = profile("1.1.1.1", country = "DE")
        val stored = mapOf(key(storedA) to (storedA to 100L))
        val result = Vpn5gSync.mergeKeptServers(
            live = emptyList(),
            stored = stored,
            droppedKeys = emptySet(),
        )
        assertEquals(1, result.size)
        assertEquals("DE", result.single().third)
    }
}
