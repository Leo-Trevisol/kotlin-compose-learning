package br.com.leotrevisol.composeplayground.examples.basic

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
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

/*
 * B10 — Listas: LazyColumn, LazyRow e grades
 *
 *  • Column + forEach  → compõe TODOS os itens de uma vez. Bom para poucos itens.
 *  • LazyColumn        → compõe só o que está visível (como o RecyclerView, mas sem Adapter).
 *
 * Dentro de LazyColumn/LazyRow você usa uma DSL:
 *     item { Cabecalho() }                       // um item avulso
 *     items(lista, key = { it.id }) { Linha(it) } // vários itens
 *
 * Sempre que possível informe `key`: ajuda o Compose a manter o estado e animar
 * corretamente quando a lista muda (ordem, inserção, remoção).
 *
 * ⚠️ Nesta tela as listas têm altura fixa porque ficam dentro de uma coluna rolável.
 *    Em uma tela real, a LazyColumn normalmente É o container rolável (fillMaxSize).
 */

@Immutable
private data class Contact(val id: Int, val name: String, val phone: String)

private val contacts = List(40) { index ->
    val names = listOf("Ana", "Bruno", "Carla", "Diego", "Elisa", "Felipe", "Gabi", "Hugo")
    Contact(
        id = index,
        name = "${names[index % names.size]} ${index + 1}",
        phone = "(51) 9${(1000 + index * 37) % 9000 + 1000}-${(2000 + index * 53) % 9000 + 1000}"
    )
}

private val categoryColors = listOf(
    Color(0xFFEF9A9A), Color(0xFFF48FB1), Color(0xFFCE93D8), Color(0xFF9FA8DA),
    Color(0xFF81D4FA), Color(0xFF80CBC4), Color(0xFFC5E1A5), Color(0xFFFFE082)
)

@Composable
fun ListsExample() {
    ExampleColumn {
        DemoSection(
            title = "1. LazyColumn com cabeçalho e itens",
            description = "40 contatos — mas só os visíveis existem de verdade. Role dentro da caixa."
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(320.dp)
                    .background(MaterialTheme.colorScheme.surfaceContainerLow, RoundedCornerShape(12.dp)),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                item {
                    Text(
                        "Contatos (${contacts.size})",
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                items(contacts, key = { it.id }) { contact ->
                    ContactRow(contact)
                }
            }
            CodeHint(
                """
                LazyColumn {
                    item { Text("Contatos") }
                    items(contatos, key = { it.id }) { contato ->
                        ContactRow(contato)
                    }
                }
                """
            )
        }

        DemoSection(
            title = "2. LazyRow (lista horizontal)",
            description = "Mesmo conceito, na horizontal. horizontalArrangement + contentPadding dão o respiro."
        ) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(horizontal = 4.dp)
            ) {
                items(categoryColors.size) { index ->
                    Column(
                        modifier = Modifier
                            .size(width = 110.dp, height = 130.dp)
                            .background(categoryColors[index], RoundedCornerShape(16.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("#${index + 1}", fontWeight = FontWeight.Bold, color = Color.Black)
                        Text("Categoria", color = Color.Black.copy(alpha = 0.7f))
                    }
                }
            }
        }

        DemoSection(
            title = "3. LazyVerticalGrid",
            description = "GridCells.Adaptive(96.dp) cria quantas colunas couberem com no mínimo 96dp. " +
                "GridCells.Fixed(3) força 3 colunas."
        ) {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 96.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(contacts.take(24), key = { it.id }) { contact ->
                    Box(
                        modifier = Modifier
                            .aspectRatio(1f)
                            .background(categoryColors[contact.id % categoryColors.size], RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(contact.name, color = Color.Black, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        DemoSection(
            title = "4. Quando usar cada um?",
            description = null
        ) {
            Text("• Poucos itens fixos (até ~20): Column + forEach.", style = MaterialTheme.typography.bodyMedium)
            Text("• Lista grande ou vinda de API/banco: LazyColumn.", style = MaterialTheme.typography.bodyMedium)
            Text("• Carrossel horizontal: LazyRow.", style = MaterialTheme.typography.bodyMedium)
            Text("• Galeria/catálogo: LazyVerticalGrid.", style = MaterialTheme.typography.bodyMedium)
            Text("• Lista + cabeçalhos fixos/animações: veja o exemplo I11.", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun ContactRow(contact: Contact) {
    ListItem(
        headlineContent = { Text(contact.name) },
        supportingContent = { Text(contact.phone) },
        leadingContent = {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(categoryColors[contact.id % categoryColors.size], CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(contact.name.first().toString(), fontWeight = FontWeight.Bold, color = Color.Black)
            }
        },
        trailingContent = { Icon(Icons.Filled.Phone, contentDescription = "Ligar para ${contact.name}") },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent)
    )
}

@Preview(showBackground = true, heightDp = 1300)
@Composable
private fun ListsExamplePreview() {
    PlaygroundTheme { Surface { ListsExample() } }
}
