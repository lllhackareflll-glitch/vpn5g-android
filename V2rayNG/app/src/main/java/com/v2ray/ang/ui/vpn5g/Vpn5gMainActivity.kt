package com.v2ray.ang.ui.vpn5g

import android.app.Application
import android.content.BroadcastReceiver
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.widget.Toast
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.Uri
import android.net.VpnService
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.provider.Settings
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewModelScope
import coil3.compose.AsyncImage
import com.v2ray.ang.AppConfig
import com.v2ray.ang.BuildConfig
import com.v2ray.ang.R
import com.v2ray.ang.core.LauncherManager
import com.v2ray.ang.dto.UrlContentRequest
import com.v2ray.ang.enums.PermissionType
import com.v2ray.ang.extension.toSpeedString
import com.v2ray.ang.extension.toast
import com.v2ray.ang.handler.AppLocaleManager
import com.v2ray.ang.handler.MmkvManager
import com.v2ray.ang.handler.SettingsManager
import com.v2ray.ang.handler.vpn5g.AdsRemote
import com.v2ray.ang.handler.vpn5g.AnnouncementRemote
import com.v2ray.ang.handler.vpn5g.AppConfigRemote
import com.v2ray.ang.handler.vpn5g.GithubReleaseAsset
import com.v2ray.ang.handler.vpn5g.PaymentGatewayRemote
import com.v2ray.ang.handler.vpn5g.PromoCodeRemote
import com.v2ray.ang.handler.vpn5g.SubscriptionPlanRemote
import com.v2ray.ang.handler.vpn5g.SubscriptionStatusRemote
import com.v2ray.ang.handler.vpn5g.Vpn5gAds
import com.v2ray.ang.handler.vpn5g.Vpn5gAlwaysOnVpn
import com.v2ray.ang.handler.vpn5g.Vpn5gAnnouncement
import com.v2ray.ang.handler.vpn5g.Vpn5gAppUpdate
import com.v2ray.ang.handler.vpn5g.Vpn5gAuthService
import com.v2ray.ang.handler.vpn5g.Vpn5gAutoConnect
import com.v2ray.ang.handler.vpn5g.Vpn5gBatteryOptimization
import com.v2ray.ang.handler.vpn5g.Vpn5gConnectEvent
import com.v2ray.ang.handler.vpn5g.Vpn5gConnectMode
import com.v2ray.ang.handler.vpn5g.Vpn5gConnectState
import com.v2ray.ang.handler.vpn5g.Vpn5gConnectionGuard
import com.v2ray.ang.handler.vpn5g.Vpn5gConnectionPersistence
import com.v2ray.ang.handler.vpn5g.Vpn5gConstants
import com.v2ray.ang.handler.vpn5g.Vpn5gCountryGroups
import com.v2ray.ang.handler.vpn5g.Vpn5gConstants.BOT_URL
import com.v2ray.ang.handler.vpn5g.Vpn5gConstants.SUPPORT_URL
import com.v2ray.ang.handler.vpn5g.Vpn5gConstants.CONFIG_SCHEMES
import com.v2ray.ang.handler.vpn5g.Vpn5gConstants.DROP_FAILOVER_DEBOUNCE_MS
import com.v2ray.ang.handler.vpn5g.Vpn5gConstants.KEY_UPDATE_LAST_CHECK_MS
import com.v2ray.ang.handler.vpn5g.Vpn5gConstants.WATCHDOG_CONFIRM_DELAY_MS
import com.v2ray.ang.handler.vpn5g.Vpn5gConstants.WATCHDOG_PROBE_INTERVAL_TICKS
import com.v2ray.ang.handler.vpn5g.Vpn5gDaemonHeartbeat
import com.v2ray.ang.handler.vpn5g.Vpn5gFailoverPick
import com.v2ray.ang.handler.vpn5g.Vpn5gInstagramSafeMode
import com.v2ray.ang.handler.vpn5g.Vpn5gLanguagePicker
import com.v2ray.ang.handler.vpn5g.Vpn5gStandbyLiveness
import com.v2ray.ang.handler.vpn5g.Vpn5gSweepBounds
import com.v2ray.ang.handler.vpn5g.Vpn5gSwitchFallback
import com.v2ray.ang.handler.vpn5g.Vpn5gTunnelLiveness
import com.v2ray.ang.handler.vpn5g.Vpn5gWatchdogScore
import com.v2ray.ang.handler.vpn5g.Vpn5gCountryUi
import com.v2ray.ang.handler.vpn5g.Vpn5gCrashHandler
import com.v2ray.ang.handler.vpn5g.Vpn5gFailedServers
import com.v2ray.ang.handler.vpn5g.Vpn5gGeoIp
import com.v2ray.ang.handler.vpn5g.Vpn5gHealthScore
import com.v2ray.ang.handler.vpn5g.Vpn5gManualServer
import com.v2ray.ang.handler.vpn5g.Vpn5gMenuItemRemote
import com.v2ray.ang.handler.vpn5g.Vpn5gMenuItems
import com.v2ray.ang.handler.vpn5g.Vpn5gNetworkProfile
import com.v2ray.ang.handler.vpn5g.Vpn5gOtherVpn
import com.v2ray.ang.handler.vpn5g.Vpn5gOperator
import com.v2ray.ang.handler.vpn5g.Vpn5gProfileLinkRemote
import com.v2ray.ang.handler.vpn5g.Vpn5gPromoCodes
import com.v2ray.ang.handler.vpn5g.Vpn5gRecoveryLink
import com.v2ray.ang.handler.vpn5g.Vpn5gRemoteCommands
import com.v2ray.ang.handler.vpn5g.Vpn5gRemoteConfig
import com.v2ray.ang.handler.vpn5g.Vpn5gRouting
import com.v2ray.ang.handler.vpn5g.Vpn5gRoutingMode
import com.v2ray.ang.handler.vpn5g.Vpn5gServerUi
import com.v2ray.ang.handler.vpn5g.Vpn5gServerValidator
import com.v2ray.ang.handler.vpn5g.Vpn5gSounds
import com.v2ray.ang.handler.vpn5g.Vpn5gSpeedMonitor
import com.v2ray.ang.handler.vpn5g.Vpn5gStartupProgress
import com.v2ray.ang.handler.vpn5g.Vpn5gSubscriptionStatus
import com.v2ray.ang.handler.vpn5g.Vpn5gSync
import com.v2ray.ang.handler.vpn5g.Vpn5gTamperCheck
import com.v2ray.ang.handler.vpn5g.Vpn5gTimer
import com.v2ray.ang.handler.vpn5g.Vpn5gTunnelCheck
import com.v2ray.ang.handler.vpn5g.Vpn5gUsageSync
import com.v2ray.ang.handler.vpn5g.Vpn5gVolumeStore
import com.v2ray.ang.helper.MessageHelper
import com.v2ray.ang.service.CoreVpnService
import com.v2ray.ang.service.SessionResurrection
import com.v2ray.ang.service.TaskRemovedRestart
import com.v2ray.ang.ui.base.HelperBaseComponentActivity
import com.v2ray.ang.ui.compose.ThemeManager
import com.v2ray.ang.ui.compose.colorPing
import com.v2ray.ang.ui.compose.colorPingRed
import com.v2ray.ang.ui.perappproxy.PerAppProxyActivity
import com.v2ray.ang.util.HttpUtil
import com.v2ray.ang.util.JsonUtil
import com.v2ray.ang.util.LogUtil
import com.v2ray.ang.util.Utils
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.File

enum class Vpn5gDestination {
    HOME, PREMIUM, GUIDE, ME, AUTH,
    /** v1.1.21: the server list moved out of home into its own screen. */
    SERVER_SELECT,
    /** v1.1.21: Lantern routing-mode screen. */
    ROUTING,
    /** v1.1.21: Lantern features page. */
    FEATURES,
}

/**
 * Server-list tabs on the home screen (X-VPN server-list style).
 * SANCTIONED (v1.1.30, Aref's order): «مخصوص اپ‌های تحریم‌شده» —
 * only sanction-bypassing countries (Google Flow, Gemini…), in
 * failover-priority order.
 */
enum class Vpn5gServerTab { FREE, SPECIAL, SANCTIONED }

/** Post-connect tunnel state. The UI must never show a false "connected". */
enum class Vpn5gTunnelState { IDLE, VERIFYING, VERIFIED, FAILED, UNKNOWN, SWITCHING }

enum class Vpn5gPromoStatus { IDLE, VALID, UNKNOWN_CODE, EXHAUSTED, ALREADY_REDEEMED, INVALID, REDEEMED, EXPIRED, NOT_YOURS, NOT_SIGNED_IN, WRONG_SECTION, INVALID_EMAIL, NO_REGISTRATION, SERVER_UNAVAILABLE, NOT_APPLIED, DEVICE_MISMATCH }

/** A remote show_message command (v1.1.26): shown once as a dialog. */
data class Vpn5gRemoteMessageUi(
    val title: String,
    val text: String,
)

/** A manually picked server that turned out unusable (v1.1.5 §3). */
data class Vpn5gManualFailure(
    val serverName: String,
    val reasonText: String,
)

data class Vpn5gHomeUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isRunning: Boolean = false,
    /** One-button connect state (v1.1.4 §1): the home text comes from here. */
    val connectState: Vpn5gConnectState = Vpn5gConnectState.IDLE,
    /** Auto pick vs the user's manual pick (v1.1.5 §3). */
    val connectMode: Vpn5gConnectMode = Vpn5gConnectMode.AUTO,
    /** GUID of the manually picked free server; null in auto mode. */
    val manualGuid: String? = null,
    /** The manual pick failed: precise reason + return-to-auto offer. */
    val manualServerFailed: Vpn5gManualFailure? = null,
    /** Precise failure reason for the FAILED state; null otherwise. */
    val lastError: String? = null,
    val offline: Boolean = false,
    val notice: String? = null,
    /**
     * v1.1.29 (Aref's order): another app's VPN is active on the
     * phone (VPN transport present while our core is not running).
     * Home shows an informational banner — connecting with VPN 5G
     * makes Android stop the other VPN (only one VpnService can
     * run at a time), so this never blocks our own connect.
     */
    val otherVpnActive: Boolean = false,
    /** Admin-published app announcement (v1.1.5); null = none to show. */
    val announcement: AnnouncementRemote? = null,
    /**
     * Startup notice (v1.1.21, Aref 2026-11-25): shown on the FIRST
     * entry after install only (v1.1.22 correction — never on later
     * launches). [startupNoticeShownBefore] is the persisted part:
     * true once the notice was displayed on an earlier launch
     * (MMKV, loaded at init); it is never changed during the
     * session, so marking the notice shown on first display does
     * not hide it mid-session. [startupNoticeDismissed] is the
     * in-memory part: dismiss hides it for the rest of this session
     * only.
     */
    val startupNoticeDismissed: Boolean = false,
    val startupNoticeShownBefore: Boolean = false,
    /**
     * Current page of the startup notice (v1.1.21): 0 = free servers,
     * 1 = gift codes + Premium countries, 2 = Terms & Conditions +
     * login. In-memory only, like [startupNoticeDismissed].
     */
    val startupNoticePage: Int = 0,
    /**
     * Terms & Conditions accepted (v1.1.21): true once the user ticked
     * the checkbox on the notice's last page. PERSISTED in MMKV — the
     * user is never asked to re-tick on later launches.
     */
    val termsAccepted: Boolean = false,
    val countries: List<Vpn5gCountryUi> = emptyList(),
    val selectedGuid: String? = null,
    val currentServerName: String? = null,
    val currentServerFlag: String = "",
    /** Protocol of the selected server (v1.1.21): shown in the
     * home status card's current-server row. */
    val currentServerProtocol: String = "",
    val currentPingMillis: Long = 0L,
    /** True when [currentPingMillis] is a real through-the-proxy delay
     * (v1.1.7); false = TCP-only, shown as "—" instead of a number. */
    val currentHasRealPing: Boolean = false,
    val remainingMillis: Long? = null,
    /**
     * The signed-in user's own subscription (v1.1.11): null when
     * signed out or never fetched. [isSubscriber] is the gate for
     * the unlimited session, the full server pool and the fast
     * failover; the Premium screen shows the plan + remaining days.
     */
    val userSubscription: Vpn5gSubscriptionStatus.Vpn5gUserSubscription? = null,
    val isSubscriber: Boolean = false,
    /** True while the GIFT tier is active (v1.1.14): top-100 pool, no 30-minute cutoff. */
    val isGift: Boolean = false,
    /** Whole remaining hours of the gift tier (0 when not a gift). */
    val giftRemainingHours: Long = 0L,
    /**
     * On-device measured tunnel bytes for the current grant (v1.1.18,
     * Model B): cumulative across sessions, reset only when a new
     * grant starts. The subscription panel shows it against the
     * grant's volume cap; 0 when there is no grant to meter.
     */
    val volumeConsumedBytes: Long = 0L,
    /**
     * On-device measured tunnel bytes of the CURRENT connection
     * session (v1.1.30 usage stats; v1.1.33: read from the daemon's
     * dedicated session counter, which accumulates real tunnel
     * bytes for EVERY user — the free tier included — and survives
     * failover restarts; a fresh user connect resets it). 0 when
     * no session has run.
     */
    val sessionConsumedBytes: Long = 0L,
    /**
     * Connecting-video gate (v1.1.33, Aref's order): true only
     * between a USER-initiated connect tap from a non-connected
     * state and the tunnel connecting — the full-screen globe
     * video shows on that first manual activation only, never on
     * an automatic failover/switch. See
     * [Vpn5gAutoConnect.shouldShowConnectVideo].
     */
    val connectVideoArmed: Boolean = false,
    val subscriptionStatus: SubscriptionStatusRemote? = null,
    val errorMessage: String? = null,
    val tunnelState: Vpn5gTunnelState = Vpn5gTunnelState.IDLE,
    val tunnelMessage: String? = null,
    val verifiedExitIp: String? = null,
    val verifiedExitFlag: String = "",
    val signedInEmail: String? = null,
    /**
     * This install's device fingerprint (v1.1.44): a per-install
     * random UUID, shown on the Me screen so the owner can report
     * it. Per-install, never cleared by sign-out.
     */
    val deviceId: String? = null,
    /** Live tunnel-only speeds, bytes/s (v1.1.14); 0 = no data yet / disconnected. */
    val downloadSpeedBps: Long = 0L,
    val uploadSpeedBps: Long = 0L,
    /** Current network operator label, e.g. "وای‌فای" / "ایرانسل" (v1.1.14). */
    val operatorLabel: String? = null,
    /** Startup sync (v1.1.14): real 0→100% server-update progress. */
    val startupProgress: Float = 0f,
    /** True once the startup sync finished with at least one server. */
    val startupDone: Boolean = false,
    /** True when the startup sync finished with no server (retry state). */
    val startupError: Boolean = false,
    val promoCodes: List<PromoCodeRemote>? = null,
    /**
     * v1.1.16: gift codes and purchased subscription codes have
     * SEPARATE sections with their OWN entry boxes — never a shared
     * input. Each section tracks its own input + redeem status.
     */
    val giftCodeInput: String = "",
    val giftCodeStatus: Vpn5gPromoStatus = Vpn5gPromoStatus.IDLE,
    val subCodeInput: String = "",
    val subCodeStatus: Vpn5gPromoStatus = Vpn5gPromoStatus.IDLE,
    val promoBotLink: String? = null,
    /** Brief auto-failover notice ("switched to server X"); auto-dismissed. */
    val autoFailoverNotice: String? = null,
    /** Admin-managed subscription plans (null = none published). */
    val plans: List<SubscriptionPlanRemote>? = null,
    /** Direct bank payment gateway settings (null = not configured). */
    val paymentGateway: PaymentGatewayRemote? = null,
    /** Whether the free trial is offered (bot-managed flag). */
    val trialEnabled: Boolean = false,
    /** Free-trial length in hours (24 per the product rule). */
    val trialHours: Int = 24,
    /** A newer GitHub release is available (v1.1.3): card shown on home. */
    val updateAvailable: Boolean = false,
    /** Display version of the newer release (e.g. "1.1.4"), null when none. */
    val updateVersion: String? = null,
    /** True while the update APK is downloading. */
    val updateDownloading: Boolean = false,
    /** Download progress 0..1 while downloading. */
    val updateDownloadProgress: Float = 0f,
    /**
     * Forced update (v1.1.26, contract v1): true when the published
     * min_version (or a force_update command) is above the installed
     * version — a non-dismissible update dialog blocks the app.
     */
    val forcedUpdateRequired: Boolean = false,
    /** The version the forced update demands (display only). */
    val forcedUpdateVersion: String? = null,
    /** A remote show_message command waiting to be shown (v1.1.26). */
    val remoteMessage: Vpn5gRemoteMessageUi? = null,
    /** Remote ad config (v1.1.15): null = no ad config published, no ad. */
    val ads: AdsRemote? = null,
    /**
     * Bot-published Profile ("من") links (v1.1.36, item 7): the
     * About links column renders from this list when non-empty;
     * empty = the hardcoded fallback (channel, bot, bot support,
     * online support). Published by the bot in app_config.json.
     */
    val profileLinks: List<Vpn5gProfileLinkRemote> = emptyList(),
    /**
     * Bot-published remote menu items (v1.1.38): app_config.json
     * `menu_items` — each item renders on its [Vpn5gMenuItemRemote.placement]
     * ("profile" | "home" | "drawer"); an empty list renders
     * nothing anywhere. The legacy [profileLinks] keep working
     * unchanged (see [Vpn5gMenuItems.mergedProfileLinks]).
     */
    val menuItems: List<Vpn5gMenuItemRemote> = emptyList(),
    /** Always-on VPN status (v1.1.36, item 8): true = this app is
     * the system's always-on VPN, false = it is not, null = the
     * status could not be read (never a false on/off). */
    val alwaysOnVpn: Boolean? = null,
    /**
     * Connection-guard status (v1.1.40): the OS settings that decide
     * whether the daemon survives a recents swipe (battery exemption +
     * exact-alarm grant). OK = nothing missing; anything else renders
     * the guard row in the drawer. Read from the system, never guessed.
     */
    val connectionGuard: Vpn5gConnectionGuard.GuardStatus =
        Vpn5gConnectionGuard.GuardStatus.OK,
    /** Interstitial ad currently on screen, or null (v1.1.15). */
    val interstitialAd: Vpn5gAds.InterstitialAdUi? = null,
    /** Expanded locked-country group keys in Premium (v1.1.15); persisted. */
    val expandedCountryKeys: Set<String> = emptySet(),
    /** True when the startup signature check failed (v1.1.15, H3): the
     * build is treated as tampered — premium features are refused and
     * the free tier is shown, never a crash. */
    val tamperDetected: Boolean = false,
    /** A crash report from an earlier run is waiting (v1.1.16): the
     * home screen offers to share it with support. */
    val crashReportAvailable: Boolean = false,
    /**
     * Routing mode (v1.1.21, Lantern routing screen): the mode and the
     * direct-first switch, loaded from MMKV at startup. The tunnel
     * reads the mapped upstream prefs at the next connect.
     */
    val routingMode: Vpn5gRoutingMode = Vpn5gRoutingMode.SMART,
    val directFirst: Boolean = true,
    /**
     * Instagram Safe Mode (v1.1.34): when on, every automatic
     * server pick (initial connect, failover, standby queues —
     * UI and daemon) is locked to [igSafeCountryCode] so the exit
     * country never changes mid-session (Instagram checkpoints
     * impossible travel). Loaded from MMKV at startup; default
     * off. See [Vpn5gInstagramSafeMode].
     */
    val igSafeEnabled: Boolean = false,
    val igSafeCountryCode: String = "",
    /** Stored language code ("auto" = system), for the drawer (v1.1.21). */
    /** v1.1.22: default locale is Persian (fa), not "auto". */
    val languageCode: String = "fa",
    /** First-launch language picker visible (v1.1.41, item 11a). */
    val showLanguagePicker: Boolean = false,
    /** Stored theme mode ("0" = system, "1" = light, "2" = dark). */
    val themeMode: String = "0",
)

/**
 * Whether the paged startup notice shows (v1.1.22, pure): only on the
 * first entry after install — never when it was already shown on an
 * earlier launch ([shownBefore]) and never after this session's
 * dismiss. JVM-tested in [Vpn5gStartupNoticeTest].
 */
internal fun shouldShowStartupNotice(shownBefore: Boolean, dismissed: Boolean): Boolean {
    return !shownBefore && !dismissed
}

/**
 * Relaunch resync decision (v1.1.42, item 4, pure): the daemon is up but no
 * connect chain is in flight — the state machine was left at IDLE by a fresh
 * launch / process restart. A tunnel moving real traffic is CONNECTED at
 * once; otherwise CREATING_TUNNEL, so the existing verification runs. Any
 * other chain state is left alone (the caller handles it).
 * JVM-tested in [Vpn5gConnectSwitchTest].
 */
internal fun resyncConnectState(
    chainState: Vpn5gConnectState,
    trafficFresh: Boolean,
): Vpn5gConnectState {
    if (chainState != Vpn5gConnectState.IDLE) return chainState
    return if (trafficFresh) {
        Vpn5gConnectState.CONNECTED
    } else {
        Vpn5gConnectState.CREATING_TUNNEL
    }
}

/**
 * Home-screen ViewModel: owns sync, running state (via the daemon broadcast,
 * same channel as MainRepository), the 5-minute auto-refresh ticker and the
 * 1-second session-countdown ticker, plus post-connect tunnel verification
 * with bounded auto-failover to the next best server. All network/disk work
 * runs on Dispatchers.IO; Compose only ever sees immutable StateFlow state.
 */
class Vpn5gHomeViewModel(application: Application) : AndroidViewModel(application) {

    companion object {
        /**
         * Hard bound for the first screen (v1.1.16, Aref): the initial
         * entry / login page load + update must complete in UNDER 20
         * seconds, even on a fresh install with an empty cache. The
         * empty-cache path runs the quick refresh inside this bound
         * and opens the home with whatever verified — never blocks on
         * the full multi-minute sync.
         */
        const val STARTUP_DEADLINE_MS = 20_000L
    }

    private val _uiState = MutableStateFlow(Vpn5gHomeUiState())
    val uiState: StateFlow<Vpn5gHomeUiState> = _uiState.asStateFlow()

    private val _failoverEvent = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val failoverEvent: SharedFlow<String> = _failoverEvent.asSharedFlow()

    /** Fired with the server GUID a connect chain picked; the Activity starts it. */
    private val _connectEvent = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val connectEvent: SharedFlow<String> = _connectEvent.asSharedFlow()

    /** One connect chain at a time; a new tap cancels the previous one. */
    private var connectChainJob: Job? = null

    /**
     * Disconnect timeout (v1.1.18): if the service never reports
     * stopped after a user disconnect, the home lands in IDLE after
     * [Vpn5gAutoConnect.DISCONNECT_TIMEOUT_MS] instead of sitting in
     * DISCONNECTING forever. Cancelled when the stop lands or the
     * service comes back.
     */
    private var disconnectTimeoutJob: Job? = null

    /**
     * Stop-completion gate (v1.1.42, item 5): disconnect completion is a
     * precondition for the next connect — a start landing while the old
     * core is still stopping is refused daemon-side and wedges the chain.
     * Completed by default (no stop in flight); [userDisconnect] replaces
     * it with a fresh uncompleted one, and the stop landing
     * ([onRunningChanged] false) or the disconnect timeout completes it.
     * [beginConnect] awaits it with a bounded timeout before emitting.
     */
    private var stopCompleted: CompletableDeferred<Unit> =
        CompletableDeferred<Unit>().apply { complete(Unit) }

    /** Last usage-sync report (v1.1.42, item 3): bytes + wall-clock ms, for the ticker throttle. */
    private var lastUsageReportBytes: Long = 0L
    private var lastUsageReportMs: Long = 0L

    /**
     * Entry-screen minimum-display gate (v1.1.32, Aref's order): the
     * 1→100 screen (with his entrance video) stays visible at least
     * [Vpn5gStartupProgress.MIN_DISPLAY_MS] so the video is actually
     * seen; the bar fills across that window and the home opens only
     * when the real work is done AND the window has elapsed.
     * [startupRealProgress] is the last REAL stage fraction; the
     * displayed fraction is the gated merge
     * ([Vpn5gStartupProgress.gatedFraction]). The sync itself is
     * never blocked by the gate — only the screen transition waits.
     */
    private var startupStartedAtMs: Long = 0L
    private var startupRealProgress: Float = 0f
    private var startupWorkDone: Boolean = false
    private var startupGateJob: Job? = null

    /** Startup progress ticker (v1.1.41, item 1): republishes the gated bar while work runs. */
    private var startupTickerJob: Job? = null

    /** Atomic-switch watchdog (v1.1.41, item 2): reverts to the previous working server. */
    private var switchWatchdogJob: Job? = null
    private var previousWorkingGuid: String? = null
    private var switchStartedAtMs: Long = 0L

    /** Daemon resync on resume (v1.1.41, item 3): MMKV fallback when no reply arrives. */
    private var daemonResyncJob: Job? = null
    private var daemonReplyReceived: Boolean = false

    /** Last wall-clock ms a UI standby probe round ran (v1.1.41, item 10). */
    private var standbyLastProbeMs: Long = 0L

    /** Periodic tunnel re-verification while connected (v1.1.4 §7). */
    private var reverifyJob: Job? = null
    private var ticksSinceReverify = 0

    /** In-session tunnel watchdog (v1.1.11): light exit-IP probe. */
    private var watchdogJob: Job? = null
    private var watchdogTicks = 0

    /**
     * Leaky-bucket watchdog failure score (v1.1.29, see
     * [Vpn5gWatchdogScore]) — replaces the old consecutive-failure
     * counter whose hard reset let flapping servers stay
     * "connected" while unusable. This UI watchdog is the BACKUP:
     * while the daemon heartbeat is fresh the daemon owns drop
     * detection and this score is not fed.
     */
    private var watchdogScore = 0.0

    /**
     * Drop-failover rounds with an empty pool (v1.1.11): counts the
     * no-candidate refresh rounds in [attemptAutoFailover] and
     * drives the growing retry backoff. Since v1.1.29 the rounds
     * are unbounded — while the switch is ON the failover never
     * gives up.
     */
    private var dropFailoverRounds = 0

    /**
     * Pre-ranked standby replacement queue (v1.1.29): guids of the
     * best standby servers, kept fresh by the in-session liveness
     * probes ([standbyJob]) so a drop switches with zero list
     * rebuild. Read by [attemptAutoFailover] / [nextBestServer]
     * through [Vpn5gFailoverPick].
     */
    @Volatile
    private var standbyQueue: List<String> = emptyList()
    private var standbyJob: Job? = null

    /** Persistent-connection reconnect (v1.1.12): bounded re-runs of the connect chain after an unexpected stop. */
    private var persistentReconnectJob: Job? = null
    private var persistentReconnectAttempts = 0

    /** Fired with the downloaded APK file; the Activity opens the installer. */
    private val _updateInstallEvent = MutableSharedFlow<File>(extraBufferCapacity = 1)
    val updateInstallEvent: SharedFlow<File> = _updateInstallEvent.asSharedFlow()

    /**
     * Fired once, on the first connect, when the battery-optimization
     * exemption is not yet granted (v1.1.12); the Activity owns the
     * system intent.
     */
    private val _batteryOptEvent = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val batteryOptEvent: SharedFlow<Unit> = _batteryOptEvent.asSharedFlow()

    /** Release asset picked by the update check; the download source. */
    private var pendingUpdateAsset: GithubReleaseAsset? = null
    private var updateDownloadJob: Job? = null

    private var verifyJob: Job? = null
    private val triedGuids = mutableSetOf<String>()
    private var verifyAttempts = 0
    private var tunnelFailedStop = false
    private var baselineIp: String? = null
    /**
     * True while the verification loop's own failover restart is in flight
     * (v1.1.5 §2 root fix): the daemon stop that belongs to that restart
     * must not cancel the waiting verification job or trigger the drop
     * detector — the job owns the restart and waits for the service to
     * come back with the next server. Written by the verify job, read on
     * the broadcast (main) thread.
     */
    @Volatile
    private var failoverRestartInProgress = false

    // Auto-failover on an unexpected drop (v1.1): when the service stops
    // without the user asking, without the 30-minute timer ending, and
    // without a tunnel-verification failure, the app reconnects to the
    // best server in another country (bounded attempts) and shows a notice.
    private var userStopRequested = false
    private var suppressAutoFailover = false
    private var sessionActive = false
    private var sessionStartedAtMs = 0L
    // v1.1.33: the v1.1.30 session-usage baseline field is gone —
    // the daemon now keeps a dedicated session byte counter
    // (Vpn5gVolumeStore.sessionBytes), real for every tier.
    private var droppedCountry: String? = null
    private var autoFailoverAttempts = 0
    private var autoFailoverPending = false
    private var failoverTargetName: String? = null
    private var autoFailoverJob: Job? = null

    /** Dismiss key of the app announcement the user closed (v1.1.5). */
    private var dismissedAnnouncementKey: String? = null

    /**
     * True when the startup signature check failed (v1.1.15, H3). The
     * field is the authority; [Vpn5gHomeUiState.tamperDetected] mirrors
     * it for the UI. A tampered build gets the free tier everywhere.
     */
    private var tamperDetected = false

    /**
     * User connects STARTED this app session (v1.1.15): connect #1 has
     * no forced ad; connects #2 and later (each after a disconnect)
     * show the interstitial first. Counts user-initiated attempts only
     * ([beginConnect] with userInitiated) — auto-reconnects and
     * failover restarts never count and never show an ad.
     */
    private var completedSessions = 0

    /**
     * Startup gift ad (v1.1.43, item 6): the gift ad shows FIRST
     * after an app start, once per launch. [startupAdShown] marks
     * that the launch's one startup ad was already presented (even
     * when closed early — an incomplete view records nothing, so
     * the ad may be due again on the NEXT launch). [startupAdActive]
     * is true only while that ad is on screen, so its completion
     * never touches the 30-minute timer-ad due flag.
     */
    private var startupAdShown = false
    private var startupAdActive = false

    /** Local ad-impression ledger (v1.1.15): ad id -> counters, persisted. */
    private var adImpressions: Vpn5gAds.AdImpressionStore = Vpn5gAds.AdImpressionStore()

    /**
     * The announcement to show from a fetched remote config, or null
     * when there is none, it is disabled, its text is blank, or the
     * user already dismissed this version of it.
     *
     * v1.1.30 (Aref's order): a premium user (subscriber or gift)
     * gets at most ONE ad or link-bearing announcement per day. A
     * link-bearing announcement shown to a premium user consumes
     * today's slot (recorded in the same impression ledger as the
     * interstitial); once the slot is used — by an ad or an earlier
     * announcement — no further link announcement shows that day.
     * Free users keep the existing dismiss-based behaviour.
     */
    private fun visibleAnnouncement(cached: AppConfigRemote): AnnouncementRemote? {
        val announcement = cached.announcement
        if (!Vpn5gAnnouncement.shouldShow(announcement, dismissedAnnouncementKey)) {
            return null
        }
        val state = _uiState.value
        val isPremium = state.isSubscriber || state.isGift
        val hasLink = !announcement?.link_url.isNullOrBlank()
        // v1.1.42 (item 8): an update announcement reaches EVERYONE —
        // free and subscribers alike. It is exempt from the premium
        // daily cap entirely: it is never hidden by it, and showing it
        // never consumes the premium slot.
        if (isPremium && hasLink && announcement != null &&
            !Vpn5gAds.isUpdateAnnouncement(announcement)
        ) {
            val today = java.time.LocalDate.now().toString()
            if (Vpn5gAds.premiumDailyCapReached(adImpressions, today)) return null
            adImpressions = Vpn5gAds.recordImpression(
                adImpressions,
                Vpn5gAds.announcementImpressionId(
                    Vpn5gAnnouncement.dismissKey(announcement)
                ),
                today,
            )
            saveAdImpressions()
        }
        return announcement
    }

    /**
     * Runtime tamper check (v1.1.15, H3): verifies the app's own
     * signing certificate against the NEW fixed key. Runs once, before
     * the startup sync publishes any premium state. A mismatch refuses
     * privileged features and falls back to the free tier — the user is
     * warned, the app never crashes. Root/emulator detection is a SOFT
     * signal only: logged, never blocking. Never throws.
     */
    private fun performTamperCheck() {
        val app = getApplication<Application>()
        val signatureOk = runCatching { Vpn5gTamperCheck.checkSignature(app) }
            .getOrDefault(true)
        val emulator = Vpn5gTamperCheck.isEmulator()
        val rooted = runCatching { Vpn5gTamperCheck.isRooted() }.getOrDefault(false)
        if (emulator || rooted) {
            LogUtil.e(
                AppConfig.TAG,
                "Vpn5gHomeViewModel: emulator=$emulator rooted=$rooted (soft signal only)",
            )
        }
        if (!signatureOk) {
            tamperDetected = true
            LogUtil.e(
                AppConfig.TAG,
                "Vpn5gHomeViewModel: signature mismatch — tampered build, free tier only",
            )
            _uiState.update {
                it.copy(
                    tamperDetected = true,
                    errorMessage = app.getString(R.string.vpn5g_tamper_warning),
                )
            }
        }
    }

    /** Loads the persisted ad-impression ledger (v1.1.15). */
    private fun loadAdImpressions() {
        val json = MmkvManager.decodeSettingsString(Vpn5gConstants.KEY_AD_IMPRESSIONS_JSON)
        if (json.isNullOrBlank()) return
        adImpressions = runCatching {
            JsonUtil.fromJsonSafe(json, Vpn5gAds.AdImpressionStore::class.java)
        }.getOrNull() ?: Vpn5gAds.AdImpressionStore()
    }

    /** Persists the ad-impression ledger (v1.1.15). */
    private fun saveAdImpressions() {
        runCatching {
            MmkvManager.encodeSettings(
                Vpn5gConstants.KEY_AD_IMPRESSIONS_JSON,
                JsonUtil.toJson(adImpressions),
            )
        }.onFailure {
            LogUtil.e(AppConfig.TAG, "Vpn5gHomeViewModel: save ad impressions failed", it)
        }
    }

    /** Loads the persisted expanded-country keys (v1.1.15). */
    private fun loadExpandedCountryKeys() {
        val keys = MmkvManager.decodeSettingsStringSet(Vpn5gConstants.KEY_EXPANDED_COUNTRY_KEYS)
        if (!keys.isNullOrEmpty()) {
            _uiState.update { it.copy(expandedCountryKeys = keys.toSet()) }
        }
    }

    /**
     * Toggles a locked-country group in Premium (v1.1.15). The state
     * lives in the ViewModel (durable, persisted) — the composable
     * only reads it. Groups start closed; the open/closed state is
     * preserved across uses.
     */
    fun toggleCountryExpanded(key: String) {
        val current = _uiState.value.expandedCountryKeys.toMutableSet()
        if (!current.add(key)) current.remove(key)
        val updated = current.toSet()
        _uiState.update { it.copy(expandedCountryKeys = updated) }
        viewModelScope.launch(Dispatchers.IO) {
            MmkvManager.encodeSettings(
                Vpn5gConstants.KEY_EXPANDED_COUNTRY_KEYS,
                updated.toMutableSet(),
            )
        }
    }

    /**
     * Routing mode (v1.1.21, Lantern routing screen): the choice is
     * persisted and mapped to the upstream per-app-proxy prefs (see
     * [Vpn5gRouting]) so the next connect uses it. The mapping is
     * applied synchronously — it is a small MMKV write — so a mode
     * change made just before a connect is never lost.
     */
    fun setRoutingMode(mode: Vpn5gRoutingMode) {
        Vpn5gRouting.apply(mode, _uiState.value.directFirst)
        _uiState.update { it.copy(routingMode = mode) }
    }

    /**
     * Direct-first switch (v1.1.21): under Smart routing, non-VPN
     * traffic tries a direct connection first. Same persistence and
     * mapping as [setRoutingMode].
     */
    fun setDirectFirst(on: Boolean) {
        Vpn5gRouting.apply(_uiState.value.routingMode, on)
        _uiState.update { it.copy(directFirst = on) }
    }

    /**
     * The active Instagram Safe Mode pin, or null when off (v1.1.34).
     * v1.1.43, item 7: subscription-only — a stored ON value is
     * harmless for a free user because every pick goes through here.
     */
    private fun igPinnedCountry(): String? =
        Vpn5gInstagramSafeMode.pinnedCountryForSubscriber(
            _uiState.value.igSafeEnabled,
            _uiState.value.igSafeCountryCode,
            _uiState.value.isSubscriber,
        )

    /** Display label (flag + Persian name) for a pinned country code. */
    private fun igPinnedCountryLabel(code: String): String {
        val server = _uiState.value.countries.flatMap { it.servers }
            .firstOrNull {
                Vpn5gInstagramSafeMode.matchesPinned(it.countryCode, code) &&
                    it.countryNameFa.isNotBlank()
            } ?: return code
        return "${server.flag} ${server.countryNameFa}".trim()
    }

    /**
     * Instagram Safe Mode toggle (v1.1.34): persisted at once so
     * the daemon honors the same pin. Turning it on with no
     * country chosen yet pins a sensible default — the current
     * server's country when connected (the live session's exit
     * country must not change), else the best-ping country (see
     * [Vpn5gInstagramSafeMode.defaultCountryCode]). Enabling
     * mid-session never yanks the live tunnel: the pin governs
     * every automatic pick from now on.
     */
    fun setInstagramSafeMode(enabled: Boolean) {
        // v1.1.43 (item 7): Safe Mode is subscription-only — a free
        // or gift-only user can never turn it on. Turning it off is
        // always allowed. The stored value is left as-is; the
        // pin-application gate makes it harmless.
        if (enabled && !_uiState.value.isSubscriber) return
        var country = _uiState.value.igSafeCountryCode
        if (enabled && country.isBlank()) {
            country = Vpn5gInstagramSafeMode.defaultCountryCode(
                _uiState.value.countries.flatMap { it.servers },
                MmkvManager.getSelectServer(),
            ).orEmpty()
        }
        Vpn5gInstagramSafeMode.save(enabled, country)
        _uiState.update { it.copy(igSafeEnabled = enabled, igSafeCountryCode = country) }
    }

    /** Instagram Safe Mode country pick (v1.1.34): persisted at once. */
    fun setInstagramSafeCountry(code: String) {
        val normalized = Vpn5gInstagramSafeMode.normalizeCode(code)
        Vpn5gInstagramSafeMode.save(_uiState.value.igSafeEnabled, normalized)
        _uiState.update { it.copy(igSafeCountryCode = normalized) }
    }

    /**
     * Drawer language (v1.1.21): applies the new locale immediately
     * (the activity recreates) and stores the choice in state so the
     * drawer reopens on the stored value.
     */
    fun setLanguage(code: String) {
        // v1.1.42 (item 6): a drawer pick is a choice too — mark it,
        // so the first-launch picker can never reappear afterwards.
        MmkvManager.encodeSettings(Vpn5gConstants.KEY_LANGUAGE_CHOSEN, true)
        AppLocaleManager.setApplicationLanguage(code)
        _uiState.update { it.copy(languageCode = code) }
        // v1.1.41 (item 11c): the activity recreates, but the
        // ViewModel survives — re-resolve every resolved string it
        // holds, or the home keeps the old language's texts.
        refreshLocalizedState()
    }

    /**
     * First-launch language pick (v1.1.41, item 11a): persist the
     * choice, open the app in it, and only then start the startup
     * sync. The picker is shown once; the stored choice is the
     * marker.
     */
    fun chooseLanguage(code: String) {
        // v1.1.42 (item 6): write the "chosen" flag SYNCHRONOUSLY,
        // before applying the locale (the activity recreates) — the
        // picker must never reappear after this pick, whatever happens
        // next.
        MmkvManager.encodeSettings(Vpn5gConstants.KEY_LANGUAGE_CHOSEN, true)
        setLanguage(code)
        _uiState.update { it.copy(showLanguagePicker = false) }
        runStartupSync()
    }

    /**
     * Re-resolves ViewModel-held display strings after a language
     * change (v1.1.41, item 11c). The operator label is re-detected
     * and the transient tunnel message is cleared — the composable
     * derives the default message from the connect state, so the
     * next render shows the new locale. Server-provided strings
     * (notice, announcement, plans) are not locale-dependent.
     */
    private fun refreshLocalizedState() {
        val operator = Vpn5gOperator.detect(getApplication())
        Vpn5gOperator.storeCurrentKey(operator.key)
        _uiState.update {
            it.copy(operatorLabel = operator.labelFa, tunnelMessage = null)
        }
    }

    /**
     * Drawer appearance (v1.1.21): "0" = system, "1" = light,
     * "2" = dark. Applies immediately and stores the choice.
     */
    fun setThemeMode(mode: String) {
        ThemeManager.setThemeMode(mode)
        _uiState.update { it.copy(themeMode = mode) }
    }

    /**
     * Startup notice (v1.1.22): persist the shown-flag the FIRST time
     * the notice is displayed, so it never shows again on later
     * launches — including after updates, and even if the user kills
     * the app mid-read. Idempotent; deliberately does NOT touch the
     * in-memory state, so the current session keeps showing the
     * notice until it is dismissed or completed.
     */
    fun markStartupNoticeShown() {
        runCatching {
            MmkvManager.encodeSettings(Vpn5gConstants.KEY_STARTUP_NOTICE_SHOWN, true)
        }
    }

    /**
     * Startup notice (v1.1.21, once-only since v1.1.22): dismiss for
     * the current session. Also persists the shown-flag, so a dismiss
     * without a prior display-mark still never shows the notice again.
     */
    fun dismissStartupNotice() {
        markStartupNoticeShown()
        _uiState.update { it.copy(startupNoticeDismissed = true) }
    }

    /**
     * Startup notice (v1.1.21): advance one page — «بعدی» on pages
     * 0 and 1. Clamped to the last page (2); the last page offers
     * the Guide and the dismiss button instead.
     */
    fun advanceStartupNotice() {
        _uiState.update {
            it.copy(startupNoticePage = (it.startupNoticePage + 1).coerceAtMost(2))
        }
    }

    /**
     * Terms & Conditions (v1.1.21): the user ticked the checkbox on
     * the notice's last page — persist the acceptance (MMKV) and
     * publish it, so the login button enables at once and the user is
     * never asked to re-tick on later launches. One-way: there is no
     * un-accept path in the app.
     */
    fun acceptTerms() {
        MmkvManager.encodeSettings(Vpn5gConstants.KEY_TERMS_ACCEPTED, true)
        markStartupNoticeShown()
        _uiState.update { it.copy(termsAccepted = true) }
    }

    private val serviceReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val safeIntent = intent ?: return
            when (safeIntent.getIntExtra("key", 0)) {
                AppConfig.MSG_STATE_RUNNING,
                AppConfig.MSG_STATE_START_SUCCESS -> onRunningChanged(true)
                AppConfig.MSG_STATE_NOT_RUNNING,
                AppConfig.MSG_STATE_STOP_SUCCESS -> onRunningChanged(false)
                AppConfig.MSG_STATE_START_FAILURE -> {
                    onRunningChanged(false)
                    // The raw failure text comes from the core (English);
                    // log it, but show the user a short Persian message.
                    LogUtil.e(
                        AppConfig.TAG,
                        "Vpn5gHomeViewModel: service start failed: " +
                            safeIntent.getStringExtra("content"),
                    )
                    Vpn5gSounds.playError()
                    _uiState.update {
                        it.copy(
                            errorMessage = getApplication<Application>()
                                .getString(R.string.vpn5g_start_failed),
                        )
                    }
                }
            }
        }
    }

    init {
        ContextCompat.registerReceiver(
            application,
            serviceReceiver,
            IntentFilter(AppConfig.BROADCAST_ACTION_ACTIVITY),
            Utils.receiverFlags(),
        )
        MessageHelper.sendMsg2Service(application, AppConfig.MSG_REGISTER_CLIENT, "")

        // Dismissed announcement (v1.1.5): loaded once; a newly published
        // announcement version (new id) is shown again after a dismiss.
        dismissedAnnouncementKey = MmkvManager.decodeSettingsString(
            Vpn5gConstants.KEY_ANNOUNCEMENT_DISMISSED
        )

        // v1.1.42 (item 4): seed from the MMKV cross-process stamps
        // BEFORE the first composition — a live tunnel from before the
        // app was closed must never first paint as OFF. The daemon
        // reply / 2 s timeout (refreshDaemonState) corrects this within
        // 2 s; the seed only ever moves IDLE → CREATING_TUNNEL.
        if (Vpn5gDaemonHeartbeat.isCoreAliveFresh() ||
            Vpn5gDaemonHeartbeat.isHeartbeatFresh()
        ) {
            _uiState.update {
                it.copy(
                    isRunning = true,
                    connectState = Vpn5gConnectState.CREATING_TUNNEL,
                )
            }
        }

        // v1.1.15 (anti-tamper H3 + speeds root-cause fix): BEFORE any
        // premium state is published, verify our own signing
        // certificate on a background thread; then turn the core stats
        // setting on once — the running core only gets a `stats` block
        // when PREF_SPEED_ENABLED is true, and that setting defaults to
        // false with nothing in the VPN5G flow ever setting it, so the
        // core ran with NO stats and every speed read 0 (the 1.1.14
        // bug). The legacy settings UI is unreachable in this app, so
        // nothing can turn it back off. Only then does the startup sync
        // run (its cached publish already forces the free tier when the
        // build is tampered).
        viewModelScope.launch(Dispatchers.IO) {
            performTamperCheck()
            if (!MmkvManager.decodeSettingsBool(AppConfig.PREF_SPEED_ENABLED, false)) {
                MmkvManager.encodeSettings(AppConfig.PREF_SPEED_ENABLED, true)
            }
            loadAdImpressions()
            loadExpandedCountryKeys()
            // Startup sync (v1.1.14): show the last stored list
            // immediately, then run the live refresh with REAL 0→100%
            // progress; the home screen opens only when the sync
            // finishes with at least one server (otherwise a retry
            // state — never a hang at 100% and never home with an empty
            // pool). The bundled snapshot fills a first launch so the
            // list is never empty on entry. v1.1.15: with a cached list
            // the home opens fast and the refresh runs in the
            // background instead of blocking entry.
            // v1.1.41 (item 11a) + v1.1.42 (item 6): first launch asks the
            // language FIRST — the app opens only after the user picks.
            // The choice is remembered in the dedicated
            // KEY_LANGUAGE_CHOSEN flag, so this runs once; the pick
            // calls chooseLanguage, which starts the sync. PREF_LANGUAGE
            // is NOT the marker: AppLocaleManager's migration pre-writes
            // it to "fa" on a fresh install, so it can never be missing
            // at this point.
            if (Vpn5gLanguagePicker.shouldShowPicker(
                    MmkvManager.decodeSettingsBool(
                        Vpn5gConstants.KEY_LANGUAGE_CHOSEN, false
                    )
                )
            ) {
                _uiState.update { it.copy(showLanguagePicker = true) }
            } else {
                runStartupSync()
            }
        }

        // Restore the manual server pick (v1.1.5 §3): the choice survives
        // restarts; the pick is re-validated on every connect, so a stale
        // stored GUID can never connect to a dead server.
        val savedManualGuid = MmkvManager.decodeSettingsString(
            Vpn5gConstants.KEY_MANUAL_SERVER_GUID
        )?.takeIf { it.isNotBlank() }
        if (savedManualGuid != null) {
            _uiState.update {
                it.copy(
                    connectMode = Vpn5gConnectMode.MANUAL,
                    manualGuid = savedManualGuid,
                )
            }
        }

        // Restore the routing screen choices (v1.1.21): the mode and the
        // direct-first switch, plus the drawer language and appearance,
        // so the screens open on the stored values. The routing mapping
        // is re-applied here too, so the stored mode is always the one
        // the next connect sees even if the app was killed mid-change.
        // Language is the MMKV PREF_LANGUAGE value ("auto" = system);
        // theme is the ThemeManager flow's current value.
        // v1.1.29 (Aref's order): one-time default per-app seed —
        // Instagram + Telegram use the VPN by default (allowlist),
        // only when installed and only if the user never customized
        // the selection/routing. Runs BEFORE the routing restore so
        // the seeded prefs are what the next connect sees.
        Vpn5gRouting.seedPerAppDefaultsIfNeeded { pkg ->
            try {
                getApplication<Application>().packageManager.getPackageInfo(pkg, 0)
                true
            } catch (e: Exception) {
                false
            }
        }
        // v1.1.34 (Aref's order): one-time Iranian-apps bypass seed —
        // Iranian apps never use the tunnel by default (applied in
        // CoreVpnService.configurePerAppProxy via perAppDecision).
        Vpn5gRouting.seedIranianBypassIfNeeded()
        // v1.1.29 (Aref's order): entering the app with another
        // VPN active must be visible at once (Home banner).
        checkOtherVpn()
        val savedMode = Vpn5gRouting.loadMode()
        val savedDirectFirst = Vpn5gRouting.loadDirectFirst()
        // Re-apply the routing mapping only when a mode was actually
        // chosen (stored). With no stored mode the raw per-app prefs
        // stand — that is what keeps the seeded allowlist (and any
        // per-app-screen edits) from being overwritten on startup.
        if (MmkvManager.decodeSettingsString(Vpn5gRouting.KEY_ROUTING_MODE) != null) {
            Vpn5gRouting.apply(savedMode, savedDirectFirst)
        }
        _uiState.update {
            it.copy(
                routingMode = savedMode,
                directFirst = savedDirectFirst,
                // v1.1.34: Instagram Safe Mode — persisted toggle +
                // pinned country, restored so the UI and the daemon
                // enforce the same pin from the first pick.
                igSafeEnabled = Vpn5gInstagramSafeMode.loadEnabled(),
                igSafeCountryCode = Vpn5gInstagramSafeMode.loadCountryCode(),
                languageCode = MmkvManager.decodeSettingsString(
                    AppConfig.PREF_LANGUAGE
                ) ?: "fa",
                themeMode = ThemeManager.themeMode.value,
                // v1.1.21: T&C acceptance is persisted — a user who
                // ticked it once is never asked again.
                termsAccepted = MmkvManager.decodeSettingsBool(
                    Vpn5gConstants.KEY_TERMS_ACCEPTED, false
                ),
                // v1.1.22: the notice shows only on the first entry
                // after install — a user who already saw it on an
                // earlier launch never sees it again.
                startupNoticeShownBefore = MmkvManager.decodeSettingsBool(
                    Vpn5gConstants.KEY_STARTUP_NOTICE_SHOWN, false
                ),
            )
        }

        // Re-check the operator when the network changes (v1.1.14): the
        // list is re-sorted for the new operator; a live session is kept
        // unless the operator change breaks it (the watchdog handles
        // that). Registration is best-effort and unregistered on clear.
        registerNetworkCallback()

        // Live tunnel speeds (v1.1.14): the monitor only polls while a
        // session runs; the state below is zero the rest of the time.
        viewModelScope.launch {
            Vpn5gSpeedMonitor.speeds.collect { speed ->
                _uiState.update {
                    it.copy(
                        downloadSpeedBps = speed.downBps,
                        uploadSpeedBps = speed.upBps,
                    )
                }
            }
        }

        // App update check (v1.1.3): once per day at most, silent on failure.
        checkForUpdate()

        viewModelScope.launch {
            while (isActive) {
                delay(5 * 60_000L)
                refresh()
            }
        }

        // Warm standby pool (v1.1.24, Lantern-inspired): while the
        // VPN is idle, real-probe a bounded batch of stored
        // profiles on an interval so proven servers are already
        // waiting at tap-time (the 1.1.14 feel). Never while the
        // VPN runs (no throwaway core next to the live one) and
        // never overlapping a refresh. Bounded batch + budget in
        // Vpn5gSync.warmProbeStoredProfiles keep battery/data sane.
        viewModelScope.launch(Dispatchers.IO) {
            // v1.1.25: the FIRST warm batch runs immediately on entry
            // (no leading 120 s delay), so behind the scenes the
            // verified pool is already building while the user reads
            // the home screen and the first tap connects fast. Later
            // batches keep the bounded interval.
            var firstWarmBatch = true
            while (isActive) {
                if (!firstWarmBatch) {
                    delay(Vpn5gConstants.WARM_PROBE_INTERVAL_MS)
                    if (!isActive) break
                }
                val state = _uiState.value
                if (state.isRunning || state.isRefreshing) {
                    // Busy (startup refresh in flight): retry the
                    // first batch shortly instead of waiting a full
                    // interval, so the pool still warms on entry.
                    if (firstWarmBatch) delay(5_000L)
                    continue
                }
                firstWarmBatch = false
                val verified = runCatching {
                    Vpn5gSync.warmProbeStoredProfiles(getApplication())
                }.getOrDefault(0)
                if (verified > 0 && isActive && !_uiState.value.isRunning) {
                    val countries = runCatching {
                        Vpn5gSync.loadGroupedServers(forceFreeTier = tamperDetected)
                    }.getOrElse { emptyList() }
                    if (countries.isNotEmpty()) {
                        _uiState.update {
                            it.copy(
                                countries = Vpn5gCountryGroups.mergeEnrichment(
                                    it.countries, countries
                                )
                            )
                        }
                        refreshSelection()
                    }
                }
            }
        }

        // Standby liveness during a session (v1.1.29): while
        // CONNECTED, keep the top standby candidates' reachability
        // fresh with direct TCP(+TLS) handshake probes — no second
        // core (the app process is excluded from the tunnel, so
        // the socket measures the server from the device network)
        // — and maintain the pre-ranked replacement queue so a
        // drop switches with zero list rebuild. The warm pool
        // above only runs while idle; before 1.1.29 the standby
        // list simply aged during a session and failover burned
        // full verify budgets on long-dead servers.
        standbyJob = viewModelScope.launch(Dispatchers.IO) {
            while (isActive) {
                delay(Vpn5gConstants.STANDBY_LIVENESS_INTERVAL_MS)
                val state = _uiState.value
                if (!state.isRunning ||
                    state.connectState != Vpn5gConnectState.CONNECTED
                ) {
                    continue
                }
                // v1.1.41 (item 10, smart battery): only probe when
                // the queue actually needs it — a full, freshly
                // probed queue is never re-measured.
                val probeNowMs = System.currentTimeMillis()
                val probeDecision = Vpn5gSweepBounds.shouldProbeStandby(
                    tunnelUp = true,
                    queueSize = standbyQueue.size,
                    queueFresh = probeNowMs - standbyLastProbeMs <
                        Vpn5gSweepBounds.STANDBY_PROBE_INTERVAL_MS,
                    lastProbeMs = standbyLastProbeMs,
                    nowMs = probeNowMs,
                )
                if (probeDecision != Vpn5gSweepBounds.StandbyProbeDecision.PROBE) continue
                val currentGuid = MmkvManager.getSelectServer()
                // v1.1.34 (Instagram Safe Mode): the standby queue
                // only ever holds pinned-country servers while the
                // mode is on, so a failover can never land outside
                // the locked country.
                val igPinned = igPinnedCountry()
                val candidates = state.countries
                    .flatMap { it.servers }
                    .filter {
                        it.guid != currentGuid &&
                            Vpn5gInstagramSafeMode.matchesPinned(
                                it.countryCode, igPinned,
                            )
                    }
                    .sortedWith(
                        compareBy({ !it.hasRealPing }, { it.pingMillis })
                    )
                    .take(Vpn5gConstants.STANDBY_PROBE_K)
                if (candidates.isEmpty()) continue
                val results = candidates.map { server ->
                    async {
                        val profile = MmkvManager.decodeServerConfig(server.guid)
                        if (profile == null) {
                            Vpn5gStandbyLiveness.Result(server.guid, -1L, false)
                        } else {
                            Vpn5gStandbyLiveness.probe(server.guid, profile)
                        }
                    }
                }.awaitAll()
                standbyQueue = Vpn5gStandbyLiveness.rankQueue(results)
                standbyLastProbeMs = System.currentTimeMillis()
                // v1.1.33: persist the queue so the daemon failover
                // pick (tier 0) can use it with this process dead.
                Vpn5gStandbyLiveness.persistQueue(standbyQueue)
                // Refresh the shown TCP delays for probed servers so
                // the ranking the user sees is not minutes old.
                val delays = results.filter { it.alive }
                    .associate { it.guid to it.tcpDelayMs }
                if (delays.isNotEmpty()) {
                    _uiState.update { current ->
                        current.copy(
                            countries = current.countries.map { country ->
                                country.copy(
                                    servers = country.servers.map { server ->
                                        delays[server.guid]?.let { delay ->
                                            server.copy(pingMillis = delay)
                                        } ?: server
                                    }
                                )
                            }
                        )
                    }
                }
            }
        }

        // Pending-failover resume (v1.1.29): a failover restart was
        // requested but the process died (or the emit was lost)
        // before the tunnel verified. If the session is still
        // persistent (the user never disconnected) and the service
        // is not running, resume the failover instead of stranding
        // the session. A fresh entry with no live session has no
        // pending guid, so the 1.1.25 no-auto-connect rule stands.
        viewModelScope.launch {
            delay(DROP_FAILOVER_DEBOUNCE_MS)
            if (!isActive || userStopRequested) return@launch
            if (_uiState.value.isRunning) return@launch
            if (!Vpn5gConnectionPersistence.isPersistentConnection()) return@launch
            if (Vpn5gDaemonHeartbeat.pendingFailoverGuid().isBlank()) return@launch
            if (Vpn5gDaemonHeartbeat.isHeartbeatFresh()) return@launch
            LogUtil.i(AppConfig.TAG, "Vpn5gHomeViewModel: resuming pending failover")
            autoFailoverPending = true
            attemptAutoFailover()
        }

        // Baseline public IP for the tunnel check (background, best effort).
        viewModelScope.launch(Dispatchers.IO) {
            baselineIp = Vpn5gTunnelCheck.publicIpDirect()
        }

        // Live 30-minute countdown, once a second while connected, plus
        // a 60-second tunnel re-verification while connected (v1.1.4 §7):
        // a tunnel that silently stops carrying traffic must not keep
        // showing "connected". v1.1.11: subscribers have no countdown
        // (remainingMillis stays null) and a light watchdog probe every
        // 20 s drops a dead tunnel fast so the failover can switch.
        viewModelScope.launch {
            while (isActive) {
                delay(1_000L)
                val state = _uiState.value
                if (state.isRunning) {
                    _uiState.update {
                        it.copy(
                            // v1.1.11/1.1.14: subscribers AND gift-tier
                            // users have no countdown (no 30-minute
                            // timer while the gift lasts).
                            remainingMillis = if (state.isSubscriber || state.isGift) {
                                null
                            } else {
                                Vpn5gTimer.remainingMillis()
                            }
                        )
                    }
                    // v1.1.18 (volume, Model B): the daemon accumulates
                    // real tunnel bytes into MMKV; re-read the counter
                    // every second so the subscription panel stays
                    // live, and catch a cap reached mid-session.
                    // v1.1.33: session usage comes from the daemon's
                    // dedicated session counter (real bytes, every
                    // tier — the old grant-minus-baseline math always
                    // showed 0 for the free tier).
                    val consumed = Vpn5gVolumeStore.consumedBytes()
                    val sessionBytes = Vpn5gVolumeStore.sessionBytes()
                    if (consumed != state.volumeConsumedBytes ||
                        sessionBytes != state.sessionConsumedBytes
                    ) {
                        _uiState.update {
                            it.copy(
                                volumeConsumedBytes = consumed,
                                sessionConsumedBytes = sessionBytes,
                            )
                        }
                    }
                    // v1.1.42 (item 3): throttled server sync of the
                    // counter — at least 50 MB since the last report,
                    // or 5 min while the tunnel runs. Best-effort; the
                    // disconnect report is the reliable one.
                    if (state.isRunning &&
                        (consumed - lastUsageReportBytes >=
                            Vpn5gConstants.USAGE_REPORT_MIN_BYTES_DELTA ||
                            System.currentTimeMillis() - lastUsageReportMs >=
                            Vpn5gConstants.USAGE_REPORT_MIN_INTERVAL_MS)
                    ) {
                        reportUsageNow()
                    }
                    // v1.1.33: the connecting video belongs to the
                    // first manual activation only — disarm as soon
                    // as the chain settles so a later automatic
                    // switch never re-shows it.
                    if (state.connectVideoArmed &&
                        Vpn5gAutoConnect.connectVideoFinished(state.connectState)
                    ) {
                        _uiState.update { it.copy(connectVideoArmed = false) }
                    }
                    if ((state.isSubscriber || state.isGift) &&
                        Vpn5gSubscriptionStatus.isVolumeExhausted(
                            state.userSubscription,
                            Vpn5gVolumeStore.consumedState(),
                        )
                    ) {
                        onVolumeExhausted()
                    }
                    if (state.connectState == Vpn5gConnectState.CONNECTED) {
                        ticksSinceReverify++
                        if (ticksSinceReverify >= 60) {
                            ticksSinceReverify = 0
                            reverifyTunnel()
                        }
                        watchdogTicks++
                        if (watchdogTicks >= WATCHDOG_PROBE_INTERVAL_TICKS) {
                            watchdogTicks = 0
                            runWatchdogProbe()
                        }
                    } else {
                        ticksSinceReverify = 0
                        watchdogTicks = 0
                        watchdogScore = 0.0
                    }
                }
            }
        }
    }

    override fun onCleared() {
        verifyJob?.cancel()
        updateDownloadJob?.cancel()
        connectChainJob?.cancel()
        disconnectTimeoutJob?.cancel()
        reverifyJob?.cancel()
        watchdogJob?.cancel()
        autoFailoverJob?.cancel()
        persistentReconnectJob?.cancel()
        standbyJob?.cancel()
        Vpn5gSpeedMonitor.stop()
        runCatching {
            val manager = getApplication<Application>()
                .getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            networkCallback?.let { manager?.unregisterNetworkCallback(it) }
        }.onFailure {
            LogUtil.e(AppConfig.TAG, "Vpn5gHomeViewModel: unregister network callback failed", it)
        }
        networkCallback = null
        runCatching {
            MessageHelper.sendMsg2Service(getApplication(), AppConfig.MSG_UNREGISTER_CLIENT, "")
        }.onFailure {
            LogUtil.e(AppConfig.TAG, "Vpn5gHomeViewModel: unregister failed", it)
        }
        runCatching {
            getApplication<Application>().unregisterReceiver(serviceReceiver)
        }.onFailure {
            LogUtil.e(AppConfig.TAG, "Vpn5gHomeViewModel: unregister receiver failed", it)
        }
        super.onCleared()
    }

    /** Operator-change listener (v1.1.14); null until registered. */
    private var networkCallback: ConnectivityManager.NetworkCallback? = null

    /** Registers the default-network callback (API 24+); best effort. */
    private fun registerNetworkCallback() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) return
        try {
            val manager = getApplication<Application>()
                .getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return
            val callback = object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    onNetworkChanged()
                }

                override fun onLost(network: Network) {
                    onNetworkChanged()
                }

                override fun onCapabilitiesChanged(
                    network: Network,
                    capabilities: NetworkCapabilities,
                ) {
                    onNetworkChanged()
                }
            }
            manager.registerDefaultNetworkCallback(callback)
            networkCallback = callback
        } catch (e: Exception) {
            LogUtil.e(AppConfig.TAG, "Vpn5gHomeViewModel: network callback failed", e)
        }
    }

    /**
     * Re-detects the operator after a network change (v1.1.14): when the
     * operator key changed, the list is rebuilt so the servers that
     * verified on the new operator sort first; a live session is kept
     * (only the list order changes — the watchdog drops a broken tunnel
     * on its own). Never throws.
     */
    private fun onNetworkChanged() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val operator = Vpn5gOperator.detect(getApplication())
                val changed = operator.key != Vpn5gOperator.currentKey()
                Vpn5gOperator.storeCurrentKey(operator.key)
                if (changed) {
                    val countries = runCatching { Vpn5gSync.loadGroupedServers(forceFreeTier = tamperDetected) }
                        .getOrElse { emptyList() }
                    _uiState.update {
                        it.copy(operatorLabel = operator.labelFa, countries = countries)
                    }
                    refreshSelection()
                    // v1.1.24 (network-change recovery, radiance-
                    // style): the underlying network changed
                    // (Wi-Fi ↔ mobile / operator switch). While
                    // CONNECTED, re-verify the tunnel NOW instead
                    // of waiting for the 20 s watchdog — a tunnel
                    // the change killed is dropped at once and the
                    // failover switches server. While idle, the
                    // baseline (pre-tunnel) IP belongs to the old
                    // network, so it is re-fetched for the next
                    // verification. Gated on a real operator-key
                    // change so capability chatter cannot spam it.
                    val state = _uiState.value
                    if (state.isRunning &&
                        state.connectState == Vpn5gConnectState.CONNECTED
                    ) {
                        LogUtil.i(
                            AppConfig.TAG,
                            "Vpn5gHomeViewModel: network changed while " +
                                "connected; re-verifying tunnel now",
                        )
                        reverifyTunnel()
                    } else if (!state.isRunning) {
                        baselineIp = Vpn5gTunnelCheck.publicIpDirect()
                    }
                } else {
                    _uiState.update { it.copy(operatorLabel = operator.labelFa) }
                }
            } catch (e: Exception) {
                LogUtil.e(AppConfig.TAG, "Vpn5gHomeViewModel: operator re-detect failed", e)
            }
        }
    }

    /**
     * Re-detects the operator on demand (v1.1.14): called after the
     * carrier-name permission is granted, and after a denied request
     * (detect degrades to "mobile" on its own). Never throws.
     */
    fun refreshOperator() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val operator = Vpn5gOperator.detect(getApplication())
                Vpn5gOperator.storeCurrentKey(operator.key)
                val countries = runCatching { Vpn5gSync.loadGroupedServers(forceFreeTier = tamperDetected) }
                    .getOrElse { _uiState.value.countries }
                _uiState.update {
                    it.copy(operatorLabel = operator.labelFa, countries = countries)
                }
                refreshSelection()
            } catch (e: Exception) {
                LogUtil.e(AppConfig.TAG, "Vpn5gHomeViewModel: refresh operator failed", e)
            }
        }
    }

    /** Publishes a REAL startup stage fraction through the gate. */
    private fun publishStartupProgress(real: Float) {
        if (real > startupRealProgress) startupRealProgress = real
        publishGatedStartupProgress()
    }

    /** Publishes the gated (displayed) startup fraction; never backwards. */
    private fun publishGatedStartupProgress() {
        val elapsed = if (startupStartedAtMs > 0L) {
            System.currentTimeMillis() - startupStartedAtMs
        } else {
            0L
        }
        val shown = Vpn5gStartupProgress.gatedFraction(
            startupRealProgress, elapsed, startupWorkDone,
        )
        _uiState.update {
            it.copy(startupProgress = maxOf(it.startupProgress, shown))
        }
    }

    /**
     * Marks the real startup work done and runs the minimum-display
     * gate (v1.1.32): the entry screen leaves only when the work is
     * done AND [Vpn5gStartupProgress.MIN_DISPLAY_MS] has elapsed.
     * No-op once the home is already open.
     */
    private fun markStartupWorkDone() {
        if (_uiState.value.startupDone) return
        startupWorkDone = true
        publishGatedStartupProgress()
        if (startupGateJob?.isActive == true) return
        startupGateJob = viewModelScope.launch {
            while (!_uiState.value.startupDone) {
                val elapsed = System.currentTimeMillis() - startupStartedAtMs
                if (Vpn5gStartupProgress.gateOpen(elapsed, startupWorkDone)) {
                    _uiState.update {
                        it.copy(startupProgress = 1f, startupDone = true)
                    }
                    // v1.1.43 (item 6): the home just appeared — the
                    // gift ad goes FIRST, once per launch, before any
                    // connect ad. The cached config (with ads) is
                    // already in state; the ad never delays the home.
                    prepareStartupAd()
                    break
                }
                publishGatedStartupProgress()
                delay(100L)
            }
        }
    }

    /**
     * Startup sync (v1.1.14): cached list first (with the bundled
     * fallback on a first launch), then the live refresh with REAL
     * progress. Retried from the startup screen's retry button via
     * [retryStartupSync].
     */
    private fun runStartupSync() {
        viewModelScope.launch(Dispatchers.IO) {
            // v1.1.32: the minimum-display clock starts with the sync.
            startupStartedAtMs = System.currentTimeMillis()
            startupRealProgress = 0f
            startupWorkDone = false
            // v1.1.41 (item 1): the bar must climb from the START —
            // republish the gated progress every 150 ms while the
            // work runs, so a slow fetch/enrich step (which publishes
            // nothing while it runs) can never freeze the bar at
            // ~11%. The gate job below takes over once the work is
            // done; the ticker exits on its own then.
            startupTickerJob?.cancel()
            startupTickerJob = viewModelScope.launch {
                while (isActive && !startupWorkDone) {
                    publishGatedStartupProgress()
                    delay(150L)
                }
            }
            _uiState.update { it.copy(startupError = false) }
            publishStartupProgress(
                Vpn5gStartupProgress.fraction(
                    Vpn5gStartupProgress.Stage.LOADING_CACHE, 0f
                )
            )
            val cached = Vpn5gRemoteConfig.cached()
            // A failure to read the stored list must never leave the
            // home screen stuck on "loading": fall back to an empty list.
            var countries = runCatching { Vpn5gSync.loadGroupedServers(forceFreeTier = tamperDetected) }.getOrElse {
                LogUtil.e(AppConfig.TAG, "Vpn5gHomeViewModel: load failed", it)
                emptyList()
            }
            var usedFallback = false
            if (countries.isEmpty()) {
                val imported = Vpn5gSync.loadBundledFallback(getApplication())
                if (imported > 0) {
                    countries = runCatching { Vpn5gSync.loadGroupedServers(forceFreeTier = tamperDetected) }.getOrElse { emptyList() }
                    usedFallback = true
                }
            }
            val operator = Vpn5gOperator.detect(getApplication())
            Vpn5gOperator.storeCurrentKey(operator.key)
            val nowSeconds = System.currentTimeMillis() / 1000
            val effective = Vpn5gSubscriptionStatus.loadEffective(nowSeconds)
            // v1.1.18 (Model B): the cached tier follows the volume
            // state too, and the counter belongs to the cached
            // effective grant from this launch on.
            Vpn5gVolumeStore.ensureGrant(effective)
            val volume = Vpn5gVolumeStore.consumedState()
            // v1.1.15 (anti-tamper, H3): a tampered build never publishes
            // a cached premium tier — the local cache is only a display
            // hint, never the authority.
            val subscriber = if (tamperDetected) {
                false
            } else {
                Vpn5gSubscriptionStatus.isSubscriber(effective, nowSeconds, volume)
            }
            val gift = if (tamperDetected) {
                false
            } else {
                Vpn5gSubscriptionStatus.isGiftTier(effective, nowSeconds, volume)
            }
            val giftHours = if (tamperDetected) {
                0L
            } else {
                Vpn5gSubscriptionStatus.giftRemainingHours(effective, nowSeconds, volume)
            }
            _uiState.update {
                it.copy(
                    isLoading = false,
                    countries = countries,
                    subscriptionStatus = cached.subscription_status,
                    notice = cached.notice,
                    announcement = visibleAnnouncement(cached),
                    ads = cached.ads,
                    profileLinks = cached.profile_links.orEmpty(),
                    menuItems = cached.menu_items.orEmpty(),
                    promoCodes = cached.codes,
                    plans = cached.plans,
                    paymentGateway = cached.payment_gateway,
                    trialEnabled = cached.trial_enabled ?: false,
                    trialHours = Vpn5gRemoteCommands.clampTrialHours(cached.trial_hours),
                    signedInEmail = Vpn5gAuthService.currentSession()?.email,
                    deviceId = Vpn5gAuthService.deviceId(),
                    userSubscription = effective,
                    isSubscriber = subscriber,
                    isGift = gift,
                    giftRemainingHours = giftHours,
                    volumeConsumedBytes = Vpn5gVolumeStore.consumedBytes(),
                    tamperDetected = tamperDetected,
                    operatorLabel = operator.labelFa,
                    offline = usedFallback,
                    // v1.1.16: a crash report from an earlier run waits
                    // on the home screen until shared or dismissed.
                    crashReportAvailable = Vpn5gCrashHandler.hasCrashReport(
                        getApplication()
                    ),
                )
            }
            publishStartupProgress(
                Vpn5gStartupProgress.fraction(
                    Vpn5gStartupProgress.Stage.LOADING_CACHE, 1f
                )
            )
            refreshSelection()
            enrichCountries()
            // v1.1.15 (fast startup, D): with a cached list the home is
            // ready NOW — enter immediately and run the heavy refresh in
            // the background; never block entry on a full re-ping. 100%
            // only when the home is truly ready (the cached list is
            // shown).
            if (countries.isNotEmpty()) {
                // v1.1.32: the real work is done; the entry screen
                // still holds for the minimum-display window so the
                // entrance video is seen (the gate opens the home).
                markStartupWorkDone()
                // v1.1.25: NO startup auto-connect — the app connects
                // only when the user taps the switch (Aref's order).
                refreshInternal(onProgress = null, finishStartup = false)
                return@launch
            }
            // v1.1.16 (first screen < 20 s): with NO cached list the
            // old code blocked entry on the FULL refresh (8 sequential
            // sources + full TCP ping + 45 s real probe — minutes on a
            // fresh install). Now the quick refresh runs instead,
            // bounded HARD at 20 s: two small sources in parallel + a
            // 12-server real probe (the bundled fallback already
            // published above when it imported anything). Whatever it
            // verifies opens the home; the full refresh still runs
            // afterwards in the background.
            val quickResult = withTimeoutOrNull(STARTUP_DEADLINE_MS) {
                Vpn5gSync.quickRefresh(
                    getApplication(),
                    skipRealProbe = false,
                    onProgress = { stage, within ->
                        publishStartupProgress(
                            Vpn5gStartupProgress.fraction(stage, within)
                        )
                    },
                )
            }
            var quickCountries = runCatching {
                Vpn5gSync.loadGroupedServers(forceFreeTier = tamperDetected)
            }.getOrElse { emptyList() }
            if (quickCountries.isEmpty()) {
                // v1.1.42 (item 1): the seed was skipped above because
                // the stored list looked non-empty, or the fetch was
                // cancelled by the deadline before it stored anything.
                // Import the bundled snapshot now and reload once more;
                // the fatal screen shows only when storage is REALLY
                // empty after this second attempt.
                if (Vpn5gSync.loadBundledFallback(getApplication()) > 0) {
                    quickCountries = runCatching {
                        Vpn5gSync.loadGroupedServers(forceFreeTier = tamperDetected)
                    }.getOrElse { emptyList() }
                }
            }
            _uiState.update {
                it.copy(
                    countries = quickCountries,
                    startupError = quickCountries.isEmpty(),
                    offline = quickResult?.offline ?: true,
                )
            }
            // v1.1.32: same gate as the cached path — the error state
            // shows at once on the same screen; success waits for
            // the minimum-display window.
            if (quickCountries.isNotEmpty()) markStartupWorkDone()
            refreshSelection()
            enrichCountries()
            // v1.1.25: no startup auto-connect (user tap only).
            // The full refresh still runs in the background so the rest
            // of the pool (all 8 sources) arrives without another tap.
            refreshInternal(onProgress = null, finishStartup = false)
        }
    }

    /** Retries the startup sync from the startup screen's retry button. */
    fun retryStartupSync() {
        // v1.1.32: a retry gets its own minimum-display window.
        startupGateJob?.cancel()
        startupGateJob = null
        startupTickerJob?.cancel()
        startupTickerJob = null
        startupStartedAtMs = System.currentTimeMillis()
        startupRealProgress = 0f
        startupWorkDone = false
        _uiState.update { it.copy(startupError = false, startupProgress = 0f) }
        runStartupSync()
    }

    /**
     * Re-fetches ONLY app_config.json (v1.1.14, bot→app sync): called
     * when the Premium screen opens, so a bot-side change to plans,
     * prices, announcements or codes reaches the app WITHOUT an app
     * update and without waiting for the 5-minute server refresh. The
     * full refresh (Vpn5gSync.refresh) already re-fetches the config on
     * app start, every 5 minutes, and on manual refresh — this is the
     * extra fetch that makes the Premium screen always current.
     */
    fun refreshConfig() {
        viewModelScope.launch(Dispatchers.IO) {
            // v1.1.26 (contract v1): commands run ONLY from a
            // successfully fetched config — on fetch failure the app
            // continues with the cached config and executes nothing.
            val (fresh, fetched) = runCatching {
                Vpn5gRemoteConfig.fetchWithStatus()
            }.getOrNull() ?: return@launch
            applyRemoteConfig(fresh, executeCommands = fetched)
        }
    }

    /**
     * Applies one remote config to the UI state (v1.1.26): plans,
     * ads, codes, announcement, notice banner, trial settings and
     * the min_version forced-update gate — then, when
     * [executeCommands] is true (a real network fetch, or the
     * cached config at startup where execute-once makes it safe),
     * runs the bot's remote commands. Never throws.
     */
    private fun applyRemoteConfig(config: AppConfigRemote, executeCommands: Boolean) {
        val belowMin = Vpn5gRemoteCommands.isBelowMinVersion(
            BuildConfig.VERSION_NAME, config.min_version,
        )
        _uiState.update {
            it.copy(
                announcement = visibleAnnouncement(config),
                ads = config.ads,
                // v1.1.36: a null list keeps the current links — the
                // published value replaces, never merges (same rule
                // as the notice below); an absent field must not
                // wipe the fallback.
                profileLinks = config.profile_links ?: it.profileLinks,
                // v1.1.38: same rule for remote menu items.
                menuItems = config.menu_items ?: it.menuItems,
                promoCodes = config.codes,
                plans = config.plans,
                paymentGateway = config.payment_gateway,
                trialEnabled = config.trial_enabled ?: it.trialEnabled,
                trialHours = Vpn5gRemoteCommands.clampTrialHours(
                    config.trial_hours ?: it.trialHours
                ),
                // Contract v1: a null/blank notice HIDES the banner —
                // the published value replaces, never merges.
                notice = config.notice?.takeIf { text -> text.isNotBlank() },
                subscriptionStatus = config.subscription_status ?: it.subscriptionStatus,
                forcedUpdateRequired = it.forcedUpdateRequired || belowMin,
                forcedUpdateVersion = if (belowMin) {
                    config.min_version ?: it.forcedUpdateVersion
                } else {
                    it.forcedUpdateVersion
                },
            )
        }
        if (belowMin) forceUpdateCheck()
        if (executeCommands) executeRemoteCommands(config)
    }

    /**
     * Runs the bot's remote commands from [config] (v1.1.26,
     * contract v1): planned by [Vpn5gRemoteCommands.plan]
     * (execute-once, expiry, order, unknown-type and other-user
     * rules), executed here where the UI state lives. Each command
     * is marked executed in MMKV so it never runs twice — before
     * the action for state-changing ones (reload/logout/force
     * update, which could otherwise loop), after it for the rest.
     * Never throws.
     */
    private fun executeRemoteCommands(config: AppConfigRemote) {
        val planned = runCatching {
            Vpn5gRemoteCommands.plan(
                commands = config.commands,
                executedIds = Vpn5gRemoteCommands.loadExecutedIds(),
                nowMs = System.currentTimeMillis(),
                currentEmail = Vpn5gAuthService.currentSession()?.email,
            )
        }.getOrDefault(emptyList())
        if (planned.isEmpty()) return
        viewModelScope.launch(Dispatchers.IO) {
            for (item in planned) {
                val id = item.command.id?.trim().orEmpty()
                if (id.isEmpty()) continue
                val markFirst = item.action is Vpn5gRemoteCommands.Action.ReloadConfig ||
                    item.action is Vpn5gRemoteCommands.Action.Logout ||
                    item.action is Vpn5gRemoteCommands.Action.ForceUpdate
                if (markFirst) {
                    runCatching { Vpn5gRemoteCommands.markExecuted(id) }
                }
                runCatching { executeRemoteAction(item.action, config) }
                    .onFailure {
                        LogUtil.e(
                            AppConfig.TAG,
                            "Vpn5gHomeViewModel: remote command $id failed",
                            it,
                        )
                    }
                if (!markFirst) {
                    runCatching { Vpn5gRemoteCommands.markExecuted(id) }
                }
            }
        }
    }

    /** Executes one planned remote action. Never throws to the caller. */
    private fun executeRemoteAction(
        action: Vpn5gRemoteCommands.Action,
        config: AppConfigRemote,
    ) {
        when (action) {
            Vpn5gRemoteCommands.Action.RefreshSubscription ->
                refreshSubscriptionAndLocks(force = true)
            is Vpn5gRemoteCommands.Action.ShowMessage ->
                _uiState.update {
                    it.copy(
                        remoteMessage = Vpn5gRemoteMessageUi(
                            title = action.title,
                            text = action.text,
                        )
                    )
                }
            Vpn5gRemoteCommands.Action.ClearCache -> {
                // Local caches only — login, subscription, redeemed
                // grants, trial and executed-command ids are NOT
                // cache and are never touched here.
                listOf(
                    Vpn5gConstants.KEY_REAL_PING_KEYS_CSV,
                    Vpn5gConstants.KEY_HEALTH_SCORES_JSON,
                    Vpn5gConstants.KEY_FAILED_GUIDS_JSON,
                    Vpn5gConstants.KEY_OPERATOR_HISTORY_JSON,
                    Vpn5gConstants.KEY_AD_IMPRESSIONS_JSON,
                    Vpn5gConstants.KEY_ANNOUNCEMENT_DISMISSED,
                ).forEach { key -> MmkvManager.encodeSettings(key, "") }
                refresh()
            }
            is Vpn5gRemoteCommands.Action.ForceUpdate -> {
                _uiState.update {
                    it.copy(
                        forcedUpdateRequired = true,
                        forcedUpdateVersion = action.version
                            ?: config.min_version
                            ?: it.forcedUpdateVersion,
                    )
                }
                forceUpdateCheck()
            }
            Vpn5gRemoteCommands.Action.ReloadConfig -> refreshConfig()
            is Vpn5gRemoteCommands.Action.SetConfig -> applySetConfig(action)
            Vpn5gRemoteCommands.Action.Logout -> signOut()
        }
    }

    /**
     * Applies one `set_config` command (v1.1.26): only the known
     * keys act (the planner already filtered); notice/trial/
     * min_version apply to the UI at once, the rest are stored raw
     * for their owners. Unknown values never crash anything.
     */
    private fun applySetConfig(action: Vpn5gRemoteCommands.Action.SetConfig) {
        val value = action.value
        when (action.key) {
            "notice" -> _uiState.update {
                it.copy(
                    notice = value?.takeIf { v ->
                        v.isJsonPrimitive && v.asJsonPrimitive.isString
                    }?.asString?.takeIf { text -> text.isNotBlank() }
                )
            }
            "trial_enabled" -> _uiState.update {
                it.copy(
                    trialEnabled = value?.takeIf { v ->
                        v.isJsonPrimitive && v.asJsonPrimitive.isBoolean
                    }?.asBoolean ?: it.trialEnabled
                )
            }
            "trial_hours" -> _uiState.update {
                it.copy(
                    trialHours = Vpn5gRemoteCommands.clampTrialHours(
                        value?.takeIf { v ->
                            v.isJsonPrimitive && v.asJsonPrimitive.isNumber
                        }?.asInt ?: it.trialHours
                    )
                )
            }
            "min_version" -> {
                val minVersion = value?.takeIf { v ->
                    v.isJsonPrimitive && v.asJsonPrimitive.isString
                }?.asString
                if (Vpn5gRemoteCommands.isBelowMinVersion(
                        BuildConfig.VERSION_NAME, minVersion,
                    )
                ) {
                    _uiState.update {
                        it.copy(
                            forcedUpdateRequired = true,
                            forcedUpdateVersion = minVersion,
                        )
                    }
                    forceUpdateCheck()
                }
            }
            else -> {
                // config_sources / subscription_status /
                // payment_gateway: stored raw for their owners;
                // the next published config remains the authority.
                MmkvManager.encodeSettings(
                    "vpn5g_setconfig_${action.key}",
                    value?.toString().orEmpty(),
                )
                LogUtil.i(
                    AppConfig.TAG,
                    "Vpn5gHomeViewModel: set_config stored ${action.key}",
                )
            }
        }
    }

    /** Dismisses the remote show_message dialog (v1.1.26). */
    fun dismissRemoteMessage() {
        _uiState.update { it.copy(remoteMessage = null) }
    }

    /**
     * Forced-update release lookup (v1.1.26): like [checkForUpdate]
     * but ignoring the daily interval — the admin demanded this
     * update now. Fills [pendingUpdateAsset] so the forced dialog's
     * button can download + install through the existing flow.
     * Silent on failure (the dialog stays; the user can retry).
     */
    private fun forceUpdateCheck() {
        viewModelScope.launch(Dispatchers.IO) {
            val release = Vpn5gAppUpdate.fetchLatest() ?: return@launch
            val asset = Vpn5gAppUpdate.pickPlaystoreApkAsset(release) ?: return@launch
            pendingUpdateAsset = asset
            _uiState.update {
                it.copy(
                    updateAvailable = true,
                    updateVersion = Vpn5gAppUpdate.displayVersion(release.tagName)
                        .ifEmpty { it.forcedUpdateVersion },
                )
            }
        }
    }

    fun refresh() {
        // v1.1.26 (Aref): manual refresh lands servers + app config
        // inside 5 s — fast path; verification continues behind.
        refreshInternal(onProgress = null, finishStartup = false, fast = true)
    }

    private fun refreshInternal(
        onProgress: ((Vpn5gStartupProgress.Stage, Float) -> Unit)?,
        finishStartup: Boolean,
        fast: Boolean = false,
    ) {
        if (_uiState.value.isRefreshing) return
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.update { it.copy(isRefreshing = true) }
            try {
                // v1.1.7: the real-ping probe is skipped while the VPN is
                // running (no throwaway core next to the live one); the
                // real-ping evidence is keyed by server identity, so proven
                // servers keep their real ping across the refresh.
                val result = Vpn5gSync.refresh(
                    getApplication<Application>(),
                    skipRealProbe = _uiState.value.isRunning,
                    onProgress = onProgress,
                    fast = fast,
                )
                val cached = Vpn5gRemoteConfig.cached()
                // v1.1.11: refresh the per-user subscription BEFORE
                // building the list — the subscriber flag decides
                // whether the pool is the top 20 or all servers. A
                // failed fetch keeps the cached subscription.
                // v1.1.14: the GIFT tier (top 50, no timer) is decided
                // here too, from the same effective subscription.
                val subscription = Vpn5gSubscriptionStatus.refresh(
                    Vpn5gAuthService.currentSession()
                )
                // v1.1.44: surface a device-binding sign-out, if the
                // refresh just signed the session out.
                applyDeviceBoundElsewhere()
                val nowSeconds = System.currentTimeMillis() / 1000
                val subscriber = Vpn5gSubscriptionStatus.isSubscriber(subscription, nowSeconds)
                val gift = Vpn5gSubscriptionStatus.isGiftTier(subscription, nowSeconds)
                val countries = Vpn5gSync.loadGroupedServers(forceFreeTier = tamperDetected)
                _uiState.update {
                    it.copy(
                        isRefreshing = false,
                        isLoading = false,
                        offline = result.offline,
                        notice = result.notice ?: cached.notice,
                        announcement = visibleAnnouncement(cached),
                        ads = cached.ads,
                        profileLinks = cached.profile_links.orEmpty(),
                        menuItems = cached.menu_items.orEmpty(),
                        // v1.1.42 (item 2): never wipe enrichment on
                        // reload — a fresh row with a blank code keeps
                        // the old row's code/flag/name.
                        countries = Vpn5gCountryGroups.mergeEnrichment(
                            it.countries, countries
                        ),
                        userSubscription = subscription,
                        // v1.1.15 (anti-tamper, H3): a tampered build never
                        // publishes a premium tier from the cache.
                        isSubscriber = if (tamperDetected) false else subscriber,
                        isGift = if (tamperDetected) false else gift,
                        giftRemainingHours = if (tamperDetected) {
                            0L
                        } else {
                            Vpn5gSubscriptionStatus.giftRemainingHours(
                                subscription, nowSeconds
                            )
                        },
                        tamperDetected = tamperDetected,
                        subscriptionStatus = cached.subscription_status,
                        promoCodes = cached.codes,
                        plans = cached.plans,
                        paymentGateway = cached.payment_gateway,
                        trialEnabled = cached.trial_enabled ?: false,
                        trialHours = Vpn5gRemoteCommands.clampTrialHours(cached.trial_hours),
                        signedInEmail = Vpn5gAuthService.currentSession()?.email,
                        deviceId = Vpn5gAuthService.deviceId(),
                        startupError = if (finishStartup) {
                            countries.isEmpty()
                        } else {
                            it.startupError && countries.isEmpty()
                        },
                    )
                }
                // v1.1.16: the quick first-screen path may have left
                // startupDone=false (empty quick result) — a LATER
                // refresh that finally populates the list must open
                // the home too, not leave the user stuck on the retry
                // screen. v1.1.32: routed through the minimum-display
                // gate; after startup already succeeded this is a
                // no-op.
                if (countries.isNotEmpty()) markStartupWorkDone()
                refreshSelection()
                enrichCountries()
                // v1.1.26: the config this refresh fetched (or kept)
                // also drives the min_version gate and the bot's
                // remote commands. Commands run only when the fetch
                // actually landed (not offline) — contract v1.
                applyRemoteConfig(cached, executeCommands = !result.offline)
                // v1.1.26 (fast refresh): the real-ping verification
                // the fast path skipped continues HERE, in the
                // background — the refreshed list is already on
                // screen inside the 5 s budget, and proven servers
                // join it as the probe verifies them.
                if (fast && !_uiState.value.isRunning) {
                    viewModelScope.launch(Dispatchers.IO) {
                        val verified = runCatching {
                            Vpn5gSync.warmProbeStoredProfiles(getApplication())
                        }.getOrDefault(0)
                        if (verified > 0 && !_uiState.value.isRunning) {
                            val probed = runCatching {
                                Vpn5gSync.loadGroupedServers(
                                    forceFreeTier = tamperDetected
                                )
                            }.getOrElse { emptyList() }
                            if (probed.isNotEmpty()) {
                                _uiState.update {
                                    it.copy(
                                        countries = Vpn5gCountryGroups.mergeEnrichment(
                                            it.countries, probed
                                        )
                                    )
                                }
                                refreshSelection()
                                // v1.1.42 (item 2): the reload above
                                // replaced the list — re-enrich it so
                                // GeoIP-only codes come back too.
                                enrichCountries()
                            }
                        }
                    }
                }
                // v1.1.40 (publish-first): the full refresh published
                // in seconds; the TCP sweep verifies the stored list
                // behind it — dead servers are removed and fresh delays
                // written without ever re-blocking the list. Reload the
                // list when the sweep changed anything. The selected
                // server is protected while the VPN runs (the tunnel
                // state is the authority); when idle a dead selected
                // server is dropped like any other.
                if (!fast && !result.offline) {
                    viewModelScope.launch(Dispatchers.IO) {
                        val protected = if (_uiState.value.isRunning) {
                            MmkvManager.getSelectServer()
                        } else {
                            null
                        }
                        val sweep = runCatching {
                            Vpn5gSync.sweepStoredServers(protected)
                        }.getOrNull()
                        if (sweep != null &&
                            (sweep.deadRemoved > 0 || sweep.delaysUpdated > 0) &&
                            isActive
                        ) {
                            val reloaded = runCatching {
                                Vpn5gSync.loadGroupedServers(
                                    forceFreeTier = tamperDetected
                                )
                            }.getOrElse { emptyList() }
                            if (reloaded.isNotEmpty()) {
                                _uiState.update {
                                    it.copy(
                                        countries = Vpn5gCountryGroups.mergeEnrichment(
                                            it.countries, reloaded
                                        )
                                    )
                                }
                                refreshSelection()
                                // v1.1.42 (item 2): the reload above
                                // replaced the list — re-enrich it so
                                // GeoIP-only codes come back too.
                                enrichCountries()
                            }
                        }
                    }
                }
                // v1.1.25: no startup auto-connect (user tap only).
            } catch (e: Exception) {
                LogUtil.e(AppConfig.TAG, "Vpn5gHomeViewModel: refresh failed", e)
                _uiState.update {
                    it.copy(
                        isRefreshing = false,
                        isLoading = false,
                        offline = true,
                        startupError = if (finishStartup) true else it.startupError,
                    )
                }
            }
        }
    }

    /**
     * Re-checks the signed-in user's subscription in the background
     * (v1.1.11), e.g. on connect: the chain never waits for it. When
     * the subscriber flag flips, the server list is rebuilt so the
     * pool (top 20 vs all) matches the new status immediately. Never
     * throws.
     */
    /**
     * Volume cap reached mid-session (v1.1.18, Model B): the
     * subscription ends — the tier flips to FREE, the pool/locks
     * reload as free, and the 30-minute free timer starts from now
     * (a free user gets 30 minutes per session; the session itself
     * is NOT cut mid-stream). The subscription panel shows the
     * volume-finished reason via
     * [Vpn5gSubscriptionStatus.isVolumeExhausted]. Idempotent: the
     * ticker only calls it while the state still says
     * subscriber/gift, and the re-check below drops a stale call.
     * Never throws.
     */
    private fun onVolumeExhausted() {
        viewModelScope.launch(Dispatchers.IO) {
            val effective = _uiState.value.userSubscription
            val volume = Vpn5gVolumeStore.consumedState()
            if (!Vpn5gSubscriptionStatus.isVolumeExhausted(effective, volume)) {
                return@launch
            }
            // The free timer starts at the exhaustion moment, so the
            // countdown the home shows afterwards is real.
            Vpn5gTimer.scheduleDisconnect(getApplication())
            val countries = runCatching {
                Vpn5gSync.loadGroupedServers(forceFreeTier = tamperDetected)
            }.getOrElse { _uiState.value.countries }
            _uiState.update {
                it.copy(
                    isSubscriber = false,
                    isGift = false,
                    giftRemainingHours = 0L,
                    volumeConsumedBytes = Vpn5gVolumeStore.consumedBytes(),
                    // v1.1.42 (item 2): never wipe enrichment on reload.
                    countries = Vpn5gCountryGroups.mergeEnrichment(
                        it.countries, countries
                    ),
                    remainingMillis = Vpn5gTimer.remainingMillis(),
                )
            }
            refreshSelection()
        }
    }

    private fun refreshSubscriptionInBackground() {
        viewModelScope.launch(Dispatchers.IO) {
            val wasSubscriber = _uiState.value.isSubscriber
            val wasGift = _uiState.value.isGift
            val subscription = Vpn5gSubscriptionStatus.refresh(
                Vpn5gAuthService.currentSession()
            )
            // v1.1.44: surface a device-binding sign-out, if the
            // refresh just signed the session out.
            applyDeviceBoundElsewhere()
            val nowSeconds = System.currentTimeMillis() / 1000
            // v1.1.18 (Model B): the tier follows the volume state —
            // a capped grant that is used up is FREE here, and the
            // counter belongs to the effective grant from now on.
            Vpn5gVolumeStore.ensureGrant(subscription)
            val volume = Vpn5gVolumeStore.consumedState()
            val subscriber = Vpn5gSubscriptionStatus.isSubscriber(
                subscription, nowSeconds, volume
            )
            val gift = Vpn5gSubscriptionStatus.isGiftTier(
                subscription, nowSeconds, volume
            )
            _uiState.update {
                it.copy(
                    deviceId = Vpn5gAuthService.deviceId(),
                    userSubscription = subscription,
                    // v1.1.15 (anti-tamper, H3): a tampered build never
                    // publishes a premium tier from the cache.
                    isSubscriber = if (tamperDetected) false else subscriber,
                    isGift = if (tamperDetected) false else gift,
                    giftRemainingHours = if (tamperDetected) {
                        0L
                    } else {
                        Vpn5gSubscriptionStatus.giftRemainingHours(
                            subscription, nowSeconds, volume
                        )
                    },
                    volumeConsumedBytes = Vpn5gVolumeStore.consumedBytes(),
                    tamperDetected = tamperDetected,
                )
            }
            if (subscriber != wasSubscriber || gift != wasGift) {
                val countries = runCatching { Vpn5gSync.loadGroupedServers(forceFreeTier = tamperDetected) }
                    .getOrElse { emptyList() }
                _uiState.update {
                    it.copy(
                        countries = Vpn5gCountryGroups.mergeEnrichment(
                            it.countries, countries
                        )
                    )
                }
                refreshSelection()
            }
        }
    }

    /** Fills in flags/country names for servers whose remark had none. */
    private suspend fun enrichCountries() {
        val app = getApplication<Application>()
        val enriched = Vpn5gSync.enrichCountries(app, _uiState.value.countries)
        val byGuid = enriched.flatMap { it.servers }.associateBy { it.guid }
        _uiState.update { state ->
            state.copy(
                countries = state.countries.map { section ->
                    section.copy(
                        servers = section.servers.map { server ->
                            val fresh = byGuid[server.guid]
                            if (fresh != null && fresh.countryCode.isNotEmpty()) {
                                server.copy(
                                    flag = fresh.flag,
                                    countryNameFa = fresh.countryNameFa,
                                    countryCode = fresh.countryCode,
                                )
                            } else {
                                server
                            }
                        }
                    )
                }
            )
        }
    }

    /**
     * Best free server (lowest measured ping). A config with no ping
     * result is never returned — it must never be tried first. Servers
     * that failed tunnel verification within the last 6 hours are
     * excluded. Null when no free server has a ping yet.
     */
    fun bestFreeServer(): Vpn5gServerUi? {
        val failed = Vpn5gFailedServers.prune(
            Vpn5gFailedServers.load(), System.currentTimeMillis()
        )
        return Vpn5gAutoConnect.pickBestServer(
            _uiState.value.countries, triedGuids + failed.keys,
            Vpn5gHealthScore.currentScores(),
            // v1.1.34: Instagram Safe Mode pin (null = mode off).
            pinnedCountry = igPinnedCountry(),
        )
    }

    /**
     * The display name of a server GUID ("نامشخص" when the GUID is gone
     * from the list), for precise manual-failure messages.
     */
    private fun manualServerName(guid: String? = _uiState.value.manualGuid): String {
        val app = getApplication<Application>()
        if (guid.isNullOrBlank()) return app.getString(R.string.vpn5g_country_unknown)
        val server = _uiState.value.countries.flatMap { it.servers }
            .firstOrNull { it.guid == guid } ?: return app.getString(R.string.vpn5g_country_unknown)
        return displayCountryName(server, app.getString(R.string.vpn5g_country_unknown))
    }

    /**
     * Pick a free server by hand (v1.1.5 §3): the choice is validated
     * exactly like the auto pick (free, pinged, not recently failed) and
     * structurally (the stored profile must still parse), then persisted
     * for the next connect and made the engine's selected server. A bad
     * pick is refused with the precise reason and leaves the previous
     * mode untouched. Returns false when the pick was refused.
     */
    fun selectManualServer(guid: String): Boolean {
        val app = getApplication<Application>()
        val failed = Vpn5gFailedServers.prune(
            Vpn5gFailedServers.load(), System.currentTimeMillis()
        )
        val resolution = Vpn5gManualServer.resolve(
            _uiState.value.countries, guid, failed, System.currentTimeMillis()
        )
        val profile = resolution.server?.let { MmkvManager.decodeServerConfig(guid) }
        val structurallyValid = profile != null &&
            Vpn5gServerValidator.validate(profile).isValid
        if (resolution.server == null || !structurallyValid) {
            val reasonRes = when {
                resolution.server != null -> R.string.vpn5g_manual_invalid
                resolution.problem == Vpn5gManualServer.Problem.NOT_FREE ->
                    R.string.vpn5g_manual_not_free
                resolution.problem == Vpn5gManualServer.Problem.NO_PING ->
                    R.string.vpn5g_manual_no_ping
                resolution.problem == Vpn5gManualServer.Problem.FAILED_RECENTLY ->
                    R.string.vpn5g_manual_failed_recently
                else -> R.string.vpn5g_manual_not_found
            }
            val reason = app.getString(reasonRes)
            _uiState.update {
                it.copy(manualServerFailed = Vpn5gManualFailure(manualServerName(guid), reason))
            }
            return false
        }
        MmkvManager.encodeSettings(Vpn5gConstants.KEY_MANUAL_SERVER_GUID, guid)
        MmkvManager.setSelectServer(guid)
        setManualServerState(guid)
        return true
    }

    /**
     * Record a manual pick without validating it: the caller already
     * chose the server explicitly (a tap while connected) and the
     * tunnel verification after the switch is the judge.
     */
    fun setManualServer(guid: String) {
        MmkvManager.encodeSettings(Vpn5gConstants.KEY_MANUAL_SERVER_GUID, guid)
        MmkvManager.setSelectServer(guid)
        setManualServerState(guid)
    }

    private fun setManualServerState(guid: String) {
        _uiState.update {
            it.copy(
                connectMode = Vpn5gConnectMode.MANUAL,
                manualGuid = guid,
                manualServerFailed = null,
            )
        }
    }

    /** Return to automatic server selection (v1.1.5 §3). */
    fun selectAutoMode() {
        MmkvManager.encodeSettings(Vpn5gConstants.KEY_MANUAL_SERVER_GUID, "")
        _uiState.update {
            it.copy(
                connectMode = Vpn5gConnectMode.AUTO,
                manualGuid = null,
                manualServerFailed = null,
            )
        }
    }

    fun clearManualFailure() {
        _uiState.update { it.copy(manualServerFailed = null) }
    }

    /**
     * One-button connect (v1.1.4 §1, v1.1.5 §2–§3): real internet check →
     * resolve the server (the user's manual pick in MANUAL mode, validated
     * exactly like the auto pick; the fastest free server in AUTO mode) →
     * apply the transport MTU profile → hand the GUID to the Activity,
     * which starts the service. A bad manual pick fails fast with the
     * precise reason and stays Disconnected (FAILED) instead of silently
     * switching to another server — the user returns to auto explicitly.
     * Every failure lands in RETRYING (transient) or FAILED (gave up) with
     * a short Persian message, never a technical error. Only one chain
     * runs at a time; a new tap cancels the previous one.
     */
    fun beginConnect(userInitiated: Boolean = false) {
        // v1.1.41 (item 7): record the session as persistent NOW,
        // synchronously, before the chain starts — a manual
        // disconnect later clears it; every resurrection path reads
        // it at fire time. (The service also sets it on start; this
        // covers the window between the tap and the service start.)
        Vpn5gConnectionPersistence.setPersistentConnection(true)
        // v1.1.41 (item 8): optimistic toggle — the button shows the
        // requested state at once, before the chain's subscription
        // check (bounded 3 s) runs. The chain's own START transition
        // is idempotent from here.
        _uiState.update {
            it.copy(
                connectState = Vpn5gAutoConnect.transition(
                    it.connectState, Vpn5gConnectEvent.START
                ),
            )
        }
        // v1.1.15 (forced-ad rule): count user-initiated connects only.
        if (userInitiated) {
            completedSessions += 1
            // v1.1.30 (usage stats): a fresh user connect starts a
            // new session. v1.1.33: reset the daemon's session byte
            // counter (real tunnel bytes, every tier). Failover/
            // auto reconnects (userInitiated = false) keep counting.
            Vpn5gVolumeStore.resetSessionBytes()
            // v1.1.33 (Aref: video «فقط بار اول که کاربر خودش استارت
            // میزند»): arm the connecting video only when the user
            // starts from a non-connected state — never for an
            // automatic switch later in the session.
            val armVideo = _uiState.value.connectState != Vpn5gConnectState.CONNECTED
            _uiState.update {
                it.copy(sessionConsumedBytes = 0L, connectVideoArmed = armVideo)
            }
        }
        connectChainJob?.cancel()
        connectChainJob = viewModelScope.launch {
            // v1.1.16 (crash fix): this coroutine runs on the Main
            // dispatcher with NO parent handler — any throw here used
            // to kill the app with the "this app has a bug" dialog
            // (the 1.1.15 connect crash, 2/2 taps). The whole chain
            // is guarded now: a failure lands in FAILED with a
            // Persian message, never a crash.
            try {
            userStopRequested = false
            // v1.1.15 (anti-tamper, H1): a premium tier is never trusted
            // from the local cache alone — when the cached tier is not
            // FREE, re-check the server state before connecting, bounded
            // to 3 s. A failed or timed-out check keeps the cached tier
            // (offline cannot verify); the local cache is only a display
            // hint, never the authority. A free tier keeps the old
            // background refresh — the chain never waits for it.
            if (_uiState.value.isSubscriber || _uiState.value.isGift) {
                val fresh = withTimeoutOrNull(3_000L) {
                    withContext(Dispatchers.IO) {
                        Vpn5gSubscriptionStatus.refresh(
                            Vpn5gAuthService.currentSession()
                        )
                    }
                }
                // v1.1.44: surface a device-binding sign-out, if the
                // pre-connect re-check just signed the session out.
                applyDeviceBoundElsewhere()
                if (fresh != null) {
                    val nowSeconds = System.currentTimeMillis() / 1000
                    // v1.1.18 (Model B): volume-aware, like every other
                    // tier publish — a used-up grant never connects as
                    // a subscriber.
                    Vpn5gVolumeStore.ensureGrant(fresh)
                    val volume = Vpn5gVolumeStore.consumedState()
                    _uiState.update {
                        it.copy(
                            userSubscription = fresh,
                            isSubscriber = Vpn5gSubscriptionStatus.isSubscriber(
                                fresh, nowSeconds, volume
                            ),
                            isGift = Vpn5gSubscriptionStatus.isGiftTier(fresh, nowSeconds, volume),
                            giftRemainingHours = Vpn5gSubscriptionStatus
                                .giftRemainingHours(fresh, nowSeconds, volume),
                            volumeConsumedBytes = Vpn5gVolumeStore.consumedBytes(),
                        )
                    }
                }
            } else {
                refreshSubscriptionInBackground()
            }
            _uiState.update {
                it.copy(
                    connectState = Vpn5gAutoConnect.transition(
                        it.connectState, Vpn5gConnectEvent.START
                    ),
                    errorMessage = null,
                    lastError = null,
                    manualServerFailed = null,
                )
            }
            val app = getApplication<Application>()
            // Fast-reject UDP 443 (QUIC) before the tunnel is built (v1.1.27).
            Vpn5gNetworkProfile.ensureQuicFastReject()
            if (!Vpn5gAutoConnect.hasInternet(app)) {
                // v1.1.23: the chain ends here — land in FAILED, not
                // RETRYING. RETRYING renders as the blue CONNECTING
                // switch forever (nothing retries after this return),
                // which read as a stuck switch on device.
                _uiState.update {
                    it.copy(
                        connectState = Vpn5gAutoConnect.transition(
                            Vpn5gAutoConnect.transition(
                                it.connectState, Vpn5gConnectEvent.INTERNET_FAILED
                            ),
                            Vpn5gConnectEvent.GIVE_UP,
                        ),
                        errorMessage = app.getString(R.string.vpn5g_no_internet),
                    )
                }
                return@launch
            }
            _uiState.update {
                it.copy(
                    connectState = Vpn5gAutoConnect.transition(
                        it.connectState, Vpn5gConnectEvent.INTERNET_OK
                    ),
                )
            }
            resetTunnelAttempts()
            // On a first launch the live refresh may still be syncing, so
            // wait briefly for a pickable server instead of failing the
            // tap; the 15-second bound keeps a truly empty list from
            // hanging the button. A manual pick that is gone, locked,
            // unpinged or recently failed fails fast — waiting cannot fix
            // any of those — while a pick that is merely not synced yet
            // waits for the list like the auto pick does.
            val deadline = System.currentTimeMillis() + 15_000L
            var guid: String? = null
            var manualProblem: Vpn5gManualServer.Problem? = null
            while (System.currentTimeMillis() < deadline) {
                val failed = Vpn5gFailedServers.prune(
                    Vpn5gFailedServers.load(), System.currentTimeMillis()
                )
                if (_uiState.value.connectMode == Vpn5gConnectMode.MANUAL) {
                    val resolution = Vpn5gManualServer.resolve(
                        _uiState.value.countries,
                        _uiState.value.manualGuid,
                        failed,
                        System.currentTimeMillis(),
                    )
                    manualProblem = resolution.problem
                    guid = resolution.server?.guid
                    if (guid != null) break
                    // Only a missing server can appear while syncing.
                    if (manualProblem != Vpn5gManualServer.Problem.NOT_FOUND) break
                } else {
                    guid = Vpn5gAutoConnect.pickBestServer(
                        _uiState.value.countries, triedGuids + failed.keys,
                        Vpn5gHealthScore.currentScores(),
                        // v1.1.34: Instagram Safe Mode pin — the
                        // initial pick also stays in the locked
                        // country (null = mode off).
                        pinnedCountry = igPinnedCountry(),
                    )?.guid
                    if (guid != null) {
                        // v1.1.7 connect-time gate: an auto pick is
                        // re-validated before the core ever sees it, so an
                        // unencrypted config (e.g. from a list synced
                        // before the encrypted-only filter) can never
                        // trigger the red dialog — it is skipped and the
                        // next server is tried instead.
                        val profile = MmkvManager.decodeServerConfig(guid)
                        if (profile == null ||
                            !Vpn5gServerValidator.validate(profile).isValid
                        ) {
                            triedGuids += guid
                            Vpn5gFailedServers.save(
                                Vpn5gFailedServers.mark(
                                    failed, guid, System.currentTimeMillis()
                                )
                            )
                            LogUtil.i(
                                AppConfig.TAG,
                                "Vpn5gHomeViewModel: auto pick failed " +
                                    "validation, skipping",
                            )
                            guid = null
                        } else {
                            break
                        }
                    }
                }
                delay(500L)
            }
            if (guid == null) {
                if (_uiState.value.connectMode == Vpn5gConnectMode.MANUAL) {
                    val reasonRes = when (manualProblem) {
                        Vpn5gManualServer.Problem.NOT_FREE -> R.string.vpn5g_manual_not_free
                        Vpn5gManualServer.Problem.NO_PING -> R.string.vpn5g_manual_no_ping
                        Vpn5gManualServer.Problem.FAILED_RECENTLY -> R.string.vpn5g_manual_failed_recently
                        else -> R.string.vpn5g_manual_not_found
                    }
                    val reason = app.getString(reasonRes)
                    val serverName = manualServerName()
                    _uiState.update {
                        it.copy(
                            connectState = Vpn5gAutoConnect.transition(
                                it.connectState, Vpn5gConnectEvent.GIVE_UP
                            ),
                            lastError = reason,
                            manualServerFailed = Vpn5gManualFailure(serverName, reason),
                        )
                    }
                } else {
                    // v1.1.23: same stuck-switch fix as the internet
                    // path — SERVER_MISSING lands in RETRYING (blue
                    // CONNECTING visual) but nothing retries after
                    // this return, so give up to FAILED. With the
                    // tier-pool + provisional picker this only fires
                    // when the synced list truly has no pinged server.
                    _uiState.update {
                        it.copy(
                            connectState = Vpn5gAutoConnect.transition(
                                Vpn5gAutoConnect.transition(
                                    it.connectState, Vpn5gConnectEvent.SERVER_MISSING
                                ),
                                Vpn5gConnectEvent.GIVE_UP,
                            ),
                            errorMessage = app.getString(R.string.vpn5g_no_server_selected),
                        )
                    }
                }
                return@launch
            }
            // A manual pick is re-validated structurally before it is
            // tried, exactly like the auto pipeline validates every config
            // at sync time — a corrupt stored profile never reaches the
            // tunnel, and the user gets the precise reason instead. The
            // auto pick is re-validated the same way inside the pick loop
            // above (a stale list synced before the 1.1.7 encrypted-only
            // filter must not reach the core either).
            if (_uiState.value.connectMode == Vpn5gConnectMode.MANUAL) {
                val profile = MmkvManager.decodeServerConfig(guid)
                if (profile == null ||
                    !Vpn5gServerValidator.validate(profile).isValid
                ) {
                    val reason = app.getString(R.string.vpn5g_manual_invalid)
                    _uiState.update {
                        it.copy(
                            connectState = Vpn5gAutoConnect.transition(
                                it.connectState, Vpn5gConnectEvent.GIVE_UP
                            ),
                            lastError = reason,
                            manualServerFailed = Vpn5gManualFailure(manualServerName(), reason),
                        )
                    }
                    return@launch
                }
            }
            _uiState.update {
                it.copy(
                    connectState = Vpn5gAutoConnect.transition(
                        it.connectState, Vpn5gConnectEvent.SERVER_FOUND
                    ),
                )
            }
            Vpn5gNetworkProfile.applyMtu(app)
            // Fresh baseline IP while still disconnected: the init-time
            // baseline can be stale after a network change.
            withContext(Dispatchers.IO) {
                baselineIp = Vpn5gTunnelCheck.publicIpDirect()
            }
            // v1.1.42 (item 5): disconnect completion is a precondition
            // for the next connect — a start landing while the old core
            // is still stopping is refused daemon-side and wedges the
            // chain in CONNECTING for the full 60 s. Bounded: a normal
            // stop lands in ~1 s, the disconnect timeout fires at 5 s.
            // On timeout the chain proceeds anyway (fails visibly via
            // the 60 s start deadline, never wedges silently).
            if (withTimeoutOrNull(Vpn5gAutoConnect.STOP_COMPLETION_WAIT_MS) {
                    stopCompleted.await()
                } == null
            ) {
                LogUtil.w(
                    AppConfig.TAG,
                    "Vpn5gHomeViewModel: connect started without stop completion",
                )
            }
            _connectEvent.emit(guid)
            // Safety net (service guide: a broadcast send is not proof the
            // daemon is running): if the service has not reported running
            // within 60 s, fail the chain. A late VPN-permission grant
            // still recovers — the start moves RETRYING back to
            // CREATING_TUNNEL and verification runs.
            val startDeadline = System.currentTimeMillis() + 60_000L
            while (isActive &&
                _uiState.value.connectState == Vpn5gConnectState.CONNECTING &&
                System.currentTimeMillis() < startDeadline
            ) {
                delay(500L)
            }
            if (_uiState.value.connectState == Vpn5gConnectState.CONNECTING) {
                _uiState.update {
                    it.copy(
                        connectState = Vpn5gAutoConnect.transition(
                            it.connectState, Vpn5gConnectEvent.SERVICE_FAILED
                        ),
                        errorMessage = app.getString(R.string.vpn5g_start_failed),
                    )
                }
                // v1.1.42 (item 5): a failed chain must not leave
                // failover suppressed — a restart racing the failure
                // would otherwise never fail over.
                suppressAutoFailover = false
            }
            } catch (e: Exception) {
                // Cancellation is not a failure — a new tap cancels
                // the previous chain on purpose.
                if (e is CancellationException) throw e
                LogUtil.e(AppConfig.TAG, "Vpn5gHomeViewModel: connect chain failed", e)
                _uiState.update {
                    it.copy(
                        connectState = Vpn5gAutoConnect.transition(
                            it.connectState, Vpn5gConnectEvent.GIVE_UP
                        ),
                        errorMessage = getApplication<Application>()
                            .getString(R.string.vpn5g_connect_failed),
                    )
                }
                // v1.1.42 (item 5): a failed chain must not leave
                // failover suppressed (see SERVICE_FAILED above).
                suppressAutoFailover = false
            }
        }
    }

    /** Re-read the daemon state when the Activity returns to the foreground. */
    fun refreshDaemonState() {
        daemonReplyReceived = false
        MessageHelper.sendMsg2Service(getApplication(), AppConfig.MSG_REGISTER_CLIENT, "")
        // v1.1.41 (item 3): if the daemon process is dead, no reply
        // ever comes and the UI would keep stale isRunning. After a
        // short timeout, resolve from the MMKV cross-process stamps
        // instead — a fresh core-alive stamp (core answering, every
        // mode) or a fresh watchdog heartbeat (AUTO mode) means the
        // daemon is alive and the reply was lost; both stale means
        // it is down.
        daemonResyncJob?.cancel()
        daemonResyncJob = viewModelScope.launch {
            delay(Vpn5gConstants.DAEMON_RESYNC_TIMEOUT_MS)
            if (daemonReplyReceived) return@launch
            val resolved = Vpn5gDaemonHeartbeat.resolveState(
                replyReceived = false,
                replyRunning = false,
                coreAliveFresh = Vpn5gDaemonHeartbeat.isCoreAliveFresh(),
                heartbeatFresh = Vpn5gDaemonHeartbeat.isHeartbeatFresh(),
            )
            val running = resolved == Vpn5gDaemonHeartbeat.DaemonState.RUNNING
            if (running != _uiState.value.isRunning) {
                onRunningChanged(running)
            }
        }
    }

    /**
     * Other-VPN check (v1.1.29, Aref's order): on entry and on
     * every return to the foreground, note whether another app's
     * VPN is active so Home can tell the user. Informational
     * only — connecting with VPN 5G makes Android stop the other
     * VPN by itself (one VpnService at a time); nothing here
     * blocks or delays our own connect.
     */
    fun checkOtherVpn() {
        val active = Vpn5gOtherVpn.isOtherVpnActive(
            getApplication<Application>(),
            _uiState.value.isRunning,
        )
        if (active != _uiState.value.otherVpnActive) {
            _uiState.update { it.copy(otherVpnActive = active) }
        }
    }

    /**
     * Always-on VPN status (v1.1.36, item 8c): re-read on every
     * return to the foreground, so the drawer row is current after
     * the user toggles it in system settings. The read never
     * throws — unknown stays null (never a false on/off).
     */
    fun refreshAlwaysOnVpnStatus() {
        val status = Vpn5gAlwaysOnVpn.isAlwaysOnVpn(getApplication<Application>())
        if (status != _uiState.value.alwaysOnVpn) {
            _uiState.update { it.copy(alwaysOnVpn = status) }
        }
    }

    /**
     * Connection-guard status (v1.1.40): re-read on every return to the
     * foreground, so the drawer row is current after the user toggles a
     * setting. The read never throws — an unreadable status warns
     * (see Vpn5gConnectionGuard), never a false OK.
     */
    fun refreshConnectionGuard() {
        val status = Vpn5gConnectionGuard.readStatus(getApplication<Application>())
        if (status != _uiState.value.connectionGuard) {
            _uiState.update { it.copy(connectionGuard = status) }
        }
    }

    /**
     * The server to actually connect to when the user taps [guid]: the
     * tapped server itself when it has a real through-the-proxy ping;
     * otherwise the next best free server in a different country, switched
     * to immediately (with a brief notice). A config with a TCP-only ping
     * or no ping result is never tried first. Returns [guid] unchanged
     * when no better server exists.
     */
    fun resolveConnectGuid(guid: String): String {
        val app = getApplication<Application>()
        val server = _uiState.value.countries.flatMap { it.servers }
            .firstOrNull { it.guid == guid } ?: return guid
        if (server.hasRealPing && server.pingMillis > 0) return guid
        val next = nextBestServer(
            excluding = setOf(guid),
            differentCountryThan = server.country,
        ) ?: return guid
        _uiState.update {
            it.copy(
                tunnelMessage = app.getString(R.string.vpn5g_no_ping_switch),
            )
        }
        return next.guid
    }

    fun consumeError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    /**
     * Checks the latest GitHub release (v1.1.3). Runs at most once per day:
     * the timestamp is stored only when the fetch succeeds, so a failed
     * check (e.g. no network) retries on the next launch instead of staying
     * silent for a day. Never shows anything when offline or when the
     * installed version is already the latest.
     */
    fun checkForUpdate() {
        viewModelScope.launch(Dispatchers.IO) {
            val lastCheck = MmkvManager.decodeSettingsLong(KEY_UPDATE_LAST_CHECK_MS, 0L)
            if (System.currentTimeMillis() - lastCheck < Vpn5gAppUpdate.UPDATE_CHECK_INTERVAL_MS) {
                return@launch
            }
            val release = Vpn5gAppUpdate.fetchLatest() ?: return@launch
            MmkvManager.encodeSettings(KEY_UPDATE_LAST_CHECK_MS, System.currentTimeMillis())
            val latestTag = release.tagName ?: return@launch
            if (!Vpn5gAppUpdate.isNewerVersion(latestTag, BuildConfig.VERSION_NAME)) {
                return@launch
            }
            val asset = Vpn5gAppUpdate.pickPlaystoreApkAsset(release) ?: return@launch
            pendingUpdateAsset = asset
            _uiState.update {
                it.copy(
                    updateAvailable = true,
                    updateVersion = Vpn5gAppUpdate.displayVersion(latestTag),
                )
            }
        }
    }

    /** Hides the update card until the next daily check. */
    fun dismissUpdate() {
        _uiState.update { it.copy(updateAvailable = false) }
    }

    /**
     * Downloads the pending update APK into the app cache with visible
     * progress, then asks the Activity to fire the system installer.
     * A failed download shows a toast and leaves the card for a retry.
     */
    fun startUpdateDownload() {
        // v1.1.26: the forced-update dialog can be tapped before
        // the release lookup landed — fetch it, then the user taps
        // again (or the daily-check asset is already there).
        val asset = pendingUpdateAsset ?: run {
            forceUpdateCheck()
            return
        }
        val url = asset.browserDownloadUrl ?: return
        if (_uiState.value.updateDownloading) return
        updateDownloadJob = viewModelScope.launch(Dispatchers.IO) {
            _uiState.update { it.copy(updateDownloading = true, updateDownloadProgress = 0f) }
            val app = getApplication<Application>()
            val target = File(
                File(app.cacheDir, "update").apply { mkdirs() },
                asset.name?.takeIf { it.endsWith(".apk", ignoreCase = true) } ?: "VPN5G_update.apk",
            )
            val ok = try {
                HttpUtil.downloadToFile(
                    UrlContentRequest(url = url, timeout = 60_000),
                    target,
                ) { downloaded, total ->
                    if (total > 0) {
                        _uiState.update {
                            it.copy(
                                updateDownloadProgress = (downloaded.toFloat() / total)
                                    .coerceIn(0f, 1f),
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                LogUtil.e(AppConfig.TAG, "Vpn5gHomeViewModel: update download failed", e)
                false
            }
            if (ok && target.exists() && target.length() > 0) {
                _uiState.update { it.copy(updateDownloading = false, updateDownloadProgress = 1f) }
                _updateInstallEvent.emit(target)
            } else {
                runCatching { target.delete() }
                _uiState.update {
                    it.copy(
                        updateDownloading = false,
                        updateDownloadProgress = 0f,
                        errorMessage = app.getString(R.string.vpn5g_update_download_failed),
                    )
                }
            }
        }
    }

    /** Called by the Activity before a manual connect/server tap. */
    fun resetTunnelAttempts() {
        resetForFailover()
        triedGuids.clear()
        verifyAttempts = 0
        autoFailoverAttempts = 0
        autoFailoverPending = false
        autoFailoverJob?.cancel()
        autoFailoverJob = null
        reverifyJob?.cancel()
        reverifyJob = null
        ticksSinceReverify = 0
        watchdogJob?.cancel()
        watchdogJob = null
        watchdogTicks = 0
        watchdogScore = 0.0
        dropFailoverRounds = 0
        _uiState.update {
            it.copy(
                autoFailoverNotice = null,
                lastError = null,
            )
        }
    }

    /** Fresh verification state; keeps the auto-failover attempt counter. */
    private fun resetForFailover() {
        verifyJob?.cancel()
        verifyJob = null
        tunnelFailedStop = false
        _uiState.update {
            it.copy(
                tunnelState = Vpn5gTunnelState.IDLE,
                tunnelMessage = null,
                verifiedExitIp = null,
                verifiedExitFlag = "",
            )
        }
    }

    /** Manual disconnect from the power button: never auto-fail over. */
    fun userDisconnect() {
        userStopRequested = true
        // v1.1.42 (item 5): a fresh stop starts here — the next connect
        // must wait for THIS stop to complete (see stopCompleted).
        stopCompleted = CompletableDeferred()
        // v1.1.25: no startup auto-connect exists, so a manual
        // disconnect is never followed by an auto re-connect.
        connectChainJob?.cancel()
        connectChainJob = null
        autoFailoverJob?.cancel()
        autoFailoverJob = null
        // v1.1.41 (item 7): a manual disconnect ends EVERY restart
        // path at once — cancel the switch watchdog (no revert may
        // fire afterwards) and any scheduled recents-swipe restart
        // alarms, and disarm the resurrection backstop, all
        // synchronously. No stale alarm may fire afterwards.
        switchWatchdogJob?.cancel()
        switchWatchdogJob = null
        TaskRemovedRestart.cancelScheduled(
            getApplication(), CoreVpnService::class.java
        )
        SessionResurrection.disarm(getApplication())
        // v1.1.29: a manual disconnect ends EVERY recovery loop at
        // once — no pending failover may resume, no standby queue
        // may be acted on, and no start may be emitted after this
        // (the post-disconnect «کانفیگ معتبر نیست» spam came from
        // loops that outlived the disconnect and kept starting
        // stale guids). The daemon watchdog is cancelled by the
        // stop itself (stopCoreLoop) and its gate reads the
        // persistent flag cleared below.
        Vpn5gDaemonHeartbeat.clearPendingFailoverGuid()
        standbyQueue = emptyList()
        // v1.1.33: the persisted queue dies with the session too,
        // and the connecting video disarms (a disconnect mid-chain
        // must not leave it armed for the next state change).
        Vpn5gStandbyLiveness.clearQueue()
        _uiState.update { it.copy(connectVideoArmed = false) }
        watchdogScore = 0.0
        // v1.1.12: a manual disconnect ends the persistent session —
        // no reconnect may follow it.
        Vpn5gConnectionPersistence.setPersistentConnection(false)
        persistentReconnectJob?.cancel()
        persistentReconnectJob = null
        persistentReconnectAttempts = 0
        resetTunnelAttempts()
        // v1.1.23: when the daemon never started (cancel while
        // testing/connecting), there is nothing to stop — land in
        // IDLE at once instead of sitting in DISCONNECTING until
        // the 5 s timeout. A running daemon still goes through
        // DISCONNECTING + timeout below.
        val wasRunning = _uiState.value.isRunning
        _uiState.update {
            it.copy(
                connectState = if (wasRunning) {
                    Vpn5gAutoConnect.transition(
                        it.connectState, Vpn5gConnectEvent.USER_DISCONNECT
                    )
                } else {
                    Vpn5gConnectState.IDLE
                },
                lastError = null,
                errorMessage = null,
                manualServerFailed = null,
            )
        }
        // v1.1.18: DISCONNECTING must never stick — if the service
        // never reports stopped (lost stop broadcast, process died
        // mid-stop), land in IDLE after the timeout. The job only
        // fires while still DISCONNECTING and not running (a restart
        // racing the disconnect moves the state first, and the stop
        // landing cancels this job — see onRunningChanged).
        disconnectTimeoutJob?.cancel()
        if (_uiState.value.connectState == Vpn5gConnectState.DISCONNECTING) {
            disconnectTimeoutJob = viewModelScope.launch {
                delay(Vpn5gAutoConnect.DISCONNECT_TIMEOUT_MS)
                if (_uiState.value.connectState == Vpn5gConnectState.DISCONNECTING &&
                    !_uiState.value.isRunning
                ) {
                    _uiState.update { it.copy(connectState = Vpn5gConnectState.IDLE) }
                    // v1.1.42 (item 5): the stop is over as far as the
                    // UI knows — unblock the next connect and unstick
                    // the failover suppress flag.
                    stopCompleted.complete(Unit)
                    suppressAutoFailover = false
                }
            }
        }
        // v1.1.42 (item 3): report the final counter for this session —
        // fire-and-forget, best-effort; a failed report changes nothing.
        reportUsageNow()
    }

    /**
     * Reports the local usage counter to Supabase (v1.1.42, item 3):
     * fire-and-forget, best-effort. The markers move on ATTEMPT, not
     * success: a failed report backs off (5 min / 50 MB) instead of
     * retrying every ticker tick. The disconnect report is the reliable
     * one and never reads these markers. No-ops when signed out or when
     * no grant is metered (free tier).
     */
    private fun reportUsageNow() {
        val session = Vpn5gAuthService.currentSession() ?: return
        val grantKey = Vpn5gVolumeStore.grantKey() ?: return
        val usedBytes = Vpn5gVolumeStore.consumedBytes()
        lastUsageReportBytes = usedBytes
        lastUsageReportMs = System.currentTimeMillis()
        viewModelScope.launch(Dispatchers.IO) {
            Vpn5gUsageSync.reportUsage(session, grantKey, usedBytes)
        }
    }

    /** A server switch while connected: the tunnel is rebuilt and re-verified. */
    fun markSwitching(previousGuid: String? = null) {
        _uiState.update {
            it.copy(
                connectState = Vpn5gAutoConnect.transition(
                    it.connectState, Vpn5gConnectEvent.RESTARTING
                ),
            )
        }
        // v1.1.41 (item 2): a switch has a bounded watchdog — if the
        // new server never comes back, revert to the previous working
        // server automatically instead of hanging on «قطع». The
        // watchdog is cancelled by onRunningChanged(true) when the
        // new server lands, and by userDisconnect.
        previousWorkingGuid = previousGuid
        switchStartedAtMs = System.currentTimeMillis()
        switchWatchdogJob?.cancel()
        switchWatchdogJob = viewModelScope.launch {
            delay(Vpn5gSwitchFallback.SWITCH_WATCHDOG_TIMEOUT_MS)
            // The intermediate stop of a normal switch must not end
            // the watch (the service stops, then starts on the new
            // server); only the landing cancels it (onRunningChanged).
            // Never fight an in-flight failover restart, and never
            // fire after a manual disconnect.
            if (_uiState.value.isRunning || failoverRestartInProgress ||
                userStopRequested
            ) {
                return@launch
            }
            when (
                Vpn5gSwitchFallback.decide(
                    switchStartedAtMs, System.currentTimeMillis(),
                    previousWorkingGuid != null
                )
            ) {
                Vpn5gSwitchFallback.Decision.WAIT -> Unit
                Vpn5gSwitchFallback.Decision.FALLBACK_TO_PREVIOUS -> {
                    val previous = previousWorkingGuid ?: return@launch
                    LogUtil.i(
                        AppConfig.TAG,
                        "Vpn5gHomeViewModel: switch watchdog expired; reverting to previous server",
                    )
                    setManualServer(previous)
                    _failoverEvent.emit(previous)
                }
                Vpn5gSwitchFallback.Decision.GIVE_UP -> {
                    LogUtil.i(
                        AppConfig.TAG,
                        "Vpn5gHomeViewModel: switch watchdog expired with no previous server; landing FAILED",
                    )
                    tunnelFailedStop = true
                    _uiState.update {
                        it.copy(
                            connectState = Vpn5gAutoConnect.transition(
                                it.connectState, Vpn5gConnectEvent.VERIFY_FAILED
                            ),
                        )
                    }
                    LauncherManager.stopService(getApplication())
                }
            }
        }
    }

    /** An intentional restart is in progress (server switch / failover). */
    fun markRestarting() {
        suppressAutoFailover = true
    }

    fun consumeAutoFailoverNotice() {
        _uiState.update { it.copy(autoFailoverNotice = null) }
    }

    /**
     * Re-reads the auth state after a sign-in / sign-out (v1.1.16, bug
     * 2): the home ViewModel used to read `signedInEmail` only during
     * startup sync, so a successful login did nothing until the app
     * was fully restarted. Now the Activity calls this whenever the
     * user leaves the auth screen — the session, the subscription and
     * the country list (tier) are re-published at once and home shows
     * the signed-in state immediately, no restart. Never throws; a
     * failed subscription fetch keeps the cached tier.
     */
    fun refreshAuthState() {
        viewModelScope.launch(Dispatchers.IO) {
            val session = runCatching {
                Vpn5gAuthService.currentSession()
            }.getOrNull()
            // v1.1.19: a fresh sign-in is the moment to make sure the
            // registrations row exists (see
            // [ensureRegistrationRowIfMissing]) — otherwise a later
            // redeem burns the code server-side with no grant.
            if (session != null) ensureRegistrationRowIfMissing(session)
            // v1.1.25 (subscription recovery on login): link the auth
            // UUID to the registration row BEFORE the re-read —
            // fetchOwnRow queries by user_id, and a row created via
            // the bot (by email) has a NULL user_id until linked, so
            // without this the login refresh found "no row" and the
            // user's subscription never came back after an update.
            if (session != null) {
                runCatching { Vpn5gSubscriptionStatus.linkOwnUserId(session) }
            }
            val subscription = runCatching {
                Vpn5gSubscriptionStatus.refresh(session)
            }.getOrNull()
            val nowSeconds = System.currentTimeMillis() / 1000
            val effective = subscription
                ?: Vpn5gSubscriptionStatus.loadEffective(nowSeconds)
            // v1.1.18 (Model B): volume-aware tier + the counter
            // belongs to the effective grant from now on.
            Vpn5gVolumeStore.ensureGrant(effective)
            val volume = Vpn5gVolumeStore.consumedState()
            val countries = runCatching {
                Vpn5gSync.loadGroupedServers(forceFreeTier = tamperDetected)
            }.getOrElse { _uiState.value.countries }
            _uiState.update {
                it.copy(
                    signedInEmail = session?.email,
                    deviceId = Vpn5gAuthService.deviceId(),
                    userSubscription = effective,
                    isSubscriber = if (tamperDetected) {
                        false
                    } else {
                        Vpn5gSubscriptionStatus.isSubscriber(effective, nowSeconds, volume)
                    },
                    isGift = if (tamperDetected) {
                        false
                    } else {
                        Vpn5gSubscriptionStatus.isGiftTier(effective, nowSeconds, volume)
                    },
                    giftRemainingHours = if (tamperDetected) {
                        0L
                    } else {
                        Vpn5gSubscriptionStatus.giftRemainingHours(
                            effective, nowSeconds, volume
                        )
                    },
                    volumeConsumedBytes = Vpn5gVolumeStore.consumedBytes(),
                    countries = countries,
                )
            }
            refreshSelection()
            // v1.1.44: surface a device-binding sign-out — placed
            // AFTER the update, which re-publishes the (now stale)
            // local session email.
            applyDeviceBoundElsewhere()
        }
    }

    /** Dismisses the waiting crash report (v1.1.16): deletes the file. */
    fun dismissCrashReport() {
        viewModelScope.launch(Dispatchers.IO) {
            Vpn5gCrashHandler.deleteCrashReport(getApplication())
        }
        _uiState.update { it.copy(crashReportAvailable = false) }
    }

    fun signOut() {
        Vpn5gAuthService.signOut()
        // v1.1.18: the volume counter belongs to the signed-out
        // account's grant — the next account inherits nothing.
        Vpn5gVolumeStore.clear()
        _uiState.update {
            it.copy(
                signedInEmail = null,
                userSubscription = null,
                isSubscriber = false,
                isGift = false,
                giftRemainingHours = 0L,
                volumeConsumedBytes = 0L,
            )
        }
    }

    /**
     * Surfaces a device-binding sign-out (v1.1.44): when a
     * subscription refresh found this email bound to another device,
     * the refresh already signed the session out; this syncs the UI
     * to signed-out and shows the reason once as a dialog. No-op
     * when the flag is not set. Called after every subscription
     * refresh. A live tunnel is deliberately left alone (the app
     * never cuts the tunnel itself); the next connect re-evaluates
     * the tier as a free user.
     */
    private fun applyDeviceBoundElsewhere() {
        if (!Vpn5gAuthService.takeDeviceBoundElsewhere()) return
        // The volume counter belongs to the signed-out account's
        // grant — same as signOut() above.
        Vpn5gVolumeStore.clear()
        _uiState.update {
            it.copy(
                signedInEmail = null,
                userSubscription = null,
                isSubscriber = false,
                isGift = false,
                giftRemainingHours = 0L,
                volumeConsumedBytes = 0L,
                remoteMessage = Vpn5gRemoteMessageUi(
                    title = "",
                    text = getApplication<Application>()
                        .getString(R.string.vpn5g_device_bound_elsewhere),
                ),
            )
        }
    }

    /** Gift-code section input (v1.1.16: separate from subscription codes). */
    fun setGiftCodeInput(value: String) {
        _uiState.update { it.copy(giftCodeInput = value, giftCodeStatus = Vpn5gPromoStatus.IDLE, promoBotLink = null) }
    }

    /** Subscription-code section input (v1.1.16: separate from gift codes). */
    fun setSubCodeInput(value: String) {
        _uiState.update { it.copy(subCodeInput = value, subCodeStatus = Vpn5gPromoStatus.IDLE, promoBotLink = null) }
    }

    /** Redeems the gift-code section's entry (v1.1.16). */
    fun redeemGiftCode() {
        redeemCode(
            kind = Vpn5gPromoCodes.CodeKind.GIFT,
            input = _uiState.value.giftCodeInput,
            setStatus = { status ->
                _uiState.update { it.copy(giftCodeStatus = status) }
            },
        )
    }

    /** Redeems the subscription-code section's entry (v1.1.16). */
    fun redeemSubCode() {
        redeemCode(
            kind = Vpn5gPromoCodes.CodeKind.SUBSCRIPTION,
            input = _uiState.value.subCodeInput,
            setStatus = { status ->
                _uiState.update { it.copy(subCodeStatus = status) }
            },
        )
    }

    /**
     * Publishes a redeemed grant to the home state (v1.1.17): the
     * plan + remaining time in the status section, the country list
     * rebuilt so the unlocked servers show, and the selection
     * refreshed. Shared by the server path, the config-list
     * fallback and the recovery path so a grant can never be saved
     * without being shown.
     */
    private fun publishRedeemed(
        subscription: Vpn5gSubscriptionStatus.Vpn5gUserSubscription,
        link: String?,
        nowSeconds: Long,
    ) {
        // v1.1.18 (Model B): the new grant owns the counter from now
        // on (a new grant resets it to 0), and the tier follows the
        // volume state.
        Vpn5gVolumeStore.ensureGrant(subscription)
        val volume = Vpn5gVolumeStore.consumedState()
        // v1.1.22: the tier for the lock rebuild comes from the MERGED
        // subscription (cached effective + this grant), and the
        // countries are rebuilt with that tier explicitly — the locks
        // open from the grant itself, never from a stale cache read.
        // (Aref 2026-11-25 ~06:42: after registering a code the
        // locked countries stayed shut.)
        val merged = Vpn5gSubscriptionStatus.effectiveSubscription(
            Vpn5gSubscriptionStatus.loadEffective(nowSeconds),
            subscription, nowSeconds, volume,
        ) ?: subscription
        val tier = Vpn5gSubscriptionStatus.tierOf(merged, nowSeconds, volume)
        val countries = runCatching {
            Vpn5gSync.loadGroupedServers(
                forceFreeTier = tamperDetected,
                tierOverride = tier,
            )
        }.getOrElse { emptyList() }
        _uiState.update {
            it.copy(
                promoBotLink = link,
                userSubscription = subscription,
                isSubscriber = tier ==
                    Vpn5gSubscriptionStatus.Vpn5gTier.SUBSCRIBER,
                isGift = tier ==
                    Vpn5gSubscriptionStatus.Vpn5gTier.GIFT,
                giftRemainingHours = Vpn5gSubscriptionStatus
                    .giftRemainingHours(subscription, nowSeconds, volume),
                volumeConsumedBytes = Vpn5gVolumeStore.consumedBytes(),
                countries = countries,
            )
        }
        refreshSelection()
        // v1.1.18: re-read the subscription from Supabase so the row
        // (bot-activated plans, expiry) and the local grant merge —
        // the server state appears at once instead of on the next
        // refresh. The just-granted subscription is the floor (see
        // refreshSubscriptionAfterRedeem).
        refreshSubscriptionAfterRedeem(subscription)
    }

    /**
     * Makes sure the signed-in user has a row in
     * vpn5g_registrations (v1.1.19): the server-side
     * `validate_and_redeem_code` only grants a code when such a row
     * exists for the email — with no row the code is burned and
     * `applied:false` comes back. Only a definitive NoRow triggers
     * the register call; a failed fetch (no user id / offline)
     * triggers nothing. Best effort only: never blocks sign-in,
     * refresh or a redeem, never throws, never changes sign-in
     * behaviour on error.
     */
    private suspend fun ensureRegistrationRowIfMissing(
        session: Vpn5gAuthService.Vpn5gAuthSession,
    ) {
        val email = session.email?.takeIf { it.isNotBlank() } ?: return
        val row = runCatching {
            Vpn5gSubscriptionStatus.fetchOwnRow(session)
        }.getOrNull()
        if (row is Vpn5gSubscriptionStatus.FetchResult.NoRow) {
            runCatching { Vpn5gAuthService.ensureRegistrationRow(email) }
        }
    }

    /**
     * Post-redeem server re-read (v1.1.18): after a grant is
     * published, the subscription is re-read from Supabase and the
     * merged result re-published (plan + remaining time + volume +
     * country list), so a server plan the local grant missed appears
     * at once. The just-granted subscription is merged back in as a
     * floor: refresh() can only drop a local gift on a DEFINITIVE
     * server "none" (get_subscription_status does not exist yet, so
     * that path is currently unreachable — the RPC answers 404), and
     * a grant validated by validate_and_redeem_code seconds ago must
     * never be demoted by its own post-redeem refresh. A Failed /
     * NoRow row fetch keeps the local grant by construction (see
     * Vpn5gSubscriptionStatus.refresh). Runs on IO; never throws.
     */
    private fun refreshSubscriptionAfterRedeem(
        justGranted: Vpn5gSubscriptionStatus.Vpn5gUserSubscription,
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val session = runCatching {
                Vpn5gAuthService.currentSession()
            }.getOrNull()
            // v1.1.19: a redeem is the other moment the row must
            // exist — a missing row is why the server burned codes
            // with applied:false. Ensure it before the re-read, so
            // the NEXT redeem applies server-side.
            if (session != null) ensureRegistrationRowIfMissing(session)
            // v1.1.20: link the auth UUID before the re-read — a row
            // created after sign-in has a NULL user_id until linked,
            // so fetchOwnRow (by user_id) would find no row and the
            // re-read would miss the grant the server just applied.
            if (session != null) {
                runCatching { Vpn5gSubscriptionStatus.linkOwnUserId(session) }
            }
            val refreshed = runCatching {
                Vpn5gSubscriptionStatus.refresh(session)
            }.getOrNull()
            val nowSeconds = System.currentTimeMillis() / 1000
            val volume = Vpn5gVolumeStore.consumedState()
            val effective = Vpn5gSubscriptionStatus.effectiveSubscription(
                refreshed, justGranted, nowSeconds, volume
            ) ?: Vpn5gSubscriptionStatus.loadEffective(nowSeconds)
            Vpn5gVolumeStore.ensureGrant(effective)
            val freshVolume = Vpn5gVolumeStore.consumedState()
            val tier = Vpn5gSubscriptionStatus.tierOf(effective, nowSeconds, freshVolume)
            // v1.1.22: rebuild the locks from this merged tier
            // explicitly (see publishRedeemed) — a stale cache must
            // never re-lock what the redeem just opened.
            val countries = runCatching {
                Vpn5gSync.loadGroupedServers(
                    forceFreeTier = tamperDetected,
                    tierOverride = tier,
                )
            }.getOrElse { _uiState.value.countries }
            _uiState.update {
                it.copy(
                    deviceId = Vpn5gAuthService.deviceId(),
                    userSubscription = effective,
                    isSubscriber = if (tamperDetected) {
                        false
                    } else {
                        tier == Vpn5gSubscriptionStatus.Vpn5gTier.SUBSCRIBER
                    },
                    isGift = if (tamperDetected) {
                        false
                    } else {
                        tier == Vpn5gSubscriptionStatus.Vpn5gTier.GIFT
                    },
                    giftRemainingHours = if (tamperDetected) {
                        0L
                    } else {
                        Vpn5gSubscriptionStatus.giftRemainingHours(
                            effective, nowSeconds, freshVolume
                        )
                    },
                    volumeConsumedBytes = Vpn5gVolumeStore.consumedBytes(),
                    countries = countries,
                )
            }
            refreshSelection()
            // v1.1.44: surface a device-binding sign-out — placed
            // AFTER the update, which re-publishes the just-granted
            // floor even when the refresh signed the session out.
            applyDeviceBoundElsewhere()
        }
    }

    /** Last wall-clock run of [refreshSubscriptionAndLocks]. */
    private var lastSubscriptionRefreshMs: Long = 0L

    /**
     * Subscription + locks refresh (v1.1.22, fix #4): re-reads the
     * subscription (server row when readable — the 403 until the
     * guard runs GRANT SELECT is tolerated — merged with the local
     * grant) and rebuilds the country locks from the MERGED tier, so
     * the status section and the locks are never stale after a redeem
     * or a return to the app. Called on every entry to the foreground
     * and on opening Premium; debounced to 30 s unless forced. Runs
     * on IO; never throws.
     */
    fun refreshSubscriptionAndLocks(force: Boolean = false) {
        val nowMs = System.currentTimeMillis()
        if (!force && nowMs - lastSubscriptionRefreshMs < 30_000L) return
        lastSubscriptionRefreshMs = nowMs
        viewModelScope.launch(Dispatchers.IO) {
            val session = runCatching {
                Vpn5gAuthService.currentSession()
            }.getOrNull()
            val refreshed = runCatching {
                Vpn5gSubscriptionStatus.refresh(session)
            }.getOrNull()
            val nowSeconds = System.currentTimeMillis() / 1000
            val effective = refreshed
                ?: Vpn5gSubscriptionStatus.loadEffective(nowSeconds)
            if (effective != null) Vpn5gVolumeStore.ensureGrant(effective)
            val volume = Vpn5gVolumeStore.consumedState()
            val tier = Vpn5gSubscriptionStatus.tierOf(effective, nowSeconds, volume)
            val countries = runCatching {
                Vpn5gSync.loadGroupedServers(
                    forceFreeTier = tamperDetected,
                    tierOverride = tier,
                )
            }.getOrElse { _uiState.value.countries }
            _uiState.update {
                it.copy(
                    deviceId = Vpn5gAuthService.deviceId(),
                    userSubscription = effective,
                    isSubscriber = if (tamperDetected) {
                        false
                    } else {
                        tier == Vpn5gSubscriptionStatus.Vpn5gTier.SUBSCRIBER
                    },
                    isGift = if (tamperDetected) {
                        false
                    } else {
                        tier == Vpn5gSubscriptionStatus.Vpn5gTier.GIFT
                    },
                    giftRemainingHours = if (tamperDetected) {
                        0L
                    } else {
                        Vpn5gSubscriptionStatus.giftRemainingHours(
                            effective, nowSeconds, volume
                        )
                    },
                    volumeConsumedBytes = Vpn5gVolumeStore.consumedBytes(),
                    countries = countries,
                )
            }
            refreshSelection()
            // v1.1.44: surface a device-binding sign-out, if the
            // refresh just signed the session out.
            applyDeviceBoundElsewhere()
        }
    }

    /**
     * Post-redeem server-row grant (v1.1.20): after the RPC said ok but
     * the answer carried no usable grant (applied:false, or the expiry
     * was stripped), the server row is the authority — ensure the row
     * exists, link the auth UUID (a row created after sign-in has a
     * NULL user_id until linked, so the by-user_id re-read would find
     * no row), re-read the subscription, and publish it when it is
     * active. Returns true when a grant was published (and REDEEMED
     * set). The published grant is persisted by the refresh itself
     * (row cache) and by publishRedeemed, so it survives a restart.
     * Never throws.
     */
    private suspend fun publishServerRowGrant(
        email: String,
        nowSeconds: Long,
        setStatus: (Vpn5gPromoStatus) -> Unit,
    ): Boolean {
        val session = runCatching {
            Vpn5gAuthService.currentSession()
        }.getOrNull() ?: return false
        ensureRegistrationRowIfMissing(session)
        runCatching { Vpn5gSubscriptionStatus.linkOwnUserId(session) }
        val refreshed = runCatching {
            Vpn5gSubscriptionStatus.refresh(session)
        }.getOrNull() ?: return false
        val volume = Vpn5gVolumeStore.consumedState()
        val active = Vpn5gSubscriptionStatus.isSubscriber(refreshed, nowSeconds, volume) ||
            Vpn5gSubscriptionStatus.isGiftTier(refreshed, nowSeconds, volume)
        if (!active) return false
        publishRedeemed(refreshed, null, nowSeconds)
        setStatus(Vpn5gPromoStatus.REDEEMED)
        return true
    }

    /**
     * v1.1.17 (redeem recovery): the code was consumed somewhere —
     * the server said already_used, or the published list shows
     * remaining_uses 0 — but this device holds no grant for it.
     * Re-derives the grant from the entry and activates it locally:
     * re-entering a consumed-but-ungranted code grants the plan
     * instead of saying invalid. Returns true when a grant was
     * activated and published. An entry whose own expiry has passed
     * is not recovered (the code is dead; the bot must re-issue).
     */
    private fun tryRecoverGrant(
        entry: PromoCodeRemote?,
        email: String,
        nowSeconds: Long,
        setStatus: (Vpn5gPromoStatus) -> Unit,
    ): Boolean {
        if (entry == null) return false
        // v1.1.19: a discount code has no grant to re-derive — it
        // goes through the bot, never through recovery.
        if (Vpn5gPromoCodes.codeKind(entry) == Vpn5gPromoCodes.CodeKind.DISCOUNT) return false
        val expiresRaw = entry.expires_at?.takeIf { it.isNotBlank() }
        if (expiresRaw != null) {
            val expiresAt = Vpn5gSubscriptionStatus.parseIsoToEpoch(expiresRaw)
            if (expiresAt == null || expiresAt <= nowSeconds) return false
        }
        val activated = Vpn5gPromoCodes.activateGift(entry, email, nowSeconds)
            ?: return false
        // v1.1.18: a redeemed grant needs no bot confirm — the grant
        // is active in-app. The link is dropped (it only ever served
        // the removed "confirm in bot" step); the server-side
        // decrement for gifts goes through recordCodeRedemption.
        val (subscription, _) = activated
        publishRedeemed(subscription, null, nowSeconds)
        setStatus(Vpn5gPromoStatus.REDEEMED)
        return true
    }

    /**
     * Redeems the entered code (v1.1.12; server-first v1.1.15; separate
     * gift/subscription sections v1.1.16; recovery v1.1.17; server-only
     * v1.1.20): the server RPC `validate_and_redeem_code` is the ONLY
     * validator — it checks existence / already-used / expiry /
     * remaining_uses / registration and marks the code used atomically,
     * so a single-use code can never be reused. The published config
     * list is NEVER a validation decision anymore (its remaining_uses
     * is stale the moment a code is redeemed anywhere): when the RPC
     * is unreachable the redeem reports SERVER_UNAVAILABLE and tries
     * nothing locally, never a false invalid. A GIFT code activates
     * immediately and the countries unlock at once (the list is
     * rebuilt); a DISCOUNT code still goes through the bot (VALID +
     * deep link). A code the server already counts as used is
     * re-granted locally instead of saying invalid (see
     * [tryRecoverGrant]). The grant comes from the RPC answer itself
     * first (see [Vpn5gPromoCodes.activateRpcGrant] — its expiry when
     * present, otherwise its tier / plan / gift_hours / gb_total), so
     * a validated-but-unapplied code still grants without the code
     * being in the published list; the server-row re-read (see
     * [publishServerRowGrant]) is only the last resort, and the
     * published entry the one after it. After a successful redeem the
     * subscription is re-read from the server row at once (see
     * [refreshSubscriptionAfterRedeem]) so the panel shows the fresh
     * plan + expiry on the same screen.
     * [setStatus] reports the outcome to the section that asked (gift
     * or subscription). Never throws.
     */
    private fun redeemCode(
        kind: Vpn5gPromoCodes.CodeKind,
        input: String,
        setStatus: (Vpn5gPromoStatus) -> Unit,
    ) {
        val email = _uiState.value.signedInEmail
        // A tampered build never redeems (H3): the server would refuse
        // the grant anyway, so fail fast with the tamper warning.
        if (tamperDetected) {
            setStatus(Vpn5gPromoStatus.INVALID)
            _uiState.update {
                it.copy(
                    errorMessage = getApplication<Application>()
                        .getString(R.string.vpn5g_tamper_warning),
                )
            }
            return
        }
        // v1.1.20: redeeming needs a signed-in email — the server
        // validates by email, so without one there is nothing to
        // validate. The sign-in button is offered by the status block.
        if (email.isNullOrBlank()) {
            setStatus(Vpn5gPromoStatus.NOT_SIGNED_IN)
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            val nowSeconds = System.currentTimeMillis() / 1000
            // v1.1.16 (separate sections): when the LOCAL list knows
            // this code, its kind must match the section it was typed
            // in — a gift code in the subscription box (or vice versa)
            // is refused BEFORE the server RPC, so the server never
            // marks it used. A discount code has no section of its own:
            // it flows through the normal path below (VALID + bot
            // link). When the local list does NOT know the code, the
            // server RPC below is the authority and the grant is
            // accepted as-is. This is a section routing check only —
            // never a validation decision.
            val localEntry = Vpn5gPromoCodes.findCode(input, _uiState.value.promoCodes)
            if (localEntry != null) {
                val entryKind = Vpn5gPromoCodes.codeKind(localEntry)
                if (entryKind != Vpn5gPromoCodes.CodeKind.DISCOUNT &&
                    entryKind != Vpn5gPromoCodes.CodeKind.UNKNOWN &&
                    entryKind != kind
                ) {
                    setStatus(Vpn5gPromoStatus.WRONG_SECTION)
                    return@launch
                }
            }
            // v1.1.20 (server-only): the RPC is the ONLY validator.
            val server = runCatching {
                Vpn5gAuthService.validateAndRedeemCode(input, email)
            }.getOrNull()
            when (server) {
                is Vpn5gAuthService.CodeServerResult.Validated -> {
                    // A discount code has no grant: the server
                    // validated it and the bot applies it — VALID +
                    // bot link, the only case that ever shows one
                    // (v1.1.20: the tier comes from the RPC itself,
                    // so no local list is needed to recognise it).
                    if (server.tier == "discount") {
                        val link = Vpn5gPromoCodes.redeemLink(input)
                        _uiState.update { it.copy(promoBotLink = link) }
                        setStatus(Vpn5gPromoStatus.VALID)
                        return@launch
                    }
                    // v1.1.21: the answer itself carries the grant —
                    // its expiry when present, otherwise its tier /
                    // plan / gift_hours / gb_total — so a code the
                    // server validated but did not apply (applied:
                    // false, or a stripped expiry) still grants
                    // in-app at once, WITHOUT the code being in the
                    // published list and WITHOUT waiting on the
                    // server-row re-read (the row read is 403 until
                    // the server grants SELECT — it stays as the last
                    // resort below, never the gate). A failed row
                    // re-read can never demote this grant:
                    // publishRedeemed persists it locally and merges
                    // it back as the floor on the post-redeem refresh.
                    val granted = Vpn5gPromoCodes.activateRpcGrant(
                        input, server, email, nowSeconds
                    )
                    if (granted != null) {
                        // v1.1.18: the server-validated grant activates
                        // in-app at once — no bot confirm step, so no
                        // bot link is published (the REDEEMED block no
                        // longer shows one either). The post-redeem
                        // re-read inside publishRedeemed refreshes the
                        // panel from the server row at once.
                        publishRedeemed(granted, null, nowSeconds)
                        setStatus(Vpn5gPromoStatus.REDEEMED)
                        return@launch
                    }
                    // The answer carried no usable grant: the server
                    // row is the authority now — re-read it (it may
                    // hold the grant) — then re-derive from the
                    // published entry. Only when both fail is it a
                    // specific error, never "invalid": the code was
                    // consumed.
                    if (publishServerRowGrant(email, nowSeconds, setStatus)) {
                        return@launch
                    }
                    val entry = Vpn5gPromoCodes.findCode(
                        input, _uiState.value.promoCodes
                    )
                    if (entry != null && tryRecoverGrant(
                            entry, email, nowSeconds, setStatus
                        )
                    ) {
                        // Recovered: the grant is published and
                        // REDEEMED is set by tryRecoverGrant.
                    } else if (entry != null &&
                        Vpn5gPromoCodes.codeKind(entry) ==
                        Vpn5gPromoCodes.CodeKind.DISCOUNT
                    ) {
                        val link = Vpn5gPromoCodes.redeemLink(input)
                        _uiState.update { it.copy(promoBotLink = link) }
                        setStatus(Vpn5gPromoStatus.VALID)
                    } else {
                        // ok:true but no derivable grant: a gift /
                        // subscription code with no derivable grant is
                        // NOT_APPLIED, never INVALID and never VALID
                        // — the server said ok, so the code itself is
                        // not the problem.
                        setStatus(Vpn5gPromoStatus.NOT_APPLIED)
                    }
                    return@launch
                }
                is Vpn5gAuthService.CodeServerResult.Rejected -> {
                    // v1.1.17 (recovery): the server consumed this
                    // code for this email already — re-derive the
                    // grant from the published entry and activate it
                    // locally instead of reporting it used forever.
                    // The server verified ownership by email (the
                    // RPC took p_email), so no local record is
                    // needed here.
                    if (server.status == "already_used") {
                        val entry = Vpn5gPromoCodes.findCode(
                            input, _uiState.value.promoCodes
                        )
                        if (tryRecoverGrant(
                                entry, email, nowSeconds, setStatus
                            )
                        ) return@launch
                    }
                    // v1.1.20: no_registration means the email never
                    // registered — the code was NOT consumed. Ensure
                    // the row right now (best effort) so a re-tap
                    // after registering works, and tell the user to
                    // register first instead of calling the code
                    // invalid.
                    if (server.status == "no_registration") {
                        val session = runCatching {
                            Vpn5gAuthService.currentSession()
                        }.getOrNull()
                        if (session != null) ensureRegistrationRowIfMissing(session)
                    }
                    val status = when (server.status) {
                        "unknown" -> Vpn5gPromoStatus.UNKNOWN_CODE
                        "already_used" -> Vpn5gPromoStatus.ALREADY_REDEEMED
                        "expired" -> Vpn5gPromoStatus.EXPIRED
                        "exhausted" -> Vpn5gPromoStatus.EXHAUSTED
                        "not_yours" -> Vpn5gPromoStatus.NOT_YOURS
                        // v1.1.19: the server rejected the account's
                        // email itself — a distinct red message, not
                        // a generic invalid code.
                        "invalid_email" -> Vpn5gPromoStatus.INVALID_EMAIL
                        // v1.1.20: the email never registered.
                        "no_registration" -> Vpn5gPromoStatus.NO_REGISTRATION
                        // v1.1.44: the device guard — this email is
                        // bound to another device; the code was NOT
                        // burned server-side.
                        "device_mismatch" -> Vpn5gPromoStatus.DEVICE_MISMATCH
                        else -> Vpn5gPromoStatus.INVALID
                    }
                    setStatus(status)
                    return@launch
                }
                else -> {
                    // v1.1.20: the RPC is down (or the call threw) —
                    // a specific message, never a false invalid, and
                    // NEVER the config-list fallback: a stale
                    // remaining_uses must not decide a redeem, and a
                    // local grant without the server's atomic mark
                    // would let one code be redeemed twice.
                    setStatus(Vpn5gPromoStatus.SERVER_UNAVAILABLE)
                    return@launch
                }
            }
        }
    }

    fun clearGiftCode() {
        _uiState.update {
            it.copy(giftCodeStatus = Vpn5gPromoStatus.IDLE, promoBotLink = null, giftCodeInput = "")
        }
    }

    fun clearSubCode() {
        _uiState.update {
            it.copy(subCodeStatus = Vpn5gPromoStatus.IDLE, promoBotLink = null, subCodeInput = "")
        }
    }

    /**
     * Whether the forced interstitial applies to the NEXT user connect
     * (v1.1.15, master rule): connect #1 never shows an ad; connects
     * #2 and later do, free tier only unless the config says otherwise.
     * v1.1.43 (item 1b): a free user's 30-minute session just ended,
     * so the next connect owes one fullscreen ad first, whatever the
     * connect number is ([Vpn5gTimer.isTimerAdDue]).
     */
    fun shouldShowInterstitialAd(): Boolean {
        val state = _uiState.value
        return Vpn5gAds.shouldShowInterstitial(
            ads = state.ads,
            completedSessions = completedSessions,
            isSubscriber = state.isSubscriber,
            isGift = state.isGift,
            // v1.1.30: premium users get at most one ad per day —
            // the ledger decides whether today's slot is used.
            impressions = adImpressions,
            // v1.1.43 (item 1b): timer-expiry ad due (free only).
            timerAdDue = Vpn5gTimer.isTimerAdDue(),
        )
    }

    /**
     * Puts the interstitial on screen for the next user connect;
     * returns false when no ad applies, so the connect proceeds with
     * no ad. The Activity holds the pending connect action and runs it
     * only after [completeInterstitialAd].
     * v1.1.43 (item 1, refinement 2): when the ad is the reconnect
     * ad after the free 30-minute session, the normal background
     * server-list refresh starts at the same time — the live fetch
     * runs concurrently with the 5–15 s countdown, never blocks the
     * ad UI, never shows a spinner or error over it (the ad replaces
     * the whole content), and never delays the countdown. The
     * reconnect then picks from the refreshed list if the refresh
     * finished — [beginConnect] resolves the server from the
     * current state at connect time — or from the existing list
     * if it has not finished or failed. A refresh already in
     * flight is never duplicated ([Vpn5gAds.shouldRefreshBehindReconnectAd]).
     */
    fun prepareInterstitialAd(): Boolean {
        if (!shouldShowInterstitialAd()) return false
        val ad = pickInterstitialAd() ?: run {
            // v1.1.43 (item 1b): an ad was due (e.g. timer expiry)
            // but the config has nothing to show — clear the due
            // flag so it does not linger, and connect at once.
            Vpn5gTimer.clearTimerAdDue()
            return false
        }
        _uiState.update { it.copy(interstitialAd = ad) }
        // v1.1.43 (item 1, refinement 2): refresh behind the
        // reconnect ad. The fast path (manual-refresh timing,
        // same Vpn5gSync.refresh, same sources/dedup/caps/cache
        // write) lands inside the 5–15 s ad window when the
        // network allows; refreshInternal's own isRefreshing
        // guard is the duplicate guard — the pure decision above
        // only keeps the rule JVM-testable.
        if (Vpn5gAds.shouldRefreshBehindReconnectAd(
                timerAdDue = Vpn5gTimer.isTimerAdDue(),
                isRefreshing = _uiState.value.isRefreshing,
            )
        ) {
            refreshInternal(onProgress = null, finishStartup = false, fast = true)
        }
        return true
    }

    /** Picks the ad for the next user connect, or null (v1.1.15). */
    private fun pickInterstitialAd(): Vpn5gAds.InterstitialAdUi? {
        val ads = _uiState.value.ads ?: return null
        val hour = java.util.Calendar.getInstance()
            .get(java.util.Calendar.HOUR_OF_DAY)
        // v1.1.36: a code redeemed on this device never advertises
        // itself again — the gift ad stops for its own buyer.
        val redeemed = Vpn5gPromoCodes.redeemedLocally()
            .map { it.code }
            .toSet()
        return Vpn5gAds.pickInterstitial(
            ads,
            adImpressions.entries,
            hour,
            redeemedCodes = redeemed,
            // v1.1.43 (item 1, refinement 1): a timer-expiry
            // reconnect ad runs 5..15 s; the connect-count ad
            // keeps its 1..20 s range.
            timerAdDue = Vpn5gTimer.isTimerAdDue(),
        )
    }

    /**
     * Puts the gift ad on screen FIRST after an app start (v1.1.43,
     * item 6, Aref's order «اینم اولین تبلیغ بعد هر استارت زدن باشه ،
     * در حد ۵ ثانیه»): the first due user ad at a fixed 5 seconds,
     * once per app launch, free users only. Called when the home
     * first appears (startupDone). Returns false when nothing
     * applies — the startup slot stays empty and the admin
     * interstitial never shows on startup. Never touches the
     * 30-minute timer-ad due flag: a startup view neither consumes
     * nor clears it. The Activity runs no pending action after this
     * ad — there is no connect to run.
     */
    fun prepareStartupAd(): Boolean {
        if (startupAdShown) return false
        val state = _uiState.value
        // Free users only (same gating as the forced interstitial):
        // subscribers and the gift tier never get the startup ad.
        if (state.isSubscriber || state.isGift) return false
        val ad = pickStartupAd() ?: return false
        startupAdShown = true
        startupAdActive = true
        _uiState.update { it.copy(interstitialAd = ad) }
        return true
    }

    /** Picks the startup gift ad, or null when no user ad is due. */
    private fun pickStartupAd(): Vpn5gAds.InterstitialAdUi? {
        val ads = _uiState.value.ads ?: return null
        val hour = java.util.Calendar.getInstance()
            .get(java.util.Calendar.HOUR_OF_DAY)
        // v1.1.36: a code redeemed on this device never advertises
        // itself again — the gift ad stops for its own buyer.
        val redeemed = Vpn5gPromoCodes.redeemedLocally()
            .map { it.code }
            .toSet()
        return Vpn5gAds.pickStartupAd(
            ads,
            adImpressions.entries,
            hour,
            redeemedCodes = redeemed,
        )
    }

    /**
     * The ad was FULLY viewed (v1.1.15): record the impression locally
     * (so the caps are enforced) and verify the view server-side,
     * best-effort. If the ad server is off, the local countdown
     * completion still stands — the VPN starts anyway, never hangs,
     * never crashes. The Activity runs the pending connect after this.
     * v1.1.43 (item 1b): a fully viewed ad also settles the
     * timer-expiry due flag — the user paid the ad, so the next
     * connect after the NEXT 30-minute session is a fresh start.
     */
    fun completeInterstitialAd() {
        val ad = _uiState.value.interstitialAd ?: return
        val today = java.time.LocalDate.now().toString()
        adImpressions = Vpn5gAds.recordImpression(adImpressions, ad.id, today)
        saveAdImpressions()
        // v1.1.43 (item 6): a completed STARTUP gift view never
        // touches the 30-minute timer-ad due flag — it neither
        // consumes nor clears it. A connect ad still settles the
        // flag (item 1b).
        if (!startupAdActive) {
            Vpn5gTimer.clearTimerAdDue()
        }
        startupAdActive = false
        _uiState.update { it.copy(interstitialAd = null) }
        val email = _uiState.value.signedInEmail
        viewModelScope.launch(Dispatchers.IO) {
            runCatching { Vpn5gAuthService.recordAdView(ad.id, email) }
        }
    }

    /**
     * The ad was closed early (v1.1.15): the view is INCOMPLETE and
     * the connection must NOT start. The Activity drops the pending
     * connect action. v1.1.43 (item 1b): the timer-expiry due flag
     * is deliberately NOT cleared here — the ad was not fully
     * viewed, so the next connect attempt shows it again. v1.1.43
     * (item 6): an early-closed STARTUP ad just closes — no tunnel
     * is involved at startup — and it does not show again this
     * launch ([startupAdShown] was set at prepare time).
     */
    fun cancelInterstitialAd() {
        startupAdActive = false
        _uiState.update { it.copy(interstitialAd = null) }
    }

    /**
     * The ad content was tapped (v1.1.15): record the click
     * server-side, best-effort. The Activity opens the link; the tap
     * never ends the countdown.
     */
    fun clickInterstitialAd(url: String) {
        val ad = _uiState.value.interstitialAd ?: return
        if (ad.linkUrl.isNullOrBlank() || ad.linkUrl != url) return
        val email = _uiState.value.signedInEmail
        viewModelScope.launch(Dispatchers.IO) {
            runCatching { Vpn5gAuthService.recordAdClick(ad.id, email) }
        }
    }

    /**
     * Dismiss the app announcement (v1.1.5): the dismissal survives
     * restarts (persisted by dismiss key), but a newly published
     * announcement version (new id) is shown again.
     */
    fun dismissAnnouncement() {
        val current = _uiState.value.announcement ?: return
        val key = Vpn5gAnnouncement.dismissKey(current)
        dismissedAnnouncementKey = key
        viewModelScope.launch(Dispatchers.IO) {
            MmkvManager.encodeSettings(Vpn5gConstants.KEY_ANNOUNCEMENT_DISMISSED, key)
        }
        _uiState.update { it.copy(announcement = null) }
    }

    private fun onRunningChanged(running: Boolean) {
        // v1.1.41 (item 3): a daemon reply arrived — the resume
        // resync timeout must not fire afterwards.
        daemonReplyReceived = true
        daemonResyncJob?.cancel()
        daemonResyncJob = null
        // v1.1.41 (item 2): the new server landed — the switch
        // watchdog is done. (The intermediate stop of a switch does
        // NOT cancel it; only the landing does.)
        if (running) {
            switchWatchdogJob?.cancel()
            switchWatchdogJob = null
        }
        val app = getApplication<Application>()
        if (running) {
            // v1.1.18: the service is back — a disconnect in flight
            // is over (either it was a restart racing the disconnect,
            // or the stop never landed). The timeout job is dead.
            disconnectTimeoutJob?.cancel()
            disconnectTimeoutJob = null
            // Start the 30-minute session clock once per session —
            // subscribers have no timer at all (v1.1.11): unlimited
            // session, no auto-disconnect, no countdown. v1.1.14: the
            // GIFT tier has no timer either while the gift lasts.
            if (Vpn5gTimer.connectedAt() == 0L && !_uiState.value.isSubscriber &&
                !_uiState.value.isGift
            ) {
                Vpn5gTimer.scheduleDisconnect(app)
            }
            // Live tunnel speeds (v1.1.14): poll while the session runs.
            Vpn5gSpeedMonitor.start()
            dropFailoverRounds = 0
            watchdogTicks = 0
            watchdogScore = 0.0
            sessionActive = true
            sessionStartedAtMs = System.currentTimeMillis()
            userStopRequested = false
            // v1.1.12 ("اتصال پایدار"): the session is persistent now —
            // only a manual disconnect (or the timer above, for free
            // users) may end it. A fresh reconnect run starts from
            // attempt zero, and the battery-optimization exemption is
            // asked for once so cleaner apps cannot kill the service.
            Vpn5gConnectionPersistence.setPersistentConnection(true)
            persistentReconnectAttempts = 0
            persistentReconnectJob?.cancel()
            persistentReconnectJob = null
            maybeRequestBatteryExemption()
            suppressAutoFailover = false
            if (autoFailoverPending) {
                autoFailoverPending = false
                val target = failoverTargetName
                failoverTargetName = null
                if (target != null) {
                    _uiState.update {
                        it.copy(
                            autoFailoverNotice = app.getString(
                                R.string.vpn5g_autofailover_switched, target
                            ),
                        )
                    }
                }
            }
            // The service started: a connect chain in flight moves to
            // CREATING_TUNNEL. A plain state re-read while already
            // CONNECTED (e.g. Activity resume) leaves the state alone.
            // A failover/manual-switch restart also lands here, from
            // SWITCHING_SERVER (v1.1.5 §2). v1.1.18: a restart racing
            // a user disconnect also lands here, from DISCONNECTING —
            // the new core is a tunnel being created, and the
            // verification below runs for it.
            val chainState = _uiState.value.connectState
            if (chainState == Vpn5gConnectState.CONNECTING ||
                chainState == Vpn5gConnectState.RETRYING ||
                chainState == Vpn5gConnectState.SWITCHING_SERVER ||
                chainState == Vpn5gConnectState.DISCONNECTING
            ) {
                _uiState.update {
                    it.copy(
                        connectState = Vpn5gAutoConnect.transition(
                            it.connectState, Vpn5gConnectEvent.SERVICE_STARTED
                        ),
                    )
                }
            }
            // v1.1.42 (item 4): fresh-launch / resume resync — no chain
            // is in flight (state IDLE) but the daemon is up. Never leave
            // the switch OFF under a live tunnel: traffic-fresh means the
            // tunnel REALLY works → CONNECTED at once; otherwise
            // CREATING_TUNNEL so the verification below runs for it.
            if (chainState == Vpn5gConnectState.IDLE) {
                _uiState.update {
                    it.copy(
                        connectState = resyncConnectState(
                            chainState,
                            Vpn5gDaemonHeartbeat.isTrafficFresh(),
                        ),
                    )
                }
            }
            // Verify the tunnel carries traffic (once per session; the job
            // survives failover restarts so attempts stay bounded). Only
            // while a tunnel is actually being created — never on a plain
            // state re-read while already connected.
            if (_uiState.value.connectState == Vpn5gConnectState.CREATING_TUNNEL &&
                verifyJob?.isActive != true
            ) {
                startTunnelVerification()
            }
        } else {
            Vpn5gTimer.cancelDisconnect(app)
            // Live tunnel speeds stop with the session (v1.1.14).
            Vpn5gSpeedMonitor.stop()
            // A planned failover restart's own stop must not kill the
            // verification job that is waiting for the restart (v1.1.5
            // §2 root fix) — the job owns the stop/start cycle and the
            // next verify attempt. Every other stop cancels verification.
            if (!failoverRestartInProgress) {
                verifyJob?.cancel()
                verifyJob = null
            }
            viewModelScope.launch(Dispatchers.IO) {
                baselineIp = Vpn5gTunnelCheck.publicIpDirect()
            }
            if (!tunnelFailedStop && !failoverRestartInProgress) {
                _uiState.update {
                    it.copy(
                        tunnelState = Vpn5gTunnelState.IDLE,
                        tunnelMessage = null,
                        verifiedExitIp = null,
                        verifiedExitFlag = "",
                    )
                }
            }
            // Unexpected drop? Schedule an auto-failover check after a
            // short debounce (v1.1.5 refinement: was a fixed 3,000 ms).
            // The debounce only covers a transient daemon hiccup that
            // recovers on its own; intentional restarts are already
            // excluded by suppressAutoFailover, so a real drop switches
            // servers fast. The 30-minute timer ends the session at
            // 30:00, so a stop after ~29 minutes is treated as the
            // timer, not a drop.
            val wasSession = sessionActive
            sessionActive = false
            val sessionAgeMs = if (sessionStartedAtMs > 0L) {
                System.currentTimeMillis() - sessionStartedAtMs
            } else {
                0L
            }
            // Subscribers have no 30-minute timer (v1.1.11), so a long
            // session ending is never the timer for them — the drop
            // detector must still fail over. Same for the gift tier
            // (v1.1.14): no timer while the gift lasts.
            val timerProbablyEnded = !_uiState.value.isSubscriber &&
                !_uiState.value.isGift &&
                sessionAgeMs >= 29 * 60_000L
            val selectedGuid = MmkvManager.getSelectServer()
            droppedCountry = _uiState.value.countries
                .flatMap { it.servers }
                .firstOrNull { it.guid == selectedGuid }?.country
            val shouldFailover = !suppressAutoFailover && !userStopRequested &&
                !tunnelFailedStop && !timerProbablyEnded &&
                (wasSession || autoFailoverPending)
            if (shouldFailover) {
                autoFailoverJob?.cancel()
                autoFailoverJob = viewModelScope.launch {
                    delay(DROP_FAILOVER_DEBOUNCE_MS)
                    if (!isActive) return@launch
                    if (_uiState.value.isRunning || userStopRequested ||
                        suppressAutoFailover
                    ) {
                        return@launch
                    }
                    attemptAutoFailover()
                }
            }
            // v1.1.12 ("اتصال پایدار"): the 30-minute timer ending a
            // free session is an intentional end — the persistent
            // session ends with it.
            if (timerProbablyEnded) {
                Vpn5gConnectionPersistence.setPersistentConnection(false)
            }
            // An unexpected stop the drop failover does not cover (e.g.
            // the service was killed while a restart was in flight)
            // re-runs the connect chain with backoff, bounded. A
            // manual disconnect never reaches here.
            if (!shouldFailover && Vpn5gConnectionPersistence.shouldAutoReconnect(
                    wasConnected = wasSession,
                    manualStopRequested = userStopRequested,
                    timerProbablyEnded = timerProbablyEnded,
                    tunnelFailedStop = tunnelFailedStop,
                )
            ) {
                schedulePersistentReconnect()
            }
            // An intentional restart (server switch / verification
            // failover) keeps its CREATING_TUNNEL state through the
            // stop/start cycle; every other stop ends the chain.
            if (!suppressAutoFailover) {
                _uiState.update {
                    it.copy(
                        connectState = if (shouldFailover) {
                            Vpn5gConnectState.RETRYING
                        } else {
                            Vpn5gConnectState.IDLE
                        },
                    )
                }
            }
            tunnelFailedStop = false
            // v1.1.42 (item 5): the stop landed — the next connect may
            // start now.
            stopCompleted.complete(Unit)
        }
        _uiState.update {
            it.copy(
                isRunning = running,
                remainingMillis = if (running && !it.isSubscriber) {
                    Vpn5gTimer.remainingMillis()
                } else {
                    null
                },
            )
        }
        viewModelScope.launch(Dispatchers.IO) { refreshSelection() }
    }

    /** Asks once, on the first connect, for the battery-optimization exemption (v1.1.12). */
    private fun maybeRequestBatteryExemption() {
        val app = getApplication<Application>()
        if (Vpn5gBatteryOptimization.wasPrompted()) return
        if (Vpn5gBatteryOptimization.isExempt(app)) return
        Vpn5gBatteryOptimization.markPrompted()
        viewModelScope.launch { _batteryOptEvent.emit(Unit) }
    }

    /**
     * Reconnect after an unexpected stop (v1.1.12; never-give-up
     * v1.1.29): re-runs the full connect chain with exponential
     * backoff. Since 1.1.29 there is NO attempt cap while the
     * switch is ON — the backoff caps at
     * [Vpn5gConnectionPersistence.nextBackoffMs]'s ceiling and the
     * chain keeps retrying until a tunnel verifies or the user
     * disconnects. (Before, five attempts ended in FAILED and the
     * session sat dead until a manual toggle — Aref's 2026-11-25
     * report.) Cancelled immediately by a manual disconnect
     * ([userDisconnect]) or by the service coming back.
     */
    private fun schedulePersistentReconnect() {
        persistentReconnectJob?.cancel()
        val attempt = persistentReconnectAttempts
        persistentReconnectAttempts = attempt + 1
        persistentReconnectJob = viewModelScope.launch {
            delay(Vpn5gConnectionPersistence.nextBackoffMs(attempt))
            if (!isActive) return@launch
            if (_uiState.value.isRunning || userStopRequested) return@launch
            if (!Vpn5gConnectionPersistence.isPersistentConnection()) return@launch
            beginConnect()
        }
    }

    /**
     * Auto-failover after an unexpected drop: reconnect to the best free
     * server in a DIFFERENT country than the one that dropped (lowest
     * real ping). v1.1.7: there is no attempt cap any more — the failover
     * keeps going until a tunnel verifies or the user disconnects; when
     * no untried real-pinged server remains it refreshes the list and
     * tries again after a backoff, staying in RETRYING (never FAILED).
     * Servers that failed tunnel verification within the last 6 hours are
     * excluded. Shows a brief notice of the switch. In MANUAL mode the
     * user's pick is never silently replaced (v1.1.5 §3): a drop ends the
     * session with the precise reason and a return-to-auto offer instead.
     */
    private fun attemptAutoFailover() {
        val app = getApplication<Application>()
        if (_uiState.value.connectMode == Vpn5gConnectMode.MANUAL) {
            autoFailoverPending = false
            val reason = app.getString(R.string.vpn5g_manual_dropped)
            _uiState.update {
                it.copy(
                    connectState = Vpn5gAutoConnect.transition(
                        it.connectState, Vpn5gConnectEvent.GIVE_UP
                    ),
                    lastError = reason,
                    manualServerFailed = Vpn5gManualFailure(manualServerName(), reason),
                )
            }
            return
        }
        val droppedGuid = MmkvManager.getSelectServer()
        val failed = Vpn5gFailedServers.prune(
            Vpn5gFailedServers.load(), System.currentTimeMillis()
        )
        // v1.1.29: one shared pick with relaxation tiers
        // (Vpn5gFailoverPick) — standby queue first, then the
        // tier-pool ordering (real-pinged first, health-adjusted
        // ping), relaxing ping/failed filters tier by tier so the
        // FREE pool can never be filtered into a dead end. A
        // candidate whose stored profile no longer decodes (stale
        // guid from before the GUID-stability fix) is skipped, not
        // started — starting it only produced «کانفیگ معتبر نیست».
        val excluding = buildSet {
            if (droppedGuid != null) add(droppedGuid)
            addAll(triedGuids)
        }
        val ranked = Vpn5gFailoverPick.ranked(
            servers = _uiState.value.countries.flatMap { it.servers },
            excluding = excluding,
            failedGuids = failed.keys,
            standbyQueue = standbyQueue,
            healthScores = Vpn5gHealthScore.currentScores(),
            // v1.1.34: Instagram Safe Mode pin — with a country
            // locked, the failover pool is that country only; an
            // exhausted pinned country lands in the empty-pool
            // retry loop below instead of switching country.
            pinnedCountry = igPinnedCountry(),
        ).filter { MmkvManager.decodeServerConfig(it.guid) != null }
        val next = ranked.firstOrNull { it.country != droppedCountry }
            ?: ranked.firstOrNull()
        if (next == null) {
            // v1.1.29 (never give up while the switch is ON): an
            // empty pool means the network (or the sources) is
            // dead, not just a bad server — but the session must
            // not strand on «در حال تغییر سرور...». Stay in
            // RETRYING and keep refreshing at growing backoff
            // (first retry fast with a real-probe-skipped list)
            // until a candidate appears or the user disconnects.
            // (Before 1.1.29 three 60 s rounds ended in FAILED /
            // bounded reconnect and the session sat dead.)
            dropFailoverRounds++
            autoFailoverPending = true
            // v1.1.34 (Instagram Safe Mode): with a country locked
            // the empty pool means "no server in the pinned
            // country right now" — say so plainly while the loop
            // keeps retrying inside the country.
            val igPinned = igPinnedCountry()
            _uiState.update {
                it.copy(
                    connectState = Vpn5gConnectState.RETRYING,
                    autoFailoverNotice = if (igPinned != null) {
                        app.getString(
                            R.string.vpn5g_ig_safe_retrying,
                            igPinnedCountryLabel(igPinned),
                        )
                    } else {
                        app.getString(R.string.vpn5g_refreshing_servers)
                    },
                )
            }
            val round = dropFailoverRounds - 1
            autoFailoverJob?.cancel()
            autoFailoverJob = viewModelScope.launch(Dispatchers.IO) {
                delay(Vpn5gAutoConnect.failoverRetryBackoffMs(round))
                if (!isActive || userStopRequested || suppressAutoFailover) return@launch
                runCatching {
                    Vpn5gSync.refresh(
                        getApplication<Application>(),
                        // First retry: fast list now, real-probe in
                        // the background warm pool. Later rounds run
                        // the full probe.
                        skipRealProbe = round == 0,
                    )
                }
                if (!isActive || userStopRequested || suppressAutoFailover) return@launch
                val countries = Vpn5gSync.loadGroupedServers(forceFreeTier = tamperDetected)
                _uiState.update {
                    it.copy(
                        countries = Vpn5gCountryGroups.mergeEnrichment(
                            it.countries, countries
                        )
                    )
                }
                if (!isActive || userStopRequested || suppressAutoFailover) return@launch
                attemptAutoFailover()
            }
            return
        }
        autoFailoverAttempts++
        // A target was found: the empty-pool rounds reset (v1.1.11).
        dropFailoverRounds = 0
        // v1.1.7: the counter is a session diagnostic now (the chain has
        // no attempt cap); logging it keeps the field read, not write-only.
        LogUtil.i(AppConfig.TAG, "Vpn5gHomeViewModel: drop failover #$autoFailoverAttempts")
        autoFailoverPending = true
        failoverTargetName = displayCountryName(
            next,
            app.getString(R.string.vpn5g_country_unknown),
        )
        if (droppedGuid != null) triedGuids += droppedGuid
        resetForFailover()
        suppressAutoFailover = true
        _uiState.update {
            it.copy(
                connectState = Vpn5gAutoConnect.transition(
                    it.connectState, Vpn5gConnectEvent.RESTARTING
                ),
                autoFailoverNotice = app.getString(
                    R.string.vpn5g_autofailover_switching,
                    displayCountryName(
                        next,
                        app.getString(R.string.vpn5g_country_unknown),
                    ),
                ),
            )
        }
        // v1.1.29: persist the pending target BEFORE the emit — if
        // the SharedFlow event is lost (Activity gone) or the
        // process dies, the pending guid lets the next launch /
        // drop check resume this failover instead of stranding.
        Vpn5gDaemonHeartbeat.writePendingFailoverGuid(next.guid)
        viewModelScope.launch { _failoverEvent.emit(next.guid) }
    }

    /**
     * Post-connect verification loop (v1.1.4 §1, v1.1.5 §2 root fix).
     * After the daemon reports running, the exit IP is fetched through
     * the tunnel and compared with the baseline: a failed fetch or an
     * unchanged exit IP means the server does not tunnel.
     *
     * Root fix for the 1.1.4 failover: starting a new server while the old
     * core is still running does NOT switch servers — CoreServiceManager
     * refuses a second core (`startCoreLoop` returns false while running)
     * and CoreVpnService then stops the service entirely. So a failover
     * never starts the next server directly; it asks the Activity for a
     * clean restart-or-start (the daemon's MSG_STATE_RESTART path stops
     * the old core first, waits, then starts the next server — exactly
     * one active core, no stale TUN or sockets). This job waits for that
     * stop/start cycle instead of dying on it, and the 6-hour failed
     * store keeps the dead server out of the picker.
     *
     * In MANUAL mode a failed manual server is never silently replaced:
     * the chain stops with the precise reason and offers a return to
     * auto. A server that fails verification is never left showing
     * "connected".
     */
    private fun startTunnelVerification() {
        verifyJob?.cancel()
        verifyJob = viewModelScope.launch(Dispatchers.IO) {
            try {
            // v1.1.7: the chain has NO attempt cap — it keeps trying the
            // next pinged free server until one VERIFIES as a real tunnel
            // or the user disconnects (Aref: "تا زمانی که وصل نشده
            // کانفینگ اتومات تمام نشود"). verifyAttempts is a session
            // diagnostic counter only; the chain is bounded sanely by the
            // candidate list (one pass, then a re-refresh) and by
            // per-attempt timeouts, the 6h failed store and the 30-minute
            // session timer — never by a count.
            while (isActive) {
                // v1.1.29: the first attempt keeps the 1.5 s core
                // warm-up; failover attempts (a server already
                // tried) go almost immediately — the restart wait
                // below already proves the new core is up.
                delay(if (triedGuids.isEmpty()) 1_500L else 300L)
                if (!_uiState.value.isRunning) return@launch
                val guid = MmkvManager.getSelectServer() ?: return@launch
                _uiState.update {
                    it.copy(
                        connectState = Vpn5gAutoConnect.transition(
                            it.connectState, Vpn5gConnectEvent.TUNNEL_READY
                        ),
                        tunnelState = Vpn5gTunnelState.VERIFYING,
                        tunnelMessage = null,
                    )
                }
                // v1.1.24 (fast serial failover): the first three
                // attempts get a short verify budget so a dead
                // server is rejected fast and the next ranked
                // candidate starts sooner; later attempts keep the
                // full budget. The single Xray core cannot run two
                // tunnels at once, so this short-timeout serial
                // order over the health-ranked list is the honest
                // equivalent of parallel attempts.
                var result = Vpn5gTunnelCheck.verify(
                    baselineIp,
                    Vpn5gAutoConnect.verifyTimeoutMsForAttempt(triedGuids.size),
                )
                // v1.1.41 (item 6, governing rule): a failed probe
                // does not prove a dead tunnel — if the daemon is
                // passing real traffic right now, the tunnel is
                // alive and the probe was the thing that failed.
                // Re-verify once instead of dropping a working
                // server and blacklisting it for 6h.
                if (result.verdict != Vpn5gTunnelCheck.Verdict.VERIFIED &&
                    Vpn5gDaemonHeartbeat.isTrafficFresh()
                ) {
                    LogUtil.i(
                        AppConfig.TAG,
                        "Vpn5gHomeViewModel: tunnel verify failed but traffic is flowing; re-verifying once",
                    )
                    result = Vpn5gTunnelCheck.verify(
                        baselineIp,
                        Vpn5gAutoConnect.verifyTimeoutMsForAttempt(triedGuids.size),
                    )
                }
                when (result.verdict) {
                    Vpn5gTunnelCheck.Verdict.VERIFIED -> {
                        // v1.1.14: this server proved itself on the
                        // CURRENT operator — record it in the
                        // operator's own history so the auto pick
                        // prefers it next time on this operator.
                        // v1.1.24: also record the health-score
                        // success, so the picker prefers proven
                        // servers next time.
                        runCatching {
                            val operatorKey = Vpn5gOperator.currentKey()
                            val profile = MmkvManager.decodeServerConfig(guid)
                            if (profile != null) {
                                val key = Vpn5gServerValidator.dedupeKey(profile)
                                if (operatorKey != null) {
                                    Vpn5gOperator.recordVerified(operatorKey, key)
                                }
                                Vpn5gHealthScore.recordOutcome(key, success = true)
                            }
                        }
                        val flag = result.exitIp?.let { ip ->
                            Vpn5gGeoIp.countryForIp(getApplication(), ip).flag
                        }.orEmpty()
                        Vpn5gSounds.playConnected()
                        ticksSinceReverify = 0
                        // v1.1.29: the failover (if any) landed —
                        // the pending target is no longer pending.
                        Vpn5gDaemonHeartbeat.clearPendingFailoverGuid()
                        _uiState.update {
                            it.copy(
                                connectState = Vpn5gAutoConnect.transition(
                                    it.connectState, Vpn5gConnectEvent.VERIFIED
                                ),
                                tunnelState = Vpn5gTunnelState.VERIFIED,
                                tunnelMessage = null,
                                verifiedExitIp = result.exitIp,
                                verifiedExitFlag = flag,
                                // v1.1.33: the first manual activation
                                // is done — the connecting video must
                                // not reappear on a later auto switch.
                                connectVideoArmed = false,
                            )
                        }
                        return@launch
                    }
                    // UNKNOWN is a failure, not a success: the check could
                    // not prove traffic flows through the tunnel, so the
                    // next server is tried. "Connected" is never shown on
                    // an unproven tunnel (v1.1.4 §1).
                    Vpn5gTunnelCheck.Verdict.FAILED,
                    Vpn5gTunnelCheck.Verdict.UNKNOWN -> {
                        verifyAttempts++
                        // v1.1.7: the counter is a session diagnostic now
                        // (the chain has no attempt cap); logging it keeps
                        // the field read, not write-only.
                        LogUtil.i(
                            AppConfig.TAG,
                            "Vpn5gHomeViewModel: tunnel verify failed " +
                                "(attempt #$verifyAttempts)",
                        )
                        triedGuids += guid
                        // v1.1.24: record the health-score failure —
                        // this server sinks in the ranking even after
                        // the 6h exclusion expires.
                        runCatching {
                            MmkvManager.decodeServerConfig(guid)?.let { profile ->
                                Vpn5gHealthScore.recordOutcome(
                                    Vpn5gServerValidator.dedupeKey(profile),
                                    success = false,
                                )
                            }
                        }
                        // Keep a dead server out of the auto picker for 6h.
                        val failed = Vpn5gFailedServers.prune(
                            Vpn5gFailedServers.load(), System.currentTimeMillis()
                        )
                        Vpn5gFailedServers.save(
                            Vpn5gFailedServers.mark(
                                failed, guid, System.currentTimeMillis()
                            )
                        )
                        val failedReason = when (result.verdict) {
                            Vpn5gTunnelCheck.Verdict.UNKNOWN ->
                                getApplication<Application>()
                                    .getString(R.string.vpn5g_tunnel_unknown)
                            else ->
                                getApplication<Application>()
                                    .getString(R.string.vpn5g_tunnel_failed)
                        }
                        // Manual pick failed: stop here with the precise
                        // reason and a return-to-auto offer — never switch
                        // silently to another server (v1.1.5 §3).
                        if (_uiState.value.connectMode == Vpn5gConnectMode.MANUAL &&
                            guid == _uiState.value.manualGuid
                        ) {
                            tunnelFailedStop = true
                            LauncherManager.stopService(getApplication())
                            Vpn5gSounds.playError()
                            _uiState.update {
                                it.copy(
                                    connectState = Vpn5gAutoConnect.transition(
                                        it.connectState, Vpn5gConnectEvent.GIVE_UP
                                    ),
                                    tunnelState = Vpn5gTunnelState.FAILED,
                                    tunnelMessage = failedReason,
                                    lastError = failedReason,
                                    manualServerFailed = Vpn5gManualFailure(
                                        manualServerName(guid), failedReason
                                    ),
                                )
                            }
                            return@launch
                        }
                        // v1.1.29: a daemon failover is already in
                        // flight — the daemon owns the pick and the
                        // restart; this loop only re-verifies
                        // whatever the daemon lands on. Emitting a
                        // competing UI failover here would fight it.
                        if (Vpn5gDaemonHeartbeat.isFailoverFresh()) {
                            delay(2_000L)
                            continue
                        }
                        val failedCountry = _uiState.value.countries
                            .flatMap { it.servers }
                            .firstOrNull { it.guid == guid }?.country
                        var next = nextBestServer(
                            excluding = triedGuids,
                            differentCountryThan = failedCountry,
                        )
                        if (next == null) {
                            // v1.1.7: the pinged free list is exhausted —
                            // the chain does NOT give up. Refresh the list
                            // (new servers, fresh pings, fresh real-ping
                            // probe) and keep going; the 6h failed store
                            // keeps the dead servers out, so a refresh can
                            // only add servers that were not tried. If the
                            // refresh yields no untried candidate either,
                            // wait with backoff in RETRYING and refresh
                            // again — never a FAILED state while the user
                            // has not disconnected.
                            // v1.1.29: the first refresh is fast
                            // (real-probe skipped, list shows at once)
                            // and the backoff grows 10 s → 30 s → 60 s
                            // instead of a flat 60 s.
                            _uiState.update {
                                it.copy(
                                    connectState = Vpn5gConnectState.RETRYING,
                                    tunnelState = Vpn5gTunnelState.SWITCHING,
                                    tunnelMessage = getApplication<Application>()
                                        .getString(R.string.vpn5g_refreshing_servers),
                                )
                            }
                            var refreshRound = 0
                            while (isActive && next == null) {
                                runCatching {
                                    Vpn5gSync.refresh(
                                        getApplication<Application>(),
                                        skipRealProbe = refreshRound == 0,
                                    )
                                }
                                _uiState.update {
                                    it.copy(
                                        countries = Vpn5gCountryGroups.mergeEnrichment(
                                            it.countries,
                                            Vpn5gSync.loadGroupedServers(
                                                forceFreeTier = tamperDetected
                                            ),
                                        )
                                    )
                                }
                                next = nextBestServer(
                                    excluding = triedGuids,
                                    differentCountryThan = failedCountry,
                                )
                                if (next == null) {
                                    if (!_uiState.value.isRunning) return@launch
                                    delay(Vpn5gAutoConnect.failoverRetryBackoffMs(refreshRound))
                                    refreshRound++
                                }
                            }
                        }
                        var target = next ?: return@launch
                        // v1.1.29 (never give up while the switch is
                        // ON): a restart that does not come back is
                        // no longer terminal. The target is marked
                        // tried/failed, the next candidate is picked
                        // (refreshing the list when none is left),
                        // and the restart is re-emitted — the old
                        // GIVE_UP here was one of the paths that
                        // stranded sessions on «در حال تغییر سرور...».
                        var restartRound = 0
                        while (isActive) {
                            if (userStopRequested) return@launch
                            _uiState.update {
                                it.copy(
                                    connectState = Vpn5gAutoConnect.transition(
                                        it.connectState, Vpn5gConnectEvent.SWITCHING
                                    ),
                                    tunnelState = Vpn5gTunnelState.SWITCHING,
                                    tunnelMessage = getApplication<Application>()
                                        .getString(R.string.vpn5g_tunnel_failed_retry),
                                )
                            }
                            // The restart below is intentional: do not let the
                            // drop detector treat it as an unexpected disconnect,
                            // and do not let the daemon stop cancel this job —
                            // the job waits for the restart to come back with
                            // the next server.
                            suppressAutoFailover = true
                            failoverRestartInProgress = true
                            Vpn5gDaemonHeartbeat.writePendingFailoverGuid(target.guid)
                            _failoverEvent.emit(target.guid)
                            // Switch immediately: wait only until the restart
                            // actually happens (service stops, then runs again
                            // with the new server), in short polls — not a
                            // fixed multi-second sleep. The next attempt must
                            // start fast.
                            val stopDeadline = System.currentTimeMillis() + 5_000L
                            while (isActive && _uiState.value.isRunning &&
                                System.currentTimeMillis() < stopDeadline
                            ) {
                                delay(200L)
                            }
                            val startDeadline = System.currentTimeMillis() + 10_000L
                            while (isActive && !_uiState.value.isRunning &&
                                System.currentTimeMillis() < startDeadline
                            ) {
                                delay(200L)
                            }
                            failoverRestartInProgress = false
                            if (_uiState.value.isRunning) break
                            if (userStopRequested) return@launch
                            LogUtil.i(
                                AppConfig.TAG,
                                "Vpn5gHomeViewModel: failover restart did not come back; retrying with next candidate",
                            )
                            triedGuids += target.guid
                            val failedNow = Vpn5gFailedServers.prune(
                                Vpn5gFailedServers.load(), System.currentTimeMillis()
                            )
                            Vpn5gFailedServers.save(
                                Vpn5gFailedServers.mark(
                                    failedNow, target.guid, System.currentTimeMillis()
                                )
                            )
                            var following = nextBestServer(
                                excluding = triedGuids,
                                differentCountryThan = failedCountry,
                            )
                            if (following == null) {
                                delay(Vpn5gAutoConnect.failoverRetryBackoffMs(restartRound))
                                restartRound++
                                if (userStopRequested) return@launch
                                runCatching {
                                    Vpn5gSync.refresh(
                                        getApplication<Application>(),
                                        skipRealProbe = restartRound <= 1,
                                    )
                                }
                                _uiState.update {
                                    it.copy(
                                        countries = Vpn5gCountryGroups.mergeEnrichment(
                                            it.countries,
                                            Vpn5gSync.loadGroupedServers(
                                                forceFreeTier = tamperDetected
                                            ),
                                        )
                                    )
                                }
                                following = nextBestServer(
                                    excluding = triedGuids,
                                    differentCountryThan = failedCountry,
                                )
                            }
                            if (following != null) target = following
                        }
                    }
                }
            }
            } finally {
                failoverRestartInProgress = false
            }
        }
    }

    /**
     * Next best server for a failover/switch (v1.1.7; shared pick
     * v1.1.29): delegates to [Vpn5gFailoverPick] — standby queue
     * first, then tier-pool ordering (real-pinged first,
     * health-adjusted ping), relaxing ping/failed filters tier by
     * tier so the pool can never be filtered into a dead end.
     * Prefers a DIFFERENT country than [differentCountryThan].
     * Candidates whose stored profile no longer decodes are
     * skipped (a stale guid must never be started).
     */
    private fun nextBestServer(
        excluding: Set<String>,
        differentCountryThan: String? = null,
    ): Vpn5gServerUi? {
        val failed = Vpn5gFailedServers.prune(
            Vpn5gFailedServers.load(), System.currentTimeMillis()
        )
        val ranked = Vpn5gFailoverPick.ranked(
            servers = _uiState.value.countries.flatMap { it.servers },
            excluding = excluding,
            failedGuids = failed.keys,
            standbyQueue = standbyQueue,
            healthScores = Vpn5gHealthScore.currentScores(),
            // v1.1.34: Instagram Safe Mode pin (null = mode off).
            pinnedCountry = igPinnedCountry(),
        ).filter { MmkvManager.decodeServerConfig(it.guid) != null }
        if (differentCountryThan.isNullOrBlank()) return ranked.firstOrNull()
        return ranked.firstOrNull { it.country != differentCountryThan }
            ?: ranked.firstOrNull()
    }

    /**
     * Periodic tunnel re-verification while connected (v1.1.4 §7). A failed
     * re-check drops the connection so the drop detector can fail over to
     * another server; a dead tunnel is never left showing "connected".
     */
    private fun reverifyTunnel() {
        // v1.1.29: while the daemon heartbeat is fresh the daemon
        // owns drop detection — a UI re-verify failure must not
        // stop a daemon-managed session out from under its
        // failover. The 60 s re-verify stays as the backup for a
        // dead daemon.
        if (Vpn5gDaemonHeartbeat.isHeartbeatFresh()) return
        reverifyJob?.cancel()
        reverifyJob = viewModelScope.launch(Dispatchers.IO) {
            if (!_uiState.value.isRunning ||
                _uiState.value.connectState != Vpn5gConnectState.CONNECTED
            ) {
                return@launch
            }
            val result = Vpn5gTunnelCheck.verify(baselineIp)
            if (result.verdict == Vpn5gTunnelCheck.Verdict.VERIFIED) return@launch
            if (!_uiState.value.isRunning ||
                _uiState.value.connectState != Vpn5gConnectState.CONNECTED
            ) {
                return@launch
            }
            LogUtil.i(
                AppConfig.TAG,
                "Vpn5gHomeViewModel: periodic re-verify failed; dropping",
            )
            _uiState.update {
                it.copy(
                    connectState = Vpn5gAutoConnect.transition(
                        it.connectState, Vpn5gConnectEvent.VERIFY_FAILED
                    ),
                )
            }
            LauncherManager.stopService(getApplication())
        }
    }

    /**
     * One light watchdog probe (v1.1.11; fast detection v1.1.29):
     * a single exit-IP fetch through the tunnel, fed into the
     * leaky-bucket score ([Vpn5gWatchdogScore]). On the first
     * failure a confirm probe runs after
     * [WATCHDOG_CONFIRM_DELAY_MS] instead of waiting for the next
     * tick; at the drop score the tunnel drops so the drop
     * detector can fail over. This UI watchdog is the BACKUP —
     * while the daemon heartbeat is fresh the daemon owns drop
     * detection (it survives screen-off and UI death) and this
     * probe stands down. Never runs while a verification or a
     * failover restart is in flight, and never overlaps itself.
     */
    private fun runWatchdogProbe() {
        if (watchdogJob?.isActive == true) return
        if (verifyJob?.isActive == true || reverifyJob?.isActive == true) return
        if (failoverRestartInProgress) return
        // v1.1.29: the daemon watchdog is authoritative while its
        // heartbeat is fresh — two detectors dropping the same
        // tunnel would fight over the failover.
        if (Vpn5gDaemonHeartbeat.isHeartbeatFresh()) {
            watchdogScore = 0.0
            return
        }
        watchdogJob = viewModelScope.launch(Dispatchers.IO) {
            if (!_uiState.value.isRunning ||
                _uiState.value.connectState != Vpn5gConnectState.CONNECTED
            ) {
                return@launch
            }
            val result = Vpn5gTunnelCheck.probeOnce(baselineIp)
            if (!_uiState.value.isRunning ||
                _uiState.value.connectState != Vpn5gConnectState.CONNECTED
            ) {
                return@launch
            }
            // v1.1.41 (item 6, governing rule): the score is
            // traffic-aware — any real traffic through the tunnel
            // resets it to 0, whatever the probe said. A probe
            // failure only accumulates while the tunnel carries
            // nothing.
            watchdogScore = Vpn5gWatchdogScore.nextScore(
                watchdogScore, result.verdict,
                Vpn5gDaemonHeartbeat.isTrafficFresh()
            )
            if (Vpn5gWatchdogScore.needsConfirm(watchdogScore)) {
                delay(WATCHDOG_CONFIRM_DELAY_MS)
                if (!_uiState.value.isRunning ||
                    _uiState.value.connectState != Vpn5gConnectState.CONNECTED
                ) {
                    return@launch
                }
                val confirm = Vpn5gTunnelCheck.probeOnce(baselineIp)
                watchdogScore = Vpn5gWatchdogScore.nextScore(
                    watchdogScore, confirm.verdict,
                    Vpn5gDaemonHeartbeat.isTrafficFresh()
                )
            }
            if (Vpn5gTunnelLiveness.shouldDrop(
                    watchdogScore, Vpn5gDaemonHeartbeat.isTrafficFresh()
                )
            ) {
                watchdogScore = 0.0
                LogUtil.i(
                    AppConfig.TAG,
                    "Vpn5gHomeViewModel: watchdog score reached drop threshold; dropping",
                )
                _uiState.update {
                    it.copy(
                        connectState = Vpn5gAutoConnect.transition(
                            it.connectState, Vpn5gConnectEvent.VERIFY_FAILED
                        ),
                    )
                }
                LauncherManager.stopService(getApplication())
            }
        }
    }

    private fun refreshSelection() {
        val selected = MmkvManager.getSelectServer()
        val server = selected?.let { guid ->
            _uiState.value.countries.flatMap { it.servers }.firstOrNull { it.guid == guid }
        }
        val ping = selected?.let {
            MmkvManager.decodeServerAffiliationInfo(it)?.testDelayMillis ?: 0L
        } ?: 0L
        _uiState.update {
            it.copy(
                selectedGuid = selected,
                // Never the config remark: flag + country name only.
                currentServerName = server?.let {
                    displayCountryName(
                        it,
                        getApplication<Application>().getString(R.string.vpn5g_country_unknown),
                    )
                },
                currentServerFlag = server?.flag.orEmpty(),
                currentServerProtocol = server?.protocol.orEmpty(),
                currentPingMillis = ping,
                currentHasRealPing = server?.hasRealPing ?: false,
            )
        }
    }

    class Factory(private val application: Application) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(Vpn5gHomeViewModel::class.java)) {
                return Vpn5gHomeViewModel(application) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}

/**
 * VPN5G IRBOT launcher activity. Owns the VPN-permission flow (mirrors
 * MainActivity.requestServiceStart) and deep-link/file imports; all state
 * lives in [Vpn5gHomeViewModel].
 */
class Vpn5gMainActivity : HelperBaseComponentActivity() {

    private val viewModel: Vpn5gHomeViewModel by viewModels {
        Vpn5gHomeViewModel.Factory(application)
    }

    private var pendingGuid: String? = null

    /** Last toggle tap, monotonic ms (v1.1.42, item 5): toggle debounce. */
    private var lastToggleMs: Long = 0L

    /**
     * Connect action waiting for the interstitial to finish (v1.1.15):
     * set by [requestUserConnect] when the forced ad shows; run only
     * after the full view ([Vpn5gHomeViewModel.completeInterstitialAd]),
     * dropped on an incomplete view.
     */
    private var pendingConnectAction: (() -> Unit)? = null

    /** APK waiting for the "install unknown apps" grant (Android 8+). */
    private var pendingInstallFile: File? = null

    /**
     * Parsed password-recovery deep link (v1.1.8), waiting to be
     * consumed by the auth screen. Set by [handleDeepLink] when the
     * user returns from the emailed recovery link
     * (`vpn5g://auth/callback`, type=recovery); cleared once the
     * auth screen has opened the new-password form for it.
     */
    private val recoveryLinkFlow = MutableStateFlow<Vpn5gRecoveryLink.Parsed?>(null)

    private val requestVpnPermission =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            if (it.resultCode == RESULT_OK) {
                pendingGuid?.let { startV2Ray(it) }
            }
            pendingGuid = null
        }

    private val requestInstallPermission =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            if (packageManager.canRequestPackageInstalls()) {
                pendingInstallFile?.let { installApk(it) }
            }
            // Still ungranted: the user declined in settings; the update
            // card stays and the user can tap the button again.
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        checkAndRequestPermission(PermissionType.POST_NOTIFICATIONS) {}
        handleDeepLink(intent)
        // v1.1.15 (forced ad): closing the interstitial early is an
        // INCOMPLETE view — the connection must NOT start. The system
        // Back press while an ad is on screen cancels the ad (and the
        // pending connect) instead of leaving the app.
        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    if (viewModel.uiState.value.interstitialAd != null) {
                        pendingConnectAction = null
                        viewModel.cancelInterstitialAd()
                    } else {
                        isEnabled = false
                        onBackPressedDispatcher.onBackPressed()
                    }
                }
            },
        )
    }

    override fun onResume() {
        super.onResume()
        // Re-read the daemon state when returning to the foreground
        // (v1.1.4 §7): a state change while the app was backgrounded
        // must not leave a stale home screen.
        viewModel.refreshDaemonState()
        // v1.1.29: another VPN may have been started while we were
        // backgrounded — re-check so the Home notice is current.
        viewModel.checkOtherVpn()
        // v1.1.36 (item 8c): the Always-on row is re-read here too,
        // so it is current after the user toggles it in Settings.
        viewModel.refreshAlwaysOnVpnStatus()
        // v1.1.40: the connection-guard row is re-read here too, so
        // it disappears as soon as the user grants the setting.
        viewModel.refreshConnectionGuard()
        // v1.1.22 (fix #4): the subscription status and the locks must
        // never be stale after a return to the app — refresh them
        // (debounced inside; the server row is best-effort).
        viewModel.refreshSubscriptionAndLocks()
        // v1.1.26 (contract v1): app_config.json is also re-read on
        // every return to the foreground, so bot-published settings
        // and remote commands land without waiting for the ticker.
        viewModel.refreshConfig()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleDeepLink(intent)
    }

    /**
     * Fires the system package installer for a downloaded APK. Stock
     * Android never allows a fully silent install: the user confirms once
     * in the system UI. When the "install unknown apps" grant is missing
     * (Android 8+), the user is sent to this app's settings page first
     * and the install is retried when they return.
     */
    private fun installApk(file: File) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            !packageManager.canRequestPackageInstalls()
        ) {
            pendingInstallFile = file
            requestInstallPermission.launch(
                Intent(
                    Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:$packageName"),
                ),
            )
            return
        }
        pendingInstallFile = null
        val uri = FileProvider.getUriForFile(this, "$packageName.cache", file)
        val intent = Intent(Intent.ACTION_VIEW)
            .setDataAndType(uri, "application/vnd.android.package-archive")
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
        startActivity(intent)
    }

    @Composable
    override fun ScreenContent() {
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()
        var destination by remember { mutableStateOf(Vpn5gDestination.HOME) }
        var lockedCountry by remember { mutableStateOf<String?>(null) }
        // Gift-code deep entry (v1.1.15, C): the ALL-tab gift button
        // bumps this counter and opens Premium; Premium expands its
        // gift section when the counter changes.
        var giftCodeRequest by remember { mutableStateOf(0) }

        // Password-recovery deep link (v1.1.8): when the user returns
        // from the emailed link, open the auth screen; the screen
        // consumes the token exactly once and opens the new-password
        // form for it.
        val recoveryLink by recoveryLinkFlow.collectAsStateWithLifecycle()
        LaunchedEffect(recoveryLink) {
            if (recoveryLink != null) destination = Vpn5gDestination.AUTH
        }

        // Tunnel failover: the ViewModel asks for the next server; the
        // Activity restarts the daemon cleanly onto it (v1.1.5 §2 root
        // fix). A plain start while the old core is still running does
        // NOT switch servers — it stops the service — so the failover
        // goes through the daemon's restart path (stop, wait, start with
        // the new select server), falling back to the permission-aware
        // start when the daemon is already stopped.
        // v1.1.16 (crash fix): a throw inside a collect lambda used
        // to kill the app — the LaunchedEffect coroutine has no
        // handler. Each event body is guarded now; a failed start is
        // logged and the collector keeps running.
        LaunchedEffect(Unit) {
            viewModel.failoverEvent.collect { guid ->
                // v1.1.41 (item 7): an emit from before a manual
                // disconnect must never land after it — the
                // disconnect wins over any in-flight failover.
                if (!Vpn5gConnectionPersistence.isPersistentConnection()) {
                    LogUtil.i(
                        AppConfig.TAG,
                        "Vpn5gMainActivity: failover event dropped — no persistent session",
                    )
                    return@collect
                }
                runCatching { requestServiceRestartOrStart(guid) }
                    .onFailure {
                        LogUtil.e(AppConfig.TAG, "Vpn5gMainActivity: failover start failed", it)
                    }
            }
        }

        // One-button connect: the ViewModel picked a server after the
        // internet check; the Activity performs the permission-aware start.
        LaunchedEffect(Unit) {
            viewModel.connectEvent.collect { guid ->
                // v1.1.42 (item 5): an emit from before a manual
                // disconnect must never land after it — the disconnect
                // wins over any in-flight connect. The exact mirror of
                // the 1.1.41 failover guard above.
                if (!Vpn5gConnectionPersistence.isPersistentConnection()) {
                    LogUtil.i(
                        AppConfig.TAG,
                        "Vpn5gMainActivity: connect event dropped — no persistent session",
                    )
                    return@collect
                }
                runCatching { requestServiceStart(guid) }
                    .onFailure {
                        LogUtil.e(AppConfig.TAG, "Vpn5gMainActivity: connect start failed", it)
                    }
            }
        }

        // App update: the ViewModel asks for the installer once the APK
        // has downloaded; the Activity owns the install intent + grant flow.
        LaunchedEffect(Unit) {
            viewModel.updateInstallEvent.collect { file ->
                runCatching { installApk(file) }
                    .onFailure {
                        LogUtil.e(AppConfig.TAG, "Vpn5gMainActivity: update install failed", it)
                    }
            }
        }

        // Battery-optimization exemption (v1.1.12): asked once, on the
        // first connect; the system dialog explains itself.
        LaunchedEffect(Unit) {
            viewModel.batteryOptEvent.collect {
                runCatching {
                    startActivity(
                        Vpn5gBatteryOptimization.exemptionIntent(this@Vpn5gMainActivity)
                    )
                }
            }
        }

        // v1.1.25: the phone-state permission request was REMOVED
        // (Aref: no Phone permission). The operator label degrades
        // to "mobile" without it (Vpn5gOperator try/catch). Only the
        // notification permission is requested here now.
        LaunchedEffect(Unit) {
            checkAndRequestPermission(PermissionType.POST_NOTIFICATIONS) {}
        }

        // Bot→app sync (v1.1.14): entering Premium re-fetches ONLY
        // app_config.json, so bot-side plan/price/announcement/code
        // changes show without an app update.
        // v1.1.16 (login without restart): leaving the AUTH screen
        // re-reads the session + subscription at once, so a successful
        // login applies immediately — no app restart.
        var previousDestination by remember { mutableStateOf(destination) }
        LaunchedEffect(destination) {
            if (destination == Vpn5gDestination.PREMIUM) viewModel.refreshConfig()
            if (previousDestination == Vpn5gDestination.AUTH &&
                destination != Vpn5gDestination.AUTH
            ) {
                viewModel.refreshAuthState()
            }
            previousDestination = destination
        }

        // Exit confirmation state (v1.1.29; hoisted in v1.1.32 so the
        // startup screen below can ask the same question — Back on
        // the entry screen used to leave the app silently).
        var showExitDialog by remember { mutableStateOf(false) }

        // First-launch language picker (v1.1.41, item 11a): on
        // first startup the user picks the language FIRST; only
        // then does the app open, in that language. The pick is
        // remembered, so this shows once.
        if (uiState.showLanguagePicker) {
            Vpn5gLanguagePickerScreen(
                onLanguageChosen = { code -> viewModel.chooseLanguage(code) },
            )
            return
        }

        // Startup sync screen (v1.1.14): real 0→100% server-update
        // progress — it REPLACES the old fixed 3-second splash, it does
        // not add a second wait on top. The home opens when the sync
        // reaches 100% AND at least one server is available; an empty
        // sync shows a retry state instead of hanging.
        if (!uiState.startupDone) {
            // v1.1.32 (Back audit): this screen is the root while it
            // shows, so Back asks «از برنامه خارج می‌شوید؟» here too.
            androidx.activity.compose.BackHandler {
                showExitDialog = true
            }
            Vpn5gStartupScreen(
                progress = uiState.startupProgress,
                isError = uiState.startupError,
                onRetry = { viewModel.retryStartupSync() },
            )
            if (showExitDialog) {
                Vpn5gExitDialog(
                    onDismiss = { showExitDialog = false },
                    onConfirm = {
                        showExitDialog = false
                        viewModel.userDisconnect()
                        LauncherManager.stopService(this@Vpn5gMainActivity)
                        finishAffinity()
                    },
                )
            }
            return
        }

        // Forced interstitial (v1.1.15): the full-screen ad replaces the
        // home until the countdown completes; the pending connect runs
        // only after the full view, never on an early close.
        uiState.interstitialAd?.let { ad ->
            Vpn5gInterstitialAdScreen(
                ad = ad,
                onAdClick = { url ->
                    viewModel.clickInterstitialAd(url)
                    Utils.openUri(this@Vpn5gMainActivity, url)
                },
                onComplete = {
                    val action = pendingConnectAction
                    pendingConnectAction = null
                    viewModel.completeInterstitialAd()
                    action?.invoke()
                },
                onIncomplete = {
                    pendingConnectAction = null
                    viewModel.cancelInterstitialAd()
                },
            )
            return
        }

        // App announcement (v1.1.42, item 7): a centered overlay over ALL
        // content — the old inline card sat at the bottom of the home
        // list. The dialog shows until dismissed (same dismiss wiring
        // as the card); the forced interstitial above still wins when
        // it is showing, so the ad contract is untouched.
        uiState.announcement?.let { announcement ->
            Vpn5gAnnouncementDialog(
                announcement = announcement,
                onDismiss = { viewModel.dismissAnnouncement() },
                onOpenUrl = { url -> Utils.openUri(this@Vpn5gMainActivity, url) },
            )
        }

        // Hamburger drawer (v1.1.21, Lantern): the drawer holds the
        // settings that used to live only in Me — upgrade, login, VPN
        // settings (routing + per-app bypass), usage, language,
        // appearance, support, about. Closing is a suspend call, so
        // navigation fires at once and the drawer animates shut behind.
        val drawerState = rememberDrawerState(DrawerValue.Closed)
        val drawerScope = rememberCoroutineScope()
        val closeDrawerAndNavigate: (Vpn5gDestination) -> Unit = { dest ->
            drawerScope.launch { drawerState.close() }
            destination = dest
        }
        var showBellAnnouncement by remember { mutableStateOf(false) }

        // System Back (v1.1.29, Aref's order): inside the app Back
        // walks back one step (drawer closes; sub-screens return —
        // AUTH to ME, everything else to HOME, matching each
        // screen's onBack). At the root (HOME, drawer closed) Back
        // asks «از برنامه خارج می‌شوید؟» — «نه» stays, «آره» closes
        // the app completely: every recovery loop is cancelled
        // (userDisconnect), the VPN service is stopped (which also
        // cancels the daemon watchdog and its notification), and
        // the task finishes — nothing keeps running behind.
        androidx.activity.compose.BackHandler {
            when {
                showExitDialog -> showExitDialog = false
                drawerState.isOpen -> drawerScope.launch { drawerState.close() }
                // v1.1.32 (Back audit, Aref's order): while the
                // full-screen connecting video is up, Back cancels
                // the connect — the same as its «لغو» button —
                // instead of asking to exit. v1.1.33: the video
                // only covers the FIRST manual activation, so the
                // cancel applies exactly while it shows.
                destination == Vpn5gDestination.HOME &&
                    Vpn5gAutoConnect.shouldShowConnectVideo(
                        uiState.connectVideoArmed, uiState.connectState
                    ) ->
                    toggleConnect()
                destination == Vpn5gDestination.AUTH ->
                    destination = Vpn5gDestination.ME
                destination != Vpn5gDestination.HOME ->
                    destination = Vpn5gDestination.HOME
                else -> showExitDialog = true
            }
        }
        if (showExitDialog) {
            Vpn5gExitDialog(
                onDismiss = { showExitDialog = false },
                onConfirm = {
                    showExitDialog = false
                    viewModel.userDisconnect()
                    LauncherManager.stopService(this@Vpn5gMainActivity)
                    finishAffinity()
                },
            )
        }

        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                Vpn5gDrawerContent(
                    state = uiState,
                    onOpenPremium = { closeDrawerAndNavigate(Vpn5gDestination.PREMIUM) },
                    onOpenAuth = { closeDrawerAndNavigate(Vpn5gDestination.AUTH) },
                    onOpenMe = { closeDrawerAndNavigate(Vpn5gDestination.ME) },
                    onOpenRouting = { closeDrawerAndNavigate(Vpn5gDestination.ROUTING) },
                    onOpenPerAppBypass = {
                        drawerScope.launch { drawerState.close() }
                        startActivity(
                            Intent(
                                this@Vpn5gMainActivity,
                                PerAppProxyActivity::class.java,
                            )
                        )
                    },
                    onOpenSupport = {
                        drawerScope.launch { drawerState.close() }
                        // v1.1.29 (Aref's order): the hamburger menu's
                        // «پشتیبانی آنلاین» opens his own account
                        // (t.me/Aref_5G), same as the Me screen.
                        Utils.openUri(this@Vpn5gMainActivity, SUPPORT_URL)
                    },
                    onLanguageChange = { viewModel.setLanguage(it) },
                    onThemeModeChange = { viewModel.setThemeMode(it) },
                    // v1.1.30: share the app — the personal referral
                    // link when signed in (1 GB gift for both sides),
                    // the plain bot link otherwise.
                    onShareApp = {
                        drawerScope.launch { drawerState.close() }
                        val code = com.v2ray.ang.handler.vpn5g.Vpn5gReferral
                            .ownCode(uiState.signedInEmail)
                        val link = if (code != null) {
                            com.v2ray.ang.handler.vpn5g.Vpn5gReferral.shareLink(code)
                        } else {
                            BOT_URL
                        }
                        val share = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(
                                Intent.EXTRA_TEXT,
                                getString(R.string.vpn5g_referral_share_text, link),
                            )
                        }
                        startActivity(Intent.createChooser(share, null))
                    },
                    // v1.1.30: «اپ‌های تحریم‌شده» opens the server list.
                    onOpenServerSelect = {
                        closeDrawerAndNavigate(Vpn5gDestination.SERVER_SELECT)
                    },
                    // v1.1.36 (item 8c): Always-on VPN — the system
                    // settings screen, where the per-app gear holds
                    // the Always-on toggle. Never crashes when the
                    // screen is missing on an OEM build.
                    onOpenVpnSettings = {
                        drawerScope.launch { drawerState.close() }
                        runCatching {
                            startActivity(Vpn5gAlwaysOnVpn.settingsIntent())
                        }.onFailure { e ->
                            LogUtil.e(
                                AppConfig.TAG,
                                "Cannot open system VPN settings",
                                e,
                            )
                            Toast.makeText(
                                this@Vpn5gMainActivity,
                                R.string.toast_system_vpn_settings_unavailable,
                                Toast.LENGTH_SHORT,
                            ).show()
                        }
                    },
                    // v1.1.40: connection guard — opens the first missing
                    // OS setting (battery exemption, then exact alarm).
                    // Never crashes when the screen is missing on an OEM
                    // build; nothing to open when the guard is OK.
                    onOpenGuardSettings = {
                        drawerScope.launch { drawerState.close() }
                        val intent = Vpn5gConnectionGuard.settingsIntent(
                            uiState.connectionGuard,
                            this@Vpn5gMainActivity,
                        )
                        if (intent != null) {
                            runCatching {
                                startActivity(intent)
                            }.onFailure { e ->
                                LogUtil.e(
                                    AppConfig.TAG,
                                    "Cannot open connection guard settings",
                                    e,
                                )
                                Toast.makeText(
                                    this@Vpn5gMainActivity,
                                    R.string.toast_system_vpn_settings_unavailable,
                                    Toast.LENGTH_SHORT,
                                ).show()
                            }
                        }
                    },
                    // v1.1.38: remote menu items in the drawer — close
                    // the drawer first, then open the URL / show
                    // «به‌زودی» (same toast as the Profile links).
                    onOpenUrl = { url ->
                        drawerScope.launch { drawerState.close() }
                        Utils.openUri(this@Vpn5gMainActivity, url)
                    },
                    onComingSoon = {
                        drawerScope.launch { drawerState.close() }
                        Toast.makeText(
                            this@Vpn5gMainActivity,
                            getString(R.string.vpn5g_premium_coming_soon),
                            Toast.LENGTH_SHORT,
                        ).show()
                    },
                )
            },
        ) {
        Vpn5gAnimatedBackground {
            Scaffold(
                containerColor = Color.Transparent,
                bottomBar = {
                    Vpn5gFloatingNavBar(
                        destination = destination,
                        onDestinationChange = { destination = it },
                    )
                },
            ) { innerPadding ->
                AnimatedContent(
                    targetState = destination,
                    transitionSpec = {
                        (fadeIn(animationSpec = tween(300)) +
                            slideInHorizontally(animationSpec = tween(300)) { it / 3 }) togetherWith
                            (fadeOut(animationSpec = tween(200)) +
                                slideOutHorizontally(animationSpec = tween(200)) { -it / 3 })
                    },
                    label = "vpn5g_destination",
                    modifier = Modifier.padding(innerPadding),
                ) { dest ->
                    when (dest) {
                        // v1.1.31 (Aref's correction): the entrance
                        // video no longer plays behind the home — it
                        // belongs on the 0→100% entry screen (see
                        // Vpn5gStartupScreen). The globe video while
                        // connecting is a full-screen overlay below
                        // (Vpn5gConnectingOverlay), not a background.
                        Vpn5gDestination.HOME -> Vpn5gHomeScreen(
                            state = uiState,
                            onRefresh = { viewModel.refresh() },
                            onToggleConnect = { toggleConnect() },
                            // v1.1.21: the server list lives on its own
                            // screen now — home only links to it.
                            onOpenDrawer = { drawerScope.launch { drawerState.open() } },
                            onOpenServerSelect = { destination = Vpn5gDestination.SERVER_SELECT },
                            onOpenRouting = { destination = Vpn5gDestination.ROUTING },
                            onOpenPerAppBypass = {
                                startActivity(
                                    Intent(
                                        this@Vpn5gMainActivity,
                                        PerAppProxyActivity::class.java,
                                    )
                                )
                            },
                            onBellClick = { showBellAnnouncement = true },
                            onRetryConnect = {
                                requestUserConnect {
                                    viewModel.beginConnect(userInitiated = true)
                                }
                            },
                            onSelectAutoMode = { viewModel.selectAutoMode() },
                            onClearManualFailure = { viewModel.clearManualFailure() },
                            onOpenPremium = { destination = Vpn5gDestination.PREMIUM },
                            onOpenUrl = { url -> Utils.openUri(this@Vpn5gMainActivity, url) },
                            onConsumeAutoFailoverNotice = { viewModel.consumeAutoFailoverNotice() },
                            onUpdateDownload = { viewModel.startUpdateDownload() },
                            onDismissUpdate = { viewModel.dismissUpdate() },
                            onDismissStartupNotice = { viewModel.dismissStartupNotice() },
                            onStartupNoticeShown = { viewModel.markStartupNoticeShown() },
                            onNextStartupNotice = { viewModel.advanceStartupNotice() },
                            onAcceptTerms = { viewModel.acceptTerms() },
                            onOpenLogin = { destination = Vpn5gDestination.AUTH },
                            onShareCrashReport = {
                                Vpn5gCrashHandler.shareIntent(this@Vpn5gMainActivity)?.let { intent ->
                                    startActivity(
                                        Intent.createChooser(
                                            intent,
                                            getString(R.string.vpn5g_crash_report_share),
                                        )
                                    )
                                }
                            },
                            onDismissCrashReport = { viewModel.dismissCrashReport() },
                            // v1.1.37: Instagram Safe Mode toggle + country
                            // pick on the home card — same ViewModel
                            // state as Profile and the drawer.
                            onSetInstagramSafeMode = { enabled ->
                                viewModel.setInstagramSafeMode(enabled)
                            },
                            onSelectInstagramSafeCountry = { code ->
                                viewModel.setInstagramSafeCountry(code)
                            },
                            // v1.1.38: a coming-soon home menu item
                            // shows the brief «به‌زودی» state — the
                            // same toast as the Profile links.
                            onComingSoon = {
                                Toast.makeText(
                                    this@Vpn5gMainActivity,
                                    getString(R.string.vpn5g_premium_coming_soon),
                                    Toast.LENGTH_SHORT,
                                ).show()
                            },
                        )
                        // v1.1.21: the server list moved out of home
                        // into its own Lantern-style screen.
                        Vpn5gDestination.SERVER_SELECT -> Vpn5gServerSelectScreen(
                            state = uiState,
                            onBack = { destination = Vpn5gDestination.HOME },
                            onRefresh = { viewModel.refresh() },
                            onServerTap = { guid -> onServerTap(guid) },
                            onAutoConnect = { connectBestServer() },
                            onSelectManualServer = { guid -> viewModel.selectManualServer(guid) },
                            onSelectAutoMode = { viewModel.selectAutoMode() },
                            onLockedCountryTap = { lockedCountry = it },
                            onOpenPremium = { destination = Vpn5gDestination.PREMIUM },
                        )
                        // v1.1.21: Lantern routing-mode screen.
                        Vpn5gDestination.ROUTING -> Vpn5gRoutingScreen(
                            state = uiState,
                            onBack = { destination = Vpn5gDestination.HOME },
                            onModeChange = { viewModel.setRoutingMode(it) },
                            onDirectFirstChange = { viewModel.setDirectFirst(it) },
                            onOpenPremium = { destination = Vpn5gDestination.PREMIUM },
                            onOpenPerAppBypass = {
                                startActivity(
                                    Intent(
                                        this@Vpn5gMainActivity,
                                        PerAppProxyActivity::class.java,
                                    )
                                )
                            },
                        )
                        // v1.1.21: Lantern features page.
                        Vpn5gDestination.FEATURES -> Vpn5gFeaturesScreen(
                            onBack = { destination = Vpn5gDestination.HOME },
                            state = uiState,
                            onOpenPremium = { destination = Vpn5gDestination.PREMIUM },
                        )
                        Vpn5gDestination.PREMIUM -> Vpn5gSubscriptionScreen(
                            state = uiState,
                            onBack = { destination = Vpn5gDestination.HOME },
                            // v1.1.28: opening Premium always re-reads
                            // server truth (forced, not debounced) so
                            // the panel can never show a stale state.
                            onEntered = {
                                viewModel.refreshSubscriptionAndLocks(force = true)
                            },
                            onOpenBot = { Utils.openUri(this@Vpn5gMainActivity, BOT_URL) },
                            onOpenBuyBot = { planId ->
                                Utils.openUri(
                                    this@Vpn5gMainActivity,
                                    Vpn5gConstants.buyUrl(planId),
                                )
                            },
                            giftCodeRequest = giftCodeRequest,
                            onToggleCountryExpanded = { viewModel.toggleCountryExpanded(it) },
                            onOpenAuth = { destination = Vpn5gDestination.AUTH },
                            onSignOut = { viewModel.signOut() },
                            onOpenUrl = { url -> Utils.openUri(this@Vpn5gMainActivity, url) },
                            onGiftCodeInputChange = { viewModel.setGiftCodeInput(it) },
                            onRedeemGiftCode = { viewModel.redeemGiftCode() },
                            onSubCodeInputChange = { viewModel.setSubCodeInput(it) },
                            onRedeemSubCode = { viewModel.redeemSubCode() },
                            onOpenPromoBot = {
                                uiState.promoBotLink?.let { link ->
                                    Utils.openUri(this@Vpn5gMainActivity, link)
                                }
                            },
                            onCountryServerTap = { guid -> onServerTap(guid) },
                            onLockedCountryTap = { lockedCountry = it },
                            // v1.1.30: referral share sheet + clipboard copy
                            // (referral link / USDT wallet address).
                            onShareReferral = { text ->
                                val share = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, text)
                                }
                                startActivity(Intent.createChooser(share, null))
                            },
                            onCopyText = { text, toast ->
                                val clipboard =
                                    getSystemService(Context.CLIPBOARD_SERVICE)
                                        as ClipboardManager
                                clipboard.setPrimaryClip(
                                    ClipData.newPlainText("vpn5g", text)
                                )
                                Toast.makeText(
                                    this@Vpn5gMainActivity, toast, Toast.LENGTH_SHORT
                                ).show()
                            },
                        )
                        Vpn5gDestination.GUIDE -> Vpn5gGuideScreen(
                            onBack = { destination = Vpn5gDestination.HOME },
                            onOpenUrl = { url -> Utils.openUri(this@Vpn5gMainActivity, url) },
                            onOpenFeatures = { destination = Vpn5gDestination.FEATURES },
                        )
                        Vpn5gDestination.ME -> Vpn5gProfileScreen(
                            state = uiState,
                            onBack = { destination = Vpn5gDestination.HOME },
                            onOpenAuth = { destination = Vpn5gDestination.AUTH },
                            onSignOut = { viewModel.signOut() },
                            onOpenUrl = { url -> Utils.openUri(this@Vpn5gMainActivity, url) },
                            // v1.1.44: copy the device ID (text + toast,
                            // mirroring onCopyText above).
                            onCopyDeviceId = { text, toast ->
                                val clipboard =
                                    getSystemService(Context.CLIPBOARD_SERVICE)
                                        as ClipboardManager
                                clipboard.setPrimaryClip(
                                    ClipData.newPlainText("vpn5g", text)
                                )
                                Toast.makeText(
                                    this@Vpn5gMainActivity, toast, Toast.LENGTH_SHORT
                                ).show()
                            },
                            onOpenPerAppBypass = {
                                startActivity(
                                    Intent(
                                        this@Vpn5gMainActivity,
                                        PerAppProxyActivity::class.java,
                                    )
                                )
                            },
                            // v1.1.36 (item 7): a coming-soon Profile
                            // link shows the brief «به‌زودی» state —
                            // never a URL, never a crash.
                            onComingSoon = {
                                Toast.makeText(
                                    this@Vpn5gMainActivity,
                                    getString(R.string.vpn5g_premium_coming_soon),
                                    Toast.LENGTH_SHORT,
                                ).show()
                            },
                        )
                        Vpn5gDestination.AUTH -> Vpn5gAuthScreen(
                            onBack = { destination = Vpn5gDestination.ME },
                            recoveryToken = recoveryLink,
                            onRecoveryTokenConsumed = { recoveryLinkFlow.value = null },
                        )
                    }
                }
            }
            // v1.1.31 (Aref's order): while connecting, the globe
            // video covers the WHOLE screen («هنگام وصل زدن اون ویدیو
            // کامل بیاد رو صفحه... نه اینکه پس‌زمینه باشه») with the
            // status texts on it; it ends the moment the tunnel is
            // CONNECTED (or fails/disconnects). Drawn after the
            // Scaffold so it also covers the bottom bar; the cancel
            // button runs the same toggleConnect() as the switch
            // (a tap while connecting cancels the chain).
            // v1.1.33 (Aref's order): the video shows ONLY on the
            // first manual activation («فقط بار اول که کاربر خودش
            // استارت میزند») — an automatic failover/switch later in
            // the session never re-shows it (connectVideoArmed is
            // cleared the moment the tunnel connects).
            if (destination == Vpn5gDestination.HOME &&
                Vpn5gAutoConnect.shouldShowConnectVideo(
                    uiState.connectVideoArmed, uiState.connectState
                )
            ) {
                Vpn5gConnectingOverlay(
                    connectState = uiState.connectState,
                    onCancel = { toggleConnect() },
                )
            }
        }
        }

        lockedCountry?.let { country ->
            AlertDialog(
                onDismissRequest = { lockedCountry = null },
                title = { Text(stringResource(R.string.vpn5g_locked_dialog_title)) },
                text = {
                    Text(
                        stringResource(R.string.vpn5g_locked_dialog_body) +
                            " (" + country + ")"
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        lockedCountry = null
                        Utils.openUri(this, BOT_URL)
                    }) { Text(stringResource(R.string.vpn5g_open_bot)) }
                },
                dismissButton = {
                    TextButton(onClick = { lockedCountry = null }) {
                        Text(stringResource(R.string.vpn5g_close))
                    }
                },
            )
        }

        // Bell (v1.1.21): the top-bar bell opens the latest
        // announcement; dismissing it is a no-op (the announcement
        // card still shows on home until dismissed there).
        if (showBellAnnouncement) {
            AlertDialog(
                onDismissRequest = { showBellAnnouncement = false },
                title = { Text(stringResource(R.string.vpn5g_notifications)) },
                text = {
                    Text(
                        uiState.announcement?.text
                            ?: stringResource(R.string.vpn5g_no_announcement)
                    )
                },
                confirmButton = {
                    TextButton(onClick = { showBellAnnouncement = false }) {
                        Text(stringResource(R.string.vpn5g_close))
                    }
                },
            )
        }

        // Remote show_message command (v1.1.26): an admin message
        // from the bot, shown once (execute-once in the ViewModel).
        uiState.remoteMessage?.let { remoteMessage ->
            AlertDialog(
                onDismissRequest = { viewModel.dismissRemoteMessage() },
                title = {
                    if (remoteMessage.title.isNotBlank()) {
                        Text(remoteMessage.title)
                    }
                },
                text = { Text(remoteMessage.text) },
                confirmButton = {
                    TextButton(onClick = { viewModel.dismissRemoteMessage() }) {
                        Text(stringResource(R.string.vpn5g_close))
                    }
                },
            )
        }

        // Forced update (v1.1.26, contract v1): min_version above
        // the installed version (or a force_update command) blocks
        // the app behind a NON-dismissible dialog — no "later".
        if (uiState.forcedUpdateRequired) {
            AlertDialog(
                onDismissRequest = { /* forced: no dismiss */ },
                title = { Text(stringResource(R.string.vpn5g_update_title)) },
                text = {
                    Text(
                        stringResource(
                            R.string.vpn5g_update_body,
                            uiState.forcedUpdateVersion
                                ?: uiState.updateVersion.orEmpty(),
                        )
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = { viewModel.startUpdateDownload() },
                        enabled = !uiState.updateDownloading,
                    ) {
                        Text(
                            if (uiState.updateDownloading) {
                                stringResource(
                                    R.string.vpn5g_update_downloading,
                                    (uiState.updateDownloadProgress * 100).toInt(),
                                )
                            } else {
                                stringResource(R.string.vpn5g_update_button)
                            }
                        )
                    }
                },
            )
        }

        uiState.errorMessage?.let { message ->
            LaunchedEffect(message) {
                if (message.isNotBlank()) {
                    toast(message)
                    viewModel.consumeError()
                }
            }
        }
    }

    /**
     * Floating pill bottom bar (v1.1.2): a detached rounded bar with a
     * sliding pill behind the selected item. The indicator offset animates
     * with a spring, so switching tabs feels instant and fluid. The
     * AnimatedContent in [Vpn5gMainActivity.ScreenContent] already fades +
     * slides between screens; the bar itself only ever changes selection.
     */
    @Composable
    private fun Vpn5gFloatingNavBar(
        destination: Vpn5gDestination,
        onDestinationChange: (Vpn5gDestination) -> Unit,
    ) {
        val destinations = listOf(
            Vpn5gDestination.HOME to R.string.vpn5g_nav_home,
            Vpn5gDestination.PREMIUM to R.string.vpn5g_nav_premium,
            Vpn5gDestination.GUIDE to R.string.vpn5g_nav_guide,
            Vpn5gDestination.ME to R.string.vpn5g_nav_me,
        )
        val selectedIndex = destinations
            .indexOfFirst { it.first == destination }.coerceAtLeast(0)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            BoxWithConstraints(
                contentAlignment = Alignment.CenterStart,
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(8.dp, RoundedCornerShape(28.dp))
                    .clip(RoundedCornerShape(28.dp))
                    .background(Vpn5gBlackBar.copy(alpha = 0.95f)),
            ) {
                val itemWidth = maxWidth / destinations.size
                val indicatorOffset by animateDpAsState(
                    targetValue = itemWidth * selectedIndex + 6.dp,
                    animationSpec = spring(
                        dampingRatio = 0.8f,
                        stiffness = Spring.StiffnessMediumLow,
                    ),
                    label = "vpn5g_nav_indicator",
                )
                // Sliding pill behind the selected item (v1.1.21:
                // Lantern teal instead of the old cyan).
                Box(
                    modifier = Modifier
                        .offset(x = indicatorOffset)
                        .width(itemWidth - 12.dp)
                        .height(44.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(Vpn5gTeal.copy(alpha = 0.25f)),
                )
                Row(modifier = Modifier.fillMaxWidth()) {
                    destinations.forEach { (target, labelRes) ->
                        val selected = target == destination
                        val iconColor = if (selected) Vpn5gTealLight else Vpn5gOnDarkMuted
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .weight(1f)
                                .clickable(
                                    role = Role.Button,
                                    onClickLabel = stringResource(labelRes),
                                ) { onDestinationChange(target) }
                                .padding(vertical = 8.dp),
                        ) {
                            when (target) {
                                Vpn5gDestination.HOME -> Vpn5gHomeIcon(iconColor)
                                Vpn5gDestination.PREMIUM -> Vpn5gCrownIcon(iconColor)
                                Vpn5gDestination.GUIDE -> Vpn5gHelpIcon(iconColor)
                                Vpn5gDestination.ME -> Vpn5gPersonIcon(iconColor)
                                Vpn5gDestination.AUTH,
                                Vpn5gDestination.SERVER_SELECT,
                                Vpn5gDestination.ROUTING,
                                Vpn5gDestination.FEATURES -> {
                                    // Never a bottom-bar destination.
                                }
                            }
                            Text(
                                text = stringResource(labelRes),
                                color = iconColor,
                                fontSize = 11.sp,
                            )
                        }
                    }
                }
            }
        }
    }

    /**
     * User-initiated connect (v1.1.15, forced-ad rule): connect #1 has
     * no ad; connects #2 and later show the full-screen interstitial
     * FIRST, and the VPN starts only after the full view. Auto-reconnects
     * and failover restarts never go through here and never show an ad.
     * If no ad applies, the connect starts at once.
     */
    private fun requestUserConnect(connectAction: () -> Unit) {
        if (viewModel.uiState.value.isRunning) return
        if (viewModel.prepareInterstitialAd()) {
            pendingConnectAction = connectAction
            return
        }
        connectAction()
    }

    private fun toggleConnect() {
        // v1.1.42 (item 5): debounce + in-progress guard. A tap within
        // 750 ms of the previous tap is ignored (ON, quickly OFF, then
        // ON again wedged the connection), and a tap while a disconnect
        // is still in flight is ignored too — the stop must complete
        // before the next connect (see stopCompleted); re-issuing the
        // disconnect would only restart the race.
        val nowMs = SystemClock.uptimeMillis()
        if (!Vpn5gAutoConnect.toggleDebounceElapsed(lastToggleMs, nowMs)) return
        lastToggleMs = nowMs
        val state = viewModel.uiState.value
        if (state.connectState == Vpn5gConnectState.DISCONNECTING) return
        // v1.1.23: a tap while the chain is testing/connecting (daemon
        // not started yet, isRunning still false) must CANCEL the
        // chain, not restart it. Before this, only a running daemon
        // disconnected — the switch stuck in CONNECTING («در حال
        // آزمایش سرور…») and could never be turned off.
        if (Vpn5gAutoConnect.isConnectActive(state.connectState, state.isRunning)) {
            viewModel.userDisconnect()
            LauncherManager.stopService(this)
            return
        }
        // One-button connect (v1.1.5 §2–§3): the ViewModel runs the
        // internet check and resolves the server from the current mode
        // (manual pick or auto), then hands the GUID back on connectEvent.
        requestUserConnect { viewModel.beginConnect(userInitiated = true) }
    }

    private fun connectBestServer() {
        val state = viewModel.uiState.value
        if (state.isRunning) return
        // The "Auto" row always means automatic selection (v1.1.5 §3):
        // picking auto again clears any manual pick.
        requestUserConnect {
            viewModel.selectAutoMode()
            viewModel.beginConnect(userInitiated = true)
        }
    }

    private fun onServerTap(guid: String) {
        val state = viewModel.uiState.value
        if (state.isRunning) {
            if (guid == state.selectedGuid) return
            viewModel.resetTunnelAttempts()
            // Resolve after the reset so a no-ping switch notice survives.
            val resolved = viewModel.resolveConnectGuid(guid)
            // Tapping a server while connected also makes it the manual
            // pick (v1.1.5 §3): the tunnel is rebuilt and re-verified on
            // the new server, and the pick survives the next connect.
            // The post-switch verification judges the server; the pick
            // itself is recorded without a pre-validation side effect.
            // v1.1.41 (item 2): the current server is the previous
            // working one — the switch watchdog reverts to it if the
            // new server never comes back.
            viewModel.setManualServer(resolved)
            viewModel.markSwitching(state.selectedGuid)
            viewModel.markRestarting()
            MmkvManager.setSelectServer(resolved)
            LauncherManager.restartService(this)
            return
        }
        // A tap while disconnected picks the server by hand, then the
        // one-button chain validates and connects to it (v1.1.5 §3).
        requestUserConnect {
            viewModel.selectManualServer(guid)
            viewModel.beginConnect(userInitiated = true)
        }
    }

    /**
     * Clean server switch for failover (v1.1.5 §2 root fix): when the
     * daemon is running, restart it onto the new server — the daemon
     * stops the old core first, waits 500 ms, then starts the new one,
     * so exactly one core and one TUN ever exist. When the daemon is
     * already stopped (unexpected drop), fall back to the
     * permission-aware start. The select server is set first, because
     * the daemon's restart path starts whatever is selected.
     */
    private fun requestServiceRestartOrStart(guid: String) {
        // v1.1.29: never start a guid whose profile no longer
        // decodes — LauncherManager would only toast «کانفیگ
        // معتبر نیست» and the verify loop's restart-retry picks
        // the next candidate instead. (GUIDs are stable across
        // refreshes since 1.1.29, so this is a belt-and-braces
        // guard for stores written by older versions.)
        if (MmkvManager.decodeServerConfig(guid) == null) {
            LogUtil.e(AppConfig.TAG, "Vpn5gMainActivity: failover guid no longer decodes; skipping start")
            return
        }
        MmkvManager.setSelectServer(guid)
        LauncherManager.restartServiceOrStart(this) { requestServiceStart(guid) }
    }

    /** Mirrors MainActivity.requestServiceStart exactly. */
    private fun requestServiceStart(guid: String) {
        if (MmkvManager.decodeServerConfig(guid) == null) {
            LogUtil.e(AppConfig.TAG, "Vpn5gMainActivity: connect guid no longer decodes; skipping start")
            return
        }
        if (!SettingsManager.isVpnMode()) {
            startV2Ray(guid)
            return
        }
        val intent = VpnService.prepare(this)
        if (intent == null) {
            startV2Ray(guid)
        } else {
            pendingGuid = guid
            requestVpnPermission.launch(intent)
        }
    }

    private fun startV2Ray(guid: String) {
        if (guid.isBlank()) {
            toast(R.string.vpn5g_no_server_selected)
            return
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.CINNAMON_BUN) {
            checkAndRequestPermission(PermissionType.ACCESS_LOCAL_NETWORK) {}
        }
        LauncherManager.startService(this, guid)
    }

    /** Deep links (vmess:// etc.) and downloaded .txt/.json config files. */
    private fun handleDeepLink(intent: Intent?) {
        if (intent?.action != Intent.ACTION_VIEW) return
        val uri = intent.data ?: return
        val scheme = uri.scheme.orEmpty()
        // Password recovery (v1.1.8): the emailed link returns as
        // vpn5g://auth/callback with type=recovery and the session
        // tokens in the fragment. A vpn5g:// link that is not a
        // valid recovery link is rejected here (never passed to the
        // config importer, which would only toast "import failed").
        if (scheme.equals("vpn5g", ignoreCase = true)) {
            // v1.1.30: referral deep link (vpn5g://ref/<code>) —
            // capture the referrer code; it is reported to the
            // server when the new user registers, so both sides
            // get the 1 GB gift. Checked before the recovery parse:
            // a ref link is not a recovery link.
            val referrerCode = com.v2ray.ang.handler.vpn5g.Vpn5gReferral
                .parseIncomingLink(uri.toString())
            if (referrerCode != null) {
                com.v2ray.ang.handler.vpn5g.Vpn5gReferral
                    .storePendingReferrer(referrerCode)
                toast(R.string.vpn5g_referral_captured)
                return
            }
            val link = Vpn5gRecoveryLink.parse(uri.toString())
            if (link != null) {
                recoveryLinkFlow.value = link
            } else {
                toast(R.string.vpn5g_auth_recovery_link_invalid)
            }
            return
        }
        if (scheme in CONFIG_SCHEMES) {
            lifecycleScope.launch(Dispatchers.IO) {
                val ok = Vpn5gSync.importUri(uri.toString())
                withContext(Dispatchers.Main) {
                    toast(
                        if (ok) R.string.vpn5g_imported_config
                        else R.string.vpn5g_import_failed
                    )
                }
            }
            return
        }
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val text = contentResolver.openInputStream(uri)
                    ?.bufferedReader()?.use { it.readText() }.orEmpty()
                if (text.isBlank()) {
                    withContext(Dispatchers.Main) {
                        toast(R.string.vpn5g_import_failed)
                    }
                    return@launch
                }
                val (count, _) = Vpn5gSync.importText(text)
                withContext(Dispatchers.Main) {
                    if (count > 0) {
                        toast(getString(R.string.vpn5g_imported_file, count))
                        viewModel.refresh()
                    } else {
                        toast(R.string.vpn5g_import_failed)
                    }
                }
            } catch (e: Exception) {
                LogUtil.e(AppConfig.TAG, "Vpn5gMainActivity: deep-link import failed", e)
                withContext(Dispatchers.Main) {
                    toast(R.string.vpn5g_import_failed)
                }
            }
        }
    }
}

private fun formatRemaining(millis: Long?): String {
    if (millis == null) return "--:--"
    val totalSeconds = (millis / 1000L).coerceAtLeast(0L)
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%02d:%02d".format(minutes, seconds)
}

/**
 * X-VPN-style home screen: black background, connection status above a big
 * circular power button with a cyan ring, "Free Servers" and "Auto" rows,
 * then the grouped server list with tabs (Free / All / Special), search,
 * a Recommended fastest-server row, and a premium banner. The ring shows
 * the 30-minute session as a progress arc while connected.
 */
/**
 * Prominent in-app update banner (v1.1.3): shown when a newer GitHub
 * release exists. One tap downloads the APK with visible progress and
 * opens the system installer; the user confirms once in the system UI.
 * "Later" hides the card until the next daily check.
 */
@Composable
private fun Vpn5gUpdateCard(
    version: String,
    downloading: Boolean,
    progress: Float,
    onUpdate: () -> Unit,
    onDismiss: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Vpn5gTeal.copy(alpha = 0.25f))
            .padding(16.dp),
    ) {
        Text(
            text = stringResource(R.string.vpn5g_update_title),
            color = Vpn5gOnDark,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.vpn5g_update_body, version),
            color = Vpn5gOnDark,
            fontSize = 14.sp,
        )
        Spacer(Modifier.height(12.dp))
        if (downloading) {
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth(),
                color = Vpn5gTealLight,
                trackColor = Vpn5gOnDark.copy(alpha = 0.15f),
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(
                    R.string.vpn5g_update_downloading,
                    (progress * 100).toInt(),
                ),
                color = Vpn5gOnDarkMuted,
                fontSize = 13.sp,
            )
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Button(
                    onClick = onUpdate,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Vpn5gTeal,
                        contentColor = Color.White,
                    ),
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = stringResource(R.string.vpn5g_update_button),
                        fontWeight = FontWeight.Bold,
                    )
                }
                TextButton(onClick = onDismiss) {
                    Text(
                        text = stringResource(R.string.vpn5g_update_later),
                        color = Vpn5gOnDarkMuted,
                    )
                }
            }
        }
    }
}

/**
 * Full-screen connecting overlay (v1.1.31, Aref's order): when the
 * user taps connect, the globe video itself fills the whole screen
 * («هنگام وصل زدن اون ویدیو کامل بیاد رو صفحه و فقط ویدیو گفته نشون
 * داده بشه با نوشته هاش، نه اینکه پس‌زمینه باشه») — the necessary
 * status text (the same connect-state texts as the home screen)
 * sits on the video, with a cancel button that runs the same
 * toggleConnect() as the switch (a tap while connecting cancels
 * the chain). v1.1.33: composed only while
 * [Vpn5gAutoConnect.shouldShowConnectVideo] holds — the first
 * manual activation only, never an automatic switch — so the
 * video ends the moment the tunnel is CONNECTED (or
 * fails/disconnects). If playback fails, the video renders
 * nothing and the texts + cancel stay usable over the home UI.
 */
/**
 * Exit confirmation (v1.1.29, extracted in v1.1.32 so the startup
 * screen asks the same question): «از برنامه خارج می‌شوید؟» —
 * «نه» stays, «آره» runs [onConfirm] (full stop + finish).
 */
@Composable
private fun Vpn5gExitDialog(onDismiss: () -> Unit, onConfirm: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.vpn5g_exit_title)) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(stringResource(R.string.vpn5g_exit_yes))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.vpn5g_exit_no))
            }
        },
    )
}

@Composable
private fun Vpn5gConnectingOverlay(
    connectState: Vpn5gConnectState,
    onCancel: () -> Unit,
) {
    // Same status texts as the home screen (v1.1.4 §1): the seven
    // spec states verbatim, so the overlay never promises anything
    // the home would not say.
    val statusTextRes = when (connectState) {
        Vpn5gConnectState.CHECKING_INTERNET -> R.string.vpn5g_connect_checking_internet
        Vpn5gConnectState.FINDING_SERVER -> R.string.vpn5g_connect_finding_server
        Vpn5gConnectState.CONNECTING -> R.string.vpn5g_connect_connecting
        Vpn5gConnectState.CREATING_TUNNEL -> R.string.vpn5g_connect_creating_tunnel
        Vpn5gConnectState.VERIFYING_TUNNEL -> R.string.vpn5g_connect_verifying_tunnel
        Vpn5gConnectState.SWITCHING_SERVER -> R.string.vpn5g_connect_switching_server
        Vpn5gConnectState.CONNECTED -> R.string.vpn5g_connected
        Vpn5gConnectState.RETRYING -> R.string.vpn5g_connect_retrying
        Vpn5gConnectState.FAILED -> R.string.vpn5g_connect_failed
        Vpn5gConnectState.DISCONNECTING -> R.string.vpn5g_disconnecting
        Vpn5gConnectState.IDLE -> R.string.vpn5g_status_not_connected
    }
    Box(Modifier.fillMaxSize()) {
        Vpn5gLoopingVideo(
            rawResId = R.raw.connecting_background,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.35f))
        )
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp),
        ) {
            Text(
                text = stringResource(statusTextRes),
                color = Vpn5gOnDark,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(16.dp))
            // v1.1.32 (Aref's order): rotating guidance texts over
            // the connecting video («رو ویدیو راهنمایی هایی بنویس
            // کاربر حداقل بدونه در مورد وصل شدن، امکانات اپ،
            // امکانات ربات و...») — about connecting, app features
            // and bot features, softly fading every ~4 s. Transient
            // presentation state only, like the startup texts.
            val connectTips = listOf(
                stringResource(R.string.vpn5g_connect_tip_01),
                stringResource(R.string.vpn5g_connect_tip_02),
                stringResource(R.string.vpn5g_connect_tip_03),
                stringResource(R.string.vpn5g_connect_tip_04),
                stringResource(R.string.vpn5g_connect_tip_05),
                stringResource(R.string.vpn5g_connect_tip_06),
            )
            var tipIndex by remember { mutableStateOf(0) }
            LaunchedEffect(Unit) {
                while (true) {
                    delay(4000L)
                    tipIndex = (tipIndex + 1) % connectTips.size
                }
            }
            AnimatedContent(
                targetState = connectTips[tipIndex],
                transitionSpec = {
                    fadeIn(animationSpec = tween(400)) togetherWith
                        fadeOut(animationSpec = tween(400))
                },
                label = "vpn5g_connect_tip",
            ) { tip ->
                Text(
                    text = tip,
                    color = Vpn5gOnDarkMuted,
                    fontSize = 15.sp,
                    textAlign = TextAlign.Center,
                )
            }
            Spacer(Modifier.height(24.dp))
            Button(
                onClick = onCancel,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Vpn5gTeal,
                    contentColor = Color.White,
                ),
            ) {
                Text(
                    text = stringResource(R.string.action_cancel),
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Vpn5gHomeScreen(
    state: Vpn5gHomeUiState,
    onRefresh: () -> Unit,
    onToggleConnect: () -> Unit,
    onOpenDrawer: () -> Unit,
    onOpenServerSelect: () -> Unit,
    onOpenRouting: () -> Unit,
    onOpenPerAppBypass: () -> Unit,
    onBellClick: () -> Unit,
    onRetryConnect: () -> Unit,
    // Manual-failure card (v1.1.5 §3): the pick is made on the server
    // screen, but the failure surfaces on home — returning to auto and
    // clearing the failure are still home actions.
    onSelectAutoMode: () -> Unit,
    onClearManualFailure: () -> Unit,
    onOpenPremium: () -> Unit,
    onOpenUrl: (String) -> Unit,
    onConsumeAutoFailoverNotice: () -> Unit,
    onUpdateDownload: () -> Unit,
    onDismissUpdate: () -> Unit,
    /** Startup notice (v1.1.21): dismiss for the current session only. */
    onDismissStartupNotice: () -> Unit = {},
    /** Startup notice (v1.1.22): the notice was displayed — persist
     * the shown-flag so it never shows again on later launches. */
    onStartupNoticeShown: () -> Unit = {},
    /** Startup notice (v1.1.21): «بعدی» — advance one page. */
    onNextStartupNotice: () -> Unit = {},
    /** Startup notice (v1.1.21): last page — tick the T&C checkbox. */
    onAcceptTerms: () -> Unit = {},
    /** Startup notice (v1.1.21): last page — open the login page. */
    onOpenLogin: () -> Unit = {},
    /** Crash report from an earlier run (v1.1.16): share / dismiss. */
    onShareCrashReport: () -> Unit = {},
    onDismissCrashReport: () -> Unit = {},
    /** Instagram Safe Mode (v1.1.37): the toggle lives on the home
     * card too now, under split-tunneling — same ViewModel state as
     * Profile and the drawer. */
    onSetInstagramSafeMode: (Boolean) -> Unit = {},
    /** Instagram Safe Mode fixed-country pick (v1.1.37). */
    onSelectInstagramSafeCountry: (String) -> Unit = {},
    /** Remote menu item (v1.1.38): a coming-soon home item shows
     * the brief «به‌زودی» state — never a URL, never a crash. */
    onComingSoon: () -> Unit = {},
) {
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }

    // The home text comes from the connect state machine only (v1.1.4
    // §1, v1.1.5 §2): "connected" appears only after real traffic passed
    // through the tunnel — never from the service running or a ping.
    // The seven spec states are shown verbatim; FAILED shows the precise
    // reason in the error card below the button.
    val statusTextRes = when (state.connectState) {
        Vpn5gConnectState.CHECKING_INTERNET -> R.string.vpn5g_connect_checking_internet
        Vpn5gConnectState.FINDING_SERVER -> R.string.vpn5g_connect_finding_server
        Vpn5gConnectState.CONNECTING -> R.string.vpn5g_connect_connecting
        Vpn5gConnectState.CREATING_TUNNEL -> R.string.vpn5g_connect_creating_tunnel
        Vpn5gConnectState.VERIFYING_TUNNEL -> R.string.vpn5g_connect_verifying_tunnel
        Vpn5gConnectState.SWITCHING_SERVER -> R.string.vpn5g_connect_switching_server
        Vpn5gConnectState.CONNECTED -> R.string.vpn5g_connected
        Vpn5gConnectState.RETRYING -> R.string.vpn5g_connect_retrying
        Vpn5gConnectState.FAILED -> R.string.vpn5g_connect_failed
        Vpn5gConnectState.DISCONNECTING -> R.string.vpn5g_disconnecting
        Vpn5gConnectState.IDLE -> R.string.vpn5g_status_not_connected
    }
    val statusColor = when (state.connectState) {
        Vpn5gConnectState.CONNECTED -> colorPing
        Vpn5gConnectState.FAILED -> colorPingRed
        Vpn5gConnectState.IDLE -> Vpn5gOnDarkMuted
        // RETRYING is a connecting state, not a failure: the chain is
        // switching servers, so it reads teal like the other
        // connecting states (v1.1.5 refinement).
        else -> Vpn5gTealLight
    }

    // Best free server (v1.1.21): the canonical auto pick, for the
    // status card's smart-location row — the same pick auto-connect
    // uses, so the row never promises a server the engine would not
    // try first. A config with no ping result is never returned.
    // v1.1.34: the recommended server honors the Instagram Safe
    // Mode pin too, so the home row shows what a connect would
    // actually pick (null pin = mode off, unchanged).
    val bestServer = Vpn5gAutoConnect.pickBestServer(
        state.countries,
        // v1.1.43 (item 7): the pin applies for subscribers only —
        // a stored ON value is harmless for a free user.
        pinnedCountry = Vpn5gInstagramSafeMode.pinnedCountryForSubscriber(
            state.igSafeEnabled,
            state.igSafeCountryCode,
            state.isSubscriber,
        ),
    )
    // Split tunnel is live only under Smart routing with direct-first
    // on — the single tested rule in [Vpn5gRouting.isSplitTunnelActive];
    // the row shows that derived state, never a separate stored flag.
    val splitActive = Vpn5gRouting.isSplitTunnelActive(state.routingMode, state.directFirst)

    PullToRefreshBox(
        isRefreshing = state.isRefreshing,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize(),
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            item {
                Spacer(Modifier.height(8.dp))
                // Top bar (Lantern, v1.1.21): hamburger + bell on the
                // sides, the shield logo + red-5G wordmark centred.
                Vpn5gStaggeredItem(index = 0, visible = entered) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        IconButton(
                            onClick = onOpenDrawer,
                            modifier = Modifier.align(Alignment.CenterStart),
                        ) {
                            Vpn5gMenuIcon(color = Vpn5gOnDark, size = 26.dp)
                        }
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.align(Alignment.Center),
                        ) {
                            Vpn5gShieldLogo(width = 44.dp)
                            Vpn5gBrandText(fontSize = 20.sp)
                            Text(
                                text = stringResource(R.string.vpn5g_app_tagline),
                                color = Vpn5gOnDarkMuted,
                                fontSize = 12.sp,
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.align(Alignment.CenterEnd),
                        ) {
                            // Premium pill (v1.1.12): subscribers only.
                            if (state.isSubscriber) {
                                Vpn5gPremiumPill()
                                Spacer(Modifier.width(8.dp))
                            }
                            IconButton(onClick = onBellClick) {
                                Vpn5gBellIcon(color = Vpn5gOnDark, size = 26.dp)
                            }
                        }
                    }
                }
            }

            // Startup notice (v1.1.21, Aref 2026-11-25; once-only
            // since v1.1.22): paged — one point per page, shown ONLY
            // on the first entry after install, dismissible for the
            // current session from the last page. While the user reads
            // through the pages (~2 minutes) the server updates in
            // the background. No stagger: the notice must be visible
            // on entry, not fade in late. The shown-flag is persisted
            // the first time this item composes, so it never shows
            // again on later launches.
            if (shouldShowStartupNotice(
                    state.startupNoticeShownBefore,
                    state.startupNoticeDismissed,
                )
            ) {
                item(key = "startup_notice") {
                    LaunchedEffect(Unit) { onStartupNoticeShown() }
                    Vpn5gStartupNoticeCard(
                        page = state.startupNoticePage,
                        termsAccepted = state.termsAccepted,
                        onNext = onNextStartupNotice,
                        onAcceptTerms = onAcceptTerms,
                        onOpenLogin = onOpenLogin,
                        onDismiss = onDismissStartupNotice,
                    )
                }
            }

            item {
                // Status text above the power button (X-VPN style).
                Vpn5gStaggeredItem(index = 1, visible = entered) {
                    Text(
                        text = stringResource(statusTextRes),
                        color = statusColor,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp),
                    )
                }
            }

            // Current network operator (v1.1.14): Wi-Fi / carrier, from
            // the device itself — never invented. Tapping it re-detects.
            state.operatorLabel?.let { operator ->
                item(key = "operator_row") {
                    Text(
                        text = stringResource(R.string.vpn5g_operator_label, operator),
                        color = Vpn5gOnDarkMuted,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            item {
                // Sliding on/off connect switch (v1.1.22): Lantern
                // style, same states as the old circular button.
                Vpn5gStaggeredItem(index = 2, visible = entered) {
                    Vpn5gConnectSwitch(
                        connectState = state.connectState,
                        remainingFraction = state.remainingMillis
                            ?.let { (it / (30L * 60_000L).toFloat()).coerceIn(0f, 1f) },
                        onClick = onToggleConnect,
                    )
                }
            }

            // Tap hint under the button: connect when idle, disconnect
            // when connected. Intermediate states already say what is
            // happening in the status text above.
            if (state.connectState == Vpn5gConnectState.IDLE ||
                state.connectState == Vpn5gConnectState.CONNECTED
            ) {
                item {
                    Text(
                        text = stringResource(
                            if (state.connectState == Vpn5gConnectState.CONNECTED) {
                                R.string.vpn5g_tap_to_disconnect
                            } else {
                                R.string.vpn5g_tap_to_connect
                            }
                        ),
                        color = Vpn5gOnDarkMuted,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            val newVersion = state.updateVersion
            if (state.updateAvailable && newVersion != null) {
                item {
                    // In-app update banner (v1.1.3): shown when a newer
                    // GitHub release exists; one tap downloads + installs.
                    Vpn5gUpdateCard(
                        version = newVersion,
                        downloading = state.updateDownloading,
                        progress = state.updateDownloadProgress,
                        onUpdate = onUpdateDownload,
                        onDismiss = onDismissUpdate,
                    )
                }
            }

            // VPN status card (Lantern, v1.1.21): the current server,
            // smart location, routing and split tunnel in one card.
            // The current-server row only exists while a session runs;
            // the other three rows are settings and always apply.
            item {
                Vpn5gStaggeredItem(index = 3, visible = entered) {
                    Vpn5gGlassCard {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = stringResource(R.string.vpn5g_vpn_status_title),
                                color = Vpn5gOnDark,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f),
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        if (state.connectState == Vpn5gConnectState.CONNECTED) colorPing
                                        else Vpn5gOnDarkMuted.copy(alpha = 0.4f)
                                    )
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = stringResource(
                                        if (state.connectState == Vpn5gConnectState.CONNECTED) R.string.vpn5g_connected
                                        else R.string.vpn5g_disconnected
                                    ),
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                        if (state.isRunning && state.currentServerName != null) {
                            val currentPingText =
                                if (state.currentHasRealPing && state.currentPingMillis > 0L) {
                                    stringResource(
                                        R.string.vpn5g_ping_ms,
                                        state.currentPingMillis,
                                    )
                                } else {
                                    "—"
                                }
                            val protocol = state.currentServerProtocol
                                .uppercase().ifBlank { null }
                            Vpn5gStatusRow(
                                title = state.currentServerName,
                                subtitle = listOfNotNull(protocol, currentPingText)
                                    .joinToString(" · "),
                                onClick = onOpenServerSelect,
                                leading = {
                                    Text(
                                        text = state.currentServerFlag,
                                        fontSize = 22.sp,
                                    )
                                },
                            )
                        }
                        Vpn5gStatusRow(
                            title = stringResource(R.string.vpn5g_smart_location),
                            subtitle = bestServer?.let { server ->
                                val pingText =
                                    if (server.hasRealPing && server.pingMillis > 0L) {
                                        stringResource(
                                            R.string.vpn5g_ping_ms,
                                            server.pingMillis,
                                        )
                                    } else {
                                        "—"
                                    }
                                server.flag + " " + displayCountryName(
                                    server,
                                    stringResource(R.string.vpn5g_country_unknown),
                                ) + " · " + pingText
                            } ?: stringResource(R.string.vpn5g_empty_list),
                            onClick = onOpenServerSelect,
                            leading = {
                                Vpn5gGlobeIcon(color = Vpn5gTeal, size = 24.dp)
                            },
                        )
                        Vpn5gStatusRow(
                            title = stringResource(R.string.vpn5g_routing_title),
                            subtitle = when (state.routingMode) {
                                Vpn5gRoutingMode.SMART -> stringResource(
                                    R.string.vpn5g_routing_smart
                                ) + " · " + stringResource(
                                    if (state.directFirst) R.string.vpn5g_split_on
                                    else R.string.vpn5g_split_off
                                )
                                Vpn5gRoutingMode.FULL -> stringResource(
                                    R.string.vpn5g_routing_full
                                )
                            },
                            onClick = onOpenRouting,
                            leading = {
                                Vpn5gRoutesIcon(color = Vpn5gTeal, size = 24.dp)
                            },
                        )
                        Vpn5gStatusRow(
                            title = stringResource(R.string.vpn5g_split_tunnel_title),
                            subtitle = stringResource(
                                if (splitActive) R.string.vpn5g_split_on
                                else R.string.vpn5g_split_off
                            ),
                            onClick = onOpenPerAppBypass,
                            leading = {
                                Vpn5gAppsIcon(color = Vpn5gTeal, size = 24.dp)
                            },
                        )
                        // Instagram Safe Mode (v1.1.37, Aref's order):
                        // the ONLY copy of the toggle now (v1.1.43,
                        // item 5: the drawer and Profile copies are
                        // removed) — here on the home card directly
                        // under split-tunneling, same state, same
                        // callbacks, same country picker when enabled.
                        // v1.1.43 (item 7): subscription-only — a free
                        // or gift-only user sees the row locked (gold
                        // lock, tap opens Premium) and no picker.
                        Vpn5gDrawerToggleRow(
                            title = stringResource(R.string.vpn5g_ig_safe_title),
                            subtitle = stringResource(
                                if (state.isSubscriber) R.string.vpn5g_ig_safe_body
                                else R.string.vpn5g_needs_subscription
                            ),
                            checked = state.igSafeEnabled,
                            onToggle = onSetInstagramSafeMode,
                            leading = { Vpn5gGlobeIcon(color = Vpn5gTeal, size = 22.dp) },
                            locked = !state.isSubscriber,
                            onLockedTap = onOpenPremium,
                        )
                        if (state.isSubscriber && state.igSafeEnabled) {
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = stringResource(R.string.vpn5g_ig_safe_country),
                                color = Vpn5gOnDark,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(Modifier.height(8.dp))
                            // Only countries with live servers (and a real
                            // ISO code) can be pinned — v1.1.43: the
                            // drawer and Profile copies are gone, so
                            // this is the only picker.
                            val igCountries = remember(state.countries) {
                                Vpn5gCountryGroups.groupByCountry(state.countries)
                                    .filter { it.code.isNotBlank() }
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                igCountries.forEach { group ->
                                    val selected = Vpn5gInstagramSafeMode
                                        .normalizeCode(group.code) ==
                                        Vpn5gInstagramSafeMode
                                            .normalizeCode(state.igSafeCountryCode)
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(20.dp))
                                            .background(
                                                if (selected) Vpn5gTeal
                                                else Vpn5gOnDark.copy(alpha = 0.08f)
                                            )
                                            .border(
                                                1.dp,
                                                if (selected) Vpn5gTeal
                                                else Vpn5gOnDark.copy(alpha = 0.18f),
                                                RoundedCornerShape(20.dp),
                                            )
                                            .selectable(
                                                selected = selected,
                                                role = Role.RadioButton,
                                            ) {
                                                onSelectInstagramSafeCountry(group.code)
                                            }
                                            .padding(horizontal = 12.dp, vertical = 7.dp),
                                    ) {
                                        Text(
                                            text = "${group.flag} ${group.nameFa} (${group.servers.size})",
                                            color = if (selected) Color.White else Vpn5gOnDark,
                                            fontSize = 13.sp,
                                        )
                                    }
                                }
                            }
                        }
                        // Session footer (v1.1.11/1.1.14): subscribers
                        // have no 30-minute timer; the gift tier shows
                        // its remaining hours; free shows the countdown.
                        // The verified exit IP shows only after the
                        // tunnel proved real traffic.
                        if (state.isRunning) {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = when {
                                    state.isSubscriber -> stringResource(
                                        R.string.vpn5g_session_unlimited
                                    )
                                    state.isGift -> stringResource(
                                        R.string.vpn5g_gift_remaining_hours,
                                        state.giftRemainingHours,
                                    )
                                    else -> stringResource(
                                        R.string.vpn5g_remaining_time,
                                        formatRemaining(state.remainingMillis),
                                    )
                                },
                                color = Vpn5gOnDark,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            if (state.tunnelState == Vpn5gTunnelState.VERIFIED &&
                                state.verifiedExitIp != null
                            ) {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = state.verifiedExitFlag + " " + stringResource(
                                        R.string.vpn5g_exit_ip,
                                        state.verifiedExitIp,
                                    ),
                                    color = colorPing,
                                    fontSize = 14.sp,
                                )
                            }
                        }
                    }
                }
            }

            // Live tunnel speeds (v1.1.14): tunnel-only (proxy) rates,
            // ~1 s poll; dashes while the counter has no data yet —
            // never a made-up number.
            if (state.isRunning) {
                item {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Vpn5gGlassCard(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.vpn5g_speed_download),
                                color = Vpn5gOnDarkMuted,
                                fontSize = 13.sp,
                            )
                            Text(
                                text = if (state.downloadSpeedBps > 0L) {
                                    state.downloadSpeedBps.toSpeedString()
                                } else {
                                    "—"
                                },
                                color = colorPing,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Vpn5gGlassCard(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.vpn5g_speed_upload),
                                color = Vpn5gOnDarkMuted,
                                fontSize = 13.sp,
                            )
                            Text(
                                text = if (state.uploadSpeedBps > 0L) {
                                    state.uploadSpeedBps.toSpeedString()
                                } else {
                                    "—"
                                },
                                color = colorPing,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }

            // Pro upgrade card (Lantern, v1.1.21): replaces the old
            // premium + redeem banners — one gold-bordered card to
            // Premium, where the plans and the code boxes live.
            // v1.1.22 (fix #3): while ANY subscription is active
            // (gift or sub) the upsell becomes the subscription
            // details card; when it ends, the upsell returns.
            if (hasActiveSubscription(state)) {
                item {
                    Vpn5gSubscriptionDetailsCard(
                        state = state,
                        onOpenPremium = onOpenPremium,
                    )
                }
            } else {
                item {
                    Vpn5gProUpgradeCard(onOpenPremium = onOpenPremium)
                }
            }

            state.tunnelMessage?.let { message ->
                item {
                    Text(
                        text = message,
                        color = Vpn5gOnDark,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Vpn5gTeal.copy(alpha = 0.2f))
                            .padding(12.dp),
                    )
                }
            }

            // Auto-failover notice: shown briefly after an unexpected drop
            // switches the connection to another country's server.
            state.autoFailoverNotice?.let { notice ->
                item {
                    Text(
                        text = notice,
                        color = Vpn5gOnDark,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Vpn5gTeal.copy(alpha = 0.2f))
                            .padding(12.dp),
                    )
                    // Inside item{} so LaunchedEffect runs in a @Composable context.
                    LaunchedEffect(notice) {
                        delay(8_000L)
                        onConsumeAutoFailoverNotice()
                    }
                }
            }

            // Connection failed (v1.1.5 §2): the precise reason, still
            // Disconnected, with a retry. The card only appears in the
            // FAILED state, when lastError is set — and only when there
            // is no manual-failure card: a failed manual pick sets both
            // lastError and manualServerFailed, and the manual card
            // below (reason + return-to-auto) is the only card shown,
            // so the same reason is never shown twice, stacked.
            if (state.connectState == Vpn5gConnectState.FAILED &&
                state.manualServerFailed == null
            ) {
                item(key = "failed_card") {
                    Vpn5gErrorCard(
                        title = stringResource(R.string.vpn5g_connect_failed),
                        body = state.lastError
                            ?: stringResource(R.string.vpn5g_start_failed),
                        primaryLabel = stringResource(R.string.vpn5g_retry),
                        onPrimaryClick = onRetryConnect,
                        secondaryLabel = null,
                        onSecondaryClick = null,
                    )
                }
            }

            // Manual pick failed (v1.1.5 §3): the precise reason for the
            // picked server, with a return-to-auto action. The pick is
            // never silently replaced.
            state.manualServerFailed?.let { failure ->
                item(key = "manual_failed_card") {
                    Vpn5gErrorCard(
                        title = stringResource(
                            R.string.vpn5g_manual_failed_title, failure.serverName
                        ),
                        body = failure.reasonText,
                        primaryLabel = stringResource(R.string.vpn5g_manual_back_to_auto),
                        onPrimaryClick = {
                            onSelectAutoMode()
                            onClearManualFailure()
                        },
                        secondaryLabel = stringResource(R.string.vpn5g_close),
                        onSecondaryClick = onClearManualFailure,
                    )
                }
            }

            // v1.1.29 (Aref's order): another VPN is active on the
            // phone. Informational only — connecting with VPN 5G
            // makes Android stop the other VPN by itself, so the
            // connect switch is never blocked by this.
            if (state.otherVpnActive && !state.isRunning) {
                item {
                    Text(
                        text = stringResource(R.string.vpn5g_other_vpn_notice),
                        color = Vpn5gOnDark,
                        fontSize = 14.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Vpn5gTeal.copy(alpha = 0.2f))
                            .padding(12.dp),
                    )
                }
            }

            state.notice?.let { notice ->
                item {
                    Text(
                        text = notice,
                        color = Vpn5gOnDark,
                        fontSize = 14.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Vpn5gTeal.copy(alpha = 0.2f))
                            .padding(12.dp),
                    )
                }
            }

            // Crash report from an earlier run (v1.1.16): the app died
            // with the "this app has a bug" dialog and left a short
            // report behind. The user can share it with support or
            // dismiss it; nothing is ever uploaded by the app itself.
            if (state.crashReportAvailable) {
                item {
                    Vpn5gCrashReportCard(
                        onShare = onShareCrashReport,
                        onDismiss = onDismissCrashReport,
                    )
                }
            }

            if (state.offline) {
                item {
                    Text(
                        text = stringResource(R.string.vpn5g_offline_cached),
                        color = Vpn5gOnDarkMuted,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            // First sync in progress: show a loading line, never the empty text.
            if (state.isLoading || (state.isRefreshing && state.countries.isEmpty())) {
                item {
                    Text(
                        text = stringResource(R.string.vpn5g_loading_servers),
                        color = Vpn5gOnDarkMuted,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            // Remote menu items (v1.1.38): admin-published links /
            // buttons for the home surface — nothing renders when
            // the list is empty, so older configs are unaffected.
            val homeMenuItems = Vpn5gMenuItems.forPlacement(
                state.menuItems, Vpn5gMenuItems.PLACEMENT_HOME,
            )
            if (homeMenuItems.isNotEmpty()) {
                item {
                    Vpn5gMenuItemsSection(
                        items = homeMenuItems,
                        onOpenUrl = onOpenUrl,
                        onComingSoon = onComingSoon,
                    )
                }
            }

            item {
                Vpn5gFooter()
            }

            item {
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

/**
 * Admin-published app announcement card (v1.1.5): text plus an optional
 * image, shown on the home screen under the notice. Dismissible: the
 * dismiss is owned by the ViewModel (persisted by announcement id or
 * text) and this composable only calls [onDismiss]. The image is loaded
 * with Coil; a failed image hides its slot so the card never shows a
 * blank box — the text always remains.
 */
/**
 * Startup notice (v1.1.21, Aref 2026-11-25): a paged Lantern card on
 * home, shown on EVERY app entry. Page 1 first only — «بعدی» advances
 * one page at a time. The copy is an engaging tour of the real
 * features (20 free servers, 30-minute session, gift codes, Premium
 * countries, auto-connect) — enough reading for about 2 minutes while
 * the server updates in the background. The last page is Terms &
 * Conditions with a checkbox: ticking it persists the acceptance
 * (MMKV — never asked again on later launches) and enables the login
 * button, which opens the login page where the 20 free servers are
 * ready. The close button dismisses the notice for the current session
 * only (the flag is in-memory, so the next launch shows it again).
 * The checkbox row is the single activation node for acceptance (the
 * inner Checkbox's semantics are cleared); the page dots are
 * decoration only, never a focus target.
 */
@Composable
private fun Vpn5gStartupNoticeCard(
    page: Int,
    termsAccepted: Boolean,
    onNext: () -> Unit,
    onAcceptTerms: () -> Unit,
    onOpenLogin: () -> Unit,
    onDismiss: () -> Unit,
) {
    val safePage = page.coerceIn(0, 2)
    val titleRes = when (safePage) {
        0 -> R.string.vpn5g_startup_notice_title1
        1 -> R.string.vpn5g_startup_notice_title2
        else -> R.string.vpn5g_startup_notice_title3
    }
    val bodyRes = when (safePage) {
        0 -> R.string.vpn5g_startup_notice_page1
        1 -> R.string.vpn5g_startup_notice_page2
        else -> R.string.vpn5g_startup_notice_terms
    }
    Vpn5gGlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Vpn5gGlobeIcon(color = Vpn5gTealLight, size = 24.dp)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(titleRes),
                    color = Vpn5gOnDark,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(bodyRes),
                    color = Vpn5gOnDark,
                    fontSize = 14.sp,
                )
            }
        }
        if (safePage >= 2) {
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .toggleable(
                        value = termsAccepted,
                        onValueChange = { onAcceptTerms() },
                        role = Role.Checkbox,
                        enabled = !termsAccepted,
                    ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Checkbox(
                    checked = termsAccepted,
                    onCheckedChange = null,
                    modifier = Modifier.clearAndSetSemantics {},
                    colors = CheckboxDefaults.colors(
                        checkedColor = Vpn5gTeal,
                        uncheckedColor = Vpn5gOnDarkMuted,
                        checkmarkColor = Color.White,
                        disabledCheckedColor = Vpn5gTeal,
                    ),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.vpn5g_startup_notice_accept),
                    color = Vpn5gOnDark,
                    fontSize = 13.sp,
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for (i in 0..2) {
                    Box(
                        modifier = Modifier
                            .size(if (i == safePage) 8.dp else 6.dp)
                            .clip(CircleShape)
                            .background(
                                if (i == safePage) Vpn5gTealLight else Vpn5gOnDarkMuted
                            ),
                    )
                }
            }
            if (safePage >= 2) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onOpenLogin,
                        enabled = termsAccepted,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Vpn5gTeal,
                            contentColor = Color.White,
                            disabledContainerColor = Vpn5gCardBorder,
                            disabledContentColor = Vpn5gOnDarkMuted,
                        ),
                    ) {
                        Text(
                            text = stringResource(R.string.vpn5g_startup_notice_login),
                            fontSize = 14.sp,
                        )
                    }
                    TextButton(onClick = onDismiss) {
                        Text(
                            text = stringResource(R.string.vpn5g_close),
                            color = Vpn5gOnDarkMuted,
                            fontSize = 13.sp,
                        )
                    }
                }
            } else {
                Button(
                    onClick = onNext,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Vpn5gTeal,
                        contentColor = Color.White,
                    ),
                ) {
                    Text(
                        text = stringResource(R.string.vpn5g_next),
                        fontSize = 14.sp,
                    )
                }
            }
        }
    }
}

/**
 * App announcement as a centered overlay (v1.1.42, item 7): the
 * announcement used to sit as an inline card at the bottom of the home
 * list; Aref's order moves it to a modal over ALL content, closed with
 * the X or «بستن». The text + image are ONE focusable node that opens
 * the optional link (same semantics as the old card); dismiss persists
 * via [onDismiss] exactly as before. Text uses the dialog theme colors
 * (like the bell dialog), so it reads in light and dark themes.
 */
@Composable
private fun Vpn5gAnnouncementDialog(
    announcement: AnnouncementRemote,
    onDismiss: () -> Unit,
    onOpenUrl: (String) -> Unit,
) {
    var showImage by remember { mutableStateOf(!announcement.image_url.isNullOrBlank()) }
    val link = announcement.link_url
    // Read once in composable scope: stringResource() is @Composable and
    // cannot be called inside the Modifier.semantics {} lambda below.
    val closeLabel = stringResource(R.string.vpn5g_close)
    AlertDialog(
        onDismissRequest = onDismiss,
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.semantics {
                            contentDescription = closeLabel
                        },
                    ) {
                        Vpn5gCloseIcon(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            size = 22.dp,
                        )
                    }
                }
                Column(
                    modifier = Modifier.then(
                        if (!link.isNullOrBlank()) {
                            Modifier
                                .semantics(mergeDescendants = true) {}
                                .clickable(
                                    onClickLabel = stringResource(R.string.vpn5g_open_link),
                                ) { onOpenUrl(link) }
                        } else {
                            Modifier
                        }
                    ),
                ) {
                    Text(
                        text = announcement.text.orEmpty(),
                        fontSize = 14.sp,
                    )
                    if (showImage) {
                        Spacer(Modifier.height(8.dp))
                        AsyncImage(
                            model = announcement.image_url.orEmpty(),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            onError = { showImage = false },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .clip(RoundedCornerShape(8.dp)),
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.vpn5g_close))
            }
        },
    )
}

/**
 * Crash-report card (v1.1.16): shown on home when an earlier run left
 * a crash report behind. One action shares the short report text
 * with support (the user picks the app); the other deletes it. The
 * app never uploads anything itself.
 */
@Composable
private fun Vpn5gCrashReportCard(
    onShare: () -> Unit,
    onDismiss: () -> Unit,
) {
    Vpn5gGlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = stringResource(R.string.vpn5g_crash_report_title),
                color = Vpn5gOnDark,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.vpn5g_crash_report_body),
                color = Vpn5gOnDarkMuted,
                fontSize = 13.sp,
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onShare,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Vpn5gTeal,
                        contentColor = Color.White,
                    ),
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = stringResource(R.string.vpn5g_crash_report_share),
                        fontSize = 14.sp,
                    )
                }
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = stringResource(R.string.vpn5g_close),
                        color = Vpn5gOnDarkMuted,
                        fontSize = 14.sp,
                    )
                }
            }
        }
    }
}

/**
 * Failure card (v1.1.5 §2–§3): the precise reason in plain words, never
 * a technical error, with a primary action (retry / return to auto) and
 * an optional secondary action (dismiss). Shown only in the FAILED state
 * or when the manual pick failed — the app stays Disconnected behind it.
 */
@Composable
private fun Vpn5gErrorCard(
    title: String,
    body: String,
    primaryLabel: String,
    onPrimaryClick: () -> Unit,
    secondaryLabel: String?,
    onSecondaryClick: (() -> Unit)?,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(colorPingRed.copy(alpha = 0.15f))
            .padding(14.dp),
    ) {
        Text(
            text = title,
            color = Vpn5gOnDark,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = body,
            color = Vpn5gOnDark,
            fontSize = 14.sp,
        )
        Spacer(Modifier.height(12.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Button(
                onClick = onPrimaryClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Vpn5gTeal,
                    contentColor = Color.White,
                ),
                modifier = Modifier.weight(1f),
            ) {
                Text(text = primaryLabel, fontSize = 15.sp)
            }
            if (secondaryLabel != null && onSecondaryClick != null) {
                TextButton(
                    onClick = onSecondaryClick,
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = secondaryLabel,
                        color = Vpn5gTealLight,
                        fontSize = 15.sp,
                    )
                }
            }
        }
    }
}

/**
 * Visual states of the connect switch (v1.1.22, pure): the same
 * connect state machine the circular button showed, mapped to a
 * sliding switch. JVM-tested in [Vpn5gConnectSwitchTest].
 */
internal enum class Vpn5gConnectSwitchVisual {
    OFF,
    CONNECTING,
    ON,
    DISCONNECTING,
    FAILED,
}

/** Pure mapping from the tunnel state machine to the switch visual. */
internal fun connectSwitchVisual(
    connectState: Vpn5gConnectState,
): Vpn5gConnectSwitchVisual {
    return when (connectState) {
        Vpn5gConnectState.CONNECTED -> Vpn5gConnectSwitchVisual.ON
        Vpn5gConnectState.FAILED -> Vpn5gConnectSwitchVisual.FAILED
        Vpn5gConnectState.DISCONNECTING -> Vpn5gConnectSwitchVisual.DISCONNECTING
        Vpn5gConnectState.CHECKING_INTERNET,
        Vpn5gConnectState.FINDING_SERVER,
        Vpn5gConnectState.CONNECTING,
        Vpn5gConnectState.CREATING_TUNNEL,
        Vpn5gConnectState.VERIFYING_TUNNEL,
        Vpn5gConnectState.SWITCHING_SERVER,
        Vpn5gConnectState.RETRYING -> Vpn5gConnectSwitchVisual.CONNECTING
        Vpn5gConnectState.IDLE -> Vpn5gConnectSwitchVisual.OFF
    }
}

/**
 * Sliding on/off connect switch (v1.1.22, fix #1, Lantern style):
 * replaces the circular power button — same tap behaviour
 * ([onClick] = toggleConnect) and the same state machine, only the
 * control shape changes. The thumb slides from off (start) to on
 * (end); while connecting it slides back and forth on a blue track;
 * while connected the track is green with a soft glow; while failed
 * the track is red. The 30-minute session progress stays as a thin
 * bar under the switch while connected. One semantic node
 * (Role.Switch): the on/off state comes from the toggleable, the
 * name is the connect/disconnect action label.
 */
@Composable
private fun Vpn5gConnectSwitch(
    connectState: Vpn5gConnectState,
    remainingFraction: Float?,
    onClick: () -> Unit,
) {
    // Derived from the connect state machine only (v1.1.4 §1, v1.1.5
    // §2): connecting while a tunnel is being created or verified or
    // while the chain is switching servers or retrying, on only once
    // the tunnel is verified, red only while failed. DISCONNECTING
    // slides the thumb back — a tap then just re-asks for the same
    // disconnect (toggleConnect guards on isRunning; no second
    // tunnel can start while one is stopping).
    val visual = connectSwitchVisual(connectState)
    val isOn = visual == Vpn5gConnectSwitchVisual.ON
    // v1.1.23: normal switch size (was 232x68 with a 56 dp thumb —
    // Aref, 2026-11-25: «سویچ روشن خاموش بزرگ هست»).
    val trackWidth = 168.dp
    val trackHeight = 52.dp
    val thumbSize = 40.dp
    // Thumb travel: track width minus thumb minus both side insets.
    val travel = trackWidth - thumbSize - 12.dp
    val trackColor = when (visual) {
        Vpn5gConnectSwitchVisual.ON -> Vpn5gGreen
        Vpn5gConnectSwitchVisual.CONNECTING -> Vpn5gElectricBlue
        Vpn5gConnectSwitchVisual.DISCONNECTING ->
            Vpn5gElectricBlue.copy(alpha = 0.55f)
        Vpn5gConnectSwitchVisual.FAILED -> colorPingRed
        Vpn5gConnectSwitchVisual.OFF -> Color(0xFF2A2A2A)
    }
    val glyphColor = when (visual) {
        Vpn5gConnectSwitchVisual.ON -> Vpn5gGreen
        Vpn5gConnectSwitchVisual.CONNECTING -> Vpn5gElectricBlue
        Vpn5gConnectSwitchVisual.DISCONNECTING -> Vpn5gElectricBlue
        Vpn5gConnectSwitchVisual.FAILED -> colorPingRed
        Vpn5gConnectSwitchVisual.OFF -> Vpn5gOnDarkMuted
    }
    // The thumb slides back and forth while connecting. The infinite
    // transition's value is read ONLY while connecting, so it does
    // not recompose the switch in any other state. (animateFloat, not
    // animateDp: this Compose version has no animateDp on
    // InfiniteTransition.)
    val slideTransition = rememberInfiniteTransition(label = "vpn5g_switch_slide")
    val slideFraction by slideTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "vpn5g_switch_slide_fraction",
    )
    // Settled positions animate once (off ↔ on, on → off while
    // disconnecting); the connecting slide is direct.
    val settledOffset by animateDpAsState(
        targetValue = if (isOn) travel else 0.dp,
        animationSpec = tween(350, easing = FastOutSlowInEasing),
        label = "vpn5g_switch_thumb",
    )
    val thumbOffset = if (visual == Vpn5gConnectSwitchVisual.CONNECTING) {
        travel * slideFraction
    } else {
        settledOffset
    }
    val actionLabel = stringResource(
        if (isOn) {
            R.string.vpn5g_tap_to_disconnect
        } else {
            R.string.vpn5g_tap_to_connect
        },
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Box(
            contentAlignment = Alignment.CenterStart,
            modifier = Modifier
                .shadow(
                    elevation = if (isOn ||
                        visual == Vpn5gConnectSwitchVisual.CONNECTING
                    ) {
                        16.dp
                    } else {
                        0.dp
                    },
                    shape = RoundedCornerShape(50.dp),
                    ambientColor = trackColor.copy(alpha = 0.5f),
                    spotColor = trackColor.copy(alpha = 0.5f),
                )
                .width(trackWidth)
                .height(trackHeight)
                .clip(RoundedCornerShape(50.dp))
                .background(trackColor)
                .toggleable(
                    value = isOn,
                    role = Role.Switch,
                    onValueChange = { onClick() },
                )
                .semantics { contentDescription = actionLabel }
                .padding(6.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .offset(x = thumbOffset)
                    .size(thumbSize)
                    .clip(CircleShape)
                    .background(Color.White),
            ) {
                Vpn5gPowerIcon(color = glyphColor, size = 20.dp)
            }
        }
        // While connected the 30-minute session shows as a thin
        // progress bar under the switch (was the ring arc).
        if (isOn && remainingFraction != null) {
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { remainingFraction.coerceIn(0f, 1f) },
                modifier = Modifier.width(trackWidth),
                color = Vpn5gGreen,
                trackColor = Vpn5gOnDarkMuted.copy(alpha = 0.3f),
            )
        }
    }
}
