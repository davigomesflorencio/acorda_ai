package davi.android.alarmapp

// The Kotlin Toolchain does not put the app's R class on the unit test classpath (#11).
// Declares only the ids used by the classes under test; delete this file once the Toolchain is fixed.
@Suppress("ClassName", "ConstPropertyName")
class R {
    object string {
        const val mon = 1
        const val tue = 2
        const val wed = 3
        const val thu = 4
        const val fri = 5
        const val sat = 6
        const val sun = 7
        const val silent = 8
        const val unknown_sound = 9
        const val error_playing_sound = 10
    }

    object drawable {
        const val ic_alarm_fill = 11
        const val ic_baseline_stop_24 = 12
        const val ic_baseline_snooze_24 = 13
    }
}
