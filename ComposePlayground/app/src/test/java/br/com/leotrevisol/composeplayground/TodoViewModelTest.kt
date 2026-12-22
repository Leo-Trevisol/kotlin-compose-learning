package br.com.leotrevisol.composeplayground

import br.com.leotrevisol.composeplayground.examples.intermediate.todo.TodoEvent
import br.com.leotrevisol.composeplayground.examples.intermediate.todo.TodoFilter
import br.com.leotrevisol.composeplayground.examples.intermediate.todo.TodoViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Teste de unidade do ViewModel do exemplo I04.
 *
 * Como o ViewModel não depende de nada do Compose nem do Android,
 * ele roda na JVM pura, em milissegundos. Rode com:
 *   ./gradlew test
 */
class TodoViewModelTest {

    private lateinit var viewModel: TodoViewModel

    @Before
    fun setUp() {
        viewModel = TodoViewModel()
    }

    @Test
    fun `adicionar tarefa limpa o campo e insere no fim da lista`() {
        val before = viewModel.uiState.value.todos.size

        viewModel.onEvent(TodoEvent.InputChanged("Escrever testes"))
        viewModel.onEvent(TodoEvent.Add)

        val state = viewModel.uiState.value
        assertEquals(before + 1, state.todos.size)
        assertEquals("Escrever testes", state.todos.last().title)
        assertEquals("", state.input)
    }

    @Test
    fun `nao adiciona tarefa em branco`() {
        val before = viewModel.uiState.value.todos.size

        viewModel.onEvent(TodoEvent.InputChanged("   "))
        viewModel.onEvent(TodoEvent.Add)

        assertEquals(before, viewModel.uiState.value.todos.size)
        assertFalse(viewModel.uiState.value.canAdd)
    }

    @Test
    fun `toggle inverte o estado de concluida`() {
        val first = viewModel.uiState.value.todos.first()

        viewModel.onEvent(TodoEvent.Toggle(first.id))

        val updated = viewModel.uiState.value.todos.first { it.id == first.id }
        assertEquals(!first.done, updated.done)
    }

    @Test
    fun `filtro de pendentes mostra apenas tarefas nao concluidas`() {
        viewModel.onEvent(TodoEvent.FilterChanged(TodoFilter.ACTIVE))

        val visible = viewModel.uiState.value.visibleTodos
        assertTrue(visible.isNotEmpty())
        assertTrue(visible.none { it.done })
    }

    @Test
    fun `limpar concluidas remove todas as concluidas`() {
        viewModel.onEvent(TodoEvent.ClearDone)

        val state = viewModel.uiState.value
        assertTrue(state.todos.none { it.done })
        assertFalse(state.hasDone)
    }
}
