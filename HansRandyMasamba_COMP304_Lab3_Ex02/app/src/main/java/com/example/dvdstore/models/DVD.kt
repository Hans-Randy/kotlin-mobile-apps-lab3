package com.example.dvdstore.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "movies")
data class Movie(
    @PrimaryKey
    val id: Int, // 2 digits (11-99)
    val title: String,
    val director: String,
    val price: Double, // Must be positive
    val releaseDate: Long, // Store as timestamp
    val duration: Int, // Duration in minutes (e.g., 115)
    val genre: String, // Family, Comedy, Thriller, Action, etc.
    val isFavorite: Boolean = false
)
