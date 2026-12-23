package davi.android.alarmapp.domain.usecase

import davi.android.alarmapp.domain.model.AlarmRingtone
import davi.android.alarmapp.domain.repository.RingtoneRepository

class GetAlarmRingtonesUseCase(private val repository: RingtoneRepository) {
    operator fun invoke(): List<AlarmRingtone> = repository.getAlarmRingtones()
}
