package com.example.khadma.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.khadma.ui.theme.api.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ConsultationUiState(
    val elapsedTime: String = "00:00",
    val currentCost: Double = 0.0,
    val isLive: Boolean = true,
    val userRole: String = "client", // "freelancer" or "client"
    val freelancerName: String = "Alex R.",
    val clientName: String = "Sarah J.",
    val pricePerMinute: Double = 2.0,
    val platformFee: Int = 15
)

@HiltViewModel
class ConsultationViewModel @Inject constructor(
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(ConsultationUiState())
    val uiState: StateFlow<ConsultationUiState> = _uiState.asStateFlow()

    private var secondsElapsed = 0

    init {
        // Check current user role
        val role = sessionManager.getSelectedRole() ?: "client"
        _uiState.value = _uiState.value.copy(userRole = role)
        
        startTimer()
    }

    private fun startTimer() {
        viewModelScope.launch {
            while (_uiState.value.isLive) {
                delay(1000)
                secondsElapsed++
                updateElapsedTime()
            }
        }
    }

    private fun updateElapsedTime() {
        val minutes = secondsElapsed / 60
        val seconds = secondsElapsed % 60
        val timeString = String.format(java.util.Locale.US, "%02d:%02d", minutes, seconds)
        
        // Calculate cost (dynamic based on price per minute)
        val cost = (secondsElapsed / 60.0) * _uiState.value.pricePerMinute
        
        _uiState.value = _uiState.value.copy(
            elapsedTime = timeString,
            currentCost = cost
        )
    }

    fun endSession() {
        if (_uiState.value.userRole == "freelancer") {
            _uiState.value = _uiState.value.copy(isLive = false)
            // Here you would call API to finalize payment and close room
        }
    }
}
