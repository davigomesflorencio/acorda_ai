package davi.android.alarmapp

import android.app.Application
import android.content.ComponentName
import androidx.activity.ComponentActivity
import org.robolectric.Shadows.shadowOf

// The Kotlin Toolchain does not merge ui-test-manifest, so register the activity createComposeRule() launches.
class TestApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        shadowOf(packageManager).addActivityIfNotPresent(ComponentName(packageName, ComponentActivity::class.java.name))
    }
}
