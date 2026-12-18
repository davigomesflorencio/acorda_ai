package davi.android.alarmapp.data.repository

import android.app.Application
import android.app.LocaleManager
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], application = Application::class)
class LanguageRepositoryImplTest {

    private val localeManager = RuntimeEnvironment.getApplication().getSystemService(LocaleManager::class.java)
    private val repository = LanguageRepositoryImpl(localeManager)

    @Test
    fun `getLanguage retorna vazio quando nenhum idioma foi escolhido`() {
        assertEquals("", repository.getLanguage())
    }

    @Test
    fun `setLanguage salva o idioma do app`() {
        repository.setLanguage("es")

        assertEquals("es", repository.getLanguage())
        assertEquals("es", localeManager.applicationLocales.toLanguageTags())
    }

    @Test
    fun `setLanguage vazio volta ao idioma do relogio`() {
        repository.setLanguage("pt-BR")
        repository.setLanguage("")

        assertEquals("", repository.getLanguage())
    }
}
