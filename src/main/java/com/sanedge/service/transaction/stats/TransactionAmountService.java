package com.sanedge.service.transaction.stats;

import java.util.List;

import com.sanedge.domain.requests.transactions.MonthAmountTransactionRequest;
import com.sanedge.domain.response.api.ApiResponse;
import com.sanedge.domain.response.transaction.TransactionMonthlyAmountFailedResponse;
import com.sanedge.domain.response.transaction.TransactionMonthlyAmountSuccessResponse;
import com.sanedge.domain.response.transaction.TransactionYearlyAmountFailedResponse;
import com.sanedge.domain.response.transaction.TransactionYearlyAmountSuccessResponse;

import io.smallrye.mutiny.Uni;

public interface TransactionAmountService {
    Uni<ApiResponse<List<TransactionMonthlyAmountSuccessResponse>>> findMonthlyAmountSuccess(MonthAmountTransactionRequest req);
    Uni<ApiResponse<List<TransactionYearlyAmountSuccessResponse>>> findYearlyAmountSuccess(Integer year);
    Uni<ApiResponse<List<TransactionMonthlyAmountFailedResponse>>> findMonthlyAmountFailed(MonthAmountTransactionRequest req);
    Uni<ApiResponse<List<TransactionYearlyAmountFailedResponse>>> findYearlyAmountFailed(Integer year);
}
