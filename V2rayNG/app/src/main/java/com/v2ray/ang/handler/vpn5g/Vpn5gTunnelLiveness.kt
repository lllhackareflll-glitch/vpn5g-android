package com.v2ray.ang.handler.vpn5g

/**
 * Real-traffic tunnel liveness (v1.1.41, items 4 + 6, governing rule).
 *
 * The health check that decides "connection is alive" is based on ACTUAL
 * TRAFFIC through the tunnel — never on the connected flag or the service
 * merely running. A fake "connected" (service up, tunnel dead — the video-2
 * bug) must never count as alive.
 *
 * Two decisions live here:
 *  - [verdict]: the dead-tunnel watchdog (item 4) — core running, connection
 *    expected, but ~0 throughput for a bounded window → DEAD.
 *  - [shouldDrop]: the drop gate for the probe watchdogs (item 6) — a probe
 *    failure may only tear the tunnel down when the tunnel is genuinely
 *    dead (no traffic + core not responding), never on a transient slow
 *    probe. Any real traffic in the window vetoes the drop.
 *
 * Pure, JVM-tested.
 */
object Vpn5gTunnelLiveness {

    /** Window over which ~0 throughput means a dead tunnel. */
    const val DEAD_TUNNEL_WINDOW_MS = 25_000L

    /** Bytes in the window at or below which the tunnel counts as carrying nothing. */
    const val DEAD_TUNNEL_BYTES_THRESHOLD = 0L

    enum class Verdict { ALIVE, DEAD, NOT_APPLICABLE }

    /**
     * Dead-tunnel verdict for one observation window.
     *
     * DEAD only when ALL of: the core reports running, a connection is
     * expected (the user did not disconnect), the window is complete
     * ([windowMs] >= [DEAD_TUNNEL_WINDOW_MS]) and the tunnel carried
     * nothing ([bytesInWindow] <= [DEAD_TUNNEL_BYTES_THRESHOLD]).
     * Anything else is ALIVE (traffic flowed, or the window is not
     * complete yet) or NOT_APPLICABLE (no connection is expected at all
     * — e.g. after a manual disconnect — or the core is not running).
     */
    fun verdict(
        coreRunning: Boolean,
        connectionExpected: Boolean,
        bytesInWindow: Long,
        windowMs: Long,
    ): Verdict {
        if (!connectionExpected || !coreRunning) return Verdict.NOT_APPLICABLE
        if (windowMs < DEAD_TUNNEL_WINDOW_MS) return Verdict.ALIVE
        return if (bytesInWindow <= DEAD_TUNNEL_BYTES_THRESHOLD) {
            Verdict.DEAD
        } else {
            Verdict.ALIVE
        }
    }

    /**
     * Whether a probe watchdog may drop the tunnel at [score].
     *
     * A drop is allowed only when the score reached the drop threshold
     * AND no real traffic was seen recently: traffic is proof the tunnel
     * works, however slow the probe is. A slow-but-alive server must
     * never be torn down by a probe timeout.
     */
    fun shouldDrop(score: Double, trafficSeenRecently: Boolean): Boolean =
        !trafficSeenRecently && score >= Vpn5gConstants.WATCHDOG_DROP_SCORE

    /**
     * Whether a single probe verdict may add to the drop score.
     * A FAILED probe counts only while the tunnel carries nothing — a
     * failure on a tunnel that is moving bytes is a slow probe, not a
     * dead tunnel, and must not accumulate toward a drop.
     */
    fun countsTowardDrop(verdict: Vpn5gTunnelCheck.Verdict, trafficSeenRecently: Boolean): Boolean =
        !trafficSeenRecently && verdict == Vpn5gTunnelCheck.Verdict.FAILED
}
