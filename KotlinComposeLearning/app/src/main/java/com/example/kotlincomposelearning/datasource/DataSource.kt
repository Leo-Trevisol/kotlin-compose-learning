package com.example.kotlincomposelearning.datasource

import android.util.Log
import com.example.kotlincomposelearning.constants.Constants
import com.example.kotlincomposelearning.model.Task
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

/**
 * Acesso direto ao Firebase Firestore.
 *
 * Mudança principal em relação à versão anterior: getTasks() fazia um `get()` UMA vez,
 * então a lista não atualizava sozinha depois de salvar/excluir (o app navegava de novo
 * para a tela só para recarregar). Agora [observeTasks] usa `addSnapshotListener`:
 * qualquer mudança na coleção chega na UI em tempo real — inclusive offline,
 * porque o Firestore aplica a escrita no cache local na hora.
 */
class DataSource(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    private val tasksCollection get() = db.collection(Constants.TASKS_COLLECTION)

    /**
     * Fluxo contínuo com a lista de tarefas.
     *
     * callbackFlow transforma uma API de callback (o listener do Firestore) em Flow.
     * awaitClose remove o listener quando ninguém mais estiver coletando.
     */
    fun observeTasks(): Flow<List<Task>> = callbackFlow {
        val registration = tasksCollection.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error) // encerra o Flow com erro (o ViewModel trata)
                return@addSnapshotListener
            }
            val tasks = snapshot?.documents?.mapNotNull { it.toObject(Task::class.java) }.orEmpty()
            trySend(tasks)
        }
        awaitClose { registration.remove() }
    }

    /**
     * Salva (ou sobrescreve) uma tarefa. O título é usado como ID do documento.
     * Não esperamos a resposta do servidor: o snapshot listener já recebe a mudança local.
     */
    fun saveTask(task: Task) {
        val title = task.task ?: return
        val taskMap = hashMapOf(
            "task" to title,
            "description" to task.description.orEmpty(),
            "priority" to (task.priority ?: -1)
        )
        tasksCollection.document(title)
            .set(taskMap)
            .addOnFailureListener { Log.e(TAG, "Erro ao salvar a tarefa \"$title\"", it) }
    }

    /** Exclui a tarefa pelo título (ID do documento). */
    fun deleteTask(title: String) {
        tasksCollection.document(title)
            .delete()
            .addOnFailureListener { Log.e(TAG, "Erro ao excluir a tarefa \"$title\"", it) }
    }

    private companion object {
        const val TAG = "DataSource"
    }
}
