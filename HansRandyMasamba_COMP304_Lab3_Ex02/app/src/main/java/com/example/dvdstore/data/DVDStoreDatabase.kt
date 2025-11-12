package com.example.dvdstore.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.dvdstore.models.CartItem
import com.example.dvdstore.models.DVD
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [DVD::class, CartItem::class],
    version = 1,
    exportSchema = false
)
abstract class DVDStoreDatabase : RoomDatabase() {
    
    abstract fun dvdDao(): DVDDao
    abstract fun cartDao(): CartDao
    
    companion object {
        @Volatile
        private var INSTANCE: DVDStoreDatabase? = null
        
        fun getDatabase(context: Context): DVDStoreDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    DVDStoreDatabase::class.java,
                    "dvd_store_database"
                )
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
                        populateDatabase(database.dvdDao())
                    }
                }
            }
        }
        
        private suspend fun populateDatabase(dvdDao: DVDDao) {
            // Pre-populate database with sample DVDs
            val dvds = listOf(
                DVD(
                    title = "The Shawshank Redemption",
                    director = "Frank Darabont",
                    year = 1994,
                    genre = "Drama",
                    price = 19.99,
                    description = "Two imprisoned men bond over a number of years, finding solace and eventual redemption through acts of common decency."
                ),
                DVD(
                    title = "The Godfather",
                    director = "Francis Ford Coppola",
                    year = 1972,
                    genre = "Crime, Drama",
                    price = 24.99,
                    description = "The aging patriarch of an organized crime dynasty transfers control of his clandestine empire to his reluctant son."
                ),
                DVD(
                    title = "The Dark Knight",
                    director = "Christopher Nolan",
                    year = 2008,
                    genre = "Action, Crime",
                    price = 22.99,
                    description = "When the menace known as the Joker wreaks havoc and chaos on the people of Gotham, Batman must accept one of the greatest psychological tests."
                ),
                DVD(
                    title = "Pulp Fiction",
                    director = "Quentin Tarantino",
                    year = 1994,
                    genre = "Crime, Drama",
                    price = 21.99,
                    description = "The lives of two mob hitmen, a boxer, a gangster and his wife intertwine in four tales of violence and redemption."
                ),
                DVD(
                    title = "Forrest Gump",
                    director = "Robert Zemeckis",
                    year = 1994,
                    genre = "Drama, Romance",
                    price = 18.99,
                    description = "The presidencies of Kennedy and Johnson, the Vietnam War, and other historical events unfold from the perspective of an Alabama man."
                ),
                DVD(
                    title = "Inception",
                    director = "Christopher Nolan",
                    year = 2010,
                    genre = "Action, Sci-Fi",
                    price = 23.99,
                    description = "A thief who steals corporate secrets through the use of dream-sharing technology is given the inverse task of planting an idea."
                ),
                DVD(
                    title = "The Matrix",
                    director = "Lana Wachowski, Lilly Wachowski",
                    year = 1999,
                    genre = "Action, Sci-Fi",
                    price = 20.99,
                    description = "A computer hacker learns from mysterious rebels about the true nature of his reality and his role in the war against its controllers."
                ),
                DVD(
                    title = "Goodfellas",
                    director = "Martin Scorsese",
                    year = 1990,
                    genre = "Biography, Crime",
                    price = 19.99,
                    description = "The story of Henry Hill and his life in the mob, covering his relationship with his wife Karen Hill and his mob partners."
                )
            )
            
            dvdDao.insertAllDVDs(dvds)
        }
    }
}
