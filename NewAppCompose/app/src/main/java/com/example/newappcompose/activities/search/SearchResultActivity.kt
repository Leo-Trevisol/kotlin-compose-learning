package com.example.newappcompose.activities.search

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.newappcompose.R
import com.example.newappcompose.activities.seat.SeatSelectionActivity
import com.example.newappcompose.domain.FlightModel
import com.example.newappcompose.ui.theme.BrandBlue
import com.example.newappcompose.ui.theme.BrandYellow
import com.example.newappcompose.ui.theme.NewAppComposeTheme
import com.example.newappcompose.ui.theme.SeatUnavailable
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.util.Locale

class SearchResultActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val from = intent.getStringExtra("from").orEmpty()
        val to = intent.getStringExtra("to").orEmpty()
        val departureDate = intent.getStringExtra("departureDate").orEmpty()
        val numPassenger = intent.getIntExtra("numPassenger", 1)

        // Converte o JSON de volta para a lista de voos (lista vazia se algo vier errado)
        val type = object : TypeToken<List<FlightModel>>() {}.type
        val flightsList: List<FlightModel> =
            intent.getStringExtra("flightsJson")?.let { Gson().fromJson<List<FlightModel>>(it, type) }.orEmpty()

        setContent {
            NewAppComposeTheme {
                SearchResultScreen(
                    from = from,
                    to = to,
                    flights = flightsList,
                    onBack = { finish() },
                    onFlightClick = { flight ->
                        val intent = Intent(this, SeatSelectionActivity::class.java).apply {
                            putExtra("flight", Gson().toJson(flight)) // Passa o voo como JSON
                            putExtra("from", from)
                            putExtra("to", to)
                            putExtra("departureDate", departureDate)
                            putExtra("numPassenger", numPassenger) // antes não era repassado
                        }
                        startActivity(intent)
                    }
                )
            }
        }
    }
}

/** Tela de resultados — stateless (recebe a lista e os callbacks). */
@Composable
fun SearchResultScreen(
    from: String,
    to: String,
    flights: List<FlightModel>,
    onBack: () -> Unit,
    onFlightClick: (FlightModel) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandBlue)
            .systemBarsPadding() // antes o topo ficava atrás da status bar (edge-to-edge sem insets)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        // Topo com botão de voltar e título
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar", tint = Color.White)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text("Resultado da pesquisa", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("$from → $to • ${flights.size} voo(s)", color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Lista de voos (com key para o Compose identificar cada item)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxSize()) {
            items(flights, key = { it.id }) { flight ->
                FlightCardStyled(flight = flight, onClick = { onFlightClick(flight) })
            }
        }
    }
}

@Composable
fun FlightCardStyled(flight: FlightModel, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, shape = RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        // Logo da companhia aérea
        Image(
            painter = painterResource(id = airlineLogo(flight.airlineName)),
            contentDescription = flight.airlineName,
            modifier = Modifier
                .height(32.dp)
                .align(Alignment.CenterHorizontally)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Linha com origem, duração e destino
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = flight.from, fontSize = 12.sp)
                Text(text = flight.fromShort, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.weight(1f))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = flight.arriveTime, fontSize = 12.sp, color = SeatUnavailable)
                Image(
                    painter = painterResource(id = R.drawable.ic_airplane),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = flight.to, fontSize = 12.sp)
                Text(text = flight.toShort, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Classe e preço na mesma linha
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = R.drawable.ic_seat),
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = flight.classSeat, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = BrandYellow)
            Spacer(modifier = Modifier.weight(1f))
            Text(text = formatPrice(flight.price), fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
    }
}

/** Escolhe a logo pelo nome da companhia (antes estava dentro do Composable). */
fun airlineLogo(airlineName: String): Int = when (airlineName.lowercase()) {
    "delta airlines" -> R.drawable.logo_delta
    "american airlines" -> R.drawable.logo_american
    "british airways" -> R.drawable.logo_british
    else -> R.drawable.ic_airplane
}

/** Formata o preço sempre do mesmo jeito em todas as telas (antes: "$" aqui e "R$" no bilhete). */
fun formatPrice(value: Double): String = String.format(Locale.US, "US$ %.2f", value)

@Preview(showBackground = true)
@Composable
private fun FlightCardPreview() {
    NewAppComposeTheme {
        FlightCardStyled(
            flight = FlightModel(
                id = 1, airlineName = "Delta Airlines", arriveTime = "2h 45m", classSeat = "Business class",
                from = "New York", fromShort = "JFK", to = "Los Angeles", toShort = "LAX", price = 170.6
            ),
            onClick = {}
        )
    }
}
