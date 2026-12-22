// Pacote onde o arquivo está localizado
package com.example.newappcompose.activities.dashboards

// Importações necessárias para composições e elementos da UI
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.newappcompose.R
import com.example.newappcompose.ui.theme.BrandBlue
import com.example.newappcompose.ui.theme.BrandYellow

/**
 * Menu suspenso (combo box) CONTROLADO.
 *
 * Mudanças em relação à versão anterior:
 *  • O item selecionado agora vem de fora (`selectedItem`) — antes o componente guardava
 *    o próprio estado, e a tela tinha valores padrão ("Los Angeles") que NÃO apareciam
 *    no campo (ele mostrava "Selecione a partida" mesmo com algo escolhido).
 *  • `loadingIcon: Any` virou `icon: Painter` (tipo correto, sem cast).
 *  • O spinner de carregamento substitui o campo, em vez de aparecer embaixo dele.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropDownList(
    items: List<String>,                // Lista de opções para o menu suspenso
    selectedItem: String?,              // Item selecionado (null = nada escolhido ainda)
    icon: Painter,                      // Ícone mostrado à esquerda do campo de texto
    hint: String,                       // Texto exibido quando nada foi escolhido
    onItemSelected: (String) -> Unit,   // Callback chamado ao selecionar um item
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,         // Mostra um indicador de carregamento no lugar do campo
    iconTint: Color? = BrandYellow      // Cor opcional do ícone
) {
    var expanded by remember { mutableStateOf(false) } // Controla se o menu está aberto

    if (isLoading) {
        Box(
            modifier = modifier
                .padding(top = 8.dp)
                .fillMaxWidth()
                .height(56.dp)
                .background(BrandBlue, RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = Color.White)
        }
        return
    }

    // Container do menu suspenso
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
        modifier = modifier
    ) {
        // Campo somente leitura que exibe o item selecionado
        OutlinedTextField(
            value = selectedItem ?: "",
            onValueChange = {},
            readOnly = true,
            modifier = Modifier
                .padding(top = 8.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(BrandBlue)
                .menuAnchor(), // Âncora do menu suspenso (posiciona o menu logo abaixo do campo)
            placeholder = {
                Text(
                    text = hint,
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            leadingIcon = {
                Image(
                    painter = icon,
                    contentDescription = null,
                    colorFilter = iconTint?.let { ColorFilter.tint(it) }
                )
            },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            textStyle = TextStyle(color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedTrailingIconColor = Color.White,
                unfocusedTrailingIconColor = Color.White
            )
        )

        // Menu com as opções
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false } // Fecha ao clicar fora
        ) {
            items.forEach { item ->
                DropdownMenuItem(
                    text = { Text(text = item, fontWeight = FontWeight.Bold, fontSize = 16.sp) },
                    onClick = {
                        expanded = false      // Fecha o menu
                        onItemSelected(item)  // Avisa quem chamou
                    }
                )
            }
        }
    }
}

// Preview com e sem item selecionado
@Preview(showBackground = true)
@Composable
private fun DropDownListPreview() {
    DropDownList(
        items = listOf("New York", "Los Angeles"),
        selectedItem = null,
        icon = painterResource(id = R.drawable.ic_airplane),
        hint = "Selecione a partida",
        onItemSelected = {}
    )
}

@Preview(showBackground = true)
@Composable
private fun DropDownListSelectedPreview() {
    DropDownList(
        items = listOf("New York", "Los Angeles"),
        selectedItem = "New York",
        icon = painterResource(id = R.drawable.ic_airplane),
        hint = "Selecione a partida",
        onItemSelected = {}
    )
}
