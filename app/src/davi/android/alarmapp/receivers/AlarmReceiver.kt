package davi.android.alarmapp.receivers

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.annotation.RequiresPermission
import davi.android.alarmapp.core.Constants
import davi.android.alarmapp.domain.notification.ManagerAlarmNotification
import davi.android.alarmapp.domain.usecase.RescheduleRepeatingAlarmUseCase
import davi.android.alarmapp.domain.vibration.ManagerVibrationAndSound
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import java.util.Locale


class AlarmReceiver : BroadcastReceiver(), KoinComponent {

    private val managerVibrationAndSound: ManagerVibrationAndSound by inject()
    private val rescheduleRepeatingAlarmUseCase: RescheduleRepeatingAlarmUseCase by inject()

    @RequiresPermission(Manifest.permission.VIBRATE)
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Constants.NOTIFICATION_INTENT_ACTION_START_ALARM) {
            val alarmId = intent.getLongExtra(Constants.ALARM_ID_EXTRA, -1)
            rescheduleNextWeek(alarmId)
            val hour = intent.getIntExtra(Constants.EXTRA_ALARM_TIME_HOUR, -1)
            val minute = intent.getIntExtra(Constants.EXTRA_ALARM_TIME_MINUTE, -1)
            val isSoundEnabled = intent.getBooleanExtra(Constants.EXTRA_ALARM_SOUND_ENABLED, true) // Default to true if not found
            val isVibrationEnabled = intent.getBooleanExtra(Constants.EXTRA_ALARM_VIBRATION_ENABLED, true) // Default to true if not found
            val alarmRingtone = intent.getStringExtra(Constants.EXTRA_ALARM_RINGTONE_URI) ?: ""
            val alarmLabel = intent.getStringExtra(Constants.EXTRA_ALARM_LABEL) ?: "Alarm"

            val formattedTime = if (hour != -1 && minute != -1) {
                String.format(Locale.getDefault(), "%02d:%02d", hour, minute)
            } else {
                "Alarm"
            }

            managerVibrationAndSound.init()
            managerVibrationAndSound.setRingtone(alarmRingtone)

            if (isSoundEnabled)
                managerVibrationAndSound.playRingTone()
            if (isVibrationEnabled)
                managerVibrationAndSound.vibrateDevice()

            sendNotification(context, "Alarm : $formattedTime", alarmId, intent.getIntExtra(Constants.EXTRA_SNOOZE_COUNT, 0))

        } else if (intent.action == Constants.NOTIFICATION_INTENT_ACTION_STOP_ALARM) {
            val alarmId = intent.getIntExtra(Constants.EXTRA_ALARM_ID, -1) // Get ID if needed
            val hour = intent.getIntExtra(Constants.EXTRA_ALARM_TIME_HOUR, -1)
            val minute = intent.getIntExtra(Constants.EXTRA_ALARM_TIME_MINUTE, -1)
            val isSoundEnabled = intent.getBooleanExtra(Constants.EXTRA_ALARM_SOUND_ENABLED, true) // Default to true if not found
            val isVibrationEnabled = intent.getBooleanExtra(Constants.EXTRA_ALARM_VIBRATION_ENABLED, true) // Default to true if not found
            val alarmLabel = intent.getStringExtra(Constants.EXTRA_ALARM_LABEL) ?: "Alarm"

            if (isSoundEnabled)
                managerVibrationAndSound.stopRingTone()
            if (isVibrationEnabled)
                managerVibrationAndSound.cancelVibrate()

        }
    }

    private fun rescheduleNextWeek(alarmId: Long) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                rescheduleRepeatingAlarmUseCase(alarmId)
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun sendNotification(context: Context, body: String, alarmId: Long, snoozeCount: Int) {
        val managerAlarmNotification = ManagerAlarmNotification(context)
        val notification = managerAlarmNotification.getNotificationBuilder(body, alarmId, snoozeCount).build()
        managerAlarmNotification.getManager().notify(alarmId.toInt(), notification)
    }
}

