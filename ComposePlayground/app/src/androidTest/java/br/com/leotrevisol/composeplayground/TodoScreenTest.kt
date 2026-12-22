package br.com.leotrevisol.composeplayground

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import br.com.leotrevisol.composeplayground.examples.intermediate.ViewModelTodoExample
import br.com.leotrevisol.composeplayground.examples.intermediate.todo.TodoViewModel
import br.com.leotrevisol.composeplayground.ui.theme.PlaygroundTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Teste de UI com Compose (roda em emulador/aparelho):
 *   ./gradlew connectedAndroidTest
 *
 * O ComposeTestRule encontra elementos pela ÁRVORE DE SEMÂNTICA
 * (texto, contentDescription, testTag) — a mesma usada pelo TalkBack.
 */
@RunWith(AndroidJUnit4::class)
class TodoScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun adicionarTarefa_apareceNaLista() {
        composeRule.setContent {
            PlaygroundTheme { ViewModelTodoExample(viewModel = TodoViewModel()) }
        }

        composeRule.onNodeWithTag("todo_input").performTextInput("Estudar testes de UI")
        composeRule.onNodeWithContentDescription("Adicionar tarefa").performClick()

        composeRule.onNodeWithText("Estudar testes de UI").assertIsDisplayed()
    }

    @Test
    fun botaoAdicionar_desabilitadoComCampoVazio() {
        composeRule.setContent {
            PlaygroundTheme { ViewModelTodoExample(viewModel = TodoViewModel()) }
        }

        composeRule.onNodeWithContentDescription("Adicionar tarefa").assertIsNotEnabled()
    }
}
