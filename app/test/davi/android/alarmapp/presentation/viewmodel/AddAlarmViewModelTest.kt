package davi.android.alarmapp.presentation.viewmodel

import android.app.Application
import android.media.Ringtone
import android.media.RingtoneManager
import android.net.Uri
import davi.android.alarmapp.core.Constants
import davi.android.alarmapp.domain.model.Alarm
import davi.android.alarmapp.domain.model.AlarmRingtone
import davi.android.alarmapp.domain.usecase.GetAlarmRingtonesUseCase
import davi.android.alarmapp.domain.usecase.SaveAlarmUseCase
import davi.android.alarmapp.domain.usecase.UpdateAlarmUseCase
import davi.android.alarmapp.spyApplication
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], application = Application::class)
class AddAlarmViewModelTest {

    private val defaultUri = Uri.parse("content://settings/system/alarm_alert")
    private val chosenUri = Uri.parse("content://media/alarm/1")

    private val saveAlarmUseCase = mockk<SaveAlarmUseCase>()
    private val updateAlarmUseCase = mockk<UpdateAlarmUseCase>(relaxed = true)
    private val getAlarmRingtonesUseCase = mockk<GetAlarmRingtonesUseCase>(relaxed = true)
    private lateinit var viewModel: AddAlarmViewModel

    private val alarm = Alarm(
        dbId = 5L, vibration = false, repeatDays = "", min = 0, hour = 8,
        disabled = false, soundActive = false, snoozeActive = false
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        // Runs the static initializer first, otherwise MockK records it as a call
        RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
        mockkStatic(RingtoneManager::class)
        every { RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM) } returns defaultUri
        val ringtone = mockk<Ringtone> { every { getTitle(any()) } returns "Toque" }
        every { RingtoneManager.getRingtone(any(), any()) } returns ringtone
        coEvery { saveAlarmUseCase(any()) } returns 1L

        viewModel = AddAlarmViewModel(
            spyApplication(),
            saveAlarmUseCase,
            updateAlarmUseCase,
            getAlarmRingtonesUseCase,
            UnconfinedTestDispatcher()
        )
    }

    @After
    fun tearDown() {
        unmockkStatic(RingtoneManager::class)
        Dispatchers.resetMain()
    }

    @Test
    fun `comeca com o toque padrao e os dias de segunda a domingo`() {
        assertEquals(defaultUri, viewModel.ringtoneUri.value)
        assertEquals("Toque", viewModel.ringtoneTitle.value)
        assertEquals(listOf("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN"), viewModel.listDays)
    }

    @Test
    fun `addToSelectedDays nao duplica e removeFromSelectedDays remove`() {
        viewModel.addToSelectedDays("MON")
        viewModel.addToSelectedDays("MON")
        viewModel.addToSelectedDays("FRI")
        viewModel.removeFromSelectedDays("MON")

        assertEquals(listOf("FRI"), viewModel.days.toList())
    }

    @Test
    fun `saveAlarm salva um alarme ativo com os dados da tela`() = runTest {
        viewModel.hour.intValue = 7
        viewModel.minute.intValue = 45
        viewModel.addSound.value = true
        viewModel.addVibration.value = true
        viewModel.addSnooze.value = true
        viewModel.addToSelectedDays("MON")
        viewModel.addToSelectedDays("FRI")
        viewModel.onRingtoneSelected(chosenUri)

        assertTrue(viewModel.saveAlarm())

        // disabled=true significa alarme ATIVO no modelo de dados deste projeto
        val expected = Alarm(
            dbId = 0, vibration = true, repeatDays = "MON,FRI", min = 45, hour = 7,
            disabled = true, soundActive = true, snoozeActive = true, ringtone = chosenUri.toString()
        )
        coVerify(exactly = 1) { saveAlarmUseCase(expected) }
    }

    @Test
    fun `saveAlarm retorna false quando falha`() = runTest {
        coEvery { saveAlarmUseCase(any()) } throws IllegalStateException()

        assertFalse(viewModel.saveAlarm())
    }

    @Test
    fun `updateAlarm mantem o id e reativa o alarme com os dados da tela`() = runTest {
        viewModel.hour.intValue = 22
        viewModel.minute.intValue = 10
        viewModel.addToSelectedDays("SUN")

        assertTrue(viewModel.updateAlarm(alarm))

        coVerify(exactly = 1) {
            updateAlarmUseCase(match { it.dbId == 5L && it.hour == 22 && it.min == 10 && it.repeatDays == "SUN" && it.disabled })
        }
    }

    @Test
    fun `updateAlarm retorna false quando falha`() = runTest {
        coEvery { updateAlarmUseCase(any()) } throws IllegalStateException()

        assertFalse(viewModel.updateAlarm(alarm))
    }

    @Test
    fun `editar sem trocar o toque mantem o toque salvo`() = runTest {
        viewModel.loadRingtone(chosenUri.toString())

        viewModel.updateAlarm(alarm)

        coVerify { updateAlarmUseCase(match { it.ringtone == chosenUri.toString() }) }
    }

    @Test
    fun `editar alarme silencioso mantem silencioso`() = runTest {
        viewModel.loadRingtone(Constants.SILENT_RINGTONE)

        viewModel.updateAlarm(alarm)

        assertNull(viewModel.ringtoneUri.value)
        assertEquals("Silent", viewModel.ringtoneTitle.value)
        coVerify { updateAlarmUseCase(match { it.ringtone == Constants.SILENT_RINGTONE }) }
    }

    @Test
    fun `loadRingtone usa o padrao quando o alarme nao tem toque salvo`() {
        viewModel.onRingtoneSelected(chosenUri)

        viewModel.loadRingtone("")

        assertEquals(defaultUri, viewModel.ringtoneUri.value)
    }

    @Test
    fun `getRingtoneTitle informa som desconhecido quando o toque nao abre`() {
        every { RingtoneManager.getRingtone(any(), any()) } throws SecurityException()

        viewModel.onRingtoneSelected(chosenUri)

        assertEquals("Unknown Sound", viewModel.ringtoneTitle.value)
    }

    @Test
    fun `loadAvailableRingtones popula availableRingtones com os toques do use case`() = runTest {
        val expected = listOf(
            AlarmRingtone(title = "Default (Oxygen)", uri = defaultUri.toString(), isDefault = true),
            AlarmRingtone(title = "Silent", uri = null),
            AlarmRingtone(title = "Oxygen", uri = chosenUri.toString())
        )
        every { getAlarmRingtonesUseCase() } returns expected

        viewModel.loadAvailableRingtones()

        assertEquals(expected, viewModel.availableRingtones.value)
    }
}
