package com.breena.s34475699.medtrack.data.symptoms

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.breena.s34475699.medtrack.data.MedTrackRepository
import kotlinx.coroutines.launch

data class SymptomTrendUiState(
    val categories: List<String> = emptyList(),
    val catSelected: String = "",
    val trends: List<SymptomTrend> = emptyList(),
    val isLoading: Boolean = false
)

class SymptomTrendViewModel(
    private val repository: MedTrackRepository
): ViewModel() {

    var trendUiState by mutableStateOf(SymptomTrendUiState())
        private set

    /**
     * Load trend from database to display trend chart
     * */
    fun loadTrend(
        patientId: String,
        catSelected: String
    ) {
        viewModelScope.launch {
            trendUiState = trendUiState.copy(
                isLoading = true
            )

            val trends =
                repository.getSymptomTrend(patientId, catSelected)

            trendUiState = trendUiState.copy(
                trends = trends,
                isLoading = false // Set loading to false after finish loading trend
            )

        }
    }

    /** References: ChatGPT
     * Used ChatGPT to get ideas on how to do the symptom trend
     * */
    fun loadCategories(patientId: String) {
        viewModelScope.launch {

            val categories = repository.getSymptomCategoriesByPatientId(patientId)

            trendUiState = trendUiState.copy(
                categories = categories
            )

            // Auto select the first category when no category is chosen
            if (categories.isNotEmpty()) {
                val firstCat = categories.first()

                trendUiState = trendUiState.copy(
                    catSelected = firstCat
                )

                loadTrend(
                    patientId,
                    firstCat
                )
            }

        }
    }

    /**
     * Select symptom category to display trend chart
     * */
    fun selectCategory (
        patientId: String,
        catSelected: String
    ) {
        trendUiState = trendUiState.copy(
            catSelected = catSelected
        )

        loadTrend(
            patientId,
            catSelected
        )

    }

    /** Factory */
    class SymptomTrendViewModelFactory(
        private val repository: MedTrackRepository
    ) : ViewModelProvider.Factory {
        // Use application context to avoid memory leaks
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            SymptomTrendViewModel(repository) as T
    }
}