package davi.android.alarmapp.service

import android.Manifest
import android.app.Service
import android.content.Intent
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import androidx.annotation.RequiresPermission
import davi.android.alarmapp.AlarmActivity
import davi.android.alarmapp.core.Constants
import davi.android.alarmapp.core.alarmLabel
import davi.android.alarmapp.core.alarmTime
import davi.android.alarmapp.domain.notification.ManagerAlarmNotification
import davi.android.alarmapp.domain.vibration.ManagerVibrationAndSound
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.koin.android.ext.android.inject

// Rings while it is running: Android 17 mutes background sound outside a foreground service
class AlarmService : Service() {

    private val managerVibrationAndSound: ManagerVibrationAndSound by inject()

    override fun onBind(intent: Intent?): IBinder? = null

    @RequiresPermission(Manifest.permission.VIBRATE)
    override fun onStartCommand(intent: Intent, flags: Int, startId: Int): Int {
        val alarmId = intent.getLongExtra(Constants.ALARM_ID_EXTRA, -1)
        val snoozeCount = intent.getIntExtra(Constants.EXTRA_SNOOZE_COUNT, 0)
        startForeground(
            alarmId.toInt(),
            ManagerAlarmNotification(this).getNotificationBuilder(
                "${intent.alarmLabel(this)} : ${intent.alarmTime(this)}", alarmId, snoozeCount, intent
            ).build()
        )
        ringing.value = true
        // The system ignores this when the app is not on screen, and Wear OS has no full-screen notifications:
        // in that case the screen opens from the notification
        startActivity(AlarmActivity.intent(this, intent))

        // Another alarm may still be ringing
        silence()
        managerVibrationAndSound.init()
        managerVibrationAndSound.setRingtone(intent.getStringExtra(Constants.EXTRA_ALARM_RINGTONE_URI) ?: "")
        if (intent.getBooleanExtra(Constants.EXTRA_ALARM_SOUND_ENABLED, true))
            managerVibrationAndSound.playRingTone()
        if (intent.getBooleanExtra(Constants.EXTRA_ALARM_VIBRATION_ENABLED, true))
            managerVibrationAndSound.vibrateDevice()

        // Saves battery when nobody answers; does nothing if a newer alarm started meanwhile
        Handler(Looper.getMainLooper()).postDelayed({ stopSelf(startId) }, Constants.RING_TIMEOUT_MILLIS)
        return START_NOT_STICKY
    }

    @RequiresPermission(Manifest.permission.VIBRATE)
    override fun onDestroy() {
        silence()
        ringing.value = false
        super.onDestroy()
    }

    @RequiresPermission(Manifest.permission.VIBRATE)
    private fun silence() {
        managerVibrationAndSound.stopRingTone()
        managerVibrationAndSound.cancelVibrate()
    }

    companion object {
        private val ringing = MutableStateFlow(false)
        val isRinging = ringing.asStateFlow()
    }
}
