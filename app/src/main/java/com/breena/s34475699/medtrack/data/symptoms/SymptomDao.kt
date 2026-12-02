package com.breena.s34475699.medtrack.data.symptoms

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.breena.s34475699.medtrack.data.medications.Medication
import kotlinx.coroutines.flow.Flow

@Dao
interface SymptomDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSymptom (symptom: Symptom)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllSymptoms (allSymptoms: List<Symptom>)

    @Delete
    suspend fun deleteSymptom(symptom: Symptom)

    /** Get specific Symptom by ID */
    @Query("SELECT * FROM symptoms WHERE id = :id")
    suspend fun getSymptomById(id: String): Symptom?

    /** Get all Symptoms by PatientID */
    @Query("SELECT * FROM symptoms WHERE patientID = :patientId")
    fun getSymptomsByPatientId (patientId: String): Flow<List<Symptom>>

    @Query("""SELECT * FROM symptoms 
        WHERE patientID = :patientId
        ORDER BY datetime DESC""")
    fun getReversedSymptomsByPatientId (patientId: String): Flow<List<Symptom>>

    @Query("SELECT * FROM symptoms")
    fun getAllSymptoms(): Flow<List<Symptom>>

    @Query("""SELECT category 
        FROM symptoms 
        GROUP BY category
        ORDER BY COUNT(category) DESC, category ASC
        LIMIT 1""")
    suspend fun getMostCommonSymptom(): String?


    @Query("SELECT AVG(severity) FROM symptoms")
    suspend fun getAvgSeverity(): Double


    /** SYMPTOM TREND */

    @Query("""SELECT DISTINCT category
        FROM symptoms
        WHERE patientID = :patientId
    """)
    suspend fun getSymptomCategoriesByPatientId(patientId: String): List<String>


    @Query("""SELECT datetime, AVG(severity) as avgSeverity
        FROM symptoms
        WHERE patientID = :patientId
        AND category = :symptomCat
        GROUP BY datetime
        ORDER BY datetime
    """)
    suspend fun getSymptomTrend(patientId: String, symptomCat: String): List<SymptomTrend>





}