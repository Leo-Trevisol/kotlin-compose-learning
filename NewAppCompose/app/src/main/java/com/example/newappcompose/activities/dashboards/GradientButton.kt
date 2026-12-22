package com.example.newappcompose.activities.dashboards

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.newappcompose.ui.theme.BrandBlue
import com.example.newappcompose.ui.theme.BrandBlueDark

/**
 * Botão com fundo em gradiente.
 *
 * Mudanças: recebe `modifier` (padrão do Compose — quem usa decide margens/tamanho)
 * e `enabled`; o antigo parâmetro `padding: Int` foi substituído pelo modifier.
 */
@Composable
fun GradientButton(
    onClick: () -> Unit, // Ação ao clicar
    text: String, // Texto do botão
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(size = 16.dp),
        contentPadding = PaddingValues(0.dp), // o Box interno cuida do espaçamento
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent
        )
    ) {
        Box( // Container interno com gradiente
            modifier = Modifier
                .fillMaxWidth()
                .alpha(if (enabled) 1f else 0.6f) // visual "apagado" quando desabilitado
                .background(
                    brush = Brush.linearGradient(colors = listOf(BrandBlueDark, BrandBlue)),
                    shape = RoundedCornerShape(size = 50.dp)
                )
                .padding(vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        }
    }
}

@Preview
@Composable
private fun GradientButtonPreview() {
    GradientButton(onClick = {}, text = "Pesquisar")
}
