package davi.android.alarmapp.domain.usecase

import davi.android.alarmapp.domain.repository.LanguageRepository
import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Test

class GetLanguageUseCaseTest {

    private val repository = mockk<LanguageRepository>()
    private val useCase = GetLanguageUseCase(repository)

    @Test
    fun `invoke retorna o idioma escolhido`() {
        every { repository.getLanguage() } returns "es"

        assertEquals("es", useCase())
    }

    @Test
    fun `invoke retorna vazio quando segue o idioma do relogio`() {
        every { repository.getLanguage() } returns ""

        assertEquals("", useCase())
    }
}
