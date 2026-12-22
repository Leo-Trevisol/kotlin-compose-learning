package com.example.kotlincomposelearning

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.kotlincomposelearning.navigation.AppNavigation
import com.example.kotlincomposelearning.ui.theme.KotlinComposeLearningTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Ativa o modo "Edge-to-Edge", permitindo que o conteúdo do app ocupe toda a tela,
        // inclusive atrás da barra de status e da navegação. O Scaffold de cada tela
        // aplica os espaçamentos (innerPadding) para nada ficar escondido.
        enableEdgeToEdge()

        // Bloco onde se define toda a interface do app usando apenas Compose (Kotlin puro, sem XML).
        setContent {
            // O tema já existia em ui/theme, mas não era aplicado. Agora todo o app usa ele.
            // dynamicColor = false mantém as cores próprias do app (azul) em vez das do papel de parede.
            KotlinComposeLearningTheme(dynamicColor = false) {
                // Navegação separada em navigation/AppNavigation.kt
                AppNavigation()
            }
        }
    }
}
