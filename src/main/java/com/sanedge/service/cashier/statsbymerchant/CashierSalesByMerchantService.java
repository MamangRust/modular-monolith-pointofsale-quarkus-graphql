package com.sanedge.service.cashier.statsbymerchant;

import java.util.List;

import com.sanedge.domain.requests.cashier.MonthCashierMerchantRequest;
import com.sanedge.domain.requests.cashier.YearCashierMerchantRequest;
import com.sanedge.domain.response.api.ApiResponse;
import com.sanedge.domain.response.cashier.CashierResponseMonthSales;
import com.sanedge.domain.response.cashier.CashierResponseYearSales;

import io.smallrye.mutiny.Uni;

public interface CashierSalesByMerchantService {
    Uni<ApiResponse<List<CashierResponseMonthSales>>> findMonthlyCashierByMerchant(MonthCashierMerchantRequest req);
    Uni<ApiResponse<List<CashierResponseYearSales>>> findYearlyCashierByMerchant(YearCashierMerchantRequest req);
}
