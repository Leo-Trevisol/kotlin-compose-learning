@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package br.com.leotrevisol.composeplayground.catalog

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/**
 * Tela "moldura" de cada exemplo: barra superior com voltar + painel de informações
 * (resumo e APIs) que abre/fecha com animação. O exemplo ocupa o resto da tela.
 */
@Composable
fun ExampleScreen(
    example: Example?,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showInfo by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = example?.let { "${it.id} · ${it.title}" } ?: "Exemplo não encontrado",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                },
                actions = {
                    if (example != null) {
                        IconToggleButton(checked = showInfo, onCheckedChange = { showInfo = it }) {
                            Icon(Icons.Filled.Info, contentDescription = "Sobre este exemplo")
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding) // evita que telas internas apliquem os insets de novo
                .imePadding()                      // empurra o conteúdo quando o teclado abre
        ) {
            if (example == null) {
                Text("Não existe exemplo com esse id.", Modifier.padding(16.dp))
            } else {
                AnimatedVisibility(visible = showInfo) {
                    ExampleInfoPanel(example)
                }

                Box(Modifier.weight(1f).fillMaxWidth()) {
                    example.content()
                }
            }
        }
    }
}

@Composable
private fun ExampleInfoPanel(example: Example) {
    Surface(color = MaterialTheme.colorScheme.secondaryContainer) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Nível ${example.level.title}",
                style = MaterialTheme.typography.labelLarge,
                color = example.level.accent
            )
            Text(example.summary, style = MaterialTheme.typography.bodyMedium)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                example.apis.forEach { api ->
                    SuggestionChip(onClick = {}, label = { Text(api) })
                }
            }
        }
    }
}
