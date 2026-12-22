@file:OptIn(ExperimentalLayoutApi::class)

package br.com.leotrevisol.composeplayground.examples.intermediate

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.com.leotrevisol.composeplayground.ui.components.CodeHint
import br.com.leotrevisol.composeplayground.ui.components.DemoSection
import br.com.leotrevisol.composeplayground.ui.components.ExampleColumn
import br.com.leotrevisol.composeplayground.ui.theme.PlaygroundTheme

/*
 * I10 — Tema e Material 3
 *
 * MaterialTheme fornece três coisas para toda a árvore abaixo dele:
 *   • colorScheme → cores por PAPEL (primary, surface, error...), não por nome ("azul")
 *   • typography  → escala de textos (displayLarge ... labelSmall)
 *   • shapes      → cantos (extraSmall ... extraLarge)
 *
 * Regra de ouro: NUNCA use Color(0xFF...) direto na tela. Use
 * MaterialTheme.colorScheme.X — assim o modo escuro e o Material You funcionam de graça.
 *
 * Cada cor "de fundo" tem um par "on" para o conteúdo por cima dela:
 *   primary ↔ onPrimary, surface ↔ onSurface, errorContainer ↔ onErrorContainer...
 *
 * O tema deste app está em ui/theme/Theme.kt (PlaygroundTheme).
 */

@Composable
fun ThemingExample() {
    val systemDark = isSystemInDarkTheme()
    var darkTheme by remember { mutableStateOf(systemDark) }
    var dynamicColor by remember { mutableStateOf(false) }
    val dynamicAvailable = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    // Tudo dentro deste PlaygroundTheme usa as opções escolhidas abaixo.
    PlaygroundTheme(darkTheme = darkTheme, dynamicColor = dynamicColor) {
        Surface(color = MaterialTheme.colorScheme.background) {
            ExampleColumn {
                DemoSection(title = "Opções do tema (só para esta tela)") {
                    ToggleRow("Modo escuro", darkTheme) { darkTheme = it }
                    ToggleRow(
                        label = if (dynamicAvailable) "Cores dinâmicas (Material You)" else "Cores dinâmicas (requer Android 12+)",
                        checked = dynamicColor,
                        enabled = dynamicAvailable
                    ) { dynamicColor = it }
                }

                DemoSection(
                    title = "1. ColorScheme (cores por papel)",
                    description = "Cada bloco mostra a cor de fundo com o texto na cor \"on\" correspondente."
                ) {
                    val scheme = MaterialTheme.colorScheme
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ColorSwatch("primary", scheme.primary, scheme.onPrimary)
                        ColorSwatch("primaryContainer", scheme.primaryContainer, scheme.onPrimaryContainer)
                        ColorSwatch("secondary", scheme.secondary, scheme.onSecondary)
                        ColorSwatch("secondaryContainer", scheme.secondaryContainer, scheme.onSecondaryContainer)
                        ColorSwatch("tertiary", scheme.tertiary, scheme.onTertiary)
                        ColorSwatch("tertiaryContainer", scheme.tertiaryContainer, scheme.onTertiaryContainer)
                        ColorSwatch("error", scheme.error, scheme.onError)
                        ColorSwatch("errorContainer", scheme.errorContainer, scheme.onErrorContainer)
                        ColorSwatch("surface", scheme.surface, scheme.onSurface)
                        ColorSwatch("surfaceVariant", scheme.surfaceVariant, scheme.onSurfaceVariant)
                        ColorSwatch("surfaceContainerHigh", scheme.surfaceContainerHigh, scheme.onSurface)
                        ColorSwatch("inverseSurface", scheme.inverseSurface, scheme.inverseOnSurface)
                    }
                    CodeHint(
                        """
                        Card(colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )) { ... }
                        """
                    )
                }

                DemoSection(title = "2. Typography") {
                    val t = MaterialTheme.typography
                    listOf<Pair<String, TextStyle>>(
                        "displaySmall" to t.displaySmall,
                        "headlineMedium" to t.headlineMedium,
                        "headlineSmall" to t.headlineSmall,
                        "titleLarge" to t.titleLarge,
                        "titleMedium" to t.titleMedium,
                        "bodyLarge" to t.bodyLarge,
                        "bodyMedium" to t.bodyMedium,
                        "labelLarge" to t.labelLarge,
                        "labelSmall" to t.labelSmall
                    ).forEach { (name, style) ->
                        Text(name, style = style, maxLines = 1)
                    }
                }

                DemoSection(title = "3. Shapes") {
                    val s = MaterialTheme.shapes
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ShapeSwatch("XS", s.extraSmall)
                        ShapeSwatch("S", s.small)
                        ShapeSwatch("M", s.medium)
                        ShapeSwatch("L", s.large)
                        ShapeSwatch("XL", s.extraLarge)
                    }
                }

                DemoSection(
                    title = "4. Componentes reagem ao tema",
                    description = "Nenhuma cor abaixo foi escrita à mão — troque o modo escuro e veja."
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = {}) { Text("Button") }
                        FilledTonalButton(onClick = {}) { Text("Tonal") }
                        OutlinedButton(onClick = {}) { Text("Outlined") }
                    }
                    ElevatedCard(Modifier.fillMaxWidth()) {
                        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Favorite, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("Card com tokens do tema", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "onSurfaceVariant para texto secundário",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    var checked by remember { mutableStateOf(true) }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Switch(checked = checked, onCheckedChange = { checked = it })
                        Spacer(Modifier.width(8.dp))
                        Checkbox(checked = checked, onCheckedChange = { checked = it })
                        Slider(value = if (checked) 0.7f else 0.3f, onValueChange = {}, modifier = Modifier.weight(1f))
                    }
                }

                DemoSection(
                    title = "5. Surface e LocalContentColor",
                    description = "Surface define o fundo E a cor do conteúdo. O Text dentro dela herda a cor certa sozinho."
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.tertiary,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Sem `color = ...`: herda onTertiary via LocalContentColor
                        Text("Texto sem cor definida → onTertiary", modifier = Modifier.padding(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, enabled: Boolean = true, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange, enabled = enabled)
    }
}

@Composable
private fun ColorSwatch(name: String, background: Color, content: Color) {
    Box(
        modifier = Modifier
            .size(width = 150.dp, height = 56.dp)
            .background(background, RoundedCornerShape(8.dp))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
            .padding(8.dp),
        contentAlignment = Alignment.BottomStart
    ) {
        Text(name, color = content, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
private fun ShapeSwatch(label: String, shape: Shape) {
    Box(
        modifier = Modifier
            .size(52.dp)
            .background(MaterialTheme.colorScheme.primaryContainer, shape),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = MaterialTheme.colorScheme.onPrimaryContainer)
    }
}

@Preview(showBackground = true, heightDp = 1500)
@Composable
private fun ThemingExamplePreview() {
    PlaygroundTheme { ThemingExample() }
}
