package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.Movie
import com.example.data.MovieDatabase
import com.example.data.MovieRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MovieViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: MovieRepository
    val allMovies: StateFlow<List<Movie>>

    init {
        val movieDao = MovieDatabase.getDatabase(application).movieDao()
        repository = MovieRepository(movieDao)
        allMovies = repository.allMovies.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // Seed initial movies if database is empty
        viewModelScope.launch {
            if (repository.getMovieCount() == 0) {
                repository.insertAll(getStarterMovies())
            }
        }
    }

    fun addMovie(
        title: String,
        genre: String,
        releaseYear: Int,
        runtimeMinutes: Int,
        description: String
    ) {
        viewModelScope.launch {
            repository.insert(
                Movie(
                    title = title,
                    genre = genre,
                    releaseYear = releaseYear,
                    runtimeMinutes = runtimeMinutes,
                    description = description,
                    watchlist = true,
                    watched = false
                )
            )
        }
    }

    fun toggleWatchlist(movie: Movie) {
        viewModelScope.launch {
            repository.update(movie.copy(watchlist = !movie.watchlist))
        }
    }

    fun toggleWatched(movie: Movie) {
        viewModelScope.launch {
            val isCurrentlyWatched = movie.watched
            repository.update(
                movie.copy(
                    watched = !isCurrentlyWatched,
                    // If marking as watched, set progress to 100%, and adjust watchlist status accordingly
                    minutesWatched = if (!isCurrentlyWatched) movie.runtimeMinutes else 0,
                    watchlist = if (!isCurrentlyWatched) false else movie.watchlist
                )
            )
        }
    }

    fun toggleCategory(movie: Movie) {
        viewModelScope.launch {
            if (movie.watched) {
                repository.update(
                    movie.copy(
                        watched = false,
                        watchlist = true,
                        minutesWatched = 0
                    )
                )
            } else {
                repository.update(
                    movie.copy(
                        watched = true,
                        watchlist = false,
                        minutesWatched = movie.runtimeMinutes
                    )
                )
            }
        }
    }

    fun updateFavorite(movie: Movie, favorite: Boolean) {
        viewModelScope.launch {
            repository.update(movie.copy(favorite = favorite))
        }
    }

    fun updateRating(movie: Movie, rating: Int) {
        viewModelScope.launch {
            repository.update(movie.copy(rating = rating))
        }
    }

    fun updateNotes(movie: Movie, notes: String) {
        viewModelScope.launch {
            repository.update(movie.copy(notes = notes))
        }
    }

    fun updateProgress(movie: Movie, minutes: Int) {
        viewModelScope.launch {
            val isCompleted = minutes >= movie.runtimeMinutes
            repository.update(
                movie.copy(
                    minutesWatched = minutes.coerceIn(0, movie.runtimeMinutes),
                    watched = isCompleted || movie.watched
                )
            )
        }
    }

    fun deleteMovie(movie: Movie) {
        viewModelScope.launch {
            repository.deleteById(movie.id)
        }
    }

    private fun getStarterMovies(): List<Movie> {
        return listOf(
            Movie(
                title = "Inception",
                description = "A thief who steals corporate secrets through the dream-sharing world is tasked with planting an idea into a C.E.O.'s subconscious.",
                genre = "Sci-Fi",
                releaseYear = 2010,
                runtimeMinutes = 148,
                watchlist = true,
                watched = false,
                rating = 5,
                favorite = true
            ),
            Movie(
                title = "The Dark Knight",
                description = "When the Joker wreaks havoc on Gotham, Batman must accept his greatest psychological and physical test to fight injustice.",
                genre = "Action",
                releaseYear = 2008,
                runtimeMinutes = 152,
                watchlist = false,
                watched = true,
                rating = 5,
                favorite = true
            ),
            Movie(
                title = "Spirited Away",
                description = "During her family's move to the suburbs, a sullen 10-year-old girl wanders into a spirit world where humans are changed to beasts.",
                genre = "Anime",
                releaseYear = 2001,
                runtimeMinutes = 125,
                watchlist = true,
                watched = false,
                rating = 4,
                favorite = false
            ),
            Movie(
                title = "Interstellar",
                description = "When Earth becomes uninhabitable, a team of space explorers travels through a dangerous wormhole to ensure humanity's survival.",
                genre = "Sci-Fi",
                releaseYear = 2014,
                runtimeMinutes = 169,
                watchlist = true,
                watched = false,
                rating = 5,
                favorite = true
            ),
            Movie(
                title = "Parasite",
                description = "Greed and class discrimination threaten the symbiotic relationship between a wealthy family and their destitute helpers.",
                genre = "Drama",
                releaseYear = 2019,
                runtimeMinutes = 132,
                watchlist = false,
                watched = true,
                rating = 4,
                favorite = false
            ),
            Movie(
                title = "Pulp Fiction",
                description = "The lives of mob hitmen, a boxer, a gangster's wife, and diner bandits intertwine in classic tales of violence and redemption.",
                genre = "Crime",
                releaseYear = 1994,
                runtimeMinutes = 154,
                watchlist = false,
                watched = true,
                rating = 5,
                favorite = false
            )
        )
    }
}
