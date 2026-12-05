package com.v2ray.ang.handler.vpn5g

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** JVM tests for the v1.1.40 background sweep apply plan (pure Kotlin). */
class Vpn5gBackgroundSweepTest {

    @Test
    fun test_live_guids_get_fresh_delays() {
        val plan = Vpn5gSync.planSweepApply(
            measured = mapOf("guid-a" to 120L, "guid-b" to 340L),
            currentGuids = setOf("guid-a", "guid-b"),
            protectedGuid = null,
            realPingGuids = emptySet(),
        )
        assertEquals(mapOf("guid-a" to 120L, "guid-b" to 340L), plan.delaysToWrite)
        assertTrue(plan.guidsToRemove.isEmpty())
    }

    @Test
    fun test_dead_guids_are_removed() {
        val plan = Vpn5gSync.planSweepApply(
            measured = mapOf("guid-a" to 120L, "guid-b" to -1L),
            currentGuids = setOf("guid-a", "guid-b"),
            protectedGuid = null,
            realPingGuids = emptySet(),
        )
        assertEquals(mapOf("guid-a" to 120L), plan.delaysToWrite)
        assertEquals(listOf("guid-b"), plan.guidsToRemove)
    }

    @Test
    fun test_protected_guid_never_removed_or_redelayed() {
        // The selected server while the VPN runs: the tunnel state is
        // the authority — the sweep never touches it, live or dead.
        val livePlan = Vpn5gSync.planSweepApply(
            measured = mapOf("guid-a" to 120L),
            currentGuids = setOf("guid-a"),
            protectedGuid = "guid-a",
            realPingGuids = emptySet(),
        )
        assertTrue(livePlan.delaysToWrite.isEmpty())
        assertTrue(livePlan.guidsToRemove.isEmpty())

        val deadPlan = Vpn5gSync.planSweepApply(
            measured = mapOf("guid-a" to -1L),
            currentGuids = setOf("guid-a"),
            protectedGuid = "guid-a",
            realPingGuids = emptySet(),
        )
        assertTrue(deadPlan.delaysToWrite.isEmpty())
        assertTrue(deadPlan.guidsToRemove.isEmpty())
    }

    @Test
    fun test_real_verified_guids_keep_real_delay() {
        // A live guid whose identity is real-verified keeps its REAL
        // delay — the sweep must not downgrade it to a TCP value.
        val plan = Vpn5gSync.planSweepApply(
            measured = mapOf("guid-a" to 120L, "guid-b" to 200L),
            currentGuids = setOf("guid-a", "guid-b"),
            protectedGuid = null,
            realPingGuids = setOf("guid-a"),
        )
        assertEquals(mapOf("guid-b" to 200L), plan.delaysToWrite)
        assertTrue(plan.guidsToRemove.isEmpty())
    }

    @Test
    fun test_guids_no_longer_in_store_are_skipped() {
        // A concurrent refresh may have republished meanwhile: guids
        // no longer in the store are neither written nor removed.
        val plan = Vpn5gSync.planSweepApply(
            measured = mapOf("guid-a" to 120L, "guid-gone" to -1L),
            currentGuids = setOf("guid-a"),
            protectedGuid = null,
            realPingGuids = emptySet(),
        )
        assertEquals(mapOf("guid-a" to 120L), plan.delaysToWrite)
        assertTrue(plan.guidsToRemove.isEmpty())
    }

    @Test
    fun test_empty_measured_map_is_empty_plan() {
        val plan = Vpn5gSync.planSweepApply(
            measured = emptyMap(),
            currentGuids = setOf("guid-a"),
            protectedGuid = null,
            realPingGuids = emptySet(),
        )
        assertTrue(plan.delaysToWrite.isEmpty())
        assertTrue(plan.guidsToRemove.isEmpty())
    }

    @Test
    fun test_real_verified_guid_failing_tcp_is_still_removed() {
        // Fresh evidence beats stale: a real-verified guid that now
        // fails TCP is removed (its real key stays in the set, inert
        // once the profile is gone).
        val plan = Vpn5gSync.planSweepApply(
            measured = mapOf("guid-a" to -1L),
            currentGuids = setOf("guid-a"),
            protectedGuid = null,
            realPingGuids = setOf("guid-a"),
        )
        assertTrue(plan.delaysToWrite.isEmpty())
        assertEquals(listOf("guid-a"), plan.guidsToRemove)
    }
}
