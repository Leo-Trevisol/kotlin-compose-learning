package br.com.leotrevisol.composeplayground.examples.basic

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.com.leotrevisol.composeplayground.ui.components.CodeHint
import br.com.leotrevisol.composeplayground.ui.components.DemoSection
import br.com.leotrevisol.composeplayground.ui.components.ExampleColumn
import br.com.leotrevisol.composeplayground.ui.components.InfoPill
import br.com.leotrevisol.composeplayground.ui.theme.PlaygroundTheme

/*
 * B07 — Campos de texto
 *
 * O TextField do Compose é "controlado": ELE NÃO GUARDA O TEXTO.
 * Você passa o valor atual (value) e recebe cada alteração em onValueChange.
 * Se você não atualizar o estado dentro de onValueChange, o campo não muda.
 *
 *     var nome by remember { mutableStateOf("") }
 *     TextField(value = nome, onValueChange = { nome = it })
 *
 * Isso permite filtrar/formatar o que o usuário digita (ex.: só números).
 */

private const val BIO_MAX_LENGTH = 60

@Composable
fun TextFieldsExample() {
    ExampleColumn {
        DemoSection(
            title = "1. TextField x OutlinedTextField",
            description = "Mesma API, aparência diferente. Ambos precisam de value + onValueChange."
        ) {
            var filled by remember { mutableStateOf("") }
            var outlined by remember { mutableStateOf("") }
            TextField(
                value = filled,
                onValueChange = { filled = it },
                label = { Text("TextField") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = outlined,
                onValueChange = { outlined = it },
                label = { Text("OutlinedTextField") },
                placeholder = { Text("Digite algo...") },
                modifier = Modifier.fillMaxWidth()
            )
            InfoPill("Você digitou: \"$outlined\"")
        }

        DemoSection(
            title = "2. Ícones, contador e texto de apoio",
            description = "leadingIcon, trailingIcon (botão de limpar), supportingText e limite de caracteres."
        ) {
            var bio by remember { mutableStateOf("") }
            OutlinedTextField(
                value = bio,
                onValueChange = { if (it.length <= BIO_MAX_LENGTH) bio = it },
                label = { Text("Bio") },
                leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                trailingIcon = {
                    if (bio.isNotEmpty()) {
                        IconButton(onClick = { bio = "" }) {
                            Icon(Icons.Filled.Clear, contentDescription = "Limpar")
                        }
                    }
                },
                supportingText = { Text("${bio.length} / $BIO_MAX_LENGTH") },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth()
            )
        }

        DemoSection(
            title = "3. Tipos de teclado e filtros",
            description = "KeyboardType escolhe o teclado; o filtro no onValueChange bloqueia o que não for número."
        ) {
            var email by remember { mutableStateOf("") }
            var age by remember { mutableStateOf("") }
            OutlinedTextField(
                value = email,
                onValueChange = { email = it.trim() },
                label = { Text("E-mail") },
                leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = age,
                onValueChange = { new -> if (new.length <= 3 && new.all { it.isDigit() }) age = new },
                label = { Text("Idade (só números)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            CodeHint(
                """
                onValueChange = { novo ->
                    if (novo.all { it.isDigit() }) idade = novo
                }
                """
            )
        }

        DemoSection(
            title = "4. Senha com mostrar/ocultar",
            description = "visualTransformation troca o texto por •••• sem alterar o valor real."
        ) {
            var password by remember { mutableStateOf("") }
            var visible by remember { mutableStateOf(false) }
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Senha") },
                leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                trailingIcon = {
                    TextButton(onClick = { visible = !visible }) {
                        Text(if (visible) "Ocultar" else "Mostrar")
                    }
                },
                visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        DemoSection(
            title = "5. Ação do teclado e foco",
            description = "ImeAction.Done + KeyboardActions fecham o teclado. FocusRequester foca um campo por código."
        ) {
            var message by remember { mutableStateOf("") }
            var sent by remember { mutableStateOf<String?>(null) }
            val focusRequester = remember { FocusRequester() }
            val focusManager = LocalFocusManager.current
            val keyboard = LocalSoftwareKeyboardController.current

            OutlinedTextField(
                value = message,
                onValueChange = { message = it },
                label = { Text("Mensagem") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(
                    onSend = {
                        sent = message
                        message = ""
                        keyboard?.hide()
                        focusManager.clearFocus()
                    }
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { focusRequester.requestFocus() }) { Text("Focar campo") }
                OutlinedButton(onClick = { focusManager.clearFocus() }) { Text("Tirar foco") }
            }
            sent?.let { InfoPill("Enviado: \"$it\"") }
        }

        DemoSection(
            title = "6. Estado de erro",
            description = "isError pinta o campo de vermelho; supportingText explica o problema."
        ) {
            var username by remember { mutableStateOf("") }
            val hasError = username.isNotEmpty() && username.length < 3
            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("Usuário") },
                isError = hasError,
                supportingText = {
                    if (hasError) Text("Mínimo de 3 caracteres") else Text("Pelo menos 3 caracteres")
                },
                trailingIcon = {
                    if (hasError) Icon(Icons.Filled.Warning, contentDescription = "Erro")
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Preview(showBackground = true, heightDp = 1400)
@Composable
private fun TextFieldsExamplePreview() {
    PlaygroundTheme { Surface { TextFieldsExample() } }
}
