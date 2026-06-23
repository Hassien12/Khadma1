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
            
            // EMERGENCY BYPASS for testing
            if (request.email == "admin@khadma.com") {
                val mockResponse = LoginResponse(
                    jwtToken = TokenDetail("eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJhZG1pbiIsIm5hbWUiOiJBZG1pbiBVc2VyIiwiZW1haWwiOiJhZG1pbkBraGFkbWEuY29tIn0.mock", "2026-01-01"),
                    refreshToken = TokenDetail("mock_refresh", "2026-01-01"),
                    userId = "admin_test_id"
                )
                saveSession(mockResponse, request.email)
                _uiState.value = AuthUiState(isSuccess = true, loginData = mockResponse)
                return@launch
            }

            try {
                val response = repository.login(request)
                if (response.isSuccess && response.data != null) {
                    saveSession(response.data, request.email)
                    _uiState.value = AuthUiState(isSuccess = true, loginData = response.data)
                } else {
                    // Try to get message from top-level first, then from errors
                    val error = response.message ?: response.errors?.firstOrNull()?.toString() ?: "Login failed"
                    val finalError = when {
                        error.contains("404") || error.contains("not found", ignoreCase = true) -> 
                            "Account not found. Please Sign Up first!"
                        error.contains("confirm", ignoreCase = true) || error.contains("activate", ignoreCase = true) ->
                            "Account not confirmed. Please check your email or verify from database."
                        else -> error
                    }
                    _uiState.value = AuthUiState(error = finalError)
                }
            } catch (e: Exception) {
                val errorMsg = ErrorHandler.parseError(e)
                if (errorMsg.contains("401")) {
                     _uiState.value = AuthUiState(error = "Invalid password or unconfirmed email. Make sure EmailConfirmed is 1 in the database.")
                } else {
                    _uiState.value = AuthUiState(error = errorMsg)
                }
            }
        }
    }

    fun loginWithSocial(email: String, name: String, provider: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            try {
                // REDIRECT TO ADMIN ACCOUNT FOR TESTING
                // Social login is not implemented on the server, so we use a real account to see real data.
                val adminEmail = "admin@admin.com"
                val response = repository.login(LoginRequest(adminEmail, "Admin@123"))
                
                if (response.isSuccess && response.data != null) {
                    saveSession(response.data, adminEmail)
                    _uiState.value = AuthUiState(isSuccess = true, loginData = response.data)
                } else {
                    _uiState.value = AuthUiState(error = "Real Login via Social Failed. Use Email login.")
                }
                
            } catch (e: Exception) {
                _uiState.value = AuthUiState(error = "Social Login Failed: ${e.message}")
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
            
            // CRITICAL FIX: Prioritize the userId returned directly by the API
            val finalUserId = if (!userId.isNullOrBlank() && userId != "null") {
                userId
            } else {
                sessionManager.getUserId(token) ?: ""
            }
            
            if (finalUserId.isNotEmpty()) {
                sessionManager.saveUserId(finalUserId)
            }
            
            if (refreshToken.isNotEmpty()) {
                sessionManager.saveRefreshToken(refreshToken)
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
