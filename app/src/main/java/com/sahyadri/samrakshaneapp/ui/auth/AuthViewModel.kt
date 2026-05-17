package com.sahyadri.samrakshaneapp.ui.auth

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sahyadri.samrakshaneapp.core.model.UserRole
import com.sahyadri.samrakshaneapp.data.repository.AuthRepository
import com.sahyadri.samrakshaneapp.data.repository.EmailAuthResult
import com.sahyadri.samrakshaneapp.data.repository.GoogleAuthResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val role: UserRole? = null,
    val email: String = "",
    val password: String = "",
    val loading: Boolean = false,
    val googleLoading: Boolean = false,
    val authenticated: Boolean = false,
    val message: String? = null,
    val error: String? = null
)

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {
    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state

    fun selectRole(role: UserRole) {
        _state.update { it.copy(role = role, message = null, error = null) }
    }

    fun updateEmail(email: String) {
        _state.update { it.copy(email = email, error = null) }
    }

    fun updatePassword(password: String) {
        _state.update { it.copy(password = password, error = null) }
    }

    fun login() {
        val current = _state.value
        val role = current.role
        if (role == null) {
            _state.update { it.copy(error = "Select Citizen or Officer before login.") }
            return
        }
        if (!isValidEmail(current.email)) {
            _state.update { it.copy(error = "Enter a valid email address.") }
            return
        }
        if (current.password.length < 6) {
            _state.update { it.copy(error = "Password must be at least 6 characters.") }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null, message = null) }
            when (val result = authRepository.signInWithEmail(current.email, current.password, role)) {
                EmailAuthResult.SignedIn -> _state.update { it.copy(loading = false, authenticated = true) }
                EmailAuthResult.ResetSent -> _state.update { it.copy(loading = false) }
                is EmailAuthResult.Failed -> _state.update { it.copy(loading = false, error = result.message) }
            }
        }
    }

    fun signInWithGoogle(context: Context) {
        val role = _state.value.role
        if (role == null) {
            _state.update { it.copy(error = "Select Citizen or Officer before using Google Sign-In.") }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(googleLoading = true, error = null, message = null) }
            when (val result = authRepository.signInWithGoogle(context, role)) {
                GoogleAuthResult.SignedIn -> _state.update {
                    it.copy(googleLoading = false, authenticated = true)
                }
                is GoogleAuthResult.Failed -> _state.update {
                    it.copy(googleLoading = false, error = result.message)
                }
            }
        }
    }

    fun register() {
        val current = _state.value
        val role = current.role
        if (role == null) {
            _state.update { it.copy(error = "Select Citizen or Officer before creating an account.") }
            return
        }
        if (!isValidEmail(current.email) || current.password.length < 6) {
            _state.update { it.copy(error = "Enter an email and 6+ character password.") }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null, message = null) }
            when (val result = authRepository.createAccount(current.email, current.password, role)) {
                EmailAuthResult.SignedIn -> _state.update { it.copy(loading = false, authenticated = true) }
                EmailAuthResult.ResetSent -> _state.update { it.copy(loading = false) }
                is EmailAuthResult.Failed -> _state.update { it.copy(loading = false, error = result.message) }
            }
        }
    }

    fun forgotPassword() {
        val email = _state.value.email
        if (!isValidEmail(email)) {
            _state.update { it.copy(error = "Enter your email first.") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null, message = null) }
            when (val result = authRepository.sendPasswordReset(email)) {
                EmailAuthResult.ResetSent -> _state.update {
                    it.copy(loading = false, message = "Password reset link sent.")
                }
                EmailAuthResult.SignedIn -> _state.update { it.copy(loading = false) }
                is EmailAuthResult.Failed -> _state.update {
                    it.copy(loading = false, message = result.message)
                }
            }
        }
    }

    private fun isValidEmail(email: String): Boolean {
        return email.trim().contains("@") && email.substringAfter("@").contains(".")
    }
}
