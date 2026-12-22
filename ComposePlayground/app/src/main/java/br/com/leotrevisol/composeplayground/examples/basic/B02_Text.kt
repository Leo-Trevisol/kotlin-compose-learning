package br.com.leotrevisol.composeplayground.examples.basic

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import br.com.leotrevisol.composeplayground.R
import br.com.leotrevisol.composeplayground.ui.components.CodeHint
import br.com.leotrevisol.composeplayground.ui.components.DemoSection
import br.com.leotrevisol.composeplayground.ui.components.ExampleColumn
import br.com.leotrevisol.composeplayground.ui.theme.PlaygroundTheme

/*
 * B02 — Text e estilos
 *
 *  • Prefira `style = MaterialTheme.typography.X` em vez de fontSize "solto":
 *    o app fica consistente e respeita o tema.
 *  • Parâmetros diretos (color, fontWeight, textAlign...) sobrescrevem o style.
 *  • Use `sp` para texto (respeita o tamanho de fonte do usuário) e `dp` para o resto.
 *  • Textos fixos devem vir do strings.xml com stringResource(R.string.x).
 */

@Composable
fun TextExample() {
    ExampleColumn {
        DemoSection(
            title = "1. Escala tipográfica do tema",
            description = "Os estilos do Material 3, do maior para o menor."
        ) {
            Text("headlineSmall", style = MaterialTheme.typography.headlineSmall)
            Text("titleLarge", style = MaterialTheme.typography.titleLarge)
            Text("titleMedium", style = MaterialTheme.typography.titleMedium)
            Text("bodyLarge", style = MaterialTheme.typography.bodyLarge)
            Text("bodyMedium", style = MaterialTheme.typography.bodyMedium)
            Text("labelSmall", style = MaterialTheme.typography.labelSmall)
            CodeHint("""Text("Título", style = MaterialTheme.typography.titleLarge)""")
        }

        DemoSection(title = "2. Parâmetros de estilo") {
            Text("Cor primária do tema", color = MaterialTheme.colorScheme.primary)
            Text("Negrito (FontWeight.Bold)", fontWeight = FontWeight.Bold)
            Text("Itálico (FontStyle.Italic)", fontStyle = FontStyle.Italic)
            Text("Monoespaçada (FontFamily.Monospace)", fontFamily = FontFamily.Monospace)
            Text("Tamanho 22.sp", fontSize = 22.sp)
            Text("E S P A Ç A D O", letterSpacing = 4.sp)
            Text("Sublinhado", textDecoration = TextDecoration.Underline)
            Text("Riscado", textDecoration = TextDecoration.LineThrough)
            Text("Centralizado", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        }

        DemoSection(
            title = "3. Limitar linhas",
            description = "maxLines + overflow evitam que um texto longo quebre o layout."
        ) {
            val longText = "Jetpack Compose é o toolkit moderno do Android para construir " +
                "interfaces nativas de forma declarativa, usando apenas Kotlin. " +
                "Ele simplifica e acelera o desenvolvimento de UI."
            Text(longText, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(longText, maxLines = 2, overflow = TextOverflow.Ellipsis)
            CodeHint("""Text(texto, maxLines = 2, overflow = TextOverflow.Ellipsis)""")
        }

        DemoSection(
            title = "4. Vários estilos no mesmo texto",
            description = "buildAnnotatedString aplica estilos diferentes em trechos do texto."
        ) {
            // Lemos a cor do tema ANTES, fora do builder.
            val primary = MaterialTheme.colorScheme.primary
            Text(
                buildAnnotatedString {
                    append("Compose é ")
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = primary)) {
                        append("declarativo")
                    }
                    append(", ")
                    withStyle(SpanStyle(fontStyle = FontStyle.Italic)) { append("reativo") }
                    append(" e ")
                    withStyle(SpanStyle(textDecoration = TextDecoration.Underline)) { append("100% Kotlin") }
                    append(".")
                }
            )
            CodeHint(
                """
                Text(buildAnnotatedString {
                    append("Compose é ")
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                        append("declarativo")
                    }
                })
                """
            )
        }

        DemoSection(
            title = "5. Links clicáveis",
            description = "withLink + LinkAnnotation.Url abre o navegador ao tocar."
        ) {
            val linkColor = MaterialTheme.colorScheme.primary
            Text(
                buildAnnotatedString {
                    append("Leia a ")
                    withLink(
                        LinkAnnotation.Url(
                            url = "https://developer.android.com/develop/ui/compose",
                            styles = TextLinkStyles(
                                style = SpanStyle(
                                    color = linkColor,
                                    textDecoration = TextDecoration.Underline
                                )
                            )
                        )
                    ) {
                        append("documentação oficial do Compose")
                    }
                    append(".")
                }
            )
        }

        DemoSection(
            title = "6. Texto selecionável e strings.xml",
            description = "Por padrão o texto não pode ser copiado. Envolva com SelectionContainer."
        ) {
            SelectionContainer {
                Text("Pressione e segure para selecionar e copiar este texto.")
            }
            Text(stringResource(R.string.greeting_from_resources))
            CodeHint("""Text(stringResource(R.string.greeting_from_resources))""")
        }
    }
}

@Preview(showBackground = true, heightDp = 1200)
@Composable
private fun TextExamplePreview() {
    PlaygroundTheme { Surface { TextExample() } }
}
