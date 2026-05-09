package com.example.khadma.data.repository

import com.example.khadma.ui.theme.api.ApiService
import com.example.khadma.ui.theme.api.BaseResponse
import com.example.khadma.ui.theme.api.HomeResponse
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HomeRepository @Inject constructor(
    private val apiService: ApiService
) {
    suspend fun getHomeData(): BaseResponse<HomeResponse> {
        return apiService.getHomeData()
    }
}
