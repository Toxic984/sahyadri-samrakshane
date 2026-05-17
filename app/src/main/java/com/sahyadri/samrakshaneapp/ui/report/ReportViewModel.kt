package com.sahyadri.samrakshaneapp.ui.report

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sahyadri.samrakshaneapp.core.model.AlertType
import com.sahyadri.samrakshaneapp.core.model.LocationSnapshot
import com.sahyadri.samrakshaneapp.core.model.ReportDraft
import com.sahyadri.samrakshaneapp.data.local.UserEntity
import com.sahyadri.samrakshaneapp.data.repository.ReportRepository
import com.sahyadri.samrakshaneapp.services.LocationTracker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ReportUiState(
    val selectedType: AlertType = AlertType.FIRE,
    val notes: String = "",
    val photoUri: String? = null,
    val location: LocationSnapshot? = null,
    val locating: Boolean = false,
    val submitting: Boolean = false,
    val message: String? = null,
    val error: String? = null
)

class ReportViewModel(
    private val reportRepository: ReportRepository,
    private val locationTracker: LocationTracker
) : ViewModel() {
    private val _state = MutableStateFlow(ReportUiState())
    val state: StateFlow<ReportUiState> = _state

    init {
        refreshLocation()
    }

    fun selectType(type: AlertType) {
        _state.update { it.copy(selectedType = type) }
    }

    fun updateNotes(notes: String) {
        _state.update { it.copy(notes = notes) }
    }

    fun setPhoto(uri: String?) {
        _state.update { it.copy(photoUri = uri, message = null) }
    }

    fun refreshLocation() {
        viewModelScope.launch {
            _state.update { it.copy(locating = true, error = null) }
            val location = locationTracker.currentLocation()
            _state.update {
                it.copy(
                    location = location,
                    locating = false,
                    error = if (location == null) "Allow location permission to lock GPS." else null
                )
            }
        }
    }

    fun submit(user: UserEntity?) {
        val current = _state.value
        val location = current.location
        if (user == null) {
            _state.update { it.copy(error = "Sign in again before submitting.") }
            return
        }
        if (location == null) {
            _state.update { it.copy(error = "GPS coordinates are required.") }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(submitting = true, error = null, message = null) }
            val draft = ReportDraft(
                type = current.selectedType,
                notes = current.notes,
                photoUri = current.photoUri,
                location = location,
                userId = user.phoneNumber,
                userName = user.name
            )
            runCatching { reportRepository.createReport(draft) }
                .onSuccess {
                    _state.value = ReportUiState(message = "Saved offline and queued for sync.")
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            submitting = false,
                            error = error.localizedMessage ?: "Could not save report."
                        )
                    }
                }
        }
    }
}
