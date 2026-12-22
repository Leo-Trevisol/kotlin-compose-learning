@file:OptIn(ExperimentalMaterial3Api::class)

package br.com.leotrevisol.composeplayground.examples.intermediate

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import br.com.leotrevisol.composeplayground.ui.theme.PlaygroundTheme
import kotlinx.serialization.Serializable
import java.util.Locale

/*
 * I09 — Navegação type-safe (Navigation Compose 2.8+)
 *
 * 1) Declare cada destino como um tipo @Serializable:
 *        @Serializable object ShopHome
 *        @Serializable data class ProductDetail(val productId: Int)
 *
 * 2) Monte o grafo:
 *        NavHost(navController, startDestination = ShopHome) {
 *            composable<ShopHome> { ... }
 *            composable<ProductDetail> { entry -> val args = entry.toRoute<ProductDetail>() }
 *        }
 *
 * 3) Navegue passando o OBJETO:  navController.navigate(ProductDetail(productId = 3))
 *
 * Boas práticas:
 *  • Telas recebem CALLBACKS (onProductClick), não o NavController.
 *  • Passe só IDs como argumento; busque o objeto completo na tela de destino.
 *  • Em barras inferiores use popUpTo + launchSingleTop + saveState/restoreState.
 *
 * Este exemplo tem o próprio NavHost interno, separado do NavHost do app.
 */

// ------------------------------------------------------------------ Rotas
@Serializable internal object ShopHome
@Serializable internal data class ProductDetail(val productId: Int)
@Serializable internal object ShopCart

// ------------------------------------------------------------------ Dados
private data class Product(val id: Int, val name: String, val price: Double, val description: String)

private val products = listOf(
    Product(1, "Teclado mecânico", 349.90, "Switches táteis, layout ABNT2 e iluminação RGB."),
    Product(2, "Mouse sem fio", 129.90, "Sensor de 16.000 DPI e bateria para 70 horas."),
    Product(3, "Monitor 27\"", 1499.00, "Painel IPS 1440p, 165 Hz, ideal para programar."),
    Product(4, "Headset", 279.00, "Som surround e microfone com cancelamento de ruído."),
    Product(5, "Webcam Full HD", 219.90, "1080p a 60 fps com foco automático.")
)

@Composable
fun NavigationExample() {
    val navController = rememberNavController()
    val cart = remember { mutableStateListOf<Int>() }

    // Observa o topo da pilha para destacar a aba e mostrar a pilha atual
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            NavigationBar(windowInsets = WindowInsets(0)) {
                NavigationBarItem(
                    selected = currentDestination?.hierarchy?.any { it.hasRoute<ShopHome>() } == true ||
                        currentDestination?.hasRoute<ProductDetail>() == true,
                    onClick = {
                        navController.navigate(ShopHome) {
                            // Volta até o início do grafo, sem empilhar várias "Home"
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = { Icon(Icons.Filled.Home, contentDescription = null) },
                    label = { Text("Loja") }
                )
                NavigationBarItem(
                    selected = currentDestination?.hasRoute<ShopCart>() == true,
                    onClick = {
                        navController.navigate(ShopCart) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = {
                        BadgedBox(badge = { if (cart.isNotEmpty()) Badge { Text("${cart.size}") } }) {
                            Icon(Icons.Filled.ShoppingCart, contentDescription = null)
                        }
                    },
                    label = { Text("Carrinho") }
                )
            }
        }
    ) { innerPadding ->
        Column(Modifier.padding(innerPadding)) {
            // Mostra a pilha de navegação (só para estudo)
            BackStackBanner(routeName = currentDestination?.route ?: "-")

            NavHost(
                navController = navController,
                startDestination = ShopHome,
                modifier = Modifier.weight(1f)
            ) {
                composable<ShopHome> {
                    ProductListScreen(
                        onProductClick = { id -> navController.navigate(ProductDetail(productId = id)) }
                    )
                }
                composable<ProductDetail> { entry ->
                    val args = entry.toRoute<ProductDetail>()
                    ProductDetailScreen(
                        productId = args.productId,
                        isInCart = args.productId in cart,
                        onAddToCart = { if (args.productId !in cart) cart.add(args.productId) },
                        onBack = { navController.popBackStack() },
                        onGoToCart = { navController.navigate(ShopCart) { launchSingleTop = true } }
                    )
                }
                composable<ShopCart> {
                    CartScreen(
                        items = cart.mapNotNull { id -> products.firstOrNull { it.id == id } },
                        onRemove = { cart.remove(it) },
                        onProductClick = { id -> navController.navigate(ProductDetail(id)) }
                    )
                }
            }
        }
    }
}

@Composable
private fun BackStackBanner(routeName: String) {
    Surface(color = MaterialTheme.colorScheme.secondaryContainer) {
        Text(
            text = "Rota atual: " + routeName.substringAfterLast('.'),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelMedium,
            fontFamily = FontFamily.Monospace
        )
    }
}

// ------------------------------------------------------------------ Telas
// Nenhuma delas conhece o NavController: só recebem dados e callbacks.

@Composable
private fun ProductListScreen(onProductClick: (Int) -> Unit) {
    LazyColumn(contentPadding = PaddingValues(vertical = 8.dp)) {
        items(products, key = { it.id }) { product ->
            ListItem(
                headlineContent = { Text(product.name) },
                supportingContent = { Text(formatPrice(product.price)) },
                trailingContent = { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null) },
                modifier = Modifier.clickableItem { onProductClick(product.id) }
            )
            HorizontalDivider()
        }
    }
}

@Composable
private fun ProductDetailScreen(
    productId: Int,
    isInCart: Boolean,
    onAddToCart: () -> Unit,
    onBack: () -> Unit,
    onGoToCart: () -> Unit
) {
    // Recebemos só o ID e buscamos o objeto aqui (em app real: no ViewModel/repositório).
    val product = remember(productId) { products.firstOrNull { it.id == productId } }

    Column(
        Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar") }
            Text("Detalhe (productId = $productId)", style = MaterialTheme.typography.labelLarge)
        }
        if (product == null) {
            Text("Produto não encontrado")
        } else {
            Text(product.name, style = MaterialTheme.typography.headlineSmall)
            Text(formatPrice(product.price), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
            Text(product.description, style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.weight(1f))
            if (isInCart) {
                OutlinedButton(onClick = onGoToCart, modifier = Modifier.fillMaxWidth()) { Text("Já está no carrinho • Ver carrinho") }
            } else {
                Button(onClick = onAddToCart, modifier = Modifier.fillMaxWidth()) { Text("Adicionar ao carrinho") }
            }
        }
    }
}

@Composable
private fun CartScreen(items: List<Product>, onRemove: (Int) -> Unit, onProductClick: (Int) -> Unit) {
    if (items.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Carrinho vazio. Adicione algo na Loja!")
        }
        return
    }
    Column(Modifier.fillMaxSize()) {
        LazyColumn(Modifier.weight(1f)) {
            items(items, key = { it.id }) { product ->
                ListItem(
                    headlineContent = { Text(product.name) },
                    supportingContent = { Text(formatPrice(product.price)) },
                    trailingContent = {
                        IconButton(onClick = { onRemove(product.id) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Remover ${product.name}")
                        }
                    },
                    modifier = Modifier.clickableItem { onProductClick(product.id) }
                )
            }
        }
        HorizontalDivider()
        Text(
            "Total: ${formatPrice(items.sumOf { it.price })}",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(16.dp)
        )
    }
}

private fun formatPrice(value: Double): String = "R$ %.2f".format(Locale.forLanguageTag("pt-BR"), value)

private fun Modifier.clickableItem(onClick: () -> Unit): Modifier = this.clickable(onClick = onClick)

@Preview(showBackground = true, heightDp = 640)
@Composable
private fun NavigationExamplePreview() {
    PlaygroundTheme { NavigationExample() }
}
