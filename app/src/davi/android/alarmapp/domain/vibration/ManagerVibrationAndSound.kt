package davi.android.alarmapp.domain.vibration

import android.Manifest
import android.content.Context
import android.media.Ringtone
import android.media.RingtoneManager
import android.net.Uri
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.annotation.RequiresPermission
import androidx.core.net.toUri
import davi.android.alarmapp.core.Constants

class ManagerVibrationAndSound(val context: Context) {

    var taskRingtone: Ringtone? = null
    var alert: Uri? = null
    var vibrator: Vibrator? = null

    fun init() {
        val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
        vibrator = vibratorManager.defaultVibrator
        alert = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
        taskRingtone = RingtoneManager.getRingtone(context, alert)
    }

    fun setRingtone(uri: String) {
        if (uri == Constants.SILENT_RINGTONE)
            taskRingtone = null
        else if (uri.isNotEmpty())
            // Keeps the default sound if the chosen one no longer exists
            taskRingtone = RingtoneManager.getRingtone(context, uri.toUri()) ?: taskRingtone
    }

    fun playRingTone() {
        taskRingtone?.play()
    }

    fun stopRingTone() {
        taskRingtone?.let {
            if (it.isPlaying)
                it.stop()
        }
    }

    @RequiresPermission(Manifest.permission.VIBRATE)
    fun vibrateDevice() {
        if (vibrator?.hasVibrator() == true) {
            val vibrationEffect = VibrationEffect.createWaveform(longArrayOf(0, 200, 100, 300), 0)
            vibrator?.vibrate(vibrationEffect)
        }
    }

    fun cancelVibrate() {
        vibrator?.cancel()
    }
}