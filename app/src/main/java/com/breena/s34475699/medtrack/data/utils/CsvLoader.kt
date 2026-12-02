package com.breena.s34475699.medtrack.data.utils

import android.content.Context
import com.breena.s34475699.medtrack.data.medications.Medication
import com.breena.s34475699.medtrack.data.patients.Patient
import com.breena.s34475699.medtrack.data.symptoms.Symptom
import java.io.BufferedReader
import java.io.InputStreamReader

class CsvLoader(private val context: Context) {

    /**
     * Load all patients from CSV and return Patient objects
     * */
    fun loadAllPatients(fileName: String): List<Patient> {

        val patients = mutableListOf<Patient>()
        val assets = context.assets

        try{
            val inputStream = assets.open(fileName)
            val reader = BufferedReader(InputStreamReader(inputStream))
            reader.useLines { lines ->
                lines.drop(1).forEach { line ->
                    val values = line.split(",")

                    if (values.size >= 4) {
                        patients.add(
                            Patient(
                                patientID = values[0].trim(),
                                phoneNo = values[1].trim(),
                                patientFullName = values[2].trim(),
                                patientPassword = null
                            )
                        )
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return patients
    }

    /**
     * Load all medications from CSV and return Medication objects
     * */
    fun loadAllMedications(fileName: String): List<Medication> {

        val medications = mutableListOf<Medication>()
        val assets = context.assets

        try{
            val inputStream = assets.open(fileName)
            val reader = BufferedReader(InputStreamReader(inputStream))
            reader.useLines { lines ->
                lines.drop(1).forEach { line ->
                    val values = line.split(",")

                    if (values.size >= 7) {
                        val patientId = values[0].trim()
                        val medName = values[1].trim()
                        val dosage = values[2].trim()
                        val frequency = values[3].trim()
                        val scheduledTime = values[4].trim()
                        val type = values[5].trim()
                        val notes = values[6].trim()

                        // Add medication details as a class object into list
                        medications.add(
                            Medication(
                                patientID = patientId,
                                medName = medName,
                                medDosage = dosage,
                                medFrequency = frequency,
                                medScheduledTime = scheduledTime,
                                medType = type,
                                notes = notes,
                                medTaken = false
                            )
                        )
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return medications
    }

    /**
     * Load all symptoms from CSV and return Symptom objects
     * */
    fun loadAllSymptoms(fileName: String): List<Symptom> {

        val symptoms = mutableListOf<Symptom>()
        val assets = context.assets

        try{
            val inputStream = assets.open(fileName)
            val reader = BufferedReader(InputStreamReader(inputStream))
            reader.useLines { lines ->
                lines.drop(1).forEach { line ->
                    val values = line.split(",")

                    if (values.size >= 5) {
                        val patientId = values[0].trim()
                        val category = values[1].trim()
                        val severity = values[2].trim()
                        // Allows commas in notes
                        val notes = values.slice(3 until values.lastIndex)
                            .joinToString(",").trim()
                        val datetime = values.last().trim()

                        // Add medication details as a class object into list
                        symptoms.add(
                            Symptom(
                                patientID = patientId,
                                category = category,
                                severity = severity.toInt(),
                                notes = notes,
                                datetime = datetime,
                            )
                        )
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return symptoms
    }
}