package davi.android.alarmapp.domain.usecase

import davi.android.alarmapp.domain.repository.LanguageRepository
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verify
import org.junit.Test

class SetLanguageUseCaseTest {

    private val repository = mockk<LanguageRepository>()
    private val useCase = SetLanguageUseCase(repository)

    @Test
    fun `invoke salva o idioma no repositorio`() {
        justRun { repository.setLanguage("pt-BR") }

        useCase("pt-BR")

        verify { repository.setLanguage("pt-BR") }
    }
}
