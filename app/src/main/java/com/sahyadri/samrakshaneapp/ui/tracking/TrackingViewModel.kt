package com.sahyadri.samrakshaneapp.ui.tracking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sahyadri.samrakshaneapp.core.model.AlertStatus
import com.sahyadri.samrakshaneapp.data.local.ReportEntity
import com.sahyadri.samrakshaneapp.data.repository.ReportRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TrackingViewModel(
    reportId: String,
    private val reportRepository: ReportRepository
) : ViewModel() {
    val report: StateFlow<ReportEntity?> = reportRepository.observeReport(reportId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun updateStatus(status: AlertStatus) {
        val id = report.value?.id ?: return
        viewModelScope.launch {
            reportRepository.updateStatus(id, status)
        }
    }
}
