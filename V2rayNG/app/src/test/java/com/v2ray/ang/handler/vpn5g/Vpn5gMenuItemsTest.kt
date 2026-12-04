package com.v2ray.ang.handler.vpn5g

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * JVM tests for the remote menu items (v1.1.38): the `menu_items`
 * section of app_config.json — parsing, placement + visibility
 * rules, and the merge with the legacy `profile_links` list.
 * The bot publishes the list; the app only reads it, so a
 * malformed entry must never break the rest of the config.
 */
class Vpn5gMenuItemsTest {

    @Test
    fun test_menu_items_parse_from_app_config() {
        val json = """
            {
              "plans": [{"id": "sub_1", "price_toman": 50000, "days": 30}],
              "profile_links": [
                {"id": "channel", "label_fa": "کانال", "url": "https://t.me/VPNCRACKNET",
                 "icon": "channel", "coming_soon": false}
              ],
              "menu_items": [
                {"id": "site", "label_fa": "وب‌سایت", "url": "https://vpn5g.surge.sh",
                 "icon": "globe", "coming_soon": false, "placement": "profile"},
                {"id": "agent", "label_fa": "ایجنت", "url": null,
                 "icon": "bot", "coming_soon": true, "placement": "home"},
                {"id": "news", "label_fa": "اخبار", "url": "https://example.test/news",
                 "icon": "help", "coming_soon": false, "placement": "drawer"},
                {"id": "plain", "label_fa": "بدون جای مشخص", "url": "https://example.test/x",
                 "icon": "gift", "coming_soon": false}
              ]
            }
        """.trimIndent()
        val config = Vpn5gRemoteConfig.parseForTest(json)
        assertNotNull(config)
        // The rest of the config survives the new section.
        assertEquals(1, config?.plans?.size)
        assertEquals(1, config?.profile_links?.size)
        val items = config?.menu_items
        assertNotNull(items)
        assertEquals(4, items?.size)
        assertEquals("site", items?.get(0)?.id)
        assertEquals("home", items?.get(1)?.placement)
        assertEquals(true, items?.get(1)?.coming_soon)
        assertEquals("drawer", items?.get(2)?.placement)
        // Missing placement stays null in the model — the rule
        // (not the parser) defaults it to "profile".
        assertEquals(null, items?.get(3)?.placement)
    }

    @Test
    fun test_menu_items_absent_is_null_not_failure() {
        val config = Vpn5gRemoteConfig.parseForTest("""{"plans": []}""")
        assertNotNull(config)
        assertEquals(null, config?.menu_items)
    }

    @Test
    fun test_placementOf_defaults_unknown_to_profile() {
        assertEquals(
            Vpn5gMenuItems.PLACEMENT_HOME,
            Vpn5gMenuItems.placementOf(Vpn5gMenuItemRemote(placement = "home")),
        )
        assertEquals(
            Vpn5gMenuItems.PLACEMENT_DRAWER,
            Vpn5gMenuItems.placementOf(Vpn5gMenuItemRemote(placement = "drawer")),
        )
        // Case + whitespace are normalized.
        assertEquals(
            Vpn5gMenuItems.PLACEMENT_HOME,
            Vpn5gMenuItems.placementOf(Vpn5gMenuItemRemote(placement = "  Home ")),
        )
        // Null, blank, unknown, and a missing item all mean profile.
        assertEquals(
            Vpn5gMenuItems.PLACEMENT_PROFILE,
            Vpn5gMenuItems.placementOf(Vpn5gMenuItemRemote(placement = null)),
        )
        assertEquals(
            Vpn5gMenuItems.PLACEMENT_PROFILE,
            Vpn5gMenuItems.placementOf(Vpn5gMenuItemRemote(placement = "  ")),
        )
        assertEquals(
            Vpn5gMenuItems.PLACEMENT_PROFILE,
            Vpn5gMenuItems.placementOf(Vpn5gMenuItemRemote(placement = "sidebar")),
        )
        assertEquals(Vpn5gMenuItems.PLACEMENT_PROFILE, Vpn5gMenuItems.placementOf(null))
    }

    @Test
    fun test_forPlacement_filters_invisible_entries() {
        val items = listOf(
            Vpn5gMenuItemRemote(
                id = "ok", label_fa = "سالم", url = "https://example.test/1",
                placement = "home",
            ),
            Vpn5gMenuItemRemote(
                id = "soon", label_fa = "به‌زودی", url = null,
                coming_soon = true, placement = "home",
            ),
            // No label: never renders.
            Vpn5gMenuItemRemote(
                id = "nolabel", label_fa = "  ", url = "https://example.test/2",
                placement = "home",
            ),
            // No URL and not coming soon: never renders.
            Vpn5gMenuItemRemote(
                id = "nourl", label_fa = "بدون لینک", url = null,
                coming_soon = false, placement = "home",
            ),
            // Another placement: not in the home list.
            Vpn5gMenuItemRemote(
                id = "drawer-one", label_fa = "کشو", url = "https://example.test/3",
                placement = "drawer",
            ),
        )
        val home = Vpn5gMenuItems.forPlacement(items, Vpn5gMenuItems.PLACEMENT_HOME)
        assertEquals(listOf("ok", "soon"), home.map { it.id })
        assertEquals(
            listOf("drawer-one"),
            Vpn5gMenuItems.forPlacement(items, Vpn5gMenuItems.PLACEMENT_DRAWER)
                .map { it.id },
        )
        assertTrue(Vpn5gMenuItems.forPlacement(null, Vpn5gMenuItems.PLACEMENT_HOME).isEmpty())
        assertTrue(Vpn5gMenuItems.forPlacement(emptyList(), Vpn5gMenuItems.PLACEMENT_HOME).isEmpty())
    }

    @Test
    fun test_isVisible_rules() {
        assertTrue(
            Vpn5gMenuItems.isVisible(
                Vpn5gMenuItemRemote(label_fa = "x", url = "https://example.test"),
            ),
        )
        assertTrue(
            Vpn5gMenuItems.isVisible(
                Vpn5gMenuItemRemote(label_fa = "x", url = null, coming_soon = true),
            ),
        )
        assertFalse(Vpn5gMenuItems.isVisible(null))
        assertFalse(
            Vpn5gMenuItems.isVisible(
                Vpn5gMenuItemRemote(label_fa = null, url = "https://example.test"),
            ),
        )
        assertFalse(
            Vpn5gMenuItems.isVisible(
                Vpn5gMenuItemRemote(label_fa = "x", url = null, coming_soon = false),
            ),
        )
    }

    @Test
    fun test_mergedProfileLinks_appends_and_dedupes_by_id() {
        val legacy = listOf(
            Vpn5gProfileLinkRemote(
                id = "channel", label_fa = "کانال", url = "https://t.me/VPNCRACKNET",
                icon = "channel", coming_soon = false,
            ),
            Vpn5gProfileLinkRemote(
                id = "website", label_fa = "وب‌سایت", url = "https://vpn5g.surge.sh",
                icon = "globe", coming_soon = false,
            ),
        )
        val menu = listOf(
            // Profile placement, new id: appended after the legacy list.
            Vpn5gMenuItemRemote(
                id = "blog", label_fa = "وبلاگ", url = "https://example.test/blog",
                icon = "help", placement = "profile",
            ),
            // Same id as a legacy link: skipped, never rendered twice.
            Vpn5gMenuItemRemote(
                id = "website", label_fa = "وب‌سایت (تکراری)",
                url = "https://example.test/dup", icon = "globe", placement = "profile",
            ),
            // Home placement: not a profile link.
            Vpn5gMenuItemRemote(
                id = "home-one", label_fa = "خانه", url = "https://example.test/home",
                icon = "bot", placement = "home",
            ),
            // No placement = profile, blank id = cannot dedupe, appended.
            Vpn5gMenuItemRemote(
                id = null, label_fa = "بدون شناسه", url = "https://example.test/noid",
                icon = "gift", placement = null,
            ),
            // Invisible (no URL, not coming soon): dropped.
            Vpn5gMenuItemRemote(
                id = "hidden", label_fa = "پنهان", url = null,
                coming_soon = false, placement = "profile",
            ),
        )
        val merged = Vpn5gMenuItems.mergedProfileLinks(legacy, menu)
        assertEquals(listOf("channel", "website", "blog", null), merged.map { it.id })
        assertEquals("وبلاگ", merged[2].label_fa)
        assertEquals("https://example.test/blog", merged[2].url)
        assertEquals("help", merged[2].icon)
    }

    @Test
    fun test_mergedProfileLinks_with_empty_inputs() {
        assertTrue(
            Vpn5gMenuItems.mergedProfileLinks(emptyList(), null).isEmpty(),
        )
        val legacy = listOf(
            Vpn5gProfileLinkRemote(id = "a", label_fa = "الف", url = "https://example.test/a"),
        )
        assertEquals(
            legacy,
            Vpn5gMenuItems.mergedProfileLinks(legacy, emptyList()),
        )
    }

    @Test
    fun test_toProfileLink_copies_fields() {
        val item = Vpn5gMenuItemRemote(
            id = "x", label_fa = "ایکس", url = "https://example.test/x",
            icon = "gift", coming_soon = true, placement = "home",
        )
        val link = Vpn5gMenuItems.toProfileLink(item)
        assertEquals("x", link.id)
        assertEquals("ایکس", link.label_fa)
        assertEquals("https://example.test/x", link.url)
        assertEquals("gift", link.icon)
        assertEquals(true, link.coming_soon)
    }
}
