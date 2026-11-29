package com.ovasta.sellers.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class WalletResponse(
    @SerialName("wallet_balance") val walletBalance: Double? = null,
    @SerialName("points") val points: Double? = null,
    @SerialName("transactions") val transactions: PaginatedData<PointsHistory>? = null,
) {
    val pointsHistory: List<PointsHistory> get() = transactions?.data.orEmpty()
}

@Serializable
data class PaginatedData<T>(
    @SerialName("current_page") val currentPage: Int = 0,
    @SerialName("data") val data: List<T> = emptyList(),
    @SerialName("per_page") val perPage: Int = 0,
    @SerialName("total") val total: Int = 0,
    @SerialName("last_page") val lastPage: Int = 0,
)

@Serializable
data class PointsHistory(
    @SerialName("id") val id: Int,
    @SerialName("amount") val amount: Double? = null,
    @SerialName("rejection_reason") val rejectionReason: String? = null,
    @SerialName("description") val description: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
)

@Serializable
data class WithdrawRequests(
    @SerialName("id") val id: Int,
    @SerialName("amount") val amount: Double? = null,
    @SerialName("status") val status: Int = 0,
    @SerialName("rejection_reason") val rejectionReason: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
)

@Serializable
data class WithdrawRequest(
    @SerialName("amount") val amount: Double,
)
