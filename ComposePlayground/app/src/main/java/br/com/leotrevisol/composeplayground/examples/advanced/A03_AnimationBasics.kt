package br.com.leotrevisol.composeplayground.examples.advanced

import androidx.compose.animation.*
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.com.leotrevisol.composeplayground.ui.components.CodeHint
import br.com.leotrevisol.composeplayground.ui.components.DemoSection
import br.com.leotrevisol.composeplayground.ui.components.ExampleColumn
import br.com.leotrevisol.composeplayground.ui.theme.PlaygroundTheme

/*
 * A03 — Animações: o essencial
 *
 * Qual API usar?
 *   Um valor muda (cor, tamanho, alpha)     → animate*AsState
 *   Algo aparece/desaparece                → AnimatedVisibility
 *   Um conteúdo troca por outro            → AnimatedContent (ou Crossfade, mais simples)
 *   O tamanho do conteúdo muda             → Modifier.animateContentSize()
 *   Várias propriedades juntas / infinito  → updateTransition / rememberInfiniteTransition (A04)
 *
 * animationSpec controla o "como":
 *   tween(300)                   → duração fixa com easing
 *   spring(dampingRatio, ...)    → física de mola (padrão do Compose; interrompível e natural)
 *
 * Sempre passe `label` — ele aparece no Animation Preview do Android Studio.
 */

@Composable
fun AnimationBasicsExample() {
    ExampleColumn {
        DemoSection(
            title = "1. animate*AsState",
            description = "Mude o alvo e o Compose interpola do valor atual até ele."
        ) {
            var selected by remember { mutableStateOf(false) }
            val size by animateDpAsState(
                targetValue = if (selected) 120.dp else 64.dp,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
                label = "size"
            )
            val color by animateColorAsState(
                targetValue = if (selected) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                animationSpec = tween(durationMillis = 500),
                label = "color"
            )
            val rotation by animateFloatAsState(if (selected) 180f else 0f, label = "rotation")
            val corner by animateDpAsState(if (selected) 60.dp else 12.dp, label = "corner")

            Box(Modifier.fillMaxWidth().height(140.dp), contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(size)
                        .rotate(rotation)
                        .background(color, RoundedCornerShape(corner))
                        .clickable { selected = !selected },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Star, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
                }
            }
            Text("Toque no quadrado.", style = MaterialTheme.typography.bodySmall)
            CodeHint(
                """
                val size by animateDpAsState(
                    targetValue = if (selected) 120.dp else 64.dp,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                    label = "size"
                )
                """
            )
        }

        DemoSection(
            title = "2. AnimatedVisibility",
            description = "Combine efeitos de entrada/saída com +."
        ) {
            var visible by remember { mutableStateOf(true) }
            Button(onClick = { visible = !visible }) { Text(if (visible) "Esconder" else "Mostrar") }
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn() + expandVertically() + slideInHorizontally(),
                exit = fadeOut() + shrinkVertically() + slideOutHorizontally()
            ) {
                Card(Modifier.fillMaxWidth()) {
                    Text("Eu entro deslizando e saio encolhendo 👋", Modifier.padding(16.dp))
                }
            }
            CodeHint(
                """
                AnimatedVisibility(
                    visible = visible,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) { Card { ... } }
                """
            )
        }

        DemoSection(
            title = "3. AnimatedContent",
            description = "Anima a TROCA de conteúdo. A direção depende se o número subiu ou desceu."
        ) {
            var count by remember { mutableIntStateOf(0) }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                FilledTonalIconButton(onClick = { count-- }) {
                    Icon(Icons.Filled.KeyboardArrowDown, contentDescription = "Diminuir")
                }
                AnimatedContent(
                    targetState = count,
                    transitionSpec = {
                        if (targetState > initialState) {
                            (slideInVertically { height -> height } + fadeIn()) togetherWith
                                (slideOutVertically { height -> -height } + fadeOut())
                        } else {
                            (slideInVertically { height -> -height } + fadeIn()) togetherWith
                                (slideOutVertically { height -> height } + fadeOut())
                        }
                    },
                    label = "counter"
                ) { value ->
                    Text("$value", style = MaterialTheme.typography.displaySmall)
                }
                FilledTonalIconButton(onClick = { count++ }) {
                    Icon(Icons.Filled.KeyboardArrowUp, contentDescription = "Aumentar")
                }
            }
        }

        DemoSection(
            title = "4. Crossfade",
            description = "A forma mais simples de trocar conteúdos: um some enquanto o outro aparece."
        ) {
            val tabs = listOf("Início", "Busca", "Perfil")
            var tab by remember { mutableStateOf(tabs.first()) }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                tabs.forEach { name ->
                    FilterChip(selected = name == tab, onClick = { tab = name }, label = { Text(name) })
                }
            }
            Crossfade(targetState = tab, animationSpec = tween(400), label = "tabs") { current ->
                val icon = when (current) {
                    "Início" -> Icons.Filled.Home
                    "Busca" -> Icons.Filled.Search
                    else -> Icons.Filled.Person
                }
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(12.dp))
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(icon, contentDescription = null, Modifier.size(40.dp))
                    Spacer(Modifier.width(16.dp))
                    Text("Conteúdo da aba $current", style = MaterialTheme.typography.titleMedium)
                }
            }
        }

        DemoSection(
            title = "5. animateContentSize",
            description = "Um único modifier e o card cresce/encolhe suavemente quando o conteúdo muda."
        ) {
            var expanded by remember { mutableStateOf(false) }
            OutlinedCard(
                onClick = { expanded = !expanded },
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(spring(stiffness = Spring.StiffnessMediumLow))
            ) {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("O que é recomposição?", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        Icon(
                            if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                            contentDescription = if (expanded) "Recolher" else "Expandir"
                        )
                    }
                    if (expanded) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "É quando o Compose executa de novo as funções composable que leram um estado " +
                                "que mudou, para atualizar a interface. Ele é inteligente: só re-executa o " +
                                "necessário e pula o que não mudou."
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, heightDp = 1400)
@Composable
private fun AnimationBasicsExamplePreview() {
    PlaygroundTheme { Surface { AnimationBasicsExample() } }
}
