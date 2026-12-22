# 🧠 Como o Jetpack Compose funciona

> Leia este capítulo **antes** dos exemplos. Ele explica o "porquê" por trás de tudo, e
> o resto do repositório fica muito mais fácil.

**Navegação:** [⬅ README](../README.md) · **00 Fundamentos** · [01 Básico ➡](01-basico.md)

---

## Índice

1. [Imperativo x Declarativo](#1-imperativo-x-declarativo)
2. [Funções @Composable](#2-funções-composable)
3. [Composição, recomposição e a árvore de UI](#3-composição-recomposição-e-a-árvore-de-ui)
4. [Estado: o motor da recomposição](#4-estado-o-motor-da-recomposição)
5. [As 3 fases de um quadro](#5-as-3-fases-de-um-quadro)
6. [Fluxo de dados unidirecional (UDF)](#6-fluxo-de-dados-unidirecional-udf)
7. [XML x Compose: tabela de equivalências](#7-xml-x-compose-tabela-de-equivalências)
8. [Regras de ouro](#8-regras-de-ouro)

---

## 1. Imperativo x Declarativo

No sistema de **Views (XML)** você monta a tela uma vez e depois **manda** cada View mudar:

```kotlin
// Imperativo: "faça isso, depois aquilo"
val textView = findViewById<TextView>(R.id.contador)
button.setOnClickListener {
    count++
    textView.text = "Cliques: $count"   // você precisa lembrar de atualizar a View
}
```

No **Compose** você **descreve** como a tela deve ficar para um certo estado, e o framework
cuida de atualizar:

```kotlin
// Declarativo: "a tela É isso, dado este estado"
@Composable
fun Contador() {
    var count by remember { mutableIntStateOf(0) }
    Button(onClick = { count++ }) {
        Text("Cliques: $count")          // sempre reflete o estado atual
    }
}
```

> 💡 **A ideia central:** `UI = f(estado)`. A interface é o resultado de uma função aplicada ao estado.
> Mudou o estado → o Compose chama a função de novo → a tela se atualiza.

| | Views (XML) | Compose |
|---|---|---|
| Como a UI é criada | Inflar XML e guardar referências | Chamar funções Kotlin |
| Como a UI muda | Você altera cada View (`setText`, `setVisibility`) | Você altera o **estado**; a UI se recompõe |
| Onde fica a lógica de UI | Espalhada entre XML, Activity/Fragment e Adapter | Em funções Kotlin, junto da UI |
| Listas | RecyclerView + Adapter + ViewHolder | `LazyColumn { items(lista) { ... } }` |
| Reutilização | Custom Views, `<include>` | Qualquer função `@Composable` |

---

## 2. Funções @Composable

```kotlin
@Composable
fun Saudacao(nome: String, modifier: Modifier = Modifier) {
    Text(text = "Olá, $nome!", modifier = modifier)
}
```

O que a anotação significa:

- A função **emite UI** (não retorna uma View: ela "registra" elementos na árvore).
- Ela só pode ser chamada **de dentro de outra função @Composable**.
- Ela pode ser executada **muitas vezes**, **em qualquer ordem** e **até ser pulada**.
  Por isso deve ser **rápida** e **sem efeitos colaterais** (nada de chamar API, gravar em
  banco ou alterar variáveis globais direto no corpo).

Convenções da comunidade:

| Regra | Exemplo |
|---|---|
| Composables que emitem UI usam **PascalCase** e substantivos | `ProfileCard`, `TaskItem` |
| Composables que **retornam valor** usam camelCase | `rememberSearchState()` |
| Recebem dados por parâmetro, nunca buscam sozinhos | `fun TaskItem(task: Task, onDelete: () -> Unit)` |
| Primeiro parâmetro opcional é `modifier: Modifier = Modifier` | aplicado no elemento raiz |
| Eventos são lambdas com prefixo `on` | `onClick`, `onValueChange` |

---

## 3. Composição, recomposição e a árvore de UI

```mermaid
flowchart LR
    A[Estado inicial] --> B[Composição inicial<br/>executa as funções e monta a árvore]
    B --> C[Tela exibida]
    C -->|usuário clica / dado chega| D[Estado muda]
    D --> E[Recomposição<br/>re-executa SÓ quem leu o estado]
    E --> C
```

- **Composição:** a primeira execução das funções, que cria a árvore de UI.
- **Recomposição:** quando um estado muda, o Compose re-executa **apenas** as funções que
  **leram** aquele estado. As demais são **puladas** (*skipped*).
- **Memoização posicional:** o Compose identifica cada chamada pela **posição no código**.
  É assim que `remember { }` sabe qual valor devolver em cada recomposição.
  Em loops e listas, use `key(...)` para dar uma identidade estável ([exemplo A01](03-avancado.md#a01--recomposição-e-estabilidade)).

> ⚠️ **Consequência prática:** o corpo de um Composable pode rodar dezenas de vezes por segundo
> (durante uma animação, por exemplo). Nunca crie objetos caros ali sem `remember`, e nunca
> faça trabalho pesado (I/O, rede) direto no corpo.

---

## 4. Estado: o motor da recomposição

```kotlin
var count by remember { mutableIntStateOf(0) }
//          │           └── cria um valor OBSERVÁVEL (o Compose sabe quando ele muda)
//          └── guarda esse objeto entre recomposições (senão seria recriado a cada vez)
```

| Peça | Para que serve |
|---|---|
| `mutableStateOf(x)` | Cria um `MutableState<T>`. Ler `.value` registra uma dependência; escrever agenda recomposição |
| `mutableIntStateOf`, `mutableFloatStateOf`... | Versões otimizadas para tipos primitivos (sem boxing) |
| `mutableStateListOf`, `mutableStateMapOf` | Coleções observáveis (`add`, `remove` disparam recomposição) |
| `remember { }` | Sobrevive à **recomposição** |
| `rememberSaveable { }` | Sobrevive também à **recriação da Activity** (girar a tela, mudar tema) |
| `derivedStateOf { }` | Estado calculado que só muda quando o **resultado** muda |
| `StateFlow` + `collectAsStateWithLifecycle()` | Estado vindo do ViewModel |

> 🧩 **Por que `var count = 0` não funciona?** O Compose não tem como saber que a variável mudou,
> então não recompõe. E, se algo mais causar recomposição, ela volta a 0. Veja isso ao vivo no
> [exemplo B09](01-basico.md#b09--estado-remember-e-mutablestateof).

---

## 5. As 3 fases de um quadro

Cada quadro (frame) passa por três fases, **nesta ordem**:

```mermaid
flowchart LR
    C["1. COMPOSIÇÃO<br/><i>O QUE mostrar</i><br/>executa os @Composable"] --> L["2. LAYOUT<br/><i>ONDE mostrar</i><br/>mede e posiciona"] --> D["3. DESENHO<br/><i>COMO mostrar</i><br/>pinta os pixels"]
```

Ler um estado **em uma fase** invalida só **aquela fase em diante**:

| Onde o estado é lido | O que é refeito |
|---|---|
| No corpo do Composable | Composição + layout + desenho |
| Em `Modifier.offset { }`, `Modifier.layout { }` | Layout + desenho |
| Em `Modifier.drawBehind { }`, `graphicsLayer { }`, `Canvas { }` | Só o desenho |

Essa é a base da otimização "**adiar leituras**" (*defer reads*), mostrada no
[exemplo A01](03-avancado.md#a01--recomposição-e-estabilidade).

---

## 6. Fluxo de dados unidirecional (UDF)

O padrão recomendado pelo Google para qualquer tela:

```mermaid
flowchart TB
    VM["ViewModel<br/>(dono do estado e da lógica)"] -- "uiState: StateFlow<UiState><br/>⬇ o estado DESCE" --> UI["UI @Composable<br/>(só desenha)"]
    UI -- "onEvent(...)<br/>⬆ os eventos SOBEM" --> VM
```

- O **estado desce** como parâmetros imutáveis.
- Os **eventos sobem** como callbacks (`onClick`, `onValueChange`, `onEvent`).
- Há **uma única fonte da verdade** para cada dado.

Na prática, isso vira o padrão **Route + Screen**:

```kotlin
@Composable
fun TodoRoute(viewModel: TodoViewModel = viewModel()) {       // conhece o ViewModel
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    TodoScreen(state = state, onEvent = viewModel::onEvent)
}

@Composable
fun TodoScreen(state: TodoUiState, onEvent: (TodoEvent) -> Unit) { /* só desenha */ }
```

Exemplo completo: [I04 — ViewModel + UDF](02-intermediario.md#i04--viewmodel--udf).

---

## 7. XML x Compose: tabela de equivalências

| XML / Views | Compose |
|---|---|
| `TextView` | `Text` |
| `EditText` | `TextField` / `OutlinedTextField` |
| `Button`, `ImageButton` | `Button`, `IconButton` |
| `ImageView` | `Image`, `Icon` |
| `LinearLayout (vertical)` | `Column` |
| `LinearLayout (horizontal)` | `Row` |
| `FrameLayout` | `Box` |
| `ConstraintLayout` | `ConstraintLayout` (lib `constraintlayout-compose`) ou `Row/Column/Box` |
| `RecyclerView` (lista) | `LazyColumn` / `LazyRow` |
| `RecyclerView` (grade) | `LazyVerticalGrid` |
| `ViewPager2` | `HorizontalPager` |
| `ScrollView` | `Modifier.verticalScroll(rememberScrollState())` |
| `CheckBox`, `Switch`, `RadioButton` | `Checkbox`, `Switch`, `RadioButton` |
| `SeekBar` | `Slider` |
| `ProgressBar` | `CircularProgressIndicator`, `LinearProgressIndicator` |
| `Toolbar` / `AppBarLayout` | `TopAppBar` dentro de `Scaffold` |
| `BottomNavigationView` | `NavigationBar` |
| `FloatingActionButton` | `FloatingActionButton` |
| `Snackbar.make(...)` | `SnackbarHostState.showSnackbar(...)` |
| `AlertDialog.Builder` | `AlertDialog(...)` controlado por estado |
| `BottomSheetDialogFragment` | `ModalBottomSheet` |
| `android:visibility="gone"` | `if (visivel) { ... }` ou `AnimatedVisibility` |
| `android:padding`, `layout_margin` | `Modifier.padding(...)` (antes/depois de `background` faz a diferença) |
| `layout_weight` | `Modifier.weight(...)` |
| `styles.xml` / `themes.xml` | `MaterialTheme(colorScheme, typography, shapes)` |
| `findViewById` / ViewBinding | Não existe: os dados entram por parâmetro |
| Navigation Component (XML) | Navigation Compose (`NavHost` + rotas `@Serializable`) |
| Custom View (`onMeasure`/`onDraw`) | `Layout { }` / `Canvas { }` / `Modifier.Node` |

---

## 8. Regras de ouro

1. **Composables são funções puras da UI**: recebem dados, emitem UI, sem efeitos colaterais.
2. **O estado desce, os eventos sobem.** Prefira componentes *stateless*.
3. **Uma fonte da verdade por dado.** Nunca duplique estado.
4. **`remember` para o que não deve ser recriado; `rememberSaveable` para o que deve sobreviver à rotação.**
5. **Efeitos colaterais só com APIs de efeito** (`LaunchedEffect`, `DisposableEffect`...).
6. **Sempre passe `modifier`** para os seus componentes e use `key` em listas.
7. **Use o tema** (`MaterialTheme.colorScheme`, `typography`) em vez de valores fixos.
8. **Meça antes de otimizar**: Layout Inspector e build *release*.

---

**Navegação:** [⬅ README](../README.md) · **00 Fundamentos** · [01 Básico ➡](01-basico.md)
