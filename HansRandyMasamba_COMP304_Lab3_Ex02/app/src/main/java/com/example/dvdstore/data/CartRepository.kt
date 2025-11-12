package com.example.dvdstore.data

import com.example.dvdstore.models.CartItem
import kotlinx.coroutines.flow.Flow

class CartRepository(private val cartDao: CartDao) {
    
    val allCartItems: Flow<List<CartItem>> = cartDao.getAllCartItems()
    val cartItemCount: Flow<Int?> = cartDao.getCartItemCount()
    val cartTotal: Flow<Double?> = cartDao.getCartTotal()
    
    suspend fun getCartItemByDVDId(dvdId: Int): CartItem? {
        return cartDao.getCartItemByDVDId(dvdId)
    }
    
    suspend fun insert(cartItem: CartItem): Long {
        return cartDao.insertCartItem(cartItem)
    }
    
    suspend fun update(cartItem: CartItem) {
        cartDao.updateCartItem(cartItem)
    }
    
    suspend fun delete(cartItem: CartItem) {
        cartDao.deleteCartItem(cartItem)
    }
    
    suspend fun clearCart() {
        cartDao.clearCart()
    }
}
