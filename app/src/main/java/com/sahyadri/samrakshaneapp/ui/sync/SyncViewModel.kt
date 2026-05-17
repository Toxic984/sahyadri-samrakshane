package com.sahyadri.samrakshaneapp.ui.sync

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sahyadri.samrakshaneapp.data.local.ReportEntity
import com.sahyadri.samrakshaneapp.data.repository.ReportRepository
import com.sahyadri.samrakshaneapp.domain.SyncOfflineReportsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SyncUiState(
    val pending: List<ReportEntity> = emptyList(),
    val synced: List<ReportEntity> = emptyList(),
    val syncing: Boolean = false,
    val message: String? = null
)

class SyncViewModel(
    private val reportRepository: ReportRepository,
    private val syncOfflineReportsUseCase: SyncOfflineReportsUseCase
) : ViewModel() {
    private val actionState = MutableStateFlow<Pair<Boolean, String?>>(false to null)

    val state: StateFlow<SyncUiState> = combine(
        reportRepository.pendingReports,
        reportRepository.syncedReports,
        actionState
    ) { pending, synced, action ->
        SyncUiState(
            pending = pending,
            synced = synced,
            syncing = action.first,
            message = action.second
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SyncUiState())

    fun syncNow() {
        viewModelScope.launch {
            actionState.value = true to null
            val summary = syncOfflineReportsUseCase()
            actionState.value = false to "Synced ${summary.synced}/${summary.attempted}; failed ${summary.failed}."
        }
    }

    fun retry(report: ReportEntity) {
        viewModelScope.launch {
            reportRepository.retry(report)
            actionState.update { false to "Report queued for retry." }
        }
    }
}
