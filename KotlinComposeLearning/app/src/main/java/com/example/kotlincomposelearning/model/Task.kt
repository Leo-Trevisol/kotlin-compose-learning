package com.example.kotlincomposelearning.model

/**
 * Tarefa salva no Firestore.
 *
 * Todos os campos têm valor padrão porque o Firestore precisa de um construtor
 * vazio para converter o documento com `toObject(Task::class.java)`.
 *
 * @param task        título (também é o ID do documento no Firestore)
 * @param description descrição livre
 * @param priority    valor numérico de [Priority] (0 = baixa, 1 = média, 2 = alta)
 */
data class Task(
    val task: String? = null,
    val description: String? = null,
    val priority: Int? = null,
) {
    /** Prioridade já convertida para o enum (não é salva no banco). */
    val priorityLevel: Priority
        get() = Priority.fromValue(priority)
}
