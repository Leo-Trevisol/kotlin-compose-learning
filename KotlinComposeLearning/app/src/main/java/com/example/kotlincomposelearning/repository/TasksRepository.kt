package com.example.kotlincomposelearning.repository

import com.example.kotlincomposelearning.datasource.DataSource
import com.example.kotlincomposelearning.model.Task
import kotlinx.coroutines.flow.Flow

/**
 * Camada intermediária entre o ViewModel e a fonte de dados.
 *
 * Hoje ela só repassa as chamadas, mas é aqui que entrariam regras como
 * "usar cache local + Firestore" ou "trocar Firestore por uma API REST"
 * sem que a UI precise mudar.
 */
class TasksRepository(
    private val dataSource: DataSource = DataSource()
) {

    fun observeTasks(): Flow<List<Task>> = dataSource.observeTasks()

    fun saveTask(task: Task) = dataSource.saveTask(task)

    fun deleteTask(title: String) = dataSource.deleteTask(title)
}
