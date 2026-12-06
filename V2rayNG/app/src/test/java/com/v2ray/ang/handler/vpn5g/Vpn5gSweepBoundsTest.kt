package com.v2ray.ang.handler.vpn5g

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * JVM tests for the smart battery bounds (v1.1.41, item 10):
 * battery savings come from eliminating REDUNDANT re-scans — never
 * from shrinking the pool. While the tunnel is up and healthy only
 * the small standby queue gets re-checked, and only as needed.
 */
class Vpn5gSweepBoundsTest {

    @Test
    fun test_tunnel_down_never_probes() {
        assertEquals(
            Vpn5gSweepBounds.StandbyProbeDecision.SKIP_TUNNEL_DOWN,
            Vpn5gSweepBounds.shouldProbeStandby(
                tunnelUp = false, queueSize = 0, queueFresh = false,
                lastProbeMs = 0L, nowMs = 1_000_000L,
            ),
        )
    }

    @Test
    fun test_full_fresh_queue_is_never_remeasured() {
        assertEquals(
            Vpn5gSweepBounds.StandbyProbeDecision.SKIP_HEALTHY_QUEUE_FULL,
            Vpn5gSweepBounds.shouldProbeStandby(
                tunnelUp = true, queueSize = Vpn5gConstants.STANDBY_QUEUE_SIZE,
                queueFresh = true, lastProbeMs = 0L, nowMs = 1_000_000L,
            ),
        )
    }

    @Test
    fun test_too_soon_waits_for_the_interval() {
        assertEquals(
            Vpn5gSweepBounds.StandbyProbeDecision.SKIP_TOO_SOON,
            Vpn5gSweepBounds.shouldProbeStandby(
                tunnelUp = true, queueSize = 0, queueFresh = false,
                lastProbeMs = 1_000L, nowMs = 1_000L + 60_000L,
            ),
        )
    }

    @Test
    fun test_empty_queue_probes_after_the_interval() {
        assertEquals(
            Vpn5gSweepBounds.StandbyProbeDecision.PROBE,
            Vpn5gSweepBounds.shouldProbeStandby(
                tunnelUp = true, queueSize = 0, queueFresh = false,
                lastProbeMs = 0L, nowMs = Vpn5gSweepBounds.STANDBY_PROBE_INTERVAL_MS + 1L,
            ),
        )
    }

    @Test
    fun test_stale_queue_probes_after_the_interval() {
        assertEquals(
            Vpn5gSweepBounds.StandbyProbeDecision.PROBE,
            Vpn5gSweepBounds.shouldProbeStandby(
                tunnelUp = true, queueSize = Vpn5gConstants.STANDBY_QUEUE_SIZE,
                queueFresh = false, lastProbeMs = 0L,
                nowMs = Vpn5gSweepBounds.STANDBY_PROBE_INTERVAL_MS + 1L,
            ),
        )
    }

    @Test
    fun test_bounds_are_the_spec_values() {
        assertEquals(120_000L, Vpn5gSweepBounds.STANDBY_PROBE_INTERVAL_MS)
        assertEquals(150, Vpn5gSweepBounds.AUTO_REFRESH_PING_SAMPLE)
        assertEquals(300, Vpn5gSweepBounds.SWEEP_MAX_CANDIDATES)
    }

    @Test
    fun test_bounded_sweep_never_shrinks_the_pool() {
        // The 1.1.39 no-shrink rule, applied to the bounded sweep:
        // a round that only measured a SUBSET of the pool may only
        // remove guids it actually pinged-and-found-dead. Servers it
        // never reached keep their stored delay and stay in the pool.
        val plan = Vpn5gSync.planSweepApply(
            measured = mapOf("guid-a" to 120L, "guid-b" to -1L),
            currentGuids = setOf("guid-a", "guid-b", "guid-unmeasured-1", "guid-unmeasured-2"),
            protectedGuid = null,
            realPingGuids = emptySet(),
        )
        assertEquals(listOf("guid-b"), plan.guidsToRemove)
        assertTrue(
            "guid-unmeasured-1" !in plan.guidsToRemove &&
                "guid-unmeasured-2" !in plan.guidsToRemove,
        )
    }
}
