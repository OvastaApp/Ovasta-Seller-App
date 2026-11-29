package com.ovasta.sellers.data.remote

import com.ovasta.sellers.domain.model.ApiResponse
import com.ovasta.sellers.domain.model.PaginatedData
import com.ovasta.sellers.domain.model.WalletResponse
import com.ovasta.sellers.domain.model.WithdrawRequest
import com.ovasta.sellers.domain.model.WithdrawRequests
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody

class WalletApiService(private val client: HttpClient) {
    suspend fun getWalletTransactions(page: Int? = null): ApiResponse<WalletResponse> {
        return client.get("v2/wallet") {
            if (page != null) parameter("page", page)
        }.body()
    }

    suspend fun getWithdrawalRequests(page: Int? = null): ApiResponse<PaginatedData<WithdrawRequests>> {
        return client.get("v2/withdrawal-requests") {
            if (page != null) parameter("page", page)
        }.body()
    }

    suspend fun requestWithdraw(request: WithdrawRequest) {
        client.post("v2/withdrawal-requests") {
            setBody(request)
        }
    }
}
