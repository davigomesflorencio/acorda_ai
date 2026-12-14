package davi.android.alarmapp.domain.scheduler

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.util.Log
import davi.android.alarmapp.core.Constants
import davi.android.alarmapp.domain.model.Alarm
import davi.android.alarmapp.receivers.AlarmReceiver
import java.util.Calendar

class AlarmScheduler(private val context: Context) {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    @SuppressLint("ScheduleExactAlarm")
    fun schedule(alarm: Alarm) {
        val requestCode = alarm.dbId.toInt()
        // Days removed while editing must not keep ringing
        cancelPendingIntents(requestCode)

        if (alarm.repeatDays.isEmpty()) {
            val calendar = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, alarm.hour)
                set(Calendar.MINUTE, alarm.min)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                if (before(Calendar.getInstance())) {
                    add(Calendar.DATE, 1)
                    Log.d("AlarmScheduler", "Alarm ${alarm.hour}:${alarm.min} id=$requestCode is past, scheduling for tomorrow.")
                }
            }
            val pendingIntent = buildPendingIntent(alarm, requestCode)
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent)
        } else {
            alarm.repeatDays.split(",").filter { it.isNotBlank() }.forEach { dayString ->
                val dayOfWeek = dayOfWeekFor(dayString)
                if (dayOfWeek == -1) return@forEach

                val calendar = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, alarm.hour)
                    set(Calendar.MINUTE, alarm.min)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                    set(Calendar.DAY_OF_WEEK, dayOfWeek)
                    if (before(Calendar.getInstance())) {
                        add(Calendar.WEEK_OF_YEAR, 1)
                    }
                }
                val pendingIntent = buildPendingIntent(alarm, repeatingRequestCode(requestCode, dayOfWeek))
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent)
            }
        }
    }

    @SuppressLint("ScheduleExactAlarm")
    fun snooze(alarm: Alarm, snoozeCount: Int) {
        val calendar = Calendar.getInstance().apply { add(Calendar.MINUTE, Constants.SNOOZE_MINUTES) }
        val pendingIntent = buildPendingIntent(alarm, snoozeRequestCode(alarm.dbId.toInt()), snoozeCount)
        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent)
    }

    fun cancel(alarm: Alarm) {
        val requestCode = alarm.dbId.toInt()

        cancelPendingIntents(requestCode)

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.cancel(requestCode)
    }

    private fun cancelPendingIntents(requestCode: Int) {
        val repeatingRequestCodes = (Calendar.SUNDAY..Calendar.SATURDAY).map { repeatingRequestCode(requestCode, it) }
        (repeatingRequestCodes + requestCode + snoozeRequestCode(requestCode)).forEach {
            val pendingIntent = buildCancelPendingIntent(it)
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }

    // Negative so it never collides with one-time alarms, which use the positive dbId
    private fun repeatingRequestCode(requestCode: Int, dayOfWeek: Int): Int = -(requestCode * 10 + dayOfWeek)

    // Slot 0 is free because Calendar days go from 1 to 7
    private fun snoozeRequestCode(requestCode: Int): Int = repeatingRequestCode(requestCode, 0)

    private fun buildPendingIntent(alarm: Alarm, requestCode: Int, snoozeCount: Int = 0): PendingIntent {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = Constants.NOTIFICATION_INTENT_ACTION_START_ALARM
            putExtra(Constants.ALARM_ID_EXTRA, alarm.dbId)
            putExtra(Constants.EXTRA_ALARM_TIME_HOUR, alarm.hour)
            putExtra(Constants.EXTRA_ALARM_TIME_MINUTE, alarm.min)
            putExtra(Constants.EXTRA_ALARM_SOUND_ENABLED, alarm.soundActive)
            putExtra(Constants.EXTRA_ALARM_VIBRATION_ENABLED, alarm.vibration)
            putExtra(Constants.EXTRA_ALARM_RINGTONE_URI, alarm.ringtone)
            putExtra(Constants.EXTRA_ALARM_LABEL, alarm.name)
            putExtra(Constants.EXTRA_SNOOZE_COUNT, snoozeCount)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun buildCancelPendingIntent(requestCode: Int): PendingIntent {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = Constants.NOTIFICATION_INTENT_ACTION_START_ALARM
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    // The Portuguese keys were saved by old versions
    fun dayOfWeekFor(element: String): Int = when (element) {
        Constants.DAY_MON, "SEG" -> Calendar.MONDAY
        Constants.DAY_TUE, "TER" -> Calendar.TUESDAY
        Constants.DAY_WED, "QUA" -> Calendar.WEDNESDAY
        Constants.DAY_THU, "QUI" -> Calendar.THURSDAY
        Constants.DAY_FRI, "SEX" -> Calendar.FRIDAY
        Constants.DAY_SAT, "SAB" -> Calendar.SATURDAY
        Constants.DAY_SUN, "DOM" -> Calendar.SUNDAY
        else -> -1
    }
}