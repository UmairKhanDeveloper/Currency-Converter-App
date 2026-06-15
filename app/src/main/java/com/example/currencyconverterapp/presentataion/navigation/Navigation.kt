package com.example.currencyconverterapp.presentataion.navigation

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.currencyconverterapp.presentataion.screens.convert.Convert
import com.example.currencyconverterapp.presentataion.screens.histroy.History
import com.example.currencyconverterapp.presentataion.screens.rates.Rates
import com.example.currencyconverterapp.presentataion.screens.saved.Saved
import com.example.currencyconverterapp.viewmodel.FxViewModel

@Composable
fun Navigation(
    navController: NavHostController,
    viewModel: FxViewModel,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screens.Convert.route,
        modifier = modifier
    ) {
        composable(
            route = Screens.Convert.route,
            enterTransition = {
                fadeIn(tween(280, easing = FastOutSlowInEasing)) +
                    slideInHorizontally(
                        initialOffsetX = { it / 5 },
                        animationSpec = tween(320, easing = FastOutSlowInEasing)
                    )
            },
            exitTransition = {
                fadeOut(tween(200)) +
                    slideOutHorizontally(
                        targetOffsetX = { -it / 5 },
                        animationSpec = tween(260, easing = FastOutSlowInEasing)
                    )
            },
            popEnterTransition = {
                fadeIn(tween(280, easing = FastOutSlowInEasing)) +
                    slideInHorizontally(
                        initialOffsetX = { -it / 5 },
                        animationSpec = tween(320, easing = FastOutSlowInEasing)
                    )
            },
            popExitTransition = {
                fadeOut(tween(200)) +
                    slideOutHorizontally(
                        targetOffsetX = { it / 5 },
                        animationSpec = tween(260, easing = FastOutSlowInEasing)
                    )
            }
        ) { Convert(navController, viewModel) }
        composable(
            route = Screens.Rates.route,
            enterTransition = {
                fadeIn(tween(280, easing = FastOutSlowInEasing)) +
                    slideInHorizontally(
                        initialOffsetX = { it / 5 },
                        animationSpec = tween(320, easing = FastOutSlowInEasing)
                    )
            },
            exitTransition = {
                fadeOut(tween(200)) +
                    slideOutHorizontally(
                        targetOffsetX = { -it / 5 },
                        animationSpec = tween(260, easing = FastOutSlowInEasing)
                    )
            },
            popEnterTransition = {
                fadeIn(tween(280, easing = FastOutSlowInEasing)) +
                    slideInHorizontally(
                        initialOffsetX = { -it / 5 },
                        animationSpec = tween(320, easing = FastOutSlowInEasing)
                    )
            },
            popExitTransition = {
                fadeOut(tween(200)) +
                    slideOutHorizontally(
                        targetOffsetX = { it / 5 },
                        animationSpec = tween(260, easing = FastOutSlowInEasing)
                    )
            }
        ) { Rates(navController, viewModel) }
        composable(
            route = Screens.Saved.route,
            enterTransition = {
                fadeIn(tween(280, easing = FastOutSlowInEasing)) +
                    slideInHorizontally(
                        initialOffsetX = { it / 5 },
                        animationSpec = tween(320, easing = FastOutSlowInEasing)
                    )
            },
            exitTransition = {
                fadeOut(tween(200)) +
                    slideOutHorizontally(
                        targetOffsetX = { -it / 5 },
                        animationSpec = tween(260, easing = FastOutSlowInEasing)
                    )
            },
            popEnterTransition = {
                fadeIn(tween(280, easing = FastOutSlowInEasing)) +
                    slideInHorizontally(
                        initialOffsetX = { -it / 5 },
                        animationSpec = tween(320, easing = FastOutSlowInEasing)
                    )
            },
            popExitTransition = {
                fadeOut(tween(200)) +
                    slideOutHorizontally(
                        targetOffsetX = { it / 5 },
                        animationSpec = tween(260, easing = FastOutSlowInEasing)
                    )
            }
        ) { Saved(navController, viewModel) }
        composable(
            route = Screens.History.route,
            enterTransition = {
                fadeIn(tween(280, easing = FastOutSlowInEasing)) +
                    slideInHorizontally(
                        initialOffsetX = { it / 5 },
                        animationSpec = tween(320, easing = FastOutSlowInEasing)
                    )
            },
            exitTransition = {
                fadeOut(tween(200)) +
                    slideOutHorizontally(
                        targetOffsetX = { -it / 5 },
                        animationSpec = tween(260, easing = FastOutSlowInEasing)
                    )
            },
            popEnterTransition = {
                fadeIn(tween(280, easing = FastOutSlowInEasing)) +
                    slideInHorizontally(
                        initialOffsetX = { -it / 5 },
                        animationSpec = tween(320, easing = FastOutSlowInEasing)
                    )
            },
            popExitTransition = {
                fadeOut(tween(200)) +
                    slideOutHorizontally(
                        targetOffsetX = { it / 5 },
                        animationSpec = tween(260, easing = FastOutSlowInEasing)
                    )
            }
        ) { History(navController, viewModel) }
    }
}

sealed class Screens(val title: String, val route: String) {
    object Convert : Screens("Convert", "Convert")
    object Rates : Screens("Rates", "Rates")
    object Saved : Screens("Saved", "Saved")
    object History : Screens("History", "History")
}
