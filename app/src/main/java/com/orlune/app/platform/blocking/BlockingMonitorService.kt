package com.orlune.app.platform.blocking

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.orlune.app.OrluneApplication
import com.orlune.app.R
import com.orlune.app.core.recovery.recoverFromException
import com.orlune.app.core.domain.focus.FocusSessionEngine
import com.orlune.app.core.domain.focus.FocusSessionState
import com.orlune.app.core.domain.focus.effectiveFocusNotificationState
import com.orlune.app.core.domain.rules.BlockDecision
import com.orlune.app.platform.notifications.FocusZenRuleController
import com.orlune.app.platform.usage.UsageAccessPermission
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Foreground-service polling loop — the platform's own documented mechanism for
 * enforcement without AccessibilityService (`docs/android-platform-capabilities.md`).
 * Only ever runs while needed: started explicitly (debug UI) or automatically at app
 * cold start when a rule or focus session already exists (see [OrluneApplication]),
 * and self-stops the moment there's nothing left to enforce (see [hasWorkToEnforce])
 * or a required permission is gone — never an unconditional forever-loop.
 */
class BlockingMonitorService : Service() {

    private val job = Job()
    private val scope = CoroutineScope(Dispatchers.Default + job)

    private var monitorLoop: Job? = null
    private lateinit var overlayController: BlockOverlayController

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        overlayController = BlockOverlayController(
            context = this,
            onSnooze = { packageName, minutes ->
                scope.launch {
                    recoverFromException(onFailure = { error ->
                        Log.w(TAG, "Could not save the snooze", error)
                        withContext(Dispatchers.Main) {
                            Toast.makeText(applicationContext, "Could not save the snooze. Try again.", Toast.LENGTH_SHORT).show()
                        }
                    }) {
                        (application as OrluneApplication).ruleRepository.snooze(packageName, minutes)
                        Unit
                    }
                }
            }
        )
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        try {
            val notification = buildNotification()
            ServiceCompat.startForeground(
                this,
                NOTIFICATION_ID,
                notification,
                // FOREGROUND_SERVICE_TYPE_SPECIAL_USE didn't exist before API 34 — passing
                // it on older OS versions can throw "Invalid foreground service type".
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
                } else {
                    0
                }
            )
        } catch (e: Exception) {
            // Fail safe: if the OS refuses to promote us to foreground for any reason,
            // stop rather than run an unpromoted/likely-to-be-killed service silently.
            Log.w(TAG, "Android did not allow foreground monitoring", e)
            stopSelf()
            return START_NOT_STICKY
        }
        startMonitoringLoop()
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        job.cancel()
        overlayController.hide()
        FocusZenRuleController.reconcile(applicationContext, null)
        super.onDestroy()
    }

    private fun startMonitoringLoop() {
        if (monitorLoop?.isActive == true) return
        monitorLoop = scope.launch {
            val app = application as OrluneApplication
            while (isActive) {
                tick(app)
                delay(POLL_INTERVAL_MILLIS)
            }
        }
    }

    private suspend fun tick(app: OrluneApplication) {
        recoverFromException(onFailure = { error ->
            withContext(Dispatchers.Main) { overlayController.hide() }
            FocusZenRuleController.reconcile(applicationContext, null)
            Log.w(TAG, "Monitoring tick failed; restrictions released", error)
        }) {
            if (!UsageAccessPermission.isGranted(applicationContext) || !OverlayPermission.isGranted(applicationContext)) {
                withContext(Dispatchers.Main) { overlayController.hide() }
                FocusZenRuleController.reconcile(applicationContext, null)
                stopSelf()
                return
            }
            if (!hasWorkToEnforce(app)) {
                // One last reconciliation before stopping: a session that just ended or
                // was just cancelled (Stop Focus) needs its Zen rule turned off on this
                // very tick — there is no next tick to do it once the service stops, so
                // skipping this would leave the rule stuck active indefinitely.
                withContext(Dispatchers.Main) { overlayController.hide() }
                FocusZenRuleController.reconcile(applicationContext, null)
                stopSelf()
                return
            }

            app.usageRepository.processNewEvents()
            app.focusSessionRepository.reconcileActiveSessions()
            reconcileNotificationPolicy(app)

            val outcome = app.blockingRepository.evaluate()

            val packageName = outcome.packageName
            when {
                outcome.decision == BlockDecision.BLOCK && packageName != null -> {
                    val storedLabel = app.database.appDao().get(packageName)?.label
                    val live = app.installedAppLister.resolveDisplayInfo(packageName)
                    val info = BlockInfo(
                        packageName = packageName,
                        label = live?.label ?: storedLabel?.takeIf { it.isNotBlank() && it != packageName } ?: packageName,
                        icon = live?.icon,
                        reason = outcome.reason
                    )
                    // WindowManager.addView/removeView require a thread with a Looper.
                    withContext(Dispatchers.Main) {
                        if (UsageAccessPermission.isGranted(applicationContext)) overlayController.show(info)
                        else overlayController.hide()
                    }
                }
                else -> withContext(Dispatchers.Main) { overlayController.hide() }
            }
        }
    }

    private suspend fun reconcileNotificationPolicy(app: OrluneApplication) {
        val allSessions = app.database.focusSessionDao().getOpenSessions()
        val effectiveNotificationState = effectiveFocusNotificationState(allSessions, System.currentTimeMillis())
        FocusZenRuleController.reconcile(applicationContext, effectiveNotificationState?.policy)
    }

    /**
     * Whether there's any reason to keep polling: a `Rule` row, or a focus session
     * that's either currently active or still scheduled for later (a `SCHEDULED`
     * session must keep the service alive so it can actually reach `ACTIVE` once its
     * start time arrives — self-stopping early would strand it forever).
     */
    private suspend fun hasWorkToEnforce(app: OrluneApplication): Boolean {
        if (app.database.ruleDao().observeAll().first().isNotEmpty()) return true
        val now = System.currentTimeMillis()
        return app.database.focusSessionDao().getOpenSessions().any {
            val state = FocusSessionEngine.stateOf(it, now)
            state == FocusSessionState.ACTIVE || state == FocusSessionState.SCHEDULED
        }
    }

    private fun createNotificationChannel() {
        val manager = getSystemService(NotificationManager::class.java)
        val channel = NotificationChannel(
            CHANNEL_ID,
            "App blocking",
            NotificationManager.IMPORTANCE_MIN
        ).apply {
            description = "Shows while Orlune is actively enforcing a rule"
        }
        manager.createNotificationChannel(channel)
    }

    private fun buildNotification(): Notification =
        NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Orlune is active")
            .setContentText("Enforcing your app rules")
            .setSmallIcon(R.mipmap.ic_launcher)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_MIN)
            .build()

    companion object {
        private const val TAG = "BlockingMonitor"
        private const val CHANNEL_ID = "blocking_monitor"
        private const val NOTIFICATION_ID = 1001

        /** Within the platform doc's 2-5s target latency window while monitoring is active. */
        private const val POLL_INTERVAL_MILLIS = 3_000L

        fun start(context: Context) {
            try {
                context.startForegroundService(Intent(context, BlockingMonitorService::class.java))
            } catch (error: RuntimeException) {
                Log.w(TAG, "Could not start foreground monitoring", error)
                Handler(Looper.getMainLooper()).post {
                    Toast.makeText(context.applicationContext, "App blocking could not start. Reopen Orlune and try again.", Toast.LENGTH_SHORT).show()
                }
            }
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, BlockingMonitorService::class.java))
        }
    }
}
