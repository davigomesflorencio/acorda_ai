package davi.android.alarmapp.domain.usecase

import davi.android.alarmapp.domain.model.Alarm
import davi.android.alarmapp.domain.repository.AlarmRepository
import davi.android.alarmapp.domain.scheduler.AlarmScheduler
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class RescheduleAlarmsUseCaseTest {

    private lateinit var repository: AlarmRepository
    private lateinit var scheduler: AlarmScheduler
    private lateinit var useCase: RescheduleAlarmsUseCase

    // disabled=true significa alarme ATIVO no modelo de dados deste projeto
    private val activeAlarm = Alarm(
        dbId = 1L, vibration = false, repeatDays = "", min = 0, hour = 8,
        disabled = true, soundActive = true, snoozeActive = false
    )

    @Before
    fun setUp() {
        repository = mockk()
        scheduler = mockk(relaxed = true)
        useCase = RescheduleAlarmsUseCase(repository, scheduler)
    }

    @Test
    fun `invoke agenda todos os alarmes ativos e ignora os inativos`() = runTest {
        val otherActiveAlarm = activeAlarm.copy(dbId = 2L)
        val inactiveAlarm = activeAlarm.copy(dbId = 3L, disabled = false)
        every { repository.getAlarms() } returns flowOf(listOf(activeAlarm, inactiveAlarm, otherActiveAlarm))

        useCase()

        verify(exactly = 1) { scheduler.schedule(activeAlarm) }
        verify(exactly = 1) { scheduler.schedule(otherActiveAlarm) }
        verify(exactly = 0) { scheduler.schedule(inactiveAlarm) }
    }

    @Test
    fun `invoke nao agenda nada quando nao ha alarmes`() = runTest {
        every { repository.getAlarms() } returns flowOf(emptyList())

        useCase()

        verify(exactly = 0) { scheduler.schedule(any()) }
    }
}
