package com.sanedge.service.order;

import java.util.List;

import com.sanedge.domain.requests.order.FindAllOrderByMerchantRequest;
import com.sanedge.domain.requests.order.FindAllOrderRequest;
import com.sanedge.domain.response.api.ApiResponse;
import com.sanedge.domain.response.api.ApiResponsePagination;
import com.sanedge.domain.response.order.OrderResponse;
import com.sanedge.domain.response.order.OrderResponseDeleteAt;

import io.smallrye.mutiny.Uni;

public interface OrderQueryService {
    Uni<ApiResponsePagination<List<OrderResponse>>> findAll(FindAllOrderRequest req);
    Uni<ApiResponsePagination<List<OrderResponseDeleteAt>>> findByActive(FindAllOrderRequest req);
    Uni<ApiResponsePagination<List<OrderResponseDeleteAt>>> findByTrashed(FindAllOrderRequest req);
    Uni<ApiResponsePagination<List<OrderResponse>>> findByMerchantId(FindAllOrderByMerchantRequest req);
    Uni<ApiResponse<OrderResponse>> findById(Integer id);
}
