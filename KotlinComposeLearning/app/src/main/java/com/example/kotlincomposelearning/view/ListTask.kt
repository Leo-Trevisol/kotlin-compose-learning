package com.example.kotlincomposelearning.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.kotlincomposelearning.listitem.TaskItem
import com.example.kotlincomposelearning.model.Task
import com.example.kotlincomposelearning.ui.theme.AppBackground
import com.example.kotlincomposelearning.ui.theme.AppBlue
import com.example.kotlincomposelearning.viewmodel.TasksUiState
import com.example.kotlincomposelearning.viewmodel.TasksViewModel

/**
 * "Route": conecta a tela ao ViewModel.
 * Obtém o estado e repassa para a Screen, que não sabe que o ViewModel existe.
 */
@Composable
fun ListTaskRoute(
    onAddTaskClick: () -> Unit,
    viewModel: TasksViewModel = viewModel()
) {
    // collectAsStateWithLifecycle: observa o StateFlow e para quando o app vai para segundo plano
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ListTaskScreen(
        uiState = uiState,
        onAddTaskClick = onAddTaskClick,
        onDeleteTask = viewModel::deleteTask
    )
}

/**
 * Tela de listagem — STATELESS: recebe tudo por parâmetro.
 * Por isso o @Preview funciona sem Firebase (antes o preview tentava acessar o Firestore).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListTaskScreen(
    uiState: TasksUiState,
    onAddTaskClick: () -> Unit,
    onDeleteTask: (Task) -> Unit
) {
    // Scaffold organiza a estrutura básica da tela:
    // inclui TopAppBar, FloatingActionButton e content (conteúdo principal)
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Minhas Tarefas",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Start
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AppBlue,
                    titleContentColor = Color.White
                )
            )
        },
        // Botão flutuante de ação (FAB) no canto inferior direito
        floatingActionButton = {
            FloatingActionButton(onClick = onAddTaskClick, containerColor = AppBlue) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Adicionar tarefa", tint = Color.White)
            }
        },
        containerColor = AppBackground
    ) { innerPadding -> // innerPadding evita que o conteúdo fique por baixo da TopAppBar

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(AppBackground)
        ) {
            when {
                // 1) Carregando
                uiState.isLoading -> CircularProgressIndicator(Modifier.align(Alignment.Center))

                // 2) Erro
                uiState.errorMessage != null -> Text(
                    text = "Não foi possível carregar as tarefas:\n${uiState.errorMessage}",
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp)
                )

                // 3) Lista vazia
                uiState.tasks.isEmpty() -> Text(
                    text = "Nenhuma tarefa ainda.\nToque no + para criar a primeira!",
                    textAlign = TextAlign.Center,
                    color = Color.Gray,
                    modifier = Modifier.align(Alignment.Center)
                )

                // 4) Lista com tarefas
                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 88.dp) // espaço para o FAB não cobrir o último item
                ) {
                    // key = título (é o ID do documento) → o Compose identifica cada item corretamente
                    items(uiState.tasks, key = { it.task ?: it.hashCode() }) { task ->
                        TaskItem(task = task, onDelete = { onDeleteTask(task) })
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun ListTaskScreenPreview() {
    ListTaskScreen(
        uiState = TasksUiState(
            isLoading = false,
            tasks = listOf(
                Task("Estudar Compose", "Ver state hoisting e ViewModel", priority = 2),
                Task("Fazer compras", "Pão, leite e café", priority = 1),
                Task("Ler um livro", "Clean Code - capítulo 3", priority = 0)
            )
        ),
        onAddTaskClick = {},
        onDeleteTask = {}
    )
}

@Preview(showBackground = true)
@Composable
private fun ListTaskScreenEmptyPreview() {
    ListTaskScreen(uiState = TasksUiState(isLoading = false), onAddTaskClick = {}, onDeleteTask = {})
}
