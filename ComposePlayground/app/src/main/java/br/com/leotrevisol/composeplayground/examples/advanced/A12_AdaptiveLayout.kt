package br.com.leotrevisol.composeplayground.examples.advanced

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import br.com.leotrevisol.composeplayground.ui.components.CodeHint
import br.com.leotrevisol.composeplayground.ui.components.DemoSection
import br.com.leotrevisol.composeplayground.ui.components.ExampleColumn
import br.com.leotrevisol.composeplayground.ui.components.InfoPill
import br.com.leotrevisol.composeplayground.ui.theme.PlaygroundTheme
import kotlin.math.roundToInt

/*
 * A12 — Layouts adaptativos
 *
 * Celulares, dobráveis, tablets, Chromebooks, janelas redimensionáveis...
 * A UI deve reagir ao ESPAÇO DISPONÍVEL, não ao "tipo de aparelho".
 *
 * Breakpoints do Material (Window Size Classes, pela largura):
 *   Compact  < 600dp   → 1 coluna, navegação embaixo (NavigationBar)
 *   Medium   600–840dp → 2 colunas ou lista + detalhe, NavigationRail
 *   Expanded > 840dp   → lista + detalhe lado a lado, painéis
 *
 * Ferramentas:
 *   BoxWithConstraints { maxWidth }      → decide com base no espaço que ESTE componente recebeu
 *   currentWindowAdaptiveInfo()          → (lib material3-adaptive) tamanho da JANELA inteira
 *   NavigationSuiteScaffold, ListDetailPaneScaffold → componentes adaptativos prontos
 *
 * Abaixo, o slider SIMULA larguras diferentes para o mesmo componente.
 */

private data class Message(val id: Int, val from: String, val preview: String, val body: String)

private val inbox = listOf(
    Message(1, "Ana", "Revisão do layout", "Oi Leo! Dei uma olhada no layout novo e ficou ótimo no tablet. Só ajustaria o espaçamento do cabeçalho."),
    Message(2, "Bruno", "Deploy de sexta", "O deploy de sexta foi adiado para segunda por causa da migração do banco."),
    Message(3, "Carla", "Café amanhã?", "Bora tomar um café amanhã às 10h para conversar sobre o projeto?"),
    Message(4, "Diego", "PR #42", "Deixei alguns comentários no seu PR. Nada grave, só sugestões de nome.")
)

@Composable
fun AdaptiveLayoutExample() {
    val configuration = LocalConfiguration.current
    ExampleColumn {
        DemoSection(
            title = "Este aparelho agora",
            description = "Valores reais da tela (gire o aparelho para ver mudar)."
        ) {
            val orientation = if (configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) "paisagem" else "retrato"
            InfoPill("${configuration.screenWidthDp}dp x ${configuration.screenHeightDp}dp • $orientation")
            InfoPill("Classe de largura: ${widthClassName(configuration.screenWidthDp.dp)}")
        }

        var simulatedWidth by remember { mutableFloatStateOf(360f) }
        DemoSection(
            title = "1. BoxWithConstraints (simulador)",
            description = "Arraste o slider: abaixo de 600dp mostra só a lista; acima, lista + detalhe lado a lado."
        ) {
            Text("Largura simulada: ${simulatedWidth.roundToInt()}dp • ${widthClassName(simulatedWidth.dp)}")
            Slider(value = simulatedWidth, onValueChange = { simulatedWidth = it }, valueRange = 300f..900f)

            // Rola na horizontal quando a largura simulada passa da tela real
            Box(Modifier.horizontalScroll(rememberScrollState())) {
                Box(
                    Modifier
                        .width(simulatedWidth.dp)
                        .height(300.dp)
                        .border(2.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                        .padding(2.dp)
                ) {
                    AdaptiveInbox()
                }
            }
            CodeHint(
                """
                BoxWithConstraints {
                    if (maxWidth < 600.dp) {
                        InboxList(onClick = { selected = it })
                    } else {
                        Row {
                            InboxList(Modifier.weight(1f), onClick = { selected = it })
                            MessageDetail(selected, Modifier.weight(1.5f))
                        }
                    }
                }
                """
            )
        }

        DemoSection(
            title = "2. Dicas",
            description = null
        ) {
            listOf(
                "Pense em espaço disponível, não em \"celular x tablet\".",
                "Evite travar orientação (screenOrientation) — dobráveis e Chromebooks agradecem.",
                "Use weight, fillMaxWidth(fração) e widthIn(max = 600.dp) para limitar textos longos.",
                "Para apps maiores, use a biblioteca androidx.compose.material3.adaptive.",
                "Teste com @Preview(device = Devices.TABLET) e @PreviewScreenSizes."
            ).forEach { Text("• $it", style = MaterialTheme.typography.bodyMedium) }
        }
    }
}

@Composable
private fun AdaptiveInbox() {
    var selectedId by remember { mutableStateOf<Int?>(null) }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val compact = maxWidth < 600.dp
        if (compact) {
            // Compacto: lista OU detalhe
            val selected = inbox.firstOrNull { it.id == selectedId }
            if (selected == null) {
                InboxList(selectedId = null, onClick = { selectedId = it }, modifier = Modifier.fillMaxSize())
            } else {
                MessageDetail(message = selected, onBack = { selectedId = null }, modifier = Modifier.fillMaxSize())
            }
        } else {
            // Expandido: lista E detalhe
            Row(Modifier.fillMaxSize()) {
                InboxList(selectedId = selectedId, onClick = { selectedId = it }, modifier = Modifier.weight(1f))
                VerticalDivider()
                MessageDetail(
                    message = inbox.firstOrNull { it.id == selectedId },
                    onBack = null,
                    modifier = Modifier.weight(1.5f)
                )
            }
        }
    }
}

@Composable
private fun InboxList(selectedId: Int?, onClick: (Int) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier) {
        inbox.forEach { message ->
            val selected = message.id == selectedId
            ListItem(
                headlineContent = { Text(message.from) },
                supportingContent = { Text(message.preview, maxLines = 1) },
                colors = ListItemDefaults.colors(
                    containerColor = if (selected) MaterialTheme.colorScheme.secondaryContainer
                    else MaterialTheme.colorScheme.surface
                ),
                modifier = Modifier.clickable { onClick(message.id) }
            )
        }
    }
}

@Composable
private fun MessageDetail(message: Message?, onBack: (() -> Unit)?, modifier: Modifier = Modifier) {
    Column(
        modifier
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (onBack != null) {
            TextButton(onClick = onBack) { Text("← Voltar") }
        }
        if (message == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Selecione uma mensagem", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            Text(message.preview, style = MaterialTheme.typography.titleMedium)
            Text("De: ${message.from}", style = MaterialTheme.typography.labelMedium)
            Text(message.body, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

private fun widthClassName(width: Dp): String = when {
    width < 600.dp -> "Compact"
    width < 840.dp -> "Medium"
    else -> "Expanded"
}

@Preview(showBackground = true, heightDp = 1100)
@Composable
private fun AdaptiveLayoutExamplePreview() {
    PlaygroundTheme { Surface { AdaptiveLayoutExample() } }
}
