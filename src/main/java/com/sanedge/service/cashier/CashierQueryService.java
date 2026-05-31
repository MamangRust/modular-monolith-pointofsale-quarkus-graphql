package com.sanedge.service.cashier;

import java.util.List;

import com.sanedge.domain.requests.cashier.FindAllCashierMerchant;
import com.sanedge.domain.requests.cashier.FindAllCashiers;
import com.sanedge.domain.response.api.ApiResponse;
import com.sanedge.domain.response.api.ApiResponsePagination;
import com.sanedge.domain.response.cashier.CashierResponse;
import com.sanedge.domain.response.cashier.CashierResponseDeleteAt;

import io.smallrye.mutiny.Uni;

public interface CashierQueryService {
    Uni<ApiResponsePagination<List<CashierResponse>>> findAll(FindAllCashiers req);
    Uni<ApiResponse<CashierResponse>> findById(Long cashierId);
    Uni<ApiResponsePagination<List<CashierResponseDeleteAt>>> findByActive(FindAllCashiers req);
    Uni<ApiResponsePagination<List<CashierResponseDeleteAt>>> findByTrashed(FindAllCashiers req);
    Uni<ApiResponsePagination<List<CashierResponse>>> findByMerchant(FindAllCashierMerchant req);
}
