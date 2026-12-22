# 🧪 ComposePlayground

> App-catálogo com **34 exemplos executáveis** de Jetpack Compose, do básico ao avançado.
> Cada exemplo é um arquivo independente, comentado, com `@Preview`, e tem um capítulo correspondente em [`docs/`](../docs).

[⬅ Voltar ao README principal](../README.md)

---

## ▶️ Como rodar

1. Android Studio → **File › Open** → selecione a pasta **`ComposePlayground`** (não a raiz do repositório).
2. Aguarde o *Gradle Sync*.
3. Rode a configuração **app** em um emulador ou aparelho (Android 7.0+ / API 24).

Não precisa de Firebase nem de nenhuma chave: tudo roda offline.

```bash
# ou pela linha de comando, dentro de ComposePlayground/
./gradlew installDebug          # compila e instala
./gradlew test                  # testes de unidade (TodoViewModelTest)
./gradlew connectedAndroidTest  # testes de UI (TodoScreenTest), com emulador aberto
```

> 💡 Também dá para estudar **sem rodar**: abra qualquer arquivo de `examples/` e use o painel
> **Split/Design** para ver os previews.

---

## 🗂️ Estrutura

```
ComposePlayground/app/src/main/java/br/com/leotrevisol/composeplayground/
├── MainActivity.kt              ← única Activity: setContent { PlaygroundTheme { AppNavHost() } }
├── navigation/
│   ├── Routes.kt                ← rotas type-safe (@Serializable)
│   └── AppNavHost.kt            ← NavHost: Catálogo → Exemplo
├── catalog/
│   ├── Example.kt               ← modelo (id, nível, título, resumo, APIs, conteúdo)
│   ├── ExampleRegistry.kt       ← ⭐ lista de todos os exemplos (registre os novos aqui)
│   ├── CatalogScreen.kt         ← tela inicial com busca, filtros e stickyHeader
│   └── ExampleScreen.kt         ← moldura de cada exemplo (TopAppBar + painel ⓘ)
├── ui/
│   ├── theme/                   ← PlaygroundTheme (Color, Type, Shape, Theme)
│   └── components/              ← ExampleColumn, DemoSection, CodeHint, InfoPill...
└── examples/
    ├── basic/                   ← B01 … B11
    ├── intermediate/            ← I01 … I11 (+ todo/TodoViewModel.kt)
    └── advanced/                ← A01 … A12
```

---

## 📚 Exemplos

### 🟢 Básico — [guia](../docs/01-basico.md)

| # | Arquivo | Conteúdo |
|---|---|---|
| B01 | [`B01_HelloCompose.kt`](app/src/main/java/br/com/leotrevisol/composeplayground/examples/basic/B01_HelloCompose.kt) | `@Composable`, parâmetros, composição de funções, `@Preview` |
| B02 | [`B02_Text.kt`](app/src/main/java/br/com/leotrevisol/composeplayground/examples/basic/B02_Text.kt) | Tipografia, estilos, overflow, `AnnotatedString`, links |
| B03 | [`B03_Layouts.kt`](app/src/main/java/br/com/leotrevisol/composeplayground/examples/basic/B03_Layouts.kt) | `Column`/`Row`/`Box`, Arrangement interativo, `weight`, `FlowRow` |
| B04 | [`B04_Modifiers.kt`](app/src/main/java/br/com/leotrevisol/composeplayground/examples/basic/B04_Modifiers.kt) | Encadeamento, ordem, sliders ao vivo, formas |
| B05 | [`B05_Buttons.kt`](app/src/main/java/br/com/leotrevisol/composeplayground/examples/basic/B05_Buttons.kt) | Botões, FABs, chips, badges |
| B06 | [`B06_Images.kt`](app/src/main/java/br/com/leotrevisol/composeplayground/examples/basic/B06_Images.kt) | `Image` x `Icon`, `ContentScale`, recortes, filtros |
| B07 | [`B07_TextFields.kt`](app/src/main/java/br/com/leotrevisol/composeplayground/examples/basic/B07_TextFields.kt) | Campos, teclado, senha, foco, erro |
| B08 | [`B08_SelectionControls.kt`](app/src/main/java/br/com/leotrevisol/composeplayground/examples/basic/B08_SelectionControls.kt) | Checkbox, Switch, Radio, Slider, progresso |
| B09 | [`B09_StateBasics.kt`](app/src/main/java/br/com/leotrevisol/composeplayground/examples/basic/B09_StateBasics.kt) | `remember`, `mutableStateOf`, recomposição visível |
| B10 | [`B10_Lists.kt`](app/src/main/java/br/com/leotrevisol/composeplayground/examples/basic/B10_Lists.kt) | `LazyColumn`, `LazyRow`, `LazyVerticalGrid` |
| B11 | [`B11_Scaffold.kt`](app/src/main/java/br/com/leotrevisol/composeplayground/examples/basic/B11_Scaffold.kt) | `Scaffold`, TopAppBar, NavigationBar, FAB, Snackbar |

### 🔵 Intermediário — [guia](../docs/02-intermediario.md)

| # | Arquivo | Conteúdo |
|---|---|---|
| I01 | [`I01_StateHoisting.kt`](app/src/main/java/br/com/leotrevisol/composeplayground/examples/intermediate/I01_StateHoisting.kt) | Stateless x stateful, estado compartilhado |
| I02 | [`I02_SaveableState.kt`](app/src/main/java/br/com/leotrevisol/composeplayground/examples/intermediate/I02_SaveableState.kt) | `rememberSaveable`, `Saver`, state holder |
| I03 | [`I03_DerivedState.kt`](app/src/main/java/br/com/leotrevisol/composeplayground/examples/intermediate/I03_DerivedState.kt) | `derivedStateOf`, voltar ao topo |
| I04 | [`I04_ViewModelTodo.kt`](app/src/main/java/br/com/leotrevisol/composeplayground/examples/intermediate/I04_ViewModelTodo.kt) | ViewModel + UDF (lista de tarefas) |
| I05 | [`I05_AsyncUiState.kt`](app/src/main/java/br/com/leotrevisol/composeplayground/examples/intermediate/I05_AsyncUiState.kt) | Loading / Success / Error |
| I06 | [`I06_SideEffects.kt`](app/src/main/java/br/com/leotrevisol/composeplayground/examples/intermediate/I06_SideEffects.kt) | Todos os efeitos colaterais |
| I07 | [`I07_FormValidation.kt`](app/src/main/java/br/com/leotrevisol/composeplayground/examples/intermediate/I07_FormValidation.kt) | Cadastro com validação |
| I08 | [`I08_DialogsAndSheets.kt`](app/src/main/java/br/com/leotrevisol/composeplayground/examples/intermediate/I08_DialogsAndSheets.kt) | Diálogos, menus, bottom sheet, DatePicker |
| I09 | [`I09_Navigation.kt`](app/src/main/java/br/com/leotrevisol/composeplayground/examples/intermediate/I09_Navigation.kt) | Navegação type-safe com barra inferior |
| I10 | [`I10_Theming.kt`](app/src/main/java/br/com/leotrevisol/composeplayground/examples/intermediate/I10_Theming.kt) | ColorScheme, tipografia, modo escuro |
| I11 | [`I11_AdvancedLists.kt`](app/src/main/java/br/com/leotrevisol/composeplayground/examples/intermediate/I11_AdvancedLists.kt) | `stickyHeader`, `animateItem`, Pager |

### 🟣 Avançado — [guia](../docs/03-avancado.md)

| # | Arquivo | Conteúdo |
|---|---|---|
| A01 | [`A01_Recomposition.kt`](app/src/main/java/br/com/leotrevisol/composeplayground/examples/advanced/A01_Recomposition.kt) | Estabilidade, leituras adiadas, `key` |
| A02 | [`A02_CompositionLocal.kt`](app/src/main/java/br/com/leotrevisol/composeplayground/examples/advanced/A02_CompositionLocal.kt) | `CompositionLocal` próprio e do sistema |
| A03 | [`A03_AnimationBasics.kt`](app/src/main/java/br/com/leotrevisol/composeplayground/examples/advanced/A03_AnimationBasics.kt) | `animate*AsState`, `AnimatedVisibility`, `AnimatedContent` |
| A04 | [`A04_AdvancedAnimations.kt`](app/src/main/java/br/com/leotrevisol/composeplayground/examples/advanced/A04_AdvancedAnimations.kt) | `updateTransition`, infinitas, `Animatable` |
| A05 | [`A05_Canvas.kt`](app/src/main/java/br/com/leotrevisol/composeplayground/examples/advanced/A05_Canvas.kt) | Canvas, gráfico, desenho com o dedo |
| A06 | [`A06_CustomLayout.kt`](app/src/main/java/br/com/leotrevisol/composeplayground/examples/advanced/A06_CustomLayout.kt) | `Layout`, `Modifier.layout`, intrínsecos |
| A07 | [`A07_CustomModifiers.kt`](app/src/main/java/br/com/leotrevisol/composeplayground/examples/advanced/A07_CustomModifiers.kt) | Extensões, `drawWithCache`, `Modifier.Node` |
| A08 | [`A08_Gestures.kt`](app/src/main/java/br/com/leotrevisol/composeplayground/examples/advanced/A08_Gestures.kt) | Toques, arrastar, pinça, swipe-to-dismiss |
| A09 | [`A09_FlowsAndEffects.kt`](app/src/main/java/br/com/leotrevisol/composeplayground/examples/advanced/A09_FlowsAndEffects.kt) | `produceState`, `snapshotFlow`, debounce |
| A10 | [`A10_Interop.kt`](app/src/main/java/br/com/leotrevisol/composeplayground/examples/advanced/A10_Interop.kt) | `AndroidView`, `ComposeView` |
| A11 | [`A11_Accessibility.kt`](app/src/main/java/br/com/leotrevisol/composeplayground/examples/advanced/A11_Accessibility.kt) | Semântica e TalkBack |
| A12 | [`A12_AdaptiveLayout.kt`](app/src/main/java/br/com/leotrevisol/composeplayground/examples/advanced/A12_AdaptiveLayout.kt) | `BoxWithConstraints`, lista + detalhe |

---

## ➕ Como adicionar um exemplo novo

1. Crie `examples/<nivel>/X13_MeuExemplo.kt` com um `@Composable fun MeuExemploExample()` público.
   Use `ExampleColumn { DemoSection(...) { ... } }` para manter o visual padrão.
2. Registre em [`ExampleRegistry.kt`](app/src/main/java/br/com/leotrevisol/composeplayground/catalog/ExampleRegistry.kt):
   ```kotlin
   Example(
       id = "A13", level = Level.ADVANCED,
       title = "Meu exemplo",
       summary = "O que ele ensina.",
       apis = listOf("ApiX", "ApiY")
   ) { MeuExemploExample() }
   ```
3. Pronto: ele aparece no catálogo, na busca e ganha rota própria.

---

## 🧰 Stack

| | Versão |
|---|---|
| Kotlin | 2.0.21 (plugin `kotlin-compose` + `kotlin-serialization`) |
| Android Gradle Plugin | 8.9.1 · Gradle 8.11.1 |
| Compose BoM | 2024.12.01 (Material 3) |
| Navigation Compose | 2.8.5 (rotas type-safe) |
| Lifecycle | 2.8.7 (`viewModel()`, `collectAsStateWithLifecycle`) |
| compileSdk / minSdk | 35 / 24 |

[⬅ Voltar ao README principal](../README.md)
