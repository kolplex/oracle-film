package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "watchlist")
data class WatchlistItem(
    @PrimaryKey val id: Int, // TMDb ID
    val title: String,
    val posterPath: String?,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "watched_history")
data class WatchedMovieItem(
    @PrimaryKey val id: Int, // TMDb ID
    val title: String,
    val posterPath: String?,
    val watchedAt: Long = System.currentTimeMillis(),
    val userRating: Int, // 1 to 10
    val personalNotes: String? = "",
    val favoriteQuotes: String? = ""
)

@Entity(tableName = "favorites")
data class FavoriteMovieItem(
    @PrimaryKey val id: Int, // TMDb ID
    val title: String,
    val posterPath: String?,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_prescriptions")
data class SavedPrescriptionItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val symptoms: String, // e.g., "Existential Dread, Deep Focus"
    val diagnosisReasoning: String, // Explain why these movies were chosen as medicine
    val movieIdsString: String, // e.g., "157336,245801"
    val createdAt: Long = System.currentTimeMillis(),
    val isFavorite: Boolean = false
)

@Entity(tableName = "user_profile")
data class UserProfileItem(
    @PrimaryKey val id: Int = 1, // Singleton row
    val isOnboarded: Boolean = false,
    val selectedGenresString: String = "", // Comma-separated: "Science Fiction,Horror"
    val activeArchetype: String = "The Curious Observer",
    val onboardingCompletedAt: Long = System.currentTimeMillis()
)
