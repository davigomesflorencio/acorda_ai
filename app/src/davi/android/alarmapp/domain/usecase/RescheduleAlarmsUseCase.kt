package davi.android.alarmapp.domain.usecase

import davi.android.alarmapp.domain.repository.AlarmRepository
import davi.android.alarmapp.domain.scheduler.AlarmScheduler
import kotlinx.coroutines.flow.first

class RescheduleAlarmsUseCase(
    private val repository: AlarmRepository,
    private val scheduler: AlarmScheduler,
) {
    // disabled=true significa alarme ATIVO no modelo de dados deste projeto
    suspend operator fun invoke() {
        repository.getAlarms().first()
            .filter { it.disabled }
            .forEach { scheduler.schedule(it) }
    }
}
