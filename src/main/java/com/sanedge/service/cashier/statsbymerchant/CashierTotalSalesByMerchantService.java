package com.sanedge.service.cashier.statsbymerchant;

import java.util.List;

import com.sanedge.domain.requests.cashier.MonthTotalSalesMerchant;
import com.sanedge.domain.requests.cashier.YearTotalSalesMerchant;
import com.sanedge.domain.response.api.ApiResponse;
import com.sanedge.domain.response.cashier.CashierResponseMonthTotalSales;
import com.sanedge.domain.response.cashier.CashierResponseYearTotalSales;

import io.smallrye.mutiny.Uni;

public interface CashierTotalSalesByMerchantService {
    Uni<ApiResponse<List<CashierResponseMonthTotalSales>>> findMonthlyTotalSalesByMerchant(MonthTotalSalesMerchant req);
    Uni<ApiResponse<List<CashierResponseYearTotalSales>>> findYearlyTotalSalesByMerchant(YearTotalSalesMerchant req);
}
