package net.tecnoquia.android.examtrainer.ui.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import kotlin.reflect.KClass
import kotlinx.serialization.Serializable
import net.tecnoquia.android.examtrainer.R
import net.tecnoquia.android.examtrainer.ui.common.CenteredContent
import net.tecnoquia.android.examtrainer.ui.exams.ExamSelectionContainer
import net.tecnoquia.android.examtrainer.ui.exams.detail.ExamDetailContainer
import net.tecnoquia.android.examtrainer.ui.home.HomeScreen
import net.tecnoquia.android.examtrainer.ui.result.ResultContainer
import net.tecnoquia.android.examtrainer.ui.settings.SettingsContainer
import net.tecnoquia.android.examtrainer.ui.simulation.SimulationContainer
import net.tecnoquia.android.examtrainer.ui.statistics.StatisticsContainer

@Serializable
data object HomeRoute

@Serializable
data object ExamSelectionRoute

@Serializable
data class ExamDetailRoute(val examId: Int)

@Serializable
data class ExamSimulationRoute(val examId: Int)

@Serializable
data class ExamResultRoute(val attemptId: String)

@Serializable
data object StatisticsRoute

@Serializable
data object SettingsRoute

@Serializable
data object LoginRoute

@Serializable
data object RegisterRoute

/**
 * Destino principal de la navegación. `routes` son todas las rutas que cuentan como "estar en
 * este apartado": así Exámenes sigue marcado mientras se ve el detalle o el simulacro.
 */
private data class TopLevelDestination(
    val route: Any,
    val routes: List<KClass<*>>,
    val labelRes: Int,
    val icon: ImageVector,
)

private val topLevelDestinations = listOf(
    TopLevelDestination(HomeRoute, listOf(HomeRoute::class), R.string.navigation_home, Icons.Filled.Home),
    TopLevelDestination(
        ExamSelectionRoute,
        listOf(
            ExamSelectionRoute::class,
            ExamDetailRoute::class,
            ExamSimulationRoute::class,
            ExamResultRoute::class,
        ),
        R.string.navigation_exams,
        Icons.AutoMirrored.Filled.List,
    ),
    TopLevelDestination(
        StatisticsRoute,
        listOf(StatisticsRoute::class),
        R.string.navigation_statistics,
        Icons.Filled.Info,
    ),
    TopLevelDestination(
        SettingsRoute,
        listOf(SettingsRoute::class),
        R.string.navigation_settings,
        Icons.Filled.Settings,
    ),
)

/**
 * Raíz de la app. La navegación principal se adapta al ancho de la ventana: barra inferior
 * en ventanas compactas (móvil en vertical) y riel lateral en las demás.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExamTrainerApp(widthSizeClass: WindowWidthSizeClass) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val useBottomBar = widthSizeClass == WindowWidthSizeClass.Compact

    fun isSelected(item: TopLevelDestination): Boolean =
        currentDestination?.hierarchy?.any { destination ->
            item.routes.any { destination.hasRoute(it) }
        } == true

    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.navigation_title)) }) },
        bottomBar = {
            if (useBottomBar) {
                NavigationBar {
                    topLevelDestinations.forEach { item ->
                        NavigationBarItem(
                            selected = isSelected(item),
                            onClick = { navController.navigateToTopLevel(item.route) },
                            icon = { Icon(item.icon, contentDescription = null) },
                            label = { Text(stringResource(item.labelRes)) },
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        Row(modifier = Modifier.padding(innerPadding)) {
            if (!useBottomBar) {
                // El Scaffold ya descuenta las barras del sistema en `innerPadding`; sin esto el
                // riel las sumaría una segunda vez.
                NavigationRail(windowInsets = WindowInsets(0, 0, 0, 0)) {
                    topLevelDestinations.forEach { item ->
                        NavigationRailItem(
                            selected = isSelected(item),
                            onClick = { navController.navigateToTopLevel(item.route) },
                            icon = { Icon(item.icon, contentDescription = null) },
                            label = { Text(stringResource(item.labelRes)) },
                        )
                    }
                }
            }
            AppNavHost(
                navController = navController,
                isWide = !useBottomBar,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun AppNavHost(
    navController: NavHostController,
    isWide: Boolean,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = HomeRoute,
        modifier = modifier,
    ) {
        composable<HomeRoute> {
            HomeScreen(
                onSelectExam = { navController.navigate(ExamSelectionRoute) },
                onLogin = { navController.navigate(LoginRoute) }
            )
        }
        composable<ExamSelectionRoute> {
            CenteredContent {
                ExamSelectionContainer(
                    onOpenExam = { examId ->
                        navController.navigate(ExamDetailRoute(examId))
                    }
                )
            }
        }
        composable<ExamDetailRoute> {
            CenteredContent {
                ExamDetailContainer(
                    onStartExam = { examId ->
                        navController.navigate(ExamSimulationRoute(examId))
                    }
                )
            }
        }
        composable<ExamSimulationRoute> {
            SimulationContainer(
                isWide = isWide,
                onShowResult = { attemptId ->
                    // Se saca el simulacro de la pila: volver atrás desde el resultado
                    // no debe reabrir un simulacro ya terminado.
                    navController.navigate(ExamResultRoute(attemptId)) {
                        popUpTo<ExamSimulationRoute> { inclusive = true }
                    }
                }
            )
        }
        composable<ExamResultRoute> {
            CenteredContent {
                ResultContainer(
                    onOpenStatistics = { navController.navigate(StatisticsRoute) }
                )
            }
        }
        composable<StatisticsRoute> {
            StatisticsContainer(
                isWide = isWide,
                onOpenAttempt = { attemptId ->
                    navController.navigate(ExamResultRoute(attemptId))
                }
            )
        }
        composable<SettingsRoute> {
            CenteredContent { SettingsContainer() }
        }
        composable<LoginRoute> {
            CenteredContent {
                PlaceholderDestination(
                    title = stringResource(R.string.login_title),
                    description = stringResource(R.string.login_description),
                    actionLabel = stringResource(R.string.login_register),
                    onAction = { navController.navigate(RegisterRoute) }
                )
            }
        }
        composable<RegisterRoute> {
            CenteredContent {
                PlaceholderDestination(
                    title = stringResource(R.string.register_title),
                    description = stringResource(R.string.register_description),
                    actionLabel = stringResource(R.string.register_back_to_login),
                    onAction = { navController.popBackStack() }
                )
            }
        }
    }
}

@Composable
private fun PlaceholderDestination(
    title: String,
    description: String,
    actionLabel: String? = null,
    onAction: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(title, style = MaterialTheme.typography.headlineSmall)
        Text(description, style = MaterialTheme.typography.bodyLarge)
        if (actionLabel != null) {
            Button(onClick = onAction) {
                Text(actionLabel)
            }
        }
    }
}

private fun <T : Any> NavHostController.navigateToTopLevel(route: T) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}
