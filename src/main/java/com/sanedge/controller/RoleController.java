package com.sanedge.controller;

import java.util.List;

import com.sanedge.domain.requests.role.CreateRoleRequest;
import com.sanedge.domain.requests.role.FindAllRoles;
import com.sanedge.domain.requests.role.UpdateRoleRequest;
import com.sanedge.domain.response.api.ApiResponse;
import com.sanedge.domain.response.api.ApiResponsePagination;
import com.sanedge.domain.response.role.RoleResponse;
import com.sanedge.domain.response.role.RoleResponseDeleteAt;
import com.sanedge.service.role.RoleCommandService;
import com.sanedge.service.role.RoleQueryService;

import io.smallrye.mutiny.Uni;
import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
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
@Path("/api/role")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RolesAllowed({"ADMIN"})
public class RoleController {

    @Inject
    RoleQueryService roleQueryService;

    @Inject
    RoleCommandService roleCommandService;

    @GET
    public Uni<ApiResponsePagination<List<RoleResponse>>> findAll(
            @RestQuery @DefaultValue("") String search,
            @RestQuery @DefaultValue("1") Integer page,
            @RestQuery @DefaultValue("10") Integer pageSize) {
        FindAllRoles req = new FindAllRoles();
        req.setSearch(search);
        req.setPage(page);
        req.setPageSize(pageSize);
        return roleQueryService.findAllPaginated(req);
    }

    @GET
    @Path("/active")
    public Uni<ApiResponsePagination<List<RoleResponseDeleteAt>>> findByActive(
            @RestQuery @DefaultValue("") String search,
            @RestQuery @DefaultValue("1") Integer page,
            @RestQuery @DefaultValue("10") Integer pageSize) {
        FindAllRoles req = new FindAllRoles();
        req.setSearch(search);
        req.setPage(page);
        req.setPageSize(pageSize);
        return roleQueryService.findActivePaginated(req);
    }

    @GET
    @Path("/trashed")
    public Uni<ApiResponsePagination<List<RoleResponseDeleteAt>>> findByTrashed(
            @RestQuery @DefaultValue("") String search,
            @RestQuery @DefaultValue("1") Integer page,
            @RestQuery @DefaultValue("10") Integer pageSize) {
        FindAllRoles req = new FindAllRoles();
        req.setSearch(search);
        req.setPage(page);
        req.setPageSize(pageSize);
        return roleQueryService.findTrashedPaginated(req);
    }

    @GET
    @Path("/{id}")
    public Uni<ApiResponse<RoleResponse>> findById(@PathParam("id") Long id) {
        return roleQueryService.findById(id);
    }

    @POST
    @Path("/create")
    public Uni<ApiResponse<RoleResponse>> createRole(CreateRoleRequest req) {
        return roleCommandService.create(req);
    }

    @POST
    @Path("/update/{id}")
    public Uni<ApiResponse<RoleResponse>> updateRole(
            @PathParam("id") Integer id,
            UpdateRoleRequest req) {
        req.setRoleId(id);
        return roleCommandService.update(req);
    }

    @POST
    @Path("/trashed/{id}")
    public Uni<ApiResponse<RoleResponseDeleteAt>> trashedRole(@PathParam("id") Long id) {
        return roleCommandService.trash(id);
    }

    @POST
    @Path("/restore/{id}")
    public Uni<ApiResponse<RoleResponseDeleteAt>> restoreRole(@PathParam("id") Long id) {
        return roleCommandService.restore(id);
    }

    @DELETE
    @Path("/permanent/{id}")
    public Uni<ApiResponse<Void>> deleteRolePermanent(@PathParam("id") Long id) {
        return roleCommandService.deletePermanent(id);
    }

    @POST
    @Path("/restore/all")
    public Uni<ApiResponse<Void>> restoreAllRoles() {
        return roleCommandService.restoreAllTrashedRoles();
    }

    @POST
    @Path("/permanent/all")
    public Uni<ApiResponse<Void>> deleteAllRolesPermanent() {
        return roleCommandService.deleteAllTrashedRoles();
    }
}
