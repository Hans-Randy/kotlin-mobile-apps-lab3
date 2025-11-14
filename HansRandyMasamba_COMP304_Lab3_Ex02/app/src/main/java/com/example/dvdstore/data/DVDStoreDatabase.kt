package com.example.dvdstore.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.dvdstore.models.CartItem
import com.example.dvdstore.models.Movie
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar

@Database(
    entities = [Movie::class, CartItem::class],
    version = 2,
    exportSchema = false
)
abstract class MovieDatabase : RoomDatabase() {
    
    abstract fun movieDao(): MovieDao
    abstract fun cartDao(): CartDao
    
    companion object {
        @Volatile
        private var INSTANCE: MovieDatabase? = null
        
        fun getDatabase(context: Context): MovieDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MovieDatabase::class.java,
                    "movie_collection_database"
                )
                    .fallbackToDestructiveMigration()
                    .addCallback(DatabaseCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }
        
        private class DatabaseCallback : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        populateDatabase(database.movieDao())
                    }
                }
            }
        }
        
        private suspend fun populateDatabase(movieDao: MovieDao) {
            // Pre-populate database with sample Movies (at least 3)
            val calendar = Calendar.getInstance()
            
            val movies = listOf(
                Movie(
                    id = 11,
                    title = "The Shawshank Redemption",
                    director = "Frank Darabont",
                    price = 19.99,
                    releaseDate = calendar.apply { set(1994, 8, 23) }.timeInMillis,
                    duration = 142,
                    genre = "Drama",
                    isFavorite = true
                ),
                Movie(
                    id = 12,
                    title = "The Godfather",
                    director = "Francis Ford Coppola",
                    price = 24.99,
                    releaseDate = calendar.apply { set(1972, 2, 24) }.timeInMillis,
                    duration = 175,
                    genre = "Crime",
                    isFavorite = false
                ),
                Movie(
                    id = 13,
                    title = "The Dark Knight",
                    director = "Christopher Nolan",
                    price = 22.99,
                    releaseDate = calendar.apply { set(2008, 6, 18) }.timeInMillis,
                    duration = 152,
                    genre = "Action",
                    isFavorite = true
                ),
                Movie(
                    id = 14,
                    title = "Pulp Fiction",
                    director = "Quentin Tarantino",
                    price = 21.99,
                    releaseDate = calendar.apply { set(1994, 9, 14) }.timeInMillis,
                    duration = 154,
                    genre = "Crime",
                    isFavorite = false
                ),
                Movie(
                    id = 15,
                    title = "Forrest Gump",
                    director = "Robert Zemeckis",
                    price = 18.99,
                    releaseDate = calendar.apply { set(1994, 6, 6) }.timeInMillis,
                    duration = 142,
                    genre = "Drama",
                    isFavorite = true
                )
            )
            
            movieDao.insertAllMovies(movies)
        }
    }
}
