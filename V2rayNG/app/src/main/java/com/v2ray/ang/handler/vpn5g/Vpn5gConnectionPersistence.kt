package com.v2ray.ang.handler.vpn5g

import com.v2ray.ang.handler.MmkvManager
import com.v2ray.ang.handler.vpn5g.Vpn5gConstants.KEY_PERSISTENT_CONNECTION
import com.v2ray.ang.handler.vpn5g.Vpn5gConstants.MAX_PERSISTENT_RECONNECT_ATTEMPTS
import com.v2ray.ang.handler.vpn5g.Vpn5gConstants.PERSISTENT_RECONNECT_BASE_BACKOFF_MS
import com.v2ray.ang.handler.vpn5g.Vpn5gConstants.PERSISTENT_RECONNECT_MAX_BACKOFF_MS

/**
 * Persistent connection ("اتصال پایدار", v1.1.12).
 *
 * The rule, from Aref: as long as the user has NOT disconnected the app
 * by hand, nothing else may cut the connection — except an in-app
 * update (after which the app reconnects itself). The mechanisms:
 *
 *  - the VPN service is a foreground service that returns START_STICKY
 *    (see CoreVpnService: a system restart with a null intent
 *    reconstructs the tunnel from the selected server);
 *  - the battery-optimization exemption (see Vpn5gBatteryOptimization)
 *    keeps cleaner / battery-saver apps from killing the service;
 *  - this flag records that a session is live: set when the service
 *    starts, cleared ONLY by a manual disconnect or by the 30-minute
 *    timer ending a free session. BootReceiver restarts the service
 *    after boot or an in-app update while it is set;
 *  - while the app process is alive, an unexpected stop re-runs the
 *    connect chain with exponential backoff ([shouldAutoReconnect] /
 *    [nextBackoffMs]), bounded so a dead network cannot loop forever.
 *    A manual disconnect cancels the pending reconnect immediately.
 *  - v1.1.36: when the system revokes the tunnel for another VPN app
 *    ([shouldRetakeAfterRevoke]), a persistent session retakes it
 *    through the same alarm restart as a recents swipe — only a
 *    manual disconnect ends the session for good.
 *
 * Honest limit (also in VPN5G_CHANGES.md and the user-visible strings):
 * Android itself can still kill the service in extreme cases — the user
 * pressing Force Stop, or severe memory pressure. No app can prevent
 * the OS. What this file guarantees is that no OTHER app and no
 * ordinary system cleanup ends the session.
 */
object Vpn5gConnectionPersistence {

    /**
     * Whether an unexpected stop should re-run the connect chain.
     * Pure, JVM-tested. An unexpected stop is a live session that ended
     * without a manual disconnect, without the 30-minute timer ending
     * it, and without a tunnel-check stop (the tunnel-check stop has
     * its own FAILED state + retry button and must not be fought).
     */
    fun shouldAutoReconnect(
        wasConnected: Boolean,
        manualStopRequested: Boolean,
        timerProbablyEnded: Boolean,
        tunnelFailedStop: Boolean,
    ): Boolean {
        return wasConnected &&
            !manualStopRequested &&
            !timerProbablyEnded &&
            !tunnelFailedStop
    }

    /**
     * Backoff before reconnect attempt [attempt] (0-based): 2 s, 4 s,
     * 8 s, 16 s, then capped at 30 s. Pure, JVM-tested.
     */
    fun nextBackoffMs(attempt: Int): Long {
        val shift = attempt.coerceIn(0, 4)
        val backoff = PERSISTENT_RECONNECT_BASE_BACKOFF_MS * (1L shl shift)
        return minOf(PERSISTENT_RECONNECT_MAX_BACKOFF_MS, backoff)
    }

    /**
     * What happens when the drop failover gives up (v1.1.13): a
     * persistent session hands the rescue to the bounded persistent
     * reconnect instead of ending FAILED; a non-persistent session
     * ends FAILED with a clear error. Pure, JVM-tested.
     */
    enum class FailoverGiveUpAction { PERSISTENT_RECONNECT, FAIL }

    fun failoverGiveUpAction(isPersistentConnection: Boolean): FailoverGiveUpAction =
        if (isPersistentConnection) FailoverGiveUpAction.PERSISTENT_RECONNECT
        else FailoverGiveUpAction.FAIL

    /**
     * Whether a revoked tunnel is retaken (v1.1.36, item 8b):
     * a revoke means the system handed the tunnel to another VPN
     * app — retake it ONLY while a persistent session is on (the
     * user never disconnected by hand). After a manual disconnect
     * the flag is already false, so a revoke then ends the session
     * for good. Pure, JVM-tested.
     */
    fun shouldRetakeAfterRevoke(isPersistentConnection: Boolean): Boolean =
        isPersistentConnection

    /** How many reconnect attempts run before giving up with a clear error. */
    fun maxAttempts(): Int = MAX_PERSISTENT_RECONNECT_ATTEMPTS

    /** True while a session is live and only a manual disconnect may end it. */
    fun isPersistentConnection(): Boolean =
        MmkvManager.decodeSettingsBool(KEY_PERSISTENT_CONNECTION, false)

    fun setPersistentConnection(value: Boolean) {
        MmkvManager.encodeSettings(KEY_PERSISTENT_CONNECTION, value)
    }

    /**
     * Whether a SYSTEM service start (a null restart intent, or the
     * `VpnService.SERVICE_INTERFACE` action) may start the core
     * (v1.1.41, item 7). Only a live persistent session may be
     * resurrected by the system: a manual disconnect clears the flag,
     * so a START_STICKY restart after a process kill — or a stale
     * recents-swipe alarm — never brings back a session the user
     * ended by hand. A fresh user connect is unaffected: it arrives
     * as an explicit app-initiated intent, and `beginConnect` sets
     * the flag synchronously before starting the service. Pure,
     * JVM-tested.
     */
    fun shouldAllowSystemStart(isPersistentConnection: Boolean): Boolean =
        isPersistentConnection
}
