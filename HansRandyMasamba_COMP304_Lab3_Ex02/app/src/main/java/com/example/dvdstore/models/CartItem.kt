package com.example.dvdstore.models

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cart_items")
data class CartItem(
    @PrimaryKey(autoGenerate = true)
    val cartItemId: Int = 0,
    @Embedded(prefix = "movie_")
    val dvd: Movie,
    var quantity: Int = 1
)
