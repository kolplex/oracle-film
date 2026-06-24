package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.WatchedMovieItem
import com.example.data.model.Movie
import com.example.data.repository.MovieRepository
import com.example.data.repository.OracleRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed interface MovieDetailUiState {
    object Idle : MovieDetailUiState
    object Loading : MovieDetailUiState
    data class Success(val movie: Movie, val similar: List<Movie>) : MovieDetailUiState
    data class Error(val message: String) : MovieDetailUiState
}

class DetailViewModel(
    private val oracleRepository: OracleRepository,
    private val movieRepository: MovieRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<MovieDetailUiState>(MovieDetailUiState.Idle)
    val uiState = _uiState.asStateFlow()

    private val _currentMovieId = MutableStateFlow<Int?>(null)

    // Flow observations dynamically backed by Database
    val isInWatchlist: Flow<Boolean> = _currentMovieId.flatMapLatest { id ->
        if (id == null) flowOf(false) else oracleRepository.isInWatchlist(id)
    }

    val isFavorite: Flow<Boolean> = _currentMovieId.flatMapLatest { id ->
        if (id == null) flowOf(false) else oracleRepository.isFavorite(id)
    }

    val isWatched: Flow<Boolean> = _currentMovieId.flatMapLatest { id ->
        if (id == null) flowOf(false) else oracleRepository.isWatched(id)
    }

    val watchedItem: Flow<WatchedMovieItem?> = _currentMovieId.flatMapLatest { id ->
        if (id == null) flowOf(null) else oracleRepository.watchedHistory.map { list -> list.find { it.id == id } }
    }

    fun loadMovie(movieId: Int) {
        _currentMovieId.value = movieId
        _uiState.value = MovieDetailUiState.Loading

        viewModelScope.launch {
            try {
                val movie = movieRepository.getMovieDetails(movieId)
                if (movie != null) {
                    val similar = movieRepository.getSimilarMovies(movieId)
                    _uiState.value = MovieDetailUiState.Success(movie, similar)
                } else {
                    _uiState.value = MovieDetailUiState.Error("A film with ID $movieId could not be located in TMDb catalog.")
                }
            } catch (e: Exception) {
                _uiState.value = MovieDetailUiState.Error("Failed to fetch movie data: ${e.message}")
            }
        }
    }

    fun toggleWatchlist(movie: Movie) {
        viewModelScope.launch {
            val watchlisted = isInWatchlist.first()
            if (watchlisted) {
                oracleRepository.removeFromWatchlist(movie.id)
            } else {
                oracleRepository.addToWatchlist(movie)
            }
        }
    }

    fun toggleFavorite(movie: Movie) {
        viewModelScope.launch {
            val favorited = isFavorite.first()
            if (favorited) {
                oracleRepository.removeFromFavorites(movie.id)
            } else {
                oracleRepository.addToFavorites(movie)
            }
        }
    }

    fun logAsWatched(movie: Movie, rating: Int, notes: String, quotes: String) {
        viewModelScope.launch {
            oracleRepository.markAsWatched(movie, rating, notes, quotes)
        }
    }

    fun removeWatched(movieId: Int) {
        viewModelScope.launch {
            oracleRepository.removeWatchedMovie(movieId)
        }
    }
}
