package com.example.topupku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.topupku.ui.auth.AuthViewModel
import com.example.topupku.ui.auth.LoginScreen
import com.example.topupku.ui.auth.RegisterScreen
import com.example.topupku.ui.detail.DetailScreen
import com.example.topupku.ui.home.HomeScreen
import com.example.topupku.ui.theme.TopUpKuTheme
import com.example.topupku.utils.Screen
import com.google.firebase.auth.FirebaseAuth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TopUpKuTheme {
                MainAppStructure()
            }
        }
    }
}

@Composable
fun MainAppStructure() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()

    val navigationItems = listOf(Screen.Home, Screen.Favorite, Screen.History, Screen.Profile)
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            if (navigationItems.any { it.route == currentRoute }) {
                NavigationBar {
                    navigationItems.forEach { item ->
                        NavigationBarItem(
                            icon = { Icon(imageVector = item.icon, contentDescription = item.title) },
                            label = { Text(text = item.title) },
                            selected = currentRoute == item.route,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    restoreState = true
                                    launchSingleTop = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "splash", // UBAH DI SINI: Aplikasi selalu dimulai dari splash
            modifier = Modifier.padding(innerPadding)
        ) {
            // Halaman Loading Awal
            composable("splash") {
                com.example.topupku.ui.splash.SplashScreen(
                    onInitializationComplete = { targetDestination ->
                        navController.navigate(targetDestination) {
                            // Hapus halaman splash dari tumpukan backstack agar tidak bisa di-back
                            popUpTo("splash") { inclusive = true }
                        }
                    }
                )
            }

            // Halaman Auth
            composable("login") {
                LoginScreen(
                    viewModel = authViewModel,
                    onLoginSuccess = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo("login") { inclusive = true }
                        }
                    },
                    onNavigateToRegister = { navController.navigate("register") }
                )
            }
            composable("register") {
                RegisterScreen(
                    viewModel = authViewModel,
                    onRegisterSuccess = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo("login") { inclusive = true }
                        }
                    },
                    onNavigateToLogin = { navController.popBackStack() }
                )
            }

            // Halaman Utama setelah masuk/login
            composable(Screen.Home.route) {
                HomeScreen(onProductClick = { productId -> navController.navigate("detail/$productId") })
            }
            composable(Screen.Favorite.route) {
                com.example.topupku.ui.favorite.FavoriteScreen(onGameClick = { gameId -> navController.navigate("detail/$gameId") })
            }
            composable(Screen.History.route) {
                com.example.topupku.ui.history.HistoryScreen()
            }
            composable(Screen.Profile.route) {
                com.example.topupku.ui.profile.AccountScreen(
                    onLogoutClick = {
                        // 1. Proses Sign Out dari Firebase
                        com.google.firebase.auth.FirebaseAuth.getInstance().signOut()

                        // 2. Arahkan kembali ke halaman Login
                        navController.navigate("login") {
                            // Bersihkan seluruh tumpukan halaman backstack agar tidak bisa di-back kembali ke Home
                            popUpTo(navController.graph.id) {
                                inclusive = true
                            }
                        }
                    }
                )
            }

            composable("detail/{gameId}") { backStackEntry ->
                val gameId = backStackEntry.arguments?.getString("gameId")
                DetailScreen(
                    gameId = gameId,
                    onBackClick = { navController.popBackStack() },
                    onCheckoutClick = { /* Ke halaman payment */ }
                )
            }
        }
    }
}