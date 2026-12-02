package com.breena.s34475699.medtrack

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.breena.s34475699.medtrack.data.patients.PatientViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Screen for users to claim account.
 * */
@Composable
fun FirstTimeLoginPage(
    navController: NavController,
    snackbarHostState: SnackbarHostState,
    scope: CoroutineScope,
    patientViewModel: PatientViewModel
) {

    val firstLoginUiState = patientViewModel.firstLoginUiState

    var patientId by remember { mutableStateOf("") }
    var phoneNo by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Login Title
        Text(
            text = "Claim Account",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Password TextField Area
        OutlinedTextField(
            value = patientId,
            onValueChange = {
                patientId = it
                patientViewModel.onFirstLoginPatientIdChange(it)
            },
            label = { Text("Patient ID") },
            isError = firstLoginUiState.patientIdEmpty || firstLoginUiState.patientIdError,
            supportingText = {
                when {
                    firstLoginUiState.patientIdEmpty -> Text(
                        text = "Patient ID cannot be empty",
                        color = MaterialTheme.colorScheme.error
                    )
                    firstLoginUiState.patientIdError -> Text(
                        text = "Patient ID does not exist",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        // Phone Number TextField Area
        OutlinedTextField(
            value = phoneNo,
            onValueChange = {
                phoneNo = it
                patientViewModel.onFirstLoginPhoneChange(it)
            },
            label = { Text("Phone Number") },
            isError = firstLoginUiState.phoneEmpty || firstLoginUiState.phoneError,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier = Modifier.fillMaxWidth(),
            supportingText = {
                when {
                    firstLoginUiState.phoneEmpty -> Text(
                        text = "Phone number cannot be empty",
                        color = MaterialTheme.colorScheme.error
                    )
                    firstLoginUiState.phoneError -> Text(
                        text = "No account found with this phone number",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            singleLine = true
        )

        // Login Button
        Spacer(modifier = Modifier.height(20.dp))
        Button(
            onClick = {
                scope.launch {
                    val claimAccountStatus =
                        patientViewModel.claimAccount(patientId, phoneNo)

                    if (claimAccountStatus) {
                        // Reference: Used ChatGPT to solve the issue of the following screen
                        // requires value of patientId variable from this screen
                        navController.navigate("set password/$patientId")

                    } else {
                        if (firstLoginUiState.accountClaimed) {
                            snackbarHostState.showSnackbar(
                                "Account has been claimed. Proceed to Login."
                            )
                            navController.navigate("login") {
                                popUpTo("first time login") { inclusive = true }
                            }
                        }
                    }
                }
            },
            modifier = Modifier.width(190.dp)
        ) {
            Text("Claim Account")
        }
    }
}

/**
 * Screen for users with unclaimed account to set new password.
 * */
@Composable
fun SetPasswordPage(
    navController: NavController,
    snackbarHostState: SnackbarHostState,
    scope: CoroutineScope,
    patientViewModel: PatientViewModel,
    patientId: String?
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        val setPasswordUiState = patientViewModel.setPasswordUiState

        var password by remember { mutableStateOf("") }
        var confirmPassword by remember { mutableStateOf("") }

        // Login Title
        Text(
            text = "Set New Password",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // User Password TextField Area
        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                patientViewModel.validateSetPassword(it)
            },
            label = { Text("Enter your password") },
            visualTransformation = PasswordVisualTransformation(),
            isError = setPasswordUiState.passwordEmpty
                    || setPasswordUiState.passwordError,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            supportingText = {
                when {
                    setPasswordUiState.passwordEmpty -> Text(
                        text = "Password is required.",
                        color = MaterialTheme.colorScheme.error
                    )
                    setPasswordUiState.passwordError -> Text(
                        text = "Password must be at least 8 characters, " +
                                "with at least one letter and one number",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        // User Confirm Password TextField Area
        OutlinedTextField(
            value = confirmPassword,
            onValueChange = {
                confirmPassword = it
                patientViewModel.validateSetConfirmPassword(password, it)
            },
            label = { Text("Confirm your password") },
            visualTransformation = PasswordVisualTransformation(),
            isError = setPasswordUiState.confirmPasswordEmpty
                    || setPasswordUiState.confirmPasswordError,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            supportingText = {
                when {
                    setPasswordUiState.confirmPasswordEmpty -> Text(
                        text = "Confirm password is required.",
                        color = MaterialTheme.colorScheme.error
                    )
                    setPasswordUiState.confirmPasswordError -> Text(
                        text = "Passwords do not match.",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(30.dp))
        Button(
            onClick = {

                val savePasswordStatus =
                    patientViewModel.saveValidPassword(
                        patientId,
                        password,
                        confirmPassword
                    )

                scope.launch {
                    if (savePasswordStatus) {
                        snackbarHostState.showSnackbar(
                            "Set Password Successfully"
                        )
                        navController.navigate("welcome") {
                            popUpTo("first time login") { inclusive = true }
                        }

                    } else {
                        snackbarHostState.showSnackbar(
                            "Please set and confirm new password."
                        )
                    }
                }
            }
        ) {
            Text("Set Password")
        }
    }
}