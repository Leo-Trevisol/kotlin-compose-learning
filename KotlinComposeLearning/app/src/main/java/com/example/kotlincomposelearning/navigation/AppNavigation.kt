package com.example.kotlincomposelearning.navigation

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.kotlincomposelearning.view.ListTaskRoute
import com.example.kotlincomposelearning.view.SaveTaskRoute

/** Nomes das rotas em um só lugar (evita erro de digitação em "listTasks"/"saveTasks"). */
object Routes {
    const val LIST_TASKS = "listTasks"
    const val SAVE_TASK = "saveTasks"
}

/**
 * Grafo de navegação do app.
 *
 * As telas não recebem mais o NavController: recebem callbacks
 * (onAddTaskClick, onTaskSaved, onBack). Quem decide PARA ONDE ir é só este arquivo.
 *
 * Obs.: aqui usamos rotas em String (estilo clássico). O projeto ComposePlayground
 * mostra a forma moderna, com rotas type-safe (@Serializable).
 */
@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val context = LocalContext.current

    NavHost(navController = navController, startDestination = Routes.LIST_TASKS) {

        composable(Routes.LIST_TASKS) {
            ListTaskRoute(
                onAddTaskClick = { navController.navigate(Routes.SAVE_TASK) }
            )
        }

        composable(Routes.SAVE_TASK) {
            SaveTaskRoute(
                onTaskSaved = {
                    Toast.makeText(context, "Tarefa salva com sucesso!", Toast.LENGTH_SHORT).show()
                    navController.popBackStack()
                },
                onBack = { navController.popBackStack() }
            )
        }
    }
}
