@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package br.com.leotrevisol.composeplayground.examples.basic

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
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
import br.com.leotrevisol.composeplayground.ui.theme.PlaygroundTheme

/*
 * B05 — Botões, ícones e chips
 *
 * O Material 3 tem uma "hierarquia de ênfase":
 *   Button (Filled)  → ação principal da tela (use 1 por tela)
 *   FilledTonal      → ação importante, mas secundária
 *   Outlined         → ação média
 *   Text             → ação de baixa ênfase (ex.: "Cancelar")
 *   Elevated         → quando precisa se destacar de um fundo colorido
 *
 * Todo botão recebe `onClick` e um CONTEÚDO (lambda) — por isso dá para colocar
 * ícone + texto, ou qualquer composable dentro dele.
 */

@Composable
fun ButtonsExample() {
    var lastAction by remember { mutableStateOf("nenhuma ainda") }

    ExampleColumn {
        InfoPill("Última ação: $lastAction")

        DemoSection(title = "1. Variações de botão") {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(onClick = { lastAction = "Button" }) { Text("Button") }
                FilledTonalButton(onClick = { lastAction = "FilledTonal" }) { Text("Tonal") }
                OutlinedButton(onClick = { lastAction = "Outlined" }) { Text("Outlined") }
                ElevatedButton(onClick = { lastAction = "Elevated" }) { Text("Elevated") }
                TextButton(onClick = { lastAction = "TextButton" }) { Text("Text") }
                Button(onClick = {}, enabled = false) { Text("Desabilitado") }
            }
        }

        DemoSection(
            title = "2. Botão com ícone",
            description = "Use ButtonDefaults.IconSize e IconSpacing para ficar no padrão do Material."
        ) {
            Button(onClick = { lastAction = "Enviar" }) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, Modifier.size(ButtonDefaults.IconSize))
                Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                Text("Enviar")
            }
            CodeHint(
                """
                Button(onClick = { }) {
                    Icon(Icons.AutoMirrored.Filled.Send, null, Modifier.size(ButtonDefaults.IconSize))
                    Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                    Text("Enviar")
                }
                """
            )
        }

        DemoSection(
            title = "3. Botões de ícone",
            description = "IconButton não tem fundo; os Filled/Outlined têm. IconToggleButton guarda um estado on/off."
        ) {
            var favorite by remember { mutableStateOf(false) }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { lastAction = "IconButton" }) {
                    Icon(Icons.Filled.Settings, contentDescription = "Configurações")
                }
                FilledIconButton(onClick = { lastAction = "FilledIconButton" }) {
                    Icon(Icons.Filled.Add, contentDescription = "Adicionar")
                }
                FilledTonalIconButton(onClick = { lastAction = "FilledTonalIconButton" }) {
                    Icon(Icons.Filled.Edit, contentDescription = "Editar")
                }
                OutlinedIconButton(onClick = { lastAction = "OutlinedIconButton" }) {
                    Icon(Icons.Filled.Share, contentDescription = "Compartilhar")
                }
                IconToggleButton(checked = favorite, onCheckedChange = { favorite = it }) {
                    Icon(
                        imageVector = if (favorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = if (favorite) "Remover dos favoritos" else "Favoritar",
                        tint = if (favorite) MaterialTheme.colorScheme.error else LocalContentColor.current
                    )
                }
            }
        }

        DemoSection(
            title = "4. Floating Action Buttons",
            description = "Ação mais importante da tela. Normalmente vai no slot floatingActionButton do Scaffold."
        ) {
            var expanded by remember { mutableStateOf(true) }
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SmallFloatingActionButton(onClick = { lastAction = "SmallFAB" }) {
                    Icon(Icons.Filled.Add, contentDescription = "Adicionar")
                }
                FloatingActionButton(onClick = { lastAction = "FAB" }) {
                    Icon(Icons.Filled.Add, contentDescription = "Adicionar")
                }
                LargeFloatingActionButton(onClick = { lastAction = "LargeFAB" }) {
                    Icon(Icons.Filled.Add, contentDescription = "Adicionar")
                }
            }
            ExtendedFloatingActionButton(
                text = { Text("Nova tarefa") },
                icon = { Icon(Icons.Filled.Create, contentDescription = null) },
                expanded = expanded,
                onClick = { expanded = !expanded; lastAction = "ExtendedFAB" }
            )
            Text("Toque no ExtendedFAB para recolher/expandir.", style = MaterialTheme.typography.bodySmall)
        }

        DemoSection(
            title = "5. Chips",
            description = "Assist (atalho), Filter (filtro on/off), Input (item digitado) e Suggestion (sugestão)."
        ) {
            var filterSelected by remember { mutableStateOf(false) }
            var showInputChip by remember { mutableStateOf(true) }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AssistChip(
                    onClick = { lastAction = "AssistChip" },
                    label = { Text("Agendar") },
                    leadingIcon = { Icon(Icons.Filled.DateRange, null, Modifier.size(AssistChipDefaults.IconSize)) }
                )
                FilterChip(
                    selected = filterSelected,
                    onClick = { filterSelected = !filterSelected },
                    label = { Text("Só favoritos") },
                    leadingIcon = if (filterSelected) {
                        { Icon(Icons.Filled.Check, null, Modifier.size(FilterChipDefaults.IconSize)) }
                    } else null
                )
                if (showInputChip) {
                    InputChip(
                        selected = false,
                        onClick = { showInputChip = false },
                        label = { Text("kotlin") },
                        trailingIcon = { Icon(Icons.Filled.Close, "Remover", Modifier.size(InputChipDefaults.IconSize)) }
                    )
                }
                SuggestionChip(onClick = { lastAction = "SuggestionChip" }, label = { Text("Sugestão") })
            }
        }

        DemoSection(
            title = "6. Badges",
            description = "Indicadores de quantidade ou novidade sobre um ícone."
        ) {
            var notifications by remember { mutableIntStateOf(3) }
            Row(
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BadgedBox(badge = { if (notifications > 0) Badge { Text("$notifications") } }) {
                    Icon(Icons.Filled.Notifications, contentDescription = "Notificações")
                }
                BadgedBox(badge = { Badge() }) {
                    Icon(Icons.Filled.Email, contentDescription = "E-mail (novo)")
                }
                OutlinedButton(onClick = { notifications++ }) { Text("+1") }
                TextButton(onClick = { notifications = 0 }) { Text("Zerar") }
            }
        }
    }
}

@Preview(showBackground = true, heightDp = 1400)
@Composable
private fun ButtonsExamplePreview() {
    PlaygroundTheme { Surface { ButtonsExample() } }
}
