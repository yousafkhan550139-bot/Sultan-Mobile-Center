package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.data.db.AppDatabase
import com.example.data.repository.ShopRepository
import com.example.ui.ShopViewModel
import com.example.ui.ShopViewModelFactory
import com.example.ui.screens.CustomerCartScreen
import com.example.ui.screens.CustomerHomeScreen
import com.example.ui.screens.ProductDetailsScreen
import com.example.ui.screens.AdminScreensContainer
import com.example.ui.theme.SultanMobileTheme

class MainActivity : ComponentActivity() {

    private lateinit var viewModel: ShopViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Edge to Edge display support
        enableEdgeToEdge()

        // Local Room database setup supporting fully working offline functionality
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = ShopRepository(database)
        
        // Establish state providers
        val factory = ShopViewModelFactory(application, repository)
        viewModel = ViewModelProvider(this, factory)[ShopViewModel::class.java]

        setContent {
            SultanMobileTheme {
                val navController = rememberNavController()

                NavHost(
                    navController = navController,
                    startDestination = "customer_home",
                    modifier = Modifier.fillMaxSize(),
                    // Premium slider transitions under 300ms matching our motion criteria
                    enterTransition = {
                        slideIntoContainer(
                            towards = AnimatedContentTransitionScope.SlideDirection.Left,
                            animationSpec = tween(250)
                        )
                    },
                    exitTransition = {
                        slideOutOfContainer(
                            towards = AnimatedContentTransitionScope.SlideDirection.Left,
                            animationSpec = tween(250)
                        )
                    },
                    popEnterTransition = {
                        slideIntoContainer(
                            towards = AnimatedContentTransitionScope.SlideDirection.Right,
                            animationSpec = tween(250)
                        )
                    },
                    popExitTransition = {
                        slideOutOfContainer(
                            towards = AnimatedContentTransitionScope.SlideDirection.Right,
                            animationSpec = tween(250)
                        )
                    }
                ) {
                    // Customer Catalogs & Filters
                    composable("customer_home") {
                        CustomerHomeScreen(
                            viewModel = viewModel,
                            onProductClick = { product ->
                                viewModel.selectedProduct.value = product
                                navController.navigate("product_details")
                            },
                            onCartClick = {
                                navController.navigate("customer_cart")
                            },
                            onAdminClick = {
                                navController.navigate("admin_portal")
                            }
                        )
                    }

                    // Product Details & WhatsApp order buttons
                    composable("product_details") {
                        ProductDetailsScreen(
                            viewModel = viewModel,
                            onBack = {
                                navController.popBackStack()
                            }
                        )
                    }

                    // Cart review & customer rewards tracker
                    composable("customer_cart") {
                        CustomerCartScreen(
                            viewModel = viewModel,
                            onBack = {
                                navController.popBackStack()
                            }
                        )
                    }

                    // Administrator Dashboard and POS systems
                    composable("admin_portal") {
                        AdminScreensContainer(
                            viewModel = viewModel,
                            onBackToCustomer = {
                                navController.navigate("customer_home") {
                                    popUpTo("customer_home") { inclusive = true }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
