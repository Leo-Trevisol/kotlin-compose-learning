package com.example.newappcompose.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

// O esquema de cores agora usa a paleta do app (antes eram os roxos padrão do template).
// Assim componentes Material (DatePicker, botões, progress) combinam com o resto das telas.
private val LightColorScheme = lightColorScheme(
    primary = BrandBlueDark,
    onPrimary = Color.White,
    secondary = BrandBlue,
    onSecondary = Color.White,
    tertiary = BrandYellow,
    onTertiary = Color.Black
)

private val DarkColorScheme = darkColorScheme(
    primary = BrandBlue,
    onPrimary = Color.White,
    secondary = BrandSkyBlue,
    onSecondary = Color.Black,
    tertiary = BrandYellow,
    onTertiary = Color.Black
)

/**
 * Tema único do app — use em TODAS as Activities:
 *     setContent { NewAppComposeTheme { MinhaTela() } }
 *
 * (O Android Studio tinha gerado uma cópia deste arquivo dentro de cada pacote de
 * Activity — activities/xxx/ui/theme. Elas não eram usadas e foram removidas.)
 */
@Composable
fun NewAppComposeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Cores dinâmicas (Android 12+) desligadas por padrão para manter a identidade visual
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
