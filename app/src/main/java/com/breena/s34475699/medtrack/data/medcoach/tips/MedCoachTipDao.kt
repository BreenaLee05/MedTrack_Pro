package com.breena.s34475699.medtrack.data.medcoach.tips

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MedCoachTipDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTip(tip: MedCoachTip)

    @Query("""SELECT * FROM med_coach_tips 
        WHERE patientID = :patientId
        ORDER BY timestamp DESC""")
    fun getTipsByPatientId(patientId: String): Flow<List<MedCoachTip>>
}