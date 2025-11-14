package com.example.dvdstore.data

import com.example.dvdstore.models.Movie
import kotlinx.coroutines.flow.Flow

class MovieRepository(private val movieDao: MovieDao) {
    
    val allMovies: Flow<List<Movie>> = movieDao.getAllMovies()
    val favoriteMovies: Flow<List<Movie>> = movieDao.getFavoriteMovies()
    
    suspend fun getMovieById(id: Int): Movie? {
        return movieDao.getMovieById(id)
    }
    
    fun searchMovies(query: String): Flow<List<Movie>> {
        return movieDao.searchMovies(query)
    }
    
    suspend fun insert(movie: Movie): Long {
        return movieDao.insertMovie(movie)
    }
    
    suspend fun update(movie: Movie) {
        movieDao.updateMovie(movie)
    }
    
    suspend fun delete(movie: Movie) {
        movieDao.deleteMovie(movie)
    }
    
    suspend fun getMovieCount(): Int {
        return movieDao.getMovieCount()
    }
}
