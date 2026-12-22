package br.com.leotrevisol.composeplayground.examples.advanced

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import br.com.leotrevisol.composeplayground.ui.components.CodeHint
import br.com.leotrevisol.composeplayground.ui.components.DemoSection
import br.com.leotrevisol.composeplayground.ui.components.ExampleColumn
import br.com.leotrevisol.composeplayground.ui.theme.PlaygroundTheme

/*
 * A02 — CompositionLocal
 *
 * Um jeito de passar dados para BAIXO na árvore sem repassar parâmetro por parâmetro.
 * É assim que MaterialTheme.colorScheme, LocalContext, LocalDensity... funcionam.
 *
 *     val LocalUser = compositionLocalOf { "Visitante" }      // 1. declarar (com valor padrão)
 *     CompositionLocalProvider(LocalUser provides "Leo") {    // 2. fornecer
 *         Saudacao()                                          // 3. ler: LocalUser.current
 *     }
 *
 * compositionLocalOf        → quando o valor muda, recompõe só quem LÊ .current
 * staticCompositionLocalOf  → quando muda, recompõe TODO o conteúdo do provider
 *                             (mais barato para valores que quase nunca mudam)
 *
 * ⚠️ Use com moderação: dependências escondidas deixam o código difícil de entender.
 *    Bom para: tema, espaçamentos, configurações transversais. Ruim para: dados da tela.
 */

/** Espaçamentos do "design system" — praticamente nunca mudam → static. */
@Immutable
data class Spacing(val small: Dp = 4.dp, val medium: Dp = 12.dp, val large: Dp = 24.dp)

val LocalSpacing = staticCompositionLocalOf { Spacing() }

/** Usuário logado — pode mudar → compositionLocalOf. */
val LocalUserName = compositionLocalOf { "Visitante" }

@Composable
fun CompositionLocalExample() {
    ExampleColumn {
        DemoSection(
            title = "1. LocalContentColor (o que o tema usa)",
            description = "Text e Icon sem cor explícita leem LocalContentColor.current. " +
                "Fornecendo outro valor, todos os filhos mudam juntos."
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                IconAndText("Padrão")
                CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.error) {
                    IconAndText("error")
                }
                CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.tertiary) {
                    IconAndText("tertiary")
                }
            }
        }

        DemoSection(
            title = "2. CompositionLocal próprio",
            description = "Troque o usuário: só os componentes que leem LocalUserName.current mudam, " +
                "sem passar o nome por parâmetro em nenhum nível intermediário."
        ) {
            val users = listOf("Visitante", "Leo", "Ana")
            var user by remember { mutableStateOf(users[1]) }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                users.forEach { name ->
                    FilterChip(selected = name == user, onClick = { user = name }, label = { Text(name) })
                }
            }
            CompositionLocalProvider(LocalUserName provides user) {
                // Nenhum desses recebe o nome como parâmetro:
                AppHeader()
            }
            CodeHint(
                """
                val LocalUserName = compositionLocalOf { "Visitante" }

                CompositionLocalProvider(LocalUserName provides user) {
                    AppHeader()   // → Toolbar() → Greeting() lê LocalUserName.current
                }
                """
            )
        }

        DemoSection(
            title = "3. Sobrescrevendo em sub-árvores",
            description = "O valor mais PRÓXIMO vence. Aqui, um bloco interno usa espaçamentos maiores."
        ) {
            SpacedBoxes(label = "Spacing padrão")
            CompositionLocalProvider(LocalSpacing provides Spacing(small = 12.dp, medium = 24.dp, large = 40.dp)) {
                SpacedBoxes(label = "Spacing \"confortável\"")
            }
        }

        DemoSection(
            title = "4. Locals que o Android já fornece",
            description = "Úteis no dia a dia — mas lembre: ler um local cria dependência implícita."
        ) {
            val configuration = LocalConfiguration.current
            val density = LocalDensity.current
            Text("LocalConfiguration.screenWidthDp = ${configuration.screenWidthDp}")
            Text("LocalConfiguration.screenHeightDp = ${configuration.screenHeightDp}")
            Text("LocalConfiguration.fontScale = ${configuration.fontScale}")
            Text("LocalDensity.density = ${density.density} (1dp = ${density.density}px)")
            Text("Outros: LocalContext, LocalFocusManager, LocalUriHandler, LocalLifecycleOwner, LocalView...")
        }
    }
}

@Composable
private fun IconAndText(label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Filled.Star, contentDescription = null) // sem tint → LocalContentColor
        Text(label)                                        // sem color → LocalContentColor
    }
}

@Composable
private fun AppHeader() {
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Toolbar()
    }
}

@Composable
private fun Toolbar() {
    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        Text("MeuApp", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        Greeting()
    }
}

@Composable
private fun Greeting() {
    // Lê o valor fornecido lá em cima, sem ninguém ter passado por parâmetro
    val user = LocalUserName.current
    Text("Olá, $user 👋")
}

@Composable
private fun SpacedBoxes(label: String) {
    val spacing = LocalSpacing.current
    Column(verticalArrangement = Arrangement.spacedBy(spacing.small)) {
        Text("$label (small=${spacing.small}, medium=${spacing.medium})", style = MaterialTheme.typography.labelMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(spacing.medium)) {
            repeat(4) {
                Box(
                    Modifier
                        .size(32.dp)
                        .background(Color(0xFF80CBC4), RoundedCornerShape(6.dp))
                )
            }
        }
    }
}

@Preview(showBackground = true, heightDp = 1100)
@Composable
private fun CompositionLocalExamplePreview() {
    PlaygroundTheme { Surface { CompositionLocalExample() } }
}
