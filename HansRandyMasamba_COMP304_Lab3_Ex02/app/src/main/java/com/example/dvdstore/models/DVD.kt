package com.example.dvdstore.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "dvds")
data class DVD(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val director: String,
    val year: Int,
    val genre: String,
    val price: Double,
    val description: String,
    val imageResource: Int = 0
)
