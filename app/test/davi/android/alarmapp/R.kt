package davi.android.alarmapp

// The Kotlin Toolchain does not put the app's R class on the unit test classpath (#11).
// Declares only the ids used by the classes under test; delete this file once the Toolchain is fixed.
@Suppress("ClassName", "ConstPropertyName")
class R {
    object string {
        const val silent = 1
        const val unknown_sound = 2
        const val error_playing_sound = 3
        const val alarm = 4
        const val stop = 5
        const val snooze = 6
        const val notification_channel_name = 7
        const val notification_channel_description = 8
        const val default_alarm_sound = 9
    }

    object drawable {
        const val ic_alarm_fill = 11
        const val ic_baseline_stop_24 = 12
        const val ic_baseline_snooze_24 = 13
    }
}
