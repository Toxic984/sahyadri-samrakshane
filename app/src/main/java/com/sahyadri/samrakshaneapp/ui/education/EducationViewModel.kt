package com.sahyadri.samrakshaneapp.ui.education

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sahyadri.samrakshaneapp.core.model.ChatMessage
import com.sahyadri.samrakshaneapp.core.model.UiLanguage
import com.sahyadri.samrakshaneapp.domain.EcoBotChat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EducationUiState(
    val input: String = "",
    val messages: List<ChatMessage> = listOf(
        ChatMessage(fromUser = false, text = "I am Vana. Ask me how to protect forests, water, wildlife, and fragile slopes.")
    ),
    val loading: Boolean = false
)

class EducationViewModel(
    private val ecoBotChat: EcoBotChat
) : ViewModel() {
    private val _state = MutableStateFlow(EducationUiState())
    val state: StateFlow<EducationUiState> = _state

    fun updateInput(input: String) {
        _state.update { it.copy(input = input) }
    }

    fun ask(language: UiLanguage) {
        val question = _state.value.input.trim()
        if (question.isBlank()) return
        _state.update {
            it.copy(
                input = "",
                loading = true,
                messages = it.messages + ChatMessage(fromUser = true, text = question)
            )
        }
        viewModelScope.launch {
            val answer = ecoBotChat.ask(question, language)
            _state.update {
                it.copy(
                    loading = false,
                    messages = it.messages + ChatMessage(fromUser = false, text = answer)
                )
            }
        }
    }
}
