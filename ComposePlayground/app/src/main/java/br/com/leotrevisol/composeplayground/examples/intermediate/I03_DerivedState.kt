package br.com.leotrevisol.composeplayground.examples.intermediate

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.com.leotrevisol.composeplayground.ui.components.CodeHint
import br.com.leotrevisol.composeplayground.ui.components.DemoSection
import br.com.leotrevisol.composeplayground.ui.components.ExampleColumn
import br.com.leotrevisol.composeplayground.ui.components.InfoPill
import br.com.leotrevisol.composeplayground.ui.components.rememberRecompositionCount
import br.com.leotrevisol.composeplayground.ui.theme.PlaygroundTheme
import kotlinx.coroutines.launch

/*
 * I03 — derivedStateOf
 *
 * Use quando um estado é CALCULADO a partir de outro que muda MUITO MAIS
 * do que o resultado.
 *
 * Exemplo clássico: listState.firstVisibleItemIndex muda a cada item rolado,
 * mas "mostrar botão de voltar ao topo?" só muda entre true/false.
 *
 *     val showButton by remember {
 *         derivedStateOf { listState.firstVisibleItemIndex > 0 }
 *     }
 *
 * Assim só recompõe quando o BOOLEAN muda, não a cada pixel rolado.
 *
 * ❌ Não use derivedStateOf quando o resultado muda junto com a entrada
 *    (ex.: nomeCompleto = nome + sobrenome). Aí basta calcular direto.
 */

@Composable
fun DerivedStateExample() {
    ExampleColumn {
        DemoSection(
            title = "1. Botão \"voltar ao topo\"",
            description = "Role a lista. O botão aparece depois do primeiro item, e o contador mostra " +
                "que o botão quase não recompõe, mesmo com a lista rolando sem parar."
        ) {
            ScrollToTopDemo()
            CodeHint(
                """
                val listState = rememberLazyListState()
                val showButton by remember {
                    derivedStateOf { listState.firstVisibleItemIndex > 0 }
                }
                """
            )
        }

        DemoSection(
            title = "2. Validação derivada",
            description = "isStrong só muda quando a senha CRUZA o limite de regras. " +
                "Digitar mais letras numa senha que já é forte não recompõe o indicador."
        ) {
            var password by remember { mutableStateOf("") }
            val isStrong by remember {
                derivedStateOf {
                    password.length >= 8 && password.any { it.isDigit() } && password.any { it.isUpperCase() }
                }
            }
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Senha") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            StrengthBadge(isStrong = isStrong)
            Text(
                "Regras: 8+ caracteres, 1 número e 1 letra maiúscula.",
                style = MaterialTheme.typography.bodySmall
            )
        }

        DemoSection(
            title = "3. Quando NÃO usar",
            description = null
        ) {
            CodeHint(
                """
                // ❌ desnecessário: o resultado muda sempre que as entradas mudam
                val fullName by remember { derivedStateOf { "${'$'}first ${'$'}last" } }

                // ✅ basta calcular (ou remember(first, last) se for caro)
                val fullName = "${'$'}first ${'$'}last"
                """
            )
        }
    }
}

@Composable
private fun ScrollToTopDemo() {
    val parentRecompositions = rememberRecompositionCount()
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    // Muda só entre true/false — não a cada item rolado.
    val showButton by remember { derivedStateOf { listState.firstVisibleItemIndex > 0 } }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(320.dp)
            .background(MaterialTheme.colorScheme.surfaceContainerLow, RoundedCornerShape(12.dp))
    ) {
        LazyColumn(state = listState, modifier = Modifier.fillMaxSize()) {
            items(100) { index ->
                ListItem(
                    headlineContent = { Text("Item ${index + 1}") },
                    supportingContent = { Text("Role para baixo ↓") }
                )
            }
        }

        AnimatedVisibility(
            visible = showButton,
            enter = fadeIn() + scaleIn(),
            exit = fadeOut() + scaleOut(),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            ScrollTopButton(onClick = { scope.launch { listState.animateScrollToItem(0) } })
        }

        // Este rótulo lê firstVisibleItemIndex DIRETAMENTE (dentro dele) → recompõe a cada item.
        // Repare que passamos o listState, e não o índice: assim a leitura acontece no
        // rótulo e não aqui no pai — o pai continua recompondo pouco.
        FirstIndexLabel(
            listState = listState,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp)
        )
        InfoPill(
            "pai: $parentRecompositions",
            Modifier
                .align(Alignment.TopStart)
                .padding(8.dp)
        )
    }
}

@Composable
private fun ScrollTopButton(onClick: () -> Unit) {
    val recompositions = rememberRecompositionCount()
    ExtendedFloatingActionButton(
        onClick = onClick,
        icon = { Icon(Icons.Filled.KeyboardArrowUp, contentDescription = null) },
        text = { Text("Topo ($recompositions)") }
    )
}

@Composable
private fun FirstIndexLabel(listState: LazyListState, modifier: Modifier = Modifier) {
    val recompositions = rememberRecompositionCount()
    InfoPill("1º visível: ${listState.firstVisibleItemIndex} • recomposições: $recompositions", modifier)
}

@Composable
private fun StrengthBadge(isStrong: Boolean) {
    val recompositions = rememberRecompositionCount()
    InfoPill(
        if (isStrong) "✅ Senha forte (recomposições: $recompositions)"
        else "⚠️ Senha fraca (recomposições: $recompositions)"
    )
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun DerivedStateExamplePreview() {
    PlaygroundTheme { Surface { DerivedStateExample() } }
}
