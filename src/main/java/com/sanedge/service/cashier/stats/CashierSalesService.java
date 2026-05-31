package com.sanedge.service.cashier.stats;

import java.util.List;

import com.sanedge.domain.response.api.ApiResponse;
import com.sanedge.domain.response.cashier.CashierResponseMonthSales;
import com.sanedge.domain.response.cashier.CashierResponseYearSales;

import io.smallrye.mutiny.Uni;

public interface CashierSalesService {
    Uni<ApiResponse<List<CashierResponseMonthSales>>> findMonthlySales(Integer year);
    Uni<ApiResponse<List<CashierResponseYearSales>>> findYearlySales(Integer year);
}
