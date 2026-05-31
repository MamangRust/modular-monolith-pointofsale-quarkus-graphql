package com.sanedge.service.category.statsbyid;

import java.util.List;

import com.sanedge.domain.requests.category.MonthTotalPriceCategory;
import com.sanedge.domain.requests.category.YearTotalPriceCategory;
import com.sanedge.domain.response.api.ApiResponse;
import com.sanedge.domain.response.category.CategoriesMonthlyTotalPriceResponse;
import com.sanedge.domain.response.category.CategoriesYearlyTotalPriceResponse;

import io.smallrye.mutiny.Uni;

public interface CategoryTotalPriceByIdService {
    Uni<ApiResponse<List<CategoriesMonthlyTotalPriceResponse>>> findMonthlyTotalPriceById(MonthTotalPriceCategory req);
    Uni<ApiResponse<List<CategoriesYearlyTotalPriceResponse>>> findYearlyTotalPriceById(YearTotalPriceCategory req);
}
