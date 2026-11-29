package com.ovasta.sellers.ui.screens.wallet

import androidx.lifecycle.viewModelScope
import com.ovasta.sellers.domain.repository.IWalletRepository
import com.ovasta.sellers.shared.resources.Res
import com.ovasta.sellers.shared.resources.no_wallet_balance_to_withdraw
import com.ovasta.sellers.shared.resources.request_submitted_successfully
import com.ovasta.sellers.ui.base.BaseViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString

class WalletViewModel(
    private val walletRepository: IWalletRepository,
) : BaseViewModel() {

    private val _viewState = MutableStateFlow(WalletViewState())
    val viewState = _viewState.asStateFlow()

    fun onScreenAction(action: WalletAction) {
        when (action) {
            WalletAction.LoadWalletTransactions -> getWalletTransactions()
            WalletAction.LoadWithdrawRequests -> getWithdrawRequests()
            WalletAction.LoadMoreTransactions -> loadMoreTransactions()
            WalletAction.LoadMoreWithdrawRequests -> loadMoreWithdrawRequests()
            is WalletAction.SelectTab -> {
                _viewState.update { it.copy(selectedTab = action.index) }
                if (action.index == 0) getWalletTransactions() else getWithdrawRequests()
            }
            WalletAction.RequestWithdraw -> {
                val balance = _viewState.value.wallet?.walletBalance ?: 0.0
                if (balance <= 0.0) {
                    viewModelScope.launch {
                        emitMessage(getString(Res.string.no_wallet_balance_to_withdraw))
                    }
                } else {
                    _viewState.update { it.copy(showWithdrawConfirmDialog = true) }
                }
            }
            WalletAction.ConfirmWithdraw -> {
                _viewState.update { it.copy(showWithdrawConfirmDialog = false) }
                requestWithdraw()
            }
            WalletAction.DismissWithdrawDialog ->
                _viewState.update { it.copy(showWithdrawConfirmDialog = false) }
            WalletAction.DismissSuccessDialog ->
                _viewState.update { it.copy(showWithdrawSuccessDialog = false) }
            WalletAction.DismissToast ->
                _viewState.update { it.copy(toastMessage = null) }
        }
    }

    fun getWalletTransactions() {
        viewModelScope.launch {
            setLoading(true)
            runCatching { walletRepository.getWalletTransactions(page = 1) }
                .onSuccess { response ->
                    setLoading(false)
                    val paginator = response.transactions
                    _viewState.update {
                        it.copy(
                            wallet = response,
                            pointsHistory = paginator?.data.orEmpty(),
                            transactionsPage = paginator?.currentPage ?: 1,
                            transactionsLastPage = paginator?.lastPage ?: 1,
                        )
                    }
                }
                .onFailure { setLoading(false); handleError(it) }
        }
    }

    fun getWithdrawRequests() {
        viewModelScope.launch {
            setLoading(true)
            runCatching { walletRepository.getWithdrawalRequests(page = 1) }
                .onSuccess { paginator ->
                    setLoading(false)
                    _viewState.update {
                        it.copy(
                            withdrawRequests = paginator.data,
                            withdrawPage = paginator.currentPage,
                            withdrawLastPage = paginator.lastPage,
                        )
                    }
                }
                .onFailure { setLoading(false); handleError(it) }
        }
    }

    private fun loadMoreTransactions() {
        val state = _viewState.value
        if (!state.canLoadMoreTransactions) return
        val nextPage = state.transactionsPage + 1
        _viewState.update { it.copy(isLoadingMoreTransactions = true) }
        viewModelScope.launch {
            runCatching { walletRepository.getWalletTransactions(page = nextPage) }
                .onSuccess { response ->
                    val paginator = response.transactions
                    _viewState.update {
                        it.copy(
                            pointsHistory = it.pointsHistory + paginator?.data.orEmpty(),
                            transactionsPage = paginator?.currentPage ?: nextPage,
                            transactionsLastPage = paginator?.lastPage ?: it.transactionsLastPage,
                            isLoadingMoreTransactions = false,
                        )
                    }
                }
                .onFailure {
                    _viewState.update { it.copy(isLoadingMoreTransactions = false) }
                    handleError(it)
                }
        }
    }

    private fun loadMoreWithdrawRequests() {
        val state = _viewState.value
        if (!state.canLoadMoreWithdraws) return
        val nextPage = state.withdrawPage + 1
        _viewState.update { it.copy(isLoadingMoreWithdraws = true) }
        viewModelScope.launch {
            runCatching { walletRepository.getWithdrawalRequests(page = nextPage) }
                .onSuccess { paginator ->
                    _viewState.update {
                        it.copy(
                            withdrawRequests = it.withdrawRequests + paginator.data,
                            withdrawPage = paginator.currentPage,
                            withdrawLastPage = paginator.lastPage,
                            isLoadingMoreWithdraws = false,
                        )
                    }
                }
                .onFailure {
                    _viewState.update { it.copy(isLoadingMoreWithdraws = false) }
                    handleError(it)
                }
        }
    }

    private fun requestWithdraw() {
        val amount = _viewState.value.wallet?.walletBalance ?: return
        viewModelScope.launch {
            setLoading(true)
            runCatching { walletRepository.requestWithdraw(amount) }
                .onSuccess {
                    viewModelScope.launch {
                        emitMessage(getString(Res.string.request_submitted_successfully))
                    }
                    setLoading(false)
                    _viewState.update { it.copy(showWithdrawSuccessDialog = true, selectedTab = 1) }
                    getWalletTransactions()
                    getWithdrawRequests()
                }
                .onFailure { setLoading(false); handleError(it) }
        }
    }
}
