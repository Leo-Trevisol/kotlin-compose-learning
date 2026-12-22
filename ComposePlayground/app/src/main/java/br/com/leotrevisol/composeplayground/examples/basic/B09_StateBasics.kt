package br.com.leotrevisol.composeplayground.examples.basic

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.com.leotrevisol.composeplayground.ui.components.CodeHint
import br.com.leotrevisol.composeplayground.ui.components.DemoSection
import br.com.leotrevisol.composeplayground.ui.components.ExampleColumn
import br.com.leotrevisol.composeplayground.ui.components.InfoPill
import br.com.leotrevisol.composeplayground.ui.components.rememberRecompositionCount
import br.com.leotrevisol.composeplayground.ui.theme.PlaygroundTheme

/*
 * B09 — Estado: remember e mutableStateOf
 *
 * UI = f(estado)
 * A tela é uma FUNÇÃO do estado. Quando um estado observável muda, o Compose
 * executa de novo (RECOMPÕE) só as funções que leram aquele estado.
 *
 *  • mutableStateOf(x)  → cria um valor OBSERVÁVEL (o Compose sabe quando muda)
 *  • remember { ... }   → guarda o objeto entre recomposições (senão seria recriado)
 *  • Os dois juntos     → estado local que sobrevive às recomposições
 *
 * Variações otimizadas para primitivos: mutableIntStateOf, mutableFloatStateOf...
 * Coleções observáveis: mutableStateListOf, mutableStateMapOf.
 */

@Composable
fun StateBasicsExample() {
    ExampleColumn {
        DemoSection(
            title = "1. Por que uma variável comum não funciona",
            description = "O contador da esquerda usa `var count = 0`: o valor muda, mas o Compose não fica sabendo, " +
                "então a tela não é redesenhada. Clique nos dois e compare."
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                BrokenCounter(Modifier.weight(1f))
                WorkingCounter(Modifier.weight(1f))
            }
            CodeHint(
                """
                // ❌ não atualiza a tela (e volta a 0 a cada recomposição)
                var count = 0

                // ✅ observável + lembrado entre recomposições
                var count by remember { mutableIntStateOf(0) }
                """
            )
        }

        DemoSection(
            title = "2. Três formas de declarar estado",
            description = "Todas equivalentes. A versão com `by` (delegação) é a mais usada."
        ) {
            // Forma 1: objeto State — acessa via .value
            val counterState = remember { mutableIntStateOf(0) }
            // Forma 2: delegação com `by` — lê/escreve como variável normal
            var counterBy by remember { mutableIntStateOf(0) }
            // Forma 3: desestruturação (valor, setter)
            val (text, setText) = remember { mutableStateOf("") }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { counterState.intValue++ }) { Text(".value: ${counterState.intValue}") }
                Button(onClick = { counterBy++ }) { Text("by: $counterBy") }
            }
            OutlinedTextField(
                value = text,
                onValueChange = setText,
                label = { Text("Desestruturação (value, setValue)") },
                modifier = Modifier.fillMaxWidth()
            )
            CodeHint(
                """
                val state = remember { mutableIntStateOf(0) }   // state.intValue
                var count by remember { mutableIntStateOf(0) }  // count++
                val (text, setText) = remember { mutableStateOf("") }
                """
            )
        }

        DemoSection(
            title = "3. Recomposição na prática",
            description = "Cada card conta quantas vezes foi recomposto. Só recompõe quem LÊ o estado que mudou."
        ) {
            var a by remember { mutableIntStateOf(0) }
            var b by remember { mutableIntStateOf(0) }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { a++ }) { Text("A++") }
                Button(onClick = { b++ }) { Text("B++") }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ValueCard(label = "Lê A", value = a, modifier = Modifier.weight(1f))
                ValueCard(label = "Lê B", value = b, modifier = Modifier.weight(1f))
            }
            Text(
                "Clicar em A++ recompõe só o card A — o card B é \"pulado\" (skipped) porque o parâmetro dele não mudou.",
                style = MaterialTheme.typography.bodySmall
            )
        }

        DemoSection(
            title = "4. remember(chave): recalcular quando algo mudar",
            description = "O bloco só roda de novo quando a chave muda. Ótimo para cálculos caros."
        ) {
            var word by remember { mutableStateOf("Compose") }
            // Recalcula só quando `word` mudar (não a cada recomposição)
            val stats = remember(word) {
                "${word.length} letras • ${word.count { it.lowercaseChar() in "aeiou" }} vogais • invertida: ${word.reversed()}"
            }
            OutlinedTextField(value = word, onValueChange = { word = it }, modifier = Modifier.fillMaxWidth())
            InfoPill(stats)
            CodeHint("""val stats = remember(word) { calcularAlgoCaro(word) }""")
        }

        DemoSection(
            title = "5. Listas observáveis: mutableStateListOf",
            description = "Adicionar/remover itens já dispara recomposição — não precisa recriar a lista."
        ) {
            val fruits = remember { mutableStateListOf("Maçã", "Banana") }
            var newFruit by remember { mutableStateOf("") }
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = newFruit,
                    onValueChange = { newFruit = it },
                    label = { Text("Nova fruta") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = { fruits.add(newFruit.trim()); newFruit = "" },
                    enabled = newFruit.isNotBlank()
                ) { Text("Adicionar") }
            }
            fruits.forEachIndexed { index, fruit ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("• $fruit", modifier = Modifier.weight(1f))
                    IconButton(onClick = { fruits.removeAt(index) }) {
                        Icon(Icons.Filled.Close, contentDescription = "Remover $fruit")
                    }
                }
            }
            Text(
                "⚠️ Cuidado: `mutableListOf()` comum dentro de mutableStateOf NÃO avisa o Compose " +
                    "quando você faz .add(). Use mutableStateListOf ou troque a lista inteira (lista imutável + copy).",
                style = MaterialTheme.typography.bodySmall
            )
        }

        DemoSection(
            title = "6. remember x rememberSaveable",
            description = "remember perde o valor quando a Activity é recriada (girar a tela, mudar o tema). " +
                "rememberSaveable salva no Bundle e restaura. Veja mais no exemplo I02."
        ) {
            CodeHint(
                """
                var nome by remember { mutableStateOf("") }          // some ao girar
                var nome by rememberSaveable { mutableStateOf("") }  // sobrevive
                """
            )
        }
    }
}

@Suppress("UNUSED_VALUE", "ASSIGNED_BUT_NEVER_ACCESSED_VARIABLE")
@Composable
private fun BrokenCounter(modifier: Modifier = Modifier) {
    // ❌ Variável comum: o Compose não observa mudanças nela.
    var count = 0
    OutlinedCard(modifier) {
        Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("var comum", style = MaterialTheme.typography.labelLarge)
            Text("$count", style = MaterialTheme.typography.headlineSmall)
            OutlinedButton(onClick = { count++ }) { Text("+1") }
        }
    }
}

@Composable
private fun WorkingCounter(modifier: Modifier = Modifier) {
    // ✅ Estado observável lembrado entre recomposições.
    var count by remember { mutableIntStateOf(0) }
    Card(modifier) {
        Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("remember + state", style = MaterialTheme.typography.labelLarge)
            Text("$count", style = MaterialTheme.typography.headlineSmall)
            Button(onClick = { count++ }) { Text("+1") }
        }
    }
}

@Composable
private fun ValueCard(label: String, value: Int, modifier: Modifier = Modifier) {
    val recompositions = rememberRecompositionCount()
    OutlinedCard(modifier) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("$label = $value", style = MaterialTheme.typography.titleMedium)
            InfoPill("recomposições: $recompositions")
        }
    }
}

@Preview(showBackground = true, heightDp = 1500)
@Composable
private fun StateBasicsExamplePreview() {
    PlaygroundTheme { Surface { StateBasicsExample() } }
}
