package br.com.leotrevisol.composeplayground.navigation

import kotlinx.serialization.Serializable

// ---------------------------------------------------------------------------
// Rotas type-safe (Navigation Compose 2.8+).
// Cada destino é um tipo Kotlin @Serializable: nada de strings "detalhe/{id}".
// - object      -> destino sem argumentos
// - data class  -> destino com argumentos (as propriedades viram os args)
// ---------------------------------------------------------------------------

/** Tela inicial com a lista de exemplos. */
@Serializable
object CatalogRoute

/** Tela de um exemplo específico. */
@Serializable
data class ExampleRoute(val exampleId: String)
