package com.example.khadma.data.repository

import com.example.khadma.ui.theme.api.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val apiService: ApiService
) {
    suspend fun login(request: LoginRequest): BaseResponse<LoginResponse> {
        return apiService.login(request)
    }

    suspend fun register(request: RegisterRequest): RegisterResponse {
        return apiService.register(request)
    }

    suspend fun refreshToken(request: RefreshTokenRequest): LoginResponse {
        return apiService.refreshToken(request)
    }
}
