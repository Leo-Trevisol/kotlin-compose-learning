# 🟢 Nível Básico

> Composables, layouts, `Modifier`, componentes do Material 3 e estado local.
> Cada seção tem um exemplo **executável** no app [`ComposePlayground`](../ComposePlayground)
> (abra o app e procure pelo código, ex.: **B03**).

**Navegação:** [⬅ 00 Fundamentos](00-como-o-compose-funciona.md) · **01 Básico** · [02 Intermediário ➡](02-intermediario.md)

---

## Índice

| # | Tópico | O que você aprende |
|---|---|---|
| B01 | [Olá, Compose!](#b01--olá-compose) | `@Composable`, parâmetros, `@Preview`, `setContent` |
| B02 | [Text e estilos](#b02--text-e-estilos) | Tipografia, `AnnotatedString`, links, `stringResource` |
| B03 | [Layouts: Column, Row e Box](#b03--layouts-column-row-e-box) | `Arrangement`, `Alignment`, `weight`, `FlowRow` |
| B04 | [Modifier](#b04--modifier) | Encadeamento, ordem, tamanhos, formas |
| B05 | [Botões, ícones e chips](#b05--botões-ícones-e-chips) | Hierarquia de botões, FABs, chips, badges |
| B06 | [Imagens e formas](#b06--imagens-e-formas) | `Image` x `Icon`, `ContentScale`, `clip` |
| B07 | [Campos de texto](#b07--campos-de-texto) | Campo controlado, teclado, foco, senha |
| B08 | [Controles de seleção](#b08--controles-de-seleção) | `Checkbox`, `Switch`, `RadioButton`, `Slider` |
| B09 | [Estado: remember e mutableStateOf](#b09--estado-remember-e-mutablestateof) | Por que a tela atualiza |
| B10 | [Listas: LazyColumn, LazyRow e grades](#b10--listas-lazycolumn-lazyrow-e-grades) | Listas preguiçosas e `key` |
| B11 | [Scaffold e estrutura de tela](#b11--scaffold-e-estrutura-de-tela) | TopAppBar, NavigationBar, FAB, Snackbar |

> 📁 Todos os arquivos estão em
> [`ComposePlayground/app/src/main/java/.../examples/basic/`](../ComposePlayground/app/src/main/java/br/com/leotrevisol/composeplayground/examples/basic)

---

## B01 — Olá, Compose!

Uma tela Compose é feita de **funções** anotadas com `@Composable`, que chamam outras funções composable.

```kotlin
@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(text = "Olá, $name!", modifier = modifier)
}

// A ponte entre a Activity e o Compose
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()               // desenha atrás das barras do sistema
        setContent {                     // daqui para baixo é tudo Compose
            PlaygroundTheme {
                Greeting("Leo")
            }
        }
    }
}
```

**@Preview** renderiza o composable no Android Studio sem rodar o app. Pode ter vários:

```kotlin
@Preview(name = "Claro", showBackground = true)
@Preview(name = "Escuro", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Fonte grande", fontScale = 1.5f)
@Composable
private fun GreetingPreview() {
    PlaygroundTheme { Greeting("Leo") }
}
```

| Parâmetro do `@Preview` | Para quê |
|---|---|
| `showBackground = true` | Fundo branco atrás do componente |
| `uiMode = UI_MODE_NIGHT_YES` | Simula modo escuro |
| `fontScale = 1.5f` | Simula fonte grande (acessibilidade) |
| `widthDp`, `heightDp` | Tamanho do preview |
| `device = Devices.PIXEL_7` / `TABLET` | Simula um aparelho |
| `showSystemUi = true` | Mostra status bar e barra de navegação |

▶ **Código:** [`B01_HelloCompose.kt`](../ComposePlayground/app/src/main/java/br/com/leotrevisol/composeplayground/examples/basic/B01_HelloCompose.kt)

---

## B02 — Text e estilos

```kotlin
Text(
    text = "Olá",
    style = MaterialTheme.typography.titleLarge,  // ✅ prefira estilos do tema
    color = MaterialTheme.colorScheme.primary,
    fontWeight = FontWeight.Bold,
    textAlign = TextAlign.Center,
    maxLines = 2,
    overflow = TextOverflow.Ellipsis              // "..." quando não couber
)
```

| Parâmetro | Exemplo | Observação |
|---|---|---|
| `style` | `MaterialTheme.typography.bodyLarge` | Base do texto; os demais parâmetros sobrescrevem |
| `fontSize` | `18.sp` | Use **sp** em texto: respeita a fonte do usuário |
| `fontWeight` / `fontStyle` | `FontWeight.Bold` / `FontStyle.Italic` | |
| `fontFamily` | `FontFamily.Monospace` | Ou uma fonte de `res/font` |
| `textDecoration` | `TextDecoration.Underline` / `LineThrough` | |
| `letterSpacing`, `lineHeight` | `2.sp`, `24.sp` | |
| `maxLines` + `overflow` | `1` + `TextOverflow.Ellipsis` | Evita texto quebrando o layout |

**Vários estilos no mesmo texto** e **links clicáveis**:

```kotlin
Text(buildAnnotatedString {
    append("Compose é ")
    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("declarativo") }
    append(". Leia a ")
    withLink(LinkAnnotation.Url("https://developer.android.com/compose")) { append("documentação") }
})
```

- Texto **selecionável**: envolva com `SelectionContainer { Text(...) }`.
- Texto **fixo** do app: `Text(stringResource(R.string.titulo))` (facilita tradução).

▶ **Código:** [`B02_Text.kt`](../ComposePlayground/app/src/main/java/br/com/leotrevisol/composeplayground/examples/basic/B02_Text.kt)

---

## B03 — Layouts: Column, Row e Box

| Layout | Organiza | Equivalente XML |
|---|---|---|
| `Column` | Na **vertical** | `LinearLayout` vertical |
| `Row` | Na **horizontal** | `LinearLayout` horizontal |
| `Box` | **Empilhado** (um sobre o outro) | `FrameLayout` |
| `FlowRow` / `FlowColumn` | Quebra a linha quando não cabe | `ChipGroup` / `FlexboxLayout` |

**Arrangement** distribui no eixo **principal**; **Alignment** alinha no eixo **cruzado**:

```
Column:  verticalArrangement ↕      horizontalAlignment ↔
Row:     horizontalArrangement ↔    verticalAlignment ↕
```

| Arrangement | Efeito (Row) |
|---|---|
| `Start` / `Center` / `End` | Agrupa no início / centro / fim |
| `SpaceBetween` | Primeiro e último nas pontas, espaço igual entre os demais |
| `SpaceAround` | Espaço igual ao redor de cada item (metade nas pontas) |
| `SpaceEvenly` | Espaço exatamente igual em todos os vãos |
| `spacedBy(8.dp)` | Espaço fixo entre itens ⭐ (o mais usado) |

```kotlin
Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalAlignment = Alignment.CenterVertically
) {
    Icon(Icons.Filled.Person, contentDescription = null)
    Text("Leo", modifier = Modifier.weight(1f))   // ocupa todo o espaço que sobrar
    Text("online")
}

Box(Modifier.size(120.dp)) {
    Image(...)                                       // fundo
    Text("Novo", Modifier.align(Alignment.TopEnd))   // em cima, no canto
}
```

> 💡 `Spacer(Modifier.weight(1f))` dentro de uma `Row` empurra o que vem depois para o fim da linha.

▶ **Código (interativo: troque o Arrangement com chips):** [`B03_Layouts.kt`](../ComposePlayground/app/src/main/java/br/com/leotrevisol/composeplayground/examples/basic/B03_Layouts.kt)

---

## B04 — Modifier

`Modifier` é uma **cadeia ordenada** de instruções: tamanho, espaçamento, fundo, clique, desenho...

```kotlin
Box(
    Modifier
        .size(200.dp, 64.dp)
        .clip(RoundedCornerShape(16.dp))
        .background(MaterialTheme.colorScheme.primaryContainer)
        .clickable { /* ... */ }
        .padding(12.dp)
)
```

### ⚠️ A ordem importa

```kotlin
Modifier.padding(16.dp).background(cor)   // espaço FORA do fundo (margem)
Modifier.background(cor).padding(16.dp)   // espaço DENTRO do fundo (padding)
Modifier.clickable{}.clip(shape)          // ripple vaza da forma ❌
Modifier.clip(shape).clickable{}          // ripple respeita a forma ✅
```

### Modifiers mais usados

| Categoria | Modifiers |
|---|---|
| **Tamanho** | `size`, `width`, `height`, `fillMaxSize`, `fillMaxWidth(0.5f)`, `wrapContentSize`, `sizeIn`, `defaultMinSize`, `aspectRatio`, `weight` (em Row/Column) |
| **Espaço** | `padding`, `offset`, `systemBarsPadding`, `imePadding` |
| **Aparência** | `background`, `border`, `clip`, `shadow`, `alpha`, `rotate`, `scale`, `graphicsLayer` |
| **Interação** | `clickable`, `toggleable`, `selectable`, `draggable`, `pointerInput` |
| **Rolagem** | `verticalScroll`, `horizontalScroll`, `nestedScroll` |
| **Posição** | `align` (Box/Row/Column), `zIndex` |
| **Desenho** | `drawBehind`, `drawWithContent`, `drawWithCache` |
| **Semântica/testes** | `semantics`, `testTag` |

### Convenção: todo componente aceita `modifier`

```kotlin
@Composable
fun Tag(text: String, modifier: Modifier = Modifier) {   // padrão vazio
    Text(text, modifier = modifier.padding(8.dp))         // aplicado no elemento RAIZ
}
Tag("Kotlin", Modifier.fillMaxWidth())                    // quem usa decide o tamanho
```

▶ **Código (sliders ao vivo):** [`B04_Modifiers.kt`](../ComposePlayground/app/src/main/java/br/com/leotrevisol/composeplayground/examples/basic/B04_Modifiers.kt)

---

## B05 — Botões, ícones e chips

| Componente | Ênfase | Quando usar |
|---|---|---|
| `Button` | Alta | Ação principal da tela (uma por tela) |
| `FilledTonalButton` | Média-alta | Ação importante secundária |
| `OutlinedButton` | Média | Ações alternativas |
| `TextButton` | Baixa | "Cancelar", ações em diálogos |
| `ElevatedButton` | Média | Sobre fundos coloridos |
| `IconButton` / `FilledIconButton` | — | Ações só com ícone (sempre com `contentDescription`) |
| `IconToggleButton` | — | Liga/desliga (favoritar) |
| `FloatingActionButton` (+ Small/Large/Extended) | Máxima | Ação mais importante, no slot do `Scaffold` |
| `AssistChip` / `FilterChip` / `InputChip` / `SuggestionChip` | — | Atalhos, filtros, itens digitados, sugestões |
| `BadgedBox` + `Badge` | — | Contadores sobre ícones |

```kotlin
Button(onClick = { enviar() }) {
    Icon(Icons.AutoMirrored.Filled.Send, null, Modifier.size(ButtonDefaults.IconSize))
    Spacer(Modifier.size(ButtonDefaults.IconSpacing))
    Text("Enviar")
}

BadgedBox(badge = { Badge { Text("3") } }) {
    Icon(Icons.Filled.Notifications, contentDescription = "Notificações")
}
```

> 📦 Os ícones de `Icons.Filled.*` vêm de `material-icons-core` (um conjunto pequeno).
> Para os ~2000 ícones, adicione `material-icons-extended` (aumenta o tamanho do app; ative o R8).

▶ **Código:** [`B05_Buttons.kt`](../ComposePlayground/app/src/main/java/br/com/leotrevisol/composeplayground/examples/basic/B05_Buttons.kt)

---

## B06 — Imagens e formas

```kotlin
Icon(Icons.Filled.Star, contentDescription = "Favorito")       // tingido com a cor do conteúdo

Image(
    painter = painterResource(R.drawable.foto),                 // PNG, WebP ou Vector Drawable
    contentDescription = "Foto de perfil",                      // null se for decorativa
    contentScale = ContentScale.Crop,
    modifier = Modifier.size(64.dp).clip(CircleShape)
)
```

| `ContentScale` | Resultado |
|---|---|
| `Crop` | Preenche a área inteira e corta o excesso (fotos de perfil, capas) |
| `Fit` | Mostra a imagem inteira, pode sobrar espaço |
| `FillBounds` | Estica para preencher (distorce) |
| `Inside` | Como `Fit`, mas nunca aumenta além do tamanho original |
| `FillWidth` / `FillHeight` | Preenche uma dimensão |
| `None` | Tamanho original, sem escala |

**Imagens da internet** precisam de uma biblioteca, normalmente o **Coil**:

```kotlin
// implementation("io.coil-kt:coil-compose:2.7.0") + permissão INTERNET
AsyncImage(model = url, contentDescription = null, contentScale = ContentScale.Crop)
```

▶ **Código:** [`B06_Images.kt`](../ComposePlayground/app/src/main/java/br/com/leotrevisol/composeplayground/examples/basic/B06_Images.kt)

---

## B07 — Campos de texto

O `TextField` é **controlado**: ele **não guarda o texto**. Você passa o valor e atualiza no callback.

```kotlin
var email by remember { mutableStateOf("") }

OutlinedTextField(
    value = email,
    onValueChange = { email = it.trim() },          // dá para filtrar/formatar aqui
    label = { Text("E-mail") },
    leadingIcon = { Icon(Icons.Filled.Email, null) },
    supportingText = { Text("Usaremos para login") },
    isError = email.isNotEmpty() && "@" !in email,
    singleLine = true,
    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
    keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
    modifier = Modifier.fillMaxWidth()
)
```

| Preciso de... | Use |
|---|---|
| Teclado numérico/e-mail/telefone | `KeyboardOptions(keyboardType = KeyboardType.Number)` |
| Botão "Próximo"/"Concluir"/"Enviar" no teclado | `imeAction = ImeAction.Next/Done/Send` + `KeyboardActions` |
| Esconder a senha | `visualTransformation = PasswordVisualTransformation()` |
| Focar um campo por código | `val fr = remember { FocusRequester() }` + `Modifier.focusRequester(fr)` + `fr.requestFocus()` |
| Fechar o teclado | `LocalFocusManager.current.clearFocus()` |
| Aceitar só números | `onValueChange = { if (it.all(Char::isDigit)) valor = it }` |
| Limite de caracteres | `onValueChange = { if (it.length <= 60) bio = it }` |

▶ **Código:** [`B07_TextFields.kt`](../ComposePlayground/app/src/main/java/br/com/leotrevisol/composeplayground/examples/basic/B07_TextFields.kt)

---

## B08 — Controles de seleção

Todos seguem o padrão **valor + callback**:

```kotlin
Checkbox(checked = aceito, onCheckedChange = { aceito = it })
Switch(checked = wifi, onCheckedChange = { wifi = it })
RadioButton(selected = opcao == "A", onClick = { opcao = "A" })
Slider(value = volume, onValueChange = { volume = it }, valueRange = 0f..100f, steps = 9)
RangeSlider(value = faixa, onValueChange = { faixa = it }, valueRange = 0f..100f)
LinearProgressIndicator(progress = { 0.7f })      // determinado
CircularProgressIndicator()                       // indeterminado
```

**Dica de UX e acessibilidade:** deixe a **linha inteira** clicável e passe `null` para o controle:

```kotlin
Row(
    Modifier
        .fillMaxWidth()
        .toggleable(value = checked, role = Role.Checkbox, onValueChange = { checked = it })
) {
    Checkbox(checked = checked, onCheckedChange = null)   // quem trata o clique é a Row
    Text("Lembrar de mim")
}
```

Para RadioButtons, envolva o grupo com `Modifier.selectableGroup()` e use `Modifier.selectable(...)` em cada linha.

▶ **Código:** [`B08_SelectionControls.kt`](../ComposePlayground/app/src/main/java/br/com/leotrevisol/composeplayground/examples/basic/B08_SelectionControls.kt)

---

## B09 — Estado: remember e mutableStateOf

```kotlin
// ❌ Não atualiza a tela (e volta a 0 em toda recomposição)
var count = 0

// ✅ Observável + lembrado entre recomposições
var count by remember { mutableIntStateOf(0) }
```

### Três formas equivalentes de declarar

```kotlin
val state = remember { mutableIntStateOf(0) }       // state.intValue
var count by remember { mutableIntStateOf(0) }      // count++     ⭐ a mais usada
val (text, setText) = remember { mutableStateOf("") } // setText("x")
```

> O `by` precisa de `import androidx.compose.runtime.getValue` e `setValue`
> (o Android Studio sugere com Alt+Enter).

### Recalcular só quando algo mudar

```kotlin
val resultado = remember(palavra) { calculoCaro(palavra) }   // roda de novo só se "palavra" mudar
```

### Listas

```kotlin
val frutas = remember { mutableStateListOf("Maçã", "Banana") }
frutas.add("Uva")   // ✅ recompõe

var frutas by remember { mutableStateOf(listOf("Maçã")) }
frutas = frutas + "Uva"   // ✅ também funciona: lista imutável substituída

val frutas = remember { mutableStateOf(mutableListOf("Maçã")) }
frutas.value.add("Uva")   // ❌ NÃO recompõe: o Compose não vê mudanças dentro da lista
```

| API | Sobrevive a | Use para |
|---|---|---|
| `remember` | Recomposição | Estado temporário de UI (menu aberto, animação) |
| `rememberSaveable` | Recomposição + rotação + morte do processo | Texto digitado, aba selecionada |
| ViewModel | Rotação (não a morte do processo, a menos que use `SavedStateHandle`) | Dados da tela, lógica |

▶ **Código (com contador de recomposições):** [`B09_StateBasics.kt`](../ComposePlayground/app/src/main/java/br/com/leotrevisol/composeplayground/examples/basic/B09_StateBasics.kt)

---

## B10 — Listas: LazyColumn, LazyRow e grades

```kotlin
LazyColumn(
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp)
) {
    item { Text("Cabeçalho") }                              // item avulso
    items(contatos, key = { it.id }) { contato ->           // vários itens
        ContactRow(contato)
    }
    itemsIndexed(outros) { index, item -> /* ... */ }       // com índice
}

LazyVerticalGrid(columns = GridCells.Adaptive(minSize = 120.dp)) {
    items(fotos, key = { it.id }) { FotoCard(it) }
}
```

| Componente | Quando usar |
|---|---|
| `Column` + `forEach` | Poucos itens fixos (compõe todos de uma vez) |
| `LazyColumn` / `LazyRow` | Listas grandes ou dinâmicas (compõe só o visível) |
| `LazyVerticalGrid` / `LazyHorizontalGrid` | Grades |
| `LazyVerticalStaggeredGrid` | Grade estilo Pinterest (alturas diferentes) |

> ⚠️ **Erro clássico:** colocar uma `LazyColumn` dentro de uma `Column` com `verticalScroll`.
> O app quebra com *"measured with an infinity maximum height"*. Solução: dê altura fixa à lista,
> ou (melhor) transforme a tela inteira em uma única `LazyColumn` com `item { }` para o cabeçalho.

> 🔑 **Sempre que puder, passe `key`.** Sem ela, ao inserir/remover itens o estado (ex.: checkbox
> marcado) pode "pular" para o item errado e as animações não funcionam.

▶ **Código:** [`B10_Lists.kt`](../ComposePlayground/app/src/main/java/br/com/leotrevisol/composeplayground/examples/basic/B10_Lists.kt)

---

## B11 — Scaffold e estrutura de tela

O `Scaffold` posiciona as peças padrão de uma tela Material e calcula os espaçamentos:

```kotlin
val snackbarHostState = remember { SnackbarHostState() }
val scope = rememberCoroutineScope()

Scaffold(
    topBar = { TopAppBar(title = { Text("Notas") }) },
    bottomBar = { NavigationBar { /* NavigationBarItem(...) */ } },
    floatingActionButton = {
        FloatingActionButton(onClick = {
            scope.launch { snackbarHostState.showSnackbar("Nota criada", actionLabel = "Desfazer") }
        }) { Icon(Icons.Filled.Add, contentDescription = "Adicionar") }
    },
    snackbarHost = { SnackbarHost(snackbarHostState) }
) { innerPadding ->
    LazyColumn(Modifier.padding(innerPadding)) { /* ... */ }   // ⚠️ SEMPRE aplique o innerPadding
}
```

| Slot | Componentes típicos |
|---|---|
| `topBar` | `TopAppBar`, `CenterAlignedTopAppBar`, `MediumTopAppBar`, `LargeTopAppBar` |
| `bottomBar` | `NavigationBar`, `BottomAppBar` |
| `floatingActionButton` | `FloatingActionButton`, `ExtendedFloatingActionButton` |
| `snackbarHost` | `SnackbarHost(state)` |
| conteúdo | Recebe `innerPadding` com o espaço das barras |

> `showSnackbar` é uma função **suspend** (espera o usuário ou o tempo acabar). Por isso é
> chamada dentro de `scope.launch { }`. Ela retorna `SnackbarResult.ActionPerformed` se o
> usuário tocou na ação ("Desfazer").

▶ **Código:** [`B11_Scaffold.kt`](../ComposePlayground/app/src/main/java/br/com/leotrevisol/composeplayground/examples/basic/B11_Scaffold.kt)

---

## ✅ Checklist do nível básico

- [ ] Sei criar um `@Composable` com parâmetros e `@Preview`.
- [ ] Sei montar telas com `Column`, `Row`, `Box`, `Arrangement`, `Alignment` e `weight`.
- [ ] Entendo que a ordem dos modifiers muda o resultado.
- [ ] Uso `MaterialTheme.typography` e `colorScheme` em vez de valores fixos.
- [ ] Sei por que `var x = 0` não funciona e uso `remember { mutableStateOf() }`.
- [ ] Sei usar `LazyColumn` com `key`.
- [ ] Monto uma tela com `Scaffold` e aplico o `innerPadding`.

**Próximo passo:** [02 — Intermediário ➡](02-intermediario.md)

---

**Navegação:** [⬅ 00 Fundamentos](00-como-o-compose-funciona.md) · **01 Básico** · [02 Intermediário ➡](02-intermediario.md)
