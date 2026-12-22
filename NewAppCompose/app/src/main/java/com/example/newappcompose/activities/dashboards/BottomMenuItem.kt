package com.example.newappcompose.activities.dashboards

import android.widget.Toast
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon // Ícone do Material 3
import androidx.compose.material3.NavigationBar // Barra de navegação inferior (Material 3)
import androidx.compose.material3.NavigationBarItem // Item da barra de navegação
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.* // remember, mutableStateOf, etc
import androidx.compose.ui.Modifier // Modificador para padding, size etc
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext // Para acessar o contexto atual
import androidx.compose.ui.res.painterResource // Para carregar drawable como Painter
import androidx.compose.ui.tooling.preview.Preview // Preview para Compose
import androidx.compose.ui.unit.dp // Unidade de medida dp
import com.example.newappcompose.R // Recursos (drawables)
import com.example.newappcompose.ui.theme.BrandBlueDark
import com.example.newappcompose.ui.theme.BrandYellow

/**
 * Item do menu inferior.
 * Guarda o ID do drawable (e não um Painter): assim a lista pode ser criada fora
 * de um Composable e não precisa ser recriada a cada recomposição.
 */
data class BottomMenuItem(
    val label: String,
    val iconRes: Int
)

// Lista fixa de itens da barra inferior
private val bottomMenuItems = listOf(
    BottomMenuItem(label = "Início", iconRes = R.drawable.ic_house_user),
    BottomMenuItem(label = "Explorar", iconRes = R.drawable.ic_compass),
    BottomMenuItem(label = "Favoritos", iconRes = R.drawable.ic_bookmark),
    BottomMenuItem(label = "Perfil", iconRes = R.drawable.ic_user)
)

// Função principal que exibe a barra inferior
@Composable
fun MyBottomBar() {
    val context = LocalContext.current
    var selectedItem by remember { mutableStateOf(bottomMenuItems.first().label) } // Item selecionado (estado)

    NavigationBar(
        containerColor = BrandBlueDark, // Cor de fundo
        tonalElevation = 3.dp
    ) {
        bottomMenuItems.forEach { item ->
            NavigationBarItem(
                selected = selectedItem == item.label,
                onClick = {
                    selectedItem = item.label
                    // As outras abas ainda não existem: avisamos o usuário
                    if (item != bottomMenuItems.first()) {
                        Toast.makeText(context, "${item.label}: em breve", Toast.LENGTH_SHORT).show()
                    }
                },
                icon = {
                    Icon(
                        painter = painterResource(id = item.iconRes),
                        contentDescription = null, // o label abaixo já descreve o item
                        modifier = Modifier.size(20.dp)
                    )
                },
                label = { Text(item.label) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = BrandYellow,
                    selectedTextColor = BrandYellow,
                    unselectedIconColor = Color.White.copy(alpha = 0.7f),
                    unselectedTextColor = Color.White.copy(alpha = 0.7f),
                    indicatorColor = Color.White.copy(alpha = 0.15f)
                )
            )
        }
    }
}

@Preview
@Composable
private fun MyBottomBarPreview() {
    MyBottomBar()
}
