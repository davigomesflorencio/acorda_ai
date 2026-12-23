package davi.android.alarmapp.domain.usecase

import davi.android.alarmapp.domain.model.AlarmRingtone
import davi.android.alarmapp.domain.repository.RingtoneRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Test

class GetAlarmRingtonesUseCaseTest {

    private val repository = mockk<RingtoneRepository>()
    private val useCase = GetAlarmRingtonesUseCase(repository)

    @Test
    fun `invoke retorna a lista de toques do repository`() {
        val expected = listOf(
            AlarmRingtone(title = "Default (Oxygen)", uri = "content://settings/system/alarm_alert", isDefault = true),
            AlarmRingtone(title = "Silent", uri = null),
            AlarmRingtone(title = "Oxygen", uri = "content://media/internal/audio/media/1")
        )
        every { repository.getAlarmRingtones() } returns expected

        val result = useCase()

        assertEquals(expected, result)
        verify(exactly = 1) { repository.getAlarmRingtones() }
    }

    @Test
    fun `invoke retorna lista vazia quando repository nao encontra toques`() {
        every { repository.getAlarmRingtones() } returns emptyList()

        assertEquals(emptyList<AlarmRingtone>(), useCase())
    }
}
