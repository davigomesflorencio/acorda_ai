package davi.android.alarmapp.presentation.viewmodel

import davi.android.alarmapp.domain.usecase.GetLanguageUseCase
import davi.android.alarmapp.domain.usecase.SetLanguageUseCase
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Test

class LanguageViewModelTest {

    private val getLanguageUseCase = mockk<GetLanguageUseCase> { every { this@mockk() } returns "en" }
    private val setLanguageUseCase = mockk<SetLanguageUseCase>(relaxed = true)
    private val viewModel = LanguageViewModel(getLanguageUseCase, setLanguageUseCase)

    @Test
    fun `comeca com o idioma salvo`() {
        assertEquals("en", viewModel.language.value)
    }

    @Test
    fun `select troca o idioma`() {
        viewModel.select("pt-BR")

        verify { setLanguageUseCase("pt-BR") }
        assertEquals("pt-BR", viewModel.language.value)
    }

    @Test
    fun `select do mesmo idioma nao faz nada`() {
        viewModel.select("en")

        verify(exactly = 0) { setLanguageUseCase(any()) }
    }
}
