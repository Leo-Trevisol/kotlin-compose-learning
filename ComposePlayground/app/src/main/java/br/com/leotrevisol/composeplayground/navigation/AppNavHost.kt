package br.com.leotrevisol.composeplayground.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import br.com.leotrevisol.composeplayground.catalog.CatalogScreen
import br.com.leotrevisol.composeplayground.catalog.ExampleRegistry
import br.com.leotrevisol.composeplayground.catalog.ExampleScreen

/**
 * Grafo de navegação do app.
 *
 * Repare que as telas NÃO recebem o NavController: elas expõem callbacks
 * (onExampleClick, onBack) e quem decide para onde ir é este arquivo.
 * Isso deixa as telas reutilizáveis e fáceis de testar/pré-visualizar.
 */
@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = CatalogRoute,
        modifier = modifier
    ) {
        composable<CatalogRoute> {
            CatalogScreen(
                onExampleClick = { example ->
                    navController.navigate(ExampleRoute(exampleId = example.id))
                }
            )
        }

        composable<ExampleRoute> { backStackEntry ->
            // toRoute() reconstrói o objeto da rota com os argumentos já tipados
            val route: ExampleRoute = backStackEntry.toRoute()
            ExampleScreen(
                example = ExampleRegistry.byId(route.exampleId),
                onBack = { navController.popBackStack() }
            )
        }
    }
}
