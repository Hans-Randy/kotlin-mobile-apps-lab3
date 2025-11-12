package com.example.dvdstore.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.dvdstore.data.CartRepository
import com.example.dvdstore.data.DVDRepository
import com.example.dvdstore.data.DVDStoreDatabase
import com.example.dvdstore.models.CartItem
import com.example.dvdstore.models.DVD
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DVDViewModel(application: Application) : AndroidViewModel(application) {
    
    private val database = DVDStoreDatabase.getDatabase(application)
    private val dvdRepository = DVDRepository(database.dvdDao())
    private val cartRepository = CartRepository(database.cartDao())
    
    // DVD List as StateFlow
    val dvdList: StateFlow<List<DVD>> = dvdRepository.allDVDs.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )
    
    // Cart Items as StateFlow
    val cartItems: StateFlow<List<CartItem>> = cartRepository.allCartItems.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )
    
    // Cart Item Count as StateFlow
    val cartItemCount: StateFlow<Int> = cartRepository.cartItemCount.map { it ?: 0 }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )
    
    // Cart Total as StateFlow
    val cartTotal: StateFlow<Double> = cartRepository.cartTotal.map { it ?: 0.0 }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0.0
    )
    
    fun addToCart(dvd: DVD) {
        viewModelScope.launch {
            val existingItem = cartRepository.getCartItemByDVDId(dvd.id)
            if (existingItem != null) {
                existingItem.quantity++
                cartRepository.update(existingItem)
            } else {
                cartRepository.insert(CartItem(dvd = dvd, quantity = 1))
            }
        }
    }
    
    fun removeFromCart(cartItem: CartItem) {
        viewModelScope.launch {
            cartRepository.delete(cartItem)
        }
    }
    
    fun updateQuantity(cartItem: CartItem, newQuantity: Int) {
        viewModelScope.launch {
            if (newQuantity > 0) {
                cartItem.quantity = newQuantity
                cartRepository.update(cartItem)
            } else {
                cartRepository.delete(cartItem)
            }
        }
    }
    
    fun clearCart() {
        viewModelScope.launch {
            cartRepository.clearCart()
        }
    }
    
    // DVD Management Functions
    fun addDVD(dvd: DVD) {
        viewModelScope.launch {
            dvdRepository.insert(dvd)
        }
    }
    
    fun updateDVD(dvd: DVD) {
        viewModelScope.launch {
            dvdRepository.update(dvd)
        }
    }
    
    fun deleteDVD(dvd: DVD) {
        viewModelScope.launch {
            dvdRepository.delete(dvd)
        }
    }
    
    fun searchDVDs(query: String): StateFlow<List<DVD>> {
        return dvdRepository.searchDVDs(query).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }
}
