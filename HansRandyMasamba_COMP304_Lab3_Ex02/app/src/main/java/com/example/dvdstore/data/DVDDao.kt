package com.example.dvdstore.data

import androidx.room.*
import com.example.dvdstore.models.Movie
import kotlinx.coroutines.flow.Flow

@Dao
interface MovieDao {
    @Query("SELECT * FROM movies ORDER BY title ASC")
    fun getAllMovies(): Flow<List<Movie>>
    
    @Query("SELECT * FROM movies WHERE id = :movieId")
    suspend fun getMovieById(movieId: Int): Movie?
    
    @Query("SELECT * FROM movies WHERE isFavorite = 1 ORDER BY title ASC")
    fun getFavoriteMovies(): Flow<List<Movie>>
    
    @Query("SELECT * FROM movies WHERE title LIKE '%' || :searchQuery || '%' OR director LIKE '%' || :searchQuery || '%'")
    fun searchMovies(searchQuery: String): Flow<List<Movie>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMovie(movie: Movie): Long
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllMovies(movies: List<Movie>)
    
    @Update
    suspend fun updateMovie(movie: Movie)
    
    @Delete
    suspend fun deleteMovie(movie: Movie)
    
    @Query("DELETE FROM movies")
    suspend fun deleteAllMovies()
    
    @Query("SELECT COUNT(*) FROM movies")
    suspend fun getMovieCount(): Int
}
