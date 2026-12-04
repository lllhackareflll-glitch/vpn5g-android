package com.v2ray.ang.handler.vpn5g

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

/** JVM tests for the Always-on VPN status decision (v1.1.36, item 8c):
 * the pure [Vpn5gAlwaysOnVpn.isUsAlwaysOn] mapping — an unreadable
 * status is unknown, never reported as on or off. */
class Vpn5gAlwaysOnVpnTest {

    @Test
    fun test_own_package_is_always_on() {
        assertEquals(
            true,
            Vpn5gAlwaysOnVpn.isUsAlwaysOn("com.taha97kh.vpn5g", "com.taha97kh.vpn5g"),
        )
    }

    @Test
    fun test_other_package_or_blank_is_not_always_on() {
        assertEquals(
            false,
            Vpn5gAlwaysOnVpn.isUsAlwaysOn("com.other.vpn", "com.taha97kh.vpn5g"),
        )
        assertEquals(false, Vpn5gAlwaysOnVpn.isUsAlwaysOn("", "com.taha97kh.vpn5g"))
        assertEquals(false, Vpn5gAlwaysOnVpn.isUsAlwaysOn("   ", "com.taha97kh.vpn5g"))
    }

    @Test
    fun test_unreadable_status_is_unknown() {
        assertNull(Vpn5gAlwaysOnVpn.isUsAlwaysOn(null, "com.taha97kh.vpn5g"))
    }
}
