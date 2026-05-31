package com.sanedge.service.transaction.statsbymerchant;

import java.util.List;

import com.sanedge.domain.requests.transactions.MonthAmountTransactionMerchant;
import com.sanedge.domain.requests.transactions.YearAmountTransactionMerchant;
import com.sanedge.domain.response.api.ApiResponse;
import com.sanedge.domain.response.transaction.TransactionMonthlyAmountFailedResponse;
import com.sanedge.domain.response.transaction.TransactionMonthlyAmountSuccessResponse;
import com.sanedge.domain.response.transaction.TransactionYearlyAmountFailedResponse;
import com.sanedge.domain.response.transaction.TransactionYearlyAmountSuccessResponse;

import io.smallrye.mutiny.Uni;

public interface TransactionAmountByMerchantService {
    Uni<ApiResponse<List<TransactionMonthlyAmountSuccessResponse>>> findMonthlyAmountSuccessByMerchant(MonthAmountTransactionMerchant req);
    Uni<ApiResponse<List<TransactionYearlyAmountSuccessResponse>>> findYearlyAmountSuccessByMerchant(YearAmountTransactionMerchant req);
    Uni<ApiResponse<List<TransactionMonthlyAmountFailedResponse>>> findMonthlyAmountFailedByMerchant(MonthAmountTransactionMerchant req);
    Uni<ApiResponse<List<TransactionYearlyAmountFailedResponse>>> findYearlyAmountFailedByMerchant(YearAmountTransactionMerchant req);
}
