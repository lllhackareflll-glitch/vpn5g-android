package com.v2ray.ang.handler.vpn5g

import com.v2ray.ang.handler.vpn5g.Vpn5gConstants.STANDBY_PROBE_K
import com.v2ray.ang.handler.vpn5g.Vpn5gConstants.STANDBY_QUEUE_SIZE

/**
 * Smart battery bounds for background health work (v1.1.41, item 10).
 *
 * Battery savings come from eliminating REDUNDANT re-scans — never from
 * shrinking the pool. The config COUNT comes from the SOURCES, not from
 * the scan: the scan only measures health. The 1.1.39 no-shrink merge
 * still applies — a partial/slow fetch never replaces the stored list,
 * and limiting re-measurement must not drop servers from the pool.
 *
 * Rules:
 *  - full health measurement happens when the list is (re)fetched or on
 *    user refresh;
 *  - while the tunnel is up and healthy, only the small standby queue
 *    ([STANDBY_QUEUE_SIZE] servers) gets re-checked, and only as needed
 *    — never re-ping the whole ~1800-candidate pool continuously;
 *  - no constant background loops; no redundant re-measurement of
 *    servers whose health was just measured.
 *
 * Pure, JVM-tested.
 */
object Vpn5gSweepBounds {

    /** Minimum gap between standby probe rounds (was 30 s — a constant background loop). */
    const val STANDBY_PROBE_INTERVAL_MS = 120_000L

    /** Max candidates a 5-minute auto-refresh re-pings; the full pool is re-pinged only on manual refresh. */
    const val AUTO_REFRESH_PING_SAMPLE = 150

    /** Max servers one background sweep round re-pings (v1.1.41, item 10). */
    const val SWEEP_MAX_CANDIDATES = 300

    enum class StandbyProbeDecision {
        /** Probe the top [STANDBY_PROBE_K] standby candidates now. */
        PROBE,

        /** Tunnel is down — nothing to keep standby for; the failover path owns recovery. */
        SKIP_TUNNEL_DOWN,

        /** Queue is full and freshly probed — re-measuring it now is pure battery burn. */
        SKIP_HEALTHY_QUEUE_FULL,

        /** Probed too recently — wait for the interval. */
        SKIP_TOO_SOON,
    }

    /**
     * Whether a standby probe round should run now.
     *
     * [queueFresh] means every queued guid was probed alive within the
     * interval (the caller tracks it from the last round's results).
     */
    fun shouldProbeStandby(
        tunnelUp: Boolean,
        queueSize: Int,
        queueTarget: Int = STANDBY_QUEUE_SIZE,
        queueFresh: Boolean,
        lastProbeMs: Long,
        nowMs: Long,
    ): StandbyProbeDecision {
        if (!tunnelUp) return StandbyProbeDecision.SKIP_TUNNEL_DOWN
        if (queueSize >= queueTarget && queueFresh) {
            return StandbyProbeDecision.SKIP_HEALTHY_QUEUE_FULL
        }
        if (nowMs - lastProbeMs < STANDBY_PROBE_INTERVAL_MS) {
            return StandbyProbeDecision.SKIP_TOO_SOON
        }
        return StandbyProbeDecision.PROBE
    }
}
