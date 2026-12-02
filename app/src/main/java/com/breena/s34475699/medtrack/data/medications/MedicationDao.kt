package com.breena.s34475699.medtrack.data.medications

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.breena.s34475699.medtrack.data.patients.Patient
import kotlinx.coroutines.flow.Flow

@Dao
interface MedicationDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedication (medication: Medication)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllMedications (allMedications: List<Medication>)

    @Query("DELETE FROM medications WHERE id = :id")
    suspend fun deleteMedicationById(id: Int)

    @Update
    suspend fun updateMedication(medication: Medication)

    /** Get specific Medication by ID */
    @Query("SELECT * FROM medications WHERE id = :id")
    suspend fun getMedicationById(id: String): Medication?

    /** Get all Medications by PatientID */
    @Query("SELECT * FROM medications WHERE patientID = :patientId")
    fun getMedicationsByPatientId (patientId: String): Flow<List<Medication>>

    @Query("SELECT * FROM medications")
    fun getAllMedications(): Flow<List<Medication>>

    @Query("UPDATE medications SET medTaken = false")
    suspend fun resetMedTaken()

    @Query("""SELECT AVG(medCOUNT) FROM (
        SELECT COUNT(*) AS medCount 
        FROM medications GROUP BY patientID)
        """)
    suspend fun getAvgMedicationsByPatients(): Double

}