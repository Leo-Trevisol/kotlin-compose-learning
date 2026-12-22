<div align="center">

# 📱 Kotlin Compose Learning

**Guia prático de Jetpack Compose, do zero ao avançado.**
34 exemplos executáveis, 3 apps de estudo e documentação completa em português.

[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-BoM%202024.12-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)
[![Material 3](https://img.shields.io/badge/Material%20Design-3-757575?logo=materialdesign&logoColor=white)](https://m3.material.io/)
[![Android](https://img.shields.io/badge/API-24%2B-3DDC84?logo=android&logoColor=white)](https://developer.android.com/)
[![Idioma](https://img.shields.io/badge/idioma-PT--BR-009C3B)](#)
[![Licença](https://img.shields.io/badge/licen%C3%A7a-MIT-blue)](LICENSE)

[**Começar**](#-começando) · [**Trilha de estudo**](#-trilha-de-estudo) · [**Exemplos**](#-todos-os-exemplos) · [**Projetos**](#-projetos) · [**Cheat sheet**](docs/04-cheatsheet.md)

</div>

---

## ✨ O que tem neste repositório

<table>
<tr>
<td width="33%" valign="top">

### 📚 Guias
Capítulos em `docs/`, do básico ao avançado, cada um com explicação, tabelas de API, trechos de
código e erros comuns.

➡ [Começar pelos fundamentos](docs/00-como-o-compose-funciona.md)

</td>
<td width="33%" valign="top">

### 🧪 Playground
Um app-catálogo com **34 exemplos interativos**, com busca, filtros por nível e um painel ⓘ
explicando cada um. Também tem testes de unidade e de UI.

➡ [ComposePlayground](ComposePlayground)

</td>
<td width="33%" valign="top">

### 📱 Apps de estudo
Dois apps reais com Firebase, refatorados para as boas práticas atuais: **TasksList** (tarefas)
e **Voos Compose** (reserva de passagens).

➡ [Ver projetos](#-projetos)

</td>
</tr>
</table>

---

## 🧭 Trilha de estudo

Siga na ordem. Em cada etapa: **leia o guia → rode o exemplo no app → altere o código** e veja o que acontece.

```mermaid
flowchart LR
    F["🧠 00<br/>Fundamentos<br/><sub>como o Compose pensa</sub>"] --> B["🟢 01<br/>Básico<br/><sub>B01–B11</sub>"]
    B --> I["🔵 02<br/>Intermediário<br/><sub>I01–I11</sub>"]
    I --> A["🟣 03<br/>Avançado<br/><sub>A01–A12</sub>"]
    A --> P["📱 Projetos<br/><sub>TasksList · Voos</sub>"]
    B -.-> P
```

| Etapa | Guia | Você vai aprender | Pré-requisito |
|:---:|---|---|---|
| 🧠 | [**00 — Como o Compose funciona**](docs/00-como-o-compose-funciona.md) | Declarativo x imperativo, composição, recomposição, estado, as 3 fases, UDF, tabela XML → Compose | Kotlin básico |
| 🟢 | [**01 — Básico**](docs/01-basico.md) | Composables, `@Preview`, layouts, `Modifier`, Text, botões, imagens, campos, estado, listas, `Scaffold` | 00 |
| 🔵 | [**02 — Intermediário**](docs/02-intermediario.md) | State hoisting, `rememberSaveable`, `derivedStateOf`, ViewModel + UDF, UiState, efeitos, formulários, diálogos, navegação, tema | 01 |
| 🟣 | [**03 — Avançado**](docs/03-avancado.md) | Recomposição e estabilidade, CompositionLocal, animações, Canvas, layouts e modifiers customizados, gestos, Flows, interop, acessibilidade, adaptativo, testes | 02 |
| ⚡ | [**04 — Cheat sheet**](docs/04-cheatsheet.md) | Referência rápida de todas as APIs + **tabela de erros comuns** | — |
| 🛠️ | [**05 — Setup e ferramentas**](docs/05-setup-e-ferramentas.md) | Criar/configurar projeto, Gradle, BoM, comandos `./gradlew`, Layout Inspector, atalhos | — |

---

## 🚀 Começando

### Pré-requisitos

- **Android Studio** recente (Ladybug ou mais novo) com o **JDK 17** que vem embutido
- **Android SDK 35** (o Android Studio instala no primeiro *sync*)
- Um emulador ou aparelho com **Android 7.0+** (API 24)

### Passo a passo

```bash
git clone https://github.com/Leo-Trevisol/kotlin-compose-learning.git
```

1. No Android Studio, use **File › Open** e escolha a pasta de **um** dos projetos (ex.: `ComposePlayground`).
   Cada pasta é um projeto Gradle independente; abrir a raiz do repositório não funciona.
2. Espere o **Gradle Sync** terminar.
3. Clique em ▶ **Run 'app'**.

| Projeto | Abrir a pasta | Precisa de Firebase? |
|---|---|:---:|
| 🧪 Playground (comece por aqui) | `ComposePlayground/` | ❌ Não |
| ✅ TasksList | `KotlinComposeLearning/` | ✔️ Firestore |
| ✈️ Voos Compose | `NewAppCompose/` | ✔️ Realtime Database |

<details>
<summary><b>⌨️ Comandos úteis pela linha de comando</b></summary>

```bash
cd ComposePlayground
./gradlew installDebug          # compila e instala no aparelho/emulador
./gradlew test                  # testes de unidade (JVM)
./gradlew connectedAndroidTest  # testes de UI (precisa de emulador aberto)
./gradlew lint                  # análise estática
./gradlew clean                 # limpa os arquivos gerados
```

No Windows, troque `./gradlew` por `gradlew.bat`. Lista completa em [05 — Setup e ferramentas](docs/05-setup-e-ferramentas.md#5-comandos-do-gradle).

</details>

---

## ⚡ Compose em 30 segundos

```kotlin
@Composable                                            // 1. UI é uma função
fun Contador(modifier: Modifier = Modifier) {
    var cliques by remember { mutableIntStateOf(0) }   // 2. estado observável e lembrado

    Column(                                            // 3. layouts são funções também
        modifier = modifier.padding(16.dp),            // 4. Modifier configura tamanho, espaço, clique...
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Você clicou $cliques vezes", style = MaterialTheme.typography.titleMedium)
        Button(onClick = { cliques++ }) {              // 5. mudou o estado → a tela se atualiza sozinha
            Text("Clique aqui")
        }
    }
}

@Preview(showBackground = true)                        // 6. veja no Android Studio sem rodar o app
@Composable
private fun ContadorPreview() = Contador()
```

> **UI = f(estado).** Você não manda a tela mudar: muda o estado, e o Compose recompõe só o que
> depende dele. Entenda o porquê em [00 — Como o Compose funciona](docs/00-como-o-compose-funciona.md).

---

## 📋 Todos os exemplos

Todos estão no app **ComposePlayground**. Abra o app, toque no exemplo e use o ícone ⓘ para ver o resumo.

<details open>
<summary><b>🟢 Básico (11)</b>: <a href="docs/01-basico.md">guia</a></summary>

| # | Exemplo | Principais APIs |
|:---:|---|---|
| B01 | [Olá, Compose!](docs/01-basico.md#b01--olá-compose) | `@Composable`, `@Preview`, `setContent` |
| B02 | [Text e estilos](docs/01-basico.md#b02--text-e-estilos) | `Text`, `TextStyle`, `buildAnnotatedString`, `LinkAnnotation` |
| B03 | [Layouts: Column, Row e Box](docs/01-basico.md#b03--layouts-column-row-e-box) | `Arrangement`, `Alignment`, `weight`, `FlowRow` |
| B04 | [Modifier](docs/01-basico.md#b04--modifier) | `padding`, `background`, `border`, `clip`, `clickable` |
| B05 | [Botões, ícones e chips](docs/01-basico.md#b05--botões-ícones-e-chips) | `Button`, `IconButton`, `FAB`, `FilterChip`, `BadgedBox` |
| B06 | [Imagens e formas](docs/01-basico.md#b06--imagens-e-formas) | `Image`, `Icon`, `ContentScale`, `CircleShape` |
| B07 | [Campos de texto](docs/01-basico.md#b07--campos-de-texto) | `OutlinedTextField`, `KeyboardOptions`, `FocusRequester` |
| B08 | [Controles de seleção](docs/01-basico.md#b08--controles-de-seleção) | `Checkbox`, `Switch`, `RadioButton`, `Slider` |
| B09 | [Estado: remember e mutableStateOf](docs/01-basico.md#b09--estado-remember-e-mutablestateof) | `remember`, `mutableStateOf`, `mutableStateListOf` |
| B10 | [Listas](docs/01-basico.md#b10--listas-lazycolumn-lazyrow-e-grades) | `LazyColumn`, `LazyRow`, `LazyVerticalGrid`, `key` |
| B11 | [Scaffold](docs/01-basico.md#b11--scaffold-e-estrutura-de-tela) | `Scaffold`, `TopAppBar`, `NavigationBar`, `SnackbarHost` |

</details>

<details open>
<summary><b>🔵 Intermediário (11)</b>: <a href="docs/02-intermediario.md">guia</a></summary>

| # | Exemplo | Principais APIs |
|:---:|---|---|
| I01 | [State hoisting](docs/02-intermediario.md#i01--state-hoisting) | stateless, `value + onValueChange` |
| I02 | [rememberSaveable e state holders](docs/02-intermediario.md#i02--remembersaveable-e-state-holders) | `rememberSaveable`, `listSaver`, `@Stable` |
| I03 | [derivedStateOf](docs/02-intermediario.md#i03--derivedstateof) | `derivedStateOf`, `LazyListState` |
| I04 | [ViewModel + UDF](docs/02-intermediario.md#i04--viewmodel--udf) | `ViewModel`, `StateFlow`, `collectAsStateWithLifecycle` |
| I05 | [Carregando, sucesso e erro](docs/02-intermediario.md#i05--carregando-sucesso-e-erro) | `sealed interface`, `viewModelScope`, `Crossfade` |
| I06 | [Efeitos colaterais](docs/02-intermediario.md#i06--efeitos-colaterais) | `LaunchedEffect`, `DisposableEffect`, `SideEffect` |
| I07 | [Formulário com validação](docs/02-intermediario.md#i07--formulário-com-validação) | `isError`, `supportingText`, `FocusManager` |
| I08 | [Diálogos, menus e bottom sheet](docs/02-intermediario.md#i08--diálogos-menus-e-bottom-sheet) | `AlertDialog`, `DropdownMenu`, `ModalBottomSheet`, `DatePicker` |
| I09 | [Navegação type-safe](docs/02-intermediario.md#i09--navegação-type-safe) | `NavHost`, `@Serializable`, `toRoute`, `popUpTo` |
| I10 | [Tema e Material 3](docs/02-intermediario.md#i10--tema-e-material-3) | `MaterialTheme`, `colorScheme`, `dynamicColor` |
| I11 | [Listas avançadas e Pager](docs/02-intermediario.md#i11--listas-avançadas-e-pager) | `stickyHeader`, `animateItem`, `HorizontalPager` |

</details>

<details open>
<summary><b>🟣 Avançado (12)</b>: <a href="docs/03-avancado.md">guia</a></summary>

| # | Exemplo | Principais APIs |
|:---:|---|---|
| A01 | [Recomposição e estabilidade](docs/03-avancado.md#a01--recomposição-e-estabilidade) | skipping, `@Stable`, `@Immutable`, `key`, `graphicsLayer` |
| A02 | [CompositionLocal](docs/03-avancado.md#a02--compositionlocal) | `compositionLocalOf`, `CompositionLocalProvider` |
| A03 | [Animações: o essencial](docs/03-avancado.md#a03--animações-o-essencial) | `animate*AsState`, `AnimatedVisibility`, `AnimatedContent` |
| A04 | [Animações avançadas](docs/03-avancado.md#a04--animações-avançadas) | `updateTransition`, `rememberInfiniteTransition`, `Animatable` |
| A05 | [Canvas e desenho](docs/03-avancado.md#a05--canvas-e-desenho) | `Canvas`, `drawArc`, `drawBehind`, `Path` |
| A06 | [Layouts customizados](docs/03-avancado.md#a06--layouts-customizados) | `Layout`, `Modifier.layout`, `IntrinsicSize` |
| A07 | [Modifiers customizados](docs/03-avancado.md#a07--modifiers-customizados) | `Modifier.Node`, `DrawModifierNode`, `drawWithCache` |
| A08 | [Gestos](docs/03-avancado.md#a08--gestos) | `pointerInput`, `detectDragGestures`, `transformable` |
| A09 | [Flows e estado assíncrono](docs/03-avancado.md#a09--flows-e-estado-assíncrono) | `produceState`, `snapshotFlow`, `debounce` |
| A10 | [Interoperabilidade com Views](docs/03-avancado.md#a10--interoperabilidade-com-views) | `AndroidView`, `ComposeView` |
| A11 | [Acessibilidade e semântica](docs/03-avancado.md#a11--acessibilidade-e-semântica) | `semantics`, `Role`, `mergeDescendants` |
| A12 | [Layouts adaptativos](docs/03-avancado.md#a12--layouts-adaptativos) | `BoxWithConstraints`, window size classes |

</details>

---

## 📱 Projetos

<table>
<tr>
<th width="33%">🧪 ComposePlayground</th>
<th width="33%">✅ TasksList</th>
<th width="33%">✈️ Voos Compose</th>
</tr>
<tr>
<td valign="top">

Catálogo navegável com todos os exemplos dos guias.

- Navegação **type-safe**
- Busca + filtros + `stickyHeader`
- ViewModel, testes de unidade e de UI
- Sem Firebase: roda direto

📂 [`ComposePlayground/`](ComposePlayground)

</td>
<td valign="top">

Gerenciador de tarefas: listar, criar e excluir.

- **Firestore em tempo real** (`callbackFlow`)
- ViewModel + `StateFlow`
- `ConstraintLayout`, `AlertDialog`
- Rotas em String (para comparar)

📂 [`KotlinComposeLearning/`](KotlinComposeLearning)

</td>
<td valign="top">

Reserva de passagens em 5 telas.

- **Realtime Database**
- Busca com validação e DatePicker
- Mapa de assentos interativo
- Gradientes, edge-to-edge

📂 [`NewAppCompose/`](NewAppCompose)

</td>
</tr>
</table>

---

## 🗂️ Estrutura do repositório

```
kotlin-compose-learning/
├── 📄 README.md                     ← você está aqui
├── 📁 docs/                         ← guias de estudo
│   ├── 00-como-o-compose-funciona.md
│   ├── 01-basico.md
│   ├── 02-intermediario.md
│   ├── 03-avancado.md
│   ├── 04-cheatsheet.md
│   └── 05-setup-e-ferramentas.md
├── 🧪 ComposePlayground/            ← app com os 34 exemplos (comece por aqui)
│   └── app/src/main/java/br/com/leotrevisol/composeplayground/
│       ├── catalog/                 ← catálogo, registro e moldura dos exemplos
│       ├── navigation/              ← rotas type-safe
│       ├── ui/                      ← tema e componentes de apoio
│       └── examples/
│           ├── basic/               ← B01 … B11
│           ├── intermediate/        ← I01 … I11
│           └── advanced/            ← A01 … A12
├── ✅ KotlinComposeLearning/        ← app TasksList (Firestore)
└── ✈️ NewAppCompose/                ← app Voos Compose (Realtime Database)
```

---

## 🎯 Como tirar o máximo deste repositório

1. **Leia o guia da etapa** (são curtos e cheios de tabelas).
2. **Abra o exemplo no app** e brinque: os exemplos têm sliders, chips e contadores de recomposição feitos para isso.
3. **Abra o arquivo no Android Studio** no modo *Split*: o código é comentado e tem `@Preview`.
4. **Quebre de propósito**: tire um `remember`, troque a ordem de dois modifiers, remova uma `key`. Ver o erro acontecer ensina mais do que ler sobre ele.
5. **Marque os checklists** no fim de cada guia antes de avançar.
6. **Aplique nos projetos**: tente adicionar uma funcionalidade ao TasksList ou ao Voos Compose (ideias abaixo).

<details>
<summary><b>💡 Ideias de exercícios</b></summary>

| Nível | Desafio |
|---|---|
| 🟢 | No **B03**, recrie a tela de perfil de um app que você usa só com `Column`, `Row` e `Box`. |
| 🟢 | No **TasksList**, mostre a quantidade de tarefas na `TopAppBar`. |
| 🔵 | No **TasksList**, adicione edição de tarefa (nova rota com argumento). |
| 🔵 | No **TasksList**, adicione um filtro por prioridade com `FilterChip`. |
| 🔵 | No **I04**, persista as tarefas com Room. |
| 🟣 | No **Voos Compose**, troque as várias Activities por uma só com Navigation Compose type-safe. |
| 🟣 | No **Voos Compose**, use `AsyncImage` (Coil) para carregar `airlineLogo` da internet. |
| 🟣 | Crie um exemplo **A13** com Shared Element Transition e registre-o no catálogo. |

</details>

---

## 📚 Referências

| Fonte | Link |
|---|---|
| Documentação oficial do Compose | [developer.android.com/compose](https://developer.android.com/develop/ui/compose) |
| Pensando em Compose (modelo mental) | [Thinking in Compose](https://developer.android.com/develop/ui/compose/mental-model) |
| Estado no Compose | [State and Jetpack Compose](https://developer.android.com/develop/ui/compose/state) |
| Efeitos colaterais | [Side-effects in Compose](https://developer.android.com/develop/ui/compose/side-effects) |
| Performance | [Compose performance](https://developer.android.com/develop/ui/compose/performance) |
| Navegação type-safe | [Navigation with Compose](https://developer.android.com/develop/ui/compose/navigation) |
| Material 3 | [m3.material.io](https://m3.material.io/) · [Material Theme Builder](https://material-foundation.github.io/material-theme-builder/) |
| Curso oficial gratuito | [Android Basics with Compose](https://developer.android.com/courses/android-basics-compose/course) |
| Exemplos oficiais | [android/compose-samples](https://github.com/android/compose-samples) · [Now in Android](https://github.com/android/nowinandroid) |

---

<div align="center">

Feito por **[Leo Trevisol](https://github.com/Leo-Trevisol)** estudando Kotlin e Jetpack Compose.
Distribuído sob a licença [MIT](LICENSE).

⭐ Se este repositório te ajudou, deixe uma estrela!

</div>
