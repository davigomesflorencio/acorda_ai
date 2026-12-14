package davi.android.alarmapp.domain.usecase

import davi.android.alarmapp.domain.model.Alarm
import davi.android.alarmapp.domain.repository.AlarmRepository
import davi.android.alarmapp.domain.scheduler.AlarmScheduler
import io.mockk.coEvery
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class RescheduleRepeatingAlarmUseCaseTest {

    private lateinit var repository: AlarmRepository
    private lateinit var scheduler: AlarmScheduler
    private lateinit var useCase: RescheduleRepeatingAlarmUseCase

    // disabled=true significa alarme ATIVO no modelo de dados deste projeto
    private val repeatingAlarm = Alarm(
        dbId = 1L, vibration = false, repeatDays = "MON,FRI", min = 0, hour = 8,
        disabled = true, soundActive = true, snoozeActive = false
    )

    @Before
    fun setUp() {
        repository = mockk()
        scheduler = mockk(relaxed = true)
        useCase = RescheduleRepeatingAlarmUseCase(repository, scheduler)
    }

    @Test
    fun `invoke reagenda alarme ativo com repeticao`() = runTest {
        coEvery { repository.getAlarmById(1L) } returns repeatingAlarm

        useCase(1L)

        verify(exactly = 1) { scheduler.schedule(repeatingAlarm) }
    }

    @Test
    fun `invoke nao reagenda alarme sem repeticao`() = runTest {
        coEvery { repository.getAlarmById(1L) } returns repeatingAlarm.copy(repeatDays = "")

        useCase(1L)

        verify(exactly = 0) { scheduler.schedule(any()) }
    }

    @Test
    fun `invoke nao reagenda alarme desativado`() = runTest {
        coEvery { repository.getAlarmById(1L) } returns repeatingAlarm.copy(disabled = false)

        useCase(1L)

        verify(exactly = 0) { scheduler.schedule(any()) }
    }

    @Test
    fun `invoke nao faz nada quando o alarme foi excluido`() = runTest {
        coEvery { repository.getAlarmById(1L) } returns null

        useCase(1L)

        verify(exactly = 0) { scheduler.schedule(any()) }
    }
}
