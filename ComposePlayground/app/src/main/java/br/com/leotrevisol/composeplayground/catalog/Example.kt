package br.com.leotrevisol.composeplayground.catalog

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import br.com.leotrevisol.composeplayground.ui.theme.AdvancedAccent
import br.com.leotrevisol.composeplayground.ui.theme.BasicAccent
import br.com.leotrevisol.composeplayground.ui.theme.IntermediateAccent

/** Nível de dificuldade de um exemplo. */
enum class Level(
    val title: String,
    val description: String,
    val accent: Color
) {
    BASIC(
        title = "Básico",
        description = "Composables, layouts, Modifier, componentes e estado local.",
        accent = BasicAccent
    ),
    INTERMEDIATE(
        title = "Intermediário",
        description = "State hoisting, ViewModel, efeitos, navegação, formulários e tema.",
        accent = IntermediateAccent
    ),
    ADVANCED(
        title = "Avançado",
        description = "Recomposição, animações, Canvas, layouts e modifiers customizados.",
        accent = AdvancedAccent
    )
}

/**
 * Um exemplo do catálogo.
 *
 * @param id       código curto e único (B01, I04, A10...) — também é o argumento da rota
 * @param apis     principais APIs demonstradas (aparecem como "chips" na tela)
 * @param content  o Composable que desenha o exemplo
 */
@Immutable
data class Example(
    val id: String,
    val level: Level,
    val title: String,
    val summary: String,
    val apis: List<String>,
    val content: @Composable () -> Unit
)
