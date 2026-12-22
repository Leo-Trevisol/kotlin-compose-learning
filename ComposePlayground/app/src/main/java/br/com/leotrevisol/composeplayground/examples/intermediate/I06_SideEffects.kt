@file:OptIn(ExperimentalLayoutApi::class)

package br.com.leotrevisol.composeplayground.examples.intermediate

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import br.com.leotrevisol.composeplayground.ui.components.CodeHint
import br.com.leotrevisol.composeplayground.ui.components.DemoSection
import br.com.leotrevisol.composeplayground.ui.components.ExampleColumn
import br.com.leotrevisol.composeplayground.ui.components.InfoPill
import br.com.leotrevisol.composeplayground.ui.theme.PlaygroundTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/*
 * I06 — Efeitos colaterais (side effects)
 *
 * Um Composable deve ser "puro": só desenha a partir do estado e pode rodar
 * muitas vezes, em qualquer ordem. Qualquer coisa que AFETE O MUNDO FORA dele
 * (timer, chamada de rede, log, listener, snackbar...) precisa de uma API de efeito:
 *
 *  LaunchedEffect(chave)     → roda uma coroutine quando entra na tela / a chave muda.
 *                               Cancela sozinha quando sai ou a chave muda.
 *  rememberCoroutineScope()  → escopo para lançar coroutines a partir de EVENTOS (onClick).
 *  rememberUpdatedState(x)   → dentro de um efeito longo, sempre lê o valor MAIS RECENTE de x.
 *  DisposableEffect(chave)   → registra algo e OBRIGA a limpar em onDispose { }.
 *  SideEffect { }            → roda após TODA recomposição bem-sucedida (sincroniza com código não-Compose).
 */

@Composable
fun SideEffectsExample() {
    val snackbarHostState = remember { SnackbarHostState() }

    Box(Modifier.fillMaxSize()) {
        ExampleColumn {
            DemoSection(
                title = "1. LaunchedEffect: cronômetro",
                description = "O efeito tem `running` como chave: ao mudar, a coroutine antiga é cancelada " +
                    "e uma nova começa. Sair da tela também cancela."
            ) {
                StopwatchDemo()
                CodeHint(
                    """
                    LaunchedEffect(running) {
                        if (running) {
                            while (true) {
                                delay(100)
                                elapsed += 100
                            }
                        }
                    }
                    """
                )
            }

            DemoSection(
                title = "2. rememberCoroutineScope: coroutine a partir de um clique",
                description = "onClick não é composable, então não pode usar LaunchedEffect. " +
                    "Use um escopo lembrado — ele é cancelado quando o Composable sai da tela."
            ) {
                val scope = rememberCoroutineScope()
                Button(onClick = {
                    scope.launch {
                        val result = snackbarHostState.showSnackbar("Olá do rememberCoroutineScope!", actionLabel = "OK")
                        if (result == SnackbarResult.ActionPerformed) {
                            snackbarHostState.showSnackbar("Você tocou em OK 👍")
                        }
                    }
                }) { Text("Mostrar Snackbar") }
                CodeHint(
                    """
                    val scope = rememberCoroutineScope()
                    Button(onClick = { scope.launch { snackbarHostState.showSnackbar("Oi") } })
                    """
                )
            }

            DemoSection(
                title = "3. rememberUpdatedState: valor mais recente",
                description = "Toque em Iniciar e TROQUE a cor em menos de 3 segundos. " +
                    "O efeito \"correto\" usa a cor atual; o \"errado\" ficou preso à cor do início."
            ) {
                UpdatedStateDemo()
            }

            DemoSection(
                title = "4. DisposableEffect: observando o ciclo de vida",
                description = "Registra um observer e remove em onDispose. " +
                    "Aperte o botão Home e volte ao app para ver os eventos."
            ) {
                LifecycleLogDemo()
                CodeHint(
                    """
                    DisposableEffect(lifecycleOwner) {
                        val observer = LifecycleEventObserver { _, event -> log += event }
                        lifecycleOwner.lifecycle.addObserver(observer)
                        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
                    }
                    """
                )
            }

            DemoSection(
                title = "5. SideEffect: após cada recomposição",
                description = "Sincroniza o estado do Compose com um objeto que não é do Compose " +
                    "(ex.: SDK de analytics). Aqui, um \"analytics\" falso conta as telas exibidas."
            ) {
                SideEffectDemo()
            }
        }

        SnackbarHost(snackbarHostState, Modifier.align(Alignment.BottomCenter))
    }
}

// --------------------------------------------------------------------- Demos

@Composable
private fun StopwatchDemo() {
    var running by remember { mutableStateOf(false) }
    var elapsed by remember { mutableLongStateOf(0L) }

    LaunchedEffect(running) {
        if (running) {
            while (true) {
                delay(100)
                elapsed += 100
            }
        }
    }

    Text(
        text = "%02d:%02d.%d".format(elapsed / 60_000, (elapsed / 1000) % 60, (elapsed / 100) % 10),
        style = MaterialTheme.typography.headlineSmall,
        fontFamily = FontFamily.Monospace
    )
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = { running = !running }) { Text(if (running) "Pausar" else "Iniciar") }
        OutlinedButton(onClick = { running = false; elapsed = 0 }) { Text("Zerar") }
    }
}

@Composable
private fun UpdatedStateDemo() {
    val colors = listOf("Vermelho", "Verde", "Azul")
    var selected by remember { mutableStateOf(colors.first()) }
    var runId by remember { mutableIntStateOf(0) }
    var correctResult by remember { mutableStateOf("-") }
    var wrongResult by remember { mutableStateOf("-") }

    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        colors.forEach { color ->
            FilterChip(selected = color == selected, onClick = { selected = color }, label = { Text(color) })
        }
    }
    Button(onClick = { correctResult = "aguardando..."; wrongResult = "aguardando..."; runId++ }) {
        Text("Iniciar (3s)")
    }

    if (runId > 0) {
        DelayedReport(
            runId = runId,
            color = selected,
            onCorrect = { correctResult = it },
            onWrong = { wrongResult = it }
        )
    }

    InfoPill("✅ com rememberUpdatedState: $correctResult")
    InfoPill("❌ sem rememberUpdatedState: $wrongResult")
}

@Composable
private fun DelayedReport(
    runId: Int,
    color: String,
    onCorrect: (String) -> Unit,
    onWrong: (String) -> Unit
) {
    // Sempre aponta para o valor mais recente de `color`, mesmo dentro do efeito.
    val currentColor by rememberUpdatedState(color)

    LaunchedEffect(runId) {
        // `color` aqui é capturado UMA vez, quando o efeito começa.
        val colorAtStart = color
        delay(3_000)
        onCorrect(currentColor) // lê o valor atual
        onWrong(colorAtStart)   // valor "congelado" do início
    }
}

@Composable
private fun LifecycleLogDemo() {
    val lifecycleOwner = LocalLifecycleOwner.current
    val log = remember { mutableStateListOf<String>() }
    val formatter = remember { SimpleDateFormat("HH:mm:ss", Locale.getDefault()) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event != Lifecycle.Event.ON_ANY) {
                log.add(0, "${formatter.format(Date())}  ${event.name}")
                if (log.size > 8) log.removeAt(log.lastIndex)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    if (log.isEmpty()) Text("Nenhum evento ainda.")
    log.forEach { Text(it, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodySmall) }
}

/** "SDK" externo que não sabe nada de Compose. */
private object FakeAnalytics {
    var lastScreen: String = "-"
    var events: Int = 0
    fun setCurrentScreen(name: String) {
        lastScreen = name
        events++
    }
}

@Composable
private fun SideEffectDemo() {
    val screens = listOf("Home", "Perfil", "Config")
    var screen by remember { mutableStateOf(screens.first()) }

    // Roda depois de cada recomposição que efetivamente foi aplicada.
    SideEffect {
        FakeAnalytics.setCurrentScreen(screen)
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        screens.forEach { name ->
            FilterChip(selected = name == screen, onClick = { screen = name }, label = { Text(name) })
        }
    }
    // Lido durante a composição → mostra o valor do ciclo ANTERIOR (o SideEffect roda depois).
    Text(
        "Analytics: última tela = ${FakeAnalytics.lastScreen}, eventos = ${FakeAnalytics.events}",
        style = MaterialTheme.typography.bodySmall
    )
    Text(
        "Repare que o texto acima mostra a tela ANTERIOR: o SideEffect roda depois que a composição termina.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Preview(showBackground = true, heightDp = 1500)
@Composable
private fun SideEffectsExamplePreview() {
    PlaygroundTheme { Surface { SideEffectsExample() } }
}
