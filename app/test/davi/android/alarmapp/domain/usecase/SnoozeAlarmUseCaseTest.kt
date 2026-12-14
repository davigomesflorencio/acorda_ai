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

class SnoozeAlarmUseCaseTest {

    private lateinit var repository: AlarmRepository
    private lateinit var scheduler: AlarmScheduler
    private lateinit var useCase: SnoozeAlarmUseCase

    private val alarm = Alarm(
        dbId = 1L, vibration = false, repeatDays = "", min = 0, hour = 8,
        disabled = true, soundActive = true, snoozeActive = true
    )

    @Before
    fun setUp() {
        repository = mockk()
        scheduler = mockk(relaxed = true)
        useCase = SnoozeAlarmUseCase(repository, scheduler)
        coEvery { repository.getAlarmById(1L) } returns alarm
    }

    @Test
    fun `invoke agenda a soneca e incrementa a contagem`() = runTest {
        useCase(1L, snoozeCount = 2)

        verify(exactly = 1) { scheduler.snooze(alarm, 3) }
    }

    @Test
    fun `invoke nao agenda depois de 3 sonecas`() = runTest {
        useCase(1L, snoozeCount = 3)

        verify(exactly = 0) { scheduler.snooze(any(), any()) }
    }

    @Test
    fun `invoke nao faz nada quando o alarme foi excluido`() = runTest {
        coEvery { repository.getAlarmById(1L) } returns null

        useCase(1L, snoozeCount = 0)

        verify(exactly = 0) { scheduler.snooze(any(), any()) }
    }
}
