package davi.android.alarmapp.worker.worker

import android.content.Context
import android.content.Intent
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import davi.android.alarmapp.core.Constants
import davi.android.alarmapp.domain.usecase.SnoozeAlarmUseCase
import davi.android.alarmapp.service.AlarmService
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class AlarmWorker(
    context: Context, workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams), KoinComponent {

    private val snoozeAlarmUseCase: SnoozeAlarmUseCase by inject()

    override suspend fun doWork(): Result {
        if (Thread.interrupted())
            throw InterruptedException()

        val action = inputData.getString("action")

        if (action == Constants.ACTION_STOP_ALARM) {
            applicationContext.stopService(Intent(applicationContext, AlarmService::class.java))
        } else if (action == Constants.ACTION_SNOOZE_ALARM) {
            snoozeAlarm()
        }
        return Result.success()
    }

    private suspend fun snoozeAlarm() {
        applicationContext.stopService(Intent(applicationContext, AlarmService::class.java))

        val alarmId = inputData.getLong(Constants.ALARM_ID_EXTRA, -1)
        snoozeAlarmUseCase(alarmId, inputData.getInt(Constants.EXTRA_SNOOZE_COUNT, 0))
    }
}
