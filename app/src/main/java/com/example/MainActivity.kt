package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.local.AppDatabase
import com.example.data.repository.OracleRepository
import com.example.ui.screens.MainHubScreen
import com.example.ui.screens.MovieDetailScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.GoldAccent
import com.example.ui.viewmodel.*

class MainActivity : ComponentActivity() {

    private val database by lazy { AppDatabase.getDatabase(applicationContext) }
    private val oracleRepository by lazy { OracleRepository(database.oracleDao()) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val factory = remember { ViewModelFactory(applicationContext) }

                // Retrieve all viewmodels compiled safely
                val onboardingViewModel: OnboardingViewModel = viewModel(factory = factory)
                val pharmacyViewModel: PharmacyViewModel = viewModel(factory = factory)
                val chatViewModel: ChatViewModel = viewModel(factory = factory)
                val detailViewModel: DetailViewModel = viewModel(factory = factory)
                val vaultViewModel: VaultViewModel = viewModel(factory = factory)
                val analyticsViewModel: AnalyticsViewModel = viewModel(factory = factory)
                val discoveryViewModel: DiscoveryViewModel = viewModel(factory = factory)

                val userProfileState = oracleRepository.userProfile.collectAsState(initial = null)
                val userProfile = userProfileState.value
                var isLoaded by remember { mutableStateOf(false) }

                LaunchedEffect(userProfileState.value) {
                    isLoaded = true
                }

                if (!isLoaded) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFF121212)),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = GoldAccent)
                    }
                } else {
                    val navController = rememberNavController()
                    val startDestination = if (userProfile?.isOnboarded == true) "main_hub" else "onboarding"

                    NavHost(
                        navController = navController,
                        startDestination = startDestination,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        composable("onboarding") {
                            OnboardingScreen(
                                viewModel = onboardingViewModel,
                                onOnboardingComplete = {
                                    navController.navigate("main_hub") {
                                        popUpTo("onboarding") { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable("main_hub") {
                            MainHubScreen(
                                pharmacyViewModel = pharmacyViewModel,
                                chatViewModel = chatViewModel,
                                vaultViewModel = vaultViewModel,
                                analyticsViewModel = analyticsViewModel,
                                discoveryViewModel = discoveryViewModel,
                                onNavigateToDetail = { movieId ->
                                    navController.navigate("detail/$movieId")
                                }
                            )
                        }

                        composable(
                            route = "detail/{movieId}",
                            arguments = listOf(navArgument("movieId") { type = NavType.IntType })
                        ) { backStackEntry ->
                            val movieId = backStackEntry.arguments?.getInt("movieId") ?: 0
                            MovieDetailScreen(
                                movieId = movieId,
                                viewModel = detailViewModel,
                                onBack = { navController.popBackStack() },
                                onNavigateToDetail = { nextId ->
                                    // Navigate to a similar movie detail screen by replacing current stack
                                    navController.navigate("detail/$nextId") {
                                        popUpTo("detail/$movieId") { inclusive = true }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
