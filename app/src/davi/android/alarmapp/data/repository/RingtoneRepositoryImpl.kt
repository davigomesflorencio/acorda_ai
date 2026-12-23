package davi.android.alarmapp.data.repository

import android.content.Context
import android.media.RingtoneManager
import davi.android.alarmapp.R
import davi.android.alarmapp.domain.model.AlarmRingtone
import davi.android.alarmapp.domain.repository.RingtoneRepository

class RingtoneRepositoryImpl(
    private val context: Context,
    private val ringtoneManagerFactory: (Context) -> RingtoneManager = { RingtoneManager(it) }
) : RingtoneRepository {

    override fun getAlarmRingtones(): List<AlarmRingtone> {
        val options = mutableListOf<AlarmRingtone>()

        val defaultUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
        if (defaultUri != null) {
            val defaultTitle = runCatching {
                RingtoneManager.getRingtone(context, defaultUri)?.getTitle(context)
            }.getOrNull()?.takeIf { it.isNotBlank() }
                ?: context.getString(R.string.default_alarm_sound)

            options.add(
                AlarmRingtone(
                    title = defaultTitle,
                    uri = defaultUri.toString(),
                    isDefault = true
                )
            )
        }

        options.add(
            AlarmRingtone(
                title = context.getString(R.string.silent),
                uri = null
            )
        )

        try {
            val manager = ringtoneManagerFactory(context).apply {
                setType(RingtoneManager.TYPE_ALARM)
            }
            manager.cursor?.use { cursor ->
                for (index in 0 until cursor.count) {
                    if (!cursor.moveToPosition(index)) continue
                    val title = cursor.getString(RingtoneManager.TITLE_COLUMN_INDEX)
                        ?.takeIf { it.isNotBlank() }
                        ?: context.getString(R.string.unknown_sound)
                    val uri = manager.getRingtoneUri(index)?.toString() ?: continue
                    options.add(
                        AlarmRingtone(
                            title = title,
                            uri = uri
                        )
                    )
                }
            }
        } catch (_: Exception) {
            // Keep Default and Silent options available even if the system media query fails
        }

        return options
    }
}
