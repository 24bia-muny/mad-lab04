package tz.ac.suza.cupcutcake.ui.Screen

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

// 1. Imerekebishwa hapa kusoma 'viewmodel' kwa herufi ndogo zote kwenye package
import tz.ac.suza.cupcutcake.ui.Screen.*
import tz.ac.suza.cupcutcake.ui.theme.CupcakeAppTheme
import tz.ac.suza.cupcutcake.viewModel.OrderViewModel
import tz.ac.suza.cupcutcake.viewmodel.OrderViewModel

enum class CupcakeScreen(val title: String) {
    Home("Hello App"),
    Greeting("Greeting"),
    Start("Start Order"),
    Flavor("Choose Flavor"),
    Pickup("Pickup Date"),
    Summary("Order Summary"),
    Settings("Settings")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CupcakeAppLayout(
    viewModel: OrderViewModel = viewModel()
) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsState()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: CupcakeScreen.Home.name

    val context = LocalContext.current

    CupcakeAppTheme(darkTheme = uiState.isDarkTheme) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(text = getTitleForRoute(currentRoute)) },
                    colors = TopAppBarDefaults.mediumTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    navigationIcon = {
                        if (currentRoute != CupcakeScreen.Home.name && currentRoute != CupcakeScreen.Start.name) {
                            IconButton(onClick = { navController.navigateUp() }) {
                                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                            }
                        }
                    }
                )
            },
            floatingActionButton = {
                if (currentRoute == CupcakeScreen.Home.name) {
                    FloatingActionButton(onClick = { navController.navigate(CupcakeScreen.Settings.name) }) {
                        Icon(imageVector = Icons.Default.Settings, contentDescription = "Settings")
                    }
                }
            },
            modifier = Modifier.fillMaxSize()
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = CupcakeScreen.Home.name,
                modifier = Modifier.padding(innerPadding)
            ) {
                composable(route = CupcakeScreen.Home.name) {
                    HomeScreen(
                        onGreetClicked = { name -> navController.navigate("greeting/$name") },
                        onStartCupcakeClicked = { navController.navigate(CupcakeScreen.Start.name) }
                    )
                }
                composable(
                    route = "greeting/{name}",
                    arguments = listOf(navArgument("name") { type = NavType.StringType })
                ) { backStackEntry ->
                    val name = backStackEntry.arguments?.getString("name") ?: ""
                    GreetingScreen(name = name, onBackClicked = { navController.popBackStack() })
                }
                composable(route = CupcakeScreen.Start.name) {
                    StartOrderScreen(
                        onNextButtonClicked = { quantity ->
                            viewModel.setQuantity(quantity)
                            navController.navigate(CupcakeScreen.Flavor.name)
                        }
                    )
                }
                composable(route = CupcakeScreen.Flavor.name) {
                    FlavorScreen(
                        options = listOf("Vanilla", "Chocolate", "Red Velvet", "Salted Caramel"),
                        onSelectionChanged = { viewModel.setFlavor(it) },
                        onNextButtonClicked = { navController.navigate(CupcakeScreen.Pickup.name) },
                        onCancelButtonClicked = { cancelOrderAndNavigateBack(viewModel, navController) }
                    )
                }
                composable(route = CupcakeScreen.Pickup.name) {
                    PickupScreen(
                        options = listOf("Today", "Tomorrow", "In 3 days"),
                        onSelectionChanged = { viewModel.setDate(it) },
                        onNextButtonClicked = { navController.navigate(CupcakeScreen.Summary.name) },
                        onCancelButtonClicked = { cancelOrderAndNavigateBack(viewModel, navController) }
                    )
                }
                composable(route = CupcakeScreen.Summary.name) {
                    SummaryScreen(
                        orderUiState = uiState,
                        onSendButtonClicked = { subject, summary ->
                            shareOrder(context, subject, summary)
                        },
                        onCancelButtonClicked = { cancelOrderAndNavigateBack(viewModel, navController) }
                    )
                }
                composable(route = CupcakeScreen.Settings.name) {
                    SettingsScreen(
                        isDarkTheme = uiState.isDarkTheme,
                        onThemeChanged = { viewModel.toggleTheme(it) }
                    )
                }
            }
        }
    }
}

private fun getTitleForRoute(route: String): String {
    if (route.startsWith("greeting/")) return CupcakeScreen.Greeting.title
    return CupcakeScreen.entries.find { it.name == route }?.title ?: "Cupcake App"
}

private fun cancelOrderAndNavigateBack(viewModel: OrderViewModel, navController: androidx.navigation.NavHostController) {
    viewModel.resetOrder()
    navController.popBackStack(CupcakeScreen.Start.name, inclusive = false)
}

private fun androidx.navigation.NavHostController.popBackStack(name: String, inclusive: Boolean) {
    TODO("Not yet implemented")
}

private fun shareOrder(context: Context, subject: String, summary: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, summary)
    }
    context.startActivity(Intent.createChooser(intent, "Share Cupcake Order"))
}
