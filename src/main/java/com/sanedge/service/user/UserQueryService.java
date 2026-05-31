package com.sanedge.service.user;

import java.util.List;

import com.sanedge.domain.requests.user.FindAllUsers;
import com.sanedge.domain.response.api.ApiResponse;
import com.sanedge.domain.response.api.ApiResponsePagination;
import com.sanedge.domain.response.user.UserResponse;
import com.sanedge.domain.response.user.UserResponseDeleteAt;

import io.smallrye.mutiny.Uni;

public interface UserQueryService {
    Uni<ApiResponsePagination<List<UserResponse>>> findAllPaginated(FindAllUsers request);
    Uni<ApiResponsePagination<List<UserResponseDeleteAt>>> findActivePaginated(FindAllUsers request);
    Uni<ApiResponsePagination<List<UserResponseDeleteAt>>> findTrashedPaginated(FindAllUsers request);
    Uni<ApiResponse<UserResponse>> findById(Long id);
}
