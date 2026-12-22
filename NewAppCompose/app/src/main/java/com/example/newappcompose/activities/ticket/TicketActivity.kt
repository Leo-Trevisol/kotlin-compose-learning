package com.example.newappcompose.activities.ticket

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.newappcompose.activities.dashboards.DashboardActivity
import com.example.newappcompose.activities.search.formatPrice
import com.example.newappcompose.domain.FlightModel
import com.example.newappcompose.ui.theme.BrandNavy
import com.example.newappcompose.ui.theme.BrandSkyBlue
import com.example.newappcompose.ui.theme.NewAppComposeTheme
import com.google.gson.Gson

/** Dados exibidos no bilhete (um objeto só, em vez de 9 parâmetros soltos). */
data class TicketInfo(
    val from: String,
    val to: String,
    val airline: String,
    val date: String,
    val time: String,
    val seats: String,
    val flightClass: String,
    val totalPrice: Double,
    val bookingCode: String
)

// Activity que exibe o bilhete do voo com os detalhes recebidos
class TicketActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val flight = Gson().fromJson(intent.getStringExtra("flight"), FlightModel::class.java) ?: FlightModel()
        val seats = intent.getStringExtra("seats").orEmpty()
        val seatCount = intent.getIntExtra("seatCount", 1)

        val ticket = TicketInfo(
            from = intent.getStringExtra("from").orEmpty(),
            to = intent.getStringExtra("to").orEmpty(),
            airline = flight.airlineName,
            date = intent.getStringExtra("date").orEmpty(),
            time = flight.time,
            seats = seats,
            flightClass = flight.classSeat,
            totalPrice = flight.price * seatCount, // antes mostrava o preço de 1 assento
            // Código gerado a partir do voo + assentos (antes era fixo "321654687")
            bookingCode = buildBookingCode(flight.flightNumber, seats)
        )

        setContent {
            NewAppComposeTheme {
                TicketScreen(
                    ticket = ticket,
                    onBackToHome = {
                        // Volta para o Dashboard limpando as telas de busca/assento da pilha
                        val intent = Intent(this, DashboardActivity::class.java)
                            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                        startActivity(intent)
                        finish()
                    }
                )
            }
        }
    }
}

/** Gera um código de reserva estável a partir do número do voo e dos assentos. */
private fun buildBookingCode(flightNumber: String, seats: String): String {
    val base = (flightNumber + seats).hashCode().toLong() and 0xFFFFFFFFL
    return base.toString(36).uppercase().padStart(7, '0')
}

// Composable que representa a tela do bilhete com todos os detalhes do voo
@Composable
fun TicketScreen(ticket: TicketInfo, onBackToHome: () -> Unit) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandSkyBlue)
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Antes este título dizia "Escolha os assentos" (copiado da tela anterior)
        Text("Seu bilhete ✈️", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)

        Spacer(modifier = Modifier.height(20.dp))

        // Card que contém os detalhes do voo
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = BrandNavy)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Antes eram 4 blocos Row/Column repetidos; agora um componente reutilizável
                TicketRow("De", ticket.from, "Para", ticket.to, valueSize = 16)
                TicketRow("Data", ticket.date, "Horário", ticket.time)
                TicketRow("Classe", ticket.flightClass, "Companhia", ticket.airline)
                TicketRow("Assentos", ticket.seats, "Total", formatPrice(ticket.totalPrice))

                // Área que simula o código de barras
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .background(Color.White, RoundedCornerShape(4.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = ticket.bookingCode,
                        fontSize = 20.sp,
                        letterSpacing = 4.sp,
                        fontFamily = FontFamily.Monospace,
                        color = Color.Black
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = { Toast.makeText(context, "Download do bilhete: em breve!", Toast.LENGTH_SHORT).show() },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text("Baixar o bilhete")
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            onClick = onBackToHome,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text("Voltar ao início")
        }
    }
}

/** Linha do bilhete com um par rótulo/valor à esquerda e outro à direita. */
@Composable
private fun TicketRow(
    leftLabel: String,
    leftValue: String,
    rightLabel: String,
    rightValue: String,
    valueSize: Int = 14
) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Column(Modifier.weight(1f)) {
            Text(leftLabel, color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
            Text(leftValue, color = Color.White, fontSize = valueSize.sp, fontWeight = FontWeight.Bold)
        }
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
            Text(rightLabel, color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
            Text(rightValue, color = Color.White, fontSize = valueSize.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Preview(showSystemUi = true)
@Composable
private fun TicketScreenPreview() {
    NewAppComposeTheme {
        TicketScreen(
            ticket = TicketInfo(
                from = "New York", to = "Los Angeles", airline = "Delta Airlines", date = "24/08/2025",
                time = "12:54", seats = "B4, B5", flightClass = "Business class", totalPrice = 341.2,
                bookingCode = "DL7K2Q9"
            ),
            onBackToHome = {}
        )
    }
}
