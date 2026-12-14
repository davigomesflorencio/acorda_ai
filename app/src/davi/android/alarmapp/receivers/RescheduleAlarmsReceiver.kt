package davi.android.alarmapp.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import davi.android.alarmapp.domain.usecase.RescheduleAlarmsUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class RescheduleAlarmsReceiver : BroadcastReceiver(), KoinComponent {

    private val rescheduleAlarmsUseCase: RescheduleAlarmsUseCase by inject()

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED && intent.action != Intent.ACTION_MY_PACKAGE_REPLACED) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                rescheduleAlarmsUseCase()
            } finally {
                pendingResult.finish()
            }
        }
    }
}
