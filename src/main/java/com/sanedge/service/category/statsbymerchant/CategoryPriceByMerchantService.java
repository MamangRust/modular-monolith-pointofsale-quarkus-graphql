package com.sanedge.service.category.statsbymerchant;

import java.util.List;

import com.sanedge.domain.requests.category.MonthPriceMerchant;
import com.sanedge.domain.requests.category.YearPriceMerchant;
import com.sanedge.domain.response.api.ApiResponse;
import com.sanedge.domain.response.category.CategoriesMonthPriceResponse;
import com.sanedge.domain.response.category.CategoriesYearPriceResponse;

import io.smallrye.mutiny.Uni;

public interface CategoryPriceByMerchantService {
    Uni<ApiResponse<List<CategoriesMonthPriceResponse>>> findMonthPriceByMerchant(MonthPriceMerchant req);
    Uni<ApiResponse<List<CategoriesYearPriceResponse>>> findYearPriceByMerchant(YearPriceMerchant req);
}
