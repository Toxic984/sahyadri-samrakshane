package com.sahyadri.samrakshaneapp.domain

import com.sahyadri.samrakshaneapp.data.repository.ReportRepository
import com.sahyadri.samrakshaneapp.data.repository.SyncSummary

class SyncOfflineReportsUseCase(
    private val reportRepository: ReportRepository
) {
    suspend operator fun invoke(): SyncSummary = reportRepository.syncPendingReports()
}
