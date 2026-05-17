package com.sahyadri.samrakshaneapp.data.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.sahyadri.samrakshaneapp.data.local.AppDatabase
import com.sahyadri.samrakshaneapp.data.repository.ReportRepository
import com.sahyadri.samrakshaneapp.services.FirebaseProvider

class SyncWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val database = AppDatabase.getInstance(applicationContext)
        val repository = ReportRepository(
            context = applicationContext,
            reportDao = database.reportDao(),
            firestore = FirebaseProvider.firestore,
            storage = FirebaseProvider.storage
        )
        val summary = repository.syncPendingReports()
        return if (summary.failed == 0) Result.success() else Result.success()
    }
}
