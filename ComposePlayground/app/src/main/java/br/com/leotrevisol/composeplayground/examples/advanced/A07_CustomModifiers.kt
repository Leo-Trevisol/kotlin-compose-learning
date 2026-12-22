package br.com.leotrevisol.composeplayground.examples.advanced

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import br.com.leotrevisol.composeplayground.ui.components.CodeHint
import br.com.leotrevisol.composeplayground.ui.components.DemoSection
import br.com.leotrevisol.composeplayground.ui.components.ExampleColumn
import br.com.leotrevisol.composeplayground.ui.theme.PlaygroundTheme

/*
 * A07 — Modifiers customizados
 *
 * Do mais simples ao mais poderoso:
 *
 *  1. Extensão que ENCADEIA modifiers existentes
 *       fun Modifier.cardStyle() = this.shadow(...).clip(...).background(...)
 *     → resolve 90% dos casos. Não precisa ser @Composable.
 *
 *  2. Modifier CONDICIONAL
 *       fun Modifier.thenIf(cond: Boolean, block: Modifier.() -> Modifier)
 *
 *  3. drawWithCache { onDrawBehind { } }
 *     → desenho customizado que cria objetos caros (Brush, Path) só quando o tamanho muda.
 *
 *  4. Modifier.Node (API de baixo nível, a mais performática)
 *       Element (dados, imutável)  →  cria/atualiza  →  Node (comportamento, persistente)
 *     → é como os modifiers do próprio Compose são implementados.
 *
 * ⚠️ Evite `Modifier.composed { }`: é a API antiga e tem custo de performance.
 */

@Composable
fun CustomModifiersExample() {
    ExampleColumn {
        DemoSection(
            title = "1. Extensão que encadeia modifiers",
            description = "cardStyle() junta sombra + recorte + fundo + padding em uma chamada reutilizável."
        ) {
            val surface = MaterialTheme.colorScheme.surfaceContainerHigh
            Text("Eu uso Modifier.cardStyle()", Modifier.fillMaxWidth().cardStyle(surface))
            CodeHint(
                """
                fun Modifier.cardStyle(color: Color): Modifier = this
                    .shadow(4.dp, RoundedCornerShape(16.dp))
                    .clip(RoundedCornerShape(16.dp))
                    .background(color)
                    .padding(16.dp)
                """
            )
        }

        DemoSection(
            title = "2. Modifier condicional",
            description = "thenIf aplica o bloco só quando a condição é verdadeira, sem quebrar a cadeia."
        ) {
            var selected by remember { mutableStateOf(false) }
            val highlight = MaterialTheme.colorScheme.primaryContainer
            Text(
                if (selected) "Selecionado (toque para desmarcar)" else "Toque para selecionar",
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .thenIf(selected) { background(highlight) }
                    .clickable { selected = !selected }
                    .padding(16.dp)
            )
            CodeHint(
                """
                inline fun Modifier.thenIf(condition: Boolean, block: Modifier.() -> Modifier) =
                    if (condition) this.then(block(Modifier)) else this
                """
            )
        }

        DemoSection(
            title = "3. drawWithCache: borda em degradê",
            description = "O Brush é criado uma vez e reaproveitado em todo redesenho."
        ) {
            val colors = listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.tertiary, Color(0xFFFFB74D))
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .gradientBorder(colors = colors, width = 4.dp, cornerRadius = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Borda com Brush.linearGradient")
            }
        }

        DemoSection(
            title = "4. Modifier.Node: borda tracejada",
            description = "Implementado do mesmo jeito que os modifiers oficiais. Troque a cor: o node é " +
                "ATUALIZADO (não recriado) e só invalida o desenho."
        ) {
            val options = listOf(
                MaterialTheme.colorScheme.primary,
                MaterialTheme.colorScheme.error,
                MaterialTheme.colorScheme.tertiary
            )
            var colorIndex by remember { mutableIntStateOf(0) }
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .dashedBorder(color = options[colorIndex], width = 3.dp, cornerRadius = 12.dp)
                    .clickable { colorIndex = (colorIndex + 1) % options.size },
                contentAlignment = Alignment.Center
            ) {
                Text("Toque para trocar a cor")
            }
            CodeHint(
                """
                fun Modifier.dashedBorder(color: Color, width: Dp, cornerRadius: Dp) =
                    this then DashedBorderElement(color, width, cornerRadius)

                private data class DashedBorderElement(...) : ModifierNodeElement<DashedBorderNode>() {
                    override fun create() = DashedBorderNode(color, width, cornerRadius)
                    override fun update(node: DashedBorderNode) { node.update(color, width, cornerRadius) }
                }

                private class DashedBorderNode(...) : Modifier.Node(), DrawModifierNode {
                    override fun ContentDrawScope.draw() {
                        drawContent()
                        drawRoundRect(color, style = Stroke(width.toPx(), pathEffect = dash))
                    }
                }
                """
            )
        }
    }
}

// ------------------------------------------------------------ 1. Encadeando

private fun Modifier.cardStyle(color: Color): Modifier = this
    .shadow(4.dp, RoundedCornerShape(16.dp))
    .clip(RoundedCornerShape(16.dp))
    .background(color)
    .padding(16.dp)

// ------------------------------------------------------------ 2. Condicional

private inline fun Modifier.thenIf(condition: Boolean, block: Modifier.() -> Modifier): Modifier =
    if (condition) this.then(block(Modifier)) else this

// ------------------------------------------------------------ 3. drawWithCache

private fun Modifier.gradientBorder(colors: List<Color>, width: Dp, cornerRadius: Dp): Modifier =
    this.drawWithCache {
        // Roda só quando o tamanho (ou os parâmetros) mudam
        val brush = Brush.linearGradient(colors)
        val strokeWidth = width.toPx()
        val radius = CornerRadius(cornerRadius.toPx())
        onDrawBehind {
            drawRoundRect(
                brush = brush,
                topLeft = Offset(strokeWidth / 2, strokeWidth / 2),
                size = Size(size.width - strokeWidth, size.height - strokeWidth),
                cornerRadius = radius,
                style = Stroke(width = strokeWidth)
            )
        }
    }

// ------------------------------------------------------------ 4. Modifier.Node

/** API pública: só cria o Element. */
private fun Modifier.dashedBorder(color: Color, width: Dp, cornerRadius: Dp): Modifier =
    this then DashedBorderElement(color, width, cornerRadius)

/**
 * Element: imutável, descreve OS DADOS. Precisa de equals/hashCode (data class resolve):
 * se for igual ao anterior, o Compose nem chama update().
 */
private data class DashedBorderElement(
    val color: Color,
    val width: Dp,
    val cornerRadius: Dp
) : ModifierNodeElement<DashedBorderNode>() {

    override fun create(): DashedBorderNode = DashedBorderNode(color, width, cornerRadius)

    override fun update(node: DashedBorderNode) {
        node.update(color, width, cornerRadius)
    }

    // Opcional: informações para o Layout Inspector
    override fun InspectorInfo.inspectableProperties() {
        name = "dashedBorder"
        properties["color"] = color
        properties["width"] = width
    }
}

/** Node: persiste entre recomposições e implementa o COMPORTAMENTO (aqui, desenho). */
private class DashedBorderNode(
    private var color: Color,
    private var width: Dp,
    private var cornerRadius: Dp
) : Modifier.Node(), DrawModifierNode {

    fun update(newColor: Color, newWidth: Dp, newCornerRadius: Dp) {
        color = newColor
        width = newWidth
        cornerRadius = newCornerRadius
        invalidateDraw() // pede só um novo desenho (não recompõe nem remede)
    }

    override fun ContentDrawScope.draw() {
        drawContent() // desenha o conteúdo normal primeiro
        val strokeWidth = width.toPx()
        drawRoundRect(
            color = color,
            topLeft = Offset(strokeWidth / 2, strokeWidth / 2),
            size = Size(size.width - strokeWidth, size.height - strokeWidth),
            cornerRadius = CornerRadius(cornerRadius.toPx()),
            style = Stroke(
                width = strokeWidth,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 12f))
            )
        )
    }
}

@Preview(showBackground = true, heightDp = 1200)
@Composable
private fun CustomModifiersExamplePreview() {
    PlaygroundTheme { Surface { CustomModifiersExample() } }
}
