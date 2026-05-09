package com.example.khadma.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.khadma.data.repository.ProfileRepository
import com.example.khadma.ui.theme.api.FreelancerProfileResponse
import com.example.khadma.ui.theme.api.SessionManager
import com.example.khadma.util.network.ErrorHandler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val isLoading: Boolean = false,
    val profileData: FreelancerProfileResponse? = null,
    val error: String? = null,
    val isOwner: Boolean = false
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val repository: ProfileRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    private var targetUserId: String = ""

    fun initProfile(userId: String?) {
        val currentUserId = sessionManager.getUserId() ?: ""
        targetUserId = if (userId == null || userId == "current_user") currentUserId else userId
        val isOwner = targetUserId == currentUserId || targetUserId.isEmpty()
        _uiState.value = _uiState.value.copy(isOwner = isOwner)
        refreshProfile()
    }

    fun refreshProfile() {
        if (targetUserId.isEmpty()) return
        
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                val response = repository.getProfile(targetUserId, _uiState.value.isOwner)
                if (response.isSuccess) {
                    _uiState.value = _uiState.value.copy(profileData = response.data, isLoading = false)
                } else {
                    _uiState.value = _uiState.value.copy(error = response.errors?.firstOrNull() ?: "Error", isLoading = false)
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = ErrorHandler.parseError(e), isLoading = false)
            }
        }
    }

    fun deletePortfolioItem(id: Int) {
        viewModelScope.launch {
            try {
                repository.deletePortfolioItem(id)
                refreshProfile()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = ErrorHandler.parseError(e))
            }
        }
    }
}
