package com.sanedge.service.order.statsbymerchant;

import java.util.List;

import com.sanedge.domain.requests.order.MonthTotalRevenueMerchantRequest;
import com.sanedge.domain.requests.order.YearTotalRevenueMerchantRequest;
import com.sanedge.domain.response.api.ApiResponse;
import com.sanedge.domain.response.order.OrderMonthlyTotalRevenueResponse;
import com.sanedge.domain.response.order.OrderYearlyTotalRevenueResponse;

import io.smallrye.mutiny.Uni;

public interface OrderTotalRevenueByMerchantService {
    Uni<ApiResponse<List<OrderMonthlyTotalRevenueResponse>>> findMonthlyStatsByMerchant(MonthTotalRevenueMerchantRequest req);
    Uni<ApiResponse<List<OrderYearlyTotalRevenueResponse>>> findYearlyStatsByMerchant(YearTotalRevenueMerchantRequest req);
}
