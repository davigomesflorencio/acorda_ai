package davi.android.alarmapp.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import davi.android.alarmapp.core.Constants
import davi.android.alarmapp.domain.usecase.RescheduleRepeatingAlarmUseCase
import davi.android.alarmapp.service.AlarmService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class AlarmReceiver : BroadcastReceiver(), KoinComponent {

    private val rescheduleRepeatingAlarmUseCase: RescheduleRepeatingAlarmUseCase by inject()

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Constants.NOTIFICATION_INTENT_ACTION_START_ALARM) return

        rescheduleNextWeek(intent.getLongExtra(Constants.ALARM_ID_EXTRA, -1))
        context.startForegroundService(Intent(context, AlarmService::class.java).putExtras(intent))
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
}
