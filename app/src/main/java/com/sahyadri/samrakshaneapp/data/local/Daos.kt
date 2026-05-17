package com.sahyadri.samrakshaneapp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.sahyadri.samrakshaneapp.core.model.AlertStatus
import com.sahyadri.samrakshaneapp.core.model.SyncState
import com.sahyadri.samrakshaneapp.core.model.UiLanguage
import kotlinx.coroutines.flow.Flow

@Dao
interface ReportDao {
    @Query("SELECT * FROM alerts ORDER BY timestamp DESC")
    fun observeReports(): Flow<List<ReportEntity>>

    @Query("SELECT * FROM alerts WHERE id = :id LIMIT 1")
    fun observeReport(id: String): Flow<ReportEntity?>

    @Query("SELECT * FROM alerts WHERE syncState != 'SYNCED' ORDER BY timestamp DESC")
    fun observePendingReports(): Flow<List<ReportEntity>>

    @Query("SELECT * FROM alerts WHERE syncState = 'SYNCED' ORDER BY timestamp DESC")
    fun observeSyncedReports(): Flow<List<ReportEntity>>

    @Query("SELECT * FROM alerts WHERE syncState = 'PENDING_SYNC' OR syncState = 'SYNC_FAILED' ORDER BY timestamp ASC")
    suspend fun pendingForSync(): List<ReportEntity>

    @Query("SELECT COUNT(*) FROM alerts")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(report: ReportEntity)

    @Update
    suspend fun update(report: ReportEntity)

    @Query("UPDATE alerts SET status = :status, syncState = 'PENDING_SYNC', offline = 1 WHERE id = :id")
    suspend fun updateStatus(id: String, status: AlertStatus)

    @Query("UPDATE alerts SET syncState = :syncState, offline = :offline, remotePhotoUrl = :remotePhotoUrl WHERE id = :id")
    suspend fun updateSyncState(
        id: String,
        syncState: SyncState,
        offline: Boolean,
        remotePhotoUrl: String?
    )
}

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE isActive = 1 LIMIT 1")
    fun observeActiveUser(): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE isActive = 1 LIMIT 1")
    suspend fun activeUser(): UserEntity?

    @Query("UPDATE users SET isActive = 0")
    suspend fun clearActiveUsers()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(user: UserEntity)

    @Query("UPDATE users SET name = :name WHERE phoneNumber = :phone")
    suspend fun updateName(phone: String, name: String)

    @Query("UPDATE users SET phoneNumber = :newPhone WHERE phoneNumber = :oldPhone")
    suspend fun updatePhoneNumber(oldPhone: String, newPhone: String)

    @Query("UPDATE users SET photoUrl = :photoUrl WHERE phoneNumber = :phone")
    suspend fun updatePhoto(phone: String, photoUrl: String?)

    @Query("UPDATE users SET autoSync = :autoSync WHERE phoneNumber = :phone")
    suspend fun updateAutoSync(phone: String, autoSync: Boolean)

    @Query("UPDATE users SET language = :language WHERE phoneNumber = :phone")
    suspend fun updateLanguage(phone: String, language: UiLanguage)
}

@Dao
interface FeedbackDao {
    @Query("SELECT * FROM feedback ORDER BY timestamp DESC")
    fun observeFeedback(): Flow<List<FeedbackEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(feedback: FeedbackEntity)
}
