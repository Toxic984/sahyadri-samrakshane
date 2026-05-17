package com.sahyadri.samrakshaneapp.core.model

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID

enum class UserRole {
    CITIZEN,
    OFFICER
}

enum class UiLanguage(val code: String) {
    ENGLISH("en"),
    KANNADA("kn"),
    HINDI("hi")
}

enum class AlertType {
    FIRE,
    LANDSLIDE,
    ILLEGAL_LOGGING,
    WILDLIFE
}

enum class AlertStatus {
    REPORTED,
    VERIFIED,
    DISPATCHED
}

enum class SyncState {
    PENDING_SYNC,
    SYNCED,
    SYNC_FAILED
}

data class LocationSnapshot(
    val latitude: Double,
    val longitude: Double,
    val accuracyMeters: Float,
    val capturedAt: Long = System.currentTimeMillis()
) {
    val coordinateText: String
        get() = "${"%.6f".format(Locale.US, latitude)}, ${"%.6f".format(Locale.US, longitude)}"
}

data class ReportDraft(
    val type: AlertType,
    val notes: String,
    val photoUri: String?,
    val location: LocationSnapshot,
    val userId: String,
    val userName: String
)

data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val fromUser: Boolean,
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class ProfileCrop(
    val zoom: Float = 1.15f,
    val offsetX: Float = 0f,
    val offsetY: Float = 0f
)

fun Long.formatShortTime(): String {
    val formatter = DateTimeFormatter.ofPattern("dd MMM, h:mm a", Locale.getDefault())
    return Instant.ofEpochMilli(this).atZone(ZoneId.systemDefault()).format(formatter)
}
