package davi.android.alarmapp.domain.usecase

import davi.android.alarmapp.core.Constants
import davi.android.alarmapp.domain.repository.AlarmRepository
import davi.android.alarmapp.domain.scheduler.AlarmScheduler

class SnoozeAlarmUseCase(
    private val repository: AlarmRepository,
    private val scheduler: AlarmScheduler,
) {
    suspend operator fun invoke(id: Long, snoozeCount: Int) {
        if (snoozeCount >= Constants.MAX_SNOOZES) return
        val alarm = repository.getAlarmById(id) ?: return
        scheduler.snooze(alarm, snoozeCount + 1)
    }
}
