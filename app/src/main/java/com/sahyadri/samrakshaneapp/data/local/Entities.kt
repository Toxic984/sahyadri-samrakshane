package com.sahyadri.samrakshaneapp.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.sahyadri.samrakshaneapp.core.model.AlertStatus
import com.sahyadri.samrakshaneapp.core.model.AlertType
import com.sahyadri.samrakshaneapp.core.model.SyncState
import com.sahyadri.samrakshaneapp.core.model.UiLanguage
import com.sahyadri.samrakshaneapp.core.model.UserRole
import java.util.UUID

@Entity(
    tableName = "alerts",
    indices = [
        Index("offline"),
        Index("status"),
        Index("timestamp"),
        Index("syncState")
    ]
)
data class ReportEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val type: AlertType,
    val status: AlertStatus = AlertStatus.REPORTED,
    val userId: String,
    val userName: String,
    val timestamp: Long = System.currentTimeMillis(),
    val latitude: Double,
    val longitude: Double,
    val accuracyMeters: Float,
    val photoUri: String?,
    val remotePhotoUrl: String? = null,
    val notes: String = "",
    val offline: Boolean = true,
    val syncState: SyncState = SyncState.PENDING_SYNC
)

@Entity(
    tableName = "users",
    indices = [
        Index("phoneNumber"),
        Index("role"),
        Index("isActive")
    ]
)
data class UserEntity(
    @PrimaryKey val phoneNumber: String,
    val role: UserRole,
    val name: String,
    val photoUrl: String? = null,
    val autoSync: Boolean = true,
    val language: UiLanguage = UiLanguage.ENGLISH,
    val isActive: Boolean = true
)

@Entity(
    tableName = "feedback",
    indices = [
        Index("userId"),
        Index("timestamp")
    ]
)
data class FeedbackEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val userId: String,
    val userName: String,
    val content: String,
    val rating: Int,
    val timestamp: Long = System.currentTimeMillis()
)
