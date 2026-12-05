package com.v2ray.ang.handler.vpn5g

import com.v2ray.ang.handler.vpn5g.Vpn5gConnectionGuard.GuardStatus
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/** JVM tests for the v1.1.40 connection guard decision (pure Kotlin). */
class Vpn5gConnectionGuardTest {

    // Build.VERSION_CODES.S (31) as literals: referencing the Android
    // Build class from a JVM test would load it at runtime.
    private val sdk31 = 31
    private val sdk33 = 33
    private val sdk30 = 30

    @Test
    fun test_both_granted_is_ok() {
        assertEquals(
            GuardStatus.OK,
            Vpn5gConnectionGuard.guardStatus(
                batteryUnrestricted = true,
                exactAlarmsAllowed = true,
                sdkInt = sdk31,
            ),
        )
    }

    @Test
    fun test_battery_restricted_only() {
        assertEquals(
            GuardStatus.BATTERY_RESTRICTED,
            Vpn5gConnectionGuard.guardStatus(
                batteryUnrestricted = false,
                exactAlarmsAllowed = true,
                sdkInt = sdk31,
            ),
        )
    }

    @Test
    fun test_exact_alarm_denied_only() {
        assertEquals(
            GuardStatus.EXACT_ALARM_DENIED,
            Vpn5gConnectionGuard.guardStatus(
                batteryUnrestricted = true,
                exactAlarmsAllowed = false,
                sdkInt = sdk31,
            ),
        )
    }

    @Test
    fun test_both_missing_is_both() {
        assertEquals(
            GuardStatus.BOTH,
            Vpn5gConnectionGuard.guardStatus(
                batteryUnrestricted = false,
                exactAlarmsAllowed = false,
                sdkInt = sdk31,
            ),
        )
    }

    @Test
    fun test_alarm_denied_below_api_31_is_ignored() {
        // Exact alarms do not exist below API 31 — a denied alarm
        // there must never raise a false warning.
        assertEquals(
            GuardStatus.OK,
            Vpn5gConnectionGuard.guardStatus(
                batteryUnrestricted = true,
                exactAlarmsAllowed = false,
                sdkInt = sdk30,
            ),
        )
    }

    @Test
    fun test_alarm_denied_on_newer_sdk_is_denied() {
        assertEquals(
            GuardStatus.EXACT_ALARM_DENIED,
            Vpn5gConnectionGuard.guardStatus(
                batteryUnrestricted = true,
                exactAlarmsAllowed = false,
                sdkInt = sdk33,
            ),
        )
    }

    @Test
    fun test_battery_restricted_below_api_31() {
        // The battery exemption exists on every version — it is still
        // reported below 31 even though the alarm input is ignored.
        assertEquals(
            GuardStatus.BATTERY_RESTRICTED,
            Vpn5gConnectionGuard.guardStatus(
                batteryUnrestricted = false,
                exactAlarmsAllowed = false,
                sdkInt = sdk30,
            ),
        )
    }
}
