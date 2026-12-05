package com.v2ray.ang.handler.vpn5g

import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import com.v2ray.ang.AppConfig
import com.v2ray.ang.util.LogUtil

/**
 * Connection guard (v1.1.40, Aref's order: the VPN must never disconnect
 * when the app is swiped away from recents — it stays connected until the
 * user stops it by hand).
 *
 * The survival declarations are already correct (foreground service in
 * :daemon, stopWithTask=false, START_STICKY, restart alarms), so a swipe
 * death on the user's phone comes from the OS side: an OEM task manager
 * killing the daemon process, and the auto-restart being dropped because
 * the battery exemption or the exact-alarm grant is off. Those two are
 * the only survival levers the app can READ — the third, Always-on VPN,
 * already has its own drawer row (v1.1.36). This guard checks the two,
 * and the drawer row under Always-on opens the missing setting.
 *
 * The battery side reuses the v1.1.12 owner ([Vpn5gBatteryOptimization]:
 * the app already asks for the exemption once, on first connect); the
 * guard row is the persistent reminder when the user refused or the
 * exemption was later revoked. The exact-alarm side is new (no owner
 * existed — only TaskRemovedRestart's internal alarm-kind choice).
 *
 * [guardStatus] is the pure decision, JVM-tested; [readStatus] is the
 * thin system read. Mirrors the Vpn5gAlwaysOnVpn pattern.
 */
object Vpn5gConnectionGuard {

    /** What the guard found. */
    enum class GuardStatus { OK, BATTERY_RESTRICTED, EXACT_ALARM_DENIED, BOTH }

    /**
     * Pure decision: exact alarms only exist on API 31+, so below 31 the
     * alarm input is ignored and can never raise a false warning.
     */
    fun guardStatus(
        batteryUnrestricted: Boolean,
        exactAlarmsAllowed: Boolean,
        sdkInt: Int,
    ): GuardStatus {
        val alarmMissing = sdkInt >= Build.VERSION_CODES.S && !exactAlarmsAllowed
        return when {
            !batteryUnrestricted && alarmMissing -> GuardStatus.BOTH
            !batteryUnrestricted -> GuardStatus.BATTERY_RESTRICTED
            alarmMissing -> GuardStatus.EXACT_ALARM_DENIED
            else -> GuardStatus.OK
        }
    }

    /**
     * Reads the status; never throws. A failed read warns with BOTH
     * (warn rather than silently claim OK).
     */
    fun readStatus(context: Context): GuardStatus = runCatching {
        val batteryUnrestricted = Vpn5gBatteryOptimization.isExempt(context)
        val alarmManager =
            context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
        val exactAlarmsAllowed =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                alarmManager?.canScheduleExactAlarms() ?: false
            } else {
                true
            }
        guardStatus(batteryUnrestricted, exactAlarmsAllowed, Build.VERSION.SDK_INT)
    }.onFailure { e ->
        LogUtil.w(AppConfig.TAG, "Vpn5gConnectionGuard: status read failed", e)
    }.getOrDefault(GuardStatus.BOTH)

    /**
     * System intent that opens the first missing setting, or null when
     * nothing is missing. Battery first when both are missing — it also
     * governs Doze deferral of the restart alarms. Both intents need
     * their permissions (REQUEST_IGNORE_BATTERY_OPTIMIZATIONS and
     * SCHEDULE_EXACT_ALARM — both in the manifest).
     */
    fun settingsIntent(status: GuardStatus, context: Context): Intent? = when (status) {
        GuardStatus.BATTERY_RESTRICTED, GuardStatus.BOTH ->
            Vpn5gBatteryOptimization.exemptionIntent(context)

        GuardStatus.EXACT_ALARM_DENIED ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
            } else {
                null
            }

        GuardStatus.OK -> null
    }
}
