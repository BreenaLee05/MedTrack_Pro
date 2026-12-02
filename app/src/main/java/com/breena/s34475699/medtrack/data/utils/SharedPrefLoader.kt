package com.breena.s34475699.medtrack.data.utils

import android.content.Context
import androidx.core.content.edit
import com.breena.s34475699.medtrack.data.medications.Medication
import com.breena.s34475699.medtrack.data.patients.Patient
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class SharedPrefLoader(private val context: Context) {

    private val sharedPref =
        context.getSharedPreferences(
            "medtrack_patients_sp",
            Context.MODE_PRIVATE
        )
    val gson = Gson()

    fun getLoggedInPatientId(): String? {
        val loadedPatientID =
            sharedPref.getString("logged_in_patient_id", null)
        return loadedPatientID
    }

    fun clearLoggedInPatientId() {
        sharedPref.edit { remove("logged_in_patient_id") }
    }

    fun saveLoggedInPatientId(patientId: String) {
        sharedPref.edit { putString("logged_in_patient_id", patientId) }
    }

    fun loadAllPatientsFromSP(): List<Patient> {

        val json = sharedPref.getString("users", null)
            ?: return emptyList()

        return try {
            // TypeToken tells Gson the exact type to convert a JSON string back to an object
            val type = object : TypeToken<List<Patient>>() {}.type
            val patientsSP: List<Patient> = gson.fromJson(json, type)
            patientsSP

        } catch (e: Exception) {
            emptyList()
        }
    }

    fun loadAllMedicationsFromSP(): List<Medication> {

        val json = sharedPref.getString("medications", null)
            ?: return emptyList()

        return try {
            // TypeToken tells Gson the exact type to convert a JSON string back to an object
            val type = object : TypeToken<List<Medication>>() {}.type
            val medsSP: List<Medication> = gson.fromJson(json, type)
            medsSP

        } catch (e: Exception) {
            emptyList()
        }
    }


}