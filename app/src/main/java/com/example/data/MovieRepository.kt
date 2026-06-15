package com.example.data

import kotlinx.coroutines.flow.Flow

class MovieRepository(private val movieDao: MovieDao) {
    val allMovies: Flow<List<Movie>> = movieDao.getAllMoviesFlow()

    suspend fun insert(movie: Movie) {
        movieDao.insertMovie(movie)
    }

    suspend fun insertAll(movies: List<Movie>) {
        movieDao.insertMovies(movies)
    }

    suspend fun update(movie: Movie) {
        movieDao.updateMovie(movie)
    }

    suspend fun deleteById(id: Int) {
        movieDao.deleteMovieById(id)
    }

    suspend fun getMovieCount(): Int {
        return movieDao.getMovieCount()
    }
}
