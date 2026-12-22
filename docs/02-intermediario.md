# 🔵 Nível Intermediário

> Organizar estado, conectar com ViewModel, lidar com efeitos colaterais, navegar entre telas,
> formulários, diálogos e tema. É aqui que um app de verdade começa a tomar forma.

**Navegação:** [⬅ 01 Básico](01-basico.md) · **02 Intermediário** · [03 Avançado ➡](03-avancado.md)

---

## Índice

| # | Tópico | O que você aprende |
|---|---|---|
| I01 | [State hoisting](#i01--state-hoisting) | Stateless x stateful, `value + onValueChange` |
| I02 | [rememberSaveable e state holders](#i02--remembersaveable-e-state-holders) | Sobreviver à rotação, `Saver`, classes de estado |
| I03 | [derivedStateOf](#i03--derivedstateof) | Estado calculado sem recomposição à toa |
| I04 | [ViewModel + UDF](#i04--viewmodel--udf) | `StateFlow`, `collectAsStateWithLifecycle`, Route/Screen |
| I05 | [Carregando, sucesso e erro](#i05--carregando-sucesso-e-erro) | `sealed interface UiState`, `viewModelScope` |
| I06 | [Efeitos colaterais](#i06--efeitos-colaterais) | `LaunchedEffect`, `DisposableEffect`, `SideEffect`... |
| I07 | [Formulário com validação](#i07--formulário-com-validação) | Erros por campo, foco, botão habilitado |
| I08 | [Diálogos, menus e bottom sheet](#i08--diálogos-menus-e-bottom-sheet) | UI controlada por estado |
| I09 | [Navegação type-safe](#i09--navegação-type-safe) | `NavHost`, rotas `@Serializable`, argumentos |
| I10 | [Tema e Material 3](#i10--tema-e-material-3) | `ColorScheme`, tipografia, modo escuro, Material You |
| I11 | [Listas avançadas e Pager](#i11--listas-avançadas-e-pager) | `stickyHeader`, `animateItem`, `HorizontalPager` |

> 📁 Arquivos em
> [`ComposePlayground/app/src/main/java/.../examples/intermediate/`](../ComposePlayground/app/src/main/java/br/com/leotrevisol/composeplayground/examples/intermediate)

---

## I01 — State hoisting

**Içar o estado** significa tirar o `remember` de dentro do componente e passá-lo por parâmetro.

```kotlin
// STATELESS: recebe o valor e AVISA mudanças. Reutilizável, testável, pré-visualizável.
@Composable
fun QuantityStepper(value: Int, onValueChange: (Int) -> Unit, modifier: Modifier = Modifier) {
    Row(modifier) {
        IconButton(onClick = { onValueChange(value - 1) }) { Icon(Icons.Filled.KeyboardArrowDown, "Menos") }
        Text("$value")
        IconButton(onClick = { onValueChange(value + 1) }) { Icon(Icons.Filled.Add, "Mais") }
    }
}

// Quem usa decide onde o estado mora
var cafes by remember { mutableIntStateOf(1) }
QuantityStepper(value = cafes, onValueChange = { cafes = it })
```

| | Stateful | Stateless |
|---|---|---|
| Onde está o estado | Dentro do componente | No chamador |
| Facilidade de uso | ✅ Plug and play | Precisa passar valor + callback |
| Reutilização/teste/preview | ❌ Difícil | ✅ Fácil |
| Exemplo no Material | `rememberSaveable` interno em poucos casos | `TextField`, `Checkbox`, `Slider` |

> 📐 **Regra:** suba o estado até o **ancestral comum mais baixo** de todos que precisam lê-lo ou alterá-lo.
> Um padrão comum é oferecer as duas versões: `Counter(count, onIncrement)` stateless +
> `StatefulCounter()` que só guarda o estado e chama a stateless.

▶ **Código:** [`I01_StateHoisting.kt`](../ComposePlayground/app/src/main/java/br/com/leotrevisol/composeplayground/examples/intermediate/I01_StateHoisting.kt)

---

## I02 — rememberSaveable e state holders

`rememberSaveable` salva o valor no `Bundle` e o restaura quando a Activity é recriada
(rotação, troca de tema/idioma, o sistema matar o processo em segundo plano).

```kotlin
var nome by rememberSaveable { mutableStateOf("") }
```

Tipos aceitos direto: primitivos, `String`, enums, `Parcelable`, `Serializable`. Para outros, use um **Saver**:

```kotlin
data class City(val name: String, val state: String)

val CitySaver = listSaver<City, String>(
    save = { listOf(it.name, it.state) },
    restore = { City(it[0], it[1]) }
)
var city by rememberSaveable(stateSaver = CitySaver) { mutableStateOf(City("Porto Alegre", "RS")) }
```

> Alternativa: anote a classe com `@Parcelize` (plugin `kotlin-parcelize`) e não precisa de Saver.

### State holder: estado + regras numa classe

Quando a lógica de UI cresce, junte tudo numa classe e exponha um `rememberXxxState()`
(é assim que `rememberLazyListState()`, `rememberScrollState()` etc. funcionam):

```kotlin
@Stable
class SearchState(initialQuery: String) {
    var query by mutableStateOf(initialQuery)
        private set
    val hasQuery: Boolean get() = query.isNotBlank()
    fun onQueryChange(new: String) { query = new.take(30) }   // regra centralizada
}

@Composable
fun rememberSearchState() = remember { SearchState("") }
```

| Onde colocar o estado? | Quando |
|---|---|
| `remember` no Composable | Estado simples e local (menu aberto) |
| State holder (classe simples) | Lógica de **UI** mais complexa, reaproveitável |
| ViewModel | Dados da tela, regras de negócio, acesso a repositórios |

▶ **Código:** [`I02_SaveableState.kt`](../ComposePlayground/app/src/main/java/br/com/leotrevisol/composeplayground/examples/intermediate/I02_SaveableState.kt)

---

## I03 — derivedStateOf

Use quando um estado é **calculado** a partir de outro que muda **muito mais** do que o resultado.

```kotlin
val listState = rememberLazyListState()

// firstVisibleItemIndex muda a cada item rolado, mas o boolean só muda 2 vezes
val showScrollToTop by remember {
    derivedStateOf { listState.firstVisibleItemIndex > 0 }
}

AnimatedVisibility(visible = showScrollToTop) {
    FloatingActionButton(onClick = { scope.launch { listState.animateScrollToItem(0) } }) { /* ... */ }
}
```

| Situação | Use |
|---|---|
| Resultado muda **menos** que a entrada (limiar, filtro booleano) | `derivedStateOf` ✅ |
| Resultado muda **junto** com a entrada (`nome + sobrenome`) | Calcule direto (ou `remember(chave)` se for caro) |
| Cálculo caro que depende de parâmetros | `remember(param1, param2) { calculo() }` |

▶ **Código (com contadores de recomposição):** [`I03_DerivedState.kt`](../ComposePlayground/app/src/main/java/br/com/leotrevisol/composeplayground/examples/intermediate/I03_DerivedState.kt)

---

## I04 — ViewModel + UDF

**UDF** (*Unidirectional Data Flow*): o **estado desce** do ViewModel para a UI e os **eventos sobem** da UI para o ViewModel.

```kotlin
// 1. Estado completo da tela, imutável
data class TodoUiState(
    val input: String = "",
    val todos: List<Todo> = emptyList(),
    val filter: TodoFilter = TodoFilter.ALL
)

// 2. Tudo o que o usuário pode fazer
sealed interface TodoEvent {
    data class InputChanged(val text: String) : TodoEvent
    data object Add : TodoEvent
    data class Toggle(val id: Long) : TodoEvent
}

// 3. ViewModel: dono do estado
class TodoViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(TodoUiState())       // privado e mutável
    val uiState: StateFlow<TodoUiState> = _uiState.asStateFlow() // público e só leitura

    fun onEvent(event: TodoEvent) {
        when (event) {
            is TodoEvent.InputChanged -> _uiState.update { it.copy(input = event.text) }
            TodoEvent.Add -> _uiState.update { it.copy(input = "", todos = it.todos + Todo(...)) }
            is TodoEvent.Toggle -> _uiState.update { /* ... */ }
        }
    }
}

// 4. Route: conecta ViewModel e tela
@Composable
fun TodoRoute(viewModel: TodoViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    TodoScreen(state = state, onEvent = viewModel::onEvent)
}

// 5. Screen: stateless, só desenha
@Composable
fun TodoScreen(state: TodoUiState, onEvent: (TodoEvent) -> Unit) { /* ... */ }
```

| Peça | Dependência |
|---|---|
| `viewModel()` | `androidx.lifecycle:lifecycle-viewmodel-compose` |
| `collectAsStateWithLifecycle()` | `androidx.lifecycle:lifecycle-runtime-compose` |
| `viewModelScope` | `androidx.lifecycle:lifecycle-viewmodel-ktx` (vem junto) |

> ✅ `collectAsStateWithLifecycle` para de coletar quando o app vai para segundo plano.
> Prefira-o a `collectAsState` no Android.
>
> 🧪 Como o ViewModel não depende de Compose, ele é testado na JVM pura:
> veja [`TodoViewModelTest.kt`](../ComposePlayground/app/src/test/java/br/com/leotrevisol/composeplayground/TodoViewModelTest.kt).
> E a tela é testada com `ComposeTestRule` em
> [`TodoScreenTest.kt`](../ComposePlayground/app/src/androidTest/java/br/com/leotrevisol/composeplayground/TodoScreenTest.kt).

▶ **Código:** [`I04_ViewModelTodo.kt`](../ComposePlayground/app/src/main/java/br/com/leotrevisol/composeplayground/examples/intermediate/I04_ViewModelTodo.kt) · [`todo/TodoViewModel.kt`](../ComposePlayground/app/src/main/java/br/com/leotrevisol/composeplayground/examples/intermediate/todo/TodoViewModel.kt)

---

## I05 — Carregando, sucesso e erro

```kotlin
sealed interface QuoteUiState {
    data object Loading : QuoteUiState
    data class Success(val quote: Quote) : QuoteUiState
    data class Error(val message: String) : QuoteUiState
}

class QuoteViewModel(private val repository: QuoteRepository) : ViewModel() {
    private val _uiState = MutableStateFlow<QuoteUiState>(QuoteUiState.Loading)
    val uiState = _uiState.asStateFlow()

    init { load() }

    fun load() {
        viewModelScope.launch {                 // cancelado sozinho quando o ViewModel morre
            _uiState.value = QuoteUiState.Loading
            _uiState.value = try {
                QuoteUiState.Success(repository.randomQuote())
            } catch (e: IOException) {
                QuoteUiState.Error(e.message ?: "Erro")
            }
        }
    }
}

// Na UI: when exaustivo — o compilador avisa se faltar um caso
when (state) {
    QuoteUiState.Loading -> CircularProgressIndicator()
    is QuoteUiState.Success -> QuoteCard(state.quote)
    is QuoteUiState.Error -> ErrorMessage(state.message, onRetry = viewModel::load)
}
```

**Passando dependências ao ViewModel** sem framework de injeção:

```kotlin
val vm: QuoteViewModel = viewModel { QuoteViewModel(FakeQuoteRepository()) }
```

> Em apps maiores, use **Hilt** (`@HiltViewModel` + `hiltViewModel()`) ou **Koin** (`koinViewModel()`).

▶ **Código:** [`I05_AsyncUiState.kt`](../ComposePlayground/app/src/main/java/br/com/leotrevisol/composeplayground/examples/intermediate/I05_AsyncUiState.kt)

---

## I06 — Efeitos colaterais

Composables podem rodar a qualquer momento, várias vezes. Tudo que **afeta o mundo lá fora**
precisa de uma API de efeito:

| API | Quando roda | Cancela/limpa quando | Use para |
|---|---|---|---|
| `LaunchedEffect(chave) { }` | Ao entrar na tela e quando a chave muda | Sai da tela ou a chave muda | Coroutines ligadas ao estado: timer, carregar dados, `snackbar` disparado por estado |
| `rememberCoroutineScope()` | Você lança manualmente | Sai da tela | Coroutines a partir de **eventos** (`onClick`) |
| `rememberUpdatedState(x)` | — | — | Ler o valor **mais recente** de `x` dentro de um efeito longo |
| `DisposableEffect(chave) { onDispose { } }` | Ao entrar / chave mudar | Executa `onDispose` | Registrar/remover listeners, observers, callbacks |
| `SideEffect { }` | Após **toda** recomposição aplicada | — | Sincronizar estado com objetos fora do Compose |
| `produceState(inicial) { }` | Ao entrar | Sai da tela | Converter fonte assíncrona em `State` (veja A09) |
| `snapshotFlow { }` | Dentro de um efeito | Junto com o efeito | Converter `State` em `Flow` (veja A09) |

```kotlin
// LaunchedEffect: reinicia quando "running" muda
LaunchedEffect(running) {
    while (running) { delay(1000); seconds++ }
}

// rememberCoroutineScope: a partir de um clique
val scope = rememberCoroutineScope()
Button(onClick = { scope.launch { snackbarHostState.showSnackbar("Oi") } }) { Text("Mostrar") }

// DisposableEffect: observar o ciclo de vida
val lifecycleOwner = LocalLifecycleOwner.current
DisposableEffect(lifecycleOwner) {
    val observer = LifecycleEventObserver { _, event -> Log.d("TAG", "$event") }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
}

// rememberUpdatedState: o efeito não reinicia, mas sempre usa o callback atual
@Composable
fun SplashTimer(onTimeout: () -> Unit) {
    val currentOnTimeout by rememberUpdatedState(onTimeout)
    LaunchedEffect(Unit) {          // Unit = roda uma vez só
        delay(3000)
        currentOnTimeout()
    }
}
```

> ⚠️ `LaunchedEffect(Unit)` / `LaunchedEffect(true)` roda **uma vez** por entrada na composição.
> Se o efeito depende de um valor, coloque-o como chave.

▶ **Código (cronômetro, snackbar, ciclo de vida ao vivo):** [`I06_SideEffects.kt`](../ComposePlayground/app/src/main/java/br/com/leotrevisol/composeplayground/examples/intermediate/I06_SideEffects.kt)

---

## I07 — Formulário com validação

Boas práticas aplicadas no exemplo:

1. **Estado do formulário em uma classe** com as regras de validação.
2. **Erro só depois que o usuário mexe no campo** (*touched*) ou tenta enviar.
3. `isError` pinta o campo; `supportingText` explica o problema.
4. `ImeAction.Next` leva ao próximo campo (`focusManager.moveFocus(FocusDirection.Down)`).
5. Botão de envio só confirma quando tudo é válido.

```kotlin
val emailError = form.emailError   // String? com a mensagem, ou null se válido

OutlinedTextField(
    value = form.email,
    onValueChange = { form.email = it },
    label = { Text("E-mail") },
    isError = emailError != null,
    supportingText = if (emailError != null) {
        { Text(emailError) }
    } else null,
    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
    keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
    modifier = Modifier.onFocusChanged { if (!it.isFocused) form.touch(Field.EMAIL) }
)
```

▶ **Código (cadastro completo com força da senha):** [`I07_FormValidation.kt`](../ComposePlayground/app/src/main/java/br/com/leotrevisol/composeplayground/examples/intermediate/I07_FormValidation.kt)

---

## I08 — Diálogos, menus e bottom sheet

No Compose **não existe** `dialog.show()`. A UI aparece quando o **estado** diz que deve aparecer:

```kotlin
var showDialog by remember { mutableStateOf(false) }

Button(onClick = { showDialog = true }) { Text("Excluir") }

if (showDialog) {
    AlertDialog(
        onDismissRequest = { showDialog = false },
        title = { Text("Excluir conta?") },
        text = { Text("Essa ação não pode ser desfeita.") },
        confirmButton = { TextButton(onClick = { excluir(); showDialog = false }) { Text("Excluir") } },
        dismissButton = { TextButton(onClick = { showDialog = false }) { Text("Cancelar") } }
    )
}
```

| Componente | Controle | Observação |
|---|---|---|
| `AlertDialog` | `if (show)` | Título, texto, botões prontos |
| `Dialog { }` | `if (show)` | Conteúdo 100% livre |
| `DropdownMenu` | `expanded` | Coloque num `Box` junto do botão que o abre |
| `ModalBottomSheet` | `if (show)` + `sheetState` | Feche com animação: `scope.launch { sheetState.hide() }` |
| `DatePickerDialog` + `DatePicker` | `if (show)` + `rememberDatePickerState()` | `selectedDateMillis` vem em **UTC** |
| `TimePicker` | `rememberTimePickerState()` | Dentro de um `Dialog`/`AlertDialog` |

▶ **Código:** [`I08_DialogsAndSheets.kt`](../ComposePlayground/app/src/main/java/br/com/leotrevisol/composeplayground/examples/intermediate/I08_DialogsAndSheets.kt)

---

## I09 — Navegação type-safe

Desde o **Navigation Compose 2.8**, as rotas são **tipos Kotlin** (nada de `"detalhe/{id}"`):

```kotlin
// build.gradle.kts
plugins { alias(libs.plugins.kotlin.serialization) }
dependencies {
    implementation("androidx.navigation:navigation-compose:2.8.5")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")
}
```

```kotlin
@Serializable object Home                               // sem argumentos
@Serializable data class ProductDetail(val id: Int)     // com argumentos

@Composable
fun AppNavHost(navController: NavHostController = rememberNavController()) {
    NavHost(navController, startDestination = Home) {
        composable<Home> {
            HomeScreen(onProductClick = { id -> navController.navigate(ProductDetail(id)) })
        }
        composable<ProductDetail> { backStackEntry ->
            val route: ProductDetail = backStackEntry.toRoute()
            ProductDetailScreen(productId = route.id, onBack = { navController.popBackStack() })
        }
    }
}
```

| Preciso... | Código |
|---|---|
| Ir para uma tela | `navController.navigate(Destino)` |
| Voltar | `navController.popBackStack()` |
| Ir e remover a tela atual (ex.: login → home) | `navigate(Home) { popUpTo<Login> { inclusive = true } }` |
| Não empilhar a mesma tela duas vezes | `navigate(X) { launchSingleTop = true }` |
| Abas da barra inferior | `navigate(aba) { popUpTo(graph.findStartDestination().id) { saveState = true }; launchSingleTop = true; restoreState = true }` |
| Saber a tela atual | `val entry by navController.currentBackStackEntryAsState()` + `entry?.destination?.hasRoute<Home>()` |
| Ler argumentos no ViewModel | `savedStateHandle.toRoute<ProductDetail>()` |

**Boas práticas:**

- As telas recebem **callbacks**, não o `NavController` (fica testável e reutilizável).
- Passe **apenas IDs** como argumento; busque o objeto completo no destino.

> O app principal do playground usa esse padrão em
> [`navigation/AppNavHost.kt`](../ComposePlayground/app/src/main/java/br/com/leotrevisol/composeplayground/navigation/AppNavHost.kt).
> O projeto [TasksList](../KotlinComposeLearning) usa o estilo clássico com rotas em String, bom para comparar.

▶ **Código (loja com detalhe, carrinho e barra inferior):** [`I09_Navigation.kt`](../ComposePlayground/app/src/main/java/br/com/leotrevisol/composeplayground/examples/intermediate/I09_Navigation.kt)

---

## I10 — Tema e Material 3

```kotlin
@Composable
fun PlaygroundTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,                       // Material You (Android 12+)
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= 31 ->
            if (darkTheme) dynamicDarkColorScheme(LocalContext.current) else dynamicLightColorScheme(LocalContext.current)
        darkTheme -> DarkColors
        else -> LightColors
    }
    MaterialTheme(colorScheme = colorScheme, typography = AppTypography, shapes = AppShapes, content = content)
}
```

| Token | Leitura | Exemplos |
|---|---|---|
| Cores | `MaterialTheme.colorScheme.X` | `primary`, `onPrimary`, `primaryContainer`, `surface`, `surfaceVariant`, `error`, `outline` |
| Tipografia | `MaterialTheme.typography.X` | `displayLarge` … `headlineSmall`, `titleLarge`, `bodyMedium`, `labelSmall` |
| Formas | `MaterialTheme.shapes.X` | `extraSmall`, `small`, `medium` (Card), `large`, `extraLarge` (Dialog) |

> 🎨 **Regra:** cada cor de fundo tem um par **on** para o conteúdo (`primary` ↔ `onPrimary`).
> Use `Surface(color = ...)`: ela define o fundo **e** a cor do conteúdo (`LocalContentColor`)
> automaticamente.
>
> 🛠️ Gere a paleta completa a partir de uma cor no
> [Material Theme Builder](https://material-foundation.github.io/material-theme-builder/).

▶ **Código (troque modo escuro e Material You ao vivo):** [`I10_Theming.kt`](../ComposePlayground/app/src/main/java/br/com/leotrevisol/composeplayground/examples/intermediate/I10_Theming.kt) · Tema do app: [`ui/theme/`](../ComposePlayground/app/src/main/java/br/com/leotrevisol/composeplayground/ui/theme)

---

## I11 — Listas avançadas e Pager

```kotlin
LazyColumn(state = listState) {
    grouped.forEach { (letra, pessoas) ->
        stickyHeader(key = "h-$letra") { Header(letra) }          // gruda no topo
        items(pessoas, key = { it.id }, contentType = { "pessoa" }) { pessoa ->
            PersonRow(pessoa, Modifier.animateItem())             // anima inserir/remover/mover
        }
    }
}

// Rolagem programática
scope.launch { listState.animateScrollToItem(0) }

// Pager
val pagerState = rememberPagerState(pageCount = { paginas.size })
HorizontalPager(state = pagerState) { page -> Pagina(paginas[page]) }
Text("Página ${pagerState.currentPage + 1}")
```

| API | Para quê |
|---|---|
| `stickyHeader` | Cabeçalhos de seção fixos (`@ExperimentalFoundationApi`) |
| `Modifier.animateItem()` | Animações automáticas de itens (precisa de `key`) |
| `contentType` | Reaproveita composições entre itens do mesmo tipo |
| `LazyListState` | `firstVisibleItemIndex`, `animateScrollToItem`, `canScrollForward` |
| `HorizontalPager` / `VerticalPager` | Telas deslizáveis, onboarding, carrossel |
| Paging 3 (`collectAsLazyPagingItems`) | Paginação infinita vinda de API/banco |

▶ **Código:** [`I11_AdvancedLists.kt`](../ComposePlayground/app/src/main/java/br/com/leotrevisol/composeplayground/examples/intermediate/I11_AdvancedLists.kt)

---

## ✅ Checklist do nível intermediário

- [ ] Escrevo componentes stateless com `value + onValueChange`.
- [ ] Sei quando usar `remember`, `rememberSaveable`, state holder ou ViewModel.
- [ ] Conecto ViewModel e tela com `StateFlow` + `collectAsStateWithLifecycle` (padrão Route/Screen).
- [ ] Modelo telas assíncronas com `sealed interface` (Loading/Success/Error).
- [ ] Escolho a API de efeito certa e sei o papel da **chave** do `LaunchedEffect`.
- [ ] Navego com rotas `@Serializable` e passo só IDs como argumento.
- [ ] Uso os tokens do tema; meu app funciona em modo escuro.

**Próximo passo:** [03 — Avançado ➡](03-avancado.md)

---

**Navegação:** [⬅ 01 Básico](01-basico.md) · **02 Intermediário** · [03 Avançado ➡](03-avancado.md)
