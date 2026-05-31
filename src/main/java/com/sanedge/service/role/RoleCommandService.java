package com.sanedge.service.role;

import com.sanedge.domain.requests.role.CreateRoleRequest;
import com.sanedge.domain.requests.role.UpdateRoleRequest;
import com.sanedge.domain.response.api.ApiResponse;
import com.sanedge.domain.response.role.RoleResponse;
import com.sanedge.domain.response.role.RoleResponseDeleteAt;

import io.smallrye.mutiny.Uni;

public interface RoleCommandService {
    Uni<ApiResponse<RoleResponse>> create(CreateRoleRequest request);
    Uni<ApiResponse<RoleResponse>> update(UpdateRoleRequest request);
    Uni<ApiResponse<RoleResponseDeleteAt>> trash(Long id);
    Uni<ApiResponse<RoleResponseDeleteAt>> restore(Long id);
    Uni<ApiResponse<Void>> deletePermanent(Long id);
    Uni<ApiResponse<Void>> restoreAllTrashedRoles();
    Uni<ApiResponse<Void>> deleteAllTrashedRoles();
}
