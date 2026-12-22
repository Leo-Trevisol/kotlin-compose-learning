package com.example.newappcompose.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.newappcompose.domain.FlightModel
import com.example.newappcompose.domain.LocationModel
import com.example.newappcompose.repository.MainRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** Estado da lista de localidades do formulário de busca. */
data class LocationsUiState(
    val isLoading: Boolean = true,
    val locations: List<LocationModel> = emptyList(),
    val errorMessage: String? = null
)

/**
 * ViewModel da tela de busca (Dashboard).
 *
 * ANTES era uma classe comum (não herdava de ViewModel) criada dentro do Composable —
 * ou seja, um objeto novo a cada recomposição, sem sobreviver à rotação de tela.
 * AGORA herda de androidx.lifecycle.ViewModel e é obtida com viewModel().
 */
class MainViewModel(
    private val repository: MainRepository = MainRepository()
) : ViewModel() {

    val locations: StateFlow<LocationsUiState> = repository.observeLocations()
        .map { LocationsUiState(isLoading = false, locations = it) }
        .catch { emit(LocationsUiState(isLoading = false, errorMessage = it.message ?: "Erro ao carregar localidades")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LocationsUiState())

    /** Busca os voos. É suspend: a tela chama dentro de uma coroutine (scope.launch). */
    suspend fun searchFlights(from: String, to: String): Result<List<FlightModel>> =
        runCatching { repository.searchFlights(from, to) }
}
