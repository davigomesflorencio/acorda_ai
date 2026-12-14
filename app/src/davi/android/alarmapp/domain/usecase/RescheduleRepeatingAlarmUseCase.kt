package davi.android.alarmapp.domain.usecase

import davi.android.alarmapp.domain.repository.AlarmRepository
import davi.android.alarmapp.domain.scheduler.AlarmScheduler

class RescheduleRepeatingAlarmUseCase(
    private val repository: AlarmRepository,
    private val scheduler: AlarmScheduler,
) {
    // disabled=true significa alarme ATIVO no modelo de dados deste projeto
    suspend operator fun invoke(id: Long) {
        val alarm = repository.getAlarmById(id) ?: return
        if (alarm.disabled && alarm.repeatDays.isNotBlank()) {
            scheduler.schedule(alarm)
        }
    }
}
