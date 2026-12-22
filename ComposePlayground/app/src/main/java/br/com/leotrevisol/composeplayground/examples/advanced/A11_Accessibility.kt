package br.com.leotrevisol.composeplayground.examples.advanced

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.com.leotrevisol.composeplayground.ui.components.CodeHint
import br.com.leotrevisol.composeplayground.ui.components.DemoSection
import br.com.leotrevisol.composeplayground.ui.components.ExampleColumn
import br.com.leotrevisol.composeplayground.ui.theme.PlaygroundTheme

/*
 * A11 — Acessibilidade e semântica
 *
 * Leitores de tela (TalkBack) não "veem" pixels: leem a ÁRVORE DE SEMÂNTICA.
 * Componentes do Material já preenchem quase tudo; você completa onde precisa:
 *
 *  • contentDescription  → descreve ícones/imagens (null se for decorativo)
 *  • Modifier.semantics(mergeDescendants = true) → lê um card como UMA frase
 *  • clickable(onClickLabel = "...", role = Role.Button) → diz O QUE o toque faz
 *  • semantics { heading() } → permite navegar por títulos
 *  • stateDescription → descreve estados customizados ("3 de 5 estrelas")
 *  • clearAndSetSemantics { } → substitui a semântica dos filhos por uma descrição única
 *  • Área de toque mínima: 48x48dp (minimumInteractiveComponentSize)
 *  • Use sp nos textos e teste com fonte grande; garanta contraste suficiente
 *
 * Para testar: ative o TalkBack no aparelho, ou use o Accessibility Scanner.
 * Nos testes, as mesmas semânticas são usadas pelo ComposeTestRule (onNodeWithContentDescription...).
 */

@Composable
fun AccessibilityExample() {
    ExampleColumn {
        Text(
            "Configurações de conta",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.semantics { heading() } // TalkBack: "Configurações de conta, título"
        )

        DemoSection(
            title = "1. contentDescription: informativo x decorativo",
            description = "Ícone que SIGNIFICA algo precisa de descrição. Ícone ao lado de um texto que já diz tudo: null."
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                // Informativo: sem texto ao lado → precisa de descrição
                Icon(Icons.Filled.Warning, contentDescription = "Atenção: sem conexão", tint = MaterialTheme.colorScheme.error)
                // Decorativo: o texto já explica → null
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Email, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("contato@exemplo.com")
                }
            }
        }

        DemoSection(
            title = "2. mergeDescendants: um card, uma leitura",
            description = "Sem merge, o TalkBack para em cada Text. Com merge, lê \"Leo, Android Developer, online\" de uma vez."
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics(mergeDescendants = true) {}
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh, RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .size(44.dp)
                        .background(MaterialTheme.colorScheme.primary, CircleShape),
                    contentAlignment = Alignment.Center
                ) { Text("L", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold) }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("Leo", style = MaterialTheme.typography.titleMedium)
                    Text("Android Developer", style = MaterialTheme.typography.bodySmall)
                }
                Spacer(Modifier.weight(1f))
                Text("online", color = MaterialTheme.colorScheme.primary)
            }
        }

        DemoSection(
            title = "3. Clique com rótulo e papel",
            description = "onClickLabel completa a frase \"toque duas vezes para ...\"; role informa o tipo de controle."
        ) {
            var opened by remember { mutableIntStateOf(0) }
            Text(
                "Ver detalhes do pedido #1234 (aberto $opened vezes)",
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClickLabel = "abrir detalhes do pedido", role = Role.Button) { opened++ }
                    .padding(16.dp)
            )
            CodeHint("""Modifier.clickable(onClickLabel = "abrir detalhes", role = Role.Button) { ... }""")
        }

        DemoSection(
            title = "4. Estado customizado: avaliação por estrelas",
            description = "Cinco ícones viram UM controle: \"Avaliação, 3 de 5 estrelas\"."
        ) {
            var rating by remember { mutableIntStateOf(3) }
            Row(
                modifier = Modifier.clearAndSetSemantics {
                    contentDescription = "Avaliação"
                    stateDescription = "$rating de 5 estrelas"
                }
            ) {
                (1..5).forEach { star ->
                    IconButton(onClick = { rating = star }) {
                        Icon(
                            Icons.Filled.Star,
                            contentDescription = null,
                            tint = if (star <= rating) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                        )
                    }
                }
            }
            Text(
                "(Para um controle 100% acessível, também exponha ações de aumentar/diminuir com customActions ou use um Slider.)",
                style = MaterialTheme.typography.bodySmall
            )
        }

        DemoSection(
            title = "5. Linha inteira alternável",
            description = "toggleable + role = Switch: o TalkBack lê \"Modo escuro, chave, ativado\"."
        ) {
            var enabled by remember { mutableStateOf(false) }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .toggleable(value = enabled, role = Role.Switch, onValueChange = { enabled = it })
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Settings, contentDescription = null)
                Spacer(Modifier.width(12.dp))
                Text("Modo escuro", modifier = Modifier.weight(1f))
                Switch(checked = enabled, onCheckedChange = null)
            }
        }

        DemoSection(
            title = "6. Área mínima de toque (48dp)",
            description = "O ícone tem 20dp, mas a área clicável tem 48dp graças ao minimumInteractiveComponentSize()."
        ) {
            var taps by remember { mutableIntStateOf(0) }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .minimumInteractiveComponentSize()
                        .clickable(onClickLabel = "curtir", role = Role.Button) { taps++ }
                        .background(MaterialTheme.colorScheme.secondaryContainer, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.ThumbUp, contentDescription = "Curtir", Modifier.size(20.dp))
                }
                Spacer(Modifier.width(12.dp))
                Text("Curtidas: $taps")
            }
        }
    }
}

@Preview(showBackground = true, heightDp = 1500, fontScale = 1.3f)
@Composable
private fun AccessibilityExamplePreview() {
    PlaygroundTheme { Surface { AccessibilityExample() } }
}
