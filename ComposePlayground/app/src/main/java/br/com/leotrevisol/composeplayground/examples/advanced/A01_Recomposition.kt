package br.com.leotrevisol.composeplayground.examples.advanced

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.com.leotrevisol.composeplayground.ui.components.CodeHint
import br.com.leotrevisol.composeplayground.ui.components.DemoSection
import br.com.leotrevisol.composeplayground.ui.components.ExampleColumn
import br.com.leotrevisol.composeplayground.ui.components.InfoPill
import br.com.leotrevisol.composeplayground.ui.components.rememberRecompositionCount
import br.com.leotrevisol.composeplayground.ui.theme.PlaygroundTheme

/*
 * A01 — Recomposição e estabilidade
 *
 * As 3 fases de cada quadro:  COMPOSIÇÃO (o quê)  →  LAYOUT (onde)  →  DESENHO (como)
 * Ler um estado em uma fase só invalida aquela fase em diante. Por isso:
 *   • ler o estado no corpo do Composable → recompõe
 *   • ler dentro de Modifier.offset { }, graphicsLayer { }, drawBehind { } → pula a composição
 *
 * "Pular" (skip): se TODOS os parâmetros de um Composable forem iguais aos da última vez,
 * o Compose não executa a função de novo.
 *
 * Como o Compose compara parâmetros (Kotlin 2.0.20+ com "strong skipping", padrão hoje):
 *   • tipos ESTÁVEIS (primitivos, String, data class só com val estáveis, @Immutable, @Stable)
 *     → comparados com equals()
 *   • tipos INSTÁVEIS (List, classes com var, classes de outros módulos sem anotação)
 *     → comparados por INSTÂNCIA (===). Instância nova = recompõe.
 *   • lambdas são lembradas automaticamente pelo compilador.
 *
 * Ferramentas: Layout Inspector (contagem de recomposições) e os relatórios do
 * compilador do Compose (veja docs/03-avancado.md).
 */

@Composable
fun RecompositionExample() {
    ExampleColumn {
        DemoSection(
            title = "1. Adiar a leitura do estado",
            description = "Os dois círculos se movem com o slider. O da esquerda recebe o VALOR (recompõe a cada " +
                "movimento). O da direita recebe uma LAMBDA e só lê o valor no graphicsLayer (pula a composição)."
        ) {
            var offset by remember { mutableFloatStateOf(0f) }
            Slider(value = offset, onValueChange = { offset = it }, valueRange = 0f..100f)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MovesWithValue(offset = offset, modifier = Modifier.weight(1f))
                MovesWithLambda(offsetProvider = { offset }, modifier = Modifier.weight(1f))
            }
            CodeHint(
                """
                // recompõe a cada mudança
                fun MovesWithValue(offset: Float)

                // só redesenha: a leitura acontece na fase de desenho
                fun MovesWithLambda(offsetProvider: () -> Float) {
                    Modifier.graphicsLayer { translationX = offsetProvider() }
                }
                """
            )
        }

        DemoSection(
            title = "2. Instâncias novas a cada recomposição",
            description = "Clique em \"Recompor o pai\". O card A recebe listOf(...) criado ali mesmo (instância nova " +
                "→ recompõe). O card B recebe a lista lembrada com remember (mesma instância → é pulado)."
        ) {
            var parentTicks by remember { mutableIntStateOf(0) }
            val rememberedTags = remember { listOf("kotlin", "compose") }

            Button(onClick = { parentTicks++ }) { Text("Recompor o pai ($parentTicks)") }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TagsCard(
                    title = "A: listOf() inline",
                    tags = listOf("kotlin", "compose"), // nova instância toda vez
                    modifier = Modifier.weight(1f)
                )
                TagsCard(
                    title = "B: remember { listOf() }",
                    tags = rememberedTags,              // mesma instância
                    modifier = Modifier.weight(1f)
                )
            }
            Text(
                "Outras soluções: usar tipos imutáveis (kotlinx.collections.immutable), ou anotar uma classe " +
                    "wrapper com @Immutable.",
                style = MaterialTheme.typography.bodySmall
            )
        }

        DemoSection(
            title = "3. key(): identidade dos itens",
            description = "Marque alguns itens e embaralhe. Sem key, o estado (checkbox) fica preso à POSIÇÃO. " +
                "Com key(item.id), ele acompanha o ITEM."
        ) {
            KeyDemo()
            CodeHint(
                """
                items.forEach { item ->
                    key(item.id) {          // identidade estável
                        CheckableRow(item)  // seu remember { } segue o item
                    }
                }
                // Em LazyColumn: items(lista, key = { it.id }) { ... }
                """
            )
        }

        DemoSection(
            title = "4. Checklist de performance",
            description = null
        ) {
            listOf(
                "Leia estados o mais \"tarde\" possível (lambdas em offset/graphicsLayer/drawBehind).",
                "Use remember para objetos caros ou que não devem ser recriados.",
                "derivedStateOf quando a saída muda menos que a entrada (I03).",
                "Sempre passe key em listas Lazy e em loops com estado.",
                "Prefira data classes com val; evite var público em classes de UI.",
                "Não faça trabalho pesado na composição: mova para o ViewModel/coroutines.",
                "Meça antes de otimizar: Layout Inspector + build release + Baseline Profiles."
            ).forEach { Text("• $it", style = MaterialTheme.typography.bodyMedium) }
        }
    }
}

// --------------------------------------------------------------- Seção 1

@Composable
private fun MovesWithValue(offset: Float, modifier: Modifier = Modifier) {
    val recompositions = rememberRecompositionCount()
    val offsetPx = with(LocalDensity.current) { offset.dp.toPx() }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Dot(Modifier.graphicsLayer { translationX = offsetPx })
        InfoPill("valor • recomp.: $recompositions")
    }
}

@Composable
private fun MovesWithLambda(offsetProvider: () -> Float, modifier: Modifier = Modifier) {
    val recompositions = rememberRecompositionCount()
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // A leitura de offsetProvider() acontece no bloco do graphicsLayer (fase de desenho)
        Dot(Modifier.graphicsLayer { translationX = offsetProvider().dp.toPx() })
        InfoPill("lambda • recomp.: $recompositions")
    }
}

@Composable
private fun Dot(modifier: Modifier) {
    Box(
        modifier
            .size(28.dp)
            .background(MaterialTheme.colorScheme.primary, CircleShape)
    )
}

// --------------------------------------------------------------- Seção 2

@Composable
private fun TagsCard(title: String, tags: List<String>, modifier: Modifier = Modifier) {
    val recompositions = rememberRecompositionCount()
    OutlinedCard(modifier) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.labelLarge)
            Text(tags.joinToString(), style = MaterialTheme.typography.bodySmall)
            InfoPill("recomposições: $recompositions")
        }
    }
}

// --------------------------------------------------------------- Seção 3

private data class Fruit(val id: Int, val name: String)

@Composable
private fun KeyDemo() {
    val fruits = remember {
        mutableStateListOf(Fruit(1, "🍎 Maçã"), Fruit(2, "🍌 Banana"), Fruit(3, "🍇 Uva"), Fruit(4, "🍊 Laranja"))
    }
    Button(onClick = { fruits.shuffle() }) { Text("Embaralhar") }
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(Modifier.weight(1f)) {
            Text("Sem key", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.error)
            fruits.forEach { fruit -> CheckableRow(fruit.name) }
        }
        Column(Modifier.weight(1f)) {
            Text("Com key", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            fruits.forEach { fruit ->
                key(fruit.id) { CheckableRow(fruit.name) }
            }
        }
    }
}

/** Guarda o próprio estado com remember — é isso que "se perde" sem key. */
@Composable
private fun CheckableRow(label: String) {
    var checked by remember { mutableStateOf(false) }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked = checked, onCheckedChange = { checked = it })
        Text(label, style = MaterialTheme.typography.bodyMedium)
    }
}

@Preview(showBackground = true, heightDp = 1400)
@Composable
private fun RecompositionExamplePreview() {
    PlaygroundTheme { Surface { RecompositionExample() } }
}
