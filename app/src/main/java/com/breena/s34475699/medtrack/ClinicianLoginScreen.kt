package com.breena.s34475699.medtrack

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.breena.s34475699.medtrack.data.clinician.ClinicianAuthViewModel

@Composable
fun ClinicianLoginScreen(
    navController: NavController
) {

    val clinicianAuthViewModel: ClinicianAuthViewModel = viewModel()
    val uiState = clinicianAuthViewModel.uiState
    var accessKey by remember { mutableStateOf("") }

    LaunchedEffect(uiState.onSuccess) {
        if (uiState.onSuccess) {
            navController.navigate("clinician dashboard")
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        // Login Title
        Text(
            text = "Clinician Login",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        OutlinedTextField(
            value = accessKey,
            onValueChange = {
                accessKey = it
                clinicianAuthViewModel.onAccessKeyChange(it)
                },
            label = { Text("Enter access key") },
            isError = uiState.accessKeyEmpty
                    || uiState.accessKeyError,
            supportingText = {
                when {
                    uiState.accessKeyEmpty -> Text(
                        text = "Access key is required.",
                        color = MaterialTheme.colorScheme.error
                    )
                    uiState.accessKeyError -> Text(
                        text = "Invalid access key.",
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
                clinicianAuthViewModel.authenticateClinician(accessKey)
            }
        ) {
            Text("Login")
        }
    }
}