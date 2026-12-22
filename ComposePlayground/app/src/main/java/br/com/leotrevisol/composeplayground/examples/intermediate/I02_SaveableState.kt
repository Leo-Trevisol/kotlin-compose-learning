package br.com.leotrevisol.composeplayground.examples.intermediate

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.com.leotrevisol.composeplayground.ui.components.CodeHint
import br.com.leotrevisol.composeplayground.ui.components.DemoSection
import br.com.leotrevisol.composeplayground.ui.components.ExampleColumn
import br.com.leotrevisol.composeplayground.ui.components.InfoPill
import br.com.leotrevisol.composeplayground.ui.theme.PlaygroundTheme

/*
 * I02 — rememberSaveable e state holders
 *
 * remember          → sobrevive à RECOMPOSIÇÃO
 * rememberSaveable  → sobrevive também à RECRIAÇÃO da Activity (girar a tela,
 *                     trocar tema/idioma, o sistema matar o processo em segundo plano)
 *
 * rememberSaveable salva no Bundle, então o tipo precisa ser salvável:
 *   tipos primitivos, String, enum, Parcelable/Serializable... ou um Saver customizado.
 *
 * Quando a lógica de UI cresce, junte estado + regras numa classe "state holder"
 * (plain class) e crie um rememberXxxState() para ela.
 */

/** Tipo nosso, que o Bundle não sabe salvar sozinho. */
private data class City(val name: String, val state: String)

/** Ensina o rememberSaveable a converter City ↔ List<String>. */
private val CitySaver: Saver<City, Any> = listSaver(
    save = { listOf(it.name, it.state) },
    restore = { City(name = it[0], state = it[1]) }
)

private val cities = listOf(
    City("Porto Alegre", "RS"), City("Caxias do Sul", "RS"),
    City("Florianópolis", "SC"), City("Curitiba", "PR")
)

@Composable
fun SaveableStateExample() {
    ExampleColumn {
        DemoSection(
            title = "1. remember x rememberSaveable",
            description = "Some nos dois contadores e depois GIRE o celular (ou troque o tema claro/escuro). " +
                "Só o da direita mantém o valor."
        ) {
            var withRemember by remember { mutableIntStateOf(0) }
            var withSaveable by rememberSaveable { mutableIntStateOf(0) }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = { withRemember++ }, modifier = Modifier.weight(1f)) {
                    Text("remember: $withRemember")
                }
                Button(onClick = { withSaveable++ }, modifier = Modifier.weight(1f)) {
                    Text("saveable: $withSaveable")
                }
            }
        }

        DemoSection(
            title = "2. Saver customizado",
            description = "City é uma data class comum. O listSaver diz como transformá-la em algo salvável."
        ) {
            var city by rememberSaveable(stateSaver = CitySaver) { mutableStateOf(cities.first()) }
            cities.forEach { option ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = option == city, onClick = { city = option })
                    Text("${option.name} - ${option.state}")
                }
            }
            InfoPill("Escolhida: ${city.name}/${city.state} (gire a tela!)")
            CodeHint(
                """
                val CitySaver = listSaver<City, String>(
                    save = { listOf(it.name, it.state) },
                    restore = { City(it[0], it[1]) }
                )
                var city by rememberSaveable(stateSaver = CitySaver) {
                    mutableStateOf(City("Porto Alegre", "RS"))
                }
                """
            )
            Text(
                "Alternativa: anotar a classe com @Parcelize (plugin kotlin-parcelize) — aí não precisa de Saver.",
                style = MaterialTheme.typography.bodySmall
            )
        }

        DemoSection(
            title = "3. State holder (classe de estado)",
            description = "Estado + regras de UI numa classe. O Composable só desenha."
        ) {
            val searchState = rememberSearchState()
            OutlinedTextField(
                value = searchState.query,
                onValueChange = searchState::onQueryChange,
                label = { Text("Buscar cidade") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = searchState.onlyRs, onCheckedChange = { searchState.onlyRs = it })
                Text("Só RS")
            }
            searchState.results.forEach { Text("• ${it.name} - ${it.state}") }
            if (searchState.results.isEmpty()) Text("Nada encontrado.")
            CodeHint(
                """
                @Stable
                class SearchState(initialQuery: String) {
                    var query by mutableStateOf(initialQuery)
                        private set
                    var onlyRs by mutableStateOf(false)
                    val results: List<City>
                        get() = cities.filter { ... }   // regra de UI centralizada

                    fun onQueryChange(new: String) { query = new.take(30) }
                }

                @Composable
                fun rememberSearchState() = rememberSaveable(saver = ...) { SearchState("") }
                """
            )
        }
    }
}

/**
 * State holder: guarda o estado da busca e concentra as regras.
 * @Stable diz ao Compose que mudanças nas propriedades públicas serão notificadas
 * (são mutableStateOf), então ele pode confiar na comparação para pular recomposições.
 */
@Stable
private class SearchState(initialQuery: String, initialOnlyRs: Boolean) {
    var query by mutableStateOf(initialQuery)
        private set
    var onlyRs by mutableStateOf(initialOnlyRs)

    val results: List<City>
        get() = cities.filter { city ->
            city.name.contains(query, ignoreCase = true) && (!onlyRs || city.state == "RS")
        }

    fun onQueryChange(newQuery: String) {
        query = newQuery.take(30) // regra: no máximo 30 caracteres
    }

    companion object {
        /** Saver para o state holder também sobreviver à rotação. */
        val Saver: Saver<SearchState, Any> = listSaver(
            save = { listOf<Any>(it.query, it.onlyRs) },
            restore = { SearchState(it[0] as String, it[1] as Boolean) }
        )
    }
}

@Composable
private fun rememberSearchState(): SearchState =
    rememberSaveable(saver = SearchState.Saver) { SearchState(initialQuery = "", initialOnlyRs = false) }

@Preview(showBackground = true, heightDp = 1100)
@Composable
private fun SaveableStateExamplePreview() {
    PlaygroundTheme { Surface { SaveableStateExample() } }
}
