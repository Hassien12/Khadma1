package com.example.khadma.ui.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.khadma.data.repository.WalletRepository
import com.example.khadma.ui.theme.api.TransactionItemData
import com.example.khadma.ui.theme.api.WalletBalanceResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

data class WalletState(
    val balance: WalletBalanceResponse = WalletBalanceResponse(),
    val transactions: List<TransactionItemData> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val totalCount: Int = 0,
    val currentPage: Int = 1
)

@HiltViewModel
class WalletViewModel @Inject constructor(
    private val repository: WalletRepository
) : ViewModel() {

    private val _state = mutableStateOf(WalletState())
    val state: State<WalletState> = _state

    init {
        loadWalletData()
    }

    fun loadWalletData() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            try {
                val balanceResponse = repository.getWalletBalance()
                val transactionsResponse = repository.getTransactions(page = 1)

                if (balanceResponse.isSuccess && transactionsResponse.isSuccess) {
                    _state.value = _state.value.copy(
                        balance = balanceResponse.data ?: WalletBalanceResponse(),
                        transactions = transactionsResponse.data?.items ?: emptyList(),
                        totalCount = transactionsResponse.data?.totalCount ?: 0,
                        isLoading = false
                    )
                } else {
                    _state.value = _state.value.copy(
                        error = balanceResponse.message ?: transactionsResponse.message ?: "Failed to load data",
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    error = e.localizedMessage ?: "An unexpected error occurred",
                    isLoading = false
                )
            }
        }
    }

    fun loadNextPage() {
        if (_state.value.isLoading || _state.value.transactions.size >= _state.value.totalCount) return

        viewModelScope.launch {
            val nextPage = _state.value.currentPage + 1
            try {
                val response = repository.getTransactions(page = nextPage)
                if (response.isSuccess && response.data != null) {
                    _state.value = _state.value.copy(
                        transactions = _state.value.transactions + response.data.items,
                        currentPage = nextPage,
                        totalCount = response.data.totalCount
                    )
                }
            } catch (e: Exception) {
                // Silently fail for pagination or handle appropriately
            }
        }
    }
}
