package br.com.leotrevisol.composeplayground.examples.basic

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.com.leotrevisol.composeplayground.ui.components.CodeHint
import br.com.leotrevisol.composeplayground.ui.components.DemoSection
import br.com.leotrevisol.composeplayground.ui.components.ExampleColumn
import br.com.leotrevisol.composeplayground.ui.theme.PlaygroundTheme

/*
 * B01 — Olá, Compose!
 *
 * Ideias principais:
 *  • Uma UI em Compose é feita de FUNÇÕES anotadas com @Composable.
 *  • Essas funções não "retornam" uma View: elas EMITEM elementos de UI.
 *  • Funções composable chamam outras funções composable — assim se monta a tela.
 *  • @Preview mostra a função no Android Studio sem rodar o app.
 *
 * Convenções:
 *  • Nome em PascalCase (Greeting, ProfileCard) — como se fosse um "componente".
 *  • Recebe dados por parâmetro e um `modifier: Modifier = Modifier` opcional.
 */

@Composable
fun HelloComposeExample() {
    ExampleColumn {
        DemoSection(
            title = "1. A menor função composable",
            description = "Anotar a função com @Composable diz ao compilador que ela descreve UI."
        ) {
            Greeting(name = "Leo")
            CodeHint(
                """
                @Composable
                fun Greeting(name: String) {
                    Text(text = "Olá, ${'$'}name!")
                }
                """
            )
        }

        DemoSection(
            title = "2. Reutilizando com parâmetros",
            description = "A mesma função, chamada várias vezes com dados diferentes."
        ) {
            listOf("Android", "Kotlin", "Compose").forEach { technology ->
                Greeting(name = technology)
            }
        }

        DemoSection(
            title = "3. Compondo funções",
            description = "ProfileCard é feito de Row + Column + Text + Avatar. " +
                "Telas inteiras são só composables maiores feitos de composables menores."
        ) {
            ProfileCard(name = "Leonardo Trevisol", role = "Android Developer")
            ProfileCard(name = "Compose Playground", role = "Aprendendo do zero")
        }

        DemoSection(
            title = "4. Onde tudo começa: setContent",
            description = "Na Activity, setContent { } é a ponte entre o mundo Android e o Compose."
        ) {
            CodeHint(
                """
                class MainActivity : ComponentActivity() {
                    override fun onCreate(savedInstanceState: Bundle?) {
                        super.onCreate(savedInstanceState)
                        setContent {
                            PlaygroundTheme {
                                Greeting("Leo")
                            }
                        }
                    }
                }
                """
            )
        }

        DemoSection(
            title = "5. @Preview",
            description = "Abra este arquivo no Android Studio e veja o painel Split/Design: " +
                "os previews abaixo aparecem em modo claro e escuro."
        ) {
            CodeHint(
                """
                @Preview(name = "Claro", showBackground = true)
                @Preview(name = "Escuro", uiMode = UI_MODE_NIGHT_YES)
                @Composable
                private fun ProfileCardPreview() {
                    PlaygroundTheme { ProfileCard("Leo", "Dev") }
                }
                """
            )
        }
    }
}

/** Composable simples: recebe dados e emite um Text. */
@Composable
private fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Olá, $name!",
        modifier = modifier,
        style = MaterialTheme.typography.titleMedium
    )
}

/** Composable composto por outros composables. */
@Composable
private fun ProfileCard(name: String, role: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Avatar(initial = name.first())
            Spacer(Modifier.width(16.dp))
            Column {
                Text(text = name, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = role,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun Avatar(initial: Char) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .background(MaterialTheme.colorScheme.primary, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initial.uppercase(),
            color = MaterialTheme.colorScheme.onPrimary,
            fontWeight = FontWeight.Bold
        )
    }
}

// Dois previews do mesmo componente: claro e escuro.
@Preview(name = "Claro", showBackground = true)
@Preview(name = "Escuro", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ProfileCardPreview() {
    PlaygroundTheme {
        Surface {
            ProfileCard(
                name = "Leonardo Trevisol",
                role = "Android Developer",
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun HelloComposeExamplePreview() {
    PlaygroundTheme { Surface { HelloComposeExample() } }
}
