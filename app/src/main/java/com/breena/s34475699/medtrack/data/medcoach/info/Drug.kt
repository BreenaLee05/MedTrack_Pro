package com.breena.s34475699.medtrack.data.medcoach.info

import com.google.gson.annotations.SerializedName

data class DrugResponse(
    val results: List<DrugLabel>
)

data class DrugLabel(
    val purpose: List<String>?,
    val warnings: List<String>?,

    // Reference: Used ChatGPT to understand the use of serializedName
    @SerializedName("dosage_and_administration")
    val dosageAndAdministration: List<String>?
)