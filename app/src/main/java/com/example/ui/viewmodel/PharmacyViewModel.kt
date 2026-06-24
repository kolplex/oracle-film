package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.Movie
import com.example.data.repository.MovieRepository
import com.example.data.repository.OracleRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface PharmacyUiState {
    object Idle : PharmacyUiState
    object Loading : PharmacyUiState
    data class Success(
        val symptoms: String,
        val diagnosis: String,
        val prescribedMovies: List<PrescribedMovie>,
        val alternativeRemedies: List<Movie> = emptyList()
    ) : PharmacyUiState
    data class Error(val message: String) : PharmacyUiState
}

data class PrescribedMovie(
    val movie: Movie,
    val reason: String
)

class PharmacyViewModel(
    private val oracleRepository: OracleRepository,
    private val movieRepository: MovieRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<PharmacyUiState>(PharmacyUiState.Idle)
    val uiState = _uiState.asStateFlow()

    private val _customSymptoms = MutableStateFlow("")
    val customSymptoms = _customSymptoms.asStateFlow()

    private val _selectedSymptoms = MutableStateFlow<Set<String>>(emptySet())
    val selectedSymptoms = _selectedSymptoms.asStateFlow()

    private val _loadingStatus = MutableStateFlow("Initiating diagnostic sensors...")
    val loadingStatus = _loadingStatus.asStateFlow()

    fun updateCustomSymptoms(text: String) {
        _customSymptoms.value = text
    }

    fun toggleSymptom(symptom: String) {
        val current = _selectedSymptoms.value
        _selectedSymptoms.value = if (current.contains(symptom)) {
            current - symptom
        } else {
            current + symptom
        }
    }

    fun resetPharmacy() {
        _uiState.value = PharmacyUiState.Idle
        _customSymptoms.value = ""
        _selectedSymptoms.value = emptySet()
    }

    fun diagnose() {
        val finalSymptoms = mutableListOf<String>()
        finalSymptoms.addAll(_selectedSymptoms.value)
        if (_customSymptoms.value.isNotBlank()) {
            finalSymptoms.add(_customSymptoms.value)
        }

        if (finalSymptoms.isEmpty()) {
            _uiState.value = PharmacyUiState.Error("Please select or describe at least one symptom.")
            return
        }

        _uiState.value = PharmacyUiState.Loading

        viewModelScope.launch {
            try {
                // Step 1: Consulting registries
                _loadingStatus.value = "Consulting cinematic registries..."
                kotlinx.coroutines.delay(450)
                
                // Step 2: Analyzing active mood spectrums
                _loadingStatus.value = "Analyzing active mood spectrums..."
                kotlinx.coroutines.delay(400)
                
                // Step 3: Generating composite apothecary remedy
                _loadingStatus.value = "Compiling customized aesthetic remedies..."
                
                val diagnosisResponse = oracleRepository.diagnoseSymptoms(finalSymptoms)
                
                // Keep the final progress briefly visible for smooth visual transition
                kotlinx.coroutines.delay(350)
                
                // Fetch the actual rich movie details for each recommended TMDB ID
                val richMovies = diagnosisResponse.recommendations.mapNotNull { rec ->
                    val movie = movieRepository.getMovieDetails(rec.tmdbId)
                    if (movie != null) {
                        PrescribedMovie(movie, rec.reason)
                    } else null
                }

                val primaryIds = richMovies.map { it.movie.id }.toSet()
                val alternativeMovies = diagnosisResponse.alternatives
                    .filter { it !in primaryIds }
                    .mapNotNull { id -> movieRepository.getMovieDetails(id) }

                if (richMovies.isEmpty()) {
                    _uiState.value = PharmacyUiState.Error("The oracle struggled to compile physical remedies. Please retry.")
                } else {
                    _uiState.value = PharmacyUiState.Success(
                        symptoms = finalSymptoms.joinToString(", "),
                        diagnosis = diagnosisResponse.diagnosis,
                        prescribedMovies = richMovies,
                        alternativeRemedies = alternativeMovies
                    )
                }
            } catch (e: Exception) {
                _uiState.value = PharmacyUiState.Error(e.message ?: "Oracle connection timed out.")
            }
        }
    }

    fun savePrescription(successState: PharmacyUiState.Success) {
        viewModelScope.launch {
            oracleRepository.savePrescription(
                symptoms = successState.symptoms,
                diagnosis = successState.diagnosis,
                movieIds = successState.prescribedMovies.map { it.movie.id }
            )
        }
    }
}
