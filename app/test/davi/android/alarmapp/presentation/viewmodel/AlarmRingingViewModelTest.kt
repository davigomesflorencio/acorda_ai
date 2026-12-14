package davi.android.alarmapp.presentation.viewmodel

import android.app.Application
import davi.android.alarmapp.domain.usecase.SnoozeAlarmUseCase
import davi.android.alarmapp.service.AlarmService
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], application = Application::class)
class AlarmRingingViewModelTest {

    private val application = RuntimeEnvironment.getApplication()
    private val snoozeAlarmUseCase = mockk<SnoozeAlarmUseCase>(relaxed = true)
    private val viewModel = AlarmRingingViewModel(application, snoozeAlarmUseCase)

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun stoppedService() = shadowOf(application).nextStoppedService?.component?.className

    @Test
    fun `stop encerra o servico sem agendar soneca`() {
        viewModel.stop()

        assertEquals(AlarmService::class.java.name, stoppedService())
        coVerify(exactly = 0) { snoozeAlarmUseCase(any(), any()) }
    }

    @Test
    fun `snooze agenda a soneca antes de encerrar o servico`() {
        coEvery { snoozeAlarmUseCase(7L, 1) } answers { assertNull(stoppedService()) }

        viewModel.snooze(7L, 1)

        coVerify(exactly = 1) { snoozeAlarmUseCase(7L, 1) }
        assertEquals(AlarmService::class.java.name, stoppedService())
    }
}
