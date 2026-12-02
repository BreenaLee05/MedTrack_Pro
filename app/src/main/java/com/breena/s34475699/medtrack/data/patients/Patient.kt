package com.breena.s34475699.medtrack.data.patients

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * User Data Class
 * */
@Entity (tableName = "patients")
data class Patient(
    @PrimaryKey
    val patientID: String,
    val phoneNo: String,
    val patientFullName: String,
    val patientPassword: String? = null
)