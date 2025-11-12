package com.example.dvdstore

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.dvdstore.models.DVD
import com.example.dvdstore.ui.screens.CartScreen
import com.example.dvdstore.ui.screens.DVDDetailScreen
import com.example.dvdstore.ui.screens.DVDListScreen
import com.example.dvdstore.ui.theme.DVDStoreTheme
import com.example.dvdstore.viewmodel.DVDViewModel

enum class Screen {
    DVD_LIST,
    DVD_DETAIL,
    CART
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DVDStoreTheme {
                DVDStoreApp(
                    onCheckout = { total ->
                        Toast.makeText(
                            this,
                            "Order placed! Total: $${"%.2f".format(total)}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                )
            }
        }
    }
}

@Composable
fun DVDStoreApp(
    viewModel: DVDViewModel = viewModel(),
    onCheckout: (Double) -> Unit
) {
    var currentScreen by remember { mutableStateOf(Screen.DVD_LIST) }
    var selectedDVD by remember { mutableStateOf<DVD?>(null) }
    
    // Collect state flows
    val dvdList by viewModel.dvdList.collectAsState()
    val cartItems by viewModel.cartItems.collectAsState()
    val cartItemCount by viewModel.cartItemCount.collectAsState()
    val cartTotal by viewModel.cartTotal.collectAsState()
    
    when (currentScreen) {
        Screen.DVD_LIST -> {
            DVDListScreen(
                dvdList = dvdList,
                cartItemCount = cartItemCount,
                onDVDClick = { dvd ->
                    selectedDVD = dvd
                    currentScreen = Screen.DVD_DETAIL
                },
                onCartClick = {
                    currentScreen = Screen.CART
                }
            )
        }
        Screen.DVD_DETAIL -> {
            selectedDVD?.let { dvd ->
                DVDDetailScreen(
                    dvd = dvd,
                    onBackClick = {
                        currentScreen = Screen.DVD_LIST
                    },
                    onAddToCart = {
                        viewModel.addToCart(dvd)
                        currentScreen = Screen.DVD_LIST
                    }
                )
            }
        }
        Screen.CART -> {
            CartScreen(
                cartItems = cartItems,
                cartTotal = cartTotal,
                onBackClick = {
                    currentScreen = Screen.DVD_LIST
                },
                onRemoveItem = { cartItem ->
                    viewModel.removeFromCart(cartItem)
                },
                onUpdateQuantity = { cartItem, newQuantity ->
                    viewModel.updateQuantity(cartItem, newQuantity)
                },
                onCheckout = {
                    onCheckout(cartTotal)
                    viewModel.clearCart()
                    currentScreen = Screen.DVD_LIST
                }
            )
        }
    }
}
