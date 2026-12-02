package com.breena.s34475699.medtrack.data.symptoms

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.breena.s34475699.medtrack.data.patients.Patient

/**
 * Symptom Data Class
 * */
@Entity(
    tableName = "symptoms",
    foreignKeys = [
        ForeignKey(
            entity = Patient::class,
            parentColumns = ["patientID"],
            childColumns = ["patientID"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    // Create database index on the patientID column as lookup filters
    indices = [Index(value = ["patientID"])]
)
data class Symptom(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val patientID: String,
    val category: String,
    val severity: Int,
    val notes: String,
    val datetime: String,
)