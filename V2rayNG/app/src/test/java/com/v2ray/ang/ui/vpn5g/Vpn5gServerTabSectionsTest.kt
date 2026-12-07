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
    ) = serverTabSections(
        tab = tab,
        freeSections = freeSections,
        lockedSections = lockedSections,
        sanctionSections = sanctionSections,
        hasActiveSubscription = hasActiveSubscription,
        isSubscriber = isSubscriber,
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

    // v1.1.43 (item 4): the ALL tab is removed — its mixed list
    // needs no home. Free countries live on FREE (picker +
    // sections) and locked countries on SPECIAL plus the FREE
    // teaser, so the three removed ALL tests have no target.
    // The FREE teaser still shows the locked pool, and SPECIAL
    // still shows it for free users — covered above.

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

    // -- Search visibility (v1.1.43, item 4) -------------------------------
    // The search box shows on every remaining tab — FREE included.
    // (Before v1.1.43 it was hidden on FREE.)

    @Test
    fun test_search_visible_on_every_tab() {
        assertEquals(
            listOf(
                Vpn5gServerTab.FREE,
                Vpn5gServerTab.SPECIAL,
                Vpn5gServerTab.SANCTIONED,
            ),
            Vpn5gServerTab.entries.toList(),
        )
        assertTrue(Vpn5gServerTab.entries.all { isServerSearchVisible(it) })
        assertTrue(isServerSearchVisible(Vpn5gServerTab.FREE))
        assertTrue(isServerSearchVisible(Vpn5gServerTab.SPECIAL))
        assertTrue(isServerSearchVisible(Vpn5gServerTab.SANCTIONED))
    }

    // -- Locked-country header display (v1.1.43, item 2) ------------------
    // The SPECIAL tab header shows the flag of the country's first
    // server and a gold lock when the group is locked.

    @Test
    fun test_locked_country_header_shows_first_server_flag_and_lock() {
        val country = Vpn5gCountryUi(
            label = "US",
            isFree = false,
            servers = listOf(
                server("u1", false).copy(flag = "🇺🇸"),
                server("u2", false).copy(flag = "🇺🇸"),
            ),
        )
        val display = countryHeaderDisplay(country)
        assertEquals("🇺🇸", display.flag)
        assertTrue(display.locked)
    }

    @Test
    fun test_free_country_header_shows_flag_and_no_lock() {
        val country = Vpn5gCountryUi(
            label = "FR",
            isFree = true,
            servers = listOf(server("f1", true).copy(flag = "🇫🇷")),
        )
        val display = countryHeaderDisplay(country)
        assertEquals("🇫🇷", display.flag)
        assertTrue(!display.locked)
    }

    @Test
    fun test_empty_country_header_falls_back_to_globe() {
        val country = Vpn5gCountryUi(
            label = "??",
            isFree = false,
            servers = emptyList(),
        )
        val display = countryHeaderDisplay(country)
        assertEquals("🌐", display.flag)
        assertTrue(display.locked)
    }
}
