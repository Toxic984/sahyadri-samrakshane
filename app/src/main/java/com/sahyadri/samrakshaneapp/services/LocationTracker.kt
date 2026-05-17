package com.sahyadri.samrakshaneapp.services

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.sahyadri.samrakshaneapp.core.model.LocationSnapshot
import kotlinx.coroutines.tasks.await

class LocationTracker(
    private val context: Context
) {
    private val client = LocationServices.getFusedLocationProviderClient(context)

    suspend fun currentLocation(): LocationSnapshot? {
        if (!hasLocationPermission()) return null

        val token = CancellationTokenSource()
        val location = runCatching {
            client.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, token.token).await()
        }.getOrNull() ?: runCatching { client.lastLocation.await() }.getOrNull()

        return location?.let {
            LocationSnapshot(
                latitude = it.latitude,
                longitude = it.longitude,
                accuracyMeters = it.accuracy
            )
        }
    }

    fun hasLocationPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
        return fine == PackageManager.PERMISSION_GRANTED || coarse == PackageManager.PERMISSION_GRANTED
    }
}
