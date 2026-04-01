package edu.gvsu.cis.dyslexia


import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import edu.gvsu.cis.dyslexia.ui.theme.DyslexiaTheme

class MainActivity : ComponentActivity() {
    val viewModel by viewModels<AppViewModel>()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DyslexiaTheme {
                val nc = rememberNavController()
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { padding ->
                    NavHost(
                        modifier = Modifier.padding(padding),
                        navController = nc,
                        startDestination = Route.WordScreen
                    ) {

                        composable<Route.WordScreen> {
                            WordScreen(
                                viewModel = viewModel,
                                goToSettings = { nc.navigate(Route.SettingsScreen) },
                                goToHistory = { nc.navigate(Route.ListHistoryScreen) }
                            )
                        }

                        composable<Route.ListHistoryScreen> {
                            ListHistoryScreen(
                                viewModel = viewModel,
                                goToSelectedHistory = { index ->
                                    nc.navigate(Route.SelectedHistoryScreen(index))
                                },
                                goToWordScreen = { nc.navigate(Route.WordScreen) }
                            )
                        }

                        composable<Route.SelectedHistoryScreen> { backStackEntry ->
                            val route = backStackEntry.toRoute<Route.SelectedHistoryScreen>()

                            SelectedHistoryScreen(
                                viewModel = viewModel,
                                index = route.index,
                                goToListHistoryScreen = { nc.navigate(Route.ListHistoryScreen) },
                                goToWordScreen = { nc.navigate(Route.WordScreen) }
                            )
                        }

                        composable<Route.SettingsScreen> {
                            SettingsScreen(
                                viewModel = viewModel,
                                goToWordScreen = { nc.navigate(Route.WordScreen) }
                            )
                        }
                    }
                }
            }
        }
    }
}