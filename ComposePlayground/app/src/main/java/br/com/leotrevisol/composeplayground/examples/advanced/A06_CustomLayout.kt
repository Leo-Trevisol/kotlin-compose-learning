package br.com.leotrevisol.composeplayground.examples.advanced

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.AlignmentLine
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import br.com.leotrevisol.composeplayground.ui.components.CodeHint
import br.com.leotrevisol.composeplayground.ui.components.DemoSection
import br.com.leotrevisol.composeplayground.ui.components.ExampleColumn
import br.com.leotrevisol.composeplayground.ui.theme.PlaygroundTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/*
 * A06 — Layouts customizados
 *
 * Todo layout do Compose segue 3 passos, UMA passada só:
 *   1. MEDIR os filhos       → measurable.measure(constraints) devolve um Placeable
 *   2. DECIDIR o próprio tamanho → layout(largura, altura) { ... }
 *   3. POSICIONAR os filhos  → placeable.place(x, y) / placeRelative(x, y)
 *
 * Constraints = limites recebidos do pai (minWidth, maxWidth, minHeight, maxHeight).
 * Um filho só pode ser medido UMA vez por passada (é isso que deixa o Compose rápido).
 *
 *   Layout(content) { measurables, constraints -> ... }   → layout com vários filhos
 *   Modifier.layout { measurable, constraints -> ... }    → altera medição/posição de UM elemento
 *   IntrinsicSize.Min/Max                                 → "pergunta" o tamanho antes de medir
 */

@Composable
fun CustomLayoutExample() {
    ExampleColumn {
        DemoSection(
            title = "1. Layout: um \"FlowRow\" feito à mão",
            description = "Mede cada tag e quebra a linha quando não cabe mais. Ajuste o espaçamento."
        ) {
            var spacing by remember { mutableFloatStateOf(8f) }
            TagFlow(spacing = spacing.dp) {
                listOf("Kotlin", "Jetpack Compose", "Coroutines", "Flow", "Room", "Hilt", "Ktor", "Material 3", "Navigation", "Paging")
                    .forEach { tag ->
                        Text(
                            tag,
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(50))
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
            }
            Slider(value = spacing, onValueChange = { spacing = it }, valueRange = 0f..24f)
            CodeHint(
                """
                Layout(content, modifier) { measurables, constraints ->
                    val placeables = measurables.map { it.measure(constraints.copy(minWidth = 0)) }
                    // ...calcula x/y de cada um, quebrando a linha quando x + largura > maxWidth
                    layout(constraints.maxWidth, alturaTotal) {
                        placeables.forEachIndexed { i, p -> p.placeRelative(posicoes[i]) }
                    }
                }
                """
            )
        }

        DemoSection(
            title = "2. Layout circular",
            description = "Os filhos são posicionados em volta de um círculo usando seno e cosseno."
        ) {
            var count by remember { mutableIntStateOf(8) }
            CircularLayout(
                modifier = Modifier
                    .size(240.dp)
                    .align(Alignment.CenterHorizontally)
            ) {
                repeat(count) { index ->
                    Box(
                        Modifier
                            .size(40.dp)
                            .background(MaterialTheme.colorScheme.primary, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("${index + 1}", color = MaterialTheme.colorScheme.onPrimary)
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { if (count > 1) count-- }) { Text("− item") }
                OutlinedButton(onClick = { if (count < 16) count++ }) { Text("+ item") }
            }
        }

        DemoSection(
            title = "3. Modifier.layout: distância até a linha de base",
            description = "Material Design define espaçamentos a partir da BASELINE do texto, não do topo. " +
                "Este modifier posiciona o texto para que a baseline fique a X dp do topo."
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(
                    "padding(top = 24.dp)",
                    Modifier
                        .background(MaterialTheme.colorScheme.tertiaryContainer)
                        .padding(top = 24.dp)
                )
                Text(
                    "firstBaselineToTop(24.dp)",
                    Modifier
                        .background(MaterialTheme.colorScheme.tertiaryContainer)
                        .firstBaselineToTop(24.dp)
                )
            }
            CodeHint(
                """
                fun Modifier.firstBaselineToTop(distance: Dp) = layout { measurable, constraints ->
                    val placeable = measurable.measure(constraints)
                    val baseline = placeable[FirstBaseline]
                    val y = distance.roundToPx() - baseline
                    layout(placeable.width, placeable.height + y) {
                        placeable.placeRelative(0, y)
                    }
                }
                """
            )
        }

        DemoSection(
            title = "4. IntrinsicSize: altura do maior filho",
            description = "Sem IntrinsicSize.Min, o divisor vertical não sabe que altura ter. " +
                "Com ele, a Row pergunta a altura mínima dos filhos antes de medir."
        ) {
            Text("Sem intrínseco:", style = MaterialTheme.typography.labelLarge)
            TwoTexts(Modifier.fillMaxWidth())
            Text("Com Modifier.height(IntrinsicSize.Min):", style = MaterialTheme.typography.labelLarge)
            TwoTexts(Modifier.fillMaxWidth().height(IntrinsicSize.Min))
        }
    }
}

// ------------------------------------------------------------------ Layouts

@Composable
private fun TagFlow(spacing: Dp, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Layout(content = content, modifier = modifier) { measurables, constraints ->
        val spacingPx = spacing.roundToPx()
        // 1. medir (filhos podem ser menores que o mínimo do pai)
        val placeables = measurables.map { it.measure(constraints.copy(minWidth = 0, minHeight = 0)) }

        // 2. calcular posições linha a linha
        var x = 0
        var y = 0
        var rowHeight = 0
        val positions = placeables.map { placeable ->
            if (x > 0 && x + placeable.width > constraints.maxWidth) {
                x = 0
                y += rowHeight + spacingPx
                rowHeight = 0
            }
            val position = x to y
            x += placeable.width + spacingPx
            rowHeight = max(rowHeight, placeable.height)
            position
        }
        val totalHeight = (y + rowHeight).coerceIn(constraints.minHeight, constraints.maxHeight)

        // 3. posicionar
        layout(constraints.maxWidth, totalHeight) {
            placeables.forEachIndexed { index, placeable ->
                val (px, py) = positions[index]
                placeable.placeRelative(px, py)
            }
        }
    }
}

@Composable
private fun CircularLayout(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Layout(content = content, modifier = modifier) { measurables, constraints ->
        val placeables = measurables.map { it.measure(constraints.copy(minWidth = 0, minHeight = 0)) }
        val size = min(constraints.maxWidth, constraints.maxHeight)
        val biggestChild = placeables.maxOfOrNull { max(it.width, it.height) } ?: 0
        val radius = (size - biggestChild) / 2f
        val center = size / 2f

        layout(size, size) {
            placeables.forEachIndexed { index, placeable ->
                // ângulo de cada filho; -PI/2 começa no topo (12 horas)
                val angle = 2 * PI * index / placeables.size - PI / 2
                val x = center + radius * cos(angle) - placeable.width / 2f
                val y = center + radius * sin(angle) - placeable.height / 2f
                placeable.place(x.roundToInt(), y.roundToInt())
            }
        }
    }
}

/** Posiciona o elemento para que a primeira baseline fique a [distance] do topo. */
private fun Modifier.firstBaselineToTop(distance: Dp): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints)
    check(placeable[FirstBaseline] != AlignmentLine.Unspecified) { "O elemento precisa ter uma baseline (ex.: Text)" }
    val baseline = placeable[FirstBaseline]
    val y = distance.roundToPx() - baseline
    val height = placeable.height + y
    layout(placeable.width, height) {
        placeable.placeRelative(0, y)
    }
}

@Composable
private fun TwoTexts(modifier: Modifier) {
    Row(modifier.background(MaterialTheme.colorScheme.surfaceContainerHigh, RoundedCornerShape(8.dp))) {
        Text(
            "Texto curto",
            modifier = Modifier
                .weight(1f)
                .padding(8.dp)
        )
        VerticalDivider(color = MaterialTheme.colorScheme.primary, thickness = 2.dp)
        Text(
            "Um texto bem mais longo que ocupa várias linhas para mostrar o efeito do IntrinsicSize",
            modifier = Modifier
                .weight(1f)
                .padding(8.dp)
        )
    }
}

@Preview(showBackground = true, heightDp = 1400)
@Composable
private fun CustomLayoutExamplePreview() {
    PlaygroundTheme { Surface { CustomLayoutExample() } }
}
