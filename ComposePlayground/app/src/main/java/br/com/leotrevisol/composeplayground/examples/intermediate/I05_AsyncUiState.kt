package br.com.leotrevisol.composeplayground.examples.intermediate

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.leotrevisol.composeplayground.ui.theme.PlaygroundTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException
import kotlin.random.Random

/*
 * I05 — Carregando, sucesso e erro (UiState)
 *
 * Toda tela que busca dados tem pelo menos 3 estados. Modele-os com uma
 * sealed interface — o `when` fica exaustivo e o compilador avisa se faltar um caso:
 *
 *     sealed interface QuoteUiState {
 *         data object Loading : QuoteUiState
 *         data class Success(val quote: Quote) : QuoteUiState
 *         data class Error(val message: String) : QuoteUiState
 *     }
 *
 * O ViewModel faz a chamada no viewModelScope (cancelado automaticamente quando
 * o ViewModel morre) e publica o estado. A UI só faz `when (state)`.
 *
 * Aqui o "repositório" é falso: espera 1,2s e falha em ~25% das vezes,
 * para você ver os três estados.
 */

data class Quote(val text: String, val author: String)

sealed interface QuoteUiState {
    data object Loading : QuoteUiState
    data class Success(val quote: Quote) : QuoteUiState
    data class Error(val message: String) : QuoteUiState
}

/** Simula uma API. Em um app real seria Retrofit/Ktor/Room. */
class FakeQuoteRepository {
    private val quotes = listOf(
        Quote("Simplicidade é a sofisticação máxima.", "Leonardo da Vinci"),
        Quote("Primeiro resolva o problema. Depois, escreva o código.", "John Johnson"),
        Quote("Código é lido muito mais vezes do que é escrito.", "Guido van Rossum"),
        Quote("Faça funcionar, faça direito, faça rápido.", "Kent Beck"),
        Quote("Qualquer tolo escreve código que um computador entende. Bons programadores escrevem código que humanos entendem.", "Martin Fowler")
    )

    suspend fun randomQuote(): Quote {
        delay(1_200) // simula a latência da rede
        if (Random.nextInt(4) == 0) throw IOException("Sem conexão (falha simulada)")
        return quotes.random()
    }
}

class QuoteViewModel(private val repository: FakeQuoteRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<QuoteUiState>(QuoteUiState.Loading)
    val uiState: StateFlow<QuoteUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = QuoteUiState.Loading
            _uiState.value = try {
                QuoteUiState.Success(repository.randomQuote())
            } catch (e: IOException) {
                QuoteUiState.Error(e.message ?: "Erro desconhecido")
            }
        }
    }
}

@Composable
fun AsyncUiStateExample(
    // viewModel { } com initializer = forma simples de passar dependências ao ViewModel
    viewModel: QuoteViewModel = viewModel { QuoteViewModel(FakeQuoteRepository()) }
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    QuoteScreen(state = state, onRetry = viewModel::load)
}

@Composable
private fun QuoteScreen(state: QuoteUiState, onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "Estado atual: ${state::class.simpleName}",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )

        // Crossfade anima a troca entre os estados
        Crossfade(targetState = state, label = "quoteState", modifier = Modifier.weight(1f)) { current ->
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                when (current) {
                    QuoteUiState.Loading -> LoadingContent()
                    is QuoteUiState.Success -> QuoteCard(current.quote)
                    is QuoteUiState.Error -> ErrorContent(current.message, onRetry)
                }
            }
        }

        Button(onClick = onRetry, enabled = state !is QuoteUiState.Loading) {
            Icon(Icons.Filled.Refresh, contentDescription = null, Modifier.size(ButtonDefaults.IconSize))
            Spacer(Modifier.size(ButtonDefaults.IconSpacing))
            Text("Outra frase")
        }
    }
}

@Composable
private fun LoadingContent() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        CircularProgressIndicator()
        Spacer(Modifier.height(12.dp))
        Text("Buscando uma frase...")
    }
}

@Composable
private fun QuoteCard(quote: Quote) {
    ElevatedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("“${quote.text}”", style = MaterialTheme.typography.titleLarge, fontStyle = FontStyle.Italic)
            Text("— ${quote.author}", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.align(Alignment.End))
        }
    }
}

@Composable
private fun ErrorContent(message: String, onRetry: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Filled.Warning, contentDescription = null, Modifier.size(40.dp))
            Text(message, textAlign = TextAlign.Center)
            OutlinedButton(onClick = onRetry) { Text("Tentar novamente") }
        }
    }
}

@Preview(name = "Sucesso", showBackground = true, heightDp = 500)
@Composable
private fun QuoteSuccessPreview() {
    PlaygroundTheme {
        Surface { QuoteScreen(QuoteUiState.Success(Quote("Menos é mais.", "Mies van der Rohe")), onRetry = {}) }
    }
}

@Preview(name = "Erro", showBackground = true, heightDp = 500)
@Composable
private fun QuoteErrorPreview() {
    PlaygroundTheme { Surface { QuoteScreen(QuoteUiState.Error("Sem conexão"), onRetry = {}) } }
}

@Preview(name = "Carregando", showBackground = true, heightDp = 500)
@Composable
private fun QuoteLoadingPreview() {
    PlaygroundTheme { Surface { QuoteScreen(QuoteUiState.Loading, onRetry = {}) } }
}
