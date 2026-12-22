package br.com.leotrevisol.composeplayground.examples.intermediate.todo

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// ===========================================================================
// Camada de estado do exemplo I04 (sem nenhum import de Compose!).
// O ViewModel não sabe nada de UI: só recebe eventos e expõe um estado.
// ===========================================================================

data class Todo(val id: Long, val title: String, val done: Boolean = false)

enum class TodoFilter(val label: String) { ALL("Todas"), ACTIVE("Pendentes"), DONE("Concluídas") }

/**
 * Estado COMPLETO da tela em um único objeto imutável.
 * A UI é uma função deste objeto: dado o mesmo estado, desenha a mesma tela.
 */
data class TodoUiState(
    val input: String = "",
    val todos: List<Todo> = emptyList(),
    val filter: TodoFilter = TodoFilter.ALL
) {
    val visibleTodos: List<Todo>
        get() = when (filter) {
            TodoFilter.ALL -> todos
            TodoFilter.ACTIVE -> todos.filterNot { it.done }
            TodoFilter.DONE -> todos.filter { it.done }
        }
    val pendingCount: Int get() = todos.count { !it.done }
    val canAdd: Boolean get() = input.isNotBlank()
    val hasDone: Boolean get() = todos.any { it.done }
}

/** Tudo o que o usuário pode FAZER na tela. */
sealed interface TodoEvent {
    data class InputChanged(val text: String) : TodoEvent
    data object Add : TodoEvent
    data class Toggle(val id: Long) : TodoEvent
    data class Remove(val id: Long) : TodoEvent
    data class FilterChanged(val filter: TodoFilter) : TodoEvent
    data object ClearDone : TodoEvent
}

/**
 * UDF — Unidirectional Data Flow:
 *
 *    ┌──────────── uiState (StateFlow) ────────────┐
 *    │                                             ▼
 * ViewModel                                       UI
 *    ▲                                             │
 *    └──────────── onEvent(TodoEvent) ─────────────┘
 */
class TodoViewModel : ViewModel() {

    // Privado e mutável: só o ViewModel altera.
    private val _uiState = MutableStateFlow(
        TodoUiState(
            todos = listOf(
                Todo(1, "Entender o que é recomposição", done = true),
                Todo(2, "Praticar state hoisting"),
                Todo(3, "Ligar ViewModel + Compose")
            )
        )
    )

    // Público e somente leitura: a UI só observa.
    val uiState: StateFlow<TodoUiState> = _uiState.asStateFlow()

    private var nextId = 4L

    fun onEvent(event: TodoEvent) {
        when (event) {
            is TodoEvent.InputChanged -> _uiState.update { it.copy(input = event.text) }

            TodoEvent.Add -> _uiState.update { state ->
                if (!state.canAdd) return@update state
                state.copy(
                    input = "",
                    todos = state.todos + Todo(id = nextId++, title = state.input.trim())
                )
            }

            is TodoEvent.Toggle -> _uiState.update { state ->
                state.copy(todos = state.todos.map { if (it.id == event.id) it.copy(done = !it.done) else it })
            }

            is TodoEvent.Remove -> _uiState.update { state ->
                state.copy(todos = state.todos.filterNot { it.id == event.id })
            }

            is TodoEvent.FilterChanged -> _uiState.update { it.copy(filter = event.filter) }

            TodoEvent.ClearDone -> _uiState.update { state ->
                state.copy(todos = state.todos.filterNot { it.done })
            }
        }
    }
}
