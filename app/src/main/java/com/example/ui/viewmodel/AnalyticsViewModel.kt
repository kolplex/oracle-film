package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.CuratedMovies
import com.example.data.model.Movie
import com.example.data.repository.OracleRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class AnalyticsUiState(
    val activeArchetype: String = "The Curious Observer",
    val favoriteGenres: List<GenreStat> = emptyList(),
    val totalMoviesWatched: Int = 0,
    val averageRating: Double = 0.0,
    val totalWatchTimeMinutes: Int = 0,
    val initialOnboardingGenresList: List<String> = emptyList(),
    val catalogUtilizationRate: Float = 0.0f,
    val topPrescribedMovies: List<TopMovieStat> = emptyList(),
    val catalogHeatmapData: List<HeatmapMovieData> = emptyList()
)

data class GenreStat(
    val genreName: String,
    val count: Int,
    val percentage: Int
)

data class TopMovieStat(
    val movie: Movie,
    val count: Int
)

data class HeatmapMovieData(
    val movieId: Int,
    val title: String,
    val genre: String,
    val recommendationCount: Int,
    val intensity: Float
)

class AnalyticsViewModel(private val oracleRepository: OracleRepository) : ViewModel() {

    val analyticsState: StateFlow<AnalyticsUiState> = combine(
        oracleRepository.userProfile,
        oracleRepository.watchedHistory,
        oracleRepository.prescriptions
    ) { profile, watched, prescriptions ->
        val selectedGenres = profile?.selectedGenresString?.split(",")?.filter { it.isNotBlank() } ?: emptyList()
        val archetype = profile?.activeArchetype ?: "The Ancient Spectator"

        // Heatmap, utilization, and top-prescribed calculation
        val recommendedCounts = mutableMapOf<Int, Int>()
        
        // Count from historical saved prescriptions
        prescriptions.forEach { prescription ->
            prescription.movieIdsString.split(",")
                .mapNotNull { it.trim().toIntOrNull() }
                .forEach { id ->
                    recommendedCounts[id] = (recommendedCounts[id] ?: 0) + 1
                }
        }
        
        // Also count watched movies in the catalog as a form of catalog utilization
        watched.forEach { item ->
            recommendedCounts[item.id] = (recommendedCounts[item.id] ?: 0) + 1
        }

        val allCurated = CuratedMovies.list
        val uniquePrescribedCount = allCurated.count { recommendedCounts.containsKey(it.id) }
        val utilizationRate = if (allCurated.isNotEmpty()) {
            (uniquePrescribedCount.toFloat() / allCurated.size) * 100f
        } else 0.0f

        val topPrescribed = recommendedCounts.entries
            .mapNotNull { (id, count) ->
                val m = allCurated.find { it.id == id }
                if (m != null) TopMovieStat(m, count) else null
            }
            .sortedByDescending { it.count }
            .take(5)

        val maxCount = recommendedCounts.values.maxOrNull()?.coerceAtLeast(1) ?: 1
        val heatmapData = allCurated.map { movie ->
            val count = recommendedCounts[movie.id] ?: 0
            HeatmapMovieData(
                movieId = movie.id,
                title = movie.title,
                genre = movie.genres.firstOrNull() ?: "Drama",
                recommendationCount = count,
                intensity = if (count == 0) 0.0f else (count.toFloat() / maxCount).coerceIn(0.2f, 1.0f)
            )
        }

        if (watched.isEmpty()) {
            // Fallback stats using onboarding genres
            val mappedGenres = selectedGenres.map { name ->
                GenreStat(
                    genreName = name,
                    count = 1,
                    percentage = if (selectedGenres.isNotEmpty()) 100 / selectedGenres.size else 0
                )
            }
            return@combine AnalyticsUiState(
                activeArchetype = archetype,
                favoriteGenres = mappedGenres.take(4),
                totalMoviesWatched = 0,
                averageRating = 0.0,
                totalWatchTimeMinutes = 0,
                initialOnboardingGenresList = selectedGenres,
                catalogUtilizationRate = utilizationRate,
                topPrescribedMovies = topPrescribed,
                catalogHeatmapData = heatmapData
            )
        }

        // Calculate actual genre distribution using watched movies
        val genreCounts = mutableMapOf<String, Int>()
        var totalRatingSum = 0.0
        var totalRatingCount = 0
        var estimatedMinutes = 0

        watched.forEach { item ->
            val matchedMovie = allCurated.find { it.id == item.id }
            val genresOfMovie = matchedMovie?.genres ?: listOf("Drama")
            val runtimeOfMovie = matchedMovie?.runtime ?: 110

            genresOfMovie.forEach { g ->
                genreCounts[g] = (genreCounts[g] ?: 0) + 1
            }

            if (item.userRating > 0) {
                totalRatingSum += item.userRating
                totalRatingCount++
            }
            estimatedMinutes += runtimeOfMovie
        }

        // If no watched genres mapped, default to onboarding list
        if (genreCounts.isEmpty() && selectedGenres.isNotEmpty()) {
            selectedGenres.forEach { g -> genreCounts[g] = 1 }
        }

        val totalGenreHits = genreCounts.values.sum().coerceAtLeast(1)
        val genreStats = genreCounts.map { (name, count) ->
            GenreStat(
                name, count, ((count.toFloat() / totalGenreHits) * 100).toInt()
            )
        }.sortedByDescending { it.count }

        val avgRating = if (totalRatingCount > 0) totalRatingSum / totalRatingCount else 0.0

        AnalyticsUiState(
            activeArchetype = archetype,
            favoriteGenres = genreStats.take(5),
            totalMoviesWatched = watched.size,
            averageRating = avgRating,
            totalWatchTimeMinutes = estimatedMinutes,
            initialOnboardingGenresList = selectedGenres,
            catalogUtilizationRate = utilizationRate,
            topPrescribedMovies = topPrescribed,
            catalogHeatmapData = heatmapData
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AnalyticsUiState()
    )
}
