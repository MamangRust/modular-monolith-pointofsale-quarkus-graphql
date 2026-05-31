package com.sanedge.service.category.statsbyid;

import java.util.List;

import com.sanedge.domain.requests.category.MonthPriceId;
import com.sanedge.domain.requests.category.YearPriceId;
import com.sanedge.domain.response.api.ApiResponse;
import com.sanedge.domain.response.category.CategoriesMonthPriceResponse;
import com.sanedge.domain.response.category.CategoriesYearPriceResponse;

import io.smallrye.mutiny.Uni;

public interface CategoryPriceByIdService {
    Uni<ApiResponse<List<CategoriesMonthPriceResponse>>> findMonthPriceById(MonthPriceId req);
    Uni<ApiResponse<List<CategoriesYearPriceResponse>>> findYearPriceById(YearPriceId req);
}
