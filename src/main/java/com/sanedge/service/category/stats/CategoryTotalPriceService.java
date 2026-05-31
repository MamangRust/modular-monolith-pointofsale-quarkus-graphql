package com.sanedge.service.category.stats;

import java.util.List;

import com.sanedge.domain.requests.category.MonthTotalPrice;
import com.sanedge.domain.response.api.ApiResponse;
import com.sanedge.domain.response.category.CategoriesMonthlyTotalPriceResponse;
import com.sanedge.domain.response.category.CategoriesYearlyTotalPriceResponse;

import io.smallrye.mutiny.Uni;

public interface CategoryTotalPriceService {
    Uni<ApiResponse<List<CategoriesMonthlyTotalPriceResponse>>> findMonthlyTotalPrice(MonthTotalPrice req);
    Uni<ApiResponse<List<CategoriesYearlyTotalPriceResponse>>> findYearlyTotalPrice(Integer year);
}
