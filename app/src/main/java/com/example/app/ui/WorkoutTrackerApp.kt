package com.example.app.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.app.ui.navigation.AppNavHost

/** Kostra aplikace – zatím jen navigace mezi seznamem, detailem a formulářem. */
@Composable
fun WorkoutTrackerApp(
    navController: NavHostController = rememberNavController()
) {
    AppNavHost(
        navController = navController,
        modifier = Modifier.fillMaxSize()
    )
}
