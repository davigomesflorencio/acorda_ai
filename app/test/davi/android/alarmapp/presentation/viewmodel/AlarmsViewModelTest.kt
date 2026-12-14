package davi.android.alarmapp.presentation.viewmodel

import android.app.Application
import davi.android.alarmapp.domain.model.Alarm
import davi.android.alarmapp.domain.usecase.DeleteAlarmUseCase
import davi.android.alarmapp.domain.usecase.GetAlarmsUseCase
import davi.android.alarmapp.domain.usecase.ToggleAlarmUseCase
import davi.android.alarmapp.domain.usecase.UpdateAlarmUseCase
import davi.android.alarmapp.spyApplication
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], application = Application::class)
class AlarmsViewModelTest {

    private val alarm = Alarm(
        dbId = 1L, vibration = false, repeatDays = "", min = 0, hour = 8,
        disabled = true, soundActive = true, snoozeActive = false
    )
    private val alarmsFlow = MutableStateFlow(listOf(alarm))

    private val getAlarmsUseCase = mockk<GetAlarmsUseCase>()
    private val toggleAlarmUseCase = mockk<ToggleAlarmUseCase>(relaxed = true)
    private val updateAlarmUseCase = mockk<UpdateAlarmUseCase>(relaxed = true)
    private val deleteAlarmUseCase = mockk<DeleteAlarmUseCase>(relaxed = true)
    private lateinit var viewModel: AlarmsViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        every { getAlarmsUseCase() } returns alarmsFlow
        viewModel = AlarmsViewModel(
            spyApplication(), getAlarmsUseCase, toggleAlarmUseCase, updateAlarmUseCase, deleteAlarmUseCase
        )
    }

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `alarms acompanha a lista do use case`() {
        assertEquals(listOf(alarm), viewModel.alarms.value)

        alarmsFlow.value = emptyList()

        assertEquals(emptyList<Alarm>(), viewModel.alarms.value)
    }

    @Test
    fun `activateAlarm ativa e disable desativa o alarme`() {
        viewModel.activateAlarm(alarm)
        coVerify(exactly = 1) { toggleAlarmUseCase(alarm, active = true) }

        viewModel.disable(alarm)
        coVerify(exactly = 1) { toggleAlarmUseCase(alarm, active = false) }
    }

    @Test
    fun `deleteAlarm exclui o alarme`() {
        viewModel.deleteAlarm(alarm)

        coVerify(exactly = 1) { deleteAlarmUseCase(alarm) }
    }

    @Test
    fun `updateAlarm informa sucesso e falha`() = runTest {
        assertTrue(viewModel.updateAlarm(alarm))

        coEvery { updateAlarmUseCase(alarm) } throws IllegalStateException()
        assertFalse(viewModel.updateAlarm(alarm))
    }
}
