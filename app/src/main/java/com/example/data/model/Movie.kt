package com.example.data.model

data class Movie(
    val id: Int, // TMDb ID
    val title: String,
    val overview: String,
    val posterPath: String?, // TMDb suffix e.g., "/gEU2m6K6v9g7Xg7mYv7crg6A6E5.jpg"
    val backdropPath: String?,
    val releaseDate: String,
    val voteAverage: Double,
    val genres: List<String>,
    val runtime: Int? = null,
    val director: String? = null,
    val cast: List<String> = emptyList(),
    val streamingPlatforms: List<String> = emptyList(),
    val trailerUrl: String? = null,
    val isHiddenGem: Boolean = false,
    val popularity: Double = 0.0
) {
    // Helper to get fully qualified image poster url
    val fullPosterUrl: String
        get() = if (!posterPath.isNullOrEmpty()) {
            if (posterPath.startsWith("http")) {
                posterPath
            } else {
                val path = if (posterPath.startsWith("/")) posterPath else "/$posterPath"
                "https://image.tmdb.org/t/p/w500$path"
            }
        } else {
            "https://placeholder.pics/svg/500x750/1e1e1e/d4af37?text=${title.replace(" ", "+")}"
        }

    val fullBackdropUrl: String
        get() = if (!backdropPath.isNullOrEmpty()) {
            if (backdropPath.startsWith("http")) {
                backdropPath
            } else {
                val path = if (backdropPath.startsWith("/")) backdropPath else "/$backdropPath"
                "https://image.tmdb.org/t/p/w1280$path"
            }
        } else {
            "https://placeholder.pics/svg/1280x720/1e1e1e/d4af37?text=${title.replace(" ", "+")}"
        }

    val releaseYear: String
        get() = if (releaseDate.length >= 4) releaseDate.substring(0, 4) else "N/A"
}
