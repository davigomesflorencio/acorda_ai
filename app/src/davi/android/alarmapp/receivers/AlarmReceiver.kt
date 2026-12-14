package davi.android.alarmapp.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.PowerManager
import davi.android.alarmapp.core.Constants
import davi.android.alarmapp.domain.usecase.RescheduleRepeatingAlarmUseCase
import davi.android.alarmapp.service.AlarmService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class AlarmReceiver : BroadcastReceiver(), KoinComponent {

    private val rescheduleRepeatingAlarmUseCase: RescheduleRepeatingAlarmUseCase by inject()

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Constants.NOTIFICATION_INTENT_ACTION_START_ALARM) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                wakeScreen(context)
                context.startForegroundService(Intent(context, AlarmService::class.java).putExtras(intent))
                rescheduleRepeatingAlarmUseCase(intent.getLongExtra(Constants.ALARM_ID_EXTRA, -1))
            } finally {
                pendingResult.finish()
            }
        }
    }

    // Galaxy Watch blocks the alarm screen while the display is off, so it must be on before the notification
    @Suppress("DEPRECATION") // setTurnScreenOn, the replacement, needs an activity that is already open
    private suspend fun wakeScreen(context: Context) {
        val powerManager = context.getSystemService(PowerManager::class.java)
        if (powerManager.isInteractive) return

        powerManager.newWakeLock(
            PowerManager.SCREEN_BRIGHT_WAKE_LOCK or PowerManager.ACQUIRE_CAUSES_WAKEUP, "acordai:alarm"
        ).acquire(Constants.WAKE_SCREEN_MILLIS)
        delay(Constants.SCREEN_ON_DELAY_MILLIS)
    }
}
