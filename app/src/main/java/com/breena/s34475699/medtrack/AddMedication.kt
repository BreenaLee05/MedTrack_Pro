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
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.breena.s34475699.medtrack.data.utils.DateTimePicker
import com.breena.s34475699.medtrack.data.medications.MedicationViewModel
import com.breena.s34475699.medtrack.data.patients.PatientViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch



/**
 * Function that displays all UI and functionalities in AddMedication Screen.
 *
 * OptIn: ExposedDropdownMenuBox is likely to change or be removed in the future.
 * */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMedicationScreen(
    snackbarHostState: SnackbarHostState,
    scope: CoroutineScope,
    innerPadding: PaddingValues,
    patientViewModel: PatientViewModel,
    medicationViewModel: MedicationViewModel
) {

    val uiState = medicationViewModel.uiState
    val picker = DateTimePicker()

    // Medication Frequency Variables
    var freqExpanded by remember { mutableStateOf(false) }
    val freqOptions = listOf(
        "Once daily",
        "Twice daily",
        "Three times daily",
        "As needed")

    // Medication Time Variables
    val mTimePickerDialog = picker.timePicker { selectedTime ->
        medicationViewModel.onTimeChange(selectedTime)
    }

    // Medication Type Variables
    var typeExpanded by remember { mutableStateOf(false) }
    val typeOptions = listOf(
        "Tablet",
        "Capsule",
        "Liquid",
        "Injection",
        "Topical",
        "Other")

    /**
     * Helper function to clear all fields in the form.
     * */
    fun clearFields() {
        freqExpanded = false
        typeExpanded = false
        medicationViewModel.resetForm()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .padding(16.dp),
    ) {
        // Display screen title
        Text(
            text = "Add Medication",
            fontSize = 24.sp,
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 20.dp)
        )

        // Medication Name TextField Area
        Text(
            text = "Medication Name *",
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 10.dp)
        )
        TextField(
            value = medicationViewModel.medName,
            onValueChange = {
                medicationViewModel.onMedNameChange(it)
            },
            label = { Text("Enter medication name") },
            isError = uiState.medNameEmpty,
            supportingText = {
                if (uiState.medNameEmpty) {
                    Text("Medication name is required")
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        // Medication Dosage TextField Area
        Text(
            text = "Dosage *",
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 10.dp)
        )
        TextField(
            value = medicationViewModel.dosage,
            onValueChange = {
                medicationViewModel.onDosageChange(it)
            },
            label = { Text("Enter medication dosage") },
            placeholder = { Text("e.g., 250mg") },
            isError = uiState.dosageEmpty || uiState.dosageError,
            supportingText = {
                when {
                    uiState.dosageEmpty -> Text(
                        text = "Medication dosage is required",
                        color = MaterialTheme.colorScheme.error
                    )
                    uiState.dosageError -> Text(
                        text = "Medication dosage must be followed by a valid unit"
                                + " (e.g., 500mg, 10ml)",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        // Medication frequency DropDown List
        // References:
        // https://kotlinlang.org/api/compose-multiplatform/material3/androidx.compose.material3/-exposed-dropdown-menu-box.html
        Text(
            text = "Frequency *",
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 10.dp)
        )
        ExposedDropdownMenuBox(
            expanded = freqExpanded,
            onExpandedChange = { freqExpanded = !freqExpanded }
        ) {
            TextField(
                value = medicationViewModel.freqSelected,
                onValueChange = {},
                readOnly = true,
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(
                        expanded = freqExpanded
                    )
                },
                colors = ExposedDropdownMenuDefaults.textFieldColors(),
                supportingText = {
                    if (uiState.freqEmpty) {
                        Text(
                            text = "Medication frequency is required",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
            )
            ExposedDropdownMenu(
                expanded = freqExpanded,
                onDismissRequest = { freqExpanded = false },
            ) {
                freqOptions.forEach { option ->
                    DropdownMenuItem(
                        text = {
                            Text(option, color = MaterialTheme.colorScheme.onSurface)
                        },
                        onClick = {
                            freqExpanded = false
                            medicationViewModel.onFrequencyChange(option)
                        },
                        contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                    )
                }
            }
        }

        // Time Picker for time input
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Time *",
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold
        )
        Button(onClick = { mTimePickerDialog.show() }) {
            Text("Select Time")
        }
        Text("Selected time: ${medicationViewModel.time}")
        if (uiState.timeEmpty) {
            Text(
                text = "Time is required",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(start = 16.dp)
            )
        }

        // Medication Type DropDown List
        // Reference:
        // https://kotlinlang.org/api/compose-multiplatform/material3/androidx.compose.material3/-exposed-dropdown-menu-box.html
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Medication Type *",
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 10.dp)
        )
        ExposedDropdownMenuBox(
            expanded = typeExpanded,
            onExpandedChange = { typeExpanded = !typeExpanded }
        ) {
            TextField(
                value = medicationViewModel.typeSelected,
                onValueChange = {},
                readOnly = true,
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(
                        expanded = typeExpanded
                    )
                },
                colors = ExposedDropdownMenuDefaults.textFieldColors(),
                supportingText = {
                    if (uiState.typeEmpty) {
                        Text(
                            text = "Medication type is required",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
            )
            ExposedDropdownMenu(
                expanded = typeExpanded,
                onDismissRequest = { typeExpanded = false },
            ) {
                typeOptions.forEach { option ->
                    DropdownMenuItem(
                        text = {
                            Text(option, color = MaterialTheme.colorScheme.onSurface)
                        },
                        onClick = {
                            typeExpanded = false
                            medicationViewModel.onTypeChange(option)
                        },
                        contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                    )
                }
            }
        }

        // Optional Notes TextField Area
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Notes",
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 10.dp)
        )
        TextField(
            value = medicationViewModel.notes,
            onValueChange = { medicationViewModel.onNotesChange(it) },
            label = { Text("Enter notes") },
            modifier = Modifier.fillMaxWidth()
        )

        // Save and Clear Buttons
        Spacer(modifier = Modifier.height(20.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            // Spacing between 2 buttons is 16.dp
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Button to save medication with valid details
            Button(
                onClick = {
                    val loadedPatientID = patientViewModel.loggedInPatientId
                    val saveMedStatus =
                        medicationViewModel.saveMedication(
                        loadedPatientID
                    )


                    scope.launch {
                        if (saveMedStatus) {
                            snackbarHostState.showSnackbar(
                                "Medication Added Successfully"
                            )
                            clearFields()

                        } else {
                            snackbarHostState.showSnackbar(
                                "Please fill in all required fields"
                            )
                        }
                    }
                },
                // Button width set to half of the screen size
                modifier = Modifier.weight(1f)
            ) {
                Text("Save")
            }

            // Button to clear all fields
            Button(
                onClick = { clearFields() },
                // Button width set to half of the screen size
                modifier = Modifier.weight(1f)
            ) {
                Text("Clear")
            }
        }
    }
}