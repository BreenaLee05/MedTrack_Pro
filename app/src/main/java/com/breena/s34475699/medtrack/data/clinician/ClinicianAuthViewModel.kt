package com.breena.s34475699.medtrack.data.clinician

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

data class ClinicianAuthUiState(
    val accessKeyEmpty: Boolean = false,
    val accessKeyError: Boolean = false,
    val onSuccess: Boolean = false
)

/**
 * View Model for Clinician Login
 * */
class ClinicianAuthViewModel: ViewModel() {

    private val clinicianAccessKey = "dollar-entry-apples"

    var uiState by mutableStateOf(ClinicianAuthUiState())


    fun onAccessKeyChange(value: String) {
        uiState = uiState.copy(
            accessKeyEmpty = value.isBlank()
        )
    }

    fun authenticateClinician(accessKey: String) {

        val keyEmpty = accessKey.isBlank()
        val keyError = accessKey.isNotBlank()
                && accessKey != clinicianAccessKey

        val isValid = !keyEmpty && !keyError

        uiState = ClinicianAuthUiState(
            accessKeyEmpty = keyEmpty,
            accessKeyError = keyError,
            onSuccess = isValid
        )

    }
}