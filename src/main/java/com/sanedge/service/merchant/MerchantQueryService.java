package com.sanedge.service.merchant;

import java.util.List;

import com.sanedge.domain.requests.merchant.FindAllMerchants;
import com.sanedge.domain.response.api.ApiResponse;
import com.sanedge.domain.response.api.ApiResponsePagination;
import com.sanedge.domain.response.merchant.MerchantResponse;
import com.sanedge.domain.response.merchant.MerchantResponseDeleteAt;

import io.smallrye.mutiny.Uni;

public interface MerchantQueryService {
    Uni<ApiResponsePagination<List<MerchantResponse>>> findAll(FindAllMerchants req);
    Uni<ApiResponsePagination<List<MerchantResponseDeleteAt>>> findByActive(FindAllMerchants req);
    Uni<ApiResponsePagination<List<MerchantResponseDeleteAt>>> findByTrashed(FindAllMerchants req);
    Uni<ApiResponse<MerchantResponse>> findById(Integer merchantId);
}
