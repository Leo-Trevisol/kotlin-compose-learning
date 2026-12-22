@file:OptIn(ExperimentalLayoutApi::class)

package br.com.leotrevisol.composeplayground.examples.basic

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.com.leotrevisol.composeplayground.ui.components.CodeHint
import br.com.leotrevisol.composeplayground.ui.components.ColorBox
import br.com.leotrevisol.composeplayground.ui.components.DemoSection
import br.com.leotrevisol.composeplayground.ui.components.ExampleColumn
import br.com.leotrevisol.composeplayground.ui.theme.PlaygroundTheme

/*
 * B03 — Layouts: Column, Row e Box
 *
 *  • Column → empilha na VERTICAL   (equivale ao LinearLayout vertical)
 *  • Row    → enfileira na HORIZONTAL (LinearLayout horizontal)
 *  • Box    → SOBREPÕE os filhos      (FrameLayout)
 *
 *  Arrangement = distribuição no eixo PRINCIPAL (Column: vertical, Row: horizontal)
 *  Alignment   = alinhamento no eixo CRUZADO   (Column: horizontal, Row: vertical)
 *
 *  weight(f)   = divide o espaço que sobrou proporcionalmente (só em Row/Column)
 */

private val horizontalArrangements: List<Pair<String, Arrangement.Horizontal>> = listOf(
    "Start" to Arrangement.Start,
    "Center" to Arrangement.Center,
    "End" to Arrangement.End,
    "SpaceBetween" to Arrangement.SpaceBetween,
    "SpaceAround" to Arrangement.SpaceAround,
    "SpaceEvenly" to Arrangement.SpaceEvenly,
    "spacedBy(8.dp)" to Arrangement.spacedBy(8.dp)
)

private val verticalAlignments: List<Pair<String, Alignment.Vertical>> = listOf(
    "Top" to Alignment.Top,
    "CenterVertically" to Alignment.CenterVertically,
    "Bottom" to Alignment.Bottom
)

@Composable
fun LayoutsExample() {
    ExampleColumn {
        DemoSection(
            title = "1. Column, Row e Box",
            description = "Os três blocos básicos de qualquer tela."
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Column", style = MaterialTheme.typography.labelLarge)
                    ColorBox("1", size = 32.dp)
                    ColorBox("2", size = 32.dp)
                    ColorBox("3", size = 32.dp)
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Row", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        ColorBox("1", size = 32.dp)
                        ColorBox("2", size = 32.dp)
                        ColorBox("3", size = 32.dp)
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Box", style = MaterialTheme.typography.labelLarge)
                    Box {
                        ColorBox("1", size = 72.dp, color = MaterialTheme.colorScheme.tertiaryContainer)
                        ColorBox("2", size = 48.dp)
                        ColorBox("3", size = 24.dp, color = MaterialTheme.colorScheme.secondaryContainer)
                    }
                }
            }
        }

        // ------------------------------------------------------------------
        var arrangementIndex by remember { mutableIntStateOf(0) }
        var alignmentIndex by remember { mutableIntStateOf(1) }
        val (arrangementName, arrangement) = horizontalArrangements[arrangementIndex]
        val (alignmentName, alignment) = verticalAlignments[alignmentIndex]

        DemoSection(
            title = "2. Arrangement e Alignment (interativo)",
            description = "Toque nos chips e veja a Row se reorganizar."
        ) {
            Text("horizontalArrangement:", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                horizontalArrangements.forEachIndexed { index, (name, _) ->
                    FilterChip(
                        selected = index == arrangementIndex,
                        onClick = { arrangementIndex = index },
                        label = { Text(name) }
                    )
                }
            }
            Text("verticalAlignment:", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                verticalAlignments.forEachIndexed { index, (name, _) ->
                    FilterChip(
                        selected = index == alignmentIndex,
                        onClick = { alignmentIndex = index },
                        label = { Text(name) }
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(96.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp)),
                horizontalArrangement = arrangement,
                verticalAlignment = alignment
            ) {
                ColorBox("A", size = 40.dp)
                ColorBox("B", size = 56.dp)
                ColorBox("C", size = 40.dp)
            }
            CodeHint(
                """
                Row(
                    horizontalArrangement = Arrangement.$arrangementName,
                    verticalAlignment = Alignment.$alignmentName
                ) { ... }
                """
            )
        }

        // ------------------------------------------------------------------
        DemoSection(
            title = "3. weight: dividindo o espaço",
            description = "Os pesos 1 : 2 : 1 fazem o item do meio ocupar metade da largura."
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ColorBox("1f", Modifier.weight(1f))
                ColorBox("2f", Modifier.weight(2f), color = MaterialTheme.colorScheme.tertiaryContainer)
                ColorBox("1f", Modifier.weight(1f))
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Texto à esquerda")
                // Spacer com weight empurra o próximo item para o final da linha
                Spacer(Modifier.weight(1f))
                Text("à direita →")
            }
            CodeHint(
                """
                Row {
                    Text("Esquerda")
                    Spacer(Modifier.weight(1f)) // ocupa todo o espaço livre
                    Text("Direita")
                }
                """
            )
        }

        // ------------------------------------------------------------------
        DemoSection(
            title = "4. Box: alinhando filhos individualmente",
            description = "Dentro do Box, cada filho pode usar Modifier.align(...)."
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                    .padding(8.dp)
            ) {
                ColorBox("TopStart", Modifier.align(Alignment.TopStart), size = 24.dp)
                ColorBox("TopCenter", Modifier.align(Alignment.TopCenter), size = 24.dp)
                ColorBox("TopEnd", Modifier.align(Alignment.TopEnd), size = 24.dp)
                ColorBox("CenterStart", Modifier.align(Alignment.CenterStart), size = 24.dp)
                ColorBox("Center", Modifier.align(Alignment.Center), size = 24.dp)
                ColorBox("CenterEnd", Modifier.align(Alignment.CenterEnd), size = 24.dp)
                ColorBox("BottomStart", Modifier.align(Alignment.BottomStart), size = 24.dp)
                ColorBox("BottomCenter", Modifier.align(Alignment.BottomCenter), size = 24.dp)
                ColorBox("BottomEnd", Modifier.align(Alignment.BottomEnd), size = 24.dp)
            }
        }

        // ------------------------------------------------------------------
        DemoSection(
            title = "5. FlowRow: quebra de linha automática",
            description = "Quando não cabe mais na linha, o próximo item desce (ótimo para tags)."
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Kotlin", "Compose", "Material 3", "Coroutines", "Flow", "Room", "Hilt", "Retrofit", "Navigation")
                    .forEach { tag -> AssistChip(onClick = {}, label = { Text(tag) }) }
            }
        }
    }
}

@Preview(showBackground = true, heightDp = 1400)
@Composable
private fun LayoutsExamplePreview() {
    PlaygroundTheme { Surface { LayoutsExample() } }
}
