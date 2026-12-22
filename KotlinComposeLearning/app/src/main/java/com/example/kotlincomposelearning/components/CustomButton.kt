package com.example.kotlincomposelearning.components

import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import com.example.kotlincomposelearning.ui.theme.AppBlue

/**
 * Botão padrão do app (azul com texto branco).
 * Centralizar o estilo aqui evita repetir as cores em cada tela.
 */
@Composable
fun CustomButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = AppBlue,
            contentColor = Color.White
        )
    ) {
        Text(text = text)
    }
}

@Preview
@Composable
private fun CustomButtonPreview() {
    CustomButton(text = "Salvar tarefa", onClick = {})
}
