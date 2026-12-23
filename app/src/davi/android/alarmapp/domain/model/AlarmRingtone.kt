package davi.android.alarmapp.domain.model

data class AlarmRingtone(
    val title: String,
    val uri: String?,
    val isDefault: Boolean = false
)
