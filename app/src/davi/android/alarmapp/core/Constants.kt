package davi.android.alarmapp.core

object Constants {
    const val TAG_ALARM_WORKER = "TAG_ALARM_WORKER"
    const val NOTIFICATION_INTENT_ACTION_START_ALARM = "xing.dev.alarm.start"
    const val NOTIFICATION_ID = 0
    const val CHANNEL_ID = "alarm_chat_channel"
    const val ACTION_STOP_ALARM = "ACTION_STOP_ALARM"
    const val ACTION_SNOOZE_ALARM = "ACTION_SNOOZE_ALARM"
    const val ALARM_ID_EXTRA = "alarm_id_extra"

    const val EXTRA_ALARM_TIME_HOUR = "EXTRA_ALARM_TIME_HOUR"
    const val EXTRA_ALARM_TIME_MINUTE = "EXTRA_ALARM_TIME_MINUTE"
    const val EXTRA_ALARM_SOUND_ENABLED = "EXTRA_ALARM_SOUND_ENABLED"
    const val EXTRA_ALARM_VIBRATION_ENABLED = "EXTRA_ALARM_VIBRATION_ENABLED"
    const val EXTRA_ALARM_RINGTONE_URI = "EXTRA_ALARM_RINGTONE_URI"
    const val EXTRA_ALARM_LABEL = "EXTRA_ALARM_LABEL"
    const val EXTRA_SNOOZE_COUNT = "EXTRA_SNOOZE_COUNT"

    const val SNOOZE_MINUTES = 5
    const val MAX_SNOOZES = 3
    const val WAKE_SCREEN_MILLIS = 10_000L
    const val SCREEN_ON_DELAY_MILLIS = 1_000L
    const val RING_TIMEOUT_MILLIS = 10 * 60 * 1000L

    // Value saved when the user picks "silent": the picker returns a null Uri
    const val SILENT_RINGTONE = "null"

    // Keys saved in Alarm.repeatDays: changing or translating them breaks saved alarms
    const val DAY_MON = "MON"
    const val DAY_TUE = "TUE"
    const val DAY_WED = "WED"
    const val DAY_THU = "THU"
    const val DAY_FRI = "FRI"
    const val DAY_SAT = "SAT"
    const val DAY_SUN = "SUN"
    val WEEK_DAYS = listOf(DAY_MON, DAY_TUE, DAY_WED, DAY_THU, DAY_FRI, DAY_SAT, DAY_SUN)
}