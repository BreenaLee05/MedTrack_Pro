package com.breena.s34475699.medtrack

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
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
import androidx.navigation.NavController
import com.breena.s34475699.medtrack.data.patients.PatientViewModel

/**
 * Settings screen that display user account details, and buttons navigating
 * to clinician login and logout.
 * */
@Composable
fun SettingsPage(
    navController: NavController,
    patientViewModel: PatientViewModel
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Get logged in patient data
        val loadedPatientID = patientViewModel.loggedInPatientId
        var patientName by remember { mutableStateOf("") }
        var patientPhone by remember { mutableStateOf("") }

        LaunchedEffect(loadedPatientID) {
            if (loadedPatientID != null) {
                // Load patient name for logged in patient
                patientName = patientViewModel.getPatientName(loadedPatientID) ?: ""
                patientPhone = patientViewModel.getPatientPhone(loadedPatientID) ?: ""

            }
        }

        // Display Loaded Patient ID
        Spacer(modifier = Modifier.height(50.dp))
        Text(
            text = loadedPatientID ?: "",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Display Patient Name
        Text(
            text = patientName,
            fontSize = 25.sp,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Display Patient Phone
        Text(
            text = patientPhone,
            fontSize = 20.sp,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Clinician Login Button
        Spacer(modifier = Modifier.height(250.dp))
        Button(onClick = {
            navController.navigate("clinician login")
        }
        ) {
            Text("Clinician Login")
        }

        // Logout Button
        Spacer(modifier = Modifier.height(15.dp))
        Button(onClick = {
            // Clear sessions
            patientViewModel.logout()
            // Navigate to Welcome Screen and clear back stack
            navController.navigate("login") {
                popUpTo("home") { inclusive = true }
            }
        }
        ) {
            Text("Logout")
        }

    }
}