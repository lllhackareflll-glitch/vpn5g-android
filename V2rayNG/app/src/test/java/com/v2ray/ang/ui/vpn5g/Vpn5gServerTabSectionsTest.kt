package com.v2ray.ang.ui.vpn5g

import com.v2ray.ang.handler.vpn5g.Vpn5gCountryUi
import com.v2ray.ang.handler.vpn5g.Vpn5gServerUi
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** JVM tests for the v1.1.39 FREE-tab locked-pool teaser (pure Kotlin). */
class Vpn5gServerTabSectionsTest {

    private fun server(guid: String, isFree: Boolean = false): Vpn5gServerUi =
        Vpn5gServerUi(
            guid = guid,
            name = guid,
            country = "c",
            pingMillis = 100L,
            isSelected = false,
            isFree = isFree,
            hasRealPing = true,
        )

    private fun section(label: String, isFree: Boolean, vararg guids: String) =
        Vpn5gCountryUi(
            label = label,
            isFree = isFree,
            servers = guids.map { server(it, isFree) },
        )

    private fun sections(
        tab: Vpn5gServerTab,
        freeSections: List<Vpn5gCountryUi> = emptyList(),
        lockedSections: List<Vpn5gCountryUi> = emptyList(),
        sanctionSections: List<Vpn5gCountryUi> = emptyList(),
        hasActiveSubscription: Boolean = false,
        isSubscriber: Boolean = false,
        allFilter: String? = null,
    ) = serverTabSections(
        tab = tab,
        freeSections = freeSections,
        lockedSections = lockedSections,
        sanctionSections = sanctionSections,
        hasActiveSubscription = hasActiveSubscription,
        isSubscriber = isSubscriber,
        allFilter = allFilter,
    )

    @Test
    fun test_free_tab_shows_locked_pool_to_free_users() {
        val locked = listOf(
            section("US", false, "u1", "u2"),
            section("DE", false, "d1"),
        )
        val free = listOf(section("FR", true, "f1"))
        val result = sections(
            tab = Vpn5gServerTab.FREE,
            freeSections = free,
            lockedSections = locked,
        )
        // The teaser: the locked groups, locked, counts preserved.
        assertEquals(locked.map { it to true }, result)
        assertEquals(3, result.sumOf { it.first.servers.size })
        assertTrue(result.all { it.second })
    }

    @Test
    fun test_free_tab_empty_for_subscribers() {
        val locked = listOf(section("US", false, "u1"))
        val result = sections(
            tab = Vpn5gServerTab.FREE,
            lockedSections = locked,
            hasActiveSubscription = true,
            isSubscriber = true,
        )
        assertTrue(result.isEmpty())
    }

    @Test
    fun test_free_tab_empty_when_nothing_locked() {
        val free = listOf(section("FR", true, "f1"))
        val result = sections(
            tab = Vpn5gServerTab.FREE,
            freeSections = free,
            lockedSections = emptyList(),
        )
        assertTrue(result.isEmpty())
    }

    @Test
    fun test_all_tab_default_locked_first_then_free() {
        val locked = listOf(section("US", false, "u1"))
        val free = listOf(section("FR", true, "f1"))
        val result = sections(
            tab = Vpn5gServerTab.ALL,
            freeSections = free,
            lockedSections = locked,
        )
        assertEquals(
            listOf(locked.single() to true, free.single() to false),
            result,
        )
    }

    @Test
    fun test_all_tab_sub_filter_locked_only() {
        val locked = listOf(section("US", false, "u1"))
        val free = listOf(section("FR", true, "f1"))
        val result = sections(
            tab = Vpn5gServerTab.ALL,
            freeSections = free,
            lockedSections = locked,
            allFilter = "sub",
        )
        assertEquals(listOf(locked.single() to true), result)
    }

    @Test
    fun test_all_tab_free_filter_free_only() {
        val locked = listOf(section("US", false, "u1"))
        val free = listOf(section("FR", true, "f1"))
        val result = sections(
            tab = Vpn5gServerTab.ALL,
            freeSections = free,
            lockedSections = locked,
            allFilter = "free",
        )
        assertEquals(listOf(free.single() to false), result)
    }

    @Test
    fun test_special_tab_subscriber_sees_free_unlocked() {
        val free = listOf(section("FR", true, "f1"))
        val locked = listOf(section("US", false, "u1"))
        val result = sections(
            tab = Vpn5gServerTab.SPECIAL,
            freeSections = free,
            lockedSections = locked,
            hasActiveSubscription = true,
            isSubscriber = true,
        )
        assertEquals(listOf(free.single() to false), result)
    }

    @Test
    fun test_special_tab_free_user_sees_locked_only() {
        val free = listOf(section("FR", true, "f1"))
        val locked = listOf(section("US", false, "u1"))
        val result = sections(
            tab = Vpn5gServerTab.SPECIAL,
            freeSections = free,
            lockedSections = locked,
        )
        assertEquals(listOf(locked.single() to true), result)
    }

    @Test
    fun test_sanctioned_tab_empty_for_non_subscribers() {
        val sanction = listOf(section("US", true, "u1"))
        val result = sections(
            tab = Vpn5gServerTab.SANCTIONED,
            sanctionSections = sanction,
            isSubscriber = false,
        )
        assertTrue(result.isEmpty())
    }

    @Test
    fun test_sanctioned_tab_subscriber_keeps_lock_flags() {
        val sanction = listOf(
            section("US", true, "u1"),
            section("DE", false, "d1"),
        )
        val result = sections(
            tab = Vpn5gServerTab.SANCTIONED,
            sanctionSections = sanction,
            isSubscriber = true,
        )
        assertEquals(
            listOf(sanction[0] to false, sanction[1] to true),
            result,
        )
    }
}
