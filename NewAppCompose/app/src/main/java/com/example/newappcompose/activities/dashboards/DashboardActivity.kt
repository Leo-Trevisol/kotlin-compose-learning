// Importações necessárias para o funcionamento da tela e dos componentes Compose
package com.example.newappcompose.activities.dashboards

import android.content.Intent // Para navegação entre telas
import android.os.Bundle // Para manipular dados do ciclo de vida da Activity
import android.widget.Toast
import androidx.activity.ComponentActivity // Classe base para activities com Jetpack Compose
import androidx.activity.compose.setContent // Define o conteúdo da activity usando Compose
import androidx.activity.enableEdgeToEdge // Permite que o conteúdo ocupe a tela toda
import androidx.compose.foundation.background // Permite aplicar cor de fundo
import androidx.compose.foundation.layout.* // Componentes de layout como Column, Row, Spacer
import androidx.compose.foundation.lazy.LazyColumn // Lista otimizada para muitos itens
import androidx.compose.foundation.shape.RoundedCornerShape // Define cantos arredondados
import androidx.compose.material3.* // Componentes de Material 3 como Button, Text, etc
import androidx.compose.runtime.* // Gerenciamento de estado e efeitos colaterais
import androidx.compose.runtime.saveable.rememberSaveable // Estado que sobrevive à rotação
import androidx.compose.ui.Alignment // Alinhamento de componentes
import androidx.compose.ui.Modifier // Modificador usado para configurar UI
import androidx.compose.ui.graphics.Color // Cores
import androidx.compose.ui.platform.LocalContext // Contexto da activity atual
import androidx.compose.ui.res.painterResource // Acessa drawable como recurso
import androidx.compose.ui.text.font.FontWeight // Peso da fonte (negrito, etc)
import androidx.compose.ui.unit.dp // Define valores de dimensões (padding, size, etc)
import androidx.compose.ui.unit.sp // Define valores de tamanho de fonte
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.newappcompose.R // Acessa recursos como drawables, strings, cores
import com.example.newappcompose.activities.search.SearchResultActivity // Tela de resultado de busca
import com.example.newappcompose.ui.theme.BrandBlue
import com.example.newappcompose.ui.theme.BrandYellow
import com.example.newappcompose.ui.theme.NewAppComposeTheme
import com.example.newappcompose.viewmodel.MainViewModel // ViewModel principal
import com.google.gson.Gson
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat // Para formatação de data
import java.util.Calendar
import java.util.Date // Para trabalhar com datas
import java.util.Locale // Para definição de localização da data
import java.util.TimeZone

// Activity principal do dashboard
class DashboardActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState) // Chama a função da superclasse
        enableEdgeToEdge() // Usa o espaço total da tela
        setContent {
            NewAppComposeTheme {
                MainScreen() // Define o conteúdo como a tela principal
            }
        }
    }
}

// Composable reutilizável para título amarelo
@Composable
fun YellowTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text, // Define o texto
        fontWeight = FontWeight.SemiBold, // Define o peso da fonte
        color = BrandBlue, // Define a cor do texto
        modifier = modifier // Modificador customizável
    )
}

// Componente que permite selecionar quantidade de passageiros adultos e crianças
@Composable
fun PassengerSelector(
    adultCount: Int, // Quantidade de adultos
    childCount: Int, // Quantidade de crianças
    onAdultCountChange: (Int) -> Unit, // Callback para alteração de adultos
    onChildCountChange: (Int) -> Unit // Callback para alteração de crianças
) {
    Column(
        modifier = Modifier
            .fillMaxWidth() // Ocupa largura máxima
            .padding(top = 8.dp) // Espaçamento superior
    ) {
        Text(
            text = "Passageiros", // Título da seção
            fontWeight = FontWeight.Bold, // Negrito
            modifier = Modifier.padding(bottom = 8.dp) // Espaçamento inferior
        )
        Row(
            verticalAlignment = Alignment.CenterVertically, // Alinha verticalmente ao centro
            modifier = Modifier.fillMaxWidth() // Ocupa largura total
        ) {
            // Antes, adultos e crianças tinham ~60 linhas duplicadas. Agora é um componente só.
            CounterBox(
                label = "Adultos",
                count = adultCount,
                minimum = 1, // pelo menos 1 adulto
                onCountChange = onAdultCountChange,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp)) // Espaço entre adulto e criança
            CounterBox(
                label = "Crianças",
                count = childCount,
                minimum = 0,
                onCountChange = onChildCountChange,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

/** Caixa com "−  Rótulo N  +" (stateless: o valor vem de fora). */
@Composable
private fun CounterBox(
    label: String,
    count: Int,
    minimum: Int,
    onCountChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    maximum: Int = 9
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .background(color = BrandBlue, shape = RoundedCornerShape(8.dp)) // Fundo azul arredondado
            .padding(horizontal = 4.dp, vertical = 4.dp) // Padding interno
    ) {
        IconButton(onClick = { onCountChange(count - 1) }, enabled = count > minimum) {
            Icon(
                painter = painterResource(id = R.drawable.ic_minus), // Ícone de menos
                contentDescription = "Diminuir $label", // Descrição para acessibilidade
                tint = BrandYellow,
                modifier = Modifier.size(16.dp)
            )
        }
        Text(
            text = "$label $count",
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = Color.White,
            modifier = Modifier.weight(1f)
        )
        IconButton(onClick = { onCountChange(count + 1) }, enabled = count < maximum) {
            Icon(
                painter = painterResource(id = R.drawable.ic_plus), // Ícone de mais
                contentDescription = "Aumentar $label",
                tint = BrandYellow,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

/** Botão que abre o seletor de data e mostra a data escolhida. */
@Composable
private fun DateButton(title: String, date: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        YellowTitle(text = title)
        Button(
            onClick = onClick,
            colors = ButtonDefaults.buttonColors(containerColor = BrandBlue, contentColor = Color.White),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = date.ifEmpty { "Selecionar" },
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    painter = painterResource(id = R.drawable.ic_calendar),
                    contentDescription = null,
                    tint = BrandYellow,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

/** Datas antes de hoje não podem ser escolhidas. */
@OptIn(ExperimentalMaterial3Api::class)
private object FutureDates : SelectableDates {
    private val todayUtcMillis: Long
        get() = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }.timeInMillis

    override fun isSelectableDate(utcTimeMillis: Long): Boolean = utcTimeMillis >= todayUtcMillis
}

/** DatePickerDialog reutilizável (antes eram dois blocos quase idênticos). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DatePickerModal(state: DatePickerState, onDismiss: () -> Unit) {
    DatePickerDialog(
        onDismissRequest = onDismiss, // clicar fora ou "voltar" fecha
        confirmButton = { TextButton(onClick = onDismiss) { Text("Confirmar") } },
        dismissButton = {
            TextButton(onClick = {
                state.selectedDateMillis = null // cancelar desfaz a escolha
                onDismiss()
            }) { Text("Cancelar") }
        }
    ) {
        DatePicker(state = state)
    }
}

@OptIn(ExperimentalMaterial3Api::class) // Indica que estamos usando APIs experimentais do Material3
@Composable // Indica que esta função é um componente de UI
fun MainScreen(viewModel: MainViewModel = viewModel()) {
    // ViewModel de verdade: sobrevive à rotação e cancela o listener do Firebase quando a tela morre
    val locationsState by viewModel.locations.collectAsStateWithLifecycle()
    val locationNames = remember(locationsState.locations) { locationsState.locations.map { it.Name } }

    var from by rememberSaveable { mutableStateOf<String?>(null) } // Origem selecionada
    var to by rememberSaveable { mutableStateOf<String?>(null) } // Destino selecionado
    var adultPassenger by rememberSaveable { mutableIntStateOf(1) } // Número de adultos
    var childPassenger by rememberSaveable { mutableIntStateOf(0) } // Número de crianças
    var classes by rememberSaveable { mutableStateOf<String?>(null) } // Classe selecionada
    var showDepartureDatePicker by remember { mutableStateOf(false) } // Exibe seletor de data de partida
    var showReturnDatePicker by remember { mutableStateOf(false) } // Exibe seletor de data de retorno
    var isSearching by remember { mutableStateOf(false) } // Mostra "Procurando..." no botão
    val context = LocalContext.current // Obtém o contexto atual da Activity
    val scope = rememberCoroutineScope() // Para chamar a busca (suspend) a partir do clique

    val departureDatePickerState = rememberDatePickerState(selectableDates = FutureDates)
    val returnDatePickerState = rememberDatePickerState(selectableDates = FutureDates)

    // O DatePicker devolve milissegundos em UTC → formatamos em UTC para não "voltar um dia"
    val dateFormatter = remember {
        SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).apply { timeZone = TimeZone.getTimeZone("UTC") }
    }
    // Datas derivadas direto do estado do picker (antes eram copiadas com LaunchedEffect)
    val departureMillis = departureDatePickerState.selectedDateMillis
    val returnMillis = returnDatePickerState.selectedDateMillis
    val departureDate = departureMillis?.let { dateFormatter.format(Date(it)) }.orEmpty()
    val returnDate = returnMillis?.let { dateFormatter.format(Date(it)) }.orEmpty()

    // Mostra erro ao carregar as localidades (antes o app fechava por causa do TODO())
    LaunchedEffect(locationsState.errorMessage) {
        locationsState.errorMessage?.let {
            Toast.makeText(context, "Erro ao carregar localidades: $it", Toast.LENGTH_LONG).show()
        }
    }

    /** Retorna a primeira mensagem de erro do formulário, ou null se estiver tudo certo. */
    fun validationError(): String? = when {
        from == null || to == null -> "Selecione origem e destino."
        from == to -> "Origem e destino não podem ser iguais."
        adultPassenger < 1 -> "É necessário pelo menos 1 adulto."
        departureMillis == null -> "Selecione a data de partida."
        returnMillis == null -> "Selecione a data de retorno."
        returnMillis < departureMillis -> "A volta não pode ser antes da ida."
        classes == null -> "Selecione a classe desejada."
        else -> null
    }

    Scaffold(
        bottomBar = { MyBottomBar() } // Define uma barra inferior
    ) { paddingValues ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize() // Ocupa toda a tela
                .background(BrandBlue) // Cor de fundo
                .padding(paddingValues) // Adiciona padding interno do Scaffold
        ) {

            item {
                TopBar() // Componente de topo da tela
            }

            item {
                Column(
                    modifier = Modifier
                        .padding(all = 16.dp) // Padding externo
                        .background(color = Color.White, shape = RoundedCornerShape(16.dp))
                        .fillMaxWidth() // Ocupa largura total
                        .padding(16.dp) // Padding interno
                ) {

                    DropDownList(
                        items = locationNames,
                        selectedItem = from,
                        icon = painterResource(id = R.drawable.ic_airplane),
                        hint = "Selecione a partida",
                        isLoading = locationsState.isLoading,
                        onItemSelected = { from = it }
                    )

                    DropDownList(
                        items = locationNames,
                        selectedItem = to,
                        icon = painterResource(id = R.drawable.ic_airplane),
                        hint = "Selecione o destino",
                        isLoading = locationsState.isLoading,
                        onItemSelected = { to = it }
                    )

                    PassengerSelector(
                        adultCount = adultPassenger,
                        childCount = childPassenger,
                        onAdultCountChange = { adultPassenger = it },
                        onChildCountChange = { childPassenger = it }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(modifier = Modifier.fillMaxWidth()) {
                        DateButton(
                            title = "Data de partida",
                            date = departureDate,
                            onClick = { showDepartureDatePicker = true },
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        DateButton(
                            title = "Data de retorno",
                            date = returnDate,
                            onClick = { showReturnDatePicker = true },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    DropDownList(
                        items = listOf("Classe Econômica", "Classe Executiva", "Primeira Classe"),
                        selectedItem = classes,
                        icon = painterResource(id = R.drawable.ic_bell),
                        hint = "Selecione a classe",
                        onItemSelected = { classes = it }
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    GradientButton(
                        text = if (isSearching) "Procurando..." else "Procurar",
                        enabled = !isSearching,
                        onClick = {
                            val error = validationError()
                            if (error != null) {
                                Toast.makeText(context, error, Toast.LENGTH_SHORT).show()
                                return@GradientButton
                            }
                            val origin = from ?: return@GradientButton
                            val destination = to ?: return@GradientButton

                            // A busca é suspend → roda numa coroutine ligada a esta tela
                            scope.launch {
                                isSearching = true
                                viewModel.searchFlights(origin, destination)
                                    .onSuccess { flights ->
                                        if (flights.isEmpty()) {
                                            Toast.makeText(context, "Não há voos disponíveis para os critérios selecionados.", Toast.LENGTH_SHORT).show()
                                        } else {
                                            val intent = Intent(context, SearchResultActivity::class.java).apply {
                                                putExtra("from", origin)
                                                putExtra("to", destination)
                                                putExtra("numPassenger", adultPassenger + childPassenger)
                                                putExtra("departureDate", departureDate)
                                                putExtra("returnDate", returnDate)
                                                putExtra("class", classes)
                                                putExtra("flightsJson", Gson().toJson(flights)) // voos serializados em JSON
                                            }
                                            context.startActivity(intent)
                                        }
                                    }
                                    .onFailure {
                                        Toast.makeText(context, "Erro na busca: ${it.message}", Toast.LENGTH_LONG).show()
                                    }
                                isSearching = false
                            }
                        }
                    )
                }
            }
        }

        if (showDepartureDatePicker) {
            DatePickerModal(state = departureDatePickerState, onDismiss = { showDepartureDatePicker = false })
        }
        if (showReturnDatePicker) {
            DatePickerModal(state = returnDatePickerState, onDismiss = { showReturnDatePicker = false })
        }
    }
}
