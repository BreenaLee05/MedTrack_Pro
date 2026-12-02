package com.breena.s34475699.medtrack.data.medcoach.tips

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.breena.s34475699.medtrack.data.patients.Patient

@Entity(
    tableName = "med_coach_tips",
    foreignKeys = [
        ForeignKey(
            entity = Patient::class,
            parentColumns = ["patientID"],
            childColumns = ["patientID"],
            onDelete = ForeignKey.Companion.CASCADE
        )
    ],
    // Create database index on the patientID column as lookup filters
    indices = [Index(value = ["patientID"])]
)
data class MedCoachTip(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val patientID: String,
    val medCoachTip: String,
    // References: ChatGPT - Recommendation to add timestamp for retrieval and sorting
    val timestamp: Long = System.currentTimeMillis()
)