package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "movies")
data class Movie(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val genre: String, // e.g., "Sci-Fi", "Action", "Drama", "Anime", "Crime", "Comedy", etc.
    val releaseYear: Int,
    val runtimeMinutes: Int,
    val watched: Boolean = false,
    val watchlist: Boolean = true,
    val rating: Int = 0, // 0 to 5 stars
    val notes: String = "", // Personal reviews/log
    val minutesWatched: Int = 0, // For viewing progress tracking
    val favorite: Boolean = false,
    val addedTimestamp: Long = System.currentTimeMillis()
)
