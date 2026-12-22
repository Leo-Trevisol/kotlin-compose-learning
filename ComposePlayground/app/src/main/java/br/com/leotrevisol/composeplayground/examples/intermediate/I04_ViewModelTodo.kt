package br.com.leotrevisol.composeplayground.examples.intermediate

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.leotrevisol.composeplayground.examples.intermediate.todo.Todo
import br.com.leotrevisol.composeplayground.examples.intermediate.todo.TodoEvent
import br.com.leotrevisol.composeplayground.examples.intermediate.todo.TodoFilter
import br.com.leotrevisol.composeplayground.examples.intermediate.todo.TodoUiState
import br.com.leotrevisol.composeplayground.examples.intermediate.todo.TodoViewModel
import br.com.leotrevisol.composeplayground.ui.theme.PlaygroundTheme

/*
 * I04 — ViewModel + UDF
 *
 * Separação em duas funções (padrão "Route + Screen"):
 *
 *  ViewModelTodoExample (a "Route")
 *    • obtém o ViewModel com viewModel()
 *    • coleta o StateFlow com collectAsStateWithLifecycle()
 *    • repassa estado + callback para a Screen
 *
 *  TodoScreen (a "Screen") — STATELESS
 *    • só recebe TodoUiState e onEvent
 *    • fácil de pré-visualizar e testar (veja TodoScreenTest em androidTest)
 *
 * Por que ViewModel? Ele sobrevive à rotação de tela e é o lugar da lógica de
 * apresentação. O Composable fica responsável apenas por desenhar.
 *
 * Por que collectAsStateWithLifecycle (e não collectAsState)? Ele para de coletar
 * quando o app vai para segundo plano, economizando recursos.
 */

@Composable
fun ViewModelTodoExample(viewModel: TodoViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    TodoScreen(state = uiState, onEvent = viewModel::onEvent)
}

@Composable
fun TodoScreen(
    state: TodoUiState,
    onEvent: (TodoEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        // ----- Campo para nova tarefa
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = state.input,
                onValueChange = { onEvent(TodoEvent.InputChanged(it)) },
                label = { Text("Nova tarefa") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { onEvent(TodoEvent.Add) }),
                modifier = Modifier
                    .weight(1f)
                    .testTag("todo_input")
            )
            Spacer(Modifier.width(8.dp))
            FilledIconButton(onClick = { onEvent(TodoEvent.Add) }, enabled = state.canAdd) {
                Icon(Icons.Filled.Add, contentDescription = "Adicionar tarefa")
            }
        }

        // ----- Filtros
        Row(
            modifier = Modifier.padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TodoFilter.entries.forEach { filter ->
                FilterChip(
                    selected = state.filter == filter,
                    onClick = { onEvent(TodoEvent.FilterChanged(filter)) },
                    label = { Text(filter.label) }
                )
            }
        }

        // ----- Lista
        if (state.visibleTodos.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("Nada por aqui 🎉", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(Modifier.weight(1f)) {
                items(state.visibleTodos, key = { it.id }) { todo ->
                    TodoRow(
                        todo = todo,
                        onToggle = { onEvent(TodoEvent.Toggle(todo.id)) },
                        onRemove = { onEvent(TodoEvent.Remove(todo.id)) }
                    )
                }
            }
        }

        // ----- Rodapé
        HorizontalDivider()
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "${state.pendingCount} pendente(s)",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium
            )
            TextButton(onClick = { onEvent(TodoEvent.ClearDone) }, enabled = state.hasDone) {
                Text("Limpar concluídas")
            }
        }
    }
}

@Composable
private fun TodoRow(todo: Todo, onToggle: () -> Unit, onRemove: () -> Unit) {
    ListItem(
        headlineContent = {
            Text(
                text = todo.title,
                textDecoration = if (todo.done) TextDecoration.LineThrough else null,
                color = if (todo.done) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
            )
        },
        leadingContent = { Checkbox(checked = todo.done, onCheckedChange = { onToggle() }) },
        trailingContent = {
            IconButton(onClick = onRemove) {
                Icon(Icons.Filled.Delete, contentDescription = "Remover ${todo.title}")
            }
        }
    )
}

// O preview usa a Screen stateless com um estado fixo — sem ViewModel.
@Preview(showBackground = true, heightDp = 600)
@Composable
private fun TodoScreenPreview() {
    PlaygroundTheme {
        Surface {
            TodoScreen(
                state = TodoUiState(
                    input = "Escrever testes",
                    todos = listOf(
                        Todo(1, "Estudar Compose", done = true),
                        Todo(2, "Criar um ViewModel")
                    )
                ),
                onEvent = {}
            )
        }
    }
}
