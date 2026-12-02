package com.breena.s34475699.medtrack.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.breena.s34475699.medtrack.data.medcoach.tips.MedCoachTip
import com.breena.s34475699.medtrack.data.medcoach.tips.MedCoachTipDao
import com.breena.s34475699.medtrack.data.medications.Medication
import com.breena.s34475699.medtrack.data.medications.MedicationDao
import com.breena.s34475699.medtrack.data.patients.Patient
import com.breena.s34475699.medtrack.data.patients.PatientDao
import com.breena.s34475699.medtrack.data.symptoms.Symptom
import com.breena.s34475699.medtrack.data.symptoms.SymptomDao


/**
 * Reference: ChatGPT
 * Used ChatGPT to resolve context issue, context.applicationContext is added
 * in getDatabase function
 * */
//@Database(
//    entities = [Patient::class, Medication::class, Symptom::class],
//    version = 1,
//    exportSchema = false)
@Database(
    entities = [
        Patient::class,
        Medication::class,
        Symptom::class,
        MedCoachTip::class
    ],
    version = 2,
    exportSchema = false)
abstract class MedTrackDatabase: RoomDatabase() {

    abstract fun patientDao(): PatientDao
    abstract fun medicationDao(): MedicationDao
    abstract fun symptomDao(): SymptomDao
    abstract fun medCoachTipDao(): MedCoachTipDao


    companion object {
        @Volatile
        private var Instance: MedTrackDatabase? = null

        fun getDatabase(context: Context): MedTrackDatabase {
            return Instance?:
                synchronized(this) {
                    Room.databaseBuilder(
                        context.applicationContext,
                        MedTrackDatabase::class.java,
                        "medtrack_database"
                    )
                        .addMigrations(MIGRATION_1_2)
                        .build()
                        .also { Instance = it }
            }
        }
    }
}

/**
 * References:
 * 1. https://developer.android.com/training/data-storage/room/migrating-db-versions
 * 2. ChatGPT: Used ChatGPT to refer on how to do migration correctly, while dealing
 * with data loss from the database.
 * */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """CREATE TABLE IF NOT EXISTS med_coach_tips (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                patientID TEXT NOT NULL,
                medCoachTip TEXT NOT NULL,
                timestamp INTEGER NOT NULL
            )
            """.trimIndent()
        )
    }
}