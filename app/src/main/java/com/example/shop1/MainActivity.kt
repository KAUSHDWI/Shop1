package com.example.shop1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.compose.*
import com.example.shop1.presentation.*
import com.example.shop1.ui.theme.Shop1Theme
import com.google.firebase.auth.FirebaseAuth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Shop1Theme {
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val firebaseAuth = FirebaseAuth.getInstance()

    // Dynamically set the start destination
    val startDestination = if (firebaseAuth.currentUser != null) {
        "main_app" // User is logged in, go to the main app
    } else {
        "login" // User is not logged in, start at login
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // Auth Flow (no bottom bar)
        composable("login") {
            LoginScreen(navController = navController)
        }
        composable("signup") {
            SignUpScreen(navController = navController)
        }

        // Main App Flow (with bottom bar)
        composable("main_app") {
            MainScreen(mainNavController = navController) // Pass the main nav controller for logout
        }
    }
}

@Composable
fun MainScreen(mainNavController: NavController) {
    // A new NavController for the tabs within the main screen
    val innerNavController = rememberNavController()

    Scaffold(
        topBar = { ShopTopAppBar() }, // The top bar is shared
        bottomBar = { ShopBottomNavigationBar(navController = innerNavController) } // The bottom bar is shared
    ) { paddingValues ->
        // This inner NavHost swaps the content of the screen
        NavHost(
            navController = innerNavController,
            startDestination = "home",
            modifier = Modifier.padding(paddingValues)
        ) {
            composable("home") {
                HomeScreen(navController = innerNavController)
            }
            composable("categories") {
                CategoriesScreen(navController = innerNavController)
            }
            composable("mall") {
                MallScreen(navController = innerNavController)
            }
            composable("my_orders") {
                MyOrdersScreen(navController = innerNavController)
            }
        }
    }
}