# ⚡ Cheat sheet do Jetpack Compose

> Referência rápida para consultar no dia a dia. Cada linha aponta para o exemplo do playground onde o
> assunto aparece.

**Navegação:** [⬅ 03 Avançado](03-avancado.md) · **04 Cheat sheet** · [05 Setup e ferramentas ➡](05-setup-e-ferramentas.md)

---

## Índice

- [Estado](#estado)
- [Efeitos colaterais](#efeitos-colaterais)
- [Layouts](#layouts)
- [Modifiers](#modifiers)
- [Componentes Material 3](#componentes-material-3)
- [Listas](#listas)
- [Animações](#animações)
- [Navegação](#navegação)
- [Tema](#tema)
- [Gestos e desenho](#gestos-e-desenho)
- [Testes](#testes)
- [Erros comuns e como resolver](#erros-comuns-e-como-resolver)

---

## Estado

| Quero... | Código | Exemplo |
|---|---|---|
| Estado local simples | `var x by remember { mutableStateOf(valor) }` | B09 |
| Estado de número (sem boxing) | `mutableIntStateOf(0)`, `mutableFloatStateOf(0f)`, `mutableLongStateOf(0L)` | B09 |
| Lista observável | `remember { mutableStateListOf<T>() }` | B09 |
| Mapa observável | `remember { mutableStateMapOf<K, V>() }` | I07 |
| Sobreviver à rotação | `rememberSaveable { mutableStateOf(...) }` | I02 |
| Tipo próprio na rotação | `rememberSaveable(stateSaver = MeuSaver) { ... }` | I02 |
| Recalcular só quando X mudar | `remember(x) { calculo(x) }` | B09 |
| Estado que muda menos que a origem | `val y by remember { derivedStateOf { ... } }` | I03 |
| Estado do ViewModel | `val s by vm.uiState.collectAsStateWithLifecycle()` | I04 |
| Valor mais recente dentro de efeito | `val atual by rememberUpdatedState(valor)` | I06 |

## Efeitos colaterais

| API | Quando usar | Exemplo |
|---|---|---|
| `LaunchedEffect(chave) { }` | Coroutine ligada ao estado (reinicia se a chave mudar) | I06 |
| `rememberCoroutineScope()` | Coroutine a partir de evento (`onClick`) | I06, B11 |
| `DisposableEffect(chave) { onDispose { } }` | Registrar e limpar listeners/observers | I06 |
| `SideEffect { }` | Sincronizar com código não-Compose após cada recomposição | I06 |
| `produceState(inicial) { }` | Fonte assíncrona → `State` | A09 |
| `snapshotFlow { }` | `State` → `Flow` (debounce, filter...) | A09 |

## Layouts

| Layout | Organiza | Parâmetros-chave | Exemplo |
|---|---|---|---|
| `Column` | Vertical | `verticalArrangement`, `horizontalAlignment` | B03 |
| `Row` | Horizontal | `horizontalArrangement`, `verticalAlignment` | B03 |
| `Box` | Sobreposto | `contentAlignment`, `Modifier.align()` nos filhos | B03 |
| `FlowRow` / `FlowColumn` | Com quebra | `horizontalArrangement`, `verticalArrangement` | B03 |
| `Spacer` | Espaço vazio | `Modifier.height/width/weight` | B03 |
| `Scaffold` | Estrutura Material | `topBar`, `bottomBar`, `floatingActionButton`, `snackbarHost` | B11 |
| `ConstraintLayout` | Restrições | `createRefs()`, `Modifier.constrainAs` | TasksList |
| `BoxWithConstraints` | Responsivo | `maxWidth`, `maxHeight` | A12 |
| `Layout { }` | Customizado | `measurables`, `constraints`, `layout(w, h) { place() }` | A06 |

**Arrangement:** `Start`, `End`, `Center`, `Top`, `Bottom`, `SpaceBetween`, `SpaceAround`, `SpaceEvenly`, `spacedBy(8.dp)`
**Alignment:** `TopStart`, `TopCenter`, `TopEnd`, `CenterStart`, `Center`, `CenterEnd`, `BottomStart`, `BottomCenter`, `BottomEnd` (Box) · `Top`, `CenterVertically`, `Bottom` (Row) · `Start`, `CenterHorizontally`, `End` (Column)

## Modifiers

| Modifier | O que faz |
|---|---|
| `.size(48.dp)` / `.size(w, h)` | Tamanho fixo |
| `.width()` / `.height()` | Uma dimensão |
| `.fillMaxSize()` / `.fillMaxWidth(0.5f)` | Ocupar o espaço disponível (ou uma fração) |
| `.wrapContentSize()` | Tamanho do conteúdo |
| `.weight(1f)` | Divide o espaço restante (Row/Column) |
| `.aspectRatio(16f / 9f)` | Proporção fixa |
| `.padding(16.dp)` / `.padding(horizontal = 8.dp)` | Espaçamento |
| `.offset(x = 4.dp)` / `.offset { IntOffset(...) }` | Deslocar sem afetar o layout |
| `.background(cor, shape)` | Fundo |
| `.border(1.dp, cor, shape)` | Borda |
| `.clip(RoundedCornerShape(8.dp))` | Recortar |
| `.shadow(4.dp, shape)` | Sombra |
| `.alpha(0.5f)` / `.rotate(45f)` / `.scale(1.2f)` | Transformações |
| `.graphicsLayer { }` | Transformações eficientes (lidas no desenho) |
| `.clickable { }` | Clique com ripple |
| `.toggleable()` / `.selectable()` | Linha inteira como checkbox/radio |
| `.verticalScroll(rememberScrollState())` | Rolagem |
| `.systemBarsPadding()` / `.imePadding()` | Insets das barras / teclado |
| `.semantics { }` / `.testTag("id")` | Acessibilidade / testes |
| `.then(outroModifier)` | Concatenar modifiers |

> ⚠️ **A ordem importa**: `padding` antes de `background` = margem; depois = padding interno.

## Componentes Material 3

| Categoria | Componentes |
|---|---|
| **Texto** | `Text`, `TextField`, `OutlinedTextField`, `SelectionContainer` |
| **Botões** | `Button`, `FilledTonalButton`, `OutlinedButton`, `ElevatedButton`, `TextButton`, `IconButton`, `FilledIconButton`, `IconToggleButton`, `FloatingActionButton`, `ExtendedFloatingActionButton` |
| **Seleção** | `Checkbox`, `TriStateCheckbox`, `Switch`, `RadioButton`, `Slider`, `RangeSlider`, `SegmentedButton` |
| **Chips/Badges** | `AssistChip`, `FilterChip`, `InputChip`, `SuggestionChip`, `Badge`, `BadgedBox` |
| **Containers** | `Surface`, `Card`, `ElevatedCard`, `OutlinedCard`, `ListItem`, `HorizontalDivider`, `VerticalDivider` |
| **Barras** | `TopAppBar`, `CenterAlignedTopAppBar`, `MediumTopAppBar`, `LargeTopAppBar`, `BottomAppBar`, `NavigationBar`, `NavigationRail`, `ModalNavigationDrawer` |
| **Feedback** | `CircularProgressIndicator`, `LinearProgressIndicator`, `Snackbar`, `Tooltip` |
| **Sobreposições** | `AlertDialog`, `Dialog`, `DropdownMenu`, `ModalBottomSheet`, `DatePickerDialog`, `TimePicker` |
| **Mídia** | `Image`, `Icon`, `AsyncImage` (Coil) |

## Listas

```kotlin
LazyColumn(state = listState, contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
    item { Header() }
    stickyHeader { SectionTitle() }
    items(lista, key = { it.id }, contentType = { "linha" }) { Row(it, Modifier.animateItem()) }
    itemsIndexed(lista) { index, item -> }
}
LazyRow { }  ·  LazyVerticalGrid(GridCells.Fixed(2) | GridCells.Adaptive(120.dp)) { }
LazyVerticalStaggeredGrid(StaggeredGridCells.Fixed(2)) { }  ·  HorizontalPager(rememberPagerState { n }) { page -> }
```

## Animações

| API | Exemplo de uso |
|---|---|
| `animateDpAsState`, `animateColorAsState`, `animateFloatAsState` | `val s by animateDpAsState(if (sel) 100.dp else 50.dp, label = "s")` |
| `AnimatedVisibility` | `AnimatedVisibility(visible, enter = fadeIn(), exit = fadeOut()) { }` |
| `AnimatedContent` | `AnimatedContent(estado, label = "x") { Text("$it") }` |
| `Crossfade` | `Crossfade(aba, label = "aba") { Tela(it) }` |
| `Modifier.animateContentSize()` | Container que cresce/encolhe suave |
| `updateTransition` | Vários valores a partir de um estado |
| `rememberInfiniteTransition` | Loop infinito |
| `Animatable` | `anim.animateTo(valor)` dentro de coroutine |

**Specs:** `spring()`, `tween(300)`, `keyframes { }`, `snap()`, `infiniteRepeatable(tween(500), RepeatMode.Reverse)`
**Entrada/saída:** `fadeIn/Out`, `slideIn/OutHorizontally/Vertically`, `expand/shrinkVertically`, `scaleIn/Out` (combine com `+`)

## Navegação

```kotlin
@Serializable object Home
@Serializable data class Detail(val id: Int)

NavHost(navController, startDestination = Home) {
    composable<Home> { HomeScreen(onClick = { navController.navigate(Detail(it)) }) }
    composable<Detail> { val args = it.toRoute<Detail>(); DetailScreen(args.id) }
}

navController.navigate(Detail(3))
navController.popBackStack()
navController.navigate(Home) { popUpTo<Login> { inclusive = true }; launchSingleTop = true }
```

## Tema

```kotlin
MaterialTheme.colorScheme.primary / onPrimary / primaryContainer / surface / surfaceVariant / error / outline
MaterialTheme.typography.headlineSmall / titleLarge / titleMedium / bodyLarge / bodyMedium / labelSmall
MaterialTheme.shapes.small / medium / large / extraLarge
isSystemInDarkTheme()  ·  dynamicLightColorScheme(context)  ·  LocalContentColor.current
```

## Gestos e desenho

```kotlin
Modifier.pointerInput(Unit) { detectTapGestures(onTap = {}, onDoubleTap = {}, onLongPress = {}) }
Modifier.pointerInput(Unit) { detectDragGestures { change, drag -> change.consume(); offset += drag } }
Modifier.transformable(rememberTransformableState { zoom, pan, rotation -> })
Canvas(Modifier.size(100.dp)) { drawCircle(cor); drawArc(...); drawLine(...); drawPath(path, cor) }
Modifier.drawBehind { drawRect(cor) }  ·  Modifier.drawWithCache { onDrawBehind { } }
```

## Testes

```kotlin
@get:Rule val rule = createComposeRule()
rule.setContent { MinhaTela() }
rule.onNodeWithText("Salvar").performClick()
rule.onNodeWithTag("campo").performTextInput("Leo")
rule.onNodeWithContentDescription("Voltar").assertIsDisplayed()
rule.onRoot().printToLog("ARVORE")
```

---

## Erros comuns e como resolver

| Sintoma / mensagem | Causa | Solução |
|---|---|---|
| A tela não atualiza quando a variável muda | `var x = 0` ou lista comum | `remember { mutableStateOf() }` / `mutableStateListOf` |
| O valor volta ao inicial ao girar a tela | `remember` não sobrevive à recriação | `rememberSaveable` ou ViewModel |
| *"Vertically scrollable component was measured with an infinity maximum height constraints"* | `LazyColumn` dentro de `Column` com `verticalScroll` | Altura fixa na lista, ou uma única `LazyColumn` com `item { }` |
| *"@Composable invocations can only happen from the context of a @Composable function"* | Chamou um composable dentro de `onClick`, `forEach` não-inline etc. | Mude o **estado** no evento; a UI reage |
| *"Property delegate must have a 'getValue(...)' method"* | Faltou import do `by` | `import androidx.compose.runtime.getValue` e `setValue` |
| Conteúdo escondido atrás da TopAppBar | Ignorou o `innerPadding` do `Scaffold` | `Modifier.padding(innerPadding)` no conteúdo |
| Conteúdo atrás da status bar | `enableEdgeToEdge()` sem tratar insets | `Scaffold` ou `Modifier.systemBarsPadding()` |
| Teclado cobre o campo | Insets do IME não tratados | `Modifier.imePadding()` (e `windowSoftInputMode="adjustResize"`) |
| Estado de um item "pula" para outro ao remover/reordenar | Lista sem `key` | `items(lista, key = { it.id })` / `key(id) { }` |
| `LaunchedEffect` não roda de novo | A chave não mudou | Use como chave o valor do qual o efeito depende |
| Preview quebra (Firebase, ViewModel, Context) | O preview chama código que depende do Android/servidor | Separe Route (ViewModel) e Screen (stateless) e faça preview da Screen |
| App lento ao rolar/animar | Recomposições excessivas | Layout Inspector, leituras adiadas, `remember`, `derivedStateOf`, `key` |
| `ClassCastException` / `IllegalStateException` no `rememberSaveable` | Tipo não salvável no Bundle | `Saver` customizado ou `@Parcelize` |

---

**Navegação:** [⬅ 03 Avançado](03-avancado.md) · **04 Cheat sheet** · [05 Setup e ferramentas ➡](05-setup-e-ferramentas.md)
