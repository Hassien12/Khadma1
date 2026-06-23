package com.example.khadma.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.khadma.data.repository.ChatRepository
import com.example.khadma.ui.theme.api.ConversationItem
import com.example.khadma.util.network.ErrorHandler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ConversationsUiState(
    val conversations: List<ConversationItem> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ConversationsViewModel @Inject constructor(
    private val repository: ChatRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ConversationsUiState())
    val uiState: StateFlow<ConversationsUiState> = _uiState.asStateFlow()

    init {
        // 1. Collect from local cache
        viewModelScope.launch {
            repository.getLocalConversations().collect { localList ->
                _uiState.update { it.copy(conversations = localList) }
            }
        }
        
        // 2. Refresh from network - safely
        try {
            refresh()
        } catch (e: Exception) {
            _uiState.update { it.copy(error = ErrorHandler.parseError(e)) }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                repository.refreshConversations()
            } catch (e: Exception) {
                _uiState.update { it.copy(error = ErrorHandler.parseError(e)) }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }
}
