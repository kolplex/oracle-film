package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.CuratedMovies
import com.example.data.model.Movie
import com.example.data.repository.MovieRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface CategoryUiState {
    object Idle : CategoryUiState
    object Loading : CategoryUiState
    data class Success(
        val categoryName: String,
        val trending: List<Movie>,
        val psychologicalOrTop: List<Movie>,
        val classics: List<Movie>,
        val cultFavorites: List<Movie>,
        val hiddenGems: List<Movie>,
        val newReleases: List<Movie>
    ) : CategoryUiState
    data class Error(val message: String) : CategoryUiState
}

sealed interface HomeUiState {
    object Loading : HomeUiState
    data class Success(
        val featuredMovie: Movie?,
        val hiddenGems: List<Movie>,
        val popularMasterpieces: List<Movie>
    ) : HomeUiState
    data class Error(val message: String) : HomeUiState
}

class DiscoveryViewModel(
    private val movieRepository: MovieRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory = _selectedCategory.asStateFlow()

    private val _categoryUiState = MutableStateFlow<CategoryUiState>(CategoryUiState.Idle)
    val categoryUiState = _categoryUiState.asStateFlow()

    private val _homeUiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val homeUiState = _homeUiState.asStateFlow()

    private val _searchResults = MutableStateFlow<List<Movie>>(emptyList())
    val searchResults = _searchResults.asStateFlow()

    private val _searchLoading = MutableStateFlow(false)
    val searchLoading = _searchLoading.asStateFlow()

    // Scroll state preservation of Discovery Landing
    var homeScrollIndex = 0
    var homeScrollOffset = 0

    // Scroll state preservation of Category Detailed View
    var categoryScrollIndex = 0
    var categoryScrollOffset = 0

    // TMDb genre ID mapping
    private val genreMap = mapOf(
        "Horror" to 27,
        "Science Fiction" to 878,
        "Mystery" to 9648,
        "Crime" to 80,
        "Drama" to 18,
        "Romance" to 10749,
        "Comedy" to 35,
        "Action" to 28,
        "Animation" to 16,
        "Documentary" to 99,
        "Thriller" to 53
    )

    init {
        loadHomeContent()
        
        viewModelScope.launch {
            searchQuery.collect { query ->
                if (query.isBlank()) {
                    _searchResults.value = emptyList()
                    _searchLoading.value = false
                } else {
                    _searchLoading.value = true
                    try {
                        val results = movieRepository.searchMovies(query)
                        _searchResults.value = results
                    } catch (e: Exception) {
                        _searchResults.value = emptyList()
                    } finally {
                        _searchLoading.value = false
                    }
                }
            }
        }
    }

    fun loadHomeContent() {
        _homeUiState.value = HomeUiState.Loading
        viewModelScope.launch {
            try {
                if (!movieRepository.isTmdbKeyAvailable()) {
                    // SANS-TMDB KEY OFFLINE FALLBACK
                    val baseList = CuratedMovies.list
                    val featured = baseList.firstOrNull { it.id == 335984 } ?: baseList.firstOrNull()
                    val gems = baseList.filter { it.isHiddenGem }.take(8)
                    val popular = baseList.filter { !it.isHiddenGem && it.voteAverage >= 8.2 }.sortedByDescending { it.popularity }.take(8)
                    _homeUiState.value = HomeUiState.Success(
                        featuredMovie = featured,
                        hiddenGems = gems,
                        popularMasterpieces = popular
                    )
                } else {
                    // TMDb DYNAMIC ONLINE SOURCING ONLY!
                    val trending = movieRepository.getPopularMovies()
                    val gems = movieRepository.getHiddenGems()
                    val popular = movieRepository.getPopularMovies()
                    
                    val featured = trending.firstOrNull()
                    _homeUiState.value = HomeUiState.Success(
                        featuredMovie = featured,
                        hiddenGems = gems.take(10),
                        popularMasterpieces = popular.take(10)
                    )
                }
            } catch (e: Exception) {
                _homeUiState.value = HomeUiState.Error("Failed to fetch discovery home feeds from TMDb: ${e.localizedMessage}")
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(category: String?) {
        _selectedCategory.value = category
        if (category == null) {
            _categoryUiState.value = CategoryUiState.Idle
        } else {
            // Reset scroll state for the new category detail view
            categoryScrollIndex = 0
            categoryScrollOffset = 0
            loadCategoryContent(category)
        }
    }

    private fun loadCategoryContent(category: String) {
        _categoryUiState.value = CategoryUiState.Loading
        viewModelScope.launch {
            try {
                if (!movieRepository.isTmdbKeyAvailable()) {
                    // SANS-TMDB KEY OFFLINE FALLBACK
                    val curatedList = when (category) {
                        "Hidden Gems" -> CuratedMovies.list.filter { it.isHiddenGem }
                        "International Cinema" -> {
                            val intlIds = listOf(496243, 129, 1114, 11104, 346, 128)
                            CuratedMovies.list.filter { it.id in intlIds }
                        }
                        else -> CuratedMovies.list.filter { it.genres.contains(category) }
                    }

                    _categoryUiState.value = CategoryUiState.Success(
                        categoryName = category,
                        trending = curatedList.shuffled().take(8),
                        psychologicalOrTop = curatedList.sortedByDescending { it.voteAverage }.take(8),
                        classics = curatedList.filter { m ->
                            m.releaseDate.isNotEmpty() && m.releaseDate.take(4).toIntOrNull()?.let { it < 2010 } ?: false
                        }.take(8),
                        cultFavorites = curatedList.sortedByDescending { it.popularity }.take(8),
                        hiddenGems = curatedList.filter { it.isHiddenGem }.take(8),
                        newReleases = curatedList.sortedByDescending { it.releaseDate }.take(8)
                    )
                    return@launch
                }

                // TMDb FIRST ONLINE SOURCING
                if (category == "Hidden Gems") {
                    val gems = movieRepository.getHiddenGems()
                    _categoryUiState.value = CategoryUiState.Success(
                        categoryName = category,
                        trending = gems.take(10),
                        psychologicalOrTop = gems.sortedByDescending { it.voteAverage }.take(10),
                        classics = gems.filter { m ->
                            m.releaseDate.isNotEmpty() && m.releaseDate.take(4).toIntOrNull()?.let { it < 2012 } ?: false
                        }.take(10),
                        cultFavorites = gems.shuffled().take(10),
                        hiddenGems = gems.filter { it.popularity < 30.0 }.take(10),
                        newReleases = gems.sortedByDescending { it.releaseDate }.take(10)
                    )
                } else if (category == "International Cinema") {
                    val intl = movieRepository.getInternationalCinema()
                    _categoryUiState.value = CategoryUiState.Success(
                        categoryName = category,
                        trending = intl.take(10),
                        psychologicalOrTop = intl.sortedByDescending { it.voteAverage }.take(10),
                        classics = intl.filter { m ->
                            m.releaseDate.isNotEmpty() && m.releaseDate.take(4).toIntOrNull()?.let { it < 2010 } ?: false
                        }.take(10),
                        cultFavorites = intl.shuffled().take(10),
                        hiddenGems = intl.filter { it.voteAverage >= 7.5 }.take(10),
                        newReleases = intl.sortedByDescending { it.releaseDate }.take(10)
                    )
                } else {
                    val genreId = genreMap[category]
                    
                    val trending = movieRepository.getMoviesByGenreAndSort(genreId, sortBy = "popularity.desc").take(10)
                    val topRated = movieRepository.getMoviesByGenreAndSort(genreId, sortBy = "vote_average.desc", minVoteCount = 100).take(10)
                    val classics = movieRepository.getMoviesByGenreAndSort(genreId, sortBy = "popularity.desc", beforeYear = "2005", minVoteCount = 50).take(10)
                    val cult = movieRepository.getMoviesByGenreAndSort(genreId, sortBy = "vote_average.desc", maxPopularity = 50.0, minVoteCount = 100).take(10)
                    val gems = movieRepository.getMoviesByGenreAndSort(genreId, sortBy = "vote_average.desc", minVoteCount = 50, maxPopularity = 30.0).take(10)
                    val upcoming = movieRepository.getMoviesByGenreAndSort(genreId, sortBy = "release_date.desc", minVoteCount = 5).take(10)

                    _categoryUiState.value = CategoryUiState.Success(
                        categoryName = category,
                        trending = trending,
                        psychologicalOrTop = topRated,
                        classics = classics,
                        cultFavorites = cult,
                        hiddenGems = gems,
                        newReleases = upcoming
                    )
                }
            } catch (e: Exception) {
                _categoryUiState.value = CategoryUiState.Error("Failed to fetch discovery row curations from TMDb: ${e.localizedMessage}")
            }
        }
    }
}
