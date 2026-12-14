package davi.android.alarmapp.presentation.viewmodel

import android.app.Application
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import davi.android.alarmapp.domain.usecase.SnoozeAlarmUseCase
import davi.android.alarmapp.service.AlarmService
import kotlinx.coroutines.launch

class AlarmRingingViewModel(
    application: Application,
    private val snoozeAlarmUseCase: SnoozeAlarmUseCase,
) : AndroidViewModel(application) {

    val isRinging = AlarmService.isRinging

    fun stop() {
        val application = getApplication<Application>()
        application.stopService(Intent(application, AlarmService::class.java))
    }

    fun snooze(alarmId: Long, snoozeCount: Int) {
        viewModelScope.launch {
            snoozeAlarmUseCase(alarmId, snoozeCount)
            // Last: stopping closes the screen, which cancels this scope
            stop()
        }
    }
}
