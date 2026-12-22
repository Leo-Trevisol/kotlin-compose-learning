@file:OptIn(ExperimentalMaterial3Api::class)

package br.com.leotrevisol.composeplayground.examples.basic

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.com.leotrevisol.composeplayground.ui.components.CodeHint
import br.com.leotrevisol.composeplayground.ui.components.DemoSection
import br.com.leotrevisol.composeplayground.ui.components.ExampleColumn
import br.com.leotrevisol.composeplayground.ui.components.InfoPill
import br.com.leotrevisol.composeplayground.ui.theme.PlaygroundTheme
import kotlin.math.roundToInt

/*
 * B08 — Controles de seleção
 *
 * Todos seguem o mesmo padrão de "controlado" do TextField:
 *   Checkbox(checked = x, onCheckedChange = { x = it })
 *   Switch(checked = x, onCheckedChange = { x = it })
 *   RadioButton(selected = x == opcao, onClick = { x = opcao })
 *   Slider(value = x, onValueChange = { x = it })
 *
 * Dica de UX/acessibilidade: deixe a LINHA INTEIRA clicável (Modifier.toggleable /
 * selectable) e passe onCheckedChange = null para o controle, assim o toque no
 * texto também marca a opção.
 */

private val shippingOptions = listOf("Retirar na loja", "Entrega padrão (5 dias)", "Entrega expressa (1 dia)")

@Composable
fun SelectionControlsExample() {
    ExampleColumn {
        DemoSection(
            title = "1. Checkbox + \"selecionar todos\"",
            description = "TriStateCheckbox mostra ligado, desligado ou parcial (−)."
        ) {
            val toppings = listOf("Queijo", "Tomate", "Cebola")
            val checked = remember { mutableStateListOf(true, false, false) }
            val parentState = when {
                checked.all { it } -> ToggleableState.On
                checked.none { it } -> ToggleableState.Off
                else -> ToggleableState.Indeterminate
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                TriStateCheckbox(
                    state = parentState,
                    onClick = {
                        val newValue = parentState != ToggleableState.On
                        checked.indices.forEach { checked[it] = newValue }
                    }
                )
                Text("Todos os ingredientes", style = MaterialTheme.typography.titleSmall)
            }
            toppings.forEachIndexed { index, name ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .toggleable(
                            value = checked[index],
                            role = Role.Checkbox,
                            onValueChange = { checked[index] = it }
                        )
                        .padding(start = 24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // onCheckedChange = null → quem trata o clique é a Row (toggleable)
                    Checkbox(checked = checked[index], onCheckedChange = null)
                    Spacer(Modifier.width(12.dp))
                    Text(name)
                }
            }
        }

        DemoSection(
            title = "2. Switch",
            description = "Para ligar/desligar algo com efeito imediato (ex.: modo avião)."
        ) {
            var wifi by remember { mutableStateOf(true) }
            var notifications by remember { mutableStateOf(false) }
            SettingSwitch("Wi-Fi", wifi) { wifi = it }
            SettingSwitch("Notificações (com ícone)", notifications, showIcon = true) { notifications = it }
        }

        DemoSection(
            title = "3. RadioButton (escolha única)",
            description = "selectableGroup() informa aos leitores de tela que as opções formam um grupo."
        ) {
            var selected by remember { mutableStateOf(shippingOptions.first()) }
            Column(Modifier.selectableGroup()) {
                shippingOptions.forEach { option ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .selectable(
                                selected = option == selected,
                                onClick = { selected = option },
                                role = Role.RadioButton
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = option == selected, onClick = null)
                        Spacer(Modifier.width(12.dp))
                        Text(option)
                    }
                }
            }
            InfoPill("Selecionado: $selected")
        }

        DemoSection(
            title = "4. Slider e RangeSlider",
            description = "steps cria posições fixas; RangeSlider escolhe um intervalo."
        ) {
            var volume by remember { mutableFloatStateOf(0.5f) }
            var rating by remember { mutableFloatStateOf(3f) }
            var priceRange by remember { mutableStateOf(20f..80f) }

            Text("Volume: ${(volume * 100).roundToInt()}%")
            Slider(value = volume, onValueChange = { volume = it })

            Text("Nota: ${rating.roundToInt()} de 5")
            Slider(value = rating, onValueChange = { rating = it }, valueRange = 1f..5f, steps = 3)

            Text("Preço: R$ ${priceRange.start.roundToInt()} – R$ ${priceRange.endInclusive.roundToInt()}")
            RangeSlider(value = priceRange, onValueChange = { priceRange = it }, valueRange = 0f..100f)
            CodeHint("""Slider(value = nota, onValueChange = { nota = it }, valueRange = 1f..5f, steps = 3)""")
        }

        DemoSection(
            title = "5. Indicadores de progresso",
            description = "Determinado (sabe o quanto falta) ou indeterminado (só \"carregando\")."
        ) {
            var progress by remember { mutableFloatStateOf(0.3f) }
            LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
            Row(
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularProgressIndicator(progress = { progress })
                CircularProgressIndicator() // indeterminado: gira para sempre
                Text("${(progress * 100).roundToInt()}%")
            }
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) // indeterminado
            Slider(value = progress, onValueChange = { progress = it })
        }
    }
}

@Composable
private fun SettingSwitch(
    label: String,
    checked: Boolean,
    showIcon: Boolean = false,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = null,
            thumbContent = if (showIcon && checked) {
                { Icon(Icons.Filled.Check, contentDescription = null, Modifier.size(SwitchDefaults.IconSize)) }
            } else null
        )
    }
}

@Preview(showBackground = true, heightDp = 1400)
@Composable
private fun SelectionControlsExamplePreview() {
    PlaygroundTheme { Surface { SelectionControlsExample() } }
}
