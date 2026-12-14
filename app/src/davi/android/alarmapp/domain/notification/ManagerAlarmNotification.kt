package davi.android.alarmapp.domain.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.graphics.Color
import androidx.core.app.NotificationCompat
import davi.android.alarmapp.MainActivity
import davi.android.alarmapp.R
import davi.android.alarmapp.core.Constants
import davi.android.alarmapp.receivers.WorkerTriggerReceiver

class ManagerAlarmNotification(base: Context) : ContextWrapper(base) {
    private val notificationId = System.currentTimeMillis().toInt()

    private var manager: NotificationManager? = null

    init {
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        val name = getString(R.string.notification_channel_name)
        val descriptionText = getString(R.string.notification_channel_description)
        val importance = NotificationManager.IMPORTANCE_HIGH
        val channel = NotificationChannel(Constants.CHANNEL_ID, name, importance).apply {
            description = descriptionText
        }
        channel.enableVibration(true)
        getManager().createNotificationChannel(channel)
    }

    fun getManager(): NotificationManager {
        if (manager == null) manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        return manager as NotificationManager
    }

    fun getNotificationBuilder(messageBody: String, alarmId: Long, snoozeCount: Int): NotificationCompat.Builder {
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        intent.action = Constants.ACTION_STOP_ALARM
        val pendingIntent = PendingIntent.getActivity(
            this,
            notificationId, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(applicationContext, Constants.CHANNEL_ID)
            .setContentText(messageBody)
            .setSmallIcon(R.drawable.ic_alarm_fill)
            .setColor(Color.WHITE)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setOngoing(true)
            // Since Android 14 ongoing notifications can be dismissed, which must also stop the alarm
            .setDeleteIntent(stopAlarmTone(this))
            .addAction(
                R.drawable.ic_baseline_stop_24,
                getString(R.string.stop),
                stopAlarmTone(this)
            )

        if (snoozeCount < Constants.MAX_SNOOZES)
            builder.addAction(R.drawable.ic_baseline_snooze_24, getString(R.string.snooze), snoozeAlarm(this, alarmId, snoozeCount))

        return builder
    }

    private fun stopAlarmTone(context: Context): PendingIntent {
        val stopAlarmIntent = Intent(context, WorkerTriggerReceiver::class.java)
        stopAlarmIntent.action = Constants.ACTION_STOP_ALARM
        return PendingIntent.getBroadcast(
            context, Constants.NOTIFICATION_ID, stopAlarmIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

    }

    private fun snoozeAlarm(context: Context, alarmId: Long, snoozeCount: Int): PendingIntent {
        val snoozeIntent = Intent(
            context,
            WorkerTriggerReceiver::class.java
        )
        snoozeIntent.action = Constants.ACTION_SNOOZE_ALARM
        snoozeIntent.putExtra(Constants.ALARM_ID_EXTRA, alarmId)
        snoozeIntent.putExtra(Constants.EXTRA_SNOOZE_COUNT, snoozeCount)
        return PendingIntent.getBroadcast(
            context, alarmId.toInt(), snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}