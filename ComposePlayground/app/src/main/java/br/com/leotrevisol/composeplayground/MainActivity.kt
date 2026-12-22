package br.com.leotrevisol.composeplayground

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import br.com.leotrevisol.composeplayground.navigation.AppNavHost
import br.com.leotrevisol.composeplayground.ui.theme.PlaygroundTheme

/**
 * Única Activity do app (arquitetura "single activity").
 *
 * - enableEdgeToEdge(): o app desenha atrás das barras do sistema; o Scaffold
 *   de cada tela cuida dos espaçamentos (insets).
 * - setContent { }: ponto de entrada do Compose — daqui para baixo é tudo Kotlin.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PlaygroundTheme {
                AppNavHost()
            }
        }
    }
}
