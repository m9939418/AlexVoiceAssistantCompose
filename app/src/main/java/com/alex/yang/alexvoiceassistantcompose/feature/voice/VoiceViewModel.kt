package com.alex.yang.alexvoiceassistantcompose.feature.voice

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alex.yang.alexvoiceassistantcompose.core.stt.Speech2TextEvent
import com.alex.yang.alexvoiceassistantcompose.core.stt.Speech2TextManager
import com.alex.yang.alexvoiceassistantcompose.core.tts.TextToSpeechManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Created by AlexYang on 2025/12/6.
 *
 *
 */
@HiltViewModel
class VoiceViewModel @Inject constructor(
    private val stt: Speech2TextManager,
    private val tts: TextToSpeechManager
) : ViewModel() {
    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        tts.init()

        viewModelScope.launch {
            stt.events.collectLatest { event ->
                when (event) {
                    is Speech2TextEvent.Ready -> {
                        _uiState.update {
                            it.copy(isListening = true, errorMessage = null)
                        }
                    }

                    is Speech2TextEvent.Partial -> {
                        _uiState.update {
                            it.copy(currentText = event.text)
                        }
                    }

                    is Speech2TextEvent.Final -> {
                        _uiState.update { state ->
                            state.copy(
                                currentText = event.text,
                                isListening = false,
                                history = state.history + event.text
                            )
                        }
                    }

                    is Speech2TextEvent.Error -> {
                        _uiState.update {
                            it.copy(errorMessage = event.message, isListening = false)
                        }
                    }

                    is Speech2TextEvent.EndOfSpeech -> {
                        _uiState.update { it.copy(isListening = false) }
                    }
                }
            }
        }
    }

    fun onMicClick() {
        val isListening = _uiState.value.isListening

        if (isListening) {
            stopListening()
        } else {
            startListening()
        }
    }

    private fun startListening() {
        _uiState.update {
            it.copy(errorMessage = null, isListening = true)
        }

        stt.startListening()
    }

    private fun stopListening() {
        stt.stopListening()

        _uiState.update { it.copy(isListening = false) }
    }

    fun onItemClick(text: String) {
        if (text.isBlank()) return

        speak(text)
    }

    private fun speak(text: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSpeaking = true) }

            tts.speak(text)

            _uiState.update { it.copy(isSpeaking = false) }
        }
    }

    fun onClearClick() {
        _uiState.update {
            it.copy(
                currentText = "",
                history = emptyList(),
                errorMessage = null
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        stt.destroy()
        tts.destroy()
    }

    data class UiState(
        val isListening: Boolean = false,
        val currentText: String = "",
        val history: List<String> = emptyList(),
        val errorMessage: String? = null,
        val isSpeaking: Boolean = false
    )
}