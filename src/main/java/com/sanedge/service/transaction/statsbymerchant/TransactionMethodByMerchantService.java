package com.sanedge.service.transaction.statsbymerchant;

import java.util.List;

import com.sanedge.domain.requests.transactions.MonthMethodTransactionMerchantRequest;
import com.sanedge.domain.requests.transactions.YearMethodTransactionMerchantRequest;
import com.sanedge.domain.response.api.ApiResponse;
import com.sanedge.domain.response.transaction.TransactionMonthlyMethodResponse;
import com.sanedge.domain.response.transaction.TransactionYearlyMethodResponse;

import io.smallrye.mutiny.Uni;

public interface TransactionMethodByMerchantService {
    Uni<ApiResponse<List<TransactionMonthlyMethodResponse>>> findMonthlyMethodByMerchantSuccess(MonthMethodTransactionMerchantRequest req);
    Uni<ApiResponse<List<TransactionMonthlyMethodResponse>>> findMonthlyMethodByMerchantFailed(MonthMethodTransactionMerchantRequest req);
    Uni<ApiResponse<List<TransactionYearlyMethodResponse>>> findYearlyMethodByMerchantSuccess(YearMethodTransactionMerchantRequest req);
    Uni<ApiResponse<List<TransactionYearlyMethodResponse>>> findYearlyMethodByMerchantFailed(YearMethodTransactionMerchantRequest req);
}
