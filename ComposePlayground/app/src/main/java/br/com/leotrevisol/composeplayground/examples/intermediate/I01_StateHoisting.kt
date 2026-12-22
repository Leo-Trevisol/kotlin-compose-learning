package br.com.leotrevisol.composeplayground.examples.intermediate

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.leotrevisol.composeplayground.ui.components.CodeHint
import br.com.leotrevisol.composeplayground.ui.components.DemoSection
import br.com.leotrevisol.composeplayground.ui.components.ExampleColumn
import br.com.leotrevisol.composeplayground.ui.theme.PlaygroundTheme
import kotlin.math.roundToInt

/*
 * I01 — State hoisting ("içar" o estado)
 *
 * Stateful  → o componente cria e guarda o próprio estado (remember dentro dele).
 *             Fácil de usar, difícil de controlar/testar/reutilizar.
 * Stateless → recebe o estado por parâmetro e AVISA mudanças por callback.
 *             Quem chama decide onde o estado mora.
 *
 * Padrão:  fun Componente(value: T, onValueChange: (T) -> Unit)
 *          (exatamente como TextField, Checkbox, Slider...)
 *
 * Regra prática: suba o estado até o ANCESTRAL COMUM MAIS BAIXO de todos que
 * precisam lê-lo ou alterá-lo. "O estado desce, os eventos sobem."
 */

@Composable
fun StateHoistingExample() {
    ExampleColumn {
        DemoSection(
            title = "1. Stateful x Stateless",
            description = "Visualmente iguais. A diferença é ONDE o estado mora."
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                // Stateful: o estado está dentro do componente
                StatefulCounter(Modifier.weight(1f))

                // Stateless: o estado está aqui, no chamador
                var count by remember { mutableIntStateOf(0) }
                Counter(
                    title = "Stateless",
                    count = count,
                    onIncrement = { count++ },
                    onReset = { count = 0 },
                    modifier = Modifier.weight(1f)
                )
            }
            CodeHint(
                """
                // Stateless: recebe o valor e devolve eventos
                @Composable
                fun Counter(count: Int, onIncrement: () -> Unit, onReset: () -> Unit)

                // Stateful: só um "invólucro" que guarda o estado
                @Composable
                fun StatefulCounter() {
                    var count by remember { mutableIntStateOf(0) }
                    Counter(count, onIncrement = { count++ }, onReset = { count = 0 })
                }
                """
            )
        }

        DemoSection(
            title = "2. Compartilhando estado entre irmãos",
            description = "O slider e o texto de preview precisam do MESMO valor. " +
                "Por isso o estado sobe para o pai deles."
        ) {
            // Estado no ancestral comum
            var fontSize by remember { mutableFloatStateOf(18f) }
            FontSizeSlider(value = fontSize, onValueChange = { fontSize = it })
            FontPreview(fontSize = fontSize)
        }

        DemoSection(
            title = "3. Seu próprio componente \"controlado\"",
            description = "QuantityStepper segue o padrão value/onValueChange e funciona em qualquer tela."
        ) {
            var coffee by remember { mutableIntStateOf(1) }
            var bread by remember { mutableIntStateOf(2) }
            QuantityStepper("Café", coffee, onValueChange = { coffee = it })
            QuantityStepper("Pão de queijo", bread, onValueChange = { bread = it }, max = 12)
            HorizontalDivider()
            Text(
                "Total: R$ ${"%.2f".format(coffee * 6.5 + bread * 1.8)}",
                style = MaterialTheme.typography.titleMedium
            )
        }

        DemoSection(
            title = "4. Vantagens do stateless",
            description = null
        ) {
            Text("✔ Reutilizável: o mesmo componente serve a telas com regras diferentes.")
            Text("✔ Testável: basta passar valores e verificar os callbacks.")
            Text("✔ Pré-visualizável: @Preview com qualquer estado, sem rodar lógica.")
            Text("✔ Fonte única da verdade: não há duas cópias do mesmo dado.")
        }
    }
}

// ---------------------------------------------------------------- Componentes

@Composable
private fun Counter(
    title: String,
    count: Int,
    onIncrement: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(title, style = MaterialTheme.typography.labelLarge)
            Text("$count", style = MaterialTheme.typography.headlineSmall)
            Row {
                IconButton(onClick = onIncrement) { Icon(Icons.Filled.Add, contentDescription = "Somar") }
                TextButton(onClick = onReset) { Text("Zerar") }
            }
        }
    }
}

@Composable
private fun StatefulCounter(modifier: Modifier = Modifier) {
    var count by remember { mutableIntStateOf(0) }
    Counter(
        title = "Stateful",
        count = count,
        onIncrement = { count++ },
        onReset = { count = 0 },
        modifier = modifier
    )
}

@Composable
private fun FontSizeSlider(value: Float, onValueChange: (Float) -> Unit) {
    Column {
        Text("Tamanho da fonte: ${value.roundToInt()}sp", style = MaterialTheme.typography.labelLarge)
        Slider(value = value, onValueChange = onValueChange, valueRange = 12f..40f)
    }
}

@Composable
private fun FontPreview(fontSize: Float) {
    Text(
        text = "Aa Bb Cc",
        fontSize = fontSize.sp,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun QuantityStepper(
    label: String,
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    min: Int = 0,
    max: Int = 10
) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, modifier = Modifier.weight(1f))
        FilledTonalIconButton(
            onClick = { onValueChange(value - 1) },
            enabled = value > min
        ) { Icon(Icons.Filled.KeyboardArrowDown, contentDescription = "Diminuir $label") }
        Text(
            text = "$value",
            modifier = Modifier.width(40.dp),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.titleMedium
        )
        FilledTonalIconButton(
            onClick = { onValueChange(value + 1) },
            enabled = value < max
        ) { Icon(Icons.Filled.Add, contentDescription = "Aumentar $label") }
    }
}

// Stateless = fácil de pré-visualizar em qualquer estado
@Preview(showBackground = true)
@Composable
private fun QuantityStepperPreview() {
    PlaygroundTheme {
        Surface {
            Column(Modifier.padding(16.dp)) {
                QuantityStepper("Mínimo", value = 0, onValueChange = {})
                QuantityStepper("Meio", value = 5, onValueChange = {})
                QuantityStepper("Máximo", value = 10, onValueChange = {})
            }
        }
    }
}
