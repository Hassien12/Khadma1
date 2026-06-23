package com.example.khadma.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.khadma.data.repository.HomeRepository
import com.example.khadma.ui.theme.api.HomeResponse
import com.example.khadma.ui.theme.api.SessionManager
import com.example.khadma.util.network.ErrorHandler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val isLoading: Boolean = false,
    val homeData: HomeResponse? = null,
    val userName: String = "User",
    val firstName: String = "",
    val lastName: String = "",
    val userEmail: String = "",
    val error: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: HomeRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadHomeData()
    }

    fun loadHomeData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            // Get local user info
            val name = sessionManager.getUserName() ?: "User"
            val fName = sessionManager.getFirstName() ?: ""
            val lName = sessionManager.getLastName() ?: ""
            val email = sessionManager.getEmail() ?: ""
            _uiState.value = _uiState.value.copy(
                userName = name, 
                firstName = fName, 
                lastName = lName, 
                userEmail = email
            )

            try {
                val response = repository.getHomeData()
                android.util.Log.d("HomeViewModel", "API Response Success: ${response.isSuccess}")
                if (response.isSuccess) {
                    android.util.Log.d("HomeViewModel", "Data Received: Freelancers: ${response.data?.topFreelancers?.size}, Services: ${response.data?.featuredServices?.size}")
                    _uiState.value = _uiState.value.copy(
                        homeData = response.data,
                        isLoading = false
                    )
                } else {
                    val errorMsg = response.message ?: response.errors?.firstOrNull()?.toString() ?: "Unknown error"
                    android.util.Log.e("HomeViewModel", "API Error: $errorMsg")
                    _uiState.value = _uiState.value.copy(
                        error = errorMsg,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                android.util.Log.e("HomeViewModel", "Exception loading data", e)
                _uiState.value = _uiState.value.copy(
                    error = ErrorHandler.parseError(e),
                    isLoading = false
                )
            }
        }
    }
}
