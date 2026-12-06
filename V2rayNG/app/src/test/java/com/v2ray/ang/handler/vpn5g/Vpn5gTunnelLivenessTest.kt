package com.v2ray.ang.handler.vpn5g

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * JVM tests for real-traffic tunnel liveness (v1.1.41, items 4 + 6,
 * governing rule): "connection is alive" means real traffic flows —
 * never the connected flag or the service merely running.
 */
class Vpn5gTunnelLivenessTest {

    private val failed = Vpn5gTunnelCheck.Verdict.FAILED
    private val unknown = Vpn5gTunnelCheck.Verdict.UNKNOWN
    private val verified = Vpn5gTunnelCheck.Verdict.VERIFIED

    @Test
    fun test_dead_tunnel_core_running_no_traffic_full_window() {
        assertEquals(
            Vpn5gTunnelLiveness.Verdict.DEAD,
            Vpn5gTunnelLiveness.verdict(
                coreRunning = true,
                connectionExpected = true,
                bytesInWindow = 0L,
                windowMs = Vpn5gTunnelLiveness.DEAD_TUNNEL_WINDOW_MS,
            ),
        )
    }

    @Test
    fun test_traffic_means_alive_even_after_full_window() {
        assertEquals(
            Vpn5gTunnelLiveness.Verdict.ALIVE,
            Vpn5gTunnelLiveness.verdict(
                coreRunning = true,
                connectionExpected = true,
                bytesInWindow = 1L,
                windowMs = Vpn5gTunnelLiveness.DEAD_TUNNEL_WINDOW_MS * 4,
            ),
        )
    }

    @Test
    fun test_partial_window_never_dead() {
        assertEquals(
            Vpn5gTunnelLiveness.Verdict.ALIVE,
            Vpn5gTunnelLiveness.verdict(
                coreRunning = true,
                connectionExpected = true,
                bytesInWindow = 0L,
                windowMs = Vpn5gTunnelLiveness.DEAD_TUNNEL_WINDOW_MS - 1L,
            ),
        )
    }

    @Test
    fun test_manual_disconnect_is_not_applicable() {
        assertEquals(
            Vpn5gTunnelLiveness.Verdict.NOT_APPLICABLE,
            Vpn5gTunnelLiveness.verdict(
                coreRunning = true,
                connectionExpected = false,
                bytesInWindow = 0L,
                windowMs = Vpn5gTunnelLiveness.DEAD_TUNNEL_WINDOW_MS,
            ),
        )
    }

    @Test
    fun test_core_down_is_not_applicable() {
        assertEquals(
            Vpn5gTunnelLiveness.Verdict.NOT_APPLICABLE,
            Vpn5gTunnelLiveness.verdict(
                coreRunning = false,
                connectionExpected = true,
                bytesInWindow = 0L,
                windowMs = Vpn5gTunnelLiveness.DEAD_TUNNEL_WINDOW_MS,
            ),
        )
    }

    @Test
    fun test_traffic_vetoes_drop_at_any_score() {
        assertFalse(Vpn5gTunnelLiveness.shouldDrop(2.0, trafficSeenRecently = true))
        assertFalse(Vpn5gTunnelLiveness.shouldDrop(99.0, trafficSeenRecently = true))
    }

    @Test
    fun test_no_traffic_drops_only_at_threshold() {
        assertFalse(Vpn5gTunnelLiveness.shouldDrop(1.0, trafficSeenRecently = false))
        assertTrue(Vpn5gTunnelLiveness.shouldDrop(2.0, trafficSeenRecently = false))
    }

    @Test
    fun test_slow_but_alive_probe_never_counts_toward_drop() {
        // A FAILED probe on a tunnel moving bytes is a slow probe,
        // not a dead tunnel: it must not accumulate toward a drop.
        assertFalse(Vpn5gTunnelLiveness.countsTowardDrop(failed, trafficSeenRecently = true))
        assertFalse(Vpn5gTunnelLiveness.countsTowardDrop(unknown, trafficSeenRecently = true))
        assertFalse(Vpn5gTunnelLiveness.countsTowardDrop(verified, trafficSeenRecently = true))
        assertTrue(Vpn5gTunnelLiveness.countsTowardDrop(failed, trafficSeenRecently = false))
        assertFalse(Vpn5gTunnelLiveness.countsTowardDrop(unknown, trafficSeenRecently = false))
        assertFalse(Vpn5gTunnelLiveness.countsTowardDrop(verified, trafficSeenRecently = false))
    }

    @Test
    fun test_dead_window_is_twenty_five_seconds() {
        assertEquals(25_000L, Vpn5gTunnelLiveness.DEAD_TUNNEL_WINDOW_MS)
    }
}
