package com.tripplanner.app.ui.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.recommendation.ui.model.SelectedCity
import com.recommendation.ui.screen.RecommendationsScreen
import com.recommendation.ui.viewmodel.RecommendationsViewModel
import com.tripplanner.domain.model.City
import com.tripplanner.ui.screen.SearchScreen
import com.tripplanner.ui.viewmodel.SearchViewModel

private object Routes {
    const val SEARCH = "search"

    const val RECOMMENDATIONS =
        "recommendations?name={name}&country={country}" +
                "&latitude={latitude}&longitude={longitude}&timezone={timezone}"

    fun recommendations(city: City): String {
        return "recommendations" +
                "?name=${Uri.encode(city.name)}" +
                "&country=${Uri.encode(city.country.orEmpty())}" +
                "&latitude=${city.latitude}" +
                "&longitude=${city.longitude}" +
                "&timezone=${Uri.encode(city.timezone.orEmpty())}"
    }
}

@Composable
fun TripPlannerNavHost() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.SEARCH
    ) {
        composable(Routes.SEARCH) {
            val viewModel: SearchViewModel = hiltViewModel()

            SearchScreen(
                viewModel = viewModel,
                onCitySelected = { city ->
                    navController.navigate(Routes.recommendations(city))
                }
            )
        }

        composable(
            route = Routes.RECOMMENDATIONS,
            arguments = listOf(
                navArgument("name") {
                    type = NavType.StringType
                    defaultValue = ""
                },
                navArgument("country") {
                    type = NavType.StringType
                    defaultValue = ""
                },
                navArgument("latitude") {
                    type = NavType.StringType
                    defaultValue = "0"
                },
                navArgument("longitude") {
                    type = NavType.StringType
                    defaultValue = "0"
                },
                navArgument("timezone") {
                    type = NavType.StringType
                    defaultValue = ""
                }
            )
        ) { backStackEntry ->

            val arguments = requireNotNull(backStackEntry.arguments)

            val city = SelectedCity(
                name = arguments.getString("name").orEmpty(),
                country = arguments.getString("country")
                    ?.takeIf { it.isNotBlank() },
                latitude = arguments.getString("latitude")?.toDoubleOrNull() ?: 0.0,
                longitude = arguments.getString("longitude")?.toDoubleOrNull() ?: 0.0,
                timezone = arguments.getString("timezone")
                    ?.takeIf { it.isNotBlank() }
            )

            val viewModel: RecommendationsViewModel = hiltViewModel()

            RecommendationsScreen(
                city = city,
                viewModel = viewModel,
                onBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}