package com.v2ray.ang.handler.vpn5g

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

/** JVM tests for the usage-sync pure helpers ([Vpn5gUsageSync], v1.1.42 item 3). */
class Vpn5gUsageSyncTest {

    @Test
    fun test_parse_usage_bytes() {
        assertEquals(123456L, Vpn5gUsageSync.parseUsageBytes("""[{"used_bytes":123456}]"""))
        assertNull(Vpn5gUsageSync.parseUsageBytes("[]"))
        assertNull(Vpn5gUsageSync.parseUsageBytes(""))
        assertNull(Vpn5gUsageSync.parseUsageBytes("""[{"email":"a@b.c"}]"""))
        assertNull(Vpn5gUsageSync.parseUsageBytes("not json"))
    }

    @Test
    fun test_merge_usage_bytes_takes_max() {
        assertEquals(5000L, Vpn5gUsageSync.mergeUsageBytes(1000L, 5000L))
        assertEquals(5000L, Vpn5gUsageSync.mergeUsageBytes(5000L, 1000L))
        assertEquals(7000L, Vpn5gUsageSync.mergeUsageBytes(null, 7000L))
        assertEquals(7000L, Vpn5gUsageSync.mergeUsageBytes(7000L, null))
        assertNull(Vpn5gUsageSync.mergeUsageBytes(null, null))
    }
}
