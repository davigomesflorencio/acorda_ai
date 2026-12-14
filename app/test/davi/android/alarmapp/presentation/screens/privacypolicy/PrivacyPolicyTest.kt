package davi.android.alarmapp.presentation.screens.privacypolicy

import davi.android.alarmapp.TestApplication
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import org.junit.Ignore
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@Ignore("Toolchain nao gera as classes R de AARs nos testes unitarios; mover para teste instrumentado ou reativar quando corrigido")
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], application = TestApplication::class)
class PrivacyPolicyTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun privacyPolicy_telaRenderizaSemErros() {
        composeTestRule.setContent {
            PrivacyPolicy()
        }
        composeTestRule.onRoot().assertIsDisplayed()
    }

    @Test
    fun privacyPolicy_imagemLogoExibida() {
        composeTestRule.setContent {
            PrivacyPolicy()
        }
        composeTestRule.onNodeWithContentDescription("Image").assertIsDisplayed()
    }

    @Test
    fun privacyPolicy_tituloExibido() {
        composeTestRule.setContent {
            PrivacyPolicy()
        }
        composeTestRule
            .onNodeWithText("Privacy Policy: Acordaí", substring = true)
            .assertIsDisplayed()
    }

    @Test
    fun privacyPolicy_conteudoTextoExisteNaArvoreSemantica() {
        composeTestRule.setContent {
            PrivacyPolicy()
        }
        composeTestRule
            .onNode(hasText("does not collect or share personal data", substring = true))
            .assertExists()
    }
}
