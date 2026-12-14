package davi.android.alarmapp.presentation.viewmodel

import android.app.Application
import davi.android.alarmapp.R
import io.mockk.every
import io.mockk.spyk
import org.robolectric.RuntimeEnvironment

val weekDays = listOf("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN")

// App resources are not available in unit tests, so the strings are answered here
fun viewModelTestApplication(): Application {
    val application = spyk(RuntimeEnvironment.getApplication())
    every { application.applicationContext } returns application
    every { application.getString(any<Int>()) } answers {
        when (val id = firstArg<Int>()) {
            in R.string.mon..R.string.sun -> weekDays[id - R.string.mon]
            R.string.silent -> "Silent"
            R.string.unknown_sound -> "Unknown Sound"
            else -> error("String $id not declared")
        }
    }
    return application
}
