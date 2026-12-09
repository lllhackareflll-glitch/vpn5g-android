package com.v2ray.ang.handler.vpn5g

/**
 * VPN 5G constants: remote endpoints, links, and the free tier.
 *
 * Free tier (v1.1.2): after each sync/ping, the [FREE_SERVER_COUNT]
 * fastest-pinging configs are free; every other config is premium-locked.
 * The free set is computed from measured pings in
 * [Vpn5gSync.loadGroupedServers] — never by country, and never invented.
 */
object Vpn5gConstants {
    /**
     * Live curated list (v1.1.38): moved from Hugging Face to the
     * same public Supabase bucket as APP_CONFIG — the HF account
     * (taha97kh) was locked for a ToS violation on 2026-12-03 and
     * the HF URL has returned 401 since then, so fresh installs
     * refreshed thin (the 800+ pool was the GitHub repos, slow /
     * filtered from Iran). The file format is unchanged
     * ([Vpn5gSync.parseLiveJson] still keys on this constant).
     */
    const val LIVE_JSON = "https://atvcpfnnmwguhjvhbbfj.supabase.co/storage/v1/object/public/vpn5g-config/live_configs.json"
    /**
     * Plain config-URI list (v1.1.38): same move as [LIVE_JSON] —
     * the bot publishes sub.txt to the Supabase bucket; the
     * pipeline ([Vpn5gSync.decodeSubscriptionBody]) is unchanged.
     */
    const val SUB_TXT = "https://atvcpfnnmwguhjvhbbfj.supabase.co/storage/v1/object/public/vpn5g-config/sub.txt"
    const val APP_CONFIG = "https://atvcpfnnmwguhjvhbbfj.supabase.co/storage/v1/object/public/vpn5g-config/app_config.json"

    /** Primary GitHub source: verified working nodes, auto-updates every 15 min. */
    const val GITHUB_SOURCE_1 =
        "https://raw.githubusercontent.com/0xRadikal/Free-v2ray-Configs/main/verified/configs.txt"

    /** Fallback GitHub source: large unverified pool. */
    const val GITHUB_SOURCE_2 =
        "https://raw.githubusercontent.com/barry-far/V2ray-Config/main/All_Configs_Sub.txt"

    /**
     * GitHub source (v1.1.6): bundle for censored networks — REALITY /
     * XTLS-Vision first. Plain text, ~2,800 configs. Verified live
     * 2026-11-23: 2,817 of 3,000 lines parse, 15/15 sampled TCP connects.
     */
    const val GITHUB_SOURCE_3 =
        "https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/iran.txt"

    /**
     * GitHub source (v1.1.6): best-scored bundle — only from sources
     * scoring 85+, every proxy proved with a real TLS tunnel. Plain
     * text, 2,000 configs, generated 2026-11-22. Verified live
     * 2026-11-23: 1,998 of 2,000 lines parse, 15/15 sampled TCP connects.
     */
    const val GITHUB_SOURCE_4 =
        "https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/best.txt"

    /**
     * GitHub source (v1.1.6): 2,000 configs, refreshed every 30 minutes.
     * Plain text. Verified live 2026-11-23: 1,986 of 2,000 lines parse,
     * 15/15 sampled TCP connects.
     */
    const val GITHUB_SOURCE_5 =
        "https://raw.githubusercontent.com/Alirewa/V2ray-Configs/main/config.txt"

    /**
     * GitHub source (v1.1.6): best configs by test results, 200 entries.
     * Base64-wrapped — decoded by [Vpn5gSync.decodeSubscriptionBody].
     * Verified live 2026-11-23: 200 of 200 lines parse after decoding,
     * 15/15 sampled TCP connects.
     */
    const val GITHUB_SOURCE_6 =
        "https://raw.githubusercontent.com/MatinGhanbari/v2ray-configs/main/subscriptions/v2ray/super-sub.txt"

    /**
     * GitHub sources 7–19 (v1.1.34, Aref's order: «از مخازن
     * گیت‌هاب و سایت‌هایی که کانفیگ می‌زارن هم استفاده کنه واسه
     * جمع‌آوری کانفیگ‌های بیشتر و سالم»): more well-known public
     * config repos so the pool has more healthy configs. Every
     * URL below was verified live via the GitHub API on
     * 2026-11-26 (file exists; sample lines parse as
     * vmess/vless/trojan/ss URIs with the existing pipeline —
     * counts in the 1.1.34 release log). All are capped sources
     * (spread-sampled ping), fetched in parallel with the same
     * bounded timeouts, so refresh stays inside its budget;
     * configs with no measured ping never appear, as always.
     * Rejected after verification: MhdiTaheri/V2rayCollector,
     * SoliSpirit/v2ray-configs, Epodonios/v2ray-configs,
     * 10ium/V2ray-Config, itsyebekhe/PSG, Au1rxx/Free-V2ray-Config,
     * Surfboardv2ray/TGParse (404 at the checked paths);
     * mahdibland sub_merge_base64.txt (same content as
     * sub_merge.txt, base64-wrapped — duplicate); Pawdroid/
     * Free-servers (4.8 KB, no plain URIs).
     */
    const val GITHUB_SOURCE_7 =
        "https://raw.githubusercontent.com/barry-far/V2ray-Config/main/Sub1.txt"
    const val GITHUB_SOURCE_8 =
        "https://raw.githubusercontent.com/barry-far/V2ray-Config/main/Sub2.txt"
    const val GITHUB_SOURCE_9 =
        "https://raw.githubusercontent.com/barry-far/V2ray-Config/main/Sub3.txt"
    const val GITHUB_SOURCE_10 =
        "https://raw.githubusercontent.com/barry-far/V2ray-Config/main/Sub4.txt"
    const val GITHUB_SOURCE_11 =
        "https://raw.githubusercontent.com/barry-far/V2ray-Config/main/Sub5.txt"
    const val GITHUB_SOURCE_12 =
        "https://raw.githubusercontent.com/barry-far/V2ray-Config/main/Sub6.txt"
    const val GITHUB_SOURCE_13 =
        "https://raw.githubusercontent.com/barry-far/V2ray-Config/main/Sub7.txt"
    const val GITHUB_SOURCE_14 =
        "https://raw.githubusercontent.com/barry-far/V2ray-Config/main/Sub8.txt"
    const val GITHUB_SOURCE_15 =
        "https://raw.githubusercontent.com/mahdibland/V2RayAggregator/master/sub/sub_merge.txt"
    const val GITHUB_SOURCE_16 =
        "https://raw.githubusercontent.com/Kwinshadow/TelegramV2rayCollector/main/sublinks/mix.txt"
    const val GITHUB_SOURCE_17 =
        "https://raw.githubusercontent.com/ndsphonemy/proxy-sub/main/speed.txt"
    const val GITHUB_SOURCE_18 =
        "https://raw.githubusercontent.com/ALIILAPRO/v2rayNG-Config/main/server.txt"
    const val GITHUB_SOURCE_19 =
        "https://raw.githubusercontent.com/roosterkid/openproxylist/main/V2RAY_RAW.txt"

    /**
     * GitHub sources 20–26 (v1.1.41): top tier of the worldwide
     * config hunt — verified live 2026-12-06 (14 verified, 13
     * published to the remote app_config `config_sources`, which the
     * app merges on every refresh, so no release is needed for
     * those; these seven are baked in so a fresh install has them
     * even before the first remote config arrives). All are capped
     * sources (spread-sampled ping), fetched in parallel with the
     * same bounded timeouts. NOT baked in: miladtahanian
     * ShadowSocks.txt (4.07 MB) — remote-only.
     */
    const val GITHUB_SOURCE_20 =
        "https://raw.githubusercontent.com/Au1rxx/free-vpn-subscriptions/main/output/v2ray-base64.txt"
    const val GITHUB_SOURCE_21 =
        "https://raw.githubusercontent.com/miladtahanian/V2RayScrapeByCountry/main/output_configs/Vless.txt"
    const val GITHUB_SOURCE_22 =
        "https://raw.githubusercontent.com/miladtahanian/V2RayScrapeByCountry/main/output_configs/Trojan.txt"
    const val GITHUB_SOURCE_23 =
        "https://raw.githubusercontent.com/miladtahanian/V2RayScrapeByCountry/main/output_configs/Vmess.txt"
    const val GITHUB_SOURCE_24 =
        "https://raw.githubusercontent.com/MohammadBahemmat/V2ray-Collector/main/all_servers.txt"
    const val GITHUB_SOURCE_25 =
        "https://raw.githubusercontent.com/MohammadBahemmat/V2ray-Collector/main/servers/vless_servers.txt"
    const val GITHUB_SOURCE_26 =
        "https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/reality.txt"

    /** Default config sources, in order. Extra sources may come from app_config.json. */
    val DEFAULT_CONFIG_SOURCES = listOf(
        LIVE_JSON,
        SUB_TXT,
        GITHUB_SOURCE_1,
        GITHUB_SOURCE_2,
        GITHUB_SOURCE_3,
        GITHUB_SOURCE_4,
        GITHUB_SOURCE_5,
        GITHUB_SOURCE_6,
        GITHUB_SOURCE_7,
        GITHUB_SOURCE_8,
        GITHUB_SOURCE_9,
        GITHUB_SOURCE_10,
        GITHUB_SOURCE_11,
        GITHUB_SOURCE_12,
        GITHUB_SOURCE_13,
        GITHUB_SOURCE_14,
        GITHUB_SOURCE_15,
        GITHUB_SOURCE_16,
        GITHUB_SOURCE_17,
        GITHUB_SOURCE_18,
        GITHUB_SOURCE_19,
        GITHUB_SOURCE_20,
        GITHUB_SOURCE_21,
        GITHUB_SOURCE_22,
        GITHUB_SOURCE_23,
        GITHUB_SOURCE_24,
        GITHUB_SOURCE_25,
        GITHUB_SOURCE_26,
    )

    /**
     * Large GitHub files: only a spread of [GITHUB_SOURCE_PING_CAP]
     * lines is ping-tested per refresh (see Vpn5gSync.refresh).
     * The Supabase live lists are small and always fully ping-tested.
     */
    val CAPPED_SOURCES = setOf(
        GITHUB_SOURCE_1,
        GITHUB_SOURCE_2,
        GITHUB_SOURCE_3,
        GITHUB_SOURCE_4,
        GITHUB_SOURCE_5,
        GITHUB_SOURCE_6,
        GITHUB_SOURCE_7,
        GITHUB_SOURCE_8,
        GITHUB_SOURCE_9,
        GITHUB_SOURCE_10,
        GITHUB_SOURCE_11,
        GITHUB_SOURCE_12,
        GITHUB_SOURCE_13,
        GITHUB_SOURCE_14,
        GITHUB_SOURCE_15,
        GITHUB_SOURCE_16,
        GITHUB_SOURCE_17,
        GITHUB_SOURCE_18,
        GITHUB_SOURCE_19,
        GITHUB_SOURCE_20,
        GITHUB_SOURCE_21,
        GITHUB_SOURCE_22,
        GITHUB_SOURCE_23,
        GITHUB_SOURCE_24,
        GITHUB_SOURCE_25,
        GITHUB_SOURCE_26,
    )

    /** True when [url] is a large file whose lines are sampled, not fully ping-tested. Pure. */
    fun isCappedSource(url: String): Boolean = url in CAPPED_SOURCES

    /**
     * Ping-test cap per GitHub source per refresh. The GitHub files are large
     * (344 KB / 2.1 MB, thousands of lines); only a spread of at most this many
     * lines is ping-tested so a refresh stays fast. live_configs.json (41
     * entries) is always fully ping-tested.
     */
    const val GITHUB_SOURCE_PING_CAP = 300

    const val BOT_URL = "https://t.me/VPN5G_IRBot"
    const val CHANNEL_URL = "https://t.me/VPNCRACKNET"
    const val SUPPORT_URL = "https://t.me/Aref_5G"
    /**
     * Online-support deep link (v1.1.14): opens the bot with a support
     * start-param so the user lands on support directly. The bot must
     * handle `start=support` (otherwise it lands on the main menu,
     * where پشتیبانی is one tap away). Bot membership cannot be
     * verified app-side — the app has no Telegram identity — so the
     * button opens the bot and the bot handles membership.
     */
    const val SUPPORT_BOT_URL = "https://t.me/VPN5G_IRBot?start=support"

    /**
     * Buy deep link for a plan (v1.1.15, unique-amount contract): the
     * app passes the selected plan id to the bot
     * (`start=buy_sub_1` … `start=buy_sub_12`); the bot generates the
     * UNIQUE payable amount for that order (non-round: base price +
     * unique suffix) and tells the user — the app never shows a round
     * plan price as the amount to pay in a payment context, and never
     * generates a unique amount itself (uniqueness must be
     * coordinated by the bot to avoid collisions).
     */
    fun buyUrl(planId: String): String = "$BOT_URL?start=buy_${planId.trim()}"

    const val SUBSCRIPTION_REMARKS = "VPN5G IRBOT"

    /** Free tier: this many fastest-pinging configs are free (v1.1.2). */
    const val FREE_SERVER_COUNT = 20

    /**
     * Standby pool (v1.1.17, raised v1.1.18): servers waiting to
     * switch must ALWAYS be at least 20 — Aref's 2026-11-25 order
     * §1 (≥20 ready free servers; the old ">10" requirement is
     * superseded). The free tier's real-verified pool is topped up
     * (extra probe batches) until at least this many servers are
     * verified and ready, whenever the sources can supply them.
     */
    const val STANDBY_POOL_MIN = 20

    /** Extra probe batches the standby top-up runs at most (v1.1.17). */
    const val MAX_STANDBY_TOPUP_BATCHES = 2

    /**
     * GIFT tier (v1.1.14): a redeemed gift code grants this many
     * fastest-pinging configs — more than the 20 free ones, not the
     * full VIP pool — plus the countries those servers belong to, and
     * no 30-minute cutoff while the gift lasts. The gift expires when
     * its duration ends (stored at redeem time).
     */
    const val GIFT_SERVER_COUNT = 100

    /** Plan id the app stores for a gift-tier redemption (v1.1.14). */
    const val GIFT_TIER_PLAN_ID = "gift"

    /** Auto-disconnect after this long. */
    const val SESSION_LIMIT_MINUTES = 30L

    /** MMKV SETTING keys owned by VPN 5G. */
    const val KEY_APP_CONFIG_JSON = "vpn5g_app_config_json"
    const val KEY_CONNECTED_AT = "vpn5g_connected_at"
    /** JSON of the signed-in account session (email + tokens), see Vpn5gAuthService. */
    const val KEY_AUTH_SESSION_JSON = "vpn5g_auth_session_json"
    /** Redeemed promo codes, stored as a JSON array of code strings. */
    const val KEY_REDEEMED_CODES_JSON = "vpn5g_redeemed_codes_json"
    /**
     * The signed-in user's own subscription row, cached as JSON (v1.1.11):
     * status/expires_at/plan from vpn5g_registrations. A failed fetch never
     * clears it; sign-out does.
     */
    const val KEY_USER_SUBSCRIPTION_JSON = "vpn5g_user_subscription_json"
    /**
     * A subscription granted by a redeemed gift code (v1.1.12), cached as
     * JSON in the same shape: status "active", the plan id, and the expiry
     * computed from the code's gift_days at redemption time. It is the
     * LOCAL truth for a code activation; the row cache above is the
     * SERVER truth (bot-activated plans). The effective subscription is
     * the later-expiring of the two — see
     * [Vpn5gSubscriptionStatus.effectiveSubscription]. Sign-out clears
     * both; a failed row fetch never clears either.
     */
    const val KEY_REDEEMED_SUBSCRIPTION_JSON = "vpn5g_redeemed_subscription_json"
    /**
     * True while a VPN session is live (v1.1.12, "اتصال پایدار"): set when
     * the service starts, cleared only by a manual disconnect or by the
     * 30-minute timer ending a free session. BootReceiver restarts the
     * service after boot / an in-app update while this is set, so only
     * those two events — never another app — can end the connection.
     */
    const val KEY_PERSISTENT_CONNECTION = "vpn5g_persistent_connection"
    /** True once the battery-optimization exemption was asked for (v1.1.12). */
    const val KEY_BATTERY_OPT_PROMPTED = "vpn5g_battery_opt_prompted"
    /** GUID of the manually picked free server ("" = auto mode, v1.1.5 §3). */
    const val KEY_MANUAL_SERVER_GUID = "vpn5g_manual_server_guid"
    /** GUIDs of servers whose tunnel check failed in this process run. */
    const val KEY_TUNNEL_FAILED_GUIDS = "vpn5g_tunnel_failed_guids"
    /** GUIDs of servers whose tunnel check failed, kept 6h (v1.1.4 §5). */
    const val KEY_FAILED_GUIDS_JSON = "vpn5g_failed_guids_json"
    /** How long a failed server stays out of the auto picker (v1.1.4 §5). */
    const val FAILED_GUID_TTL_MS = 6L * 60L * 60L * 1000L

    /**
     * Health-score memory (v1.1.24, Lantern-inspired): JSON map of
     * server dedupeKey → score entry (see Vpn5gHealthScore). A server
     * that verified a real tunnel before outranks an equally fast
     * stranger; scores decay toward zero with a 24 h half-life so a
     * server that was good last week does not win forever.
     */
    /**
     * Executed remote-command ids (v1.1.26, contract v1): JSON array
     * of command ids already run on this device — each admin command
     * runs exactly once, even while it stays in the published array.
     * Capped (oldest pruned); see Vpn5gRemoteCommands.
     */
    const val KEY_EXECUTED_COMMAND_IDS_JSON = "vpn5g_executed_command_ids_json"
    /**
     * Free-trial records (v1.1.26): JSON map of normalized email →
     * trial start/length (see Vpn5gTrial). One trial per account;
     * sign-out does NOT clear it (the trial belongs to the account,
     * and clearing would hand out a second trial).
     */
    const val KEY_TRIAL_JSON = "vpn5g_trial_json"
    const val KEY_HEALTH_SCORES_JSON = "vpn5g_health_scores_json"
    /** Health score half-life: evidence halves every 24 h (v1.1.24). */
    const val HEALTH_HALF_LIFE_MS = 24L * 60L * 60L * 1000L
    /** Most health entries kept; oldest-updated are pruned (v1.1.24). */
    const val HEALTH_MAX_ENTRIES = 500
    /** Ping bonus per health point when ranking (ms, v1.1.24). */
    const val HEALTH_PING_BONUS_MS = 40L
    /** Health score bounds (v1.1.24). */
    const val HEALTH_SCORE_MIN = -5.0
    const val HEALTH_SCORE_MAX = 5.0

    /**
     * Warm standby pool (v1.1.24): while the VPN is idle, stored
     * profiles are real-probed in bounded batches on this interval so
     * at tap-time proven servers are already waiting (the 1.1.14
     * feel). Bounded batch + budget keep battery/data sane.
     */
    const val WARM_PROBE_INTERVAL_MS = 120_000L
    const val WARM_PROBE_BATCH = 12
    const val WARM_PROBE_BUDGET_MS = 15_000L
    /** Selected protocol filter id ("auto", "vless", "vmess", "trojan", "ss"). */
    const val KEY_PROTOCOL_FILTER = "vpn5g_protocol_filter"
    /** Last successful app-update check, epoch millis (v1.1.3, at most daily). */
    const val KEY_UPDATE_LAST_CHECK_MS = "vpn5g_update_last_check_ms"
    /** Per-operator verification history, JSON object operatorKey -> CSV of server dedupe keys (v1.1.14). */
    const val KEY_OPERATOR_HISTORY_JSON = "vpn5g_operator_history_json"
    /** Last detected operator key (v1.1.14): "wifi", "cell:irancell", "cell:mci", "cell:rightel", "cell:unknown", "other". */
    const val KEY_OPERATOR_LAST = "vpn5g_operator_last"

    /** Bundled fallback assets (assets/vpn5g/). */
    const val ASSET_FALLBACK_SERVERS = "vpn5g/fallback_servers.json"

    /**
     * v1.1.7: the auto chain has NO fixed attempt cap any more (the
     * 1.1.5 bound of 8 attempts is removed at Aref's order: "تا زمانی که
     * وصل نشده کانفینگ اتومات تمام نشود" — auto must not end until a
     * tunnel is verified). The chain keeps trying the next pinged free
     * server until one VERIFIES as a real tunnel or the user disconnects.
     * It is bounded sanely, not by a count: one pass over the whole
     * pinged free list, then a list re-refresh and continue; when a
     * refresh yields no untried candidate the chain waits with backoff
     * (see [EMPTY_POOL_BACKOFF_MS]) and refreshes again — never a hard
     * stop while untried pinged servers remain, never a FAILED state
     * while the user has not disconnected. Per-attempt timeouts, the 6h
     * failed-server exclusion and the 30-minute session timer still apply.
     */
    /** Delay between re-refreshes while the pool has no untried candidate. */
    const val EMPTY_POOL_BACKOFF_MS = 60_000L

    /**
     * Real-ping probe (v1.1.7): how many of the fastest TCP-pinged
     * candidates are put through a real through-the-proxy delay test per
     * refresh. Slightly more than [FREE_SERVER_COUNT] so the free tier
     * always has a full 20 real-pinged servers when the pool allows.
     */
    const val REAL_PING_CANDIDATES = 24

    /** Overall budget for one real-ping probe batch (v1.1.7). */
    const val REAL_PING_BUDGET_MS = 45_000L

    /**
     * MMKV SETTING key holding the dedupe keys (scheme://host:port:identity)
     * of servers that passed a real through-the-proxy ping test (v1.1.7).
     * Stored as a comma-separated list. Keyed by server identity, not by
     * GUID, so the evidence survives a refresh (GUIDs are re-issued every
     * refresh while the identity stays the same).
     */
    const val KEY_REAL_PING_KEYS_CSV = "vpn5g_real_ping_keys"

    /**
     * MMKV SETTING key holding the dedupe keys (scheme://host:port:identity)
     * of the bundled seed snapshot (v1.1.20): servers from
     * assets/vpn5g/fallback_servers.json that were TCP-verified at build
     * time. A seed server is free-eligible with an unknown ping until the
     * real probe measures it (see Vpn5gSync) — the seed is a starting
     * point, never proof: a seed server the real probe fails loses its
     * seed trust at once, and the first live publish clears the set.
     * Stored as a comma-separated list, keyed by server identity like
     * the real-ping keys.
     */
    const val KEY_SEED_SERVER_KEYS_CSV = "vpn5g_seed_server_keys"

    /**
     * Debounce after an unexpected drop before the drop detector fails
     * over to another server (v1.1.5 refinement: was a fixed 3,000 ms).
     * Intentional restarts are already excluded by suppressAutoFailover,
     * so this wait only covers a transient daemon hiccup that recovers
     * on its own; 800 ms switches servers fast while still letting a
     * self-recovering service cancel the failover. While waiting, the
     * UI stays in RETRYING (connecting family) — never Disconnected.
     */
    const val DROP_FAILOVER_DEBOUNCE_MS = 800L

    /**
     * In-session tunnel watchdog (v1.1.11; fast detection v1.1.29;
     * sub-2-second failover v1.1.34): while CONNECTED, a light
     * single-fetch exit-IP probe runs every
     * [WATCHDOG_PROBE_INTERVAL_TICKS] seconds (the 1-second ticker
     * counts them). Probe verdicts feed a leaky-bucket score (see
     * [Vpn5gWatchdogScore]): a FAILED probe adds 1.0, an UNKNOWN adds
     * 0.5 (capped so UNKNOWN alone never drops), a VERIFIED decays
     * 1.0; at [WATCHDOG_DROP_SCORE] the tunnel drops so the drop
     * detector can fail over. On the first failure a confirm probe
     * runs after [WATCHDOG_CONFIRM_DELAY_MS] instead of waiting for
     * the next tick. v1.1.34 (Aref's order: «در کمتر از ۲ ثانیه
     * کانفینگ های پینگ دار بدون قطع شدن وارد بشن؛ سویچ باید جوری
     * باشه که تونل خاموش نشه»): interval 5 s → 2 s, confirm delay
     * 2 s → 0 (immediate confirm; two consecutive failures are
     * still required, so one transient blip never switches), probe
     * timeout 3 s → 1.5 s (Vpn5gTunnelCheck). Detection of a dead
     * server (the usual fast-fail: the probe is refused/reset in
     * a few hundred ms) now lands in ~1–2 s; the switch itself is
     * the in-place core restart on the same TUN (~0.3–1 s, TUN
     * never drops). A silent blackhole (probes only fail at their
     * timeout) is the worst case: 2 s + 1.5 s + 1.5 s ≈ 5 s. The
     * full 60-second re-verification still runs alongside this as
     * the deeper check.
     */
    const val WATCHDOG_PROBE_INTERVAL_TICKS = 2
    /** Legacy name kept for the drop threshold count (v1.1.29: score-based, see [WATCHDOG_DROP_SCORE]). */
    const val WATCHDOG_MAX_CONSECUTIVE_FAILURES = 2
    /** Leaky-bucket score at which the watchdog drops the tunnel (v1.1.29). */
    const val WATCHDOG_DROP_SCORE = 2.0
    /** Delay before the confirm probe after a first failed watchdog probe (v1.1.29; 0 since v1.1.34 — immediate confirm; 2 s since v1.1.41: a 0 ms confirm ran the confirm probe back-to-back with the first, so one transient 2–4 s hiccup produced two instant failures and dropped a healthy tunnel ~4 s after connect — the false drop of item 6. The confirm now waits 2 s, so a transient blip cannot fail twice in a row). */
    const val WATCHDOG_CONFIRM_DELAY_MS = 2_000L

    /**
     * Drop failover rounds (v1.1.11; never-give-up v1.1.29): the
     * no-candidate refresh rounds are NO LONGER bounded — while the
     * switch is ON the failover keeps retrying with growing backoff
     * (see [Vpn5gAutoConnect.failoverRetryBackoffMs]) until a tunnel
     * verifies or the user disconnects. [MAX_DROP_FAILOVER_ROUNDS]
     * is kept only as the round count after which the backoff stops
     * growing (it reaches the [EMPTY_POOL_BACKOFF_MS] cap).
     */
    const val MAX_DROP_FAILOVER_ROUNDS = 3

    /**
     * Persistent-connection reconnect (v1.1.12; never-give-up
     * v1.1.29): when the service stops unexpectedly — not a manual
     * disconnect, not the 30-minute timer, not a tunnel-check stop —
     * the app re-runs the connect chain with exponential backoff.
     * Since 1.1.29 there is NO attempt cap while the switch is ON:
     * the backoff caps at [PERSISTENT_RECONNECT_MAX_BACKOFF_MS] and
     * the chain keeps retrying until a tunnel verifies or the user
     * disconnects. [MAX_PERSISTENT_RECONNECT_ATTEMPTS] is kept as
     * the counter value at which the backoff stops growing. A manual
     * disconnect cancels the pending reconnect immediately.
     */
    const val MAX_PERSISTENT_RECONNECT_ATTEMPTS = 5
    const val PERSISTENT_RECONNECT_BASE_BACKOFF_MS = 2_000L
    const val PERSISTENT_RECONNECT_MAX_BACKOFF_MS = 30_000L

    /**
     * Standby liveness during a session (v1.1.29): while CONNECTED,
     * the top [STANDBY_PROBE_K] standby candidates get a direct
     * TCP (+TLS when applicable) handshake probe on this interval —
     * no second core, the app process is excluded from the tunnel so
     * the socket measures the server from the device network. The
     * pre-ranked replacement queue keeps the best
     * [STANDBY_QUEUE_SIZE] guids so a drop switches with zero list
     * rebuild. v1.1.40 (Aref's order: always keep 10 healthy
     * configs ready): queue 5 → 10, probe 8 → 12 per round so the
     * queue of 10 actually fills when some candidates are dead.
     * v1.1.41 (item 10, smart battery): interval 30 s → 120 s and
     * the round itself is gated by [Vpn5gSweepBounds] — a full,
     * freshly-probed queue is never re-measured, so the standby
     * work costs nothing while the tunnel is healthy.
     */
    const val STANDBY_LIVENESS_INTERVAL_MS = 120_000L
    const val STANDBY_PROBE_K = 12
    const val STANDBY_QUEUE_SIZE = 10
    /** Per-candidate standby handshake timeout (v1.1.29). */
    const val STANDBY_PROBE_TIMEOUT_MS = 2_000

    /**
     * MMKV SETTING key holding the guid of a failover restart that
     * was requested but not yet confirmed running (v1.1.29). Set
     * before every failover emit, cleared when the tunnel verifies
     * or the user disconnects — so a lost SharedFlow emit or a
     * process death resumes the failover instead of stranding the
     * session on «در حال تغییر سرور...» forever.
     */
    const val KEY_PENDING_FAILOVER_GUID = "vpn5g_pending_failover_guid"

    /**
     * Daemon watchdog heartbeat (v1.1.29): the :daemon process
     * writes this epoch-millis stamp on every watchdog probe. The
     * UI process treats a heartbeat younger than
     * [DAEMON_HEARTBEAT_FRESH_MS] as "the daemon owns drop
     * detection" and stands its own watchdog/re-verify down (they
     * stay as backup for a dead daemon). Cross-process MMKV is
     * already the speed-publish channel (v1.1.15), so this reuses
     * a proven path.
     */
    const val KEY_DAEMON_WATCHDOG_HEARTBEAT_MS = "vpn5g_daemon_watchdog_heartbeat_ms"
    const val DAEMON_HEARTBEAT_FRESH_MS = 15_000L

    /**
     * Daemon failover stamp (v1.1.29): written by the daemon when
     * it starts a failover restart. While younger than
     * [DAEMON_FAILOVER_FRESH_MS] the UI verify loop must not pick
     * or emit its own failover — the daemon owns the pick.
     */
    const val KEY_DAEMON_FAILOVER_AT_MS = "vpn5g_daemon_failover_at_ms"
    const val DAEMON_FAILOVER_FRESH_MS = 90_000L

    /** Dismiss key of the app announcement the user closed (\"\" = none). */
    const val KEY_ANNOUNCEMENT_DISMISSED = "vpn5g_announcement_dismissed"

    /**
     * Terms & Conditions acceptance (v1.1.21): true once the user
     * ticked the checkbox on the startup notice's last page. Persisted
     * in MMKV — the user is never asked to re-tick on later launches.
     */
    const val KEY_TERMS_ACCEPTED = "vpn5g_terms_accepted"

    /**
     * Startup notice shown (v1.1.22, Aref 2026-11-25): true once the
     * paged notice was displayed on the first entry after install.
     * Persisted in MMKV — the notice shows ONLY on that first entry
     * and never again on later launches, including after updates.
     * The flag is written on first DISPLAY (not on dismiss), so a
     * user who kills the app mid-read still never sees it again.
     */
    const val KEY_STARTUP_NOTICE_SHOWN = "vpn5g_startup_notice_shown"

    /**
     * Language chosen (v1.1.42, item 6): true once the user picked a
     * language in the first-launch picker or the drawer. This flag —
     * NOT PREF_LANGUAGE — is the "already chosen" marker: AppLocaleManager's
     * migration pre-writes PREF_LANGUAGE = "fa" on a fresh install, so
     * PREF_LANGUAGE can never tell "missing" from "chosen". The flag is
     * written synchronously on pick and never cleared except by app-data
     * clear / reinstall.
     */
    const val KEY_LANGUAGE_CHOSEN = "vpn5g_language_chosen"

    /**
     * Live tunnel speeds, published once a second by the :daemon
     * notification job (v1.1.15, speeds root-cause fix): the UI process
     * cannot query the core itself (different process), so the daemon
     * — the single querier — publishes the rates here and the home
     * screen reads them. [KEY_SPEED_UPDATED_AT_MS] is the publish time
     * (epoch millis); a value older than 3 s means the tunnel is gone.
     */
    const val KEY_SPEED_DOWN_BPS = "vpn5g_speed_down_bps"
    const val KEY_SPEED_UP_BPS = "vpn5g_speed_up_bps"
    const val KEY_SPEED_UPDATED_AT_MS = "vpn5g_speed_updated_at_ms"

    /** Expanded locked-country groups in Premium, persisted (v1.1.15). */
    const val KEY_EXPANDED_COUNTRY_KEYS = "vpn5g_expanded_country_keys"

    /** Per-ad impression counters, JSON {adId: {total, day, today}} (v1.1.15). */
    const val KEY_AD_IMPRESSIONS_JSON = "vpn5g_ad_impressions_json"

    /**
     * Share-app referral (v1.1.30): the user's own referral code +
     * the email it belongs to, and an incoming referrer code
     * captured from a deep link, held until registration reports
     * it to the server. See [Vpn5gReferral].
     */
    const val KEY_REFERRAL_CODE = "vpn5g_referral_code"
    const val KEY_REFERRAL_CODE_EMAIL = "vpn5g_referral_code_email"
    const val KEY_PENDING_REFERRER_CODE = "vpn5g_pending_referrer_code"

    /**
     * On-device volume metering (v1.1.18, Model B): the grant key
     * (plan + expiry, see [Vpn5gVolume.grantKeyFor]) the consumption
     * counter belongs to, and the cumulative real tunnel bytes for
     * that grant. The :daemon speed job writes the counter; the UI
     * process reads it and resets it (via [Vpn5gVolumeStore]) only
     * when a new grant starts — never on app restart.
     */
    const val KEY_VOLUME_GRANT_KEY = "vpn5g_volume_grant_key"
    const val KEY_VOLUME_CONSUMED_BYTES = "vpn5g_volume_consumed_bytes"

    /**
     * Session volume counter (v1.1.33, Aref's order: «حجم مصرف شده
     * کاربر واقعی نشان داده شود»): real tunnel bytes of the CURRENT
     * connection session, accumulated by the :daemon speed job for
     * EVERY user — including the free tier, whose grant counter
     * above never runs (no grant key) and therefore always showed
     * 0. Reset by the UI process on a fresh user-initiated connect;
     * failover restarts keep counting (same session).
     */
    const val KEY_VOLUME_SESSION_BYTES = "vpn5g_volume_session_bytes"

    /**
     * Server usage-sync report thresholds (v1.1.42, item 3): the 1 s
     * ticker reports the local counter to Supabase when it grew by at
     * least this much since the last report, or when this long passed
     * while the tunnel runs. Best-effort; a failed report changes nothing.
     */
    const val USAGE_REPORT_MIN_BYTES_DELTA = 50_000_000L
    const val USAGE_REPORT_MIN_INTERVAL_MS = 5 * 60_000L

    /**
     * Persisted standby replacement queue (v1.1.33): the pre-ranked
     * guids from the in-session liveness probes, comma-joined. The
     * UI standby job and the daemon standby job both write it; the
     * daemon failover pick reads it so a drop with the UI process
     * dead still switches onto a just-probed-alive server instead
     * of a stale stored delay.
     */
    const val KEY_STANDBY_QUEUE_GUIDS = "vpn5g_standby_queue_guids"

    /**
     * Daemon core-alive stamp (v1.1.33): the :daemon speed job
     * writes this epoch-millis stamp on every stats round (~1 s)
     * while the core runs, in EVERY mode. Unlike the watchdog
     * heartbeat (AUTO mode only, the UI↔daemon coordination
     * signal), this stamp means exactly "the native core answered
     * a stats query just now" — the session-resurrection backstop
     * uses it to tell a live tunnel from a stuck service whose
     * core died.
     */
    const val KEY_DAEMON_CORE_ALIVE_MS = "vpn5g_daemon_core_alive_ms"
    const val DAEMON_CORE_ALIVE_FRESH_MS = 30_000L

    /**
     * Last time real traffic flowed through the tunnel (v1.1.41,
     * items 4 + 6): written by the daemon speed job whenever a stats
     * round carries proxy bytes. This is the "the tunnel REALLY
     * works" signal — the drop decisions read it, never the
     * connected flag or the service merely running.
     */
    const val KEY_DAEMON_TRAFFIC_SEEN_MS = "vpn5g_daemon_traffic_seen_ms"
    const val TRAFFIC_FRESH_MS = 30_000L

    /** How long the home waits for a daemon reply on resume before resolving state from MMKV (v1.1.41, item 3). */
    const val DAEMON_RESYNC_TIMEOUT_MS = 2_000L

    /** Unique WorkManager name for the 30-minute disconnect work. */
    const val DISCONNECT_WORK_NAME = "vpn5g_30min_disconnect"

    /**
     * Set when a free user's 30-minute session ends (v1.1.43, item 1b):
     * the NEXT user connect must show one fullscreen interstitial ad
     * FIRST and only connect after the full view. Cleared when the ad
     * is fully viewed (or when no ad content exists to show); an
     * early-closed ad leaves it set, so the next attempt shows the
     * ad again. Subscribers and the gift tier never set it (no timer).
     */
    const val KEY_TIMER_AD_DUE = "vpn5g_timer_ad_due"

    /**
     * This install's device fingerprint (v1.1.44, single-device
     * binding): a random UUID generated once on first run, never
     * ANDROID_ID (it changes on factory reset) and never MAC/serial
     * (privacy). Sent with every auth/subscription call as p_device
     * (type "phone") so the server can bind one email to one device;
     * shown on the Me screen so the owner can report it.
     */
    const val KEY_DEVICE_ID = "vpn5g_device_id"

    /**
     * Set when the server says this email is bound to another device
     * (v1.1.44): the subscription refresh signed the session out and
     * the UI must show why once. Read-and-cleared by the ViewModel.
     */
    const val KEY_DEVICE_BOUND_ELSEWHERE = "vpn5g_device_bound_elsewhere"

    /** Schemes accepted as single-config deep links. */
    val CONFIG_SCHEMES = setOf("vmess", "vless", "trojan", "ss")

    /**
     * Normalizes a country label for comparison: the live list prefixes labels
     * with a flag emoji ("🌐 بین‌الملل", "🇫🇷 فرانسه"), which is stripped here.
     * The display label is kept as-is; only matching uses the normalized form.
     */
    fun normalizeCountry(raw: String?): String {
        if (raw.isNullOrBlank()) return ""
        return raw.trim().replace(Regex("^[^\\p{L}]+"), "").trim()
    }
}
