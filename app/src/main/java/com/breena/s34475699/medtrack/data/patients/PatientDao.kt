package com.breena.s34475699.medtrack.data.patients

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PatientDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPatient (patient: Patient)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllPatients (allPatients: List<Patient>)

    @Delete
    suspend fun deletePatient(patient: Patient)


    /** References: ChatGPT
     * Used ChatGPT to learn about how queries are used and written.
     * */
    @Query("""SELECT * FROM patients 
        WHERE patientID = :patientId""")
    suspend fun getPatientById (patientId: String): Patient?

    @Query("SELECT * FROM patients")
    fun getAllPatients(): Flow<List<Patient>>

    @Query("SELECT patientID FROM patients")
    suspend fun getAllPatientIDs(): List<String>

    @Query("""SELECT * FROM patients 
        WHERE phoneNo = :phone
        AND patientPassword = :password""")
    suspend fun loginPatient (phone: String, password: String): Patient?

    @Query("""SELECT * FROM patients 
        WHERE phoneNo = :phone LIMIT 1
    """)
    suspend fun getPatientByPhone(phone: String): Patient?

    @Query("""SELECT patientFullName FROM patients 
        WHERE patientID = :patientId""")
    suspend fun getPatientName (patientId: String): String?

    @Query("""SELECT phoneNo FROM patients 
        WHERE patientID = :patientId""")
    suspend fun getPatientPhone (patientId: String): String?

    // Reference: ChatGPT for the Query to find isPhoneExists
    @Query("""SELECT EXISTS(SELECT 1 FROM patients 
        WHERE phoneNo = :phone)""")
    suspend fun isPhoneExists(phone: String): Boolean

    @Query("""UPDATE patients 
        SET patientPassword = :newPassword
        WHERE patientID = :patientId""")
    suspend fun updatePassword(patientId: String, newPassword: String)

    @Query("SELECT COUNT(*) FROM patients")
    suspend fun getAllPatientsCount(): Int
}