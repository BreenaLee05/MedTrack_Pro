package com.breena.s34475699.medtrack.data.symptoms

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.breena.s34475699.medtrack.data.MedTrackRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch


data class SymptomUiState(
    val catEmpty: Boolean = false,
    val severityEmpty: Boolean = false,
    val dateEmpty: Boolean = false,
    val timeEmpty: Boolean = false,
)

class SymptomViewModel(
    private val repository: MedTrackRepository
): ViewModel() {

    /** Variables */
    var uiState by mutableStateOf(SymptomUiState())
        private set

    var catSelected by mutableStateOf("Choose an option")
        private set

    var severityValue by mutableStateOf(5f)
        private set

    var severityTouched by mutableStateOf(false)
        private set

    var date by mutableStateOf("")
        private set

    var time by mutableStateOf("")
        private set

    var notes by mutableStateOf("")
        private set


    /** SYMPTOM HISTORY */

    fun getSymptomsByPatientId(patientId: String): Flow<List<Symptom>> =
        repository.getSymptomsByPatientId(patientId)

    fun getReversedSymptomsByPatientId(patientId: String): Flow<List<Symptom>> =
        repository.getReversedSymptomsByPatientId(patientId)

    /** SAVE SYMPTOM */

    fun validateCategory(catSelected: String) {
        uiState = uiState.copy(
            catEmpty = (catSelected == "Choose an option")
        )
    }

    fun validateSeverity(severityTouched: Boolean) {
        uiState = uiState.copy(
            severityEmpty = (!severityTouched)
        )
    }

    fun validateDate(date: String) {
        uiState = uiState.copy(
            dateEmpty = date.isBlank()
        )
    }

    fun validateTime(time: String) {
        uiState = uiState.copy(
            timeEmpty = time.isBlank()
        )
    }

    fun onCategoryChange(value: String) {
        catSelected = value
        validateCategory(value)
    }

    fun onSeverityChange(value: Float) {
        severityValue = value
        severityTouched = true
        validateSeverity(severityTouched)
    }

    fun onDateChange(value: String) {
        date = value
        validateDate(value)
    }

    fun onTimeChange(value: String) {
        time = value
        validateTime(value)
    }

    fun onNotesChange(notesInput: String) {
        if (notesInput.length <= 200) {
            notes = notesInput
        }
    }

    fun registerSymptom(
        patientId: String,
        category: String,
        severity: Int,
        notes: String,
        datetime: String
    ) {
        viewModelScope.launch {

            val newSymptom = Symptom(
                patientID = patientId,
                category = category,
                severity = severity,
                notes = notes,
                datetime = datetime
            )
            repository.insertSymptom(newSymptom)
        }
    }

    fun saveSymptom(
        loadedPatientID: String?,
    ): Boolean {

        // All validations
        validateCategory(catSelected)
        validateSeverity(severityTouched)
        validateDate(date)
        validateTime(time)

        val isValid =
            !uiState.catEmpty &&
            !uiState.severityEmpty &&
            !uiState.dateEmpty &&
            !uiState.timeEmpty

        if (isValid && (loadedPatientID != null)) {
            registerSymptom(
                loadedPatientID,
                catSelected,
                severityValue.toInt(),
                notes,
                "$date $time"
            )
            return true

        } else {
            return false
        }
    }

    fun resetValidation() {
        uiState = SymptomUiState()
    }

    fun resetForm() {
        catSelected = "Choose an option"
        severityValue = 5f
        severityTouched = false
        date = ""
        time = ""
        notes = ""
        resetValidation()
    }

    /** Factory */
    class SymptomViewModelFactory(
        private val symptomsRepository: MedTrackRepository
    ) : ViewModelProvider.Factory {
        // Use application context to avoid memory leaks
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            SymptomViewModel(symptomsRepository) as T
    }


}








