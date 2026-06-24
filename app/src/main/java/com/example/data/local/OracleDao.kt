package com.example.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface OracleDao {

    // --- Watchlist ---
    @Query("SELECT * FROM watchlist ORDER BY addedAt DESC")
    fun getWatchlist(): Flow<List<WatchlistItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWatchlist(item: WatchlistItem)

    @Query("DELETE FROM watchlist WHERE id = :id")
    suspend fun deleteWatchlistItem(id: Int)

    @Query("SELECT EXISTS(SELECT 1 FROM watchlist WHERE id = :id)")
    fun isInWatchlist(id: Int): Flow<Boolean>


    // --- Watched History ---
    @Query("SELECT * FROM watched_history ORDER BY watchedAt DESC")
    fun getWatchedHistory(): Flow<List<WatchedMovieItem>>

    @Query("SELECT * FROM watched_history WHERE id = :id LIMIT 1")
    suspend fun getWatchedMovieById(id: Int): WatchedMovieItem?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWatchedMovie(item: WatchedMovieItem)

    @Query("DELETE FROM watched_history WHERE id = :id")
    suspend fun deleteWatchedMovie(id: Int)

    @Query("SELECT EXISTS(SELECT 1 FROM watched_history WHERE id = :id)")
    fun isWatched(id: Int): Flow<Boolean>


    // --- Favorites ---
    @Query("SELECT * FROM favorites ORDER BY addedAt DESC")
    fun getFavorites(): Flow<List<FavoriteMovieItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(item: FavoriteMovieItem)

    @Query("DELETE FROM favorites WHERE id = :id")
    suspend fun deleteFavorite(id: Int)

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE id = :id)")
    fun isFavoriteMovie(id: Int): Flow<Boolean>


    // --- Saved Prescriptions ---
    @Query("SELECT * FROM saved_prescriptions ORDER BY createdAt DESC")
    fun getPrescriptions(): Flow<List<SavedPrescriptionItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPrescription(item: SavedPrescriptionItem): Long

    @Query("DELETE FROM saved_prescriptions WHERE id = :id")
    suspend fun deletePrescription(id: Int)

    @Query("UPDATE saved_prescriptions SET isFavorite = :isFav WHERE id = :id")
    suspend fun updatePrescriptionFavorite(id: Int, isFav: Boolean)


    // --- User Profile (Singleton) ---
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun getUserProfile(): Flow<UserProfileItem?>

    @Query("SELECT * FROM user_profile WHERE id = 1")
    suspend fun getUserProfileOnce(): UserProfileItem?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserProfile(profile: UserProfileItem)
}
