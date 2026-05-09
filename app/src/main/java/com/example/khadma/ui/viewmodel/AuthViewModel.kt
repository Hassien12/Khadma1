package com.example.khadma.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.khadma.data.repository.AuthRepository
import com.example.khadma.ui.theme.api.*
import com.example.khadma.util.network.ErrorHandler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthUiState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val error: String? = null,
    val message: String? = null,
    val loginData: LoginResponse? = null
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val repository: AuthRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun login(request: LoginRequest) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            try {
                val response = repository.login(request)
                if (response.isSuccess && response.data != null) {
                    val data = response.data
                    saveSession(data, request.email)
                    _uiState.value = AuthUiState(isSuccess = true, loginData = data)
                } else {
                    _uiState.value = AuthUiState(error = response.errors?.firstOrNull() ?: "Login failed")
                }
            } catch (e: Exception) {
                _uiState.value = AuthUiState(error = ErrorHandler.parseError(e))
            }
        }
    }

    fun register(request: RegisterRequest) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            try {
                val response = repository.register(request)
                if (response.success) {
                    _uiState.value = AuthUiState(isSuccess = true, message = response.message ?: "Registration Successful!")
                } else {
                    _uiState.value = AuthUiState(error = response.message ?: "Registration failed")
                }
            } catch (e: Exception) {
                _uiState.value = AuthUiState(error = ErrorHandler.parseError(e))
            }
        }
    }

    private fun saveSession(data: LoginResponse, email: String) {
        val token = data.jwtToken?.token ?: ""
        val refreshToken = data.refreshToken?.token ?: ""
        val userId = data.userId ?: ""

        if (token.isNotEmpty()) {
            sessionManager.saveAuthToken(token)
            sessionManager.saveEmail(email)
            if (refreshToken.isNotEmpty()) {
                sessionManager.saveRefreshToken(refreshToken)
            }
            
            val finalUserId = if (userId.isNotEmpty()) userId else sessionManager.getUserId(token) ?: ""
            if (finalUserId.isNotEmpty()) {
                sessionManager.saveUserId(finalUserId)
            }
            
            val finalUserName = sessionManager.getUserName(token) ?: "User"
            sessionManager.saveUserName(finalUserName)
            
            RetrofitClient.authToken = token
        }
    }
    
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}
