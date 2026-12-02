package com.breena.s34475699.medtrack.data.medcoach

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.breena.s34475699.medtrack.data.medcoach.info.DrugLabel
import com.breena.s34475699.medtrack.data.medcoach.info.OpenFdaApiService
import com.breena.s34475699.medtrack.data.medcoach.tips.MedCoachTip
import com.breena.s34475699.medtrack.data.medcoach.tips.MedCoachTipDao
import kotlinx.coroutines.flow.Flow

class MedCoachRepository(
    private val medCoachTipDao: MedCoachTipDao,
    private val apiService: OpenFdaApiService,
    private val applicationContext: Context
) {

    suspend fun getDrugInformation(drugName: String): DrugLabel? {
        return try {
            val response = apiService.getDrugInfo(
                search = """openfda.brand_name:"$drugName"""",
                limit = 1
            )
            response.results.firstOrNull()
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun saveTip(tip: MedCoachTip) {
        medCoachTipDao.insertTip(tip)
    }

    fun getTipsByPatientId (patientId: String): Flow<List<MedCoachTip>> {
        return medCoachTipDao.getTipsByPatientId(patientId)
    }

    /**
     * Reference: Ed Lesson: FIT2081 Week9 Lab - Twitter
     *
     * Checks if the device has an active internet connection.
     *
     * Implementation details:
     * - Obtains the ConnectivityManager system service
     * - Queries for active network capabilities
     * - Checks if Wi-Fi, cellular, or ethernet transport is available
     *
     * @return true if the device is connected to the internet, false otherwise
     */
    fun isNetworkAvailable(): Boolean {
        // Get the ConnectivityManager system service
        val connectivityManager = applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        // Check if the device has an active network
        val network = connectivityManager.activeNetwork ?: return false
        // Get the network capabilities for the active network
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
        // Check if the network has any of the following transports:
        return capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
    }



}