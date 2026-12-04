package com.ribollitiago.tvshows.presentation.navigation

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navigation
import androidx.navigation.toRoute
import com.ribollitiago.tvshows.di.AppComponent
import com.ribollitiago.tvshows.presentation.details.DetailsScreen
import com.ribollitiago.tvshows.presentation.details.DetailsViewModel
import com.ribollitiago.tvshows.presentation.home.HomeScreen
import com.ribollitiago.tvshows.presentation.home.HomeViewModel

@Composable
fun AppNavigation(
    appComponent: AppComponent,
    darkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onToggleLanguage: () -> Unit,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Route.Home,
        modifier = modifier
    ) {
        composable<Route.Home> {
            val viewModel: HomeViewModel = viewModel(
                factory = viewModelFactory {
                    initializer { appComponent.homeViewModel() }
                }
            )

            HomeScreen(
                viewModel = viewModel,
                onShowClick = { id -> navController.navigate(Route.Details(id)) },
                darkTheme = darkTheme,
                onToggleTheme = onToggleTheme,
                onToggleLanguage = onToggleLanguage
            )
        }

        composable<Route.Details> { entry ->
            val args = entry.toRoute<Route.Details>()
            val viewModel: DetailsViewModel = viewModel(
                factory = viewModelFactory {
                    initializer { appComponent.detailsViewModelFactory().create(args.id) }
                }
            )

            DetailsScreen(
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() }
                )
        }
    }
}