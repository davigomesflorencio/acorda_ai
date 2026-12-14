package davi.android.alarmapp.worker

import android.app.Application
import androidx.work.ListenableWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import davi.android.alarmapp.core.Constants
import davi.android.alarmapp.domain.usecase.SnoozeAlarmUseCase
import davi.android.alarmapp.service.AlarmService
import davi.android.alarmapp.worker.worker.AlarmWorker
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], application = Application::class)
class AlarmWorkerTest {

    private val context = RuntimeEnvironment.getApplication()
    private val snoozeAlarmUseCase = mockk<SnoozeAlarmUseCase>(relaxed = true)

    @Before
    fun setUp() {
        startKoin {
            modules(module {
                single { snoozeAlarmUseCase }
            })
        }
    }

    @After
    fun tearDown() = stopKoin()

    private fun worker(action: String): AlarmWorker {
        val params = mockk<WorkerParameters>(relaxed = true)
        every { params.inputData } returns workDataOf(
            "action" to action,
            Constants.ALARM_ID_EXTRA to 7L,
            Constants.EXTRA_SNOOZE_COUNT to 1
        )
        return AlarmWorker(context, params)
    }

    private fun verifyServiceStopped(stopped: Boolean) {
        val service = shadowOf(context).nextStoppedService
        assertEquals(if (stopped) AlarmService::class.java.name else null, service?.component?.className)
    }

    @Test
    fun `stop silencia o alarme sem agendar soneca`() = runTest {
        assertEquals(ListenableWorker.Result.success(), worker(Constants.ACTION_STOP_ALARM).doWork())

        verifyServiceStopped(true)
        coVerify(exactly = 0) { snoozeAlarmUseCase(any(), any()) }
    }

    @Test
    fun `snooze silencia e agenda a soneca`() = runTest {
        assertEquals(ListenableWorker.Result.success(), worker(Constants.ACTION_SNOOZE_ALARM).doWork())

        verifyServiceStopped(true)
        coVerify(exactly = 1) { snoozeAlarmUseCase(7L, 1) }
    }

    @Test
    fun `action desconhecida nao faz nada`() = runTest {
        worker("OUTRA_ACTION").doWork()

        verifyServiceStopped(false)
    }
}
