package com.v2ray.ang.handler.vpn5g

/**
 * Interstitial + user-ad decisions (v1.1.15).
 *
 * Pure Kotlin — no Android APIs (callers pass the monotonic-clock
 * values and the local hour in) — so every rule is covered by JVM
 * unit tests in Vpn5gAdsTest.
 *
 * Forced-ad rule (Aref's master spec): the FIRST connection in an app
 * session has NO forced ad. After the user disconnects and connects
 * for the SECOND time, the full-screen interstitial shows BEFORE the
 * VPN starts, and the VPN starts ONLY after the ad is fully viewed
 * (countdown completes). Closing the ad early means the view is
 * INCOMPLETE and the connection must NOT start. Subscribers skip the
 * forced ad unless the remote config says otherwise. The countdown
 * runs on the MONOTONIC clock (elapsedRealtime), never the wall
 * clock, so changing the phone's time cannot bypass it.
 *
 * Everything commercial comes from the remote app_config.json
 * ([AdsRemote]): ad content, link, duration, schedule and prices.
 * No ad content or price is ever hardcoded here. When the config
 * publishes no ad, no ad is shown.
 */
object Vpn5gAds {

    /** Admin-set interstitial duration bounds (seconds). */
    const val MIN_DURATION_SECONDS = 1
    const val MAX_DURATION_SECONDS = 20

    /**
     * Reconnect interstitial bounds (v1.1.43, item 1, Aref's order):
     * the ad shown before a reconnect after the free 30-minute
     * session ends runs 5..15 seconds — the ad's own configured
     * duration, clamped into that window (below 5 → 5, above 15 →
     * 15). The connect-count interstitial keeps the 1..20 s range.
     */
    const val RECONNECT_MIN_DURATION_SECONDS = 5
    const val RECONNECT_MAX_DURATION_SECONDS = 15

    /**
     * Fixed duration of the startup gift ad (v1.1.43, item 6,
     * Aref's order «اینم اولین تبلیغ بعد هر استارت زدن باشه ، در حد
     * ۵ ثانیه»): the first ad after every app start runs about
     * 5 seconds — a fixed value, never the shared interstitial
     * duration.
     */
    const val STARTUP_AD_DURATION_SECONDS = 5

    /** Duration when the config enables the interstitial but sets none. */
    const val DEFAULT_DURATION_SECONDS = 10

    /** First connect number that may show a forced ad (connect #1 never does). */
    const val DEFAULT_SHOW_FROM_CONNECT_NUMBER = 2

    /** One resolved interstitial, ready for the UI. */
    data class InterstitialAdUi(
        val id: String,
        val text: String?,
        val imageUrl: String?,
        val linkUrl: String?,
        val durationSeconds: Int,
        /** True when this is a user-submitted ad (scheduled impressions). */
        val isUserAd: Boolean,
    )

    /** Impression counters the app persists per ad id. */
    data class AdImpressions(
        val total: Int = 0,
        /** Local date ("yyyy-MM-dd") the [today] count belongs to. */
        val day: String = "",
        val today: Int = 0,
    )

    /** The persisted impression store: ad id -> counters. */
    data class AdImpressionStore(
        val entries: Map<String, AdImpressions> = emptyMap(),
    )

    /**
     * Clamps an admin-set duration to the allowed range. The
     * connect-count interstitial uses the default 1..20 seconds;
     * the reconnect interstitial (v1.1.43, item 1) passes 5..15 s,
     * so a reconnect ad never runs shorter than 5 s or longer
     * than 15 s whatever the config says.
     */
    fun clampDuration(
        seconds: Int?,
        minSeconds: Int = MIN_DURATION_SECONDS,
        maxSeconds: Int = MAX_DURATION_SECONDS,
    ): Int {
        val s = seconds ?: DEFAULT_DURATION_SECONDS
        return s.coerceIn(minSeconds, maxSeconds)
    }

    /**
     * Whether the background server-list refresh starts behind the
     * reconnect interstitial (v1.1.43, item 1, refinement 2,
     * Aref's order «در حین این که تبلیغ نشون داده میشه پشت پرده
     * بروزرسانی سرور بشه»): only when the ad is the timer-expiry
     * reconnect ad, and only when no refresh is already running —
     * an in-flight refresh is left to finish, never duplicated.
     * Pure, JVM-tested. The refresh itself is the app's normal
     * [Vpn5gSync.refresh] (same sources, dedup, caps, cache
     * write), started by the ViewModel; a failure is silent and
     * the reconnect falls back to the existing list.
     */
    fun shouldRefreshBehindReconnectAd(
        timerAdDue: Boolean,
        isRefreshing: Boolean,
    ): Boolean = timerAdDue && !isRefreshing

    /** Hard daily cap of ads/announcements for premium users (v1.1.30). */
    const val PREMIUM_DAILY_AD_CAP = 1

    /**
     * True when a premium user already saw an ad (or a link-bearing
     * announcement recorded under an `announcement:` id) TODAY
     * (v1.1.30, Aref's order: premium users get at most ONE ad or
     * link announcement per day). The cap is per USER per day —
     * impressions are summed across every ad id whose stored day is
     * [today]. Pure, JVM-tested.
     */
    fun premiumDailyCapReached(
        store: AdImpressionStore,
        today: String = java.time.LocalDate.now().toString(),
    ): Boolean {
        val shownToday = store.entries.values.sumOf { impressions ->
            if (impressions.day == today) impressions.today else 0
        }
        return shownToday >= PREMIUM_DAILY_AD_CAP
    }

    /** Impression id under which a shown announcement consumes the premium daily slot. */
    fun announcementImpressionId(dismissKey: String): String = "announcement:$dismissKey"

    /**
     * Update announcements reach EVERYONE (v1.1.42, item 8, Aref's order):
     * free users AND subscribers. The bot publishes them with an `update-`
     * id prefix (e.g. `update-1.1.42`); the premium daily cap must never
     * hide them and showing one must not consume the premium slot either.
     * Pure, JVM-tested.
     */
    const val UPDATE_ANNOUNCEMENT_ID_PREFIX = "update-"

    /** True when [announcement] is an app-update announcement (id prefix `update-`). */
    fun isUpdateAnnouncement(announcement: AnnouncementRemote?): Boolean {
        val id = announcement?.id?.trim().orEmpty()
        return id.startsWith(UPDATE_ANNOUNCEMENT_ID_PREFIX)
    }

    /**
     * Whether a forced interstitial is due on the NEXT connect.
     * [completedSessions] counts sessions STARTED so far in this app
     * session, so the upcoming connect is number completedSessions + 1.
     * The admin tunes the frequency with
     * [InterstitialAdRemote.show_from_connect_number] and may include
     * subscribers with [InterstitialAdRemote.applies_to_free_only]
     * false (default true = free tier only).
     *
     * v1.1.30: a premium user (subscriber or gift) the config DOES
     * include still gets at most ONE ad per day — when
     * [premiumDailyCapReached] says today's slot is used (by an ad
     * or a link-bearing announcement), no interstitial shows.
     *
     * v1.1.43 (item 1b): [timerAdDue] is an additional due condition
     * alongside the connect count — a free user's 30-minute session
     * just ended (Vpn5gTimer), so the next connect owes ONE
     * fullscreen ad first, whatever the connect number is. It never
     * applies to subscribers or the gift tier (no timer there), and
     * it still needs the interstitial enabled in the config — when
     * nothing is due or enabled, the connect starts at once.
     */
    fun shouldShowInterstitial(
        ads: AdsRemote?,
        completedSessions: Int,
        isSubscriber: Boolean,
        isGift: Boolean,
        impressions: AdImpressionStore = AdImpressionStore(),
        today: String = java.time.LocalDate.now().toString(),
        timerAdDue: Boolean = false,
    ): Boolean {
        val interstitial = ads?.interstitial ?: return false
        if (interstitial.enabled != true) return false
        if (timerAdDue && !isSubscriber && !isGift) return true
        val from = (interstitial.show_from_connect_number
            ?: DEFAULT_SHOW_FROM_CONNECT_NUMBER).coerceAtLeast(1)
        if (completedSessions + 1 < from) return false
        if (interstitial.applies_to_free_only != false && (isSubscriber || isGift)) return false
        if ((isSubscriber || isGift) && premiumDailyCapReached(impressions, today)) {
            return false
        }
        return true
    }

    /**
     * Seconds left on an interstitial countdown, from the MONOTONIC
     * clock: [deadlineRealtimeMs] was fixed at show time as
     * elapsedRealtime() + duration*1000. The wall clock is never
     * consulted, so changing the phone's time cannot shorten the ad.
     * Ceiling so the countdown reads the full duration at the start
     * and reaches 0 exactly when the view completes.
     */
    fun remainingSeconds(
        deadlineRealtimeMs: Long,
        nowRealtimeMs: Long,
        durationSeconds: Int,
    ): Long {
        val remainingMs = deadlineRealtimeMs - nowRealtimeMs
        if (remainingMs <= 0L) return 0L
        return (remainingMs + 999L) / 1000L
    }

    /**
     * True when a user-ad id belongs to a code the user already
     * redeemed locally (v1.1.36): the ad id ends with the redeemed
     * code, case-insensitive — the gift ad "gift-332984" matches
     * code "332984", and an ad id that IS the code matches too. A
     * blank id or an empty redeemed set never matches. Pure,
     * JVM-tested.
     */
    fun isAdRedeemed(adId: String?, redeemedCodes: Set<String>): Boolean {
        val id = adId?.trim().orEmpty()
        if (id.isEmpty() || redeemedCodes.isEmpty()) return false
        return redeemedCodes.any { code ->
            code.isNotBlank() && id.endsWith(code.trim(), ignoreCase = true)
        }
    }

    /**
     * Whether a user-submitted ad is due right now: approved + enabled,
     * under its total cap, under its per-day cap, and inside one of its
     * hour windows (when windows are published). [hour] is the device
     * local hour 0..23. No windows published = any hour. Hour windows
     * are [start, end) pairs — start inclusive, end exclusive — so
     * [9, 12] means 09:00–11:59. Never shows more impressions than
     * purchased: the caps are the purchased amounts. The per-day cap
     * counts only impressions from [today] ("yyyy-MM-dd"): a stored
     * count from an earlier day rolls over to 0, so a new day never
     * stays blocked by yesterday's impressions.
     * v1.1.36: an ad whose code the user already redeemed locally
     * ([redeemedCodes], from [Vpn5gPromoCodes.redeemedLocally]) is
     * never due again — a bought gift code must not keep advertising
     * itself to its own buyer. The match is the ad id ending with
     * the redeemed code, case-insensitive ("gift-332984" ends with
     * "332984"); an empty set changes nothing.
     */
    fun isUserAdDue(
        ad: UserAdRemote,
        impressions: AdImpressions,
        hour: Int,
        today: String = java.time.LocalDate.now().toString(),
        redeemedCodes: Set<String> = emptySet(),
    ): Boolean {
        if (ad.enabled != true || ad.approved != true) return false
        if (isAdRedeemed(ad.id, redeemedCodes)) return false
        val max = ad.max_impressions
        if (max != null && impressions.total >= max) return false
        val perDay = ad.impressions_per_day
        val todayCount = if (impressions.day == today) impressions.today else 0
        if (perDay != null && todayCount >= perDay) return false
        val windows = ad.hour_windows
        if (windows.isNullOrEmpty()) return true
        return windows.any { window ->
            val start = window.getOrNull(0) ?: return@any false
            val end = window.getOrNull(1) ?: return@any false
            hour in start until end
        }
    }

    /**
     * Which interstitial to show on a reconnect: a due user-submitted
     * ad first (the bot orders them by schedule), else the admin
     * interstitial. Null when nothing is due or enabled — then the
     * connect starts at once, with no ad. User ads use the same
     * admin-set interstitial duration.
     * v1.1.43 (item 1, refinement 1): when [timerAdDue] is true the
     * ad is the reconnect ad after the free 30-minute session, so
     * its duration is the ad's own configured duration clamped to
     * 5..15 seconds; the connect-count flow keeps the 1..20 s range.
     */
    fun pickInterstitial(
        ads: AdsRemote?,
        impressionsById: Map<String, AdImpressions>,
        hour: Int,
        today: String = java.time.LocalDate.now().toString(),
        redeemedCodes: Set<String> = emptySet(),
        timerAdDue: Boolean = false,
    ): InterstitialAdUi? {
        val duration = if (timerAdDue) {
            clampDuration(
                ads?.interstitial?.duration_seconds,
                RECONNECT_MIN_DURATION_SECONDS,
                RECONNECT_MAX_DURATION_SECONDS,
            )
        } else {
            clampDuration(ads?.interstitial?.duration_seconds)
        }
        val userAd = ads?.user_ads
            ?.filter {
                isUserAdDue(
                    it,
                    impressionsById[it.id.orEmpty()] ?: AdImpressions(),
                    hour,
                    today,
                    redeemedCodes,
                )
            }
            ?.firstOrNull()
        if (userAd != null) {
            return InterstitialAdUi(
                id = userAd.id?.takeIf { it.isNotBlank() } ?: "user-ad",
                text = userAd.text,
                imageUrl = userAd.image_url,
                linkUrl = userAd.link_url,
                durationSeconds = duration,
                isUserAd = true,
            )
        }
        val interstitial = ads?.interstitial
        if (interstitial?.enabled == true) {
            val hasContent = !interstitial.text.isNullOrBlank() ||
                !interstitial.image_url.isNullOrBlank()
            if (hasContent) {
                return InterstitialAdUi(
                    id = interstitial.id?.takeIf { it.isNotBlank() }
                        ?: "admin-interstitial",
                    text = interstitial.text,
                    imageUrl = interstitial.image_url,
                    linkUrl = interstitial.link_url,
                    durationSeconds = duration,
                    isUserAd = false,
                )
            }
        }
        return null
    }

    /**
     * Which ad to show FIRST after an app start (v1.1.43, item 6,
     * Aref's order «اینم اولین تبلیغ بعد هر استارت زدن باشه ، در حد
     * ۵ ثانیه»): the first due user-submitted ad (e.g. the gift ad),
     * at a fixed 5 seconds — never the shared interstitial duration.
     * Null when no user ad is due (capped, redeemed, unapproved,
     * outside its hour windows, over its per-day cap): the startup
     * slot then stays empty and nothing replaces the ad. The admin
     * interstitial is NEVER picked here — it stays connect-only.
     * The caller gates to free users and to once per launch.
     */
    fun pickStartupAd(
        ads: AdsRemote?,
        impressionsById: Map<String, AdImpressions>,
        hour: Int,
        today: String = java.time.LocalDate.now().toString(),
        redeemedCodes: Set<String> = emptySet(),
    ): InterstitialAdUi? {
        val userAd = ads?.user_ads
            ?.filter {
                isUserAdDue(
                    it,
                    impressionsById[it.id.orEmpty()] ?: AdImpressions(),
                    hour,
                    today,
                    redeemedCodes,
                )
            }
            ?.firstOrNull() ?: return null
        return InterstitialAdUi(
            id = userAd.id?.takeIf { it.isNotBlank() } ?: "user-ad",
            text = userAd.text,
            imageUrl = userAd.image_url,
            linkUrl = userAd.link_url,
            durationSeconds = STARTUP_AD_DURATION_SECONDS,
            isUserAd = true,
        )
    }

    /**
     * Records one completed (fully viewed) impression for [adId],
     * rolling the per-day count over on a new [today] ("yyyy-MM-dd").
     * Pure, JVM-tested.
     */
    fun recordImpression(
        store: AdImpressionStore,
        adId: String,
        today: String,
    ): AdImpressionStore {
        if (adId.isBlank()) return store
        val current = store.entries[adId] ?: AdImpressions()
        val todayCount = if (current.day == today) current.today else 0
        val updated = current.copy(
            total = current.total + 1,
            day = today,
            today = todayCount + 1,
        )
        return store.copy(entries = store.entries + (adId to updated))
    }
}
