package com.ptv.ihealth.ui.screen.healthdata

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ptv.ihealth.data.repository.HealthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HealthDataViewModel(
    private val healthRepository: HealthRepository
) : ViewModel() {

    private val _healthDataState = MutableStateFlow<HealthDataUiState>(HealthDataUiState.Idle)
    val healthDataState: StateFlow<HealthDataUiState> = _healthDataState.asStateFlow()

    fun fetchHealthData() {
        viewModelScope.launch {
            _healthDataState.value = HealthDataUiState.Loading
            try {
                val data = healthRepository.readSteps()
//                _healthDataState.value = HealthDataUiState.Success(data)
            } catch (e: Exception) {
                _healthDataState.value = HealthDataUiState.Error("Read data failed: ${e.message}")
            }
        }
    }
}

class HealthDataViewModelFactory(private val repo: HealthRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return HealthDataViewModel(repo) as T
    }
}

sealed interface HealthDataUiState {
    object Idle : HealthDataUiState
    object Loading : HealthDataUiState
    data class Success(val data: Map<String, Any?>) : HealthDataUiState
    data class Error(val message: String) : HealthDataUiState
}