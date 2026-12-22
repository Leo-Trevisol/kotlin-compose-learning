# ✅ TasksList — Gerenciador de tarefas com Compose + Firestore

> App de tarefas (listar, criar e excluir) com **Jetpack Compose**, **Navigation**, **ViewModel**
> e **Firebase Firestore** em tempo real. Foi o primeiro projeto de estudo deste repositório e
> passou por uma refatoração para seguir as boas práticas atuais.

[⬅ Voltar ao README principal](../README.md)

---

## 🧭 Fluxo do app

```mermaid
flowchart LR
    L["ListTask<br/>(lista de tarefas)"] -- "FAB +" --> S["SaveTask<br/>(nova tarefa)"]
    S -- "Salvar / Voltar" --> L
    L -- "🗑 + confirmar" --> D[(Firestore)]
    S -- "saveTask()" --> D
    D -- "snapshot listener<br/>(tempo real)" --> L
```

## 🏗️ Arquitetura

```
ui (Composables) ──eventos──▶ TasksViewModel ──▶ TasksRepository ──▶ DataSource ──▶ Firestore
       ▲                            │
       └──────── StateFlow<TasksUiState> ◀──────── Flow<List<Task>> (addSnapshotListener)
```

| Pasta | Arquivo | Responsabilidade |
|---|---|---|
| raiz | `MainActivity.kt` | `setContent` + tema + navegação |
| `navigation/` | `AppNavigation.kt` | `NavHost` e constantes de rota (`Routes`) |
| `view/` | `ListTask.kt` | `ListTaskRoute` (ViewModel) + `ListTaskScreen` (stateless) |
| `view/` | `SaveTask.kt` | `SaveTaskRoute` + `SaveTaskScreen` com validação |
| `listitem/` | `TaskItem.kt` | Card da tarefa com `ConstraintLayout` + `AlertDialog` de exclusão |
| `components/` | `TextBox.kt`, `CustomButton.kt` | Componentes reutilizáveis |
| `viewmodel/` | `TasksViewModel.kt` | `StateFlow<TasksUiState>` (loading, lista, erro) |
| `repository/` | `TasksRepository.kt` | Ponte entre ViewModel e fonte de dados |
| `datasource/` | `DataSource.kt` | Firestore: `callbackFlow` + `addSnapshotListener`, salvar, excluir |
| `model/` | `Task.kt`, `Priority.kt` | Modelo e enum de prioridade (valor, rótulo, cor) |
| `constants/` | `Constants.kt` | Nome da coleção do Firestore |

## 🔧 O que foi corrigido/melhorado na refatoração

| Antes | Depois |
|---|---|
| 🐞 **Bug de prioridade:** salvava baixa=1/média=2/alta=3, mas exibia baixa=0/média=1/alta=2 (tarefa "baixa" aparecia como "média") | Enum `Priority` como fonte única da verdade |
| Lista carregada uma vez (`get()`); após excluir, o app navegava para a própria tela para recarregar | `addSnapshotListener` + `callbackFlow`: atualiza sozinha, em tempo real |
| `TasksRepository()` criado dentro do corpo dos Composables (um novo a cada recomposição) | `TasksViewModel` obtido com `viewModel()` |
| `TaskItem` recebia lista, posição, `Context` e `NavController` | Recebe só `task` e `onDelete` |
| `ListTask.kt` e `TextBox.kt` sem `package` | Pacotes corretos (`view`, `components`) |
| Previews quebravam (tentavam acessar o Firestore) ou estavam comentados | Telas stateless com previews de lista, lista vazia, erro do campo... |
| Tema criado mas não aplicado | `KotlinComposeLearningTheme` envolvendo o app |
| Campos sumiam ao girar a tela | `rememberSaveable` no formulário |
| RadioButtons sem rótulo | Opções "Baixa / Média / Alta" com a linha inteira clicável |
| Dependências misturando catálogo e strings, `firestore-ktx` | Tudo no `libs.versions.toml`, `firebase-firestore` principal |

## ▶️ Como rodar

1. Crie um projeto no [Firebase Console](https://console.firebase.google.com/) e adicione um app Android
   com o pacote **`com.example.kotlincomposelearning`**.
2. Baixe o **`google-services.json`** e coloque em `KotlinComposeLearning/app/`
   (ele está no `.gitignore` e não vai para o GitHub).
3. Em **Firestore Database**, crie o banco (modo de teste para estudar).
4. Abra a pasta **`KotlinComposeLearning`** no Android Studio e rode.

As tarefas ficam na coleção `tasks`, com o título como ID do documento:

```json
{ "task": "Estudar Compose", "description": "ViewModel + Flow", "priority": 2 }
```

## 📚 Conceitos praticados

`Scaffold` · `TopAppBar` · `FloatingActionButton` · `LazyColumn` com `key` · `ConstraintLayout` ·
`AlertDialog` · `OutlinedTextField` · `RadioButton` + `selectable` · `rememberSaveable` ·
Navigation Compose (rotas String) · `ViewModel` + `StateFlow` + `stateIn` · `callbackFlow` ·
`collectAsStateWithLifecycle` · padrão Route/Screen · Firebase Firestore

> Para entender cada conceito em detalhes, veja os guias em [`docs/`](../docs) e os exemplos do
> [ComposePlayground](../ComposePlayground).

[⬅ Voltar ao README principal](../README.md)
