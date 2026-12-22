package br.com.leotrevisol.composeplayground.examples.intermediate

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.com.leotrevisol.composeplayground.ui.components.ExampleColumn
import br.com.leotrevisol.composeplayground.ui.theme.PlaygroundTheme

/*
 * I07 — Formulário com validação
 *
 * Boas práticas mostradas aqui:
 *  • Estado do formulário numa classe (SignUpFormState) com as regras de validação.
 *  • Erro só aparece depois que o usuário mexeu no campo ("touched") ou tentou enviar —
 *    ninguém gosta de abrir uma tela já cheia de vermelho.
 *  • supportingText explica o erro; isError pinta o campo.
 *  • ImeAction.Next leva ao próximo campo; Done no último fecha o teclado.
 *  • Botão de enviar só habilita quando tudo é válido.
 *
 * Em um app real, essa classe poderia virar parte do UiState de um ViewModel.
 */

private enum class Field { NAME, EMAIL, PASSWORD, CONFIRM }

private enum class PasswordStrength(val label: String, val progress: Float, val color: Color) {
    WEAK("Fraca", 0.33f, Color(0xFFD32F2F)),
    MEDIUM("Média", 0.66f, Color(0xFFF9A825)),
    STRONG("Forte", 1f, Color(0xFF2E7D32))
}

@Stable
private class SignUpFormState {
    var name by mutableStateOf("")
    var email by mutableStateOf("")
    var password by mutableStateOf("")
    var confirm by mutableStateOf("")
    var acceptedTerms by mutableStateOf(false)
    var submitAttempted by mutableStateOf(false)
    private val touched = mutableStateMapOf<Field, Boolean>()

    fun touch(field: Field) { touched[field] = true }
    private fun shouldShow(field: Field) = submitAttempted || touched[field] == true

    // ---------- Regras (retornam a mensagem de erro, ou null se válido)
    private fun nameRule(): String? = when {
        name.isBlank() -> "Informe seu nome"
        name.trim().length < 3 -> "Nome muito curto"
        else -> null
    }

    private fun emailRule(): String? = when {
        email.isBlank() -> "Informe seu e-mail"
        !EMAIL_REGEX.matches(email) -> "E-mail inválido"
        else -> null
    }

    private fun passwordRule(): String? = when {
        password.length < 8 -> "Mínimo de 8 caracteres"
        password.none { it.isDigit() } -> "Inclua pelo menos um número"
        else -> null
    }

    private fun confirmRule(): String? = if (confirm != password) "As senhas não conferem" else null

    // ---------- O que a UI lê
    val nameError get() = nameRule()?.takeIf { shouldShow(Field.NAME) }
    val emailError get() = emailRule()?.takeIf { shouldShow(Field.EMAIL) }
    val passwordError get() = passwordRule()?.takeIf { shouldShow(Field.PASSWORD) }
    val confirmError get() = confirmRule()?.takeIf { shouldShow(Field.CONFIRM) }

    val strength: PasswordStrength
        get() {
            var score = 0
            if (password.length >= 8) score++
            if (password.any { it.isDigit() } && password.any { it.isLetter() }) score++
            if (password.any { it.isUpperCase() } && password.any { !it.isLetterOrDigit() }) score++
            return when (score) {
                0, 1 -> PasswordStrength.WEAK
                2 -> PasswordStrength.MEDIUM
                else -> PasswordStrength.STRONG
            }
        }

    val isValid: Boolean
        get() = nameRule() == null && emailRule() == null && passwordRule() == null &&
            confirmRule() == null && acceptedTerms

    fun reset() {
        name = ""; email = ""; password = ""; confirm = ""
        acceptedTerms = false; submitAttempted = false
        touched.clear()
    }

    companion object {
        private val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    }
}

@Composable
fun FormValidationExample() {
    val form = remember { SignUpFormState() }
    val focusManager = LocalFocusManager.current
    var showPassword by remember { mutableStateOf(false) }
    var successName by remember { mutableStateOf<String?>(null) }

    ExampleColumn {
        Text("Criar conta", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Os erros só aparecem quando você sai de um campo ou tenta enviar.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        FormField(
            value = form.name,
            onValueChange = { form.name = it },
            label = "Nome completo",
            error = form.nameError,
            onTouched = { form.touch(Field.NAME) },
            onImeAction = { focusManager.moveFocus(FocusDirection.Down) },
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next)
        )
        FormField(
            value = form.email,
            onValueChange = { form.email = it.trim() },
            label = "E-mail",
            error = form.emailError,
            onTouched = { form.touch(Field.EMAIL) },
            onImeAction = { focusManager.moveFocus(FocusDirection.Down) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next)
        )
        FormField(
            value = form.password,
            onValueChange = { form.password = it },
            label = "Senha",
            error = form.passwordError,
            onTouched = { form.touch(Field.PASSWORD) },
            onImeAction = { focusManager.moveFocus(FocusDirection.Down) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Next),
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            trailing = {
                TextButton(onClick = { showPassword = !showPassword }) { Text(if (showPassword) "Ocultar" else "Mostrar") }
            }
        )
        if (form.password.isNotEmpty()) {
            PasswordStrengthMeter(form.strength)
        }
        FormField(
            value = form.confirm,
            onValueChange = { form.confirm = it },
            label = "Confirmar senha",
            error = form.confirmError,
            onTouched = { form.touch(Field.CONFIRM) },
            onImeAction = { focusManager.clearFocus() },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
            visualTransformation = PasswordVisualTransformation()
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(value = form.acceptedTerms, role = Role.Checkbox, onValueChange = { form.acceptedTerms = it }),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(checked = form.acceptedTerms, onCheckedChange = null)
            Spacer(Modifier.width(8.dp))
            Text("Li e aceito os termos de uso")
        }
        if (form.submitAttempted && !form.acceptedTerms) {
            Text("Você precisa aceitar os termos", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }

        Button(
            onClick = {
                form.submitAttempted = true
                if (form.isValid) {
                    focusManager.clearFocus()
                    successName = form.name.trim()
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Cadastrar") }

        Text(
            if (form.isValid) "✅ Tudo certo, pode enviar." else "Preencha todos os campos corretamente.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    successName?.let { name ->
        AlertDialog(
            onDismissRequest = { successName = null },
            icon = { Icon(Icons.Filled.CheckCircle, contentDescription = null) },
            title = { Text("Conta criada!") },
            text = { Text("Bem-vindo(a), $name. (Nada foi enviado de verdade — é só um exemplo.)") },
            confirmButton = {
                TextButton(onClick = { successName = null; form.reset() }) { Text("Fechar") }
            }
        )
    }
}

@Composable
private fun FormField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    error: String?,
    onTouched: () -> Unit,
    onImeAction: () -> Unit,
    keyboardOptions: KeyboardOptions,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailing: (@Composable () -> Unit)? = null
) {
    // Marca o campo como "tocado" quando ele PERDE o foco depois de ter sido focado.
    var hadFocus by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        isError = error != null,
        supportingText = if (error != null) {
            { Text(error) }
        } else null,
        singleLine = true,
        keyboardOptions = keyboardOptions,
        keyboardActions = KeyboardActions(onNext = { onImeAction() }, onDone = { onImeAction() }),
        visualTransformation = visualTransformation,
        trailingIcon = trailing,
        modifier = Modifier
            .fillMaxWidth()
            .onFocusChanged { focusState ->
                if (focusState.isFocused) {
                    hadFocus = true
                } else if (hadFocus) {
                    onTouched()
                }
            }
    )
}

@Composable
private fun PasswordStrengthMeter(strength: PasswordStrength) {
    // A cor anima suavemente ao trocar de nível
    val color by animateColorAsState(strength.color, label = "strengthColor")
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        LinearProgressIndicator(
            progress = { strength.progress },
            color = color,
            modifier = Modifier.fillMaxWidth()
        )
        Text("Força da senha: ${strength.label}", color = color, style = MaterialTheme.typography.labelMedium)
    }
}

@Preview(showBackground = true, heightDp = 1000)
@Composable
private fun FormValidationExamplePreview() {
    PlaygroundTheme { Surface { FormValidationExample() } }
}
