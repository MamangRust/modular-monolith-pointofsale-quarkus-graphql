package com.sanedge.service.cashier;

import com.sanedge.domain.requests.cashier.CreateCashierRequest;
import com.sanedge.domain.requests.cashier.UpdateCashierRequest;
import com.sanedge.domain.response.api.ApiResponse;
import com.sanedge.domain.response.cashier.CashierResponse;
import com.sanedge.domain.response.cashier.CashierResponseDeleteAt;

import io.smallrye.mutiny.Uni;

public interface CashierCommandService {
    Uni<ApiResponse<CashierResponse>> createCashier(CreateCashierRequest req);
    Uni<ApiResponse<CashierResponse>> updateCashier(UpdateCashierRequest req);
    Uni<ApiResponse<CashierResponseDeleteAt>> trashedCashier(Long cashierId);
    Uni<ApiResponse<CashierResponseDeleteAt>> restoreCashier(Long cashierId);
    Uni<ApiResponse<Boolean>> deleteCashierPermanent(Long cashierId);
    Uni<ApiResponse<Boolean>> restoreAllCashier();
    Uni<ApiResponse<Boolean>> deleteAllCashierPermanent();
}
