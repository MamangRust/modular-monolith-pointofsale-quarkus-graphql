package com.sanedge.service.cashier.stats;

import java.util.List;

import com.sanedge.domain.requests.cashier.MonthTotalSales;
import com.sanedge.domain.response.api.ApiResponse;
import com.sanedge.domain.response.cashier.CashierResponseMonthTotalSales;
import com.sanedge.domain.response.cashier.CashierResponseYearTotalSales;

import io.smallrye.mutiny.Uni;

public interface CashierTotalSalesService {
    Uni<ApiResponse<List<CashierResponseMonthTotalSales>>> findMonthlyTotalSales(MonthTotalSales req);
    Uni<ApiResponse<List<CashierResponseYearTotalSales>>> findYearlyTotalSales(Integer year);
}
