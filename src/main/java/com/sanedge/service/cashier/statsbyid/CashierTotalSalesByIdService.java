package com.sanedge.service.cashier.statsbyid;

import java.util.List;

import com.sanedge.domain.requests.cashier.MonthTotalSalesCashier;
import com.sanedge.domain.requests.cashier.YearTotalSalesCashier;
import com.sanedge.domain.response.api.ApiResponse;
import com.sanedge.domain.response.cashier.CashierResponseMonthTotalSales;
import com.sanedge.domain.response.cashier.CashierResponseYearTotalSales;

import io.smallrye.mutiny.Uni;

public interface CashierTotalSalesByIdService {
    Uni<ApiResponse<List<CashierResponseMonthTotalSales>>> findMonthlyTotalSalesById(MonthTotalSalesCashier req);
    Uni<ApiResponse<List<CashierResponseYearTotalSales>>> findYearlyTotalSalesById(YearTotalSalesCashier req);
}
