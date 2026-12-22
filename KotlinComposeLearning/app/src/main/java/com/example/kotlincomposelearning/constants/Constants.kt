package com.example.kotlincomposelearning.constants

/**
 * Constantes do app.
 *
 * Os antigos LOW/MEDIUM/HIGH_PRIORITY viraram o enum [com.example.kotlincomposelearning.model.Priority],
 * que concentra valor, texto e cor de cada prioridade em um só lugar.
 */
object Constants {

    /** Nome da coleção do Firestore onde as tarefas ficam salvas. */
    const val TASKS_COLLECTION = "tasks"
}
