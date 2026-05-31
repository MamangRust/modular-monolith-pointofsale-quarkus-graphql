package com.sanedge.service.transaction;

import com.sanedge.domain.requests.transactions.CreateTransactionRequest;
import com.sanedge.domain.requests.transactions.UpdateTransactionRequest;
import com.sanedge.domain.response.api.ApiResponse;
import com.sanedge.domain.response.transaction.TransactionResponse;
import com.sanedge.domain.response.transaction.TransactionResponseDeleteAt;

import io.smallrye.mutiny.Uni;

public interface TransactionCommandService {
    Uni<ApiResponse<TransactionResponse>> create(CreateTransactionRequest req);
    Uni<ApiResponse<TransactionResponse>> update(UpdateTransactionRequest req);
    Uni<ApiResponse<TransactionResponseDeleteAt>> trash(Integer id);
    Uni<ApiResponse<TransactionResponseDeleteAt>> restore(Integer id);
    Uni<ApiResponse<Boolean>> delete(Integer id);
    Uni<ApiResponse<Boolean>> restoreAll();
    Uni<ApiResponse<Boolean>> deleteAll();
}
