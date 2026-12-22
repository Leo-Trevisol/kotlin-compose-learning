@file:OptIn(ExperimentalMaterial3Api::class)

package br.com.leotrevisol.composeplayground.examples.basic

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.com.leotrevisol.composeplayground.ui.theme.PlaygroundTheme
import kotlinx.coroutines.launch

/*
 * B11 — Scaffold e estrutura de tela
 *
 * Scaffold é o "esqueleto" de uma tela Material. Ele tem SLOTS:
 *   topBar, bottomBar, floatingActionButton, snackbarHost e content.
 *
 * O content recebe `innerPadding`: o espaço ocupado pelas barras. Aplique-o no
 * conteúdo, senão ele fica escondido atrás da TopAppBar/NavigationBar.
 *
 * (Aqui os insets do sistema estão zerados porque este Scaffold está DENTRO
 * da tela de exemplo, que já cuida disso. Numa tela normal, não precisa.)
 */

private data class BottomTab(val label: String, val icon: ImageVector)

private val tabs = listOf(
    BottomTab("Início", Icons.Filled.Home),
    BottomTab("Favoritos", Icons.Filled.Favorite),
    BottomTab("Perfil", Icons.Filled.Person)
)

@Composable
fun ScaffoldExample() {
    var selectedTab by remember { mutableIntStateOf(0) }
    val notes = remember { mutableStateListOf("Estudar Scaffold", "Testar Snackbar") }
    var menuExpanded by remember { mutableStateOf(false) }

    // SnackbarHostState controla a fila de snackbars; showSnackbar é suspend → precisa de coroutine.
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            TopAppBar(
                title = { Text(tabs[selectedTab].label) },
                windowInsets = WindowInsets(0),
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                actions = {
                    IconButton(onClick = { scope.launch { snackbarHostState.showSnackbar("Buscar...") } }) {
                        Icon(Icons.Filled.Search, contentDescription = "Buscar")
                    }
                    Box {
                        IconButton(onClick = { menuExpanded = true }) {
                            Icon(Icons.Filled.MoreVert, contentDescription = "Mais opções")
                        }
                        DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                            DropdownMenuItem(
                                text = { Text("Limpar notas") },
                                leadingIcon = { Icon(Icons.Filled.Delete, contentDescription = null) },
                                onClick = { notes.clear(); menuExpanded = false }
                            )
                            DropdownMenuItem(
                                text = { Text("Configurações") },
                                leadingIcon = { Icon(Icons.Filled.Settings, contentDescription = null) },
                                onClick = { menuExpanded = false }
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(windowInsets = WindowInsets(0)) {
                tabs.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = { Icon(tab.icon, contentDescription = null) },
                        label = { Text(tab.label) }
                    )
                }
            }
        },
        floatingActionButton = {
            if (selectedTab == 0) {
                FloatingActionButton(onClick = {
                    val note = "Nota #${notes.size + 1}"
                    notes.add(note)
                    scope.launch {
                        val result = snackbarHostState.showSnackbar(
                            message = "\"$note\" adicionada",
                            actionLabel = "Desfazer",
                            duration = SnackbarDuration.Short
                        )
                        if (result == SnackbarResult.ActionPerformed) notes.remove(note)
                    }
                }) {
                    Icon(Icons.Filled.Add, contentDescription = "Adicionar nota")
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding) // ← ESSENCIAL: respeita o espaço das barras
        ) {
            when (selectedTab) {
                0 -> NotesTab(notes = notes, onRemove = { notes.removeAt(it) })
                1 -> CenteredMessage(Icons.Filled.Favorite, "Nenhum favorito ainda")
                else -> CenteredMessage(Icons.Filled.AccountCircle, "Olá, Leo!")
            }
        }
    }
}

@Composable
private fun NotesTab(notes: List<String>, onRemove: (Int) -> Unit) {
    if (notes.isEmpty()) {
        CenteredMessage(Icons.Filled.Create, "Sem notas. Toque no + para criar.")
        return
    }
    LazyColumn(contentPadding = PaddingValues(8.dp)) {
        itemsIndexed(notes) { index, note ->
            ListItem(
                headlineContent = { Text(note) },
                supportingContent = { Text("Toque na lixeira para remover") },
                trailingContent = {
                    IconButton(onClick = { onRemove(index) }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Remover $note")
                    }
                }
            )
            HorizontalDivider()
        }
    }
}

@Composable
private fun CenteredMessage(icon: ImageVector, text: String) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = null, Modifier.size(64.dp), tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(12.dp))
        Text(text, style = MaterialTheme.typography.titleMedium)
    }
}

@Preview(showBackground = true, heightDp = 640)
@Composable
private fun ScaffoldExamplePreview() {
    PlaygroundTheme { ScaffoldExample() }
}
