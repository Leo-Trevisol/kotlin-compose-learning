@file:OptIn(ExperimentalFoundationApi::class)

package br.com.leotrevisol.composeplayground.examples.intermediate

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.com.leotrevisol.composeplayground.ui.components.CodeHint
import br.com.leotrevisol.composeplayground.ui.components.DemoSection
import br.com.leotrevisol.composeplayground.ui.components.ExampleColumn
import br.com.leotrevisol.composeplayground.ui.theme.PlaygroundTheme
import kotlinx.coroutines.launch

/*
 * I11 — Listas avançadas e Pager
 *
 *  • stickyHeader { }         → cabeçalho que "gruda" no topo enquanto a seção rola
 *  • Modifier.animateItem()   → anima inserção, remoção e reordenação (precisa de `key`!)
 *  • contentType              → ajuda a reaproveitar composições de itens do mesmo tipo
 *  • LazyListState            → ler a posição e rolar por código (animateScrollToItem)
 *  • HorizontalPager          → páginas deslizáveis (onboarding, carrossel, abas)
 */

private data class Person(val id: Int, val name: String)

private val initialPeople = listOf(
    "Ana", "Alice", "Bruno", "Beatriz", "Caio", "Carla", "Daniel", "Duda", "Eduardo", "Elisa",
    "Fábio", "Fernanda", "Gabriel", "Giovana", "Heitor", "Helena", "Igor", "Isabela", "João", "Júlia"
).mapIndexed { index, name -> Person(index, name) }

@Composable
fun AdvancedListsExample() {
    ExampleColumn {
        DemoSection(
            title = "1. Cabeçalhos fixos + animação de itens",
            description = "Role: a letra fica presa no topo. Adicione, remova ou embaralhe para ver animateItem()."
        ) {
            StickyAnimatedList()
            CodeHint(
                """
                LazyColumn {
                    grouped.forEach { (letra, pessoas) ->
                        stickyHeader(key = letra) { Header(letra) }
                        items(pessoas, key = { it.id }, contentType = { "pessoa" }) { p ->
                            PersonRow(p, Modifier.animateItem())
                        }
                    }
                }
                """
            )
        }

        DemoSection(
            title = "2. HorizontalPager",
            description = "Deslize para os lados. Os indicadores leem pagerState.currentPage."
        ) {
            OnboardingPager()
        }
    }
}

@Composable
private fun StickyAnimatedList() {
    val people = remember { mutableStateListOf<Person>().apply { addAll(initialPeople) } }
    var nextId by remember { mutableIntStateOf(initialPeople.size) }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    // Agrupa por inicial. derivedStateOf observa a SnapshotStateList e só recalcula
    // quando ela muda. Dentro de cada letra, a ordem é a da lista (o "Embaralhar" aparece).
    val grouped by remember {
        derivedStateOf { people.groupBy { it.name.first().uppercaseChar() }.toSortedMap() }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = {
            val names = listOf("Amanda", "Bernardo", "Cecília", "Diego", "Enzo", "Flávia", "Gustavo")
            people.add(Person(nextId, names[nextId % names.size] + " $nextId"))
            nextId++
        }) { Text("Adicionar") }
        OutlinedButton(onClick = { people.shuffle() }) { Text("Embaralhar") }
        TextButton(onClick = { scope.launch { listState.animateScrollToItem(0) } }) { Text("Topo") }
    }

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxWidth()
            .height(360.dp)
            .background(MaterialTheme.colorScheme.surfaceContainerLow, RoundedCornerShape(12.dp))
    ) {
        grouped.forEach { (letter, group) ->
            stickyHeader(key = "header-$letter", contentType = "header") {
                Text(
                    text = letter.toString(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            items(group, key = { it.id }, contentType = { "person" }) { person ->
                ListItem(
                    headlineContent = { Text(person.name) },
                    trailingContent = {
                        IconButton(onClick = { people.remove(person) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Remover ${person.name}")
                        }
                    },
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                    modifier = Modifier.animateItem() // ← anima entrada, saída e mudança de posição
                )
            }
        }
    }
}

private data class OnboardingPage(val emoji: String, val title: String, val text: String, val color: Color)

private val onboardingPages = listOf(
    OnboardingPage("🧩", "Componha", "Telas são funções pequenas combinadas.", Color(0xFF80CBC4)),
    OnboardingPage("🔁", "Reaja", "Mude o estado e a UI se atualiza sozinha.", Color(0xFF90CAF9)),
    OnboardingPage("🎨", "Estilize", "Material 3, temas e animações prontos.", Color(0xFFCE93D8)),
    OnboardingPage("🚀", "Publique", "Menos código, menos bugs, mais rápido.", Color(0xFFFFCC80))
)

@Composable
private fun OnboardingPager() {
    val pagerState = rememberPagerState(pageCount = { onboardingPages.size })
    val scope = rememberCoroutineScope()

    HorizontalPager(
        state = pagerState,
        contentPadding = PaddingValues(horizontal = 24.dp),
        pageSpacing = 12.dp,
        modifier = Modifier.fillMaxWidth()
    ) { page ->
        val item = onboardingPages[page]
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .background(item.color, RoundedCornerShape(24.dp))
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(item.emoji, style = MaterialTheme.typography.displaySmall)
            Text(item.title, style = MaterialTheme.typography.titleLarge, color = Color.Black)
            Text(item.text, color = Color.Black.copy(alpha = 0.75f))
        }
    }

    // Indicadores (bolinhas)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(onboardingPages.size) { index ->
            val selected = pagerState.currentPage == index
            val width by animateDpAsState(if (selected) 24.dp else 8.dp, label = "dotWidth")
            val color by animateColorAsState(
                if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                label = "dotColor"
            )
            Box(
                Modifier
                    .padding(4.dp)
                    .size(width = width, height = 8.dp)
                    .background(color, CircleShape)
            )
        }
    }

    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        TextButton(
            onClick = { scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) } },
            enabled = pagerState.currentPage > 0
        ) { Text("Anterior") }
        Button(
            onClick = { scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) } },
            enabled = pagerState.currentPage < onboardingPages.lastIndex
        ) { Text("Próxima") }
    }
}

@Preview(showBackground = true, heightDp = 1200)
@Composable
private fun AdvancedListsExamplePreview() {
    PlaygroundTheme { Surface { AdvancedListsExample() } }
}
