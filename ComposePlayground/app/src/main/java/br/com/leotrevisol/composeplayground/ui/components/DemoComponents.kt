package br.com.leotrevisol.composeplayground.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import br.com.leotrevisol.composeplayground.ui.theme.PlaygroundTheme

// ===========================================================================
// Componentes de apoio usados por TODOS os exemplos do playground.
// Eles não são o foco do estudo — só deixam as telas padronizadas.
// ===========================================================================

/**
 * Coluna rolável padrão das telas de exemplo.
 *
 * ⚠️ Atenção: por usar `verticalScroll`, NÃO coloque uma `LazyColumn` dentro dela
 * sem altura fixa (ex.: `Modifier.height(300.dp)`), senão o app quebra com
 * "Vertically scrollable component was measured with an infinity maximum height".
 */
@Composable
fun ExampleColumn(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        content = content
    )
}

/**
 * Cartão com título + descrição que agrupa uma demonstração.
 */
@Composable
fun DemoSection(
    title: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    OutlinedCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            if (description != null) {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            content()
        }
    }
}

/**
 * Mostra um trecho de código em fonte monoespaçada (rola na horizontal).
 */
@Composable
fun CodeHint(code: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = code.trimIndent(),
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(12.dp),
            fontFamily = FontFamily.Monospace,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

/**
 * Caixa colorida com um rótulo — útil para visualizar layouts.
 */
@Composable
fun ColorBox(
    label: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primaryContainer,
    size: Dp = 56.dp
) {
    Box(
        modifier = modifier
            .defaultMinSize(minWidth = size, minHeight = size)
            .background(color, RoundedCornerShape(8.dp))
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

/**
 * Pequena "etiqueta" de informação (ex.: "Recomposições: 3").
 */
@Composable
fun InfoPill(text: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.tertiaryContainer,
        shape = RoundedCornerShape(50)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onTertiaryContainer
        )
    }
}

/** Contador mutável que NÃO é estado do Compose (não dispara recomposição). */
class RecompositionRef(var count: Int = 0)

/**
 * Conta quantas vezes o Composable que chamou esta função foi (re)composto.
 *
 * Funciona porque funções @Composable que RETORNAM valor nunca são "puladas":
 * ela roda junto com quem a chamou. Use só para estudo/depuração —
 * o jeito profissional é o Layout Inspector do Android Studio.
 */
@Composable
fun rememberRecompositionCount(): Int {
    val ref = remember { RecompositionRef() }
    ref.count++
    return ref.count
}

@Preview(showBackground = true)
@Composable
private fun DemoComponentsPreview() {
    PlaygroundTheme {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            DemoSection(title = "Título da seção", description = "Uma descrição curta.") {
                CodeHint("Text(\"Olá\")")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ColorBox("A")
                    ColorBox("B")
                    InfoPill("Recomposições: 1")
                }
            }
        }
    }
}
