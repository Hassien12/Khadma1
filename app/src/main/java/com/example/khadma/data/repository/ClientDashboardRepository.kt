package com.example.khadma.data.repository

import com.example.khadma.ui.theme.api.ApiService
import com.example.khadma.ui.theme.api.BaseResponse
import com.example.khadma.ui.theme.api.JobItem
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ClientDashboardRepository @Inject constructor(
    private val apiService: ApiService
) {
    suspend fun getMyJobs(): BaseResponse<List<JobItem>> {
        return apiService.getMyOrders()
    }
}
