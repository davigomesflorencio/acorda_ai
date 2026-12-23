package davi.android.alarmapp.domain.repository

import davi.android.alarmapp.domain.model.AlarmRingtone

interface RingtoneRepository {
    fun getAlarmRingtones(): List<AlarmRingtone>
}
