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
        android.util.Log.d("ProfileViewModel", "initProfile starting: userId=$userId, currentUserId=$currentUserId")

        val resolvedTarget = when {
            userId == null || userId == "current_user" || userId == "null" || userId.isEmpty() -> currentUserId
            else -> userId
        }
        
        if (resolvedTarget.isEmpty()) {
            android.util.Log.e("ProfileViewModel", "Target User ID is empty. Cannot fetch profile.")
            _uiState.value = _uiState.value.copy(
                error = "User not logged in or invalid ID. Please log in again.", 
                isLoading = false,
                profileData = null
            )
            return
        }

        val isOwner = resolvedTarget == currentUserId
        
        // Prevent redundant initialization if target hasn't changed
        if (targetUserId == resolvedTarget && _uiState.value.profileData != null) {
            android.util.Log.d("ProfileViewModel", "Profile already loaded for $resolvedTarget, skipping.")
            return
        }
        
        targetUserId = resolvedTarget
        android.util.Log.d("ProfileViewModel", "initProfile: targetUserId set to $targetUserId (isOwner=$isOwner)")

        _uiState.value = _uiState.value.copy(isOwner = isOwner, error = null, profileData = null)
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
                    val errorMsg = response.message ?: response.errors?.firstOrNull()?.toString() ?: "Error"
                    if (errorMsg.contains("404") || errorMsg.contains("not found", true)) {
                        handleProfileNotFound()
                    } else {
                        _uiState.value = _uiState.value.copy(error = errorMsg, isLoading = false)
                    }
                }
            } catch (e: Exception) {
                val errorMsg = ErrorHandler.parseError(e)
                if (errorMsg.contains("404") || errorMsg.contains("not found", true)) {
                    handleProfileNotFound()
                } else {
                    _uiState.value = _uiState.value.copy(error = errorMsg, isLoading = false)
                }
            }
        }
    }

    private fun handleProfileNotFound() {
        android.util.Log.w("ProfileViewModel", "Profile not found (404) for user $targetUserId. Showing placeholder.")
        // Instead of showing an error screen, we show a null profileData which triggers the placeholder in UI
        // This allows the user to click "Edit" and create their profile.
        _uiState.value = _uiState.value.copy(
            profileData = null, 
            isLoading = false, 
            error = null // Clear error so the UI shows the placeholder instead of error screen
        )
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
