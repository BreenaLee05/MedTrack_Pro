package com.breena.s34475699.medtrack.data.patients

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.breena.s34475699.medtrack.data.utils.SharedPrefLoader
import com.breena.s34475699.medtrack.data.MedTrackRepository
import com.breena.s34475699.medtrack.data.medications.AddMedicationUiState
import com.breena.s34475699.medtrack.data.symptoms.SymptomViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

data class SignUpUiState(
    val fullNameEmpty: Boolean = false,
    val phoneEmpty: Boolean = false,
    val phoneError: Boolean = false,
    val phoneExist: Boolean = false,
    val passwordEmpty: Boolean = false,
    val passwordError: Boolean = false,
    val confirmPasswordEmpty: Boolean = false,
    val confirmPasswordError: Boolean = false
)

data class FirstTimeLoginUiState(
    val patientIdEmpty: Boolean = false,
    val patientIdError: Boolean = false,
    val phoneEmpty: Boolean = false,
    val phoneError: Boolean = false,
    val accountClaimed: Boolean = false
)

data class SetPasswordUiState(
    val passwordEmpty: Boolean = false,
    val passwordError: Boolean = false,
    val confirmPasswordEmpty: Boolean = false,
    val confirmPasswordError: Boolean = false
)

data class LoginUiState(
    val patientIdEmpty: Boolean = false,
    val patientIdError: Boolean = false,
    val passwordEmpty: Boolean = false,
    val passwordError: Boolean = false,
    val accountClaimed: Boolean = true
)



class PatientViewModel(
    private val repository: MedTrackRepository,
    private val sharedPrefLoader: SharedPrefLoader
): ViewModel() {

    /** Variables */

    var uiState by mutableStateOf(SignUpUiState())
        private set

    var firstLoginUiState by mutableStateOf(FirstTimeLoginUiState())
        private set

    var setPasswordUiState by mutableStateOf(SetPasswordUiState())
        private set

    var loginUiState by mutableStateOf(LoginUiState())
        private set

    var loggedInPatientId by mutableStateOf<String?>(null)
        private set


    suspend fun getPatientName(patientId: String): String? {
        return repository.getPatientName(patientId)
    }

    suspend fun getPatientPhone(patientId: String): String? {
        return repository.getPatientPhone(patientId)
    }

    /**
     * Reference: ChatGPT
     * Solve the unresolved reference of the function in SharedPrefLoaded
     * Solution is to create an instance by adding a parameter for the loader
     * */
    fun loadSession(): String? {
        loggedInPatientId = sharedPrefLoader.getLoggedInPatientId()
        return loggedInPatientId
    }

    /** Patient Log States */
    fun login(patientId: String) {
        loggedInPatientId = patientId
        sharedPrefLoader.saveLoggedInPatientId(patientId)
    }

    fun logout() {
        loggedInPatientId = null
        sharedPrefLoader.clearLoggedInPatientId()
    }

    /** Common Validations */

    suspend fun checkPhoneExists(phone: String): Boolean {
        return repository.isPhoneExists(phone)
    }

    fun isPhoneValid(phone: String): Boolean {
        return phone.startsWith("04") && (phone.length == 10)
    }

    fun isPasswordValid(password: String): Boolean {
        val hasLetter = password.any { it.isLetter() }
        val hasNumber = password.any { it.isDigit() }

        return password.length >= 8 && hasLetter && hasNumber
    }

    fun isPasswordMatch(
        password: String,
        confirmPassword: String
    ): Boolean {
        return confirmPassword == password
    }

    /** VALIDATIONS FOR SUBSEQUENT LOGIN SCREEN */

    fun validateLoginPatientId(value: String) {
        loginUiState = loginUiState.copy(
            patientIdEmpty = value.isBlank(),
            patientIdError = false
        )
    }

    fun validateLoginPassword(value: String) {
        loginUiState = loginUiState.copy(
            passwordEmpty = value.isBlank(),
            passwordError = false,
            accountClaimed = true
        )
    }

    suspend fun authenticateLoginPatient(
        patientId: String,
        password: String
    ): Boolean {

        val patient = repository.getPatientById(patientId)

        // Initial validation before accessing database
        val patientIdEmpty = patientId.isBlank()
        val passwordEmpty = password.isBlank()

        if (patientIdEmpty || passwordEmpty) {
            loginUiState = loginUiState.copy(
                patientIdEmpty = patientIdEmpty,
                passwordEmpty = passwordEmpty
            )
            return false
        }

        // Only access to database if both fields are filled
        val patientIdError = patientId.isNotBlank() && patient == null

        val passwordError = patient != null
                && password.isNotEmpty()
                && patient.patientPassword != password
        val accountClaimed = patient != null
                && patient.patientPassword != null

        loginUiState = loginUiState.copy(
            patientIdEmpty = false,
            patientIdError = patientIdError,
            passwordEmpty = false,
            passwordError = passwordError,
            accountClaimed = accountClaimed
        )

        val isValid = !patientIdError
                && !passwordError
                && accountClaimed

        return isValid
    }

    /** VALIDATIONS FOR FIRST TIME LOGIN SCREEN */

    fun onFirstLoginPatientIdChange(value: String) {
        firstLoginUiState = firstLoginUiState.copy(
            patientIdEmpty = value.isBlank(),
            patientIdError = false // reset first
        )
    }

    fun onFirstLoginPhoneChange(value: String) {
        firstLoginUiState = firstLoginUiState.copy(
            phoneEmpty = value.isBlank(),
            phoneError = false // reset first
        )
    }


    fun validateSetPassword(value: String) {
        setPasswordUiState = setPasswordUiState.copy(
            passwordEmpty = value.isBlank(),
            passwordError = value.isNotBlank() && !isPasswordValid(value)
        )
    }

    fun validateSetConfirmPassword(password: String, value: String) {
        setPasswordUiState = setPasswordUiState.copy(
            confirmPasswordEmpty = value.isBlank(),
            confirmPasswordError = value.isNotBlank()
                    && !isPasswordMatch(password, value)
        )
    }

    fun updatePassword(patientId: String, newPassword: String) {
        viewModelScope.launch {
            repository.updatePassword(patientId, newPassword)
        }
    }

    /**
     * References: ChatGPT
     * Used ChatGPT to solve the issue where the database is closed
     * when the app initially runs. The solution is by early termination
     * when patientId and phone is empty.
     * */
    suspend fun claimAccount(
        patientId: String,
        phone: String,
    ): Boolean {

        val patient = repository.getPatientById(patientId)

        // Initial validation before accessing database
        val patientIdEmpty = patientId.isBlank()
        val phoneEmpty = phone.isBlank()

        if (patientIdEmpty || phoneEmpty) {
            firstLoginUiState = firstLoginUiState.copy(
                patientIdEmpty = patientIdEmpty,
                phoneEmpty = phoneEmpty
            )
            return false
        }

        // Only access to database if both fields are filled
        val patientIdError = patientId.isNotBlank() && patient == null

        val phoneError = patient != null
                && phone.isNotEmpty()
                && patient.phoneNo != phone
        val accountClaimed = patient != null
                && patient.patientPassword != null

        firstLoginUiState = firstLoginUiState.copy(
            patientIdEmpty = false,
            patientIdError = patientIdError,
            phoneEmpty = false,
            phoneError = phoneError,
            accountClaimed = accountClaimed
        )

        val isValid =
            !patientIdError
                    && !phoneError
                    && !accountClaimed

        return isValid
    }

    fun saveValidPassword(
        patientId: String?,
        password: String,
        confirmPassword: String
    ): Boolean {

        val passwordEmpty = password.isBlank()
        val passwordError = password.isNotBlank() && !isPasswordValid(password)
        val confirmPasswordEmpty = confirmPassword.isBlank()
        val confirmPasswordError = confirmPassword.isNotBlank()
                                    && !isPasswordMatch(password, confirmPassword)

        setPasswordUiState = setPasswordUiState.copy(
            passwordEmpty = passwordEmpty,
            passwordError = passwordError,
            confirmPasswordEmpty = confirmPasswordEmpty,
            confirmPasswordError = confirmPasswordError
        )

        val isValid = !passwordEmpty
                && !passwordError
                && !confirmPasswordEmpty
                && !confirmPasswordError

        if (isValid && (patientId != null)) {
            updatePassword(patientId, password)
            return true
        } else {
            return false
        }


    }

    /** VALIDATIONS FOR SIGN UP SCREEN */

    fun validateFullName(fullName: String) {
        uiState = uiState.copy(
            fullNameEmpty = fullName.isBlank()
        )
    }

    fun validatePhone(phone: String) {
        uiState = uiState.copy(
            phoneEmpty = phone.isBlank(),
            phoneError = !phone.isBlank() && !isPhoneValid(phone),
            phoneExist = false
        )
        viewModelScope.launch {
            val exists = checkPhoneExists(phone)

            uiState = uiState.copy(
                phoneExist = exists
            )
        }
    }

    fun validatePassword(password: String) {
        uiState = uiState.copy(
            passwordEmpty = password.isBlank(),
            passwordError = !password.isBlank() && !isPasswordValid(password),
        )
    }

    fun validateConfirmPassword(
        password: String,
        confirmPassword: String
    ) {
        uiState = uiState.copy(
            confirmPasswordEmpty = confirmPassword.isBlank(),
            confirmPasswordError = !confirmPassword.isBlank()
                    && !isPasswordMatch(password, confirmPassword)
        )
    }

    suspend fun getNextPatientId(): String {
        val allPatientIds = repository.getAllPatientIDs()

        val numericIds = allPatientIds.mapNotNull {
            it.removePrefix("P").toIntOrNull()
        }

        val maxNum = numericIds.maxOrNull() ?: 0
        val nextId = maxNum + 1

        return "P${nextId}"
    }

    fun registerPatient(phone: String, fullName: String, password: String) {
        viewModelScope.launch {
            val newId = getNextPatientId()

            val newPatient = Patient(
                patientID = newId,
                phoneNo = phone,
                patientFullName = fullName,
                patientPassword = password
            )
            repository.insertPatient(newPatient)
        }
    }

    fun validateSignUp(
        fullName: String,
        phone: String,
        password: String,
        confirmPassword: String
    ): Boolean {

        validateFullName(fullName)
        validatePhone(phone)
        validatePassword(password)
        validateConfirmPassword(password, confirmPassword)

        val isValid = !uiState.fullNameEmpty
                && !uiState.phoneEmpty
                && !uiState.passwordError
                && !uiState.phoneExist
                && !uiState.passwordEmpty
                && !uiState.passwordError
                && !uiState.confirmPasswordEmpty
                && !uiState.confirmPasswordError

        if (isValid) {
            registerPatient(phone, fullName, password)
            return true
        } else {
            return false
        }
    }

    /** Factory */
    class PatientViewModelFactory(
        private val patientRepository: MedTrackRepository,
        private val sharedPrefLoader: SharedPrefLoader
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            PatientViewModel(patientRepository, sharedPrefLoader) as T
    }
}
