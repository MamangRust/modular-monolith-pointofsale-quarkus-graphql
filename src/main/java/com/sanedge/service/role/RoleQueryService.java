package com.sanedge.service.role;

import java.util.List;

import com.sanedge.domain.requests.role.FindAllRoles;
import com.sanedge.domain.response.api.ApiResponse;
import com.sanedge.domain.response.api.ApiResponsePagination;
import com.sanedge.domain.response.role.RoleResponse;
import com.sanedge.domain.response.role.RoleResponseDeleteAt;

import io.smallrye.mutiny.Uni;

public interface RoleQueryService {
    Uni<ApiResponsePagination<List<RoleResponse>>> findAllPaginated(FindAllRoles request);
    Uni<ApiResponsePagination<List<RoleResponseDeleteAt>>> findActivePaginated(FindAllRoles request);
    Uni<ApiResponsePagination<List<RoleResponseDeleteAt>>> findTrashedPaginated(FindAllRoles request);
    Uni<ApiResponse<RoleResponse>> findById(Long id);
}
