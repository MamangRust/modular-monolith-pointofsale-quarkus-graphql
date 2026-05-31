package com.sanedge.service.category.statsbymerchant;

import java.util.List;

import com.sanedge.domain.requests.category.MonthTotalPriceMerchant;
import com.sanedge.domain.requests.category.YearTotalPriceMerchant;
import com.sanedge.domain.response.api.ApiResponse;
import com.sanedge.domain.response.category.CategoriesMonthlyTotalPriceResponse;
import com.sanedge.domain.response.category.CategoriesYearlyTotalPriceResponse;

import io.smallrye.mutiny.Uni;

public interface CategoryTotalPriceByMerchantService {
    Uni<ApiResponse<List<CategoriesMonthlyTotalPriceResponse>>> findMonthlyTotalPriceByMerchant(MonthTotalPriceMerchant req);
    Uni<ApiResponse<List<CategoriesYearlyTotalPriceResponse>>> findYearlyTotalPriceByMerchant(YearTotalPriceMerchant req);
}
