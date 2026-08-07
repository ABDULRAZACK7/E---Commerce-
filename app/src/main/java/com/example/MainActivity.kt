package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.CustomBottomNavBar
import com.example.ui.screens.*
import com.example.ui.theme.ArtisanMarketTheme
import com.example.ui.viewmodel.MarketViewModel
import com.example.ui.viewmodel.Screen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ArtisanMarketTheme {
                MainAppContent()
            }
        }
    }
}

@Composable
fun MainAppContent(
    viewModel: MarketViewModel = viewModel()
) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val cartItems by viewModel.cartItems.collectAsState()

    val cartBadgeCount = cartItems.sumOf { it.quantity }

    val currentRoute = when (currentScreen) {
        Screen.Home -> "home"
        Screen.Wishlist -> "wishlist"
        Screen.Cart -> "cart"
        Screen.OrdersHistory -> "orders"
        else -> ""
    }

    val showBottomBar = currentScreen is Screen.Home ||
            currentScreen is Screen.Wishlist ||
            currentScreen is Screen.Cart ||
            currentScreen is Screen.OrdersHistory

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                CustomBottomNavBar(
                    currentRoute = currentRoute,
                    cartBadgeCount = cartBadgeCount,
                    onNavigateHome = { viewModel.navigateTo(Screen.Home) },
                    onNavigateWishlist = { viewModel.navigateTo(Screen.Wishlist) },
                    onNavigateCart = { viewModel.navigateTo(Screen.Cart) },
                    onNavigateOrders = { viewModel.navigateTo(Screen.OrdersHistory) }
                )
            }
        },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        val screenModifier = Modifier.padding(innerPadding)

        when (val screen = currentScreen) {
            Screen.Home -> {
                HomeScreen(
                    viewModel = viewModel,
                    onProductClick = { id -> viewModel.navigateTo(Screen.ProductDetail(id)) },
                    onArtisanClick = { id -> viewModel.navigateTo(Screen.ArtisanProfile(id)) },
                    modifier = screenModifier
                )
            }

            is Screen.ProductDetail -> {
                ProductDetailScreen(
                    productId = screen.productId,
                    viewModel = viewModel,
                    onBackClick = { viewModel.navigateTo(Screen.Home) },
                    onArtisanClick = { id -> viewModel.navigateTo(Screen.ArtisanProfile(id)) },
                    onNavigateToCart = { viewModel.navigateTo(Screen.Cart) },
                    modifier = screenModifier
                )
            }

            is Screen.ArtisanProfile -> {
                ArtisanProfileScreen(
                    artisanId = screen.artisanId,
                    viewModel = viewModel,
                    onBackClick = { viewModel.navigateTo(Screen.Home) },
                    onProductClick = { id -> viewModel.navigateTo(Screen.ProductDetail(id)) },
                    modifier = screenModifier
                )
            }

            Screen.Cart -> {
                CartScreen(
                    viewModel = viewModel,
                    onNavigateToCheckout = { viewModel.navigateTo(Screen.Checkout) },
                    onNavigateToShop = { viewModel.navigateTo(Screen.Home) },
                    modifier = screenModifier
                )
            }

            Screen.Checkout -> {
                CheckoutScreen(
                    viewModel = viewModel,
                    onBackClick = { viewModel.navigateTo(Screen.Cart) },
                    modifier = screenModifier
                )
            }

            is Screen.OrderConfirmation -> {
                OrderConfirmationScreen(
                    orderId = screen.orderId,
                    viewModel = viewModel,
                    onNavigateHome = { viewModel.navigateTo(Screen.Home) },
                    onNavigateToOrders = { viewModel.navigateTo(Screen.OrdersHistory) },
                    modifier = screenModifier
                )
            }

            Screen.OrdersHistory -> {
                OrdersHistoryScreen(
                    viewModel = viewModel,
                    onNavigateHome = { viewModel.navigateTo(Screen.Home) },
                    modifier = screenModifier
                )
            }

            Screen.Wishlist -> {
                WishlistScreen(
                    viewModel = viewModel,
                    onProductClick = { id -> viewModel.navigateTo(Screen.ProductDetail(id)) },
                    onNavigateHome = { viewModel.navigateTo(Screen.Home) },
                    modifier = screenModifier
                )
            }
        }
    }
}
