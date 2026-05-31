package com.sanedge.controller;

import java.util.List;

import com.sanedge.domain.requests.merchant.CreateMerchantRequest;
import com.sanedge.domain.requests.merchant.FindAllMerchants;
import com.sanedge.domain.requests.merchant.UpdateMerchantRequest;
import com.sanedge.domain.response.api.ApiResponse;
import com.sanedge.domain.response.api.ApiResponsePagination;
import com.sanedge.domain.response.merchant.MerchantResponse;
import com.sanedge.domain.response.merchant.MerchantResponseDeleteAt;
import com.sanedge.service.merchant.MerchantCommandService;
import com.sanedge.service.merchant.MerchantQueryService;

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
@Path("/api/merchant")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class MerchantController {

    @Inject
    MerchantQueryService merchantQueryService;

    @Inject
    MerchantCommandService merchantCommandService;

    @GET
    @RolesAllowed({"ADMIN", "STAFF"})
    public Uni<ApiResponsePagination<List<MerchantResponse>>> findAll(
            @RestQuery @DefaultValue("") String search,
            @RestQuery @DefaultValue("1") Integer page,
            @RestQuery @DefaultValue("10") Integer pageSize) {
        FindAllMerchants req = new FindAllMerchants();
        req.setSearch(search);
        req.setPage(page);
        req.setPageSize(pageSize);
        return merchantQueryService.findAll(req);
    }

    @GET
    @Path("/active")
    @RolesAllowed({"ADMIN", "STAFF"})
    public Uni<ApiResponsePagination<List<MerchantResponseDeleteAt>>> findByActive(
            @RestQuery @DefaultValue("") String search,
            @RestQuery @DefaultValue("1") Integer page,
            @RestQuery @DefaultValue("10") Integer pageSize) {
        FindAllMerchants req = new FindAllMerchants();
        req.setSearch(search);
        req.setPage(page);
        req.setPageSize(pageSize);
        return merchantQueryService.findByActive(req);
    }

    @GET
    @Path("/trashed")
    @RolesAllowed({"ADMIN", "STAFF"})
    public Uni<ApiResponsePagination<List<MerchantResponseDeleteAt>>> findByTrashed(
            @RestQuery @DefaultValue("") String search,
            @RestQuery @DefaultValue("1") Integer page,
            @RestQuery @DefaultValue("10") Integer pageSize) {
        FindAllMerchants req = new FindAllMerchants();
        req.setSearch(search);
        req.setPage(page);
        req.setPageSize(pageSize);
        return merchantQueryService.findByTrashed(req);
    }

    @GET
    @Path("/{id}")
    @RolesAllowed({"ADMIN", "STAFF"})
    public Uni<ApiResponse<MerchantResponse>> findById(@PathParam("id") Integer id) {
        return merchantQueryService.findById(id);
    }

    @POST
    @Path("/create")
    @RolesAllowed({"ADMIN"})
    public Uni<ApiResponse<MerchantResponse>> createMerchant(CreateMerchantRequest req) {
        return merchantCommandService.createMerchant(req);
    }

    @POST
    @Path("/update/{id}")
    @RolesAllowed({"ADMIN"})
    public Uni<ApiResponse<MerchantResponse>> updateMerchant(
            @PathParam("id") Integer id,
            UpdateMerchantRequest req) {
        req.setMerchantId(id);
        return merchantCommandService.updateMerchant(req);
    }

    @POST
    @Path("/trashed/{id}")
    @RolesAllowed({"ADMIN"})
    public Uni<ApiResponse<MerchantResponseDeleteAt>> trashedMerchant(@PathParam("id") Integer id) {
        return merchantCommandService.trashedMerchant(id);
    }

    @POST
    @Path("/restore/{id}")
    @RolesAllowed({"ADMIN"})
    public Uni<ApiResponse<MerchantResponseDeleteAt>> restoreMerchant(@PathParam("id") Integer id) {
        return merchantCommandService.restoreMerchant(id);
    }

    @DELETE
    @Path("/permanent/{id}")
    @RolesAllowed({"ADMIN"})
    public Uni<ApiResponse<Boolean>> deleteMerchantPermanent(@PathParam("id") Integer id) {
        return merchantCommandService.deleteMerchantPermanent(id);
    }

    @POST
    @Path("/restore/all")
    @RolesAllowed({"ADMIN"})
    public Uni<ApiResponse<Boolean>> restoreAllMerchant() {
        return merchantCommandService.restoreAllMerchant();
    }

    @POST
    @Path("/permanent/all")
    @RolesAllowed({"ADMIN"})
    public Uni<ApiResponse<Boolean>> deleteAllMerchantPermanent() {
        return merchantCommandService.deleteAllMerchantPermanent();
    }
}
