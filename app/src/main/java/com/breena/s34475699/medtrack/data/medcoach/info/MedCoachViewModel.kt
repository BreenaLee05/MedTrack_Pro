package com.breena.s34475699.medtrack.data.medcoach.info

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.breena.s34475699.medtrack.data.medcoach.MedCoachRepository
import kotlinx.coroutines.launch

/**
 * Reference: ChatGPT
 * Get ideas on how to handle API data retrieval and UI to be
 * displayed.
 * */
class MedCoachViewModel(
    private val repository: MedCoachRepository
): ViewModel() {

    /** Variables */
    var searchText by mutableStateOf("")

    var drugInfo by mutableStateOf<DrugLabel?>(null)
    var isLoading by mutableStateOf(false)

    // Error message if the drug is not found or unavailable network
    var networkError by mutableStateOf<String?>(null)
        private set

    var notFound by mutableStateOf(false)

    /**
     * Retrieve drug information and handle error states.
     * */
    fun getDrugInformation(drugName: String) {
        viewModelScope.launch {
            isLoading = true
            drugInfo = null
            networkError = null
            notFound = false

            if(!repository.isNetworkAvailable()) {
                networkError = "No internet connection. Please check your network."
                isLoading = false
                return@launch // exit the scope launch if failure
            }

            try {
                val result = repository.getDrugInformation(drugName)

                if (result == null) {
                    notFound = true
                } else {
                    drugInfo = result
                }
            } catch (e: Exception) {
                networkError = "Network is unavailable. Please try again."
            } finally {
                isLoading = false
            }

        }
    }

    fun onSearchChange(
        value: String)
    {
        searchText = value
    }

    /** Factory */
    class MedCoachViewModelFactory(
        private val medCoachRepository: MedCoachRepository
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            MedCoachViewModel(medCoachRepository) as T
    }
}