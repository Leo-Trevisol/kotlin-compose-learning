package com.example.newappcompose.activities.seat

// Importações necessárias
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.newappcompose.activities.dashboards.GradientButton
import com.example.newappcompose.activities.search.formatPrice
import com.example.newappcompose.activities.ticket.TicketActivity
import com.example.newappcompose.domain.FlightModel
import com.example.newappcompose.ui.theme.BrandSkyBlue
import com.example.newappcompose.ui.theme.BrandYellow
import com.example.newappcompose.ui.theme.NewAppComposeTheme
import com.example.newappcompose.ui.theme.SeatAvailable
import com.example.newappcompose.ui.theme.SeatUnavailable
import com.google.gson.Gson

// Activity que exibe a seleção de assentos
class SeatSelectionActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Recupera os dados passados pela intent
        val flight = Gson().fromJson(intent.getStringExtra("flight"), FlightModel::class.java) ?: FlightModel()
        val from = intent.getStringExtra("from").orEmpty()
        val to = intent.getStringExtra("to").orEmpty()
        val departureDate = intent.getStringExtra("departureDate").orEmpty()
        val numPassenger = intent.getIntExtra("numPassenger", 1)

        setContent {
            NewAppComposeTheme {
                SeatSelectionScreen(
                    flight = flight,
                    maxSeats = numPassenger,
                    onBack = { finish() },
                    onConfirm = { seats ->
                        val intent = Intent(this, TicketActivity::class.java).apply {
                            putExtra("flight", Gson().toJson(flight))
                            putExtra("from", from)
                            putExtra("to", to)
                            putExtra("date", departureDate)
                            putExtra("seats", seats.joinToString(", "))
                            putExtra("seatCount", seats.size)
                        }
                        startActivity(intent)
                    }
                )
            }
        }
    }
}

private val SEAT_LETTERS = listOf('A', 'B', 'C', 'D', 'E', 'F') // colunas do avião (A–C | corredor | D–F)
private val ROW_NUMBERS = 1..10                                  // fileiras

/**
 * Tela de seleção de assentos.
 *
 * Melhorias:
 *  • Assentos ocupados agora vêm do próprio voo (flight.reservedSeats) — antes eram fixos ("C6","D6","E6").
 *  • Limite de assentos = número de passageiros escolhido no Dashboard.
 *  • Não deixa confirmar sem escolher assento; mostra o total a pagar.
 *  • A tela rola (antes, em celulares menores, o botão ficava fora da tela).
 *  • Nomes claros: SEAT_LETTERS/ROW_NUMBERS (antes "rows" guardava letras e "cols" números).
 */
@Composable
fun SeatSelectionScreen(
    flight: FlightModel,
    maxSeats: Int,
    onBack: () -> Unit,
    onConfirm: (List<String>) -> Unit
) {
    val context = LocalContext.current
    val selectedSeats = remember { mutableStateListOf<String>() }
    val unavailableSeats = remember(flight.reservedSeats) {
        flight.reservedSeats.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandSkyBlue)
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Barra superior com botão de voltar
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar", tint = Color.White)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text("Selecionar assentos", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "Escolha até $maxSeats assento(s) • ${selectedSeats.size}/$maxSeats",
            fontSize = 16.sp,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(16.dp))

        // Caixa indicando a frente do avião
        Box(
            modifier = Modifier
                .width(180.dp)
                .height(40.dp)
                .background(Color.White.copy(alpha = 0.15f), RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text("Frente do avião ✈️", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Mapa de assentos: uma Row por fileira
        ROW_NUMBERS.forEach { row ->
            if (row == 6) Spacer(modifier = Modifier.height(12.dp)) // saída de emergência no meio

            Row(horizontalArrangement = Arrangement.Center) {
                SEAT_LETTERS.forEachIndexed { index, letter ->
                    if (index == 3) Spacer(modifier = Modifier.width(16.dp)) // corredor entre C e D

                    val seatId = "$letter$row" // Ex: A1, B2...
                    Seat(
                        seatId = seatId,
                        isSelected = seatId in selectedSeats,
                        isUnavailable = seatId in unavailableSeats,
                        onClick = {
                            when {
                                seatId in selectedSeats -> selectedSeats.remove(seatId)
                                selectedSeats.size < maxSeats -> selectedSeats.add(seatId)
                                else -> Toast.makeText(context, "Você já escolheu $maxSeats assento(s).", Toast.LENGTH_SHORT).show()
                            }
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Legenda de cores
        Row(horizontalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxWidth()) {
            LegendBox(SeatAvailable, "Disponível")
            LegendBox(BrandYellow, "Selecionado")
            LegendBox(SeatUnavailable, "Ocupado")
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (selectedSeats.isNotEmpty()) {
            Text(
                "Total: ${formatPrice(flight.price * selectedSeats.size)}",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        // Botão para confirmar assentos
        GradientButton(
            onClick = {
                if (selectedSeats.isEmpty()) {
                    Toast.makeText(context, "Escolha pelo menos um assento.", Toast.LENGTH_SHORT).show()
                } else {
                    onConfirm(selectedSeats.sorted())
                }
            },
            text = "Confirmar assentos"
        )
    }
}

/** Um assento individual (extraído para deixar o mapa legível). */
@Composable
private fun Seat(seatId: String, isSelected: Boolean, isUnavailable: Boolean, onClick: () -> Unit) {
    val status = when {
        isUnavailable -> "ocupado"
        isSelected -> "selecionado"
        else -> "disponível"
    }
    Box(
        modifier = Modifier
            .padding(4.dp)
            .size(40.dp)
            .background(
                color = when {
                    isUnavailable -> SeatUnavailable
                    isSelected -> BrandYellow
                    else -> SeatAvailable
                },
                shape = RoundedCornerShape(6.dp)
            )
            .clickable(enabled = !isUnavailable, onClick = onClick) // clique só se disponível
            .semantics { contentDescription = "Assento $seatId, $status" }, // acessibilidade
        contentAlignment = Alignment.Center
    ) {
        Text(text = seatId, fontSize = 12.sp, color = Color.Black)
    }
}

// Componente que mostra um quadradinho de legenda com texto ao lado
@Composable
fun LegendBox(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(16.dp)
                .background(color, shape = RoundedCornerShape(4.dp))
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(label, color = Color.White, fontSize = 12.sp)
    }
}

@Preview(showSystemUi = true)
@Composable
private fun SeatSelectionScreenPreview() {
    NewAppComposeTheme {
        SeatSelectionScreen(
            flight = FlightModel(price = 170.6, reservedSeats = "A1,B3,C6,D6,E6"),
            maxSeats = 2,
            onBack = {},
            onConfirm = {}
        )
    }
}
