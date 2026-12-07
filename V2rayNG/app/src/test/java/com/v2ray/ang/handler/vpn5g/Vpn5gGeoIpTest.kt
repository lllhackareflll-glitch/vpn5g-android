package com.v2ray.ang.handler.vpn5g

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

/** JVM tests for the stored-country code lookup ([Vpn5gGeoIp.codeForCountryName], v1.1.42 item 2). */
class Vpn5gGeoIpTest {

    @Test
    fun test_persian_name_maps_to_code() {
        assertEquals("US", Vpn5gGeoIp.codeForCountryName("آمریکا"))
        assertEquals("DE", Vpn5gGeoIp.codeForCountryName("آلمان"))
        assertEquals("IR", Vpn5gGeoIp.codeForCountryName("ایران"))
        assertEquals("US", Vpn5gGeoIp.codeForCountryName("ایالات متحده آمریکا"))
    }

    @Test
    fun test_bare_iso_code_passes_through() {
        assertEquals("US", Vpn5gGeoIp.codeForCountryName("us"))
        assertEquals("DE", Vpn5gGeoIp.codeForCountryName("DE"))
    }

    @Test
    fun test_unknown_or_blank_is_null() {
        assertNull(Vpn5gGeoIp.codeForCountryName(null))
        assertNull(Vpn5gGeoIp.codeForCountryName(""))
        assertNull(Vpn5gGeoIp.codeForCountryName("بین‌الملل"))
        assertNull(Vpn5gGeoIp.codeForCountryName("XX"))
    }
}
