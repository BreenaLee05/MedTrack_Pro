package com.breena.s34475699.medtrack

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.breena.s34475699.medtrack.data.patients.PatientViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch


/**
 * Function that displays all UI and functionalities in Login Screen.
 * */
@Composable
fun LoginPage(
    navController: NavController,
    scope: CoroutineScope,
    patientViewModel: PatientViewModel
) {

    var patientId by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    val uiState = patientViewModel.loginUiState

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        // Login Title
        Text(
            text = "Login",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Phone Number TextField Area
        OutlinedTextField(
            value = patientId,
            onValueChange = {
                patientId = it
                patientViewModel.validateLoginPatientId(it)
            },
            label = { Text("Patient ID") },
            isError = uiState.patientIdEmpty || uiState.patientIdError,
            modifier = Modifier.fillMaxWidth(),
            supportingText = {
                when {
                    uiState.patientIdEmpty -> Text(
                        text = "Patient ID cannot be empty",
                        color = MaterialTheme.colorScheme.error
                    )
                    uiState.patientIdError -> Text(
                        text = "Patient ID does not exist",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            singleLine = true
        )

        // Password TextField Area
        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                patientViewModel.validateLoginPassword(it)
            },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            isError = uiState.passwordEmpty || uiState.passwordError || !uiState.accountClaimed,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            supportingText = {
                when {
                    uiState.passwordEmpty -> Text(
                        text = "Password cannot be empty",
                        color = MaterialTheme.colorScheme.error
                    )
                    uiState.passwordError -> Text(
                        text = "Incorrect password",
                        color = MaterialTheme.colorScheme.error
                    )

                    !uiState.accountClaimed -> Text(
                        text = "Account has not been claimed",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        // Login Button
        Spacer(modifier = Modifier.height(20.dp))
        Button(
            onClick = {

                scope.launch {
                    val loginStatus =
                        patientViewModel.authenticateLoginPatient(patientId, password)

                    if (loginStatus) {
                        patientViewModel.login(patientId)

                        navController.navigate("home") {
                            popUpTo("login") { inclusive = true }
                        }
                    }
                }
            },
            modifier = Modifier.width(130.dp)
        ) {
            Text("Login")
        }

        // Link to Sign Up Screen
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Don't have an account? ")
            Text(
                text = "Sign Up",
                textDecoration = TextDecoration.Underline,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.clickable {
                    navController.navigate("signup")
                }
            )
        }

        // Link to First Login Screen
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Account has not been claimed? ")
            Text(
                text = "Claim Account",
                textDecoration = TextDecoration.Underline,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.clickable {
                    navController.navigate("first time login")
                }
            )
        }
    }
}