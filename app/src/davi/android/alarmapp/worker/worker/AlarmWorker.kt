package davi.android.alarmapp.worker.worker

import android.Manifest
import android.app.NotificationManager
import android.content.Context
import androidx.annotation.RequiresPermission
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import davi.android.alarmapp.core.Constants
import davi.android.alarmapp.domain.usecase.SnoozeAlarmUseCase
import davi.android.alarmapp.domain.vibration.ManagerVibrationAndSound
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class AlarmWorker(
    context: Context, workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams), KoinComponent {

    private val managerVibrationAndSound: ManagerVibrationAndSound by inject()
    private val snoozeAlarmUseCase: SnoozeAlarmUseCase by inject()

    @RequiresPermission(Manifest.permission.VIBRATE)
    override suspend fun doWork(): Result {
        if (Thread.interrupted())
            throw InterruptedException()

        val action = inputData.getString("action")

        if (action == Constants.ACTION_STOP_ALARM) {
            managerVibrationAndSound.stopRingTone()
            managerVibrationAndSound.cancelVibrate()
        } else if (action == Constants.ACTION_SNOOZE_ALARM) {
            snoozeAlarm()
        }
        return Result.success()
    }

    @RequiresPermission(Manifest.permission.VIBRATE)
    private suspend fun snoozeAlarm() {
        managerVibrationAndSound.stopRingTone()
        managerVibrationAndSound.cancelVibrate()

        val alarmId = inputData.getLong(Constants.ALARM_ID_EXTRA, -1)
        val notificationManager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.cancel(alarmId.toInt())

        snoozeAlarmUseCase(alarmId, inputData.getInt(Constants.EXTRA_SNOOZE_COUNT, 0))
    }
}
