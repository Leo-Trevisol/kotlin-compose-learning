@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)

package br.com.leotrevisol.composeplayground.catalog

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.com.leotrevisol.composeplayground.ui.theme.PlaygroundTheme

/**
 * Tela inicial: lista todos os exemplos agrupados por nível.
 *
 * Ela própria já usa vários conceitos do playground:
 *  - LargeTopAppBar que encolhe ao rolar (nestedScroll + scrollBehavior)
 *  - busca com estado salvo (rememberSaveable)
 *  - filtros com FilterChip
 *  - LazyColumn com stickyHeader
 */
@Composable
fun CatalogScreen(
    onExampleClick: (Example) -> Unit,
    modifier: Modifier = Modifier,
    examples: List<Example> = ExampleRegistry.all
) {
    var query by rememberSaveable { mutableStateOf("") }
    var selectedLevel by rememberSaveable { mutableStateOf<Level?>(null) }
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    // Recalcula a lista filtrada só quando a busca, o filtro ou a lista mudam.
    val filtered = remember(query, selectedLevel, examples) {
        examples.filter { example ->
            val matchesLevel = selectedLevel == null || example.level == selectedLevel
            val matchesQuery = query.isBlank() ||
                example.title.contains(query, ignoreCase = true) ||
                example.summary.contains(query, ignoreCase = true) ||
                example.id.contains(query, ignoreCase = true) ||
                example.apis.any { it.contains(query, ignoreCase = true) }
            matchesLevel && matchesQuery
        }
    }
    val grouped = remember(filtered) { filtered.groupBy { it.level } }

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeTopAppBar(
                title = { Text("Compose Playground", fontWeight = FontWeight.Bold) },
                scrollBehavior = scrollBehavior
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = innerPadding.calculateTopPadding(),
                bottom = innerPadding.calculateBottomPadding() + 24.dp
            )
        ) {
            item(key = "search") {
                SearchAndFilters(
                    totalExamples = examples.size,
                    query = query,
                    onQueryChange = { query = it },
                    selectedLevel = selectedLevel,
                    onLevelSelected = { level ->
                        selectedLevel = if (selectedLevel == level) null else level
                    }
                )
            }

            if (filtered.isEmpty()) {
                item(key = "empty") {
                    Text(
                        text = "Nenhum exemplo encontrado para \"$query\".",
                        modifier = Modifier.padding(24.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            grouped.forEach { (level, levelExamples) ->
                stickyHeader(key = level.name) {
                    LevelHeader(level = level, count = levelExamples.size)
                }
                items(levelExamples, key = { it.id }) { example ->
                    ExampleCard(
                        example = example,
                        onClick = { onExampleClick(example) },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchAndFilters(
    totalExamples: Int,
    query: String,
    onQueryChange: (String) -> Unit,
    selectedLevel: Level?,
    onLevelSelected: (Level) -> Unit
) {
    Column(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "$totalExamples exemplos executáveis, do básico ao avançado. " +
                "Toque em um para abrir; use o ícone ⓘ para ver o resumo e as APIs.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Buscar por título ou API (ex.: LazyColumn)") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(Icons.Filled.Clear, contentDescription = "Limpar busca")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(50)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Level.entries.forEach { level ->
                FilterChip(
                    selected = selectedLevel == level,
                    onClick = { onLevelSelected(level) },
                    label = { Text(level.title) }
                )
            }
        }
    }
}

@Composable
private fun LevelHeader(level: Level, count: Int) {
    Surface(color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .background(level.accent, RoundedCornerShape(50))
            )
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = "${level.title} • $count",
                    style = MaterialTheme.typography.titleMedium,
                    color = level.accent
                )
                Text(
                    text = level.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ExampleCard(example: Example, onClick: () -> Unit, modifier: Modifier = Modifier) {
    ElevatedCard(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
            // "Selo" com o código do exemplo (B01, I04, A10...)
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(example.level.accent.copy(alpha = 0.15f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = example.id,
                    color = example.level.accent,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelLarge
                )
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(example.title, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = example.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = example.apis.joinToString(" · "),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CatalogScreenPreview() {
    PlaygroundTheme {
        CatalogScreen(onExampleClick = {})
    }
}
