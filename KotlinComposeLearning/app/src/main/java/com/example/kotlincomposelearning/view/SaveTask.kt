package com.example.kotlincomposelearning.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.kotlincomposelearning.components.CustomButton
import com.example.kotlincomposelearning.components.TextBox
import com.example.kotlincomposelearning.model.Priority
import com.example.kotlincomposelearning.ui.theme.AppBackground
import com.example.kotlincomposelearning.ui.theme.AppBlue
import com.example.kotlincomposelearning.viewmodel.TasksViewModel

/** "Route": liga a tela de cadastro ao ViewModel. */
@Composable
fun SaveTaskRoute(
    onTaskSaved: () -> Unit,
    onBack: () -> Unit,
    viewModel: TasksViewModel = viewModel()
) {
    SaveTaskScreen(
        onSave = { title, description, priority ->
            viewModel.saveTask(title, description, priority)
            onTaskSaved()
        },
        onBack = onBack
    )
}

/**
 * Tela de cadastro.
 *
 * O estado dos campos fica aqui com rememberSaveable (sobrevive à rotação de tela —
 * antes, girar o celular apagava o que foi digitado). Ao salvar, a tela só AVISA
 * (onSave); quem fala com o banco é o ViewModel.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SaveTaskScreen(
    onSave: (title: String, description: String, priority: Priority) -> Unit,
    onBack: () -> Unit
) {
    // ---------------------- Estados da tela ----------------------
    var taskTitle by rememberSaveable { mutableStateOf("") }
    var taskDesc by rememberSaveable { mutableStateOf("") }
    var selectedPriority by rememberSaveable { mutableStateOf(Priority.NONE) }
    var showTitleError by rememberSaveable { mutableStateOf(false) }

    // ---------------------- Layout da Tela ----------------------
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Nova Tarefa",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Start
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AppBlue,
                    titleContentColor = Color.White
                )
            )
        },
        containerColor = AppBackground
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(AppBackground)
                .verticalScroll(rememberScrollState()) // Scroll para telas menores
                .imePadding()                         // Sobe o conteúdo quando o teclado abre
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Campo de texto para o título (obrigatório)
            TextBox(
                value = taskTitle,
                onValueChange = {
                    taskTitle = it
                    if (it.isNotBlank()) showTitleError = false
                },
                label = "Título da tarefa",
                modifier = Modifier.fillMaxWidth(),
                errorMessage = if (showTitleError) "Informe um título" else null
            )

            // Campo de texto para a descrição
            TextBox(
                value = taskDesc,
                onValueChange = { taskDesc = it },
                label = "Descrição",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp),
                maxLines = 5
            )

            // Seção de seleção de prioridade (RadioButtons coloridos COM rótulo)
            Text(text = "Prioridade", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Column(Modifier.selectableGroup()) {
                Priority.selectable.forEach { priority ->
                    PriorityOption(
                        priority = priority,
                        selected = selectedPriority == priority,
                        onSelect = { selectedPriority = priority }
                    )
                }
            }

            // Botão de ação principal para salvar a tarefa
            CustomButton(
                text = "Salvar tarefa",
                onClick = {
                    // Validação: título é obrigatório
                    if (taskTitle.isBlank()) {
                        showTitleError = true
                    } else {
                        onSave(taskTitle, taskDesc, selectedPriority)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/** Linha inteira clicável (melhor para o toque e para acessibilidade). */
@Composable
private fun PriorityOption(priority: Priority, selected: Boolean, onSelect: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, onClick = onSelect, role = Role.RadioButton)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = selected,
            onClick = null, // o clique é tratado pela Row
            colors = RadioButtonDefaults.colors(
                selectedColor = priority.color,
                unselectedColor = priority.disabledColor
            )
        )
        Spacer(Modifier.width(8.dp))
        Text(priority.label)
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun SaveTaskScreenPreview() {
    SaveTaskScreen(onSave = { _, _, _ -> }, onBack = {})
}
