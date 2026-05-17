package com.sahyadri.samrakshaneapp.data.repository

import android.content.Context
import android.net.Uri
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.Constraints
import androidx.work.WorkManager
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import com.sahyadri.samrakshaneapp.core.model.AlertStatus
import com.sahyadri.samrakshaneapp.core.model.ReportDraft
import com.sahyadri.samrakshaneapp.core.model.SyncState
import com.sahyadri.samrakshaneapp.data.local.ReportDao
import com.sahyadri.samrakshaneapp.data.local.ReportEntity
import com.sahyadri.samrakshaneapp.data.sync.SyncWorker
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await

data class SyncSummary(
    val attempted: Int,
    val synced: Int,
    val failed: Int
)

class ReportRepository(
    private val context: Context,
    private val reportDao: ReportDao,
    private val firestore: FirebaseFirestore?,
    private val storage: FirebaseStorage?
) {
    val reports: Flow<List<ReportEntity>> = reportDao.observeReports()
    val pendingReports: Flow<List<ReportEntity>> = reportDao.observePendingReports()
    val syncedReports: Flow<List<ReportEntity>> = reportDao.observeSyncedReports()

    fun observeReport(id: String): Flow<ReportEntity?> = reportDao.observeReport(id)

    suspend fun createReport(draft: ReportDraft): ReportEntity {
        val entity = ReportEntity(
            type = draft.type,
            userId = draft.userId,
            userName = draft.userName,
            latitude = draft.location.latitude,
            longitude = draft.location.longitude,
            accuracyMeters = draft.location.accuracyMeters,
            photoUri = draft.photoUri,
            notes = draft.notes
        )
        reportDao.upsert(entity)
        enqueueSync(context)
        return entity
    }

    suspend fun retry(report: ReportEntity) {
        reportDao.updateSyncState(
            id = report.id,
            syncState = SyncState.PENDING_SYNC,
            offline = true,
            remotePhotoUrl = report.remotePhotoUrl
        )
        enqueueSync(context)
    }

    suspend fun updateStatus(id: String, status: AlertStatus) {
        reportDao.updateStatus(id, status)
        enqueueSync(context)
    }

    suspend fun syncPendingReports(): SyncSummary {
        val pending = reportDao.pendingForSync()
        var synced = 0
        var failed = 0

        pending.forEach { report ->
            val result = runCatching { syncOne(report) }
            if (result.isSuccess) {
                synced += 1
            } else {
                failed += 1
                reportDao.updateSyncState(
                    id = report.id,
                    syncState = SyncState.SYNC_FAILED,
                    offline = true,
                    remotePhotoUrl = report.remotePhotoUrl
                )
            }
        }

        return SyncSummary(attempted = pending.size, synced = synced, failed = failed)
    }

    private suspend fun syncOne(report: ReportEntity) {
        val cloud = firestore ?: error("Firebase Firestore is not configured.")
        val remotePhotoUrl = uploadPhoto(report)
        val payload = hashMapOf(
            "id" to report.id,
            "type" to report.type.name,
            "status" to report.status.name,
            "userId" to report.userId,
            "userName" to report.userName,
            "timestamp" to report.timestamp,
            "latitude" to report.latitude,
            "longitude" to report.longitude,
            "accuracyMeters" to report.accuracyMeters,
            "photoUrl" to remotePhotoUrl,
            "notes" to report.notes,
            "offline" to false
        )
        cloud.collection("alerts").document(report.id).set(payload).await()
        reportDao.updateSyncState(
            id = report.id,
            syncState = SyncState.SYNCED,
            offline = false,
            remotePhotoUrl = remotePhotoUrl
        )
    }

    private suspend fun uploadPhoto(report: ReportEntity): String? {
        val localUri = report.photoUri ?: return null
        if (report.remotePhotoUrl != null) return report.remotePhotoUrl
        val cloudStorage = storage ?: error("Firebase Storage is not configured.")
        val reference = cloudStorage.reference.child("alerts/${report.userId}/${report.id}.jpg")
        reference.putFile(Uri.parse(localUri)).await()
        return reference.downloadUrl.await().toString()
    }

    companion object {
        private const val SYNC_WORK_NAME = "sync-offline-alerts"

        fun enqueueSync(context: Context) {
            val request = OneTimeWorkRequestBuilder<SyncWorker>()
                .setConstraints(
                    Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.CONNECTED)
                        .build()
                )
                .build()

            WorkManager.getInstance(context.applicationContext)
                .enqueueUniqueWork(SYNC_WORK_NAME, ExistingWorkPolicy.APPEND_OR_REPLACE, request)
        }
    }
}
