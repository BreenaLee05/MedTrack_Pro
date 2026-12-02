package com.breena.s34475699.medtrack

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.edit
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.breena.s34475699.medtrack.ui.theme._34475699Breena_LeeA1MedTrackAppTheme
import androidx.core.net.toUri
import androidx.lifecycle.ViewModelProvider
import com.breena.s34475699.medtrack.data.clinician.ClinicianViewModel
import com.breena.s34475699.medtrack.data.utils.CsvLoader
import com.breena.s34475699.medtrack.data.MedTrackDatabase
import com.breena.s34475699.medtrack.data.MedTrackRepository
import com.breena.s34475699.medtrack.data.utils.SharedPrefLoader
import com.breena.s34475699.medtrack.data.medcoach.MedCoachRepository
import com.breena.s34475699.medtrack.data.medcoach.info.MedCoachViewModel
import com.breena.s34475699.medtrack.data.medcoach.info.RetrofitClient
import com.breena.s34475699.medtrack.data.medcoach.tips.MedCoachTipViewModel
import com.breena.s34475699.medtrack.data.medications.MedicationViewModel
import com.breena.s34475699.medtrack.data.patients.PatientViewModel
import com.breena.s34475699.medtrack.data.symptoms.SymptomTrendViewModel
import com.breena.s34475699.medtrack.data.symptoms.SymptomViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        /** Reference: ChatGPT
         * Used ChatGPT to get insights on how to complete the detection
         * of first launch.
         * */
        val seedPref = getSharedPreferences("seed_pref", MODE_PRIVATE)
        val isSeeded = seedPref.getBoolean("db_seeded", false)
        val isSpMigrated = seedPref.getBoolean("db_sp_migrated", false)

        /** Database */
        val database = MedTrackDatabase.getDatabase(this)

        /** Repositories */
        val repository = MedTrackRepository(
            database.patientDao(),
            database.medicationDao(),
            database.symptomDao(),
            applicationContext
        )
        val medCoachRepository = MedCoachRepository(
            database.medCoachTipDao(),
            RetrofitClient.apiService,
            applicationContext
        )

        /** CSV and Shared Preferences Loader */
        val csvLoader = CsvLoader(this)
        val spLoader = SharedPrefLoader(this)

        /** View Models */
        val patientViewModel = ViewModelProvider(
            this, PatientViewModel.PatientViewModelFactory(
                repository, spLoader)) [PatientViewModel::class.java]

        val medicationViewModel = ViewModelProvider(
            this, MedicationViewModel.MedicationViewModelFactory(
                repository)) [MedicationViewModel::class.java]

        val symptomViewModel = ViewModelProvider(
            this, SymptomViewModel.SymptomViewModelFactory(
                repository)) [SymptomViewModel::class.java]

        val medCoachViewModel = ViewModelProvider(
            this, MedCoachViewModel.MedCoachViewModelFactory(
                medCoachRepository)) [MedCoachViewModel::class.java]

        val medCoachTipViewModel = MedCoachTipViewModel(medCoachRepository)

        val clinicianViewModel = ViewModelProvider(
            this, ClinicianViewModel.ClinicianViewModelFactory(
                repository)) [ClinicianViewModel::class.java]

        val symptomTrendViewModel = ViewModelProvider(
            this, SymptomTrendViewModel.SymptomTrendViewModelFactory(
                repository)) [SymptomTrendViewModel::class.java]

        // Load session to set logged in patient ID
        patientViewModel.loadSession()

        setContent {
            _34475699Breena_LeeA1MedTrackAppTheme {
                val navController: NavHostController = rememberNavController()
                var ready by remember { mutableStateOf(false) }

                LaunchedEffect(Unit) {
                    withContext(Dispatchers.IO) {
                        // Import Data from CSV
                        if (!isSeeded) {
                            repository.importDataFromCSV(
                                csvLoader.loadAllPatients("patients.csv"),
                                csvLoader.loadAllMedications("medications.csv"),
                                csvLoader.loadAllSymptoms("symptoms.csv")
                            )
                            // Mark seeded after successful CSV data insertion
                            seedPref.edit { putBoolean("db_seeded", true) }
                        }

                        // Import Data from Shared Preferences
                        if (!isSpMigrated) {
                            repository.importDataFromSP(
                                spLoader.loadAllPatientsFromSP(),
                                spLoader.loadAllMedicationsFromSP()
                            )
                            // Mark seeded after successful SP data insertion
                            seedPref.edit { putBoolean("db_sp_migrated", true) }
                        }
                    }
                    ready = true
                }

                // Display when data is still in loading
                if (!ready) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Loading...")
                    }

                } else {
                    val loggedInPatientID = patientViewModel.loggedInPatientId
                    val startDestination = remember {
                        if (loggedInPatientID != null) {
                            "home"
                        } else {
                            "welcome"
                        }
                    }

                    MyNavHost(
                        navController = navController,
                        startDestination = startDestination,
                        patientViewModel = patientViewModel,
                        medicationViewModel = medicationViewModel,
                        symptomViewModel = symptomViewModel,
                        medCoachViewModel = medCoachViewModel,
                        medCoachTipViewModel = medCoachTipViewModel,
                        clinicianViewModel = clinicianViewModel,
                        symptomTrendViewModel = symptomTrendViewModel
                    )

                }
            }
        }
    }
}

/**
 * Nav Host Controller for Navigation between screens.
 * */
@Composable
fun MyNavHost(
    navController: NavHostController,
    startDestination: String,
    patientViewModel: PatientViewModel,
    medicationViewModel: MedicationViewModel,
    symptomViewModel: SymptomViewModel,
    medCoachViewModel: MedCoachViewModel,
    medCoachTipViewModel: MedCoachTipViewModel,
    clinicianViewModel: ClinicianViewModel,
    symptomTrendViewModel: SymptomTrendViewModel
) {
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    // Reference: ChatGPT
    // Looking for solutions to handle bottom bar in specific screens
    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStackEntry?.destination?.route

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            if (currentRoute in listOf(
                "home",
                "add medications",
                "symptoms",
                "settings",
                "med coach",
                "clinician dashboard",
                "symptom trend"
            )) {
                NavigationBottomBar(navController)
            }
        }
    ) { innerPadding ->

        NavHost(
            navController = navController,
            startDestination = startDestination
        ) {
            composable("welcome") {
                WelcomeScreen(navController)
            }
            composable("first time login") {
                FirstTimeLoginPage(
                    navController,
                    snackbarHostState,
                    scope,
                    patientViewModel
                )
            }
            // Reference: Used ChatGPT to solve the issue of another screen referring
            // to the patientId variable in previous screen
            composable("set password/{patientId}") {
                val patientId = it.arguments?.getString("patientId")
                SetPasswordPage(
                    navController,
                    snackbarHostState,
                    scope,
                    patientViewModel,
                    patientId = patientId
                )
            }
            composable("login") {
                LoginPage(
                    navController,
                    scope,
                    patientViewModel)
            }
            composable("signup") {
                SignUpPage(
                    navController,
                    snackbarHostState,
                    scope,
                    patientViewModel)
            }
            composable("home") {
                HomePage(
                    navController,
                    innerPadding,
                    patientViewModel,
                    medicationViewModel
                )
            }
            composable("add medications") {
                AddMedicationScreen(
                    snackbarHostState,
                    scope,
                    innerPadding,
                    patientViewModel,
                    medicationViewModel)
            }
            composable("symptoms") {
                SymptomsPage(
                    navController,
                    snackbarHostState,
                    scope,
                    innerPadding,
                    patientViewModel,
                    symptomViewModel)
            }
            composable("symptom trend") {
                SymptomTrendScreen(
                    innerPadding,
                    patientViewModel,
                    symptomTrendViewModel
                )
            }
            composable("settings") {
                SettingsPage(
                    navController,
                    patientViewModel
                )
            }
            composable("clinician login") {
                ClinicianLoginScreen(
                    navController
                )
            }
            composable("clinician dashboard") {
                ClinicianDashboardScreen(
                    innerPadding,
                    clinicianViewModel
                )
            }
            composable("med coach") {
                MedCoachScreen(
                    scope,
                    innerPadding,
                    medCoachViewModel,
                    medicationViewModel,
                    patientViewModel,
                    medCoachTipViewModel,
                    symptomViewModel
                )
            }
        }
    }
}


/**
 * Bottom bar to navigate to HomeScreen and Symptoms screen.
 * */
@Composable
fun NavigationBottomBar(navController: NavController) {

    BottomAppBar(
        modifier = Modifier
                    .height(80.dp)
                    .fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Home IconButton
            IconButton(onClick = {
                navController.navigate("home") {
                    popUpTo("home") { inclusive = true }
                }
            }) {
                Icon(Icons.Filled.Home,
                    contentDescription = "Home Icon")
            }

            // Symptoms Button
            Button(
                onClick = {
                navController.navigate("symptoms")
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    contentColor = Color.Black
                )
            ) {
                Text("Symptoms")
            }

            // MedCoach Button
            Button(
                onClick = {
                    navController.navigate("med coach")
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    contentColor = Color.Black
                )
            ) {
                Text("MedCoach")
            }

            IconButton(onClick = {
                navController.navigate("settings")
            }) {
                Icon(Icons.Filled.Settings,
                    contentDescription = "Settings Icon")
            }
        }

    }
}

/**
 * Function that displays all UI and functionalities in Welcome Screen.
 * */
@Composable
fun WelcomeScreen(navController: NavController) {

    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center

    ) {
        // MedTrack Logo & MedTrack Name
        // Image Reference: https://thehealthtech.org/company/medtrack/
        Image(
            painterResource(id = R.drawable.medtrack),
            contentDescription = "MedTrack Logo",
            modifier = Modifier
                .width(300.dp)
                .height(150.dp)
        )
        Text(
            text = "MedTrack",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Health Disclaimer Text
        Text(
            text = "This app is for tracking purposes only and does not replace " +
                    "professional medical advice.",
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 30.dp),
        )

        // Link to navigate to Monash Health Clinic Website
        Spacer(modifier = Modifier.height(30.dp))
        TextButton(
            onClick = {
                val intent = Intent(
                    Intent.ACTION_VIEW,
                    "https://www.monashhealth.org/".toUri())
                context.startActivity(intent)
            }
        ) {
            Text(
                text = "Visit Monash Health Clinic",
                fontSize = 25.sp
            )
        }

        // Login Button
        Spacer(modifier = Modifier.height(60.dp))
        Button(
            onClick = {
                navController.navigate("login")
            },
            modifier = Modifier.width(120.dp)
        ) {
            Text("Login")
        }

        // Sign Up Button
        Button(
            onClick = {
                navController.navigate("signup")
            },
            modifier = Modifier.width(120.dp)
        ) {
            Text("Sign Up")
        }

        // First Time Login Button
        Spacer(modifier = Modifier.height(20.dp))
        Button(
            onClick = {
                navController.navigate("first time login")
            }
        ) {
            Text("Claim Account")
        }

        // Display Name and Student ID
        Spacer(modifier = Modifier.height(80.dp))
        Text(
            text = "Breena Lee (34475699)",
            fontSize = 16.sp,
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}