package com.example.khadma.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.khadma.data.repository.ClientDashboardRepository
import com.example.khadma.ui.theme.api.JobItem
import com.example.khadma.util.network.ErrorHandler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ClientDashboardUiState(
    val myJobs: List<JobItem> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ClientDashboardViewModel @Inject constructor(
    private val repository: ClientDashboardRepository,
    private val sessionManager: com.example.khadma.ui.theme.api.SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(ClientDashboardUiState())
    val uiState: StateFlow<ClientDashboardUiState> = _uiState.asStateFlow()

    init {
        loadMyJobs()
    }

    fun loadMyJobs() {
        viewModelScope.launch {
            val userId = sessionManager.getUserId()
            android.util.Log.d("DashboardDebug", "Fetching jobs for UserId: $userId")

            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                val response = repository.getMyJobs()
                android.util.Log.d("DashboardDebug", "Server returned: ${response.data?.size} jobs, success=${response.isSuccess}")
                if (response.isSuccess && response.data != null) {
                    _uiState.value = _uiState.value.copy(
                        myJobs = response.data,
                        isLoading = false
                    )
                } else {
                    val errorMsg = response.message ?: response.errors?.firstOrNull()?.toString() ?: "Failed to load jobs"
                    _uiState.value = _uiState.value.copy(
                        error = errorMsg,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                android.util.Log.e("DashboardDebug", "Error fetching jobs", e)
                _uiState.value = _uiState.value.copy(
                    error = ErrorHandler.parseError(e),
                    isLoading = false
                )
            }
        }
    }
}
