package com.breena.s34475699.medtrack.data

import android.content.Context
import com.breena.s34475699.medtrack.data.medications.Medication
import com.breena.s34475699.medtrack.data.medications.MedicationDao
import com.breena.s34475699.medtrack.data.patients.Patient
import com.breena.s34475699.medtrack.data.patients.PatientDao
import com.breena.s34475699.medtrack.data.symptoms.Symptom
import com.breena.s34475699.medtrack.data.symptoms.SymptomDao
import com.breena.s34475699.medtrack.data.symptoms.SymptomTrend
import kotlinx.coroutines.flow.Flow

class MedTrackRepository(
    // Accessing database via DAO
    private val patientDao: PatientDao,
    private val medicationDao: MedicationDao,
    private val symptomDao: SymptomDao,
    private val applicationContext: Context
) {

    /** PATIENT REPOSITORY */

    suspend fun insertPatient (patient: Patient) {
        patientDao.insertPatient(patient)
    }

    suspend fun insertAllPatients (patients: List<Patient>) {
        patientDao.insertAllPatients(patients)
    }

    suspend fun getPatientById (patientId: String): Patient? {
        return patientDao.getPatientById(patientId)
    }

    suspend fun getAllPatientIDs(): List<String> {
        return patientDao.getAllPatientIDs()
    }

    suspend fun getPatientName (patientId: String): String? {
        return patientDao.getPatientName(patientId)
    }

    suspend fun getPatientPhone (patientId: String): String? {
        return patientDao.getPatientPhone(patientId)
    }

    suspend fun isPhoneExists (phone: String): Boolean {
        return patientDao.isPhoneExists(phone)
    }

    suspend fun updatePassword(patientId: String, newPassword: String) {
        return patientDao.updatePassword(patientId, newPassword)
    }

    /** MEDICATION REPOSITORY */

    suspend fun insertMedication (medication: Medication) {
        medicationDao.insertMedication (medication)
    }

    suspend fun insertAllMedications (medications: List<Medication>) {
        medicationDao.insertAllMedications(medications)
    }

    suspend fun updateMedication (medication: Medication) {
        medicationDao.updateMedication(medication)
    }

    fun getMedicationsByPatientId (patientId: String): Flow<List<Medication>> {
        return medicationDao.getMedicationsByPatientId(patientId)
    }

    suspend fun resetMedTaken() {
        medicationDao.resetMedTaken()
    }

    /** SYMPTOM REPOSITORY */

    suspend fun insertSymptom (symptom: Symptom) {
        symptomDao.insertSymptom(symptom)
    }

    suspend fun insertAllSymptoms (symptoms: List<Symptom>) {
        symptomDao.insertAllSymptoms(symptoms)
    }

    fun getSymptomsByPatientId (patientId: String): Flow<List<Symptom>> {
        return symptomDao.getSymptomsByPatientId(patientId)
    }

    fun getReversedSymptomsByPatientId (patientId: String): Flow<List<Symptom>> {
        return symptomDao.getReversedSymptomsByPatientId(patientId)
    }

    /** CLINICIAN REPOSITORY */
    suspend fun getAllPatientsCount(): Int {
        return patientDao.getAllPatientsCount()
    }

    suspend fun getAvgMedicationsByPatients(): Double {
        return medicationDao.getAvgMedicationsByPatients()
    }

    suspend fun getMostCommonSymptom(): String? {
        return symptomDao.getMostCommonSymptom()
    }

    suspend fun getAvgSeverity(): Double {
        return symptomDao.getAvgSeverity()
    }

    /** SYMPTOM TREND */
    suspend fun getSymptomCategoriesByPatientId(patientId: String): List<String> {
        return symptomDao.getSymptomCategoriesByPatientId(patientId)
    }

    suspend fun getSymptomTrend(patientId: String, symptomCat: String): List<SymptomTrend> {
        return symptomDao.getSymptomTrend(patientId, symptomCat)
    }

    /** Import Data From CSV */
    suspend fun importDataFromCSV(
        patients: List<Patient>,
        medications: List<Medication>,
        symptoms: List<Symptom>
    ) {
        insertAllPatients(patients)
        insertAllMedications(medications)
        insertAllSymptoms(symptoms)
    }

    /** Import Data From Shared Preferences */
    suspend fun importDataFromSP(
        patientsSP: List<Patient>,
        medicationsSP: List<Medication>
    ) {
        insertAllPatients(patientsSP)
        insertAllMedications(medicationsSP)
    }
}


