package com.example.kotlincomposelearning.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

/**
 * Campo de texto padrão do app.
 *
 * Correções em relação à versão anterior:
 *  • o arquivo não tinha `package`, então o componente ficava no pacote raiz;
 *  • `modifier`, `maxLines` e `keyboardType` eram obrigatórios — agora têm valores padrão;
 *  • o preview estava comentado — agora funciona;
 *  • ganhou suporte a erro (isError + texto de apoio).
 */
@Composable
fun TextBox(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    maxLines: Int = 1,
    keyboardType: KeyboardType = KeyboardType.Text,
    errorMessage: String? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        label = { Text(text = label) },
        maxLines = maxLines,
        singleLine = maxLines == 1,
        isError = errorMessage != null,
        supportingText = if (errorMessage != null) {
            { Text(errorMessage) }
        } else null,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            errorContainerColor = Color.White,
            cursorColor = Color(0xFF03A9F4),
            focusedIndicatorColor = Color(0xFF03A9F4),  // Borda ao focar
            unfocusedIndicatorColor = Color.Gray,
            focusedLabelColor = Color(0xFF03A9F4),
            unfocusedLabelColor = Color.Gray,
            disabledContainerColor = Color.LightGray,
            disabledIndicatorColor = Color.LightGray,
            disabledLabelColor = Color.DarkGray
        ),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType)
    )
}

@Preview(showBackground = true)
@Composable
private fun TextBoxPreview() {
    MaterialTheme {
        TextBox(
            value = "Estudar Compose",
            onValueChange = { },
            label = "Título da tarefa",
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun TextBoxErrorPreview() {
    MaterialTheme {
        TextBox(
            value = "",
            onValueChange = { },
            label = "Título da tarefa",
            errorMessage = "Informe um título",
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        )
    }
}
