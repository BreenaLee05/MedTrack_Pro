package com.breena.s34475699.medtrack.data.medcoach.info

import retrofit2.http.GET
import retrofit2.http.Query

interface OpenFdaApiService {

    /**
     * GET endpoint to retrieve all drug-related information
     * from the server
     *
     * Reference: ChatGPT
     * */
    @GET("drug/label.json")
    suspend fun getDrugInfo(
        @Query("search") search: String,
        @Query("limit") limit: Int = 1
    ): DrugResponse
}