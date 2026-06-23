package com.example.khadma.ui.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.khadma.ui.theme.api.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

data class StartupState(
    val isLoggedIn: Boolean = false,
    val selectedRole: String = "home",
    val isDarkMode: Boolean = false,
    val isReady: Boolean = false
)

@HiltViewModel
class StartupViewModel @Inject constructor(
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _state = mutableStateOf(StartupState())
    val state: State<StartupState> = _state

    init {
        loadInitialState()
    }

    private fun loadInitialState() {
        viewModelScope.launch {
            val (isLoggedIn, role, darkMode) = withContext(Dispatchers.IO) {
                Triple(
                    sessionManager.isLoggedIn(),
                    sessionManager.getSelectedRole() ?: "home",
                    sessionManager.isDarkMode()
                )
            }
            
            _state.value = StartupState(
                isLoggedIn = isLoggedIn,
                selectedRole = role,
                isDarkMode = darkMode,
                isReady = true
            )
            android.util.Log.d("StartupViewModel", "Initial state loaded: ready=true, loggedIn=$isLoggedIn")
        }
    }

    fun toggleDarkMode() {
        val newMode = !_state.value.isDarkMode
        sessionManager.setDarkMode(newMode)
        _state.value = _state.value.copy(isDarkMode = newMode)
    }
}
