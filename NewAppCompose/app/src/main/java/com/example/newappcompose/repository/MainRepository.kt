package com.example.newappcompose.repository

import com.example.newappcompose.domain.FlightModel
import com.example.newappcompose.domain.LocationModel
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Repositório que acessa o Firebase Realtime Database.
 *
 * Mudanças em relação à versão anterior:
 *  • onCancelled tinha `TODO("Not yet implemented")` — que LANÇA uma exceção e derrubava o app
 *    sempre que o Firebase negava acesso ou a conexão falhava. Agora o erro é repassado.
 *  • Antes retornava LiveData e a tela usava `observeForever` (vazamento: o listener nunca era
 *    removido). Agora usa coroutines/Flow, que se cancelam junto com o ViewModel.
 */
class MainRepository(
    private val database: FirebaseDatabase = FirebaseDatabase.getInstance()
) {

    /**
     * Lista de localidades, atualizada em tempo real.
     * callbackFlow converte o listener do Firebase em Flow e o remove no awaitClose.
     */
    fun observeLocations(): Flow<List<LocationModel>> = callbackFlow {
        val ref = database.getReference("Locations")
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = snapshot.children.mapNotNull { it.getValue(LocationModel::class.java) }
                trySend(list)
            }

            override fun onCancelled(error: DatabaseError) {
                close(error.toException()) // encerra o Flow com erro em vez de derrubar o app
            }
        }
        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }

    /**
     * Busca (uma vez) os voos com a origem e o destino informados.
     * suspendCancellableCoroutine transforma o callback único do Firebase em uma função suspend.
     */
    suspend fun searchFlights(from: String, to: String): List<FlightModel> =
        suspendCancellableCoroutine { continuation ->
            val query = database.getReference("Flights").orderByChild("from").equalTo(from)
            val listener = object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val flights = snapshot.children
                        .mapNotNull { it.getValue(FlightModel::class.java) }
                        .filter { it.to == to } // o Realtime DB só filtra por um campo; o destino filtramos aqui
                    if (continuation.isActive) continuation.resume(flights)
                }

                override fun onCancelled(error: DatabaseError) {
                    if (continuation.isActive) continuation.resumeWithException(error.toException())
                }
            }
            query.addListenerForSingleValueEvent(listener)
            continuation.invokeOnCancellation { query.removeEventListener(listener) }
        }
}
