package br.com.leotrevisol.composeplayground.examples.basic

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.com.leotrevisol.composeplayground.ui.components.CodeHint
import br.com.leotrevisol.composeplayground.ui.components.DemoSection
import br.com.leotrevisol.composeplayground.ui.components.ExampleColumn
import br.com.leotrevisol.composeplayground.ui.theme.PlaygroundTheme
import kotlin.math.roundToInt

/*
 * B04 — Modifier
 *
 * Modifier é uma CADEIA de instruções aplicadas de fora para dentro, na ordem escrita:
 *
 *     Modifier
 *         .padding(16.dp)     // 1º: espaço externo
 *         .background(cor)    // 2º: pinta o que sobrou
 *         .padding(8.dp)      // 3º: espaço interno
 *
 * Regras de ouro:
 *  • A ORDEM IMPORTA (veja a seção 2).
 *  • Todo composable reutilizável deve aceitar `modifier: Modifier = Modifier`
 *    e aplicá-lo no elemento raiz — assim quem usa decide tamanho/posição.
 */

@Composable
fun ModifiersExample() {
    ExampleColumn {
        DemoSection(
            title = "1. Encadeando modifiers",
            description = "Tamanho, fundo, borda, forma e clique em uma única cadeia."
        ) {
            var clicks by remember { mutableIntStateOf(0) }
            Box(
                modifier = Modifier
                    .size(width = 200.dp, height = 64.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(16.dp))
                    .clickable { clicks++ }
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Clicado $clicks vezes", color = MaterialTheme.colorScheme.onPrimaryContainer)
            }
            CodeHint(
                """
                Modifier
                    .size(200.dp, 64.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(16.dp))
                    .clickable { clicks++ }
                    .padding(12.dp)
                """
            )
        }

        DemoSection(
            title = "2. A ordem importa!",
            description = "Mesmos modifiers, ordem diferente, resultado diferente."
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        Modifier
                            .padding(16.dp)                                    // espaço FORA do fundo
                            .background(MaterialTheme.colorScheme.tertiaryContainer)
                            .size(64.dp)
                    )
                    Text("padding → background", style = MaterialTheme.typography.labelSmall)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        Modifier
                            .background(MaterialTheme.colorScheme.tertiaryContainer) // pinta tudo
                            .padding(16.dp)                                         // espaço DENTRO
                            .size(64.dp)
                    )
                    Text("background → padding", style = MaterialTheme.typography.labelSmall)
                }
            }
            Text(
                "Também vale para clip + clickable: se o clickable vier ANTES do clip, " +
                    "o efeito de toque (ripple) vaza para fora da forma arredondada.",
                style = MaterialTheme.typography.bodySmall
            )
        }

        DemoSection(
            title = "3. Ajuste ao vivo (interativo)",
            description = "Arraste os sliders: o Compose recompõe e redesenha na hora."
        ) {
            var paddingDp by remember { mutableFloatStateOf(8f) }
            var cornerDp by remember { mutableFloatStateOf(12f) }
            var opacity by remember { mutableFloatStateOf(1f) }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .padding(paddingDp.dp)
                        .fillMaxSize()
                        .alpha(opacity)
                        .clip(RoundedCornerShape(cornerDp.dp))
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "padding=${paddingDp.roundToInt()} corner=${cornerDp.roundToInt()}",
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
            LabeledSlider("padding", paddingDp, 0f..40f) { paddingDp = it }
            LabeledSlider("corner", cornerDp, 0f..60f) { cornerDp = it }
            LabeledSlider("alpha", opacity, 0f..1f) { opacity = it }
        }

        DemoSection(
            title = "4. Tamanhos",
            description = "size, fillMaxWidth(fração), wrapContentWidth e height."
        ) {
            SizeBar("fillMaxWidth()", Modifier.fillMaxWidth())
            SizeBar("fillMaxWidth(0.7f)", Modifier.fillMaxWidth(0.7f))
            SizeBar("fillMaxWidth(0.4f)", Modifier.fillMaxWidth(0.4f))
            SizeBar("width(120.dp)", Modifier.width(120.dp))
            SizeBar("wrapContentWidth()", Modifier.wrapContentWidth())
        }

        DemoSection(
            title = "5. Formas e transformações",
            description = "clip, shadow, rotate e scale — todos são só modifiers."
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ShapeSample("Circle", Modifier.clip(CircleShape))
                ShapeSample("Cut", Modifier.clip(CutCornerShape(12.dp)))
                ShapeSample("Shadow", Modifier.shadow(8.dp, RoundedCornerShape(8.dp)))
                ShapeSample("Rotate", Modifier.rotate(20f))
                ShapeSample("Scale", Modifier.scale(0.7f))
            }
        }

        DemoSection(
            title = "6. Recebendo modifier como parâmetro",
            description = "O componente Tag aceita um modifier e quem chama define a margem e a largura."
        ) {
            Tag("Sem modifier")
            Tag("Com padding e largura total", Modifier.fillMaxWidth().padding(top = 4.dp))
            CodeHint(
                """
                @Composable
                fun Tag(text: String, modifier: Modifier = Modifier) {
                    Text(
                        text,
                        modifier = modifier   // ← aplicado no elemento raiz
                            .background(cor, CircleShape)
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
                """
            )
        }
    }
}

@Composable
private fun LabeledSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, modifier = Modifier.width(64.dp), style = MaterialTheme.typography.labelMedium)
        Slider(value = value, onValueChange = onValueChange, valueRange = range, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun SizeBar(label: String, modifier: Modifier) {
    Text(
        text = label,
        modifier = modifier
            .background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(4.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSecondaryContainer
    )
}

@Composable
private fun ShapeSample(label: String, shapeModifier: Modifier) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .size(48.dp)
                .then(shapeModifier) // .then() concatena um modifier recebido
                .background(MaterialTheme.colorScheme.primary)
        )
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun Tag(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier
            .background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
            .padding(horizontal = 12.dp, vertical = 4.dp),
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.onPrimaryContainer
    )
}

@Preview(showBackground = true, heightDp = 1500)
@Composable
private fun ModifiersExamplePreview() {
    PlaygroundTheme { Surface { ModifiersExample() } }
}
