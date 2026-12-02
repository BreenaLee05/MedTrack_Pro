package com.breena.s34475699.medtrack.data.medications

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.edit
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.breena.s34475699.medtrack.data.MedTrackRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import java.time.LocalDate

data class AddMedicationUiState(
    val medNameEmpty: Boolean = false,
    val dosageEmpty: Boolean = false,
    val dosageError: Boolean = false,
    val freqEmpty: Boolean = false,
    val timeEmpty: Boolean = false,
    val typeEmpty: Boolean = false
)

class MedicationViewModel(
    private val repository: MedTrackRepository
): ViewModel() {

    /** Variables */
    var uiState by mutableStateOf(AddMedicationUiState())
        private set // set to private set to avoid changing the states from UI

    var medName by mutableStateOf("")
        private set

    var dosage by mutableStateOf("")
        private set

    var freqSelected by mutableStateOf("Choose an option")
        private set

    var time by mutableStateOf("")
        private set

    var typeSelected by mutableStateOf("Choose an option")
        private set

    var notes by mutableStateOf("")
        private set


    var medsByPatientId: List<Medication> = emptyList()
    var filteredMeds by mutableStateOf<List<Medication>>(emptyList())
        private set


    fun updateMedication(medication: Medication) {
        viewModelScope.launch { repository.updateMedication(medication) }
    }

    fun getMedicationsByPatientId(patientId: String): Flow<List<Medication>> =
        repository.getMedicationsByPatientId(patientId)


    /**
     * Remember med taken status of the previous day and reset
     * whenever a new login day is set
     *  */
    fun resetDailyTaken(context: Context) {
        val sharedPref = context.getSharedPreferences(
                "medtrack_patients_sp",
                Context.MODE_PRIVATE
        )

        val today = LocalDate.now().toString()
        val lastResetDay = sharedPref.getString("last_reset_day", null)

        if (lastResetDay != today) {
            viewModelScope.launch {
                repository.resetMedTaken()
            }
            sharedPref.edit { putString("last_reset_day", today) }
        }
    }

    /**
     * Dosage Validation with a specified Regular Expression pattern.
     * */
     fun validateDosageInput(dosageInput: String): Boolean {
        val regex = Regex("^\\d+(\\.\\d+)?(mg|ml|g)\$")
        return regex.matches(dosageInput)
    }

    /** SAVE MEDICATION */

    fun validateMedicationName(medName: String) {
        uiState = uiState.copy(
            medNameEmpty = medName.isBlank()
        )
    }

    fun validateDosage(dosage: String) {
        uiState = uiState.copy(
            dosageEmpty = dosage.isBlank(),
            dosageError =
                dosage.isNotEmpty()
                && !validateDosageInput(dosage)
        )
    }

    fun validateFrequency(freqSelected: String) {
        uiState = uiState.copy(
            freqEmpty = (freqSelected == "Choose an option")
        )
    }

    fun validateTime(time: String) {
        uiState = uiState.copy(
            timeEmpty = time.isBlank()
        )
    }

    fun validateType(typeSelected: String) {
        uiState = uiState.copy(
            typeEmpty = (typeSelected == "Choose an option")
        )
    }

    fun onMedNameChange(value: String) {
        medName = value
        validateMedicationName(value)
    }

    fun onDosageChange(value: String) {
        dosage = value
        validateDosage(value)
    }

    fun onFrequencyChange(value: String) {
        freqSelected = value
        validateFrequency(value)
    }

    fun onTimeChange(value: String) {
        time = value
        validateTime(value)
    }

    fun onTypeChange(value: String) {
        typeSelected = value
        validateType(value)
    }

    fun onNotesChange(value: String) {
        notes = value
    }

    fun registerMedication(
        patientId: String,
        name: String,
        dosage: String,
        frequency: String,
        time: String,
        type: String,
        notes: String
    ) {
        viewModelScope.launch {

            val newMedication = Medication(
                patientID = patientId,
                medName = name,
                medDosage = dosage,
                medFrequency = frequency,
                medScheduledTime = time,
                medType = type,
                notes = notes,
                medTaken = false
            )
            repository.insertMedication(newMedication)
        }
    }

    fun saveMedication(
        loadedPatientID: String?
    ): Boolean {

        // All Validations
        validateMedicationName(medName)
        validateDosage(dosage)
        validateFrequency(freqSelected)
        validateTime(time)
        validateType(typeSelected)

        val isValid =
            !uiState.medNameEmpty &&
            !uiState.dosageEmpty &&
            !uiState.dosageError &&
            !uiState.freqEmpty &&
            !uiState.timeEmpty &&
            !uiState.typeEmpty


        if (isValid && (loadedPatientID != null)) {
            registerMedication(
                loadedPatientID,
                medName,
                dosage,
                freqSelected,
                time,
                typeSelected,
                notes
            )
            return true

        } else {
            return false
        }
    }

    fun resetValidation() {
        uiState = AddMedicationUiState()
    }

    fun resetForm() {
        medName = ""
        dosage = ""
        freqSelected = "Choose an option"
        time = ""
        typeSelected = "Choose an option"
        notes = ""
        resetValidation()
    }

    /** MEDICATION API SEARCH */

    // Collect medications states
    fun observeMedications(patientId: String) {
        viewModelScope.launch {
            getMedicationsByPatientId(patientId).collect { meds ->
                medsByPatientId = meds
                filteredMeds = meds
            }
        }
    }

    // Interactive search filter based on text field
    fun filterMedSearch(
        query: String
    ) {
        filteredMeds =
            if (query.isBlank()) {
                medsByPatientId
            } else {
                medsByPatientId.filter {
                    it.medName.contains(
                        query,
                        ignoreCase = true
                    )
                }
            }
    }

    /** Factory */
    class MedicationViewModelFactory(
        private val medicationRepository: MedTrackRepository
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            MedicationViewModel(medicationRepository) as T
    }
}