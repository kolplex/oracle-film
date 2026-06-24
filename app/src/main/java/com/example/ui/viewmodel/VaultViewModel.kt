package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.SavedPrescriptionItem
import com.example.data.repository.OracleRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class VaultViewModel(private val oracleRepository: OracleRepository) : ViewModel() {

    val watchlist = oracleRepository.watchlist.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val favorites = oracleRepository.favorites.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val watchedHistory = oracleRepository.watchedHistory.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val prescriptions: StateFlow<List<SavedPrescriptionItem>> = oracleRepository.prescriptions.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun deletePrescription(id: Int) {
        viewModelScope.launch {
            oracleRepository.deletePrescription(id)
        }
    }

    fun toggleFavoritePrescription(id: Int, isFav: Boolean) {
        viewModelScope.launch {
            oracleRepository.favoritePrescription(id, isFav)
        }
    }
}
