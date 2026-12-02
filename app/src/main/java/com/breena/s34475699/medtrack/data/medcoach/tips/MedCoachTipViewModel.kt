package com.breena.s34475699.medtrack.data.medcoach.tips

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.breena.s34475699.medtrack.BuildConfig
import com.breena.s34475699.medtrack.data.medcoach.MedCoachRepository
import com.breena.s34475699.medtrack.data.UiState
import com.breena.s34475699.medtrack.data.medications.Medication
import com.breena.s34475699.medtrack.data.symptoms.Symptom
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MedCoachTipViewModel(
    private val repository: MedCoachRepository
) : ViewModel() {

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
    fun sendPrompt(
        patientId: String,
        medications: List<Medication>,
        symptoms: List<Symptom>,
        prompt: String
    ) {
        // Set the UI state to loading before making the API call
        _uiState.value = UiState.Loading

        // Launch a coroutine in Dispatchers IO to perform API calls
        viewModelScope.launch(Dispatchers.IO) {
            try{

                /**
                 * Example medicationText generated:
                 * - Sertraline 50mg
                 * - Melatonin 3mg
                 * */
                val medicationText = medications.joinToString("\n") {
                    "- ${it.medName} ${it.medDosage}"
                }

                val symptomText = symptoms.joinToString("\n") {
                    "- ${it.category} (Severity: ${it.severity})"
                }

                val medicationsCount = medications.size

                val personalisedPrompt = """
                    Prompt: $prompt
                    
                    Generate personalised response of the prompt
                    based of following patient information.
                    
                    Number of medications: $medicationsCount
                    
                    Medications & Dosage: $medicationText
                    
                    Symptoms: $symptomText
                    
                    Requirements:
                    - Be supportive
                    - Keep each tip under 40 words
                    - Avoid generic advice
                    - Generate responses taking into account
                      the patient information
                    - Give spacing between each point
                """.trimIndent()

                // Generate content using generative model
                val response = generativeModel.generateContent(
                    content {
                        text(personalisedPrompt)
                    }
                )
                // Update the UI state with the generated content if successful
                response.text?.let { outputContent ->
                    _uiState.value = UiState.Success(outputContent)

                    saveTip(patientId, outputContent)
                }

            } catch (e: Exception) {
                // Update the UI state with an error message
                _uiState.value = UiState.Error(e.localizedMessage ?: "")
            }
        }
    }

    /**
     * Save tip into room database.
     * */
    suspend fun saveTip(patientId: String, tipContent: String) {
        repository.saveTip(
            MedCoachTip(
                patientID = patientId,
                medCoachTip = tipContent
            )
        )
    }

    /**
     * Retrieve all tips of the patient of room database.
     * */
    fun getTipsByPatientId(patientId: String): Flow<List<MedCoachTip>> {
        return repository.getTipsByPatientId(patientId)
    }
}