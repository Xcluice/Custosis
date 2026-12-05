package com.xcluice.custosis.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import com.xcluice.custosis.MainActivity
import com.xcluice.custosis.R
import com.xcluice.custosis.data.CustosisPrefs
import com.xcluice.custosis.widget.CountdownWidgetProvider

class CountdownTickerService : Service() {

    private val handler = Handler(Looper.getMainLooper())
    private var isScreenOn = true
    private var isTicking = false

    private val tickRunnable = object : Runnable {
        override fun run() {
            if (!isScreenOn || !CountdownWidgetProvider.hasActiveWidgets(this@CountdownTickerService)) {
                isTicking = false
                if (!CountdownWidgetProvider.hasActiveWidgets(this@CountdownTickerService)) {
                    stopSelf()
                }
                return
            }
            CountdownWidgetProvider.updateAll(this@CountdownTickerService)
            val cfg = CustosisPrefs.getCountdown(this@CountdownTickerService)
            val delayMs = if (cfg.liveSeconds) {
                1000L - (System.currentTimeMillis() % 1000L)
            } else {
                60000L - (System.currentTimeMillis() % 60000L)
            }
            handler.postDelayed(this, delayMs.coerceAtLeast(250L))
        }
    }

    private val screenReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                Intent.ACTION_SCREEN_ON, Intent.ACTION_USER_PRESENT -> {
                    isScreenOn = true
                    startTicking()
                }
                Intent.ACTION_SCREEN_OFF -> {
                    isScreenOn = false
                    stopTicking()
                }
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        createChannel()
        val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
        isScreenOn = pm.isInteractive

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_USER_PRESENT)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(screenReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            registerReceiver(screenReceiver, filter)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val notification = buildNotification()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }

        if (!CountdownWidgetProvider.hasActiveWidgets(this)) {
            stopSelf()
            return START_NOT_STICKY
        }

        if (isScreenOn) {
            startTicking()
        }
        return START_STICKY
    }

    private fun startTicking() {
        if (isTicking) return
        isTicking = true
        handler.removeCallbacks(tickRunnable)
        handler.post(tickRunnable)
    }

    private fun stopTicking() {
        isTicking = false
        handler.removeCallbacks(tickRunnable)
    }

    override fun onDestroy() {
        stopTicking()
        try {
            unregisterReceiver(screenReceiver)
        } catch (_: Exception) {
        }
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createChannel() {
        val mgr = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Custosis Live Widget",
            NotificationManager.IMPORTANCE_MIN
        ).apply {
            description = "Keeps your home screen countdown live while the screen is on"
            setShowBadge(false)
        }
        mgr.createNotificationChannel(channel)
    }

    private fun buildNotification(): Notification {
        val openIntent = Intent(this, MainActivity::class.java)
        val pi = PendingIntent.getActivity(
            this,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Custosis Countdown Active")
            .setContentText("Updating home screen widget while screen is awake")
            .setPriority(NotificationCompat.PRIORITY_MIN)
            .setOngoing(true)
            .setSilent(true)
            .setContentIntent(pi)
            .build()
    }

    companion object {
        private const val CHANNEL_ID = "custosis_ticker_channel"
        private const val NOTIFICATION_ID = 4041

        fun syncState(context: Context) {
            if (CountdownWidgetProvider.hasActiveWidgets(context)) {
                start(context)
            } else {
                stop(context)
            }
        }

        fun start(context: Context) {
            try {
                val intent = Intent(context, CountdownTickerService::class.java)
                context.startForegroundService(intent)
            } catch (_: Exception) {
            }
        }

        fun stop(context: Context) {
            try {
                context.stopService(Intent(context, CountdownTickerService::class.java))
            } catch (_: Exception) {
            }
        }
    }
}
