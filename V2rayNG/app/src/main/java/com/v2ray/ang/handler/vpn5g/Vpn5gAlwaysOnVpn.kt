package com.v2ray.ang.handler.vpn5g

import android.content.Context
import android.content.Intent
import android.provider.Settings
import com.v2ray.ang.AppConfig
import com.v2ray.ang.util.LogUtil

/**
 * Always-on VPN (v1.1.36, item 8c, Aref's order: no other VPN may
 * take the tunnel until the user disconnects by hand).
 *
 * The OS-level guarantee is the system Always-on setting: with it
 * on for this app, Android itself restarts our VpnService whenever
 * the tunnel drops and refuses any other app the slot. The app
 * side was already ready — the manifest declares
 * SUPPORTS_ALWAYS_ON and CoreVpnService accepts the system's
 * null / SERVICE_INTERFACE restart intents — but nothing ever
 * told the user to turn it on.
 *
 * Detection (honest limit): Android offers no public API that
 * answers "is MY app the always-on VPN". The check reads the
 * system Secure setting "always_on_vpn_app" (the package the
 * system restarts as its always-on VPN): world-readable on stock
 * Android, but an OEM may restrict it — any failure reads as
 * unknown (null), never as a false on/off. [isUsAlwaysOn] is the
 * pure decision, JVM-tested; [isAlwaysOnVpn] is the thin
 * Settings read. The drawer row opens [settingsIntent]
 * (ACTION_VPN_SETTINGS — the per-app gear there holds the
 * Always-on + Block-connections-without-VPN toggles).
 */
object Vpn5gAlwaysOnVpn {

    /** System Secure setting holding the always-on VPN package. */
    internal const val ALWAYS_ON_VPN_APP_SETTING = "always_on_vpn_app"

    /**
     * Pure decision: null (unknown — the stored value could not be
     * read) / blank or another package (false) / our own package
     * (true). A blank setting means no app is always-on.
     */
    fun isUsAlwaysOn(storedPackage: String?, ownPackage: String): Boolean? = when {
        storedPackage == null -> null
        storedPackage.isBlank() -> false
        storedPackage == ownPackage -> true
        else -> false
    }

    /** Reads the status; null when it cannot be read. Never throws. */
    fun isAlwaysOnVpn(context: Context): Boolean? = runCatching {
        val stored = Settings.Secure.getString(
            context.contentResolver,
            ALWAYS_ON_VPN_APP_SETTING,
        )
        isUsAlwaysOn(stored, context.packageName)
    }.onFailure { e ->
        LogUtil.w(AppConfig.TAG, "Vpn5gAlwaysOnVpn: status read failed", e)
    }.getOrNull()

    /** System intent that opens the VPN settings screen. */
    fun settingsIntent(): Intent = Intent(Settings.ACTION_VPN_SETTINGS)
}
