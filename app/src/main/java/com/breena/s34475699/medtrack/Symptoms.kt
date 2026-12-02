package com.breena.s34475699.medtrack

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.breena.s34475699.medtrack.data.utils.DateTimePicker
import com.breena.s34475699.medtrack.data.patients.PatientViewModel
import com.breena.s34475699.medtrack.data.symptoms.SymptomViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Function that combines LogSymptoms section and SymptomsHistory section
 * together in one screen.
 * */
@Composable
fun SymptomsPage(
    navController: NavController,
    snackbarHostState: SnackbarHostState,
    scope: CoroutineScope,
    innerPadding: PaddingValues,
    patientViewModel: PatientViewModel,
    symptomViewModel: SymptomViewModel
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
    ) {
        LogSymptomsScreen(
            snackbarHostState = snackbarHostState,
            scope = scope,
            patientViewModel = patientViewModel,
            symptomViewModel = symptomViewModel
        )
        SymptomHistoryScreen(
            navController = navController,
            patientViewModel = patientViewModel,
            symptomViewModel = symptomViewModel
        )
    }
}

/**
 * Function that displays all UI and functionalities in LogSymptoms Screen.
 * */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogSymptomsScreen(
    snackbarHostState: SnackbarHostState,
    scope: CoroutineScope,
    patientViewModel: PatientViewModel,
    symptomViewModel: SymptomViewModel
) {

    val uiState = symptomViewModel.uiState
    val picker = DateTimePicker()

    // Symptom Category Variables
    var catExpanded by remember { mutableStateOf(false) }
    val catOptions = listOf(
        "Pain",
        "Nausea",
        "Dizziness",
        "Fatigue",
        "Headache",
        "Skin Reaction",
        "Other")

    // Symptom Date Variables
    val mDatePickerDialog = picker.datePicker { selectedDate ->
        symptomViewModel.onDateChange(selectedDate)
    }

    // Symptom Time Variables
    val mTimePickerDialog = picker.timePicker { selectedTime ->
        symptomViewModel.onTimeChange(selectedTime)
    }

    /**
     * Helper function to clear all fields of the form
     * */
    fun clearFields() {
        catExpanded = false
        symptomViewModel.resetForm()
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
    ) {

        // Display screen title
        Text(
            text = "Log Symptom",
            fontSize = 24.sp,
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 25.dp)
        )

        // Symptom Category DropDown List
        // Reference:
        // https://kotlinlang.org/api/compose-multiplatform/material3/androidx.compose.material3/-exposed-dropdown-menu-box.html
        Text(
            text = "Symptom Category *",
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 10.dp)
        )
        ExposedDropdownMenuBox(
            expanded = catExpanded,
            onExpandedChange = { catExpanded = !catExpanded }
        ) {
            TextField(
                value = symptomViewModel.catSelected,
                onValueChange = {},
                readOnly = true,
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(
                        expanded = catExpanded
                    )
                },
                colors = ExposedDropdownMenuDefaults.textFieldColors(),
                supportingText = {
                    if (uiState.catEmpty) {
                        Text(
                            text = "Symptom category is required.",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
            )
            ExposedDropdownMenu(
                expanded = catExpanded,
                onDismissRequest = { catExpanded = false },
            ) {
                catOptions.forEach { option ->
                    DropdownMenuItem(
                        text = {
                            Text(option, color = MaterialTheme.colorScheme.onSurface)
                        },
                        onClick = {
                            symptomViewModel.onCategoryChange(option)
                            catExpanded = false
                        },
                        contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                    )
                }
            }
        }

        // Severity Slider
        // Reference: FIT2081 Week3 Lab: Slider
        Text(
            text = "Severity Rating (1-10) *",
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
        )
        // Flexible Color Change based on Severity Level
        val severityColor = if (!symptomViewModel.severityTouched) {
            Color.Gray
        } else {
            when (symptomViewModel.severityValue.toInt()) {
                in 1..3 -> Color(0xFF32CD32)
                in 4..6 -> Color(0xFFFF8503)
                in 7..10 -> Color(0xFFD30000)
                else -> Color.Gray
            }
        }
        // Flexible Label Change based on Severity Level
        val severityLabel = if (!symptomViewModel.severityTouched) {
            "Not Selected"
        } else {
            when (symptomViewModel.severityValue.toInt()) {
                in 1..3 -> "Mild"
                in 4..6 -> "Moderate"
                in 7..10 -> "Severe"
                else -> "Not Selected"
            }
        }
        Slider(
            value = symptomViewModel.severityValue,
            onValueChange = {
                symptomViewModel.onSeverityChange(it)
            },
            valueRange = 1f..10f,
            colors = SliderDefaults.colors(
                thumbColor = severityColor,
                activeTrackColor = severityColor
            ),
            modifier = Modifier.scale(0.7f)
        )
        Text(
            text = if (!symptomViewModel.severityTouched) {
                "Severity level is not selected"
            } else {
                "Severity Level: ${symptomViewModel.severityValue.toInt()}" +
                        " (${severityLabel})"
            },
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        if (uiState.severityEmpty) {
            Text(
                text = "Severity rating is required",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(start = 16.dp)
            )
        }

        // Date & Time Selector for when the symptoms occur
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Date & Time *",
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold
        )
        Row(
            modifier = Modifier,
            // Spacing between 2 buttons is 16.dp
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(onClick = { mDatePickerDialog.show() }) {
                Text("Select Date")
            }
            Button(onClick = { mTimePickerDialog.show() }) {
                Text("Select Time")
            }
        }
        Text("When did this symptom occur: ${symptomViewModel.date} ${symptomViewModel.time}")
        if (uiState.dateEmpty || uiState.timeEmpty) {
            Text(
                text = "Date & Time is required.",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(start = 16.dp)
            )
        }

        // Optional Additional Notes TextField Area
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Additional Notes",
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 10.dp)
        )
        TextField(
            value = symptomViewModel.notes,
            onValueChange = {
                symptomViewModel.onNotesChange(it)
            },
            label = { Text("Enter additional notes") },
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = "${symptomViewModel.notes.length}/200",
            fontSize = 10.sp,
            modifier = Modifier.align(Alignment.End)
        )

        // Button to save symptoms with valid details
        Button(
            onClick = {

                // Load logged in patient ID
                val loadedPatientID = patientViewModel.loggedInPatientId

                val saveSymptomStatus =
                    symptomViewModel.saveSymptom(
                        loadedPatientID
                    )

                // Show Snackbar upon success
                scope.launch {
                    if(saveSymptomStatus) {
                        snackbarHostState.showSnackbar(
                            "Symptom Saved Successfully"
                        )
                        clearFields()

                    } else {
                        snackbarHostState.showSnackbar(
                            "Please fill in all required fields"
                        )

                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save Symptom")
        }
    }
}

/**
 * Function that displays all UI and functionalities in SymptomHistory Screen.
 * */
@Composable
fun SymptomHistoryScreen(
    navController: NavController,
    patientViewModel: PatientViewModel,
    symptomViewModel: SymptomViewModel
) {

    val loadedPatientID = patientViewModel.loggedInPatientId

    // Symptoms loaded from Medtrack Database (room database)
    val symptoms by symptomViewModel
        .getReversedSymptomsByPatientId(loadedPatientID ?: "")
        .collectAsStateWithLifecycle(emptyList())

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 25.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,

        ) {
            // Display screen title
            Text(
                text = "Symptom History",
                fontSize = 24.sp,
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            // Button to Symptom Trend Screen
            Button(
                onClick = {
                    navController.navigate("symptom trend")
                }
            ) {
                Text("Trends")
            }
        }

        // Scrollable Symptoms History List
        if (symptoms.isNotEmpty()) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                items(symptoms) {symptom ->
                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            // Flexible Color Change based on Severity Level
                            val severityColor = when (symptom.severity) {
                                in 1..3 -> Color(0xFF006400)
                                in 4..6 -> Color(0xFFFF8503)
                                in 7..10 -> Color(0xFF8B0000)
                                else -> Color.Gray
                            }

                            // References: ChatGPT
                            // Used ChatGPT as a reference to handle annotated
                            // strings with different styles
                            Text(
                                text = buildAnnotatedString {
                                    append("${symptom.category} | ${symptom.datetime} | ")

                                    withStyle(style = SpanStyle(color = severityColor)) {
                                        append("Severity: ${symptom.severity}")
                                    }

                                    if (symptom.notes.isNotBlank()) {
                                        append (" | ${symptom.notes}")
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        } else {
            Text(
                text = "No symptoms logged yet.",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}