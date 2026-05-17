package com.sahyadri.samrakshaneapp.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sahyadri.samrakshaneapp.data.local.ReportEntity
import com.sahyadri.samrakshaneapp.data.repository.ReportRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class HomeViewModel(
    reportRepository: ReportRepository
) : ViewModel() {
    val reports: StateFlow<List<ReportEntity>> = reportRepository.reports
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}
