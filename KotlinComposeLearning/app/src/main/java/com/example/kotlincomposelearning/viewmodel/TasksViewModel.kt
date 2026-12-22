package com.example.kotlincomposelearning.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kotlincomposelearning.model.Priority
import com.example.kotlincomposelearning.model.Task
import com.example.kotlincomposelearning.repository.TasksRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** Tudo o que a tela de listagem precisa saber para se desenhar. */
data class TasksUiState(
    val isLoading: Boolean = true,
    val tasks: List<Task> = emptyList(),
    val errorMessage: String? = null
)

/**
 * ViewModel das telas de tarefas.
 *
 * ANTES: cada Composable criava `TasksRepository()` no próprio corpo — ou seja, um
 * repositório novo a CADA recomposição — e a lista era carregada só uma vez.
 *
 * AGORA: o ViewModel sobrevive à rotação de tela, guarda o repositório e expõe um
 * StateFlow que a UI observa. A UI só desenha e repassa eventos (salvar/excluir).
 */
class TasksViewModel(
    private val repository: TasksRepository = TasksRepository()
) : ViewModel() {

    val uiState: StateFlow<TasksUiState> = repository.observeTasks()
        .map { tasks ->
            TasksUiState(
                isLoading = false,
                // Mais prioritárias primeiro; empate → ordem alfabética
                tasks = tasks.sortedWith(
                    compareByDescending<Task> { it.priority ?: -1 }.thenBy { it.task.orEmpty().lowercase() }
                )
            )
        }
        .catch { error -> emit(TasksUiState(isLoading = false, errorMessage = error.message ?: "Erro ao carregar")) }
        .stateIn(
            scope = viewModelScope,
            // Mantém o listener ativo por 5s após a tela sair (ex.: rotação), depois para.
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = TasksUiState(isLoading = true)
        )

    fun saveTask(title: String, description: String, priority: Priority) {
        repository.saveTask(
            Task(task = title.trim(), description = description.trim(), priority = priority.value)
        )
    }

    fun deleteTask(task: Task) {
        task.task?.let { repository.deleteTask(it) }
    }
}
