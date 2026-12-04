package com.example.audio

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale
import com.example.model.Lang
import com.example.model.Strings

class AudioEngineService : Service() {

    companion object {
        const val ACTION_START = "com.example.audio.ACTION_START"
        const val ACTION_PAUSE = "com.example.audio.ACTION_PAUSE"
        const val ACTION_STOP = "com.example.audio.ACTION_STOP"
        private const val CHANNEL_ID = "neurowave_playback_channel"
        private const val NOTIFICATION_ID = 7830

        fun startPlayback(context: Context) {
            val intent = Intent(context, AudioEngineService::class.java).apply {
                action = ACTION_START
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun pausePlayback(context: Context) {
            val intent = Intent(context, AudioEngineService::class.java).apply {
                action = ACTION_PAUSE
            }
            context.startService(intent)
        }

        fun stopPlayback(context: Context) {
            val intent = Intent(context, AudioEngineService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }
    }

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var notificationUpdateJob: Job? = null
    private var wakeLock: PowerManager.WakeLock? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        AudioEngine.onSessionFinishedCallback = {
            releaseWakeLock()
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                acquireWakeLock()
                startForegroundWithType(buildNotification())
                AudioEngine.start()
                startNotificationTicker()
            }
            ACTION_PAUSE -> {
                AudioEngine.pause()
                notificationUpdateJob?.cancel()
                releaseWakeLock()
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
            ACTION_STOP -> {
                AudioEngine.stopAndReset()
                notificationUpdateJob?.cancel()
                releaseWakeLock()
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        notificationUpdateJob?.cancel()
        releaseWakeLock()
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun startForegroundWithType(notification: Notification) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun startNotificationTicker() {
        notificationUpdateJob?.cancel()
        notificationUpdateJob = serviceScope.launch {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            while (isActive) {
                delay(1500)
                if (!AudioEngine.status.value.isPlaying) break
                nm.notify(NOTIFICATION_ID, buildNotification())
            }
        }
    }

    private fun buildNotification(): Notification {
        val status = AudioEngine.status.value
        val params = AudioEngine.getParams()

        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPending = PendingIntent.getActivity(
            this,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(this, AudioEngineService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPending = PendingIntent.getService(
            this,
            1,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Die Benachrichtigung entsteht ausserhalb von Compose, daher kommt die
        // Sprache ueber die DspParams aus dem ViewModel.
        val s = Strings.of(if (params.isEnglish) Lang.EN else Lang.DE)
        val timerText = if (status.isInfinite) {
            "∞ ${s.studioEndless}"
        } else {
            val mins = status.remainingSeconds / 60
            val secs = status.remainingSeconds % 60
            val rest = if (params.isEnglish) "left" else "verbleibend"
            String.format(s.locale, "%02d:%02d $rest", mins, secs)
        }
        val stagePrefix = if (status.totalStages > 0) {
            "${s.statusPhase} ${status.activeStageIndex + 1}/${status.totalStages}: ${status.activeStageLabel} · "
        } else ""
        val freqText = String.format(
            s.locale,
            "%s%.2f Hz %s · %s",
            stagePrefix,
            status.activeBeatHz,
            params.mode.shortName,
            timerText
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(params.activeProgramName ?: getString(R.string.notification_title))
            .setContentText(freqText)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentIntent(openPending)
            .setOngoing(true)
            .setSilent(true)
            .addAction(0, getString(R.string.notification_stop), stopPending)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = getString(R.string.notification_channel_desc)
                setShowBadge(false)
            }
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(channel)
        }
    }

    private fun acquireWakeLock() {
        if (wakeLock == null) {
            val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
            wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "NeuroWave::MeditationAudioLock")
        }
        if (wakeLock?.isHeld == false) {
            wakeLock?.acquire(4 * 60 * 60 * 1000L) // up to 4 hours max safety timeout
        }
    }

    private fun releaseWakeLock() {
        try {
            if (wakeLock?.isHeld == true) {
                wakeLock?.release()
            }
        } catch (_: Throwable) {
        }
    }
}
