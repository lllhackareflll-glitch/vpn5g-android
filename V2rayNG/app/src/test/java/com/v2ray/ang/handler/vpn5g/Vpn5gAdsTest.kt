package com.v2ray.ang.handler.vpn5g

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** JVM tests for the v1.1.15 ad decisions (pure Kotlin): the forced-ad
 * rule, the monotonic-clock countdown, the user-ad schedule/caps, and
 * the impression ledger. */
class Vpn5gAdsTest {

    private fun interstitial(
        enabled: Boolean? = true,
        duration: Int? = 10,
        from: Int? = 2,
        freeOnly: Boolean? = true,
        text: String? = "تبلیغ",
        imageUrl: String? = null,
        linkUrl: String? = null,
        id: String? = "ad-1",
    ) = InterstitialAdRemote(
        enabled = enabled,
        duration_seconds = duration,
        show_from_connect_number = from,
        applies_to_free_only = freeOnly,
        text = text,
        image_url = imageUrl,
        link_url = linkUrl,
        id = id,
    )

    private fun ads(
        interstitial: InterstitialAdRemote? = interstitial(),
        userAds: List<UserAdRemote>? = null,
    ) = AdsRemote(
        interstitial = interstitial,
        user_ads = userAds,
        pricing = null,
    )

    private fun userAd(
        id: String? = "ad-user-1",
        max: Int? = 10,
        perDay: Int? = null,
        windows: List<List<Int>>? = null,
        enabled: Boolean? = true,
        approved: Boolean? = true,
        text: String? = "تبلیغ کاربر",
    ) = UserAdRemote(
        id = id,
        text = text,
        image_url = null,
        link_url = null,
        model = "ten_times",
        max_impressions = max,
        impressions_per_day = perDay,
        hour_windows = windows,
        price_toman = 50000,
        enabled = enabled,
        approved = approved,
    )

    @Test
    fun test_clamp_duration_bounds() {
        assertEquals(10, Vpn5gAds.clampDuration(null))
        assertEquals(1, Vpn5gAds.clampDuration(0))
        assertEquals(1, Vpn5gAds.clampDuration(1))
        assertEquals(20, Vpn5gAds.clampDuration(20))
        assertEquals(20, Vpn5gAds.clampDuration(21))
        assertEquals(20, Vpn5gAds.clampDuration(60))
        assertEquals(1, Vpn5gAds.clampDuration(-5))
    }

    // -- Reconnect ad duration (v1.1.43, item 1, refinement 1) -----------
    // The reconnect ad after the free 30-minute session runs 5..15 s:
    // the ad's own configured duration, clamped into that window.
    // The connect-count ad keeps the 1..20 s range.

    @Test
    fun test_clamp_reconnect_duration_5_to_15() {
        assertEquals(5, Vpn5gAds.clampDuration(1, 5, 15))
        assertEquals(5, Vpn5gAds.clampDuration(4, 5, 15))
        assertEquals(5, Vpn5gAds.clampDuration(5, 5, 15))
        assertEquals(10, Vpn5gAds.clampDuration(10, 5, 15))
        assertEquals(15, Vpn5gAds.clampDuration(15, 5, 15))
        assertEquals(15, Vpn5gAds.clampDuration(16, 5, 15))
        assertEquals(15, Vpn5gAds.clampDuration(60, 5, 15))
        assertEquals(10, Vpn5gAds.clampDuration(null, 5, 15))
        // The default range is untouched by the new bounds.
        assertEquals(1, Vpn5gAds.clampDuration(1))
        assertEquals(20, Vpn5gAds.clampDuration(60))
    }

    @Test
    fun test_reconnect_ad_duration_clamped_5_to_15() {
        // Config says 3 s -> the reconnect ad runs 5 s.
        val short = Vpn5gAds.pickInterstitial(
            ads(interstitial(duration = 3)), emptyMap(), 10, timerAdDue = true
        )
        assertEquals(5, short?.durationSeconds)
        // Config says 30 s -> the reconnect ad runs 15 s.
        val long = Vpn5gAds.pickInterstitial(
            ads(interstitial(duration = 30)), emptyMap(), 10, timerAdDue = true
        )
        assertEquals(15, long?.durationSeconds)
        // Config says 10 s -> the reconnect ad runs 10 s.
        val mid = Vpn5gAds.pickInterstitial(
            ads(interstitial(duration = 10)), emptyMap(), 10, timerAdDue = true
        )
        assertEquals(10, mid?.durationSeconds)
        // Same config, connect-count flow: the 1..20 s range.
        val counted = Vpn5gAds.pickInterstitial(
            ads(interstitial(duration = 30)), emptyMap(), 10
        )
        assertEquals(20, counted?.durationSeconds)
        val countedShort = Vpn5gAds.pickInterstitial(
            ads(interstitial(duration = 3)), emptyMap(), 10
        )
        assertEquals(3, countedShort?.durationSeconds)
    }

    // -- Timer-expiry ad due (v1.1.43, item 1b) ---------------------------
    // A free user's 30-minute session just ended: the next connect
    // owes ONE fullscreen ad first, whatever the connect number is.

    @Test
    fun test_timer_ad_due_forces_ad_for_free_users() {
        // Connect #1 never shows a connect-count ad — but a due
        // timer ad shows anyway.
        assertTrue(
            Vpn5gAds.shouldShowInterstitial(ads(), 0, false, false, timerAdDue = true)
        )
        assertTrue(
            Vpn5gAds.shouldShowInterstitial(ads(), 5, false, false, timerAdDue = true)
        )
    }

    @Test
    fun test_timer_ad_due_never_applies_to_subscribers_or_gift() {
        // No timer on those tiers — the due flag changes nothing.
        assertFalse(
            Vpn5gAds.shouldShowInterstitial(ads(), 0, true, false, timerAdDue = true)
        )
        assertFalse(
            Vpn5gAds.shouldShowInterstitial(ads(), 0, false, true, timerAdDue = true)
        )
        assertFalse(
            Vpn5gAds.shouldShowInterstitial(ads(), 5, true, false, timerAdDue = true)
        )
    }

    @Test
    fun test_timer_ad_due_needs_enabled_interstitial() {
        assertFalse(
            Vpn5gAds.shouldShowInterstitial(null, 0, false, false, timerAdDue = true)
        )
        assertFalse(
            Vpn5gAds.shouldShowInterstitial(
                ads(interstitial(enabled = false)), 0, false, false, timerAdDue = true
            )
        )
    }

    // -- Background refresh behind the reconnect ad (v1.1.43, item 1,
    // refinement 2) ------------------------------------------------------
    // The refresh starts only for the timer-expiry reconnect ad,
    // and only when no refresh is already running.

    @Test
    fun test_refresh_behind_reconnect_ad_decision() {
        assertTrue(Vpn5gAds.shouldRefreshBehindReconnectAd(true, false))
        assertFalse(Vpn5gAds.shouldRefreshBehindReconnectAd(true, true))
        assertFalse(Vpn5gAds.shouldRefreshBehindReconnectAd(false, false))
        assertFalse(Vpn5gAds.shouldRefreshBehindReconnectAd(false, true))
    }

    @Test
    fun test_first_connect_never_shows_ad() {
        // Connect #1 (0 sessions started) never shows the forced ad.
        assertFalse(Vpn5gAds.shouldShowInterstitial(ads(), 0, false, false))
        // Connect #2 (1 session started) does.
        assertTrue(Vpn5gAds.shouldShowInterstitial(ads(), 1, false, false))
        // Later connects do too.
        assertTrue(Vpn5gAds.shouldShowInterstitial(ads(), 5, false, false))
    }

    @Test
    fun test_show_from_connect_number_is_tunable() {
        // Admin-set from=1 would show from the first connect…
        assertTrue(
            Vpn5gAds.shouldShowInterstitial(ads(interstitial(from = 1)), 0, false, false)
        )
        // …and from=3 waits for the third.
        assertFalse(
            Vpn5gAds.shouldShowInterstitial(ads(interstitial(from = 3)), 1, false, false)
        )
        assertTrue(
            Vpn5gAds.shouldShowInterstitial(ads(interstitial(from = 3)), 2, false, false)
        )
        // A from below 1 is clamped to 1.
        assertTrue(
            Vpn5gAds.shouldShowInterstitial(ads(interstitial(from = 0)), 0, false, false)
        )
    }

    @Test
    fun test_no_ad_when_config_absent_or_disabled() {
        assertFalse(Vpn5gAds.shouldShowInterstitial(null, 1, false, false))
        assertFalse(Vpn5gAds.shouldShowInterstitial(ads(interstitial = null), 1, false, false))
        assertFalse(
            Vpn5gAds.shouldShowInterstitial(ads(interstitial(enabled = false)), 1, false, false)
        )
        assertFalse(
            Vpn5gAds.shouldShowInterstitial(ads(interstitial(enabled = null)), 1, false, false)
        )
    }

    @Test
    fun test_subscribers_skip_unless_config_says_otherwise() {
        assertFalse(Vpn5gAds.shouldShowInterstitial(ads(), 1, true, false))
        assertFalse(Vpn5gAds.shouldShowInterstitial(ads(), 1, false, true))
        assertTrue(
            Vpn5gAds.shouldShowInterstitial(ads(interstitial(freeOnly = false)), 1, true, false)
        )
        assertTrue(
            Vpn5gAds.shouldShowInterstitial(ads(interstitial(freeOnly = false)), 1, false, true)
        )
    }

    @Test
    fun test_remaining_seconds_uses_ceiling_and_zero_floor() {
        assertEquals(10L, Vpn5gAds.remainingSeconds(10_000L, 0L, 10))
        assertEquals(5L, Vpn5gAds.remainingSeconds(10_000L, 5_000L, 10))
        // Ceiling: 1 ms left still reads 1 second.
        assertEquals(1L, Vpn5gAds.remainingSeconds(10_000L, 9_999L, 10))
        assertEquals(2L, Vpn5gAds.remainingSeconds(10_000L, 8_999L, 10))
        assertEquals(0L, Vpn5gAds.remainingSeconds(10_000L, 10_000L, 10))
        assertEquals(0L, Vpn5gAds.remainingSeconds(10_000L, 11_000L, 10))
    }

    @Test
    fun test_user_ad_due_requires_approval_and_caps() {
        assertTrue(Vpn5gAds.isUserAdDue(userAd(), Vpn5gAds.AdImpressions(), 10))
        assertFalse(Vpn5gAds.isUserAdDue(userAd(enabled = false), Vpn5gAds.AdImpressions(), 10))
        assertFalse(Vpn5gAds.isUserAdDue(userAd(approved = false), Vpn5gAds.AdImpressions(), 10))
        // Total cap reached.
        assertFalse(
            Vpn5gAds.isUserAdDue(userAd(max = 10), Vpn5gAds.AdImpressions(total = 10), 10)
        )
        // Under the cap.
        assertTrue(
            Vpn5gAds.isUserAdDue(userAd(max = 10), Vpn5gAds.AdImpressions(total = 9), 10)
        )
        // Per-day cap reached.
        assertFalse(
            Vpn5gAds.isUserAdDue(
                userAd(perDay = 5),
                Vpn5gAds.AdImpressions(total = 1, day = "2026-11-24", today = 5),
                10,
                today = "2026-11-24",
            )
        )
        // Per-day count rolls over on a new day.
        assertTrue(
            Vpn5gAds.isUserAdDue(
                userAd(perDay = 5),
                Vpn5gAds.AdImpressions(total = 5, day = "2026-11-23", today = 5),
                10,
                today = "2026-11-24",
            )
        )
    }

    @Test
    fun test_user_ad_hour_windows_are_end_exclusive() {
        val windows = listOf(listOf(9, 12), listOf(18, 21))
        assertTrue(Vpn5gAds.isUserAdDue(userAd(windows = windows), Vpn5gAds.AdImpressions(), 9))
        assertTrue(Vpn5gAds.isUserAdDue(userAd(windows = windows), Vpn5gAds.AdImpressions(), 11))
        // End is exclusive: 12 is out of [9, 12).
        assertFalse(Vpn5gAds.isUserAdDue(userAd(windows = windows), Vpn5gAds.AdImpressions(), 12))
        assertFalse(Vpn5gAds.isUserAdDue(userAd(windows = windows), Vpn5gAds.AdImpressions(), 15))
        assertTrue(Vpn5gAds.isUserAdDue(userAd(windows = windows), Vpn5gAds.AdImpressions(), 20))
        // No windows = any hour.
        assertTrue(Vpn5gAds.isUserAdDue(userAd(windows = null), Vpn5gAds.AdImpressions(), 3))
        assertTrue(Vpn5gAds.isUserAdDue(userAd(windows = emptyList()), Vpn5gAds.AdImpressions(), 3))
    }

    @Test
    fun test_pick_interstitial_prefers_due_user_ad() {
        val picked = Vpn5gAds.pickInterstitial(
            ads(userAds = listOf(userAd())),
            emptyMap(),
            10,
        )
        assertTrue(picked?.isUserAd == true)
        assertEquals("ad-user-1", picked?.id)
        // The admin duration applies to user ads too.
        assertEquals(10, picked?.durationSeconds)
    }

    @Test
    fun test_pick_interstitial_falls_back_to_admin_ad() {
        // User ad capped out -> the admin interstitial.
        val picked = Vpn5gAds.pickInterstitial(
            ads(userAds = listOf(userAd(max = 1))),
            mapOf("ad-user-1" to Vpn5gAds.AdImpressions(total = 1)),
            10,
        )
        assertTrue(picked?.isUserAd == false)
        assertEquals("ad-1", picked?.id)
    }

    @Test
    fun test_pick_interstitial_null_when_nothing_due() {
        assertNull(Vpn5gAds.pickInterstitial(null, emptyMap(), 10))
        assertNull(
            Vpn5gAds.pickInterstitial(ads(interstitial(enabled = false)), emptyMap(), 10)
        )
        // Enabled but no content at all: no ad, never a blank screen.
        assertNull(
            Vpn5gAds.pickInterstitial(
                ads(interstitial(text = null, imageUrl = null)),
                emptyMap(),
                10,
            )
        )
        // A duration above the max is clamped.
        val picked = Vpn5gAds.pickInterstitial(
            ads(interstitial(duration = 60)),
            emptyMap(),
            10,
        )
        assertEquals(20, picked?.durationSeconds)
        // A missing id gets a stable fallback id.
        val noId = Vpn5gAds.pickInterstitial(
            ads(interstitial(id = null)),
            emptyMap(),
            10,
        )
        assertEquals("admin-interstitial", noId?.id)
    }

    // -- Startup gift ad (v1.1.43, item 6) --------------------------------
    // The first ad after every app start is the first due user ad
    // (e.g. the gift ad), at a fixed 5 seconds. The admin
    // interstitial NEVER shows on startup — it stays connect-only.

    @Test
    fun test_pick_startup_ad_is_first_due_user_ad_at_5_seconds() {
        val picked = Vpn5gAds.pickStartupAd(
            ads(userAds = listOf(userAd())),
            emptyMap(),
            10,
        )
        assertTrue(picked?.isUserAd == true)
        assertEquals("ad-user-1", picked?.id)
        // Fixed 5 s — the shared interstitial duration (10 s here)
        // does not apply to the startup ad.
        assertEquals(5, picked?.durationSeconds)
        assertEquals(Vpn5gAds.STARTUP_AD_DURATION_SECONDS, picked?.durationSeconds)
        // Even a 30 s interstitial duration stays 5 s on startup.
        val long = Vpn5gAds.pickStartupAd(
            ads(interstitial(duration = 30), userAds = listOf(userAd())),
            emptyMap(),
            10,
        )
        assertEquals(5, long?.durationSeconds)
    }

    @Test
    fun test_pick_startup_ad_picks_first_due_user_ad() {
        val picked = Vpn5gAds.pickStartupAd(
            ads(userAds = listOf(userAd(id = "ad-a"), userAd(id = "ad-b"))),
            emptyMap(),
            10,
        )
        assertEquals("ad-a", picked?.id)
        // The first is capped -> the second one shows.
        val second = Vpn5gAds.pickStartupAd(
            ads(userAds = listOf(userAd(id = "ad-a", max = 1), userAd(id = "ad-b"))),
            mapOf("ad-a" to Vpn5gAds.AdImpressions(total = 1)),
            10,
        )
        assertEquals("ad-b", second?.id)
    }

    @Test
    fun test_pick_startup_ad_never_falls_back_to_admin_ad() {
        // Admin interstitial enabled, but no user ads at all.
        assertNull(Vpn5gAds.pickStartupAd(ads(), emptyMap(), 10))
        // User ad capped out -> null, NOT the admin interstitial.
        assertNull(
            Vpn5gAds.pickStartupAd(
                ads(userAds = listOf(userAd(max = 1))),
                mapOf("ad-user-1" to Vpn5gAds.AdImpressions(total = 1)),
                10,
            )
        )
        // No config at all.
        assertNull(Vpn5gAds.pickStartupAd(null, emptyMap(), 10))
    }

    @Test
    fun test_pick_startup_ad_null_when_user_ad_not_due() {
        // Not approved.
        assertNull(
            Vpn5gAds.pickStartupAd(
                ads(userAds = listOf(userAd(approved = false))),
                emptyMap(),
                10,
            )
        )
        // Not enabled.
        assertNull(
            Vpn5gAds.pickStartupAd(
                ads(userAds = listOf(userAd(enabled = false))),
                emptyMap(),
                10,
            )
        )
        // Total cap reached (3 completed views for the gift ad).
        assertNull(
            Vpn5gAds.pickStartupAd(
                ads(userAds = listOf(userAd(id = "gift-332984", max = 3))),
                mapOf("gift-332984" to Vpn5gAds.AdImpressions(total = 3)),
                10,
            )
        )
        // Per-day cap reached.
        assertNull(
            Vpn5gAds.pickStartupAd(
                ads(userAds = listOf(userAd(perDay = 1))),
                mapOf(
                    "ad-user-1" to Vpn5gAds.AdImpressions(
                        total = 1,
                        day = java.time.LocalDate.now().toString(),
                        today = 1,
                    )
                ),
                10,
            )
        )
        // Outside its hour windows.
        assertNull(
            Vpn5gAds.pickStartupAd(
                ads(userAds = listOf(userAd(windows = listOf(listOf(9, 12))))),
                emptyMap(),
                15,
            )
        )
        // Redeemed on this device: the gift ad never advertises
        // itself to its own buyer.
        assertNull(
            Vpn5gAds.pickStartupAd(
                ads(userAds = listOf(userAd(id = "gift-332984"))),
                emptyMap(),
                10,
                redeemedCodes = setOf("332984"),
            )
        )
    }

    // -- Redeemed-ad skip (v1.1.36) -------------------------------------------

    @Test
    fun test_redeemed_gift_ad_is_never_due() {
        val gift = userAd(id = "gift-332984")
        assertTrue(Vpn5gAds.isUserAdDue(gift, Vpn5gAds.AdImpressions(), 10))
        // Redeemed locally: the same ad is never due again.
        assertFalse(
            Vpn5gAds.isUserAdDue(
                gift, Vpn5gAds.AdImpressions(), 10, redeemedCodes = setOf("332984")
            )
        )
        // Case-insensitive, and the id may BE the code.
        assertFalse(
            Vpn5gAds.isUserAdDue(
                userAd(id = "GIFT-332984"), Vpn5gAds.AdImpressions(), 10,
                redeemedCodes = setOf("332984"),
            )
        )
        assertFalse(
            Vpn5gAds.isUserAdDue(
                userAd(id = "332984"), Vpn5gAds.AdImpressions(), 10,
                redeemedCodes = setOf("332984"),
            )
        )
        // A different code does not skip it.
        assertTrue(
            Vpn5gAds.isUserAdDue(
                gift, Vpn5gAds.AdImpressions(), 10, redeemedCodes = setOf("123456")
            )
        )
        // An empty redeemed set changes nothing.
        assertTrue(
            Vpn5gAds.isUserAdDue(
                gift, Vpn5gAds.AdImpressions(), 10, redeemedCodes = emptySet()
            )
        )
    }

    @Test
    fun test_pick_interstitial_skips_redeemed_user_ad() {
        // The redeemed gift ad is skipped and the admin ad shows.
        val picked = Vpn5gAds.pickInterstitial(
            ads(userAds = listOf(userAd(id = "gift-332984"))),
            emptyMap(),
            10,
            redeemedCodes = setOf("332984"),
        )
        assertTrue(picked?.isUserAd == false)
        assertEquals("ad-1", picked?.id)
        // Without the redemption the gift ad wins.
        val unredeemed = Vpn5gAds.pickInterstitial(
            ads(userAds = listOf(userAd(id = "gift-332984"))),
            emptyMap(),
            10,
        )
        assertTrue(unredeemed?.isUserAd == true)
        assertEquals("gift-332984", unredeemed?.id)
    }

    @Test
    fun test_record_impression_rolls_per_day_over() {
        val empty = Vpn5gAds.AdImpressionStore()
        val once = Vpn5gAds.recordImpression(empty, "ad-1", "2026-11-24")
        assertEquals(1, once.entries["ad-1"]?.total)
        assertEquals("2026-11-24", once.entries["ad-1"]?.day)
        assertEquals(1, once.entries["ad-1"]?.today)
        val twice = Vpn5gAds.recordImpression(once, "ad-1", "2026-11-24")
        assertEquals(2, twice.entries["ad-1"]?.total)
        assertEquals(2, twice.entries["ad-1"]?.today)
        val nextDay = Vpn5gAds.recordImpression(twice, "ad-1", "2026-11-25")
        assertEquals(3, nextDay.entries["ad-1"]?.total)
        assertEquals("2026-11-25", nextDay.entries["ad-1"]?.day)
        assertEquals(1, nextDay.entries["ad-1"]?.today)
        // A blank id records nothing.
        assertEquals(empty, Vpn5gAds.recordImpression(empty, "  ", "2026-11-24"))
        // Other ads are untouched.
        val other = Vpn5gAds.recordImpression(once, "ad-2", "2026-11-24")
        assertEquals(1, other.entries["ad-1"]?.total)
        assertEquals(1, other.entries["ad-2"]?.total)
    }

    // -- Premium daily cap (v1.1.30) --------------------------------------------

    @Test
    fun test_premium_daily_cap_reached_by_any_ad_today() {
        val today = "2026-11-26"
        val empty = Vpn5gAds.AdImpressionStore()
        assertFalse(Vpn5gAds.premiumDailyCapReached(empty, today))
        // One impression of any ad today fills the premium slot.
        val once = Vpn5gAds.recordImpression(empty, "ad-1", today)
        assertTrue(Vpn5gAds.premiumDailyCapReached(once, today))
        // A link-bearing announcement consumes the same slot.
        val announced = Vpn5gAds.recordImpression(
            empty, Vpn5gAds.announcementImpressionId("ann-1"), today,
        )
        assertTrue(Vpn5gAds.premiumDailyCapReached(announced, today))
        // Yesterday's impressions do not count.
        assertFalse(Vpn5gAds.premiumDailyCapReached(once, "2026-11-27"))
        assertEquals(1, Vpn5gAds.PREMIUM_DAILY_AD_CAP)
    }

    @Test
    fun test_premium_interstitial_blocked_after_daily_slot_used() {
        val today = "2026-11-26"
        // Config includes subscribers (applies_to_free_only = false).
        val config = ads(interstitial(freeOnly = false))
        // No impression yet today: the one daily ad may show.
        assertTrue(
            Vpn5gAds.shouldShowInterstitial(
                config, 1, true, false, Vpn5gAds.AdImpressionStore(), today,
            )
        )
        // Slot used (by an ad or an announcement): no more today.
        val used = Vpn5gAds.recordImpression(
            Vpn5gAds.AdImpressionStore(),
            Vpn5gAds.announcementImpressionId("ann-1"),
            today,
        )
        assertFalse(
            Vpn5gAds.shouldShowInterstitial(config, 1, true, false, used, today)
        )
        // Free users are unaffected by the premium cap.
        assertTrue(
            Vpn5gAds.shouldShowInterstitial(config, 1, false, false, used, today)
        )
        // A new day resets the slot.
        assertTrue(
            Vpn5gAds.shouldShowInterstitial(config, 1, true, false, used, "2026-11-27")
        )
    }

    @Test
    fun test_update_announcement_ids() {
        // v1.1.42 (item 8): update announcements reach everyone.
        assertTrue(Vpn5gAds.isUpdateAnnouncement(AnnouncementRemote(id = "update-1.1.42")))
        assertTrue(
            Vpn5gAds.isUpdateAnnouncement(
                AnnouncementRemote(id = "update-1.1.41-20261207")
            )
        )
        assertFalse(Vpn5gAds.isUpdateAnnouncement(AnnouncementRemote(id = "v1.1.41-20261207")))
        assertFalse(Vpn5gAds.isUpdateAnnouncement(AnnouncementRemote(id = "gift-332984")))
        assertFalse(Vpn5gAds.isUpdateAnnouncement(AnnouncementRemote(id = null)))
        assertFalse(Vpn5gAds.isUpdateAnnouncement(null))
    }
}
