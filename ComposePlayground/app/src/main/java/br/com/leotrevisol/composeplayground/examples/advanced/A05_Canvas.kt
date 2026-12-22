package br.com.leotrevisol.composeplayground.examples.advanced

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.com.leotrevisol.composeplayground.ui.components.CodeHint
import br.com.leotrevisol.composeplayground.ui.components.DemoSection
import br.com.leotrevisol.composeplayground.ui.components.ExampleColumn
import br.com.leotrevisol.composeplayground.ui.theme.PlaygroundTheme
import kotlin.math.roundToInt

/*
 * A05 — Canvas e desenho
 *
 * Canvas(modifier) { ... } te dá um DrawScope com:
 *   size, center, drawCircle, drawRect, drawRoundRect, drawLine, drawArc, drawPath, drawImage...
 * Coordenadas em PIXELS, origem (0,0) no canto superior esquerdo. Converta dp com 16.dp.toPx().
 *
 * Variações:
 *   Modifier.drawBehind { }      → desenha ATRÁS do conteúdo de qualquer composable
 *   Modifier.drawWithContent { } → decide quando desenhar o conteúdo (drawContent())
 *   Modifier.drawWithCache { }   → cria objetos caros (Path, Brush) uma vez só (A07)
 *
 * O bloco de desenho roda na FASE DE DESENHO: ler estado ali só redesenha, não recompõe.
 */

private data class Line(val start: Offset, val end: Offset)

@Composable
fun CanvasExample() {
    ExampleColumn {
        DemoSection(
            title = "1. Formas básicas",
            description = "Um rosto feito com drawCircle, drawArc, drawLine e drawPath."
        ) {
            val faceColor = MaterialTheme.colorScheme.primaryContainer
            val strokeColor = MaterialTheme.colorScheme.onPrimaryContainer
            Canvas(
                modifier = Modifier
                    .size(160.dp)
                    .align(Alignment.CenterHorizontally)
            ) {
                // Rosto
                drawCircle(color = faceColor, radius = size.minDimension / 2)
                // Olhos
                drawCircle(strokeColor, radius = 10.dp.toPx(), center = Offset(size.width * 0.35f, size.height * 0.38f))
                drawCircle(strokeColor, radius = 10.dp.toPx(), center = Offset(size.width * 0.65f, size.height * 0.38f))
                // Sorriso (arco de 0° a 180°)
                drawArc(
                    color = strokeColor,
                    startAngle = 20f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(size.width * 0.25f, size.height * 0.35f),
                    size = Size(size.width * 0.5f, size.height * 0.4f),
                    style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                )
                // Nariz: um triângulo com Path (moveTo → lineTo → close)
                val nose = Path().apply {
                    moveTo(size.width * 0.5f, size.height * 0.45f)
                    lineTo(size.width * 0.45f, size.height * 0.56f)
                    lineTo(size.width * 0.55f, size.height * 0.56f)
                    close()
                }
                drawPath(nose, strokeColor)
                // Sobrancelhas
                drawLine(strokeColor, Offset(size.width * 0.27f, size.height * 0.25f), Offset(size.width * 0.43f, size.height * 0.22f), strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)
                drawLine(strokeColor, Offset(size.width * 0.57f, size.height * 0.22f), Offset(size.width * 0.73f, size.height * 0.25f), strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)
            }
            CodeHint(
                """
                Canvas(Modifier.size(160.dp)) {
                    drawCircle(cor, radius = size.minDimension / 2)
                    drawArc(cor, startAngle = 20f, sweepAngle = 140f, useCenter = false,
                            style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round))
                }
                """
            )
        }

        DemoSection(
            title = "2. Anel de progresso animado",
            description = "drawArc com Stroke + animateFloatAsState."
        ) {
            var target by remember { mutableFloatStateOf(0.65f) }
            val progress by animateFloatAsState(target, label = "ring")
            ProgressRing(
                progress = progress,
                modifier = Modifier
                    .size(140.dp)
                    .align(Alignment.CenterHorizontally)
            )
            Slider(value = target, onValueChange = { target = it })
        }

        DemoSection(
            title = "3. Gráfico de barras",
            description = "Desenhado à mão com drawRoundRect — sem biblioteca."
        ) {
            val data = listOf("Seg" to 4f, "Ter" to 7f, "Qua" to 3f, "Qui" to 9f, "Sex" to 6f, "Sáb" to 2f, "Dom" to 5f)
            BarChart(data = data, modifier = Modifier.fillMaxWidth().height(160.dp))
            Row(Modifier.fillMaxWidth()) {
                data.forEach { (label, _) ->
                    Text(label, modifier = Modifier.weight(1f), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelSmall)
                }
            }
        }

        DemoSection(
            title = "4. drawBehind: fundo customizado",
            description = "Listras desenhadas atrás de um Text comum."
        ) {
            val stripe = MaterialTheme.colorScheme.secondaryContainer
            Text(
                "Texto com fundo listrado",
                modifier = Modifier
                    .fillMaxWidth()
                    .clipToBounds()
                    .drawBehind {
                        val step = 16.dp.toPx()
                        var x = -size.height
                        while (x < size.width) {
                            drawLine(stripe, Offset(x, size.height), Offset(x + size.height, 0f), strokeWidth = 6.dp.toPx())
                            x += step
                        }
                    }
                    .padding(24.dp),
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center
            )
        }

        DemoSection(
            title = "5. Desenhe com o dedo",
            description = "pointerInput + detectDragGestures guardam segmentos; o Canvas desenha todos."
        ) {
            DrawingPad()
        }
    }
}

@Composable
private fun ProgressRing(progress: Float, modifier: Modifier = Modifier) {
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val progressColor = MaterialTheme.colorScheme.primary
    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
            val inset = stroke.width / 2
            val arcSize = Size(size.width - stroke.width, size.height - stroke.width)
            drawArc(trackColor, 0f, 360f, useCenter = false, topLeft = Offset(inset, inset), size = arcSize, style = stroke)
            drawArc(progressColor, -90f, 360f * progress, useCenter = false, topLeft = Offset(inset, inset), size = arcSize, style = stroke)
        }
        Text("${(progress * 100).roundToInt()}%", style = MaterialTheme.typography.headlineSmall)
    }
}

@Composable
private fun BarChart(data: List<Pair<String, Float>>, modifier: Modifier = Modifier) {
    val barColor = MaterialTheme.colorScheme.primary
    val highlightColor = MaterialTheme.colorScheme.tertiary
    val maxValue = data.maxOf { it.second }
    Canvas(modifier) {
        val slot = size.width / data.size
        val barWidth = slot * 0.6f
        data.forEachIndexed { index, (_, value) ->
            val barHeight = size.height * (value / maxValue)
            drawRoundRect(
                color = if (value == maxValue) highlightColor else barColor,
                topLeft = Offset(x = slot * index + (slot - barWidth) / 2, y = size.height - barHeight),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(8.dp.toPx())
            )
        }
    }
}

@Composable
private fun DrawingPad() {
    val lines = remember { mutableStateListOf<Line>() }
    val inkColor = MaterialTheme.colorScheme.primary

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
            .background(MaterialTheme.colorScheme.surfaceContainerHighest, RoundedCornerShape(12.dp))
            .clipToBounds()
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume() // impede que a rolagem da tela "roube" o gesto
                    lines.add(Line(start = change.position - dragAmount, end = change.position))
                }
            }
    ) {
        Canvas(Modifier.fillMaxSize()) {
            lines.forEach { line ->
                drawLine(inkColor, line.start, line.end, strokeWidth = 5.dp.toPx(), cap = StrokeCap.Round)
            }
        }
        if (lines.isEmpty()) {
            Text("Arraste o dedo aqui ✍️", Modifier.align(Alignment.Center), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        OutlinedButton(onClick = { lines.clear() }) { Text("Limpar") }
        Text("${lines.size} segmentos", style = MaterialTheme.typography.bodySmall)
    }
}

@Preview(showBackground = true, heightDp = 1500)
@Composable
private fun CanvasExamplePreview() {
    PlaygroundTheme { Surface { CanvasExample() } }
}
