package com.breena.s34475699.medtrack//package com.breena.s34475699.medtrack

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.breena.s34475699.medtrack.data.medcoach.info.MedCoachViewModel
import com.breena.s34475699.medtrack.data.medcoach.tips.MedCoachTipViewModel
import com.breena.s34475699.medtrack.data.UiState
import com.breena.s34475699.medtrack.data.medications.MedicationViewModel
import com.breena.s34475699.medtrack.data.patients.PatientViewModel
import com.breena.s34475699.medtrack.data.symptoms.SymptomViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlin.collections.emptyList

/**
 * Screen to display APi Drug Information and generated GenAI Medication Tips
 * */
@Composable
fun MedCoachScreen(
    scope: CoroutineScope,
    innerPadding: PaddingValues,
    medCoachViewModel: MedCoachViewModel,
    medicationViewModel: MedicationViewModel,
    patientViewModel: PatientViewModel,
    medCoachTipViewModel: MedCoachTipViewModel,
    symptomViewModel: SymptomViewModel
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
    ) {
        DrugInformation(
            medCoachViewModel = medCoachViewModel,
            medicationViewModel = medicationViewModel,
            patientViewModel = patientViewModel
        )
        GenAIMedicationTips(
            scope = scope,
            medCoachTipViewModel = medCoachTipViewModel,
            patientViewModel = patientViewModel,
            medicationViewModel = medicationViewModel,
            symptomViewModel = symptomViewModel
        )
    }
}

/**
 * Display Drug Information retrieved from API
 * */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DrugInformation(
    medCoachViewModel: MedCoachViewModel,
    medicationViewModel: MedicationViewModel,
    patientViewModel: PatientViewModel
) {

    val searchText = medCoachViewModel.searchText
    val drugInfo = medCoachViewModel.drugInfo
    val isLoading = medCoachViewModel.isLoading
    val networkError = medCoachViewModel.networkError
    val notFound = medCoachViewModel.notFound
    var medSearchExpanded by remember { mutableStateOf(false) }

    val loadedPatientId = patientViewModel.loggedInPatientId ?: return

    // Set medicationsByPatientId and filterMeds according to on change text field input
    LaunchedEffect(loadedPatientId) {
        medicationViewModel.observeMedications(loadedPatientId)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.4f)
            .padding(16.dp),
    ) {

        Spacer(modifier = Modifier.height(15.dp))
        // Display screen title
        Text(
            text = "Drug Information",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 10.dp)
        )

        Row {

            ExposedDropdownMenuBox(
                expanded = medSearchExpanded,
                onExpandedChange = { medSearchExpanded = !medSearchExpanded}
            ) {
                OutlinedTextField(
                    value = medCoachViewModel.searchText,
                    onValueChange = {
                        medSearchExpanded = true
                        medCoachViewModel.onSearchChange(it)
                        medicationViewModel.filterMedSearch(it)
                    },
                    label = { Text("Search medication") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .menuAnchor(MenuAnchorType.PrimaryEditable)
                )
                ExposedDropdownMenu(
                    expanded = medSearchExpanded,
                    onDismissRequest = { medSearchExpanded = false },
                ) {
                    medicationViewModel.filteredMeds.forEach { med ->
                        DropdownMenuItem(
                            text = {
                                Text(med.medName, color = MaterialTheme.colorScheme.onSurface)
                            },
                            onClick = {
                                medSearchExpanded = false
                                medCoachViewModel.searchText = med.medName
                                medicationViewModel.filterMedSearch(med.medName)
                            },
                            contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(5.dp))
            Button(
                onClick = {
                    if (searchText.isNotBlank()) {
                        medCoachViewModel.getDrugInformation(
                            searchText
                        )
                    }
                },
                enabled = searchText.isNotEmpty(),
                modifier = Modifier
                    .align(Alignment.CenterVertically)
            ) {
                Text("Search")
            }

        }

        // Display loading state
        Spacer(modifier = Modifier.height(10.dp))
        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
            return
        }

        // Display network error message
        networkError?.let { message ->
            Text(
                text = message,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.fillMaxWidth()
            )
            return
        }

        // Display medication not found message
        if (notFound) {
            Text(
                text = "No Drug Found",
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Display drug information if exists
        drugInfo?.let { drug ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight(),
                verticalArrangement = Arrangement.spacedBy(12.dp)

            ) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            // Display Purpose of Drug
                            Text(
                                text = "Purpose: ",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = (drug.purpose?.firstOrNull() ?: ""),
                                style = MaterialTheme.typography.bodyMedium
                            )

                            // Display Warnings of Drug
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Warnings: ",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = (drug.warnings?.firstOrNull() ?: ""),
                                style = MaterialTheme.typography.bodyMedium
                            )

                            // Display Dosage and Administration of Drug
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Dosage & Administration: ",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = (drug.dosageAndAdministration?.firstOrNull() ?: ""),
                                style = MaterialTheme.typography.bodyMedium
                            )

                        }
                    }
                }
            }
        }
    }

}

/**
 * Generate and display GenAI Medication Tips
 * */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GenAIMedicationTips(
    scope: CoroutineScope,
    medCoachTipViewModel: MedCoachTipViewModel,
    patientViewModel: PatientViewModel,
    medicationViewModel: MedicationViewModel,
    symptomViewModel: SymptomViewModel
) {
    // Loaded Patient Information from database
    val loadedPatientId = patientViewModel.loggedInPatientId ?: return

    // Load data from database
    val uiState by medCoachTipViewModel.uiState.collectAsState()

    val medications by medicationViewModel
        .getMedicationsByPatientId(loadedPatientId)
        .collectAsStateWithLifecycle(emptyList())

    val symptoms by symptomViewModel
        .getSymptomsByPatientId(loadedPatientId)
        .collectAsStateWithLifecycle(emptyList())

    val tips by medCoachTipViewModel
        .getTipsByPatientId(loadedPatientId)
        .collectAsStateWithLifecycle(emptyList())

    // Prompt and result variables
    val placeHolderPrompt = stringResource(R.string.prompt_placeholder)
    val placeHolderResult = stringResource(R.string.results_placeholder)
    var prompt by rememberSaveable { mutableStateOf(placeHolderPrompt) }
    var result by rememberSaveable { mutableStateOf(placeHolderResult) }

    // History modal
    var showBottomSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .padding(16.dp),
    ) {
        // Display screen title
        Spacer(modifier = Modifier.height(15.dp))
        Text(
            text = "GenAI Medication Tips",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 10.dp)
        )

        Row(
            modifier = Modifier.padding(all = 16.dp)
        ) {
            TextField(
                value = prompt,
                label = { Text("Prompt") },
                onValueChange = { prompt = it },
                modifier = Modifier
                    .weight(0.8f)
                    .padding(end = 16.dp)
                    .align(Alignment.CenterVertically)
            )

            Button(
                onClick = {
                    medCoachTipViewModel.sendPrompt(
                        loadedPatientId,
                        medications,
                        symptoms,
                        prompt)
                },
                // Button is only clickable when then condition is true
                enabled = prompt.isNotEmpty(),
                modifier = Modifier
                    .align(Alignment.CenterVertically)
            ) {
                Text("Go")
            }
        }

        // Conditional UI Rendering based on the current UI State
        if (uiState is UiState.Loading) {
            CircularProgressIndicator(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(bottom = 210.dp))

        } else {
            var textColor = MaterialTheme.colorScheme.onSurface

            if (uiState is UiState.Error) {
                textColor = MaterialTheme.colorScheme.error
                result = (uiState as UiState.Error).errorMessage

            } else if (uiState is UiState.Success){
                textColor = MaterialTheme.colorScheme.onSurface
                result = (uiState as UiState.Success).outputText
            }

            // Create a scroll state for the text display area
            val scrollState = rememberScrollState()

            Text(
                text = result,
                textAlign = TextAlign.Start,
                color = textColor,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(16.dp)
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
            )
        }

        Button(
            onClick = {
                showBottomSheet = true

            },
            modifier = Modifier.align(Alignment.End)
        ) {
            Text("Show All Tips")
        }

        /**
         * References:
         * Kotlin Programming Language: Lookup about Modal and referred to the given code
         * https://kotlinlang.org/api/compose-multiplatform/material3/androidx.compose.material3/-modal-bottom-sheet.html
         * */
        if (showBottomSheet) {
            ModalBottomSheet(
                onDismissRequest = { showBottomSheet = false },
                sheetState = sheetState
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text(
                            text = "Med Coach Tips",
                            style = MaterialTheme.typography.headlineSmall
                        )
                    }

                    // Create a card for each tip
                    items(tips) {tip ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp)
                                    .verticalScroll(rememberScrollState())
                            ) {
                                Text(
                                    text = tip.medCoachTip,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }

                    item {
                        Button(
                            onClick = {
                                scope.launch {
                                    sheetState.hide()
                                }.invokeOnCompletion {
                                    if (!sheetState.isVisible) {
                                        showBottomSheet = false
                                    }
                                }
                            },
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text("Close")
                        }
                    }
                }
            }
        }
    }
}