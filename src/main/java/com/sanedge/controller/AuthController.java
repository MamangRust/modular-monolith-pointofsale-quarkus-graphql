package com.sanedge.controller;

import com.sanedge.domain.requests.auth.LoginRequest;
import com.sanedge.domain.requests.auth.RegisterRequest;
import com.sanedge.domain.requests.auth.RefreshTokenRequest;
import com.sanedge.domain.response.TokenResponse;
import com.sanedge.domain.response.api.ApiResponse;
import com.sanedge.domain.response.user.UserResponse;
import com.sanedge.service.AuthService;

import io.smallrye.mutiny.Uni;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@ApplicationScoped
@Path("/api/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AuthController {

    @Inject
    AuthService authService;

    @POST
    @Path("/login")
    @PermitAll
    public Uni<ApiResponse<TokenResponse>> login(LoginRequest loginRequest) {
        return authService.authenticate(loginRequest);
    }

    @POST
    @Path("/register")
    @PermitAll
    public Uni<ApiResponse<UserResponse>> register(RegisterRequest registerRequest) {
        return authService.registerUser(registerRequest);
    }

    @POST
    @Path("/refresh")
    @PermitAll
    public Uni<ApiResponse<TokenResponse>> refresh(RefreshTokenRequest refreshTokenRequest) {
        return authService.refreshToken(refreshTokenRequest.getRefreshToken());
    }

    @GET
    @Path("/me")
    @RolesAllowed({"ADMIN", "STAFF"})
    public Uni<ApiResponse<UserResponse>> me() {
        return authService.getCurrentUser();
    }
}
