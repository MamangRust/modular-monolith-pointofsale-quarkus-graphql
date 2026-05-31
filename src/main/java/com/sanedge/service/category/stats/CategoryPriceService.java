package com.sanedge.service.category.stats;

import java.util.List;

import com.sanedge.domain.response.api.ApiResponse;
import com.sanedge.domain.response.category.CategoriesMonthPriceResponse;
import com.sanedge.domain.response.category.CategoriesYearPriceResponse;

import io.smallrye.mutiny.Uni;

public interface CategoryPriceService {
    Uni<ApiResponse<List<CategoriesMonthPriceResponse>>> findMonthPrice(Integer year);
    Uni<ApiResponse<List<CategoriesYearPriceResponse>>> findYearPrice(Integer year);
}
