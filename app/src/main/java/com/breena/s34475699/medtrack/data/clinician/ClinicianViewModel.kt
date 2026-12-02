package com.breena.s34475699.medtrack.data.clinician

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.breena.s34475699.medtrack.BuildConfig
import com.breena.s34475699.medtrack.data.MedTrackRepository
import com.breena.s34475699.medtrack.data.UiState
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ClinicianStatsUiState(
    val patientsCount: Int = 0,
    val avgMedications: Double = 0.0,
    val commonSymptom: String? = "",
    val avgSeverity: Double = 0.0

)

/**
 * View Model for Clinician Dashboard
 * */
class ClinicianViewModel(
    private val repository: MedTrackRepository
): ViewModel() {

    /** AGGREGATE STATISTICS*/

    var statsUiState by mutableStateOf(ClinicianStatsUiState())
        private set

    fun loadStats() {
        viewModelScope.launch {
            val patientsCount = repository.getAllPatientsCount()
            val avgMedications = repository.getAvgMedicationsByPatients()
            val commonSymptom = repository.getMostCommonSymptom()
            val avgSeverity = repository.getAvgSeverity()

            statsUiState = ClinicianStatsUiState(
                patientsCount = patientsCount,
                avgMedications = avgMedications,
                commonSymptom = commonSymptom,
                avgSeverity = avgSeverity
            )
        }
    }

    /** GEN AI */

    private val _uiState: MutableStateFlow<UiState> =
        MutableStateFlow(UiState.Initial)

    val uiState: StateFlow<UiState> =
        _uiState.asStateFlow()

    /**
     * References: ChatGPT
     * Used ChatGPT to get solve the issue of getting the correct
     * model name based on my API Key, encounter error 404.
     * Link Given: https://generativelanguage.googleapis.com/v1/models?key=MY_API_KEY
     * */
    private val generativeModel = GenerativeModel(
        modelName = "gemini-2.5-flash",
        apiKey = BuildConfig.apiKey
    )

    /**
     * References: ChatGPT
     * Get ideas on how to generate a personalized prompt
     * */
    fun generateInsights() {
        // Set the UI state to loading before making the API call
        _uiState.value = UiState.Loading

        // Launch a coroutine in Dispatchers IO to perform API calls
        viewModelScope.launch(Dispatchers.IO) {
            try{
                val patternInsights = """
                    You are a medical data analyst.
                    
                    Based on the aggregate statistics from patients data:
                    
                    1. Total number of patients: 
                    ${statsUiState.patientsCount}
                    2. Average number of medications per patient: 
                    ${statsUiState.avgMedications}
                    3. Most common symptom category across all patients: 
                    ${statsUiState.commonSymptom}
                    4. Average symptom severity across all patients:
                    ${statsUiState.avgSeverity}
                   
                    Task:
                    - Provide 3 interesting patterns or observations about the data.
                    - Display these insights in a clear, and structured list.
                    - Give spacing between each point
                    - List patterns in numbering order
                """.trimIndent()

                // Generate content using generative model
                val response = generativeModel.generateContent(
                    content {
                        text(patternInsights)
                    }
                )
                // Update the UI state with the generated content if successful
                response.text?.let { outputContent ->
                    _uiState.value = UiState.Success(outputContent)
                }

            } catch (e: Exception) {
                // Update the UI state with an error message
                _uiState.value = UiState.Error(e.localizedMessage ?: "")
            }
        }
    }

    /** Factory */
    class ClinicianViewModelFactory(
        private val repository: MedTrackRepository,
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            ClinicianViewModel(repository) as T
    }
}