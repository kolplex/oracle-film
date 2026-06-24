package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.data.local.AppDatabase
import com.example.data.repository.MovieRepository
import com.example.data.repository.OracleRepository

class ViewModelFactory(
    private val context: Context
) : ViewModelProvider.Factory {

    private val database by lazy { AppDatabase.getDatabase(context.applicationContext) }
    private val oracleRepository by lazy { OracleRepository(database.oracleDao()) }
    private val movieRepository by lazy { MovieRepository() }

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(OnboardingViewModel::class.java) -> {
                OnboardingViewModel(oracleRepository) as T
            }
            modelClass.isAssignableFrom(PharmacyViewModel::class.java) -> {
                PharmacyViewModel(oracleRepository, movieRepository) as T
            }
            modelClass.isAssignableFrom(ChatViewModel::class.java) -> {
                ChatViewModel(oracleRepository) as T
            }
            modelClass.isAssignableFrom(DetailViewModel::class.java) -> {
                DetailViewModel(oracleRepository, movieRepository) as T
            }
            modelClass.isAssignableFrom(VaultViewModel::class.java) -> {
                VaultViewModel(oracleRepository) as T
            }
            modelClass.isAssignableFrom(AnalyticsViewModel::class.java) -> {
                AnalyticsViewModel(oracleRepository) as T
            }
            modelClass.isAssignableFrom(DiscoveryViewModel::class.java) -> {
                DiscoveryViewModel(movieRepository) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
