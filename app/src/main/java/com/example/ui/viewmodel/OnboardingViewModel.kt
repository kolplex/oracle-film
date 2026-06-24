package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.repository.OracleRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class OnboardingViewModel(private val oracleRepository: OracleRepository) : ViewModel() {

    private val _selectedGenres = MutableStateFlow<Set<String>>(emptySet())
    val selectedGenres = _selectedGenres.asStateFlow()

    private val _currentGreetingIndex = MutableStateFlow(0)
    val currentGreetingIndex = _currentGreetingIndex.asStateFlow()

    fun toggleGenre(genre: String) {
        val current = _selectedGenres.value
        _selectedGenres.value = if (current.contains(genre)) {
            current - genre
        } else {
            current + genre
        }
    }

    fun nextStep() {
        _currentGreetingIndex.value += 1
    }

    fun prevStep() {
        if (_currentGreetingIndex.value > 0) {
            _currentGreetingIndex.value -= 1
        }
    }

    fun completeOnboarding(onCompleted: () -> Unit) {
        val genres = _selectedGenres.value.toList()
        
        // Choose initial Archetype based on first selections
        val initialArchetype = when {
            genres.contains("Horror") && genres.contains("SciFi") -> "The Midnight Cosmic Voyager"
            genres.contains("Horror") -> "The Shadow Dweller"
            genres.contains("Science Fiction") -> "The Stardust Dreamer"
            genres.contains("Mystery") || genres.contains("Thriller") -> "The Mystical Inquirer"
            genres.contains("Romance") -> "The Heart-Led Seeker"
            genres.contains("Drama") -> "The Philosophical Observer"
            genres.contains("Comedy") -> "The Light-Hearted Curio"
            genres.contains("Documentary") || genres.contains("Historical") -> "The Chronicle Explorer"
            else -> "The Whimsical Spectator"
        }

        viewModelScope.launch {
            oracleRepository.updateOnboarding(genres, initialArchetype)
            onCompleted()
        }
    }
}
