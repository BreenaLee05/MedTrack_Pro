package com.breena.s34475699.medtrack

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.breena.s34475699.medtrack.data.medications.MedicationViewModel
import com.breena.s34475699.medtrack.data.patients.PatientViewModel
import kotlin.collections.forEach
import androidx.compose.ui.platform.LocalLocale

/**
 * Function that displays all UI and functionalities in Home Screen.
 * */
@Composable
fun HomePage(
    navController: NavController,
    innerPadding: PaddingValues,
    patientViewModel: PatientViewModel,
    medicationViewModel: MedicationViewModel
) {
    val context = LocalContext.current

    // Get logged in patientID
    val loadedPatientID = patientViewModel.loggedInPatientId ?: return
    var patientName by remember { mutableStateOf("") }

    LaunchedEffect(loadedPatientID) {
        patientName = patientViewModel.getPatientName(loadedPatientID) ?: ""
    }

    // Reset Medication Taken Status for every calendar day
    LaunchedEffect(Unit) {
        medicationViewModel.resetDailyTaken(context)
    }

    // Load medications from Medtrack Database (room database)
    val medications by medicationViewModel
        .getMedicationsByPatientId(loadedPatientID ?: "")
        .collectAsStateWithLifecycle(emptyList())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {

        // Logout Button
        Box(
            modifier = Modifier.fillMaxWidth()
        ) {
            Button(onClick = {
                // Clear sessions
                patientViewModel.logout()

                // Navigate to Welcome Screen and clear back stack
                navController.navigate("login") {
                    popUpTo("home") { inclusive = true }
                }
            },
                modifier = Modifier.align(Alignment.TopEnd)
            ) {
                Text("Logout")
            }
        }

        // Display greetings to logged in patient
        Spacer(modifier = Modifier.height(50.dp))
        Text(
            text = "Hello, $loadedPatientID $patientName",
            fontSize = 24.sp,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Display today's date
        val dateToday = java.time.LocalDate.now()
        val formatter = java.time.format.DateTimeFormatter.ofPattern(
            "EEEE, dd MMMM yyyy",
            LocalLocale.current.platformLocale
        )
        Text(
            text = dateToday.format(formatter),
            fontSize = 16.sp,
            modifier = Modifier.padding(bottom = 50.dp)
        )

        // Display medication cards
        if (medications.isNotEmpty()) {

            // Live Summary Bar
            val takenCount = medications.count { it.medTaken }
            val totalCount = medications.size
            Text(
                text = "$takenCount of $totalCount medications taken today",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = 20.dp)
            )

            medications.forEach { medication ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp),
                    // References: ChatGPT to gain ideas for greyed-out card
                    colors = CardDefaults.cardColors(
                        containerColor = if (medication.medTaken)
                            Color(0xFFA3BBD7)
                        else
                            MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults
                        .cardElevation(defaultElevation = 5.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${medication.medName} " +
                                    "${medication.medDosage} " +
                                    "${medication.medFrequency} " +
                                    "${medication.medScheduledTime} ",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )

                        // Taken toggle to remember taken status of each medication
                        Switch(
                            checked = medication.medTaken,
                            onCheckedChange = { isChecked ->
                                // Save after taken update
                                medicationViewModel
                                    .updateMedication(
                                        medication.copy(medTaken = isChecked))
                            },
                            modifier = Modifier.scale(0.7f)
                        )
                    }
                }
            }
        } else {
            Text(
                text = "No medications scheduled.",
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        // Add Medication Button
        Spacer(modifier = Modifier.height(70.dp))
        Button(
            onClick = {
                navController.navigate("add medications") {
                    popUpTo("home") { inclusive = true }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("+Add Medication")
        }
    }
}