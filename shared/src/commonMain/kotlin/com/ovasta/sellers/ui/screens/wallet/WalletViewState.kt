package com.ovasta.sellers.ui.screens.wallet

import com.ovasta.sellers.domain.model.PointsHistory
import com.ovasta.sellers.domain.model.WalletResponse
import com.ovasta.sellers.domain.model.WithdrawRequests

data class WalletViewState(
    val wallet: WalletResponse? = null,
    val pointsHistory: List<PointsHistory> = emptyList(),
    val transactionsPage: Int = 0,
    val transactionsLastPage: Int = 1,
    val isLoadingMoreTransactions: Boolean = false,
    val withdrawRequests: List<WithdrawRequests> = emptyList(),
    val withdrawPage: Int = 0,
    val withdrawLastPage: Int = 1,
    val isLoadingMoreWithdraws: Boolean = false,
    val selectedTab: Int = 0,
    val showWithdrawConfirmDialog: Boolean = false,
    val showWithdrawSuccessDialog: Boolean = false,
    val toastMessage: String? = null,
) {
    val canLoadMoreTransactions: Boolean
        get() = transactionsPage in 1 until transactionsLastPage && !isLoadingMoreTransactions

    val canLoadMoreWithdraws: Boolean
        get() = withdrawPage in 1 until withdrawLastPage && !isLoadingMoreWithdraws
}

sealed interface WalletAction {
    data object LoadWalletTransactions : WalletAction
    data object LoadWithdrawRequests : WalletAction
    data object LoadMoreTransactions : WalletAction
    data object LoadMoreWithdrawRequests : WalletAction
    data class SelectTab(val index: Int) : WalletAction
    data object RequestWithdraw : WalletAction
    data object ConfirmWithdraw : WalletAction
    data object DismissWithdrawDialog : WalletAction
    data object DismissSuccessDialog : WalletAction
    data object DismissToast : WalletAction
}
