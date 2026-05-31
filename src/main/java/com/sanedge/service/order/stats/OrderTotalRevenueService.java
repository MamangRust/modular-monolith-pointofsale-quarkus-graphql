package com.sanedge.service.order.stats;

import java.util.List;

import com.sanedge.domain.requests.order.MonthTotalRevenue;
import com.sanedge.domain.response.api.ApiResponse;
import com.sanedge.domain.response.order.OrderMonthlyTotalRevenueResponse;
import com.sanedge.domain.response.order.OrderYearlyTotalRevenueResponse;

import io.smallrye.mutiny.Uni;

public interface OrderTotalRevenueService {
    Uni<ApiResponse<List<OrderMonthlyTotalRevenueResponse>>> findMonthlyStats(MonthTotalRevenue req);
    Uni<ApiResponse<List<OrderYearlyTotalRevenueResponse>>> findYearlyStats(Integer year);
}
