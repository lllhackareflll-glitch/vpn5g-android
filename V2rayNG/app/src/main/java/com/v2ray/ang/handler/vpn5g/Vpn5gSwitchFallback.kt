package com.v2ray.ang.handler.vpn5g

/**
 * Atomic server-switch fallback (v1.1.41, item 2, governing rule).
 *
 * A switch while connected has a bounded watchdog: the new server must
 * come back (service running on it) within [SWITCH_WATCHDOG_TIMEOUT_MS]
 * or the switch reverts to the previous working server automatically —
 * the UI never hangs on «قطع» with a spinning toggle and no recovery.
 *
 * Pure, JVM-tested.
 */
object Vpn5gSwitchFallback {

    /** The new server must be up within this long after a switch, or the switch reverts. */
    const val SWITCH_WATCHDOG_TIMEOUT_MS = 12_000L

    enum class Decision {
        /** Still inside the window — keep waiting for the new server. */
        WAIT,

        /** Window expired, service never came back — revert to the previous working server. */
        FALLBACK_TO_PREVIOUS,

        /** Window expired and there is no previous server to fall back to — land FAILED, do not hang. */
        GIVE_UP,
    }

    /**
     * Switch-watchdog decision at [nowMs] for a switch started at
     * [switchedAtMs]. The caller cancels the watchdog as soon as the
     * service reports running on the new server, so this is only
     * evaluated while the service is still down.
     */
    fun decide(
        switchedAtMs: Long,
        nowMs: Long,
        hasPreviousGuid: Boolean,
    ): Decision {
        if (nowMs - switchedAtMs < SWITCH_WATCHDOG_TIMEOUT_MS) return Decision.WAIT
        return if (hasPreviousGuid) Decision.FALLBACK_TO_PREVIOUS else Decision.GIVE_UP
    }
}
