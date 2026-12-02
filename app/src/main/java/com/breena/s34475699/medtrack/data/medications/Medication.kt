package com.breena.s34475699.medtrack.data.medications

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.breena.s34475699.medtrack.data.patients.Patient

/**
 * Medication Data Class
 *
 * Reference: Stack Overflow
 * https://stackoverflow.com/questions/49414476/using-rooms-foreignkey-as-entity-parameter-in-kotlin
 *
 * Using Stack Overflow to search for ideas in solving foreign key problems
 * in entities.
 * */
@Entity(
    tableName = "medications",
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
data class Medication(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val patientID: String,
    val medName: String,
    val medDosage: String,
    val medFrequency: String,
    val medScheduledTime: String,
    val medType: String,
    val notes: String,
    val medTaken: Boolean = false
)




