package com.breena.s34475699.medtrack

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import androidx.navigation.NavController
import com.breena.s34475699.medtrack.data.patients.PatientViewModel


/**
 * Band A: PatientID generated using Timestamp.
 * */
fun generateTimestampPatientID(): String {
    // Generate patient id based on timestamp
    // References: https://codemia.io/knowledge-hub/path/how_do_i_create_a_unique_id_in_java_duplicate
    return "P${System.currentTimeMillis()}"
}


/**
 * Function that displays all UI and functionalities in Sign Up Screen.
 * */
@Composable
fun SignUpPage(
    navController: NavController,
    snackbarHostState: SnackbarHostState,
    scope: CoroutineScope,
    patientViewModel: PatientViewModel
) {
    val uiState = patientViewModel.uiState
    var fullName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
    ) {
        // Display Screen Title
        Spacer(modifier = Modifier.height(60.dp))
        Text(
            text = "Create Account",
            fontSize = 24.sp,
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 25.dp)
        )

        // User FullName TextField Area
        Text(
            text = "Full Name *",
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
        )
        OutlinedTextField(
            value = fullName,
            onValueChange = {
                fullName = it
                patientViewModel.validateFullName(it)
            },
            label = { Text("Enter your full name") },
            isError = uiState.fullNameEmpty,
            supportingText = {
                if (uiState.fullNameEmpty) {
                    Text("Full name is required.")
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        // User Phone Number TextField Area
        Text(
            text = "Phone Number *",
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
        )
        OutlinedTextField(
            value = phone,
            onValueChange = {
                phone = it
                patientViewModel.validatePhone(it)
            },
            label = { Text("Enter your phone number") },
            isError = uiState.phoneEmpty || uiState.phoneError || uiState.phoneExist,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            supportingText = {
                when {
                    uiState.phoneEmpty -> Text(
                        text = "Phone number is required.",
                        color = MaterialTheme.colorScheme.error
                    )
                    uiState.phoneError -> Text(
                        text = "Phone number must start with 04 and exactly 10 digits.",
                        color = MaterialTheme.colorScheme.error
                    )
                    uiState.phoneExist -> Text(
                        text = "This phone number already exists."
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        // User Password TextField Area
        Text(
            text = "Password *",
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
        )
        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                patientViewModel.validatePassword(it)
            },
            label = { Text("Enter your password") },
            visualTransformation = PasswordVisualTransformation(),
            isError = uiState.passwordEmpty || uiState.passwordError,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            supportingText = {
                when {
                    uiState.passwordEmpty -> Text(
                        text = "Password is required.",
                        color = MaterialTheme.colorScheme.error
                    )
                    uiState.passwordError -> Text(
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
        Text(
            text = "Confirm Password *",
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
        )
        OutlinedTextField(
            value = confirmPassword,
            onValueChange = {
                confirmPassword = it
                patientViewModel.validateConfirmPassword(password, it)
            },
            label = { Text("Confirm your password") },
            visualTransformation = PasswordVisualTransformation(),
            isError = uiState.confirmPasswordEmpty || uiState.confirmPasswordError,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            supportingText = {
                when {
                    uiState.confirmPasswordEmpty -> Text(
                        text = "Confirm password is required.",
                        color = MaterialTheme.colorScheme.error
                    )
                    uiState.confirmPasswordError -> Text(
                        text = "Passwords do not match.",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        // Sign Up Button
        Spacer(modifier = Modifier.height(20.dp))
        // Use Box to center the button
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Button(
                onClick = {

                    scope.launch {

                        val isValidSignUp =
                            patientViewModel.validateSignUp(
                                fullName,
                                phone,
                                password,
                                confirmPassword
                            )

                        if (isValidSignUp) {
                            snackbarHostState.showSnackbar(
                                "Account Created Successfully"
                            )
                            navController.navigate("login") {
                                popUpTo("signup") {inclusive = true}
                            }
                        } else {
                            snackbarHostState.showSnackbar(
                                "Please ensure all required fields " +
                                        "are completed and filled in correctly."
                            )
                        }
                    }
                },
                modifier = Modifier.width(150.dp)
            ) {
                Text("Sign Up")
            }
        }

        // Navigation to login screen
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Already have an account? ")
            Text(
                text = "Login",
                textDecoration = TextDecoration.Underline,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.clickable {
                    navController.navigate("login") {
                        popUpTo("signup") {inclusive = true}
                    }
                }
            )
        }
    }
}