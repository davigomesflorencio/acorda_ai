package davi.android.alarmapp.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import davi.android.alarmapp.core.Constants
import davi.android.alarmapp.domain.worker.WorkerFunctions

class WorkerTriggerReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        if (action != Constants.ACTION_STOP_ALARM && action != Constants.ACTION_SNOOZE_ALARM) return

        WorkerFunctions.startAlarmWorker(
            context,
            action,
            alarmId = intent.getLongExtra(Constants.ALARM_ID_EXTRA, -1),
            snoozeCount = intent.getIntExtra(Constants.EXTRA_SNOOZE_COUNT, 0)
        )
    }
}
