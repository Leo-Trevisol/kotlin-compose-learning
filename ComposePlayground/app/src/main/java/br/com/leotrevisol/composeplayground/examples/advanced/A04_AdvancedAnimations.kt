package br.com.leotrevisol.composeplayground.examples.advanced

import androidx.compose.animation.animateColor
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import br.com.leotrevisol.composeplayground.ui.components.CodeHint
import br.com.leotrevisol.composeplayground.ui.components.DemoSection
import br.com.leotrevisol.composeplayground.ui.components.ExampleColumn
import br.com.leotrevisol.composeplayground.ui.theme.PlaygroundTheme
import kotlin.math.roundToInt

/*
 * A04 — Animações avançadas
 *
 * updateTransition(estado)
 *   → anima VÁRIAS propriedades a partir de UM estado, todas sincronizadas.
 *     Ideal quando a UI tem "modos" (fechado/aberto, selecionado/normal).
 *
 * rememberInfiniteTransition()
 *   → animações que repetem para sempre (pulso, loading, brilho).
 *
 * Animatable(valorInicial)
 *   → controle total via coroutines: animateTo, snapTo, sequências, interromper.
 *     Use dentro de LaunchedEffect ou a partir de um evento com scope.launch.
 */

private enum class CardState { Collapsed, Expanded }

@Composable
fun AdvancedAnimationsExample() {
    ExampleColumn {
        DemoSection(
            title = "1. updateTransition: várias propriedades, um estado",
            description = "Tamanho, cor, cantos e borda mudam juntos quando o estado troca."
        ) {
            TransitionDemo()
            CodeHint(
                """
                val transition = updateTransition(state, label = "card")
                val height by transition.animateDp(label = "height") { s ->
                    if (s == Expanded) 160.dp else 72.dp
                }
                val color by transition.animateColor(label = "color") { s -> ... }
                """
            )
        }

        DemoSection(
            title = "2. rememberInfiniteTransition",
            description = "Pulso de um coração e um loader que gira — sem nenhum estado de controle."
        ) {
            InfiniteDemo()
        }

        DemoSection(
            title = "3. Animatable: efeito \"tremer\" na senha errada",
            description = "A senha correta é 1234. Erre para ver a sequência de animações."
        ) {
            ShakeDemo()
            CodeHint(
                """
                val offsetX = remember { Animatable(0f) }
                LaunchedEffect(erros) {
                    repeat(4) { i -> offsetX.animateTo(if (i % 2 == 0) 24f else -24f, tween(50)) }
                    offsetX.animateTo(0f, spring())
                }
                Modifier.offset { IntOffset(offsetX.value.roundToInt(), 0) }
                """
            )
        }
    }
}

@Composable
private fun TransitionDemo() {
    var state by remember { mutableStateOf(CardState.Collapsed) }
    val transition = updateTransition(targetState = state, label = "cardTransition")

    val height by transition.animateDp(label = "height") { s ->
        if (s == CardState.Expanded) 160.dp else 72.dp
    }
    val corner by transition.animateDp(label = "corner") { s ->
        if (s == CardState.Expanded) 32.dp else 12.dp
    }
    val borderWidth by transition.animateDp(label = "border") { s ->
        if (s == CardState.Expanded) 4.dp else 0.dp
    }
    val color by transition.animateColor(
        transitionSpec = { tween(durationMillis = 400) },
        label = "color"
    ) { s ->
        if (s == CardState.Expanded) MaterialTheme.colorScheme.tertiaryContainer
        else MaterialTheme.colorScheme.primaryContainer
    }
    val textAlpha by transition.animateFloat(label = "alpha") { s ->
        if (s == CardState.Expanded) 1f else 0f
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .background(color, RoundedCornerShape(corner))
            .border(borderWidth, MaterialTheme.colorScheme.tertiary, RoundedCornerShape(corner))
            .padding(16.dp)
    ) {
        Text("Estado: $state", style = MaterialTheme.typography.titleMedium)
        Text(
            "Este texto só aparece expandido (alpha animado pela mesma transição).",
            modifier = Modifier
                .align(Alignment.BottomStart)
                .alpha(textAlpha)
        )
    }
    Button(onClick = {
        state = if (state == CardState.Collapsed) CardState.Expanded else CardState.Collapsed
    }) { Text("Alternar estado") }
}

@Composable
private fun InfiniteDemo() {
    val infinite = rememberInfiniteTransition(label = "infinite")

    val heartScale by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(tween(600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "heartScale"
    )
    val rotation by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(1200, easing = LinearEasing)),
        label = "rotation"
    )
    val glowAlpha by infinite.animateFloat(
        initialValue = 0.2f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "glow"
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Filled.Favorite,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier
                .size(48.dp)
                .scale(heartScale)
        )
        Box(
            Modifier
                .size(48.dp)
                .rotate(rotation)
                .border(5.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
        )
        Box(
            Modifier
                .size(48.dp)
                .alpha(glowAlpha)
                .background(MaterialTheme.colorScheme.tertiary, CircleShape)
        )
    }
}

@Composable
private fun ShakeDemo() {
    var pin by remember { mutableStateOf("") }
    var errors by remember { mutableIntStateOf(0) }
    var unlocked by remember { mutableStateOf(false) }
    val offsetX = remember { Animatable(0f) }

    // Cada erro incrementa `errors` → relança o efeito → toca a sequência
    LaunchedEffect(errors) {
        if (errors == 0) return@LaunchedEffect
        repeat(4) { i -> offsetX.animateTo(if (i % 2 == 0) 24f else -24f, tween(durationMillis = 50)) }
        offsetX.animateTo(0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
    }

    OutlinedTextField(
        value = pin,
        onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) pin = it },
        label = { Text("PIN") },
        leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
        isError = errors > 0 && !unlocked,
        singleLine = true,
        textStyle = LocalTextStyle.current.copy(fontFamily = FontFamily.Monospace),
        modifier = Modifier
            .fillMaxWidth()
            .offset { IntOffset(offsetX.value.roundToInt(), 0) } // lido na fase de layout
    )
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Button(onClick = {
            if (pin == "1234") unlocked = true else { errors++; pin = "" }
        }) { Text("Desbloquear") }
        TextButton(onClick = { unlocked = false; errors = 0; pin = "" }) { Text("Reiniciar") }
    }
    Text(
        when {
            unlocked -> "🔓 Desbloqueado!"
            errors > 0 -> "Erros: $errors"
            else -> "Digite 4 números."
        }
    )
}

@Preview(showBackground = true, heightDp = 1200)
@Composable
private fun AdvancedAnimationsExamplePreview() {
    PlaygroundTheme { Surface { AdvancedAnimationsExample() } }
}
