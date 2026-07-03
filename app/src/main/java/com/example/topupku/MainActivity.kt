package com.example.topupku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.topupku.ui.auth.AuthViewModel
import com.example.topupku.ui.auth.LoginScreen
import com.example.topupku.ui.auth.RegisterScreen
import com.example.topupku.ui.category.CategoryScreen
import com.example.topupku.ui.detail.DetailScreen
import com.example.topupku.ui.history.HistoryScreen
import com.example.topupku.ui.history.TransactionDetailScreen
import com.example.topupku.ui.home.HomeScreen
import com.example.topupku.ui.payment.CheckoutScreen
import com.example.topupku.ui.payment.PaymentScreen
import com.example.topupku.ui.profile.*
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
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (navigationItems.any { it.route == currentRoute }) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 8.dp
                ) {
                    navigationItems.forEach { item ->
                        val isSelected = currentRoute == item.route
                        NavigationBarItem(
                            icon = { 
                                Icon(
                                    imageVector = item.icon, 
                                    contentDescription = item.title,
                                    tint = if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray
                                ) 
                            },
                            label = { 
                                Text(
                                    text = item.title,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                ) 
                            },
                            selected = isSelected,
                            colors = NavigationBarItemDefaults.colors(
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                            ),
                            onClick = {
                                if (currentRoute != item.route) {
                                    navController.navigate(item.route) {
                                        popUpTo(navController.graph.findStartDestination().id) { 
                                            saveState = true 
                                        }
                                        restoreState = true
                                        launchSingleTop = true
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            NavHost(
                navController = navController,
                startDestination = "splash",
                modifier = Modifier.padding(innerPadding)
            ) {
                composable("splash") {
                    com.example.topupku.ui.splash.SplashScreen(
                        onInitializationComplete = { targetDestination ->
                            navController.navigate(targetDestination) {
                                popUpTo("splash") { inclusive = true }
                            }
                        }
                    )
                }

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

                composable(Screen.Home.route) {
                    HomeScreen(
                        onProductClick = { productId -> navController.navigate("detail/$productId") },
                        onCategoryClick = { title, key -> navController.navigate("category/$title/$key") }
                    )
                }

                composable("category/{title}/{key}") { backStackEntry ->
                    val title = backStackEntry.arguments?.getString("title") ?: ""
                    val key = backStackEntry.arguments?.getString("key") ?: ""
                    CategoryScreen(
                        categoryTitle = title,
                        categoryKey = key,
                        onBackClick = { navController.popBackStack() },
                        onProductClick = { productId -> navController.navigate("detail/$productId") }
                    )
                }
                composable(Screen.Favorite.route) {
                    com.example.topupku.ui.favorite.FavoriteScreen(
                        onProductClick = { productId -> navController.navigate("detail/$productId") }
                    )
                }
                composable(Screen.History.route) {
                    HistoryScreen(
                        onTransactionClick = { txId -> navController.navigate("transaction_detail/$txId") }
                    )
                }
                composable("transaction_detail/{txId}") { backStackEntry ->
                    val txId = backStackEntry.arguments?.getString("txId") ?: ""
                    TransactionDetailScreen(
                        transactionId = txId,
                        onBackClick = { navController.popBackStack() }
                    )
                }
                composable(Screen.Profile.route) {
                    AccountScreen(
                        onLogoutClick = {
                            FirebaseAuth.getInstance().signOut()
                            navController.navigate("login") {
                                popUpTo(navController.graph.id) { inclusive = true }
                            }
                        },
                        onMenuClick = { route -> navController.navigate(route) }
                    )
                }

                composable("edit_profile") {
                    EditProfileScreen(
                        onBackClick = { navController.popBackStack() },
                        viewModel = authViewModel
                    )
                }
                composable("security") {
                    SecurityScreen(
                        onBackClick = { navController.popBackStack() },
                        viewModel = authViewModel
                    )
                }
                composable("notifications") {
                    NotificationSettingsScreen(onBackClick = { navController.popBackStack() })
                }
                composable("help") {
                    HelpSupportScreen(onBackClick = { navController.popBackStack() })
                }
                composable("about") {
                    AboutAppScreen(onBackClick = { navController.popBackStack() })
                }

                composable("detail/{productId}") { backStackEntry ->
                    val productId = backStackEntry.arguments?.getString("productId")
                    DetailScreen(
                        productId = productId,
                        onBackClick = { navController.popBackStack() },
                        onCheckoutClick = { pId, pName, target, nomName, nomPrice ->
                            navController.navigate("payment/$pId/$pName/$target/$nomName/$nomPrice")
                        }
                    )
                }

                composable("payment/{productId}/{productName}/{targetId}/{nominalName}/{nominalPrice}") { backStackEntry ->
                    val pId = backStackEntry.arguments?.getString("productId") ?: ""
                    val pName = backStackEntry.arguments?.getString("productName") ?: ""
                    val target = backStackEntry.arguments?.getString("targetId") ?: ""
                    val nomName = backStackEntry.arguments?.getString("nominalName") ?: ""
                    val nomPrice = backStackEntry.arguments?.getString("nominalPrice") ?: ""
                    
                    PaymentScreen(
                        productId = pId,
                        productName = pName,
                        targetId = target,
                        nominalName = nomName,
                        nominalPrice = nomPrice,
                        onBackClick = { navController.popBackStack() },
                        onPayClick = { methodId ->
                            navController.navigate("checkout/$pId/$pName/$target/$nomName/$nomPrice/$methodId")
                        }
                    )
                }

                composable("checkout/{productId}/{productName}/{targetId}/{nominalName}/{nominalPrice}/{methodId}") { backStackEntry ->
                    val pId = backStackEntry.arguments?.getString("productId") ?: ""
                    val pName = backStackEntry.arguments?.getString("productName") ?: ""
                    val target = backStackEntry.arguments?.getString("targetId") ?: ""
                    val nomName = backStackEntry.arguments?.getString("nominalName") ?: ""
                    val nomPrice = backStackEntry.arguments?.getString("nominalPrice") ?: ""
                    val methodId = backStackEntry.arguments?.getString("methodId") ?: ""

                    CheckoutScreen(
                        productId = pId,
                        productName = pName,
                        targetId = target,
                        nominalName = nomName,
                        nominalPrice = nomPrice,
                        methodId = methodId,
                        onBackClick = { navController.popBackStack() },
                        onFinishClick = {
                            navController.navigate(Screen.History.route) {
                                popUpTo(Screen.Home.route)
                            }
                        }
                    )
                }
            }
        }
    }
}
