@file:OptIn(ExperimentalMaterial3Api::class)

package br.com.leotrevisol.composeplayground.examples.intermediate

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import br.com.leotrevisol.composeplayground.ui.components.CodeHint
import br.com.leotrevisol.composeplayground.ui.components.DemoSection
import br.com.leotrevisol.composeplayground.ui.components.ExampleColumn
import br.com.leotrevisol.composeplayground.ui.components.InfoPill
import br.com.leotrevisol.composeplayground.ui.theme.PlaygroundTheme
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/*
 * I08 — Diálogos, menus e bottom sheet
 *
 * Em Compose, um diálogo é só um Composable que aparece quando uma condição é true:
 *
 *     var show by remember { mutableStateOf(false) }
 *     if (show) AlertDialog(onDismissRequest = { show = false }, ...)
 *
 * Não existe dialog.show()/dismiss(): você muda o ESTADO e a UI reage.
 * O mesmo vale para DropdownMenu (expanded) e ModalBottomSheet.
 */

@Composable
fun DialogsAndSheetsExample() {
    var lastResult by remember { mutableStateOf("—") }

    ExampleColumn {
        InfoPill("Resultado: $lastResult")

        DemoSection(
            title = "1. AlertDialog (confirmação)",
            description = "Título, texto, ícone, botão de confirmar e de cancelar."
        ) {
            var showConfirm by remember { mutableStateOf(false) }
            Button(onClick = { showConfirm = true }) { Text("Excluir conta") }

            if (showConfirm) {
                AlertDialog(
                    onDismissRequest = { showConfirm = false; lastResult = "Diálogo fechado por fora" },
                    icon = { Icon(Icons.Filled.Warning, contentDescription = null) },
                    title = { Text("Excluir conta?") },
                    text = { Text("Essa ação não pode ser desfeita. Todos os seus dados serão apagados.") },
                    confirmButton = {
                        TextButton(onClick = { showConfirm = false; lastResult = "Conta excluída (de mentira)" }) {
                            Text("Excluir")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showConfirm = false; lastResult = "Cancelado" }) { Text("Cancelar") }
                    }
                )
            }
            CodeHint(
                """
                if (showConfirm) {
                    AlertDialog(
                        onDismissRequest = { showConfirm = false },
                        title = { Text("Excluir conta?") },
                        confirmButton = { TextButton(onClick = { ... }) { Text("Excluir") } },
                        dismissButton = { TextButton(onClick = { ... }) { Text("Cancelar") } }
                    )
                }
                """
            )
        }

        DemoSection(
            title = "2. Dialog com conteúdo livre",
            description = "Dialog { } aceita qualquer Composable — aqui, uma avaliação com estrelas."
        ) {
            var showRating by remember { mutableStateOf(false) }
            OutlinedButton(onClick = { showRating = true }) { Text("Avaliar o app") }
            if (showRating) {
                RatingDialog(
                    onDismiss = { showRating = false },
                    onConfirm = { stars -> showRating = false; lastResult = "Avaliação: $stars ⭐" }
                )
            }
        }

        DemoSection(
            title = "3. DropdownMenu",
            description = "O menu se ancora no Box que o envolve junto com o botão."
        ) {
            var expanded by remember { mutableStateOf(false) }
            Box {
                OutlinedButton(onClick = { expanded = true }) {
                    Text("Opções")
                    Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
                }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    DropdownMenuItem(
                        text = { Text("Editar") },
                        leadingIcon = { Icon(Icons.Filled.Edit, null) },
                        onClick = { expanded = false; lastResult = "Editar" }
                    )
                    DropdownMenuItem(
                        text = { Text("Compartilhar") },
                        leadingIcon = { Icon(Icons.Filled.Share, null) },
                        onClick = { expanded = false; lastResult = "Compartilhar" }
                    )
                    HorizontalDivider()
                    DropdownMenuItem(
                        text = { Text("Excluir") },
                        leadingIcon = { Icon(Icons.Filled.Delete, null) },
                        onClick = { expanded = false; lastResult = "Excluir" }
                    )
                }
            }
        }

        DemoSection(
            title = "4. ModalBottomSheet",
            description = "Painel que sobe da parte de baixo. Para fechar com animação, use sheetState.hide()."
        ) {
            var showSheet by remember { mutableStateOf(false) }
            val sheetState = rememberModalBottomSheetState()
            val scope = rememberCoroutineScope()

            Button(onClick = { showSheet = true }) { Text("Abrir bottom sheet") }

            if (showSheet) {
                ModalBottomSheet(
                    onDismissRequest = { showSheet = false },
                    sheetState = sheetState
                ) {
                    Text(
                        "Compartilhar com",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                    )
                    listOf(
                        "E-mail" to Icons.Filled.Email,
                        "Mensagem" to Icons.AutoMirrored.Filled.Send,
                        "Ligar" to Icons.Filled.Call
                    ).forEach { (label, icon) ->
                        SheetOption(label, icon) {
                            lastResult = "Bottom sheet: $label"
                            // Anima o fechamento e só então remove o sheet da composição
                            scope.launch { sheetState.hide() }.invokeOnCompletion {
                                if (!sheetState.isVisible) showSheet = false
                            }
                        }
                    }
                    Spacer(Modifier.height(24.dp))
                }
            }
        }

        DemoSection(
            title = "5. DatePickerDialog",
            description = "Seletor de data do Material 3. selectedDateMillis vem em UTC."
        ) {
            var showPicker by remember { mutableStateOf(false) }
            var pickedDate by remember { mutableStateOf<Long?>(null) }
            val pickerState = rememberDatePickerState()
            val formatter = remember {
                SimpleDateFormat("dd/MM/yyyy", Locale.forLanguageTag("pt-BR")).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                }
            }

            OutlinedButton(onClick = { showPicker = true }) {
                Icon(Icons.Filled.DateRange, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(pickedDate?.let { formatter.format(Date(it)) } ?: "Escolher data")
            }

            if (showPicker) {
                DatePickerDialog(
                    onDismissRequest = { showPicker = false },
                    confirmButton = {
                        TextButton(
                            onClick = { pickedDate = pickerState.selectedDateMillis; showPicker = false },
                            enabled = pickerState.selectedDateMillis != null
                        ) { Text("OK") }
                    },
                    dismissButton = { TextButton(onClick = { showPicker = false }) { Text("Cancelar") } }
                ) {
                    DatePicker(state = pickerState)
                }
            }
        }
    }
}

@Composable
private fun RatingDialog(onDismiss: () -> Unit, onConfirm: (Int) -> Unit) {
    var stars by remember { mutableIntStateOf(0) }
    Dialog(onDismissRequest = onDismiss) {
        Card(shape = MaterialTheme.shapes.extraLarge) {
            Column(
                Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("O que você achou?", style = MaterialTheme.typography.titleLarge)
                Row {
                    (1..5).forEach { index ->
                        IconButton(onClick = { stars = index }) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = "$index estrela(s)",
                                tint = if (index <= stars) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.outlineVariant,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Agora não") }
                    TextButton(onClick = { onConfirm(stars) }, enabled = stars > 0) { Text("Enviar") }
                }
            }
        }
    }
}

@Composable
private fun SheetOption(label: String, icon: ImageVector, onClick: () -> Unit) {
    ListItem(
        headlineContent = { Text(label) },
        leadingContent = { Icon(icon, contentDescription = null) },
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick) // linha inteira clicável
    )
}

@Preview(showBackground = true, heightDp = 1100)
@Composable
private fun DialogsAndSheetsExamplePreview() {
    PlaygroundTheme { Surface { DialogsAndSheetsExample() } }
}
