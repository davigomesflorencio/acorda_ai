package davi.android.alarmapp.core

import android.content.Context
import android.content.Intent
import davi.android.alarmapp.R
import java.util.Locale

fun Intent.alarmLabel(context: Context): String =
    getStringExtra(Constants.EXTRA_ALARM_LABEL)?.ifBlank { null } ?: context.getString(R.string.alarm)

fun Intent.alarmTime(context: Context): String {
    val hour = getIntExtra(Constants.EXTRA_ALARM_TIME_HOUR, -1)
    val minute = getIntExtra(Constants.EXTRA_ALARM_TIME_MINUTE, -1)
    return if (hour != -1 && minute != -1) {
        String.format(Locale.getDefault(), "%02d:%02d", hour, minute)
    } else {
        context.getString(R.string.alarm)
    }
}
