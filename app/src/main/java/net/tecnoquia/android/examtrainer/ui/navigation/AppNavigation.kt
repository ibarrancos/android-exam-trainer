package net.tecnoquia.android.examtrainer.ui.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import kotlinx.serialization.Serializable
import net.tecnoquia.android.examtrainer.R
import net.tecnoquia.android.examtrainer.ui.apitest.ApiTestContainer
import net.tecnoquia.android.examtrainer.ui.home.HomeScreen

@Serializable
data object HomeRoute

@Serializable
data object ExamSelectionRoute

@Serializable
data class ExamSimulationRoute(val examId: Int)

@Serializable
data class ExamResultRoute(val examId: Int)

@Serializable
data object StatisticsRoute

@Serializable
data object SettingsRoute

@Serializable
data object LoginRoute

@Serializable
data object RegisterRoute

@Serializable
data object ApiTestRoute

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExamTrainerApp() {
    val navController = rememberNavController()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.navigation_title)) },
                actions = {
                    AppNavigationMenu(
                        onNavigate = { destination ->
                            navController.navigateToTopLevel(destination)
                        }
                    )
                }
            )
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = HomeRoute,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable<HomeRoute> {
                HomeScreen(
                    onSelectExam = { navController.navigate(ExamSelectionRoute) },
                    onLogin = { navController.navigate(LoginRoute) }
                )
            }
            composable<ExamSelectionRoute> {
                ExamSelectionDestination(
                    onOpenExam = { examId ->
                        navController.navigate(ExamSimulationRoute(examId))
                    }
                )
            }
            composable<ExamSimulationRoute> { entry ->
                val route = entry.toRoute<ExamSimulationRoute>()
                PlaceholderDestination(
                    title = stringResource(R.string.exam_simulation_title),
                    description = stringResource(
                        R.string.exam_simulation_description,
                        route.examId
                    ),
                    actionLabel = stringResource(R.string.exam_show_result),
                    onAction = {
                        navController.navigate(ExamResultRoute(route.examId))
                    }
                )
            }
            composable<ExamResultRoute> { entry ->
                val route = entry.toRoute<ExamResultRoute>()
                PlaceholderDestination(
                    title = stringResource(R.string.exam_result_title),
                    description = stringResource(
                        R.string.exam_result_description,
                        route.examId
                    ),
                    actionLabel = stringResource(R.string.exam_open_statistics),
                    onAction = { navController.navigate(StatisticsRoute) }
                )
            }
            composable<StatisticsRoute> {
                PlaceholderDestination(
                    title = stringResource(R.string.statistics_title),
                    description = stringResource(R.string.statistics_description)
                )
            }
            composable<SettingsRoute> {
                PlaceholderDestination(
                    title = stringResource(R.string.settings_title),
                    description = stringResource(R.string.settings_description)
                )
            }
            composable<LoginRoute> {
                PlaceholderDestination(
                    title = stringResource(R.string.login_title),
                    description = stringResource(R.string.login_description),
                    actionLabel = stringResource(R.string.login_register),
                    onAction = { navController.navigate(RegisterRoute) }
                )
            }
            composable<ApiTestRoute> {
                ApiTestContainer()
            }
            composable<RegisterRoute> {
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

private enum class MainMenuDestination {
    HOME,
    EXAMS,
    STATISTICS,
    SETTINGS,
    API_TEST
}

@Composable
private fun AppNavigationMenu(onNavigate: (MainMenuDestination) -> Unit) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val menuDescription = stringResource(R.string.navigation_menu_description)

    Box {
        IconButton(
            onClick = { expanded = true },
            modifier = Modifier.semantics {
                contentDescription = menuDescription
            }
        ) {
            Text(
                text = "⋮",
                style = MaterialTheme.typography.titleLarge
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.navigation_home)) },
                onClick = {
                    expanded = false
                    onNavigate(MainMenuDestination.HOME)
                }
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.navigation_exams)) },
                onClick = {
                    expanded = false
                    onNavigate(MainMenuDestination.EXAMS)
                }
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.navigation_statistics)) },
                onClick = {
                    expanded = false
                    onNavigate(MainMenuDestination.STATISTICS)
                }
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.navigation_settings)) },
                onClick = {
                    expanded = false
                    onNavigate(MainMenuDestination.SETTINGS)
                }
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.navigation_api_test)) },
                onClick = {
                    expanded = false
                    onNavigate(MainMenuDestination.API_TEST)
                }
            )
        }
    }
}

@Composable
private fun ExamSelectionDestination(onOpenExam: (Int) -> Unit) {
    var examIdText by rememberSaveable { mutableStateOf("") }
    val examId = examIdText.toIntOrNull()?.takeIf { it > 0 }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(R.string.exam_selection_title),
            style = MaterialTheme.typography.headlineSmall
        )
        Text(stringResource(R.string.exam_selection_description))
        OutlinedTextField(
            value = examIdText,
            onValueChange = { value ->
                if (value.all(Char::isDigit)) {
                    examIdText = value
                }
            },
            label = { Text(stringResource(R.string.exam_id_label)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            isError = examIdText.isNotEmpty() && examId == null,
            supportingText = {
                if (examIdText.isNotEmpty() && examId == null) {
                    Text(stringResource(R.string.exam_id_error))
                }
            }
        )
        Button(
            onClick = { examId?.let(onOpenExam) },
            enabled = examId != null
        ) {
            Text(stringResource(R.string.exam_continue))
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

private fun NavHostController.navigateToTopLevel(destination: MainMenuDestination) {
    when (destination) {
        MainMenuDestination.HOME -> navigateToTopLevel(HomeRoute)
        MainMenuDestination.EXAMS -> navigateToTopLevel(ExamSelectionRoute)
        MainMenuDestination.STATISTICS -> navigateToTopLevel(StatisticsRoute)
        MainMenuDestination.SETTINGS -> navigateToTopLevel(SettingsRoute)
        MainMenuDestination.API_TEST -> navigateToTopLevel(ApiTestRoute)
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
