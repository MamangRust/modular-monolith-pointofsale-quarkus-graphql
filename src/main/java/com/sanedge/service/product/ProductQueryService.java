package com.sanedge.service.product;

import java.util.List;

import com.sanedge.domain.requests.product.FindAllProductByCategoryRequest;
import com.sanedge.domain.requests.product.FindAllProductByMerchantRequest;
import com.sanedge.domain.requests.product.FindAllProductRequest;
import com.sanedge.domain.response.api.ApiResponse;
import com.sanedge.domain.response.api.ApiResponsePagination;
import com.sanedge.domain.response.product.ProductResponse;
import com.sanedge.domain.response.product.ProductResponseDeleteAt;

import io.smallrye.mutiny.Uni;

public interface ProductQueryService {
    Uni<ApiResponsePagination<List<ProductResponse>>> findAll(FindAllProductRequest req);
    Uni<ApiResponsePagination<List<ProductResponseDeleteAt>>> findActiveProducts(FindAllProductRequest req);
    Uni<ApiResponsePagination<List<ProductResponseDeleteAt>>> findTrashedProducts(FindAllProductRequest req);
    Uni<ApiResponsePagination<List<ProductResponse>>> findByMerchant(FindAllProductByMerchantRequest req);
    Uni<ApiResponsePagination<List<ProductResponse>>> findByCategoryName(FindAllProductByCategoryRequest req);
    Uni<ApiResponse<ProductResponse>> findById(Long productId);
}
