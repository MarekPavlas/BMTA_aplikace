package com.example.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.app.ui.detail.WorkoutDetailScreen
import com.example.app.ui.edit.WorkoutEditScreen
import com.example.app.ui.settings.SettingsScreen
import com.example.app.ui.sports.SportsScreen
import com.example.app.ui.stats.StatsScreen
import com.example.app.ui.workouts.WorkoutListScreen

/** Názvy cest (routes) pro navigaci. */
object Routes {
    const val WORKOUTS = "workouts"
    const val STATS = "stats"
    const val SETTINGS = "settings"
    const val SPORTS = "sports"

    const val ARG_WORKOUT_ID = "workoutId"
    const val DETAIL = "workout/{$ARG_WORKOUT_ID}"
    const val EDIT = "edit?$ARG_WORKOUT_ID={$ARG_WORKOUT_ID}"

    fun detail(workoutId: Long) = "workout/$workoutId"

    /** null = nový trénink. */
    fun edit(workoutId: Long? = null) =
        if (workoutId == null) "edit" else "edit?$ARG_WORKOUT_ID=$workoutId"
}

@Composable
fun AppNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Routes.WORKOUTS,
        modifier = modifier
    ) {
        composable(Routes.WORKOUTS) {
            WorkoutListScreen(
                onAddWorkout = { navController.navigate(Routes.edit()) },
                onOpenWorkout = { id -> navController.navigate(Routes.detail(id)) },
                onEditWorkout = { id -> navController.navigate(Routes.edit(id)) }
            )
        }
        composable(Routes.STATS) {
            StatsScreen(
                onOpenWorkout = { id -> navController.navigate(Routes.detail(id)) }
            )
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(
                onManageSports = { navController.navigate(Routes.SPORTS) }
            )
        }
        composable(Routes.SPORTS) {
            SportsScreen(onNavigateUp = { navController.navigateUp() })
        }
        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument(Routes.ARG_WORKOUT_ID) { type = NavType.LongType })
        ) {
            WorkoutDetailScreen(
                onNavigateUp = { navController.navigateUp() },
                onEditWorkout = { id -> navController.navigate(Routes.edit(id)) }
            )
        }
        composable(
            route = Routes.EDIT,
            arguments = listOf(
                navArgument(Routes.ARG_WORKOUT_ID) {
                    type = NavType.LongType
                    defaultValue = -1L
                }
            )
        ) {
            WorkoutEditScreen(onNavigateUp = { navController.navigateUp() })
        }
    }
}
