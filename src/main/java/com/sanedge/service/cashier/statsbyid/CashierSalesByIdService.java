package com.sanedge.service.cashier.statsbyid;

import java.util.List;

import com.sanedge.domain.requests.cashier.MonthCashierIdRequest;
import com.sanedge.domain.requests.cashier.YearCashierIdRequest;
import com.sanedge.domain.response.api.ApiResponse;
import com.sanedge.domain.response.cashier.CashierResponseMonthSales;
import com.sanedge.domain.response.cashier.CashierResponseYearSales;

import io.smallrye.mutiny.Uni;

public interface CashierSalesByIdService {
    Uni<ApiResponse<List<CashierResponseMonthSales>>> findMonthlyCashierById(MonthCashierIdRequest req);
    Uni<ApiResponse<List<CashierResponseYearSales>>> findYearlyCashierById(YearCashierIdRequest req);
}
