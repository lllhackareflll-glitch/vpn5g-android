package com.v2ray.ang.handler.vpn5g

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * JVM tests for the atomic server-switch fallback (v1.1.41, item 2):
 * a switch has a bounded watchdog — the new server must come back
 * within 12 s or the switch reverts to the previous working server.
 */
class Vpn5gSwitchFallbackTest {

    @Test
    fun test_inside_window_waits() {
        assertEquals(
            Vpn5gSwitchFallback.Decision.WAIT,
            Vpn5gSwitchFallback.decide(1_000L, 1_000L, true),
        )
        assertEquals(
            Vpn5gSwitchFallback.Decision.WAIT,
            Vpn5gSwitchFallback.decide(
                1_000L, 1_000L + Vpn5gSwitchFallback.SWITCH_WATCHDOG_TIMEOUT_MS - 1L, true
            ),
        )
    }

    @Test
    fun test_expired_with_previous_falls_back() {
        assertEquals(
            Vpn5gSwitchFallback.Decision.FALLBACK_TO_PREVIOUS,
            Vpn5gSwitchFallback.decide(
                1_000L, 1_000L + Vpn5gSwitchFallback.SWITCH_WATCHDOG_TIMEOUT_MS, true
            ),
        )
        assertEquals(
            Vpn5gSwitchFallback.Decision.FALLBACK_TO_PREVIOUS,
            Vpn5gSwitchFallback.decide(1_000L, 1_000L + 60_000L, true),
        )
    }

    @Test
    fun test_expired_without_previous_gives_up() {
        assertEquals(
            Vpn5gSwitchFallback.Decision.GIVE_UP,
            Vpn5gSwitchFallback.decide(
                1_000L, 1_000L + Vpn5gSwitchFallback.SWITCH_WATCHDOG_TIMEOUT_MS, false
            ),
        )
    }

    @Test
    fun test_watchdog_is_twelve_seconds() {
        assertEquals(12_000L, Vpn5gSwitchFallback.SWITCH_WATCHDOG_TIMEOUT_MS)
    }
}
