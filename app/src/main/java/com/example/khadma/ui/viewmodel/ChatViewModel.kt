package com.example.khadma.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.khadma.data.repository.ChatRepository
import com.example.khadma.ui.theme.api.ChatMessage
import com.example.khadma.ui.theme.api.SessionManager
import com.example.khadma.util.network.ErrorHandler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ChatUiState(
    val messages: List<ChatMessage> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val currentUserId: String = ""
)

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val repository: ChatRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    private var partnerId: String? = null

    fun initChat(id: String) {
        partnerId = id
        val currentUserId = sessionManager.getUserId() ?: ""
        _uiState.update { it.copy(currentUserId = currentUserId) }
        
        // 1. Collect local messages (Instant UI)
        viewModelScope.launch {
            repository.getLocalMessages(id).collect { localMsgs ->
                _uiState.update { it.copy(messages = localMsgs) }
            }
        }

        // 2. Fetch from network
        refreshChat()
    }

    fun refreshChat() {
        val id = partnerId ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                repository.refreshMessages(id, _uiState.value.currentUserId)
            } catch (e: Exception) {
                _uiState.update { it.copy(error = ErrorHandler.parseError(e)) }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun sendMessage(content: String) {
        val id = partnerId ?: return
        val currentUserId = _uiState.value.currentUserId
        
        // Use ISO format for consistency with server if possible, or a local format that can be sorted
        val sdf = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", java.util.Locale.getDefault())
        val timestamp = sdf.format(java.util.Date())
        
        val sentMsg = ChatMessage(
            conversationId = id,
            senderId = currentUserId,
            content = content,
            timestamp = timestamp,
            isMe = true
        )

        viewModelScope.launch {
            // 1. Optimistic local save for instant feedback
            repository.saveLocalMessage(sentMsg, id, currentUserId)
            
            try {
                // 2. Network call to persist on server
                val response = repository.sendMessage(id, content)
                if (!response.isSuccess) {
                    val errorMsg = response.message ?: response.errors?.firstOrNull()?.toString() ?: "Server rejected message"
                    android.util.Log.e("ChatDebug", "Send failed: $errorMsg")
                    // Optional: Mark message as failed in DB if we had a status field
                }
            } catch (e: Exception) {
                android.util.Log.e("ChatDebug", "Exception: ${e.message}", e)
            }
        }
    }

    fun saveReceivedMessage(message: ChatMessage) {
        val id = partnerId ?: return
        val currentUserId = _uiState.value.currentUserId
        viewModelScope.launch {
            repository.saveLocalMessage(message, id, currentUserId)
        }
    }
}
