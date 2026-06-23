package com.example.khadma.data.repository

import com.example.khadma.ui.theme.api.ApiService
import com.example.khadma.ui.theme.api.BaseResponse
import com.example.khadma.ui.theme.api.TransactionListResponse
import com.example.khadma.ui.theme.api.WalletBalanceResponse
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WalletRepository @Inject constructor(
    private val apiService: ApiService
) {
    suspend fun getWalletBalance(): BaseResponse<WalletBalanceResponse> {
        return apiService.getWalletBalance()
    }

    suspend fun getTransactions(
        page: Int = 1,
        pageSize: Int = 10,
        type: String? = null,
        status: String? = null,
        search: String? = null
    ): BaseResponse<TransactionListResponse> {
        return apiService.getTransactions(page, pageSize, type, status, search)
    }
}
