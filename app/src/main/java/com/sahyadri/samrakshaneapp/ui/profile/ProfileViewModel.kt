package com.sahyadri.samrakshaneapp.ui.profile

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sahyadri.samrakshaneapp.core.model.ProfileCrop
import com.sahyadri.samrakshaneapp.core.model.UiLanguage
import com.sahyadri.samrakshaneapp.data.local.FeedbackEntity
import com.sahyadri.samrakshaneapp.data.local.UserEntity
import com.sahyadri.samrakshaneapp.data.repository.AuthRepository
import com.sahyadri.samrakshaneapp.data.repository.FeedbackRepository
import com.sahyadri.samrakshaneapp.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private data class ProfileEdits(
    val name: String? = null,
    val email: String? = null,
    val autoSync: Boolean? = null,
    val language: UiLanguage? = null,
    val selectedPhotoUri: String? = null,
    val crop: ProfileCrop = ProfileCrop(),
    val feedbackContent: String = "",
    val rating: Int = 5,
    val message: String? = null,
    val error: String? = null
)

data class ProfileUiState(
    val user: UserEntity? = null,
    val feedback: List<FeedbackEntity> = emptyList(),
    val name: String = "",
    val email: String = "",
    val autoSync: Boolean = true,
    val language: UiLanguage = UiLanguage.ENGLISH,
    val selectedPhotoUri: String? = null,
    val crop: ProfileCrop = ProfileCrop(),
    val feedbackContent: String = "",
    val rating: Int = 5,
    val message: String? = null,
    val error: String? = null
)

class ProfileViewModel(
    private val userRepository: UserRepository,
    private val feedbackRepository: FeedbackRepository,
    private val authRepository: AuthRepository
) : ViewModel() {
    private val edits = MutableStateFlow(ProfileEdits())

    val state: StateFlow<ProfileUiState> = combine(
        userRepository.activeUser,
        feedbackRepository.feedback,
        edits
    ) { user, feedback, edits ->
        ProfileUiState(
            user = user,
            feedback = feedback,
            name = edits.name ?: user?.name.orEmpty(),
            email = edits.email ?: user?.phoneNumber.orEmpty(),
            autoSync = edits.autoSync ?: user?.autoSync ?: true,
            language = edits.language ?: user?.language ?: UiLanguage.ENGLISH,
            selectedPhotoUri = edits.selectedPhotoUri,
            crop = edits.crop,
            feedbackContent = edits.feedbackContent,
            rating = edits.rating,
            message = edits.message,
            error = edits.error
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProfileUiState())

    fun updateName(name: String) = edits.update { it.copy(name = name, message = null, error = null) }

    fun updateEmail(email: String) = edits.update { it.copy(email = email, message = null, error = null) }

    fun updateAutoSync(enabled: Boolean) = edits.update { it.copy(autoSync = enabled, message = null) }

    fun updateLanguage(language: UiLanguage) = edits.update { it.copy(language = language, message = null) }

    fun selectPhoto(uri: String?) = edits.update {
        it.copy(selectedPhotoUri = uri, crop = ProfileCrop(), message = null, error = null)
    }

    fun updateCrop(crop: ProfileCrop) = edits.update { it.copy(crop = crop) }

    fun updateFeedback(content: String) = edits.update { it.copy(feedbackContent = content) }

    fun updateRating(rating: Int) = edits.update { it.copy(rating = rating.coerceIn(1, 5)) }

    fun saveProfile() {
        val current = state.value
        val user = current.user ?: return
        viewModelScope.launch {
            val activeEmail = userRepository.updateEmail(user.phoneNumber, current.email)
            userRepository.updateName(activeEmail, current.name)
            userRepository.updateAutoSync(activeEmail, current.autoSync)
            userRepository.updateLanguage(activeEmail, current.language)
            edits.update {
                it.copy(
                    name = null,
                    email = null,
                    autoSync = null,
                    language = null,
                    message = "Profile saved.",
                    error = null
                )
            }
        }
    }

    fun applyPhotoCrop(context: Context) {
        val current = state.value
        val user = current.user ?: return
        val source = current.selectedPhotoUri ?: return
        viewModelScope.launch {
            runCatching {
                userRepository.saveCroppedProfilePhoto(context, user.phoneNumber, source, current.crop)
            }.onSuccess {
                edits.update { it.copy(selectedPhotoUri = null, message = "Profile photo updated.", error = null) }
            }.onFailure { error ->
                edits.update { it.copy(error = error.localizedMessage ?: "Could not update photo.") }
            }
        }
    }

    fun submitFeedback() {
        val current = state.value
        val user = current.user ?: return
        val content = current.feedbackContent.trim()
        if (content.isBlank()) return
        viewModelScope.launch {
            feedbackRepository.submit(user.phoneNumber, user.name, content, current.rating)
            edits.update { it.copy(feedbackContent = "", rating = 5, message = "Feedback submitted.") }
        }
    }

    fun signOut(context: Context) {
        viewModelScope.launch { authRepository.signOut(context) }
    }
}
