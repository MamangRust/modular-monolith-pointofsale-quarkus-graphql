package com.sanedge.service.order.statsbymerchant;

import java.util.List;

import com.sanedge.domain.requests.order.MonthOrderMerchantRequest;
import com.sanedge.domain.requests.order.YearOrderMerchantRequest;
import com.sanedge.domain.response.api.ApiResponse;
import com.sanedge.domain.response.order.OrderMonthlyResponse;
import com.sanedge.domain.response.order.OrderYearlyResponse;

import io.smallrye.mutiny.Uni;

public interface OrderSoldOutByMerchantService {
    Uni<ApiResponse<List<OrderMonthlyResponse>>> findMonthlyOrdersByMerchant(MonthOrderMerchantRequest req);
    Uni<ApiResponse<List<OrderYearlyResponse>>> findYearlyOrdersByMerchant(YearOrderMerchantRequest req);
}
