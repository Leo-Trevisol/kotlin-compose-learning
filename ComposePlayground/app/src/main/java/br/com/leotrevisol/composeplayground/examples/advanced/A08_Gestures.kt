@file:OptIn(ExperimentalMaterial3Api::class)

package br.com.leotrevisol.composeplayground.examples.advanced

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import br.com.leotrevisol.composeplayground.ui.components.CodeHint
import br.com.leotrevisol.composeplayground.ui.components.DemoSection
import br.com.leotrevisol.composeplayground.ui.components.ExampleColumn
import br.com.leotrevisol.composeplayground.ui.components.InfoPill
import br.com.leotrevisol.composeplayground.ui.theme.PlaygroundTheme
import kotlin.math.roundToInt

/*
 * A08 — Gestos
 *
 * Alto nível (prefira quando servir):
 *   clickable, toggleable, selectable, draggable, scrollable, transformable, SwipeToDismissBox
 *
 * Baixo nível (controle total):
 *   Modifier.pointerInput(chave) {
 *       detectTapGestures(onTap, onDoubleTap, onLongPress, onPress)
 *       detectDragGestures { change, dragAmount -> ... }
 *       detectTransformGestures { centroid, pan, zoom, rotation -> ... }
 *   }
 *
 * Dica: chame change.consume() quando tratar o gesto, para que pais roláveis
 * (como esta tela) não "roubem" o movimento.
 */

private data class Mail(val id: Int, val from: String, val subject: String)

@Composable
fun GesturesExample() {
    ExampleColumn {
        DemoSection(
            title = "1. Toque, duplo toque e toque longo",
            description = "detectTapGestures diferencia os três (e onPress para \"apertou\")."
        ) {
            TapDemo()
        }

        DemoSection(
            title = "2. Arrastar (com limites)",
            description = "detectDragGestures acumula o deslocamento; coerceIn mantém a bolinha dentro da área."
        ) {
            DragDemo()
            CodeHint(
                """
                Modifier
                    .offset { IntOffset(offset.x.roundToInt(), offset.y.roundToInt()) }
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            offset += dragAmount
                        }
                    }
                """
            )
        }

        DemoSection(
            title = "3. Pinça: zoom, rotação e mover",
            description = "Use DOIS dedos no quadrado. transformable entrega zoom, pan e rotação de uma vez."
        ) {
            TransformDemo()
        }

        DemoSection(
            title = "4. Arrastar para excluir",
            description = "SwipeToDismissBox do Material 3. Deslize um e-mail da direita para a esquerda."
        ) {
            SwipeToDeleteDemo()
        }
    }
}

@Composable
private fun TapDemo() {
    var lastGesture by remember { mutableStateOf("nenhum") }
    var pressed by remember { mutableStateOf(false) }
    val color by animateColorAsState(
        if (pressed) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primaryContainer,
        label = "tapColor"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp)
            .background(color, RoundedCornerShape(12.dp))
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        pressed = true
                        tryAwaitRelease() // suspende até soltar
                        pressed = false
                    },
                    onTap = { lastGesture = "toque em (${it.x.roundToInt()}, ${it.y.roundToInt()})" },
                    onDoubleTap = { lastGesture = "duplo toque ✌️" },
                    onLongPress = { lastGesture = "toque longo ⏳" }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Text("Toque aqui")
    }
    InfoPill("Último gesto: $lastGesture")
}

@Composable
private fun DragDemo() {
    var offset by remember { mutableStateOf(Offset.Zero) }
    var areaSize by remember { mutableStateOf(IntSize.Zero) }
    val ballSizeDp = 56.dp

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .background(MaterialTheme.colorScheme.surfaceContainerHighest, RoundedCornerShape(12.dp))
            .clipToBounds()
            .onSizeChanged { areaSize = it }
    ) {
        Box(
            modifier = Modifier
                .offset { IntOffset(offset.x.roundToInt(), offset.y.roundToInt()) }
                .size(ballSizeDp)
                .background(MaterialTheme.colorScheme.primary, CircleShape)
                .pointerInput(areaSize) {
                    val ballPx = ballSizeDp.toPx()
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        val newOffset = offset + dragAmount
                        offset = Offset(
                            x = newOffset.x.coerceIn(0f, (areaSize.width - ballPx).coerceAtLeast(0f)),
                            y = newOffset.y.coerceIn(0f, (areaSize.height - ballPx).coerceAtLeast(0f))
                        )
                    }
                }
        )
    }
    InfoPill("x = ${offset.x.roundToInt()}px, y = ${offset.y.roundToInt()}px")
}

@Composable
private fun TransformDemo() {
    var scale by remember { mutableFloatStateOf(1f) }
    var rotation by remember { mutableFloatStateOf(0f) }
    var pan by remember { mutableStateOf(Offset.Zero) }
    val state = rememberTransformableState { zoomChange, panChange, rotationChange ->
        scale = (scale * zoomChange).coerceIn(0.5f, 3f)
        rotation += rotationChange
        pan += panChange
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(240.dp)
            .background(MaterialTheme.colorScheme.surfaceContainerHighest, RoundedCornerShape(12.dp))
            .clipToBounds(),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    rotationZ = rotation
                    translationX = pan.x
                    translationY = pan.y
                }
                .transformable(state = state)
                .size(110.dp)
                .background(MaterialTheme.colorScheme.tertiary, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text("🖐️", style = MaterialTheme.typography.headlineSmall)
        }
    }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        InfoPill("zoom ${"%.1f".format(scale)}x • ${rotation.roundToInt()}°")
        TextButton(onClick = { scale = 1f; rotation = 0f; pan = Offset.Zero }) { Text("Resetar") }
    }
}

@Composable
private fun SwipeToDeleteDemo() {
    val mails = remember {
        mutableStateListOf(
            Mail(1, "Ana", "Reunião às 15h"),
            Mail(2, "GitHub", "Seu PR foi aprovado ✅"),
            Mail(3, "Faculdade", "Entrega do TCC"),
            Mail(4, "Bruno", "Bora jogar hoje?")
        )
    }

    if (mails.isEmpty()) {
        Text("Caixa de entrada vazia 🎉")
        TextButton(onClick = {
            mails.addAll(listOf(Mail(5, "Ana", "Reunião às 15h"), Mail(6, "GitHub", "Novo issue aberto")))
        }) { Text("Recarregar") }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        mails.forEach { mail ->
            // key(mail.id) garante que o estado do swipe pertença a ESTE e-mail
            key(mail.id) {
                SwipeableMail(mail = mail, onDelete = { mails.remove(mail) })
            }
        }
    }
}

@Composable
private fun SwipeableMail(mail: Mail, onDelete: () -> Unit) {
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) {
                onDelete()
                true
            } else {
                false
            }
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false,
        backgroundContent = {
            val color by animateColorAsState(
                if (dismissState.targetValue == SwipeToDismissBoxValue.EndToStart) MaterialTheme.colorScheme.error
                else Color.Transparent,
                label = "swipeBg"
            )
            Box(
                Modifier
                    .fillMaxSize()
                    .background(color, RoundedCornerShape(12.dp))
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Icon(Icons.Filled.Delete, contentDescription = "Excluir", tint = MaterialTheme.colorScheme.onError)
            }
        }
    ) {
        ListItem(
            headlineContent = { Text(mail.subject) },
            supportingContent = { Text("De: ${mail.from}") },
            leadingContent = { Icon(Icons.Filled.Email, contentDescription = null) },
            colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
            modifier = Modifier.clip(RoundedCornerShape(12.dp))
        )
    }
}

@Preview(showBackground = true, heightDp = 1400)
@Composable
private fun GesturesExamplePreview() {
    PlaygroundTheme { Surface { GesturesExample() } }
}
