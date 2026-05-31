package com.sanedge.controller;

import java.util.List;

import com.sanedge.domain.requests.auth.RegisterRequest;
import com.sanedge.domain.requests.user.FindAllUsers;
import com.sanedge.domain.requests.user.UpdateUserRequest;
import com.sanedge.domain.response.api.ApiResponse;
import com.sanedge.domain.response.api.ApiResponsePagination;
import com.sanedge.domain.response.user.UserResponse;
import com.sanedge.domain.response.user.UserResponseDeleteAt;
import com.sanedge.service.user.UserCommandService;
import com.sanedge.service.user.UserQueryService;

import io.smallrye.mutiny.Uni;
import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.jboss.resteasy.reactive.RestQuery;

@ApplicationScoped
@Path("/api/user")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RolesAllowed({"ADMIN"})
public class UserController {

    @Inject
    UserQueryService userQueryService;

    @Inject
    UserCommandService userCommandService;

    @GET
    public Uni<ApiResponsePagination<List<UserResponse>>> findAll(
            @RestQuery @DefaultValue("") String search,
            @RestQuery @DefaultValue("1") Integer page,
            @RestQuery @DefaultValue("10") Integer pageSize) {
        FindAllUsers req = new FindAllUsers();
        req.setSearch(search);
        req.setPage(page);
        req.setPageSize(pageSize);
        return userQueryService.findAllPaginated(req);
    }

    @GET
    @Path("/active")
    public Uni<ApiResponsePagination<List<UserResponseDeleteAt>>> findByActive(
            @RestQuery @DefaultValue("") String search,
            @RestQuery @DefaultValue("1") Integer page,
            @RestQuery @DefaultValue("10") Integer pageSize) {
        FindAllUsers req = new FindAllUsers();
        req.setSearch(search);
        req.setPage(page);
        req.setPageSize(pageSize);
        return userQueryService.findActivePaginated(req);
    }

    @GET
    @Path("/trashed")
    public Uni<ApiResponsePagination<List<UserResponseDeleteAt>>> findByTrashed(
            @RestQuery @DefaultValue("") String search,
            @RestQuery @DefaultValue("1") Integer page,
            @RestQuery @DefaultValue("10") Integer pageSize) {
        FindAllUsers req = new FindAllUsers();
        req.setSearch(search);
        req.setPage(page);
        req.setPageSize(pageSize);
        return userQueryService.findTrashedPaginated(req);
    }

    @GET
    @Path("/{id}")
    public Uni<ApiResponse<UserResponse>> findById(@PathParam("id") Long id) {
        return userQueryService.findById(id);
    }

    @POST
    @Path("/create")
    public Uni<ApiResponse<UserResponse>> createUser(RegisterRequest req) {
        return userCommandService.createUser(req);
    }

    @POST
    @Path("/update/{id}")
    public Uni<ApiResponse<UserResponse>> updateUser(
            @PathParam("id") Integer id,
            @Valid UpdateUserRequest req) {
        req.setId(id);
        return userCommandService.updateUser(req);
    }

    @POST
    @Path("/trashed/{id}")
    public Uni<ApiResponse<UserResponseDeleteAt>> trashedUser(@PathParam("id") Long id) {
        return userCommandService.trashed(id);
    }

    @POST
    @Path("/restore/{id}")
    public Uni<ApiResponse<UserResponseDeleteAt>> restoreUser(@PathParam("id") Long id) {
        return userCommandService.restore(id);
    }

    @DELETE
    @Path("/permanent/{id}")
    public Uni<ApiResponse<Void>> deleteUserPermanent(@PathParam("id") Long id) {
        return userCommandService.deletePermanent(id);
    }

    @POST
    @Path("/restore/all")
    public Uni<ApiResponse<Void>> restoreAllUsers() {
        return userCommandService.restoreAllTrashedUsers();
    }

    @POST
    @Path("/permanent/all")
    public Uni<ApiResponse<Void>> deleteAllUsersPermanent() {
        return userCommandService.deleteAllTrashedUsers();
    }
}
