package com.example.kotlincomposelearning.listitem

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.example.kotlincomposelearning.R
import com.example.kotlincomposelearning.model.Task
import com.example.kotlincomposelearning.ui.theme.ShapeCardPriority

/**
 * Item visual de uma tarefa.
 *
 * Mudanças em relação à versão anterior:
 *  • ANTES recebia a lista inteira, a posição, o Context e o NavController, criava um
 *    repositório e navegava de novo para "listTasks" só para recarregar a tela.
 *  • AGORA recebe só a [task] e um callback [onDelete]. Quem exclui é o ViewModel e a
 *    lista se atualiza sozinha (o Firestore avisa em tempo real).
 *  • A cor/texto da prioridade vêm do enum Priority (corrige o bug baixa ↔ média).
 */
@Composable
fun TaskItem(
    task: Task,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val title = task.task ?: "Sem título"
    val description = task.description.orEmpty().ifBlank { "Sem descrição" }
    val priority = task.priorityLevel

    // Estado para controlar a visibilidade do AlertDialog
    var openDialog by remember { mutableStateOf(false) }

    // Se o usuário clicar no botão deletar, esse diálogo será mostrado
    if (openDialog) {
        AlertDialog(
            onDismissRequest = { openDialog = false }, // fecha o diálogo se clicar fora
            title = { Text("Excluir tarefa") },
            text = { Text("Deseja excluir \"$title\"?") },
            confirmButton = {
                TextButton(onClick = {
                    openDialog = false
                    onDelete()
                }) { Text("Sim") }
            },
            dismissButton = {
                TextButton(onClick = { openDialog = false }) { Text("Não") }
            }
        )
    }

    // Card principal que representa visualmente a tarefa
    Card(
        colors = CardDefaults.cardColors(containerColor = White),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        // Layout de restrições (semelhante ao ConstraintLayout do XML)
        ConstraintLayout(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Cria referências para os elementos que serão posicionados
            val (txtTitle, txtDescription, priorityCard, txtPriority, btDelete) = createRefs()

            // Título: do início até antes do botão de excluir
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.constrainAs(txtTitle) {
                    top.linkTo(parent.top)
                    start.linkTo(parent.start)
                    end.linkTo(btDelete.start, margin = 8.dp)
                    width = Dimension.fillToConstraints
                }
            )

            // Descrição logo abaixo do título
            Text(
                text = description,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.constrainAs(txtDescription) {
                    top.linkTo(txtTitle.bottom, margin = 6.dp)
                    start.linkTo(parent.start)
                    end.linkTo(btDelete.start, margin = 8.dp)
                    width = Dimension.fillToConstraints
                }
            )

            // Bolinha colorida indicando a prioridade
            Card(
                modifier = Modifier
                    .size(14.dp)
                    .constrainAs(priorityCard) {
                        top.linkTo(txtPriority.top)
                        bottom.linkTo(txtPriority.bottom)
                        start.linkTo(parent.start)
                    },
                shape = ShapeCardPriority.large,
                colors = CardDefaults.cardColors(containerColor = priority.color)
            ) {}

            // Texto com o nível da prioridade
            Text(
                text = priority.label,
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.constrainAs(txtPriority) {
                    top.linkTo(txtDescription.bottom, margin = 10.dp)
                    start.linkTo(priorityCard.end, margin = 8.dp)
                    bottom.linkTo(parent.bottom)
                }
            )

            // Botão com ícone de lixeira, centralizado verticalmente à direita
            IconButton(
                onClick = { openDialog = true },
                modifier = Modifier.constrainAs(btDelete) {
                    top.linkTo(parent.top)
                    bottom.linkTo(parent.bottom)
                    end.linkTo(parent.end)
                }
            ) {
                Image(
                    imageVector = ImageVector.vectorResource(id = R.drawable.ic_delete),
                    contentDescription = "Excluir $title" // descrição para acessibilidade
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TaskItemPreview() {
    TaskItem(
        task = Task(task = "Estudar Compose", description = "Ver o exemplo de ConstraintLayout", priority = 2),
        onDelete = {}
    )
}
