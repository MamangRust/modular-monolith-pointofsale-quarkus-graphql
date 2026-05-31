package com.sanedge.service.product;

import com.sanedge.domain.requests.product.CreateProductRequest;
import com.sanedge.domain.requests.product.UpdateProductRequest;
import com.sanedge.domain.response.api.ApiResponse;
import com.sanedge.domain.response.product.ProductResponse;
import com.sanedge.domain.response.product.ProductResponseDeleteAt;

import io.smallrye.mutiny.Uni;

public interface ProductCommandService {
    Uni<ApiResponse<ProductResponse>> createProduct(CreateProductRequest req);
    Uni<ApiResponse<ProductResponse>> updateProduct(UpdateProductRequest req);
    Uni<ApiResponse<ProductResponseDeleteAt>> trashedProduct(Integer productId);
    Uni<ApiResponse<ProductResponseDeleteAt>> restoreProduct(Integer productId);
    Uni<ApiResponse<Boolean>> deleteProductPermanent(Integer productId);
    Uni<ApiResponse<Boolean>> restoreAllProducts();
    Uni<ApiResponse<Boolean>> deleteAllProductsPermanent();
}
