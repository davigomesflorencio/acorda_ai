package davi.android.alarmapp

import android.app.Application
import io.mockk.every
import io.mockk.spyk
import org.robolectric.RuntimeEnvironment

private val strings = mapOf(
    R.string.silent to "Silent",
    R.string.unknown_sound to "Unknown Sound",
    R.string.default_alarm_sound to "Default alarm sound",
    R.string.alarm to "Alarm",
    R.string.stop to "Stop",
    R.string.snooze to "Snooze",
    R.string.notification_channel_name to "Alarms",
    R.string.notification_channel_description to "Description",
)

// App resources are not available in unit tests, so the strings are answered here
fun spyApplication(): Application {
    val application = spyk(RuntimeEnvironment.getApplication())
    val resources = spyk(application.resources)
    every { resources.getString(any()) } answers { strings.getValue(firstArg()) }
    every { application.resources } returns resources
    every { application.applicationContext } returns application
    return application
}
