package com.example.dvdstore.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.dvdstore.data.CartRepository
import com.example.dvdstore.data.MovieRepository
import com.example.dvdstore.data.MovieDatabase
import com.example.dvdstore.models.CartItem
import com.example.dvdstore.models.Movie
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MovieViewModel(application: Application) : AndroidViewModel(application) {
    
    private val database = MovieDatabase.getDatabase(application)
    private val movieRepository = MovieRepository(database.movieDao())
    private val cartRepository = CartRepository(database.cartDao())
    
    // Filter state
    private val _showOnlyFavorites = MutableStateFlow(false)
    val showOnlyFavorites: StateFlow<Boolean> = _showOnlyFavorites
    
    // Movie List as StateFlow
    val allMovies: StateFlow<List<Movie>> = movieRepository.allMovies.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )
    
    val favoriteMovies: StateFlow<List<Movie>> = movieRepository.favoriteMovies.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )
    
    // Current displayed movies based on filter
    val displayedMovies: StateFlow<List<Movie>> = _showOnlyFavorites.map { showFavorites ->
        if (showFavorites) favoriteMovies.value else allMovies.value
    }.stateIn(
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
    
    fun toggleFavoriteFilter() {
        _showOnlyFavorites.value = !_showOnlyFavorites.value
    }
    
    fun showAllMovies() {
        _showOnlyFavorites.value = false
    }
    
    fun showFavoriteMovies() {
        _showOnlyFavorites.value = true
    }
    
    fun addToCart(movie: Movie) {
        viewModelScope.launch {
            val existingItem = cartRepository.getCartItemByDVDId(movie.id)
            if (existingItem != null) {
                existingItem.quantity++
                cartRepository.update(existingItem)
            } else {
                cartRepository.insert(CartItem(dvd = movie, quantity = 1))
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
    
    // Movie Management Functions
    fun addMovie(movie: Movie) {
        viewModelScope.launch {
            movieRepository.insert(movie)
        }
    }
    
    fun updateMovie(movie: Movie) {
        viewModelScope.launch {
            movieRepository.update(movie)
        }
    }
    
    fun deleteMovie(movie: Movie) {
        viewModelScope.launch {
            movieRepository.delete(movie)
        }
    }
    
    suspend fun getMovieById(id: Int): Movie? {
        return movieRepository.getMovieById(id)
    }
    
    fun searchMovies(query: String): StateFlow<List<Movie>> {
        return movieRepository.searchMovies(query).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }
}
