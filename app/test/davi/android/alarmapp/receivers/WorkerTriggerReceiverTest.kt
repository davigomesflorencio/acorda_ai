package davi.android.alarmapp.receivers

import android.app.Application
import android.content.Intent
import davi.android.alarmapp.core.Constants
import davi.android.alarmapp.domain.worker.WorkerFunctions
import io.mockk.every
import io.mockk.just
import io.mockk.mockkObject
import io.mockk.runs
import io.mockk.unmockkObject
import io.mockk.verify
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], application = Application::class)
class WorkerTriggerReceiverTest {

    private val context = RuntimeEnvironment.getApplication()

    @Before
    fun setUp() {
        mockkObject(WorkerFunctions)
        every { WorkerFunctions.startAlarmWorker(any(), any(), any(), any()) } just runs
    }

    @After
    fun tearDown() = unmockkObject(WorkerFunctions)

    @Test
    fun `onReceive inicia o worker para parar e para soneca`() {
        WorkerTriggerReceiver().onReceive(context, Intent(Constants.ACTION_STOP_ALARM))
        WorkerTriggerReceiver().onReceive(
            context,
            Intent(Constants.ACTION_SNOOZE_ALARM)
                .putExtra(Constants.ALARM_ID_EXTRA, 1L)
                .putExtra(Constants.EXTRA_SNOOZE_COUNT, 2)
        )

        verify(exactly = 1) { WorkerFunctions.startAlarmWorker(context, Constants.ACTION_STOP_ALARM, -1L, 0) }
        verify(exactly = 1) { WorkerFunctions.startAlarmWorker(context, Constants.ACTION_SNOOZE_ALARM, 1L, 2) }
    }

    @Test
    fun `onReceive ignora action desconhecida ou ausente`() {
        WorkerTriggerReceiver().onReceive(context, Intent("OUTRA_ACTION"))
        WorkerTriggerReceiver().onReceive(context, Intent())

        verify(exactly = 0) { WorkerFunctions.startAlarmWorker(any(), any(), any(), any()) }
    }
}
