package com.sanedge.service.category;

import java.util.List;

import com.sanedge.domain.requests.category.FindAllCategory;
import com.sanedge.domain.response.api.ApiResponse;
import com.sanedge.domain.response.api.ApiResponsePagination;
import com.sanedge.domain.response.category.CategoryResponse;
import com.sanedge.domain.response.category.CategoryResponseDeleteAt;

import io.smallrye.mutiny.Uni;

public interface CategoryQueryService {
    Uni<ApiResponsePagination<List<CategoryResponse>>> findAll(FindAllCategory req);
    Uni<ApiResponsePagination<List<CategoryResponseDeleteAt>>> findByActive(FindAllCategory req);
    Uni<ApiResponsePagination<List<CategoryResponseDeleteAt>>> findByTrashed(FindAllCategory req);
    Uni<ApiResponse<CategoryResponse>> findById(Integer categoryId);
}
