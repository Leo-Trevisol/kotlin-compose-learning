# 🟣 Nível Avançado

> Entender o que acontece por baixo dos panos e ir além dos componentes prontos:
> performance, animações, desenho, layouts e modifiers próprios, gestos, interoperabilidade,
> acessibilidade e telas adaptativas.

**Navegação:** [⬅ 02 Intermediário](02-intermediario.md) · **03 Avançado** · [04 Cheat sheet ➡](04-cheatsheet.md)

---

## Índice

| # | Tópico | O que você aprende |
|---|---|---|
| A01 | [Recomposição e estabilidade](#a01--recomposição-e-estabilidade) | Skipping, estabilidade, leituras adiadas, `key` |
| A02 | [CompositionLocal](#a02--compositionlocal) | Dados implícitos pela árvore |
| A03 | [Animações: o essencial](#a03--animações-o-essencial) | `animate*AsState`, `AnimatedVisibility`, `AnimatedContent` |
| A04 | [Animações avançadas](#a04--animações-avançadas) | `updateTransition`, infinitas, `Animatable` |
| A05 | [Canvas e desenho](#a05--canvas-e-desenho) | `DrawScope`, `drawBehind`, desenho com o dedo |
| A06 | [Layouts customizados](#a06--layouts-customizados) | `Layout`, `Modifier.layout`, intrínsecos |
| A07 | [Modifiers customizados](#a07--modifiers-customizados) | Extensões, `drawWithCache`, `Modifier.Node` |
| A08 | [Gestos](#a08--gestos) | `pointerInput`, arrastar, pinça, swipe-to-dismiss |
| A09 | [Flows e estado assíncrono](#a09--flows-e-estado-assíncrono) | `produceState`, `snapshotFlow`, debounce |
| A10 | [Interoperabilidade com Views](#a10--interoperabilidade-com-views) | `AndroidView`, `ComposeView` |
| A11 | [Acessibilidade e semântica](#a11--acessibilidade-e-semântica) | TalkBack, `semantics`, área de toque |
| A12 | [Layouts adaptativos](#a12--layouts-adaptativos) | `BoxWithConstraints`, window size classes |
| — | [Testes de UI](#-testes-de-ui) | `ComposeTestRule`, finders e asserts |

> 📁 Arquivos em
> [`ComposePlayground/app/src/main/java/.../examples/advanced/`](../ComposePlayground/app/src/main/java/br/com/leotrevisol/composeplayground/examples/advanced)

---

## A01 — Recomposição e estabilidade

### Quando o Compose "pula" um Composable?

Na recomposição, o Compose **pula** (*skip*) uma função se **todos os parâmetros forem iguais** aos da última vez.
Como ele compara depende da **estabilidade** do tipo:

| Tipo | Exemplos | Comparação (com *strong skipping*, padrão desde Kotlin 2.0.20) |
|---|---|---|
| **Estável** | `Int`, `String`, `Boolean`, lambdas, `data class` só com `val` de tipos estáveis, classes `@Immutable`/`@Stable`, enums | `equals()` |
| **Instável** | `List`/`Map`/`Set` (interfaces), classes com `var`, classes de outro módulo sem anotação | Por **instância** (`===`) |

> 📌 Antes do *strong skipping*, um parâmetro instável fazia a função **nunca** ser pulada.
> Hoje ela é pulada se a **mesma instância** for passada. Por isso, criar objetos novos no corpo
> do Composable (`listOf(...)`, `Filtro(...)`) a cada recomposição ainda causa recomposições desnecessárias.

```kotlin
// ❌ Instância nova a cada recomposição → TagsCard sempre recompõe
TagsCard(tags = listOf("kotlin", "compose"))

// ✅ Mesma instância → TagsCard é pulado
val tags = remember { listOf("kotlin", "compose") }
TagsCard(tags = tags)
```

### Adiar leituras de estado (*defer reads*)

```kotlin
// ❌ Recompõe a cada pixel de rolagem
@Composable fun Header(scroll: Int) { Box(Modifier.offset(y = scroll.dp)) }

// ✅ A leitura acontece só na fase de layout/desenho → zero recomposições
@Composable fun Header(scrollProvider: () -> Int) {
    Box(Modifier.offset { IntOffset(0, scrollProvider()) })
}
```

| Modifier | Fase em que o valor é lido |
|---|---|
| `Modifier.offset(x.dp)` / `background(cor)` | Composição |
| `Modifier.offset { }` / `layout { }` | Layout |
| `Modifier.graphicsLayer { }` / `drawBehind { }` | Desenho |

### `key()`: identidade em loops

Sem `key`, o estado interno (`remember`) fica preso à **posição**. Com `key(item.id)`, ele acompanha o **item**:

```kotlin
itens.forEach { item ->
    key(item.id) { LinhaComCheckbox(item) }
}
// Em listas Lazy: items(lista, key = { it.id }) { ... }
```

### Anotações de estabilidade

```kotlin
@Immutable                       // promessa: NADA muda depois de criado
data class Usuario(val nome: String, val tags: List<String>)

@Stable                          // promessa: mudanças em props públicas são notificadas (mutableStateOf)
class FormState { var nome by mutableStateOf("") }
```

> Outras opções: `kotlinx.collections.immutable` (`ImmutableList`) ou um arquivo de
> *stability configuration* do compilador para marcar classes de outros módulos como estáveis.

### Como medir

1. **Layout Inspector** (Android Studio → *Running Devices* / *Layout Inspector*): mostra contagem
   de recomposições e de "skips" de cada Composable.
2. **Relatórios do compilador**: no `build.gradle.kts` do módulo:
   ```kotlin
   composeCompiler {
       reportsDestination = layout.buildDirectory.dir("compose_compiler")
       metricsDestination = layout.buildDirectory.dir("compose_compiler")
   }
   ```
   Rode `./gradlew assembleRelease` e abra `build/compose_compiler/*-classes.txt` (estabilidade
   de cada classe) e `*-composables.txt` (quais funções são *skippable*).
3. Sempre meça em build **release** (o debug é bem mais lento por causa do modo de depuração).

▶ **Código (contadores de recomposição lado a lado):** [`A01_Recomposition.kt`](../ComposePlayground/app/src/main/java/br/com/leotrevisol/composeplayground/examples/advanced/A01_Recomposition.kt)

---

## A02 — CompositionLocal

Passa um valor **implicitamente** para toda a sub-árvore, sem parâmetro em cada nível.
É assim que `MaterialTheme`, `LocalContext` e `LocalDensity` funcionam.

```kotlin
data class Spacing(val small: Dp = 4.dp, val medium: Dp = 12.dp, val large: Dp = 24.dp)

val LocalSpacing = staticCompositionLocalOf { Spacing() }        // 1. declarar (com padrão)

CompositionLocalProvider(LocalSpacing provides Spacing(medium = 20.dp)) {   // 2. fornecer
    Conteudo()
}

@Composable fun Conteudo() {
    val spacing = LocalSpacing.current                            // 3. ler
    Column(verticalArrangement = Arrangement.spacedBy(spacing.medium)) { /* ... */ }
}
```

| | `compositionLocalOf` | `staticCompositionLocalOf` |
|---|---|---|
| Quando o valor muda | Recompõe só quem lê `.current` | Recompõe **todo** o conteúdo do provider |
| Custo de leitura | Um pouco maior (rastreia leitores) | Menor |
| Use para | Valores que mudam (usuário logado) | Valores que quase nunca mudam (espaçamentos, tema) |

| Local do Android | Fornece |
|---|---|
| `LocalContext` | `Context` (Toast, recursos, Intents) |
| `LocalDensity` | Conversão dp ↔ px (`with(LocalDensity.current) { 16.dp.toPx() }`) |
| `LocalConfiguration` | Tamanho da tela, orientação, fontScale |
| `LocalLifecycleOwner` | Ciclo de vida (em `androidx.lifecycle.compose`) |
| `LocalFocusManager` / `LocalSoftwareKeyboardController` | Foco e teclado |
| `LocalUriHandler` | Abrir links |
| `LocalContentColor` / `LocalTextStyle` | Cor e estilo padrão de `Text`/`Icon` |

> ⚠️ Use com moderação: dependências escondidas dificultam entender e testar o código.
> Para dados da tela, prefira parâmetros.

▶ **Código:** [`A02_CompositionLocal.kt`](../ComposePlayground/app/src/main/java/br/com/leotrevisol/composeplayground/examples/advanced/A02_CompositionLocal.kt)

---

## A03 — Animações: o essencial

### Qual API usar?

```mermaid
flowchart TD
    Q{O que você quer animar?}
    Q -->|Um valor: cor, tamanho, alpha, posição| A[animate*AsState]
    Q -->|Algo aparecendo/sumindo| B[AnimatedVisibility]
    Q -->|Um conteúdo trocando por outro| C[AnimatedContent / Crossfade]
    Q -->|O tamanho de um container| D[Modifier.animateContentSize]
    Q -->|Vários valores ligados a um estado| E[updateTransition]
    Q -->|Algo repetindo para sempre| F[rememberInfiniteTransition]
    Q -->|Controle total, sequências, gestos| G[Animatable]
```

```kotlin
// 1. Um valor
val size by animateDpAsState(if (selected) 120.dp else 64.dp, label = "size")
val color by animateColorAsState(if (selected) Color.Red else Color.Gray, label = "color")

// 2. Aparecer/sumir
AnimatedVisibility(visible, enter = fadeIn() + expandVertically(), exit = fadeOut() + shrinkVertically()) {
    Card { /* ... */ }
}

// 3. Trocar conteúdo
AnimatedContent(targetState = count, label = "count") { value -> Text("$value") }
Crossfade(targetState = aba, label = "aba") { TelaDaAba(it) }

// 4. Tamanho
Column(Modifier.animateContentSize()) { if (expanded) TextoLongo() }
```

### `animationSpec`

| Spec | Comportamento | Exemplo |
|---|---|---|
| `spring()` ⭐ padrão | Física de mola, natural e interrompível | `spring(dampingRatio = Spring.DampingRatioMediumBouncy)` |
| `tween()` | Duração fixa + curva (easing) | `tween(durationMillis = 300, easing = FastOutSlowInEasing)` |
| `keyframes { }` | Valores em instantes específicos | `keyframes { durationMillis = 600; 1.2f at 150 }` |
| `snap()` | Sem animação (pula para o valor) | `snap(delayMillis = 100)` |
| `repeatable` / `infiniteRepeatable` | Repetir | `infiniteRepeatable(tween(800), RepeatMode.Reverse)` |

> 🎬 Passe sempre `label = "..."`: ele aparece no **Animation Preview** do Android Studio,
> onde dá para inspecionar e "rebobinar" as animações.

▶ **Código:** [`A03_AnimationBasics.kt`](../ComposePlayground/app/src/main/java/br/com/leotrevisol/composeplayground/examples/advanced/A03_AnimationBasics.kt)

---

## A04 — Animações avançadas

```kotlin
// updateTransition: vários valores sincronizados a partir de UM estado
enum class CardState { Collapsed, Expanded }
val transition = updateTransition(targetState = state, label = "card")
val height by transition.animateDp(label = "height") { if (it == CardState.Expanded) 160.dp else 72.dp }
val color by transition.animateColor(label = "color") { if (it == CardState.Expanded) Color.Blue else Color.Gray }

// rememberInfiniteTransition: para sempre
val infinite = rememberInfiniteTransition(label = "pulse")
val scale by infinite.animateFloat(1f, 1.2f, infiniteRepeatable(tween(600), RepeatMode.Reverse), label = "scale")

// Animatable: controle por coroutines (sequências, interromper, snap)
val offsetX = remember { Animatable(0f) }
LaunchedEffect(erros) {
    repeat(4) { i -> offsetX.animateTo(if (i % 2 == 0) 24f else -24f, tween(50)) }
    offsetX.animateTo(0f, spring())
}
Modifier.offset { IntOffset(offsetX.value.roundToInt(), 0) }
```

> Outras APIs que valem conhecer: **Shared Element Transitions** (`SharedTransitionLayout`,
> `Modifier.sharedElement`) para animar um elemento entre telas, e as animações de entrada/saída
> do `NavHost` (`enterTransition`, `exitTransition`).

▶ **Código (cartão com transição, pulso, PIN que "treme"):** [`A04_AdvancedAnimations.kt`](../ComposePlayground/app/src/main/java/br/com/leotrevisol/composeplayground/examples/advanced/A04_AdvancedAnimations.kt)

---

## A05 — Canvas e desenho

```kotlin
Canvas(Modifier.size(160.dp)) {              // this = DrawScope (coordenadas em PIXELS)
    drawCircle(Color.Yellow, radius = size.minDimension / 2)
    drawArc(
        color = Color.Black, startAngle = 20f, sweepAngle = 140f, useCenter = false,
        topLeft = Offset(size.width * 0.25f, size.height * 0.35f),
        size = Size(size.width * 0.5f, size.height * 0.4f),
        style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
    )
    drawPath(Path().apply { moveTo(0f, 0f); lineTo(100f, 0f); close() }, Color.Red)
}
```

| Função do DrawScope | Desenha |
|---|---|
| `drawCircle`, `drawOval` | Círculos/elipses |
| `drawRect`, `drawRoundRect` | Retângulos |
| `drawLine`, `drawPoints` | Linhas/pontos |
| `drawArc` | Arcos (anel de progresso, gráfico de pizza) |
| `drawPath` | Formas livres |
| `drawImage` | Bitmaps |
| `drawText` | Texto (com `rememberTextMeasurer()`) |
| `rotate`, `scale`, `translate`, `clipRect` | Transformações em bloco |

| Modifier | Quando usar |
|---|---|
| `Canvas(modifier) { }` | Um componente que é só desenho |
| `Modifier.drawBehind { }` | Desenhar **atrás** do conteúdo de qualquer composable |
| `Modifier.drawWithContent { drawContent(); ... }` | Desenhar antes/depois do conteúdo |
| `Modifier.drawWithCache { onDrawBehind { } }` | Criar objetos caros (Path, Brush) só quando o tamanho muda |

> 💡 Ler estado dentro do bloco de desenho só **redesenha**: não recompõe. Ótimo para animações.

▶ **Código (rosto, anel animado, gráfico de barras, desenho com o dedo):** [`A05_Canvas.kt`](../ComposePlayground/app/src/main/java/br/com/leotrevisol/composeplayground/examples/advanced/A05_Canvas.kt)

---

## A06 — Layouts customizados

Todo layout segue **3 passos, uma única passada**:

```
1. MEDIR os filhos           measurable.measure(constraints) → Placeable
2. DECIDIR o próprio tamanho layout(largura, altura) { ... }
3. POSICIONAR os filhos      placeable.place(x, y) / placeRelative(x, y)
```

```kotlin
@Composable
fun SimpleFlow(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Layout(content, modifier) { measurables, constraints ->
        val placeables = measurables.map { it.measure(constraints.copy(minWidth = 0)) }
        var x = 0; var y = 0; var rowHeight = 0
        val positions = placeables.map { p ->
            if (x + p.width > constraints.maxWidth) { x = 0; y += rowHeight; rowHeight = 0 }
            IntOffset(x, y).also { x += p.width; rowHeight = maxOf(rowHeight, p.height) }
        }
        layout(constraints.maxWidth, y + rowHeight) {
            placeables.forEachIndexed { i, p -> p.placeRelative(positions[i]) }
        }
    }
}
```

| Ferramenta | Use para |
|---|---|
| `Layout(content) { measurables, constraints -> }` | Layout com vários filhos (grade, fluxo, círculo) |
| `Modifier.layout { measurable, constraints -> }` | Mudar a medição/posição de **um** elemento |
| `Modifier.height(IntrinsicSize.Min/Max)` | Tamanho baseado no filho maior/menor antes de medir |
| `SubcomposeLayout` | Medir um filho para decidir o que compor nos outros (é o que `BoxWithConstraints` usa) |
| `Constraints` | `minWidth`, `maxWidth`, `minHeight`, `maxHeight` recebidos do pai |

> 🚫 Um filho só pode ser medido **uma vez** por passada. É isso que torna o Compose rápido
> mesmo com layouts profundamente aninhados (no XML, aninhar `LinearLayout` com peso era caro).

▶ **Código (FlowRow manual, layout circular, baseline, intrínsecos):** [`A06_CustomLayout.kt`](../ComposePlayground/app/src/main/java/br/com/leotrevisol/composeplayground/examples/advanced/A06_CustomLayout.kt)

---

## A07 — Modifiers customizados

Do mais simples ao mais poderoso:

```kotlin
// 1. Encadear modifiers existentes (resolve 90% dos casos)
fun Modifier.cardStyle(color: Color) = this
    .shadow(4.dp, RoundedCornerShape(16.dp))
    .clip(RoundedCornerShape(16.dp))
    .background(color)
    .padding(16.dp)

// 2. Modifier condicional
inline fun Modifier.thenIf(condition: Boolean, block: Modifier.() -> Modifier) =
    if (condition) then(block(Modifier)) else this

// 3. Desenho com cache
fun Modifier.gradientBorder(colors: List<Color>) = drawWithCache {
    val brush = Brush.linearGradient(colors)                 // criado só quando o tamanho muda
    onDrawBehind { drawRoundRect(brush, style = Stroke(4.dp.toPx())) }
}

// 4. Modifier.Node (API de baixo nível, a mais eficiente)
fun Modifier.dashedBorder(color: Color) = this then DashedBorderElement(color)

private data class DashedBorderElement(val color: Color) : ModifierNodeElement<DashedBorderNode>() {
    override fun create() = DashedBorderNode(color)
    override fun update(node: DashedBorderNode) { node.color = color; node.invalidateDraw() }
}

private class DashedBorderNode(var color: Color) : Modifier.Node(), DrawModifierNode {
    override fun ContentDrawScope.draw() {
        drawContent()
        drawRect(color, style = Stroke(3f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 12f))))
    }
}
```

| Interface de Node | Comportamento |
|---|---|
| `DrawModifierNode` | Desenho |
| `LayoutModifierNode` | Medição/posição |
| `PointerInputModifierNode` | Toques |
| `SemanticsModifierNode` | Acessibilidade |
| `CompositionLocalConsumerModifierNode` | Ler CompositionLocals |
| `ObserverModifierNode` | Reagir a mudanças de estado lidas |

> ⚠️ Evite `Modifier.composed { }`: é a API antiga e tem custo de performance.

▶ **Código:** [`A07_CustomModifiers.kt`](../ComposePlayground/app/src/main/java/br/com/leotrevisol/composeplayground/examples/advanced/A07_CustomModifiers.kt)

---

## A08 — Gestos

| Nível | APIs |
|---|---|
| **Alto nível** (prefira) | `clickable`, `combinedClickable`, `toggleable`, `selectable`, `draggable`, `scrollable`, `transformable`, `anchoredDraggable`, `SwipeToDismissBox` |
| **Baixo nível** | `Modifier.pointerInput(key) { detectTapGestures / detectDragGestures / detectTransformGestures / awaitPointerEventScope }` |

```kotlin
// Toque, duplo toque, toque longo
Modifier.pointerInput(Unit) {
    detectTapGestures(
        onTap = { offset -> },
        onDoubleTap = { },
        onLongPress = { },
        onPress = { tryAwaitRelease() }
    )
}

// Arrastar
var offset by remember { mutableStateOf(Offset.Zero) }
Modifier
    .offset { IntOffset(offset.x.roundToInt(), offset.y.roundToInt()) }
    .pointerInput(Unit) {
        detectDragGestures { change, dragAmount ->
            change.consume()          // impede que um pai rolável "roube" o gesto
            offset += dragAmount
        }
    }

// Pinça (zoom, rotação, mover)
val state = rememberTransformableState { zoom, pan, rotation -> scale *= zoom; angle += rotation; position += pan }
Modifier.graphicsLayer(scaleX = scale, scaleY = scale, rotationZ = angle).transformable(state)
```

> 🔑 A chave de `pointerInput(key)` importa: o bloco **reinicia** quando ela muda. Se o gesto
> usa um valor que muda (ex.: limites da área), coloque esse valor como chave.

▶ **Código (toques, bolinha arrastável, pinça, arrastar para excluir):** [`A08_Gestures.kt`](../ComposePlayground/app/src/main/java/br/com/leotrevisol/composeplayground/examples/advanced/A08_Gestures.kt)

---

## A09 — Flows e estado assíncrono

| De → Para | API |
|---|---|
| Fonte assíncrona (callback, loop, suspend) → `State` | `produceState(inicial) { value = ... }` |
| `Flow` / `StateFlow` → `State` | `collectAsStateWithLifecycle()` |
| `State` do Compose → `Flow` | `snapshotFlow { estado }` (dentro de `LaunchedEffect`) |

```kotlin
// produceState: um relógio
val hora by produceState(initialValue = agora()) {
    while (true) { delay(1000); value = agora() }
}

// snapshotFlow: busca com debounce
var query by remember { mutableStateOf("") }
LaunchedEffect(Unit) {
    snapshotFlow { query }
        .debounce(400)              // espera o usuário parar de digitar
        .distinctUntilChanged()
        .collectLatest { q -> resultados = buscar(q) }   // cancela a busca anterior
}
```

> 🏗️ Em produção, essa lógica costuma ficar no **ViewModel**:
> `queryFlow.debounce(400).flatMapLatest { repo.buscar(it) }.stateIn(viewModelScope, ...)`.

▶ **Código:** [`A09_FlowsAndEffects.kt`](../ComposePlayground/app/src/main/java/br/com/leotrevisol/composeplayground/examples/advanced/A09_FlowsAndEffects.kt)

---

## A10 — Interoperabilidade com Views

### View **dentro** do Compose

```kotlin
AndroidView(
    factory = { context -> TextView(context) },          // cria UMA vez
    update = { view -> view.text = "Valor: $contador" }, // roda quando um estado lido aqui muda
    modifier = Modifier.fillMaxWidth()
)
```

Útil para `MapView`, `WebView`, `AdView`, players de vídeo e componentes legados da empresa.

### Compose **dentro** de XML/Fragment

```xml
<androidx.compose.ui.platform.ComposeView
    android:id="@+id/compose_view"
    android:layout_width="match_parent"
    android:layout_height="wrap_content" />
```

```kotlin
binding.composeView.apply {
    setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
    setContent { AppTheme { MeuComposable() } }
}
```

> 🔄 **Estratégia de migração:** comece por telas novas em Compose e componentes pequenos
> dentro de telas XML (`ComposeView`). Depois migre tela a tela.

▶ **Código (TextView, SeekBar e CalendarView dentro do Compose):** [`A10_Interop.kt`](../ComposePlayground/app/src/main/java/br/com/leotrevisol/composeplayground/examples/advanced/A10_Interop.kt)

---

## A11 — Acessibilidade e semântica

O TalkBack lê a **árvore de semântica**, não os pixels. Os componentes Material já preenchem quase tudo;
você completa o resto:

| Situação | Solução |
|---|---|
| Ícone/imagem com significado | `contentDescription = "Excluir tarefa"` |
| Ícone decorativo (texto ao lado já explica) | `contentDescription = null` |
| Card com vários textos lido em partes | `Modifier.semantics(mergeDescendants = true) {}` |
| Dizer o que o clique faz | `Modifier.clickable(onClickLabel = "abrir detalhes", role = Role.Button)` |
| Linha inteira alternável | `Modifier.toggleable(value, role = Role.Switch, onValueChange)` |
| Navegação por títulos | `Modifier.semantics { heading() }` |
| Estado customizado | `semantics { stateDescription = "3 de 5 estrelas" }` |
| Substituir a semântica dos filhos | `Modifier.clearAndSetSemantics { contentDescription = "..." }` |
| Área de toque pequena | `Modifier.minimumInteractiveComponentSize()` (48dp) |
| Grupo de RadioButtons | `Modifier.selectableGroup()` |

**Também:** use `sp` em textos e teste com fonte grande (`@Preview(fontScale = 1.5f)`), garanta contraste
suficiente (as cores do Material 3 já são pensadas para isso) e não dependa só de cor para transmitir informação.

> 🧪 Os testes de UI usam a **mesma** árvore de semântica (`onNodeWithContentDescription`). Um app
> acessível é, de brinde, um app fácil de testar.

▶ **Código:** [`A11_Accessibility.kt`](../ComposePlayground/app/src/main/java/br/com/leotrevisol/composeplayground/examples/advanced/A11_Accessibility.kt)

---

## A12 — Layouts adaptativos

| Classe de largura | Faixa | Layout típico |
|---|---|---|
| **Compact** | < 600dp | 1 coluna, `NavigationBar` embaixo |
| **Medium** | 600–840dp | Lista + detalhe ou 2 colunas, `NavigationRail` |
| **Expanded** | > 840dp | Lista + detalhe lado a lado, painéis |

```kotlin
BoxWithConstraints {
    if (maxWidth < 600.dp) {
        if (selecionado == null) Lista(onClick = { selecionado = it }) else Detalhe(selecionado)
    } else {
        Row {
            Lista(Modifier.weight(1f), onClick = { selecionado = it })
            Detalhe(selecionado, Modifier.weight(1.5f))
        }
    }
}
```

| Ferramenta | Para quê |
|---|---|
| `BoxWithConstraints` | Decidir com base no espaço que **este componente** recebeu |
| `currentWindowAdaptiveInfo()` (lib `material3-adaptive`) | Classe de tamanho da **janela** |
| `NavigationSuiteScaffold` | Troca sozinho entre NavigationBar / Rail / Drawer |
| `ListDetailPaneScaffold` | Lista + detalhe adaptativo pronto |
| `@PreviewScreenSizes` / `@Preview(device = Devices.TABLET)` | Testar vários tamanhos no Studio |

▶ **Código (simulador de largura com slider):** [`A12_AdaptiveLayout.kt`](../ComposePlayground/app/src/main/java/br/com/leotrevisol/composeplayground/examples/advanced/A12_AdaptiveLayout.kt)

---

## 🧪 Testes de UI

```kotlin
@get:Rule val composeRule = createComposeRule()

@Test
fun adicionarTarefa_apareceNaLista() {
    composeRule.setContent { AppTheme { TodoRoute(viewModel = TodoViewModel()) } }

    composeRule.onNodeWithTag("todo_input").performTextInput("Estudar")
    composeRule.onNodeWithContentDescription("Adicionar tarefa").performClick()

    composeRule.onNodeWithText("Estudar").assertIsDisplayed()
}
```

| Finders | Ações | Asserts |
|---|---|---|
| `onNodeWithText("...")` | `performClick()` | `assertIsDisplayed()` |
| `onNodeWithContentDescription("...")` | `performTextInput("...")` | `assertExists()` / `assertDoesNotExist()` |
| `onNodeWithTag("...")` (com `Modifier.testTag`) | `performScrollTo()` | `assertIsEnabled()` / `assertIsNotEnabled()` |
| `onAllNodesWithText("...")` | `performTouchInput { swipeLeft() }` | `assertTextEquals("...")` |
| `onNode(hasText("a") and hasClickAction())` | `performImeAction()` | `assertIsOn()` / `assertIsSelected()` |

```bash
./gradlew test                  # testes de unidade (JVM): TodoViewModelTest
./gradlew connectedAndroidTest  # testes de UI (emulador/aparelho): TodoScreenTest
```

> 💡 `composeRule.onRoot().printToLog("TAG")` imprime a árvore de semântica no Logcat: ótimo
> para descobrir por que um finder não encontra o nó.

▶ **Código:** [`TodoScreenTest.kt`](../ComposePlayground/app/src/androidTest/java/br/com/leotrevisol/composeplayground/TodoScreenTest.kt) · [`TodoViewModelTest.kt`](../ComposePlayground/app/src/test/java/br/com/leotrevisol/composeplayground/TodoViewModelTest.kt)

---

## ✅ Checklist do nível avançado

- [ ] Explico as 3 fases e uso leituras adiadas (`offset { }`, `graphicsLayer { }`) quando faz sentido.
- [ ] Entendo estabilidade, *strong skipping* e evito criar instâncias novas na composição.
- [ ] Escolho a API de animação certa para cada caso.
- [ ] Desenho com `Canvas`/`drawBehind` e crio layouts com `Layout { }`.
- [ ] Sei criar um `Modifier.Node`.
- [ ] Trato gestos com `pointerInput` e consumo eventos corretamente.
- [ ] Integro Views antigas com `AndroidView` e Compose em XML com `ComposeView`.
- [ ] Meus componentes têm semântica correta e funcionam com TalkBack.
- [ ] Minhas telas se adaptam a larguras diferentes.
- [ ] Escrevo testes de UI com `ComposeTestRule`.

**Referência rápida:** [04 — Cheat sheet ➡](04-cheatsheet.md)

---

**Navegação:** [⬅ 02 Intermediário](02-intermediario.md) · **03 Avançado** · [04 Cheat sheet ➡](04-cheatsheet.md)
