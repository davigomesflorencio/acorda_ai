package davi.android.alarmapp

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import davi.android.alarmapp.core.Constants
import davi.android.alarmapp.core.alarmLabel
import davi.android.alarmapp.core.alarmTime
import davi.android.alarmapp.presentation.screens.ringing.AlarmRingingScreen
import davi.android.alarmapp.presentation.theme.AlarmAppTheme
import davi.android.alarmapp.presentation.viewmodel.AlarmRingingViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel

class AlarmActivity : ComponentActivity() {

    private val viewModel: AlarmRingingViewModel by viewModel()
    private var alarm by mutableStateOf(Intent())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setShowWhenLocked(true)
        setTurnScreenOn(true)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        alarm = intent

        // Also closes when the alarm ends by the notification or by the timeout
        lifecycleScope.launch {
            viewModel.isRinging.first { !it }
            finish()
        }

        setContent {
            AlarmAppTheme {
                val snoozeCount = alarm.getIntExtra(Constants.EXTRA_SNOOZE_COUNT, 0)
                AlarmRingingScreen(
                    label = alarm.alarmLabel(this),
                    time = alarm.alarmTime(this),
                    canSnooze = snoozeCount < Constants.MAX_SNOOZES,
                    onSnooze = { viewModel.snooze(alarm.getLongExtra(Constants.ALARM_ID_EXTRA, -1), snoozeCount) },
                    onStop = viewModel::stop
                )
            }
        }
    }

    // Another alarm started while this screen was open
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        alarm = intent
    }

    companion object {
        fun intent(context: Context, alarmIntent: Intent): Intent = Intent(context, AlarmActivity::class.java)
            .putExtras(alarmIntent)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
}
