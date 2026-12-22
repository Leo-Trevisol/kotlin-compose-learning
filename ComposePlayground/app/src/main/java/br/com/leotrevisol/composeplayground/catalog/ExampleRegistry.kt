package br.com.leotrevisol.composeplayground.catalog

import br.com.leotrevisol.composeplayground.examples.advanced.*
import br.com.leotrevisol.composeplayground.examples.basic.*
import br.com.leotrevisol.composeplayground.examples.intermediate.*

/**
 * Lista de TODOS os exemplos do app, na ordem de estudo recomendada.
 *
 * Para adicionar um exemplo novo:
 *  1. crie o arquivo em examples/<nivel>/ com um @Composable público;
 *  2. registre-o aqui com um id novo.
 * Pronto: ele aparece no catálogo e ganha rota própria automaticamente.
 */
object ExampleRegistry {

    val all: List<Example> = listOf(
        // ------------------------------------------------------------ BÁSICO
        Example(
            id = "B01", level = Level.BASIC,
            title = "Olá, Compose!",
            summary = "O que é uma função @Composable, parâmetros, reutilização e @Preview.",
            apis = listOf("@Composable", "@Preview", "Text", "setContent")
        ) { HelloComposeExample() },
        Example(
            id = "B02", level = Level.BASIC,
            title = "Text e estilos",
            summary = "Tipografia do tema, cor, peso, alinhamento, overflow, AnnotatedString e links.",
            apis = listOf("Text", "TextStyle", "buildAnnotatedString", "SelectionContainer")
        ) { TextExample() },
        Example(
            id = "B03", level = Level.BASIC,
            title = "Layouts: Column, Row e Box",
            summary = "Organizar elementos na vertical, horizontal e empilhados. Arrangement, Alignment e weight.",
            apis = listOf("Column", "Row", "Box", "Arrangement", "Alignment", "weight", "Spacer")
        ) { LayoutsExample() },
        Example(
            id = "B04", level = Level.BASIC,
            title = "Modifier",
            summary = "Tamanho, espaçamento, fundo, borda, forma, clique — e por que a ORDEM importa.",
            apis = listOf("Modifier", "padding", "background", "border", "clip", "clickable")
        ) { ModifiersExample() },
        Example(
            id = "B05", level = Level.BASIC,
            title = "Botões, ícones e chips",
            summary = "Todas as variações de botão do Material 3, FABs, chips e badges.",
            apis = listOf("Button", "IconButton", "FloatingActionButton", "FilterChip", "BadgedBox")
        ) { ButtonsExample() },
        Example(
            id = "B06", level = Level.BASIC,
            title = "Imagens e formas",
            summary = "Image x Icon, painterResource, ContentScale, recortes e filtros de cor.",
            apis = listOf("Image", "Icon", "painterResource", "ContentScale", "CircleShape")
        ) { ImagesExample() },
        Example(
            id = "B07", level = Level.BASIC,
            title = "Campos de texto",
            summary = "TextField, OutlinedTextField, senha, teclado, ações do IME e foco.",
            apis = listOf("OutlinedTextField", "KeyboardOptions", "KeyboardActions", "FocusRequester")
        ) { TextFieldsExample() },
        Example(
            id = "B08", level = Level.BASIC,
            title = "Controles de seleção",
            summary = "Checkbox, Switch, RadioButton, Slider e indicadores de progresso.",
            apis = listOf("Checkbox", "Switch", "RadioButton", "Slider", "ProgressIndicator")
        ) { SelectionControlsExample() },
        Example(
            id = "B09", level = Level.BASIC,
            title = "Estado: remember e mutableStateOf",
            summary = "Por que uma variável comum não atualiza a tela e como o estado dispara recomposição.",
            apis = listOf("remember", "mutableStateOf", "mutableIntStateOf", "mutableStateListOf")
        ) { StateBasicsExample() },
        Example(
            id = "B10", level = Level.BASIC,
            title = "Listas: LazyColumn, LazyRow e grades",
            summary = "Listas preguiçosas (o \"RecyclerView\" do Compose), keys e grades adaptativas.",
            apis = listOf("LazyColumn", "LazyRow", "LazyVerticalGrid", "items", "key")
        ) { ListsExample() },
        Example(
            id = "B11", level = Level.BASIC,
            title = "Scaffold e estrutura de tela",
            summary = "TopAppBar, NavigationBar, FAB e Snackbar trabalhando juntos.",
            apis = listOf("Scaffold", "TopAppBar", "NavigationBar", "SnackbarHost")
        ) { ScaffoldExample() },

        // ----------------------------------------------------- INTERMEDIÁRIO
        Example(
            id = "I01", level = Level.INTERMEDIATE,
            title = "State hoisting",
            summary = "Componentes stateless x stateful e o padrão \"value + onValueChange\".",
            apis = listOf("state hoisting", "stateless", "callbacks")
        ) { StateHoistingExample() },
        Example(
            id = "I02", level = Level.INTERMEDIATE,
            title = "rememberSaveable e state holders",
            summary = "Sobreviver à rotação de tela, Savers customizados e classes que guardam estado.",
            apis = listOf("rememberSaveable", "listSaver", "@Stable")
        ) { SaveableStateExample() },
        Example(
            id = "I03", level = Level.INTERMEDIATE,
            title = "derivedStateOf",
            summary = "Estado calculado a partir de outro estado, sem recomposições desnecessárias.",
            apis = listOf("derivedStateOf", "LazyListState", "animateScrollToItem")
        ) { DerivedStateExample() },
        Example(
            id = "I04", level = Level.INTERMEDIATE,
            title = "ViewModel + UDF (lista de tarefas)",
            summary = "Fluxo de dados unidirecional: o estado desce, os eventos sobem.",
            apis = listOf("ViewModel", "StateFlow", "collectAsStateWithLifecycle", "UiState")
        ) { ViewModelTodoExample() },
        Example(
            id = "I05", level = Level.INTERMEDIATE,
            title = "Carregando, sucesso e erro",
            summary = "UiState com sealed interface, coroutines no viewModelScope e botão de tentar de novo.",
            apis = listOf("sealed interface", "viewModelScope", "Crossfade")
        ) { AsyncUiStateExample() },
        Example(
            id = "I06", level = Level.INTERMEDIATE,
            title = "Efeitos colaterais",
            summary = "LaunchedEffect, rememberCoroutineScope, rememberUpdatedState, DisposableEffect e SideEffect.",
            apis = listOf("LaunchedEffect", "rememberCoroutineScope", "DisposableEffect", "SideEffect")
        ) { SideEffectsExample() },
        Example(
            id = "I07", level = Level.INTERMEDIATE,
            title = "Formulário com validação",
            summary = "Cadastro com erros por campo, força da senha, foco automático e botão habilitado só quando válido.",
            apis = listOf("isError", "supportingText", "FocusManager", "ImeAction")
        ) { FormValidationExample() },
        Example(
            id = "I08", level = Level.INTERMEDIATE,
            title = "Diálogos, menus e bottom sheet",
            summary = "AlertDialog, Dialog customizado, DropdownMenu, ModalBottomSheet e DatePicker.",
            apis = listOf("AlertDialog", "Dialog", "DropdownMenu", "ModalBottomSheet", "DatePickerDialog")
        ) { DialogsAndSheetsExample() },
        Example(
            id = "I09", level = Level.INTERMEDIATE,
            title = "Navegação type-safe",
            summary = "NavHost com rotas @Serializable, argumentos, back stack e barra inferior.",
            apis = listOf("NavHost", "@Serializable", "toRoute", "popUpTo", "launchSingleTop")
        ) { NavigationExample() },
        Example(
            id = "I10", level = Level.INTERMEDIATE,
            title = "Tema e Material 3",
            summary = "ColorScheme, tipografia, formas, modo escuro e cores dinâmicas (Material You).",
            apis = listOf("MaterialTheme", "colorScheme", "typography", "dynamicColor")
        ) { ThemingExample() },
        Example(
            id = "I11", level = Level.INTERMEDIATE,
            title = "Listas avançadas e Pager",
            summary = "Cabeçalhos fixos, animação de itens, rolagem programática e HorizontalPager.",
            apis = listOf("stickyHeader", "animateItem", "contentType", "HorizontalPager")
        ) { AdvancedListsExample() },

        // ---------------------------------------------------------- AVANÇADO
        Example(
            id = "A01", level = Level.ADVANCED,
            title = "Recomposição e estabilidade",
            summary = "Como o Compose decide o que recompor, leituras adiadas, keys e strong skipping.",
            apis = listOf("recomposição", "@Stable", "@Immutable", "key", "graphicsLayer")
        ) { RecompositionExample() },
        Example(
            id = "A02", level = Level.ADVANCED,
            title = "CompositionLocal",
            summary = "Passar dados implicitamente pela árvore (como o tema faz).",
            apis = listOf("compositionLocalOf", "staticCompositionLocalOf", "CompositionLocalProvider")
        ) { CompositionLocalExample() },
        Example(
            id = "A03", level = Level.ADVANCED,
            title = "Animações: o essencial",
            summary = "animate*AsState, AnimatedVisibility, AnimatedContent, Crossfade e animateContentSize.",
            apis = listOf("animateColorAsState", "AnimatedVisibility", "AnimatedContent", "spring")
        ) { AnimationBasicsExample() },
        Example(
            id = "A04", level = Level.ADVANCED,
            title = "Animações avançadas",
            summary = "updateTransition, animações infinitas e Animatable (efeito de \"tremer\").",
            apis = listOf("updateTransition", "rememberInfiniteTransition", "Animatable")
        ) { AdvancedAnimationsExample() },
        Example(
            id = "A05", level = Level.ADVANCED,
            title = "Canvas e desenho",
            summary = "Desenhar formas, anel de progresso, gráfico de barras e um bloco de desenho com o dedo.",
            apis = listOf("Canvas", "DrawScope", "drawArc", "drawBehind", "Path")
        ) { CanvasExample() },
        Example(
            id = "A06", level = Level.ADVANCED,
            title = "Layouts customizados",
            summary = "Layout {}, medição e posicionamento, Modifier.layout e medidas intrínsecas.",
            apis = listOf("Layout", "Modifier.layout", "Constraints", "IntrinsicSize")
        ) { CustomLayoutExample() },
        Example(
            id = "A07", level = Level.ADVANCED,
            title = "Modifiers customizados",
            summary = "Extensões de Modifier, modifier condicional e Modifier.Node.",
            apis = listOf("Modifier.Node", "ModifierNodeElement", "DrawModifierNode", "drawWithCache")
        ) { CustomModifiersExample() },
        Example(
            id = "A08", level = Level.ADVANCED,
            title = "Gestos",
            summary = "Toque, duplo toque, arrastar, pinça para zoom/rotação e arrastar para excluir.",
            apis = listOf("pointerInput", "detectDragGestures", "transformable", "SwipeToDismissBox")
        ) { GesturesExample() },
        Example(
            id = "A09", level = Level.ADVANCED,
            title = "Flows e estado assíncrono",
            summary = "produceState, snapshotFlow, busca com debounce e Flow virando State.",
            apis = listOf("produceState", "snapshotFlow", "debounce", "collectAsStateWithLifecycle")
        ) { FlowsAndEffectsExample() },
        Example(
            id = "A10", level = Level.ADVANCED,
            title = "Interoperabilidade com Views",
            summary = "Usar Views clássicas (TextView, SeekBar, CalendarView) dentro do Compose.",
            apis = listOf("AndroidView", "factory", "update", "ComposeView")
        ) { InteropExample() },
        Example(
            id = "A11", level = Level.ADVANCED,
            title = "Acessibilidade e semântica",
            summary = "contentDescription, Role, mergeDescendants, heading e área mínima de toque.",
            apis = listOf("semantics", "Role", "mergeDescendants", "clearAndSetSemantics")
        ) { AccessibilityExample() },
        Example(
            id = "A12", level = Level.ADVANCED,
            title = "Layouts adaptativos",
            summary = "BoxWithConstraints para trocar o layout conforme a largura (celular, tablet).",
            apis = listOf("BoxWithConstraints", "LocalConfiguration", "breakpoints")
        ) { AdaptiveLayoutExample() }
    )

    fun byId(id: String): Example? = all.firstOrNull { it.id == id }
}
