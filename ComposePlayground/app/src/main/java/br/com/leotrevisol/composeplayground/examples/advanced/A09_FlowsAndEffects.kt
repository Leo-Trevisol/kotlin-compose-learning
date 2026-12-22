@file:OptIn(FlowPreview::class)

package br.com.leotrevisol.composeplayground.examples.advanced

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.leotrevisol.composeplayground.ui.components.CodeHint
import br.com.leotrevisol.composeplayground.ui.components.DemoSection
import br.com.leotrevisol.composeplayground.ui.components.ExampleColumn
import br.com.leotrevisol.composeplayground.ui.components.InfoPill
import br.com.leotrevisol.composeplayground.ui.theme.PlaygroundTheme
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/*
 * A09 — Flows e estado assíncrono
 *
 *  produceState(inicial) { value = ... }
 *    → transforma uma fonte assíncrona (callback, suspend, loop) em State.
 *
 *  snapshotFlow { estadoCompose }
 *    → o CAMINHO INVERSO: transforma leituras de State em um Flow, para usar
 *      operadores (debounce, distinctUntilChanged, filter...).
 *
 *  flow.collectAsStateWithLifecycle(inicial)
 *    → coleta um Flow como State, respeitando o ciclo de vida.
 *
 *  Em produção, prefira fazer esse trabalho no ViewModel e expor um StateFlow.
 *  Aqui fica tudo na UI só para estudar as APIs isoladamente.
 */

private val allCities = listOf(
    "Porto Alegre", "Caxias do Sul", "Pelotas", "Canoas", "Santa Maria", "Gravataí", "Novo Hamburgo",
    "São Leopoldo", "Passo Fundo", "Florianópolis", "Curitiba", "São Paulo", "Rio de Janeiro", "Belo Horizonte"
)

@Composable
fun FlowsAndEffectsExample() {
    ExampleColumn {
        DemoSection(
            title = "1. produceState: um relógio",
            description = "Um loop com delay produz um novo valor a cada segundo. Sai da tela → o loop é cancelado."
        ) {
            val formatter = remember { SimpleDateFormat("HH:mm:ss", Locale.getDefault()) }
            val time by produceState(initialValue = formatter.format(Date())) {
                while (true) {
                    delay(1_000)
                    value = formatter.format(Date())
                }
            }
            Text(time, style = MaterialTheme.typography.displaySmall, fontFamily = FontFamily.Monospace)
            CodeHint(
                """
                val time by produceState(initialValue = agora()) {
                    while (true) {
                        delay(1_000)
                        value = agora()
                    }
                }
                """
            )
        }

        DemoSection(
            title = "2. Busca com debounce (snapshotFlow)",
            description = "A \"busca\" só roda 400ms depois que você PARA de digitar. Compare os contadores."
        ) {
            DebouncedSearchDemo()
            CodeHint(
                """
                LaunchedEffect(Unit) {
                    snapshotFlow { query }       // State → Flow
                        .debounce(400)
                        .distinctUntilChanged()
                        .collectLatest { q -> results = buscar(q) }
                }
                """
            )
        }

        DemoSection(
            title = "3. snapshotFlow para analytics de rolagem",
            description = "Registra cada vez que o primeiro item visível muda — sem recompor nada."
        ) {
            ScrollAnalyticsDemo()
        }

        DemoSection(
            title = "4. Flow → State",
            description = "Um Flow frio que emite a cada 500ms, coletado com collectAsStateWithLifecycle."
        ) {
            val ticker = remember {
                flow {
                    var i = 0
                    while (true) {
                        emit(i++)
                        delay(500)
                    }
                }
            }
            val tick by ticker.collectAsStateWithLifecycle(initialValue = 0)
            LinearProgressIndicator(progress = { (tick % 20) / 19f }, modifier = Modifier.fillMaxWidth())
            InfoPill("Emissões recebidas: $tick")
        }
    }
}

@Composable
private fun DebouncedSearchDemo() {
    var query by remember { mutableStateOf("") }
    var keystrokes by remember { mutableIntStateOf(0) }
    var searches by remember { mutableIntStateOf(0) }
    var searching by remember { mutableStateOf(false) }
    var results by remember { mutableStateOf(allCities) }

    LaunchedEffect(Unit) {
        snapshotFlow { query }
            .debounce(400)
            .distinctUntilChanged()
            .collectLatest { q ->
                searching = true
                delay(300) // simula a chamada à API
                results = allCities.filter { it.contains(q.trim(), ignoreCase = true) }
                searches++
                searching = false
            }
    }

    OutlinedTextField(
        value = query,
        onValueChange = { query = it; keystrokes++ },
        label = { Text("Buscar cidade") },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        InfoPill("teclas: $keystrokes")
        InfoPill("buscas: $searches")
    }
    if (searching) LinearProgressIndicator(Modifier.fillMaxWidth())
    Text(
        if (results.isEmpty()) "Nenhuma cidade encontrada." else results.joinToString(" • "),
        style = MaterialTheme.typography.bodyMedium
    )
}

@Composable
private fun ScrollAnalyticsDemo() {
    val listState = rememberLazyListState()
    val events = remember { mutableStateListOf<String>() }

    LaunchedEffect(listState) {
        snapshotFlow { listState.firstVisibleItemIndex }
            .distinctUntilChanged()
            .filter { it % 5 == 0 } // só registra múltiplos de 5, para não poluir
            .collect { index ->
                events.add(0, "viu o item $index")
                if (events.size > 5) events.removeAt(events.lastIndex)
            }
    }

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .background(MaterialTheme.colorScheme.surfaceContainerLow, RoundedCornerShape(12.dp))
    ) {
        items(60) { index -> ListItem(headlineContent = { Text("Item $index") }) }
    }
    events.forEach { Text("📊 $it", style = MaterialTheme.typography.bodySmall, fontFamily = FontFamily.Monospace) }
}

@Preview(showBackground = true, heightDp = 1300)
@Composable
private fun FlowsAndEffectsExamplePreview() {
    PlaygroundTheme { Surface { FlowsAndEffectsExample() } }
}
