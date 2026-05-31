package com.sanedge.service.user;

import com.sanedge.domain.requests.auth.RegisterRequest;
import com.sanedge.domain.requests.user.UpdateUserRequest;
import com.sanedge.domain.response.api.ApiResponse;
import com.sanedge.domain.response.user.UserResponse;
import com.sanedge.domain.response.user.UserResponseDeleteAt;

import io.smallrye.mutiny.Uni;
import jakarta.validation.Valid;

public interface UserCommandService {
    Uni<ApiResponse<UserResponse>> createUser(RegisterRequest request);
    Uni<ApiResponse<UserResponse>> updateUser(@Valid UpdateUserRequest request);
    Uni<ApiResponse<UserResponseDeleteAt>> trashed(Long id);
    Uni<ApiResponse<UserResponseDeleteAt>> restore(Long id);
    Uni<ApiResponse<Void>> deletePermanent(Long id);
    Uni<ApiResponse<Void>> restoreAllTrashedUsers();
    Uni<ApiResponse<Void>> deleteAllTrashedUsers();
}
