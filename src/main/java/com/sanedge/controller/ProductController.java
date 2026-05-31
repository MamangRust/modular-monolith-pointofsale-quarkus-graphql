package com.sanedge.controller;

import java.util.List;

import com.sanedge.domain.requests.product.CreateProductRequest;
import com.sanedge.domain.requests.product.FindAllProductByCategoryRequest;
import com.sanedge.domain.requests.product.FindAllProductByMerchantRequest;
import com.sanedge.domain.requests.product.FindAllProductRequest;
import com.sanedge.domain.requests.product.UpdateProductRequest;
import com.sanedge.domain.response.api.ApiResponse;
import com.sanedge.domain.response.api.ApiResponsePagination;
import com.sanedge.domain.response.product.ProductResponse;
import com.sanedge.domain.response.product.ProductResponseDeleteAt;
import com.sanedge.service.product.ProductCommandService;
import com.sanedge.service.product.ProductQueryService;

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
@Path("/api/product")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ProductController {

    @Inject
    ProductQueryService queryService;

    @Inject
    ProductCommandService commandService;

    @GET
    @RolesAllowed({"ADMIN", "STAFF"})
    public Uni<ApiResponsePagination<List<ProductResponse>>> findAll(
            @RestQuery @DefaultValue("") String search,
            @RestQuery @DefaultValue("1") Integer page,
            @RestQuery @DefaultValue("10") Integer pageSize) {
        FindAllProductRequest req = new FindAllProductRequest();
        req.setSearch(search);
        req.setPage(page);
        req.setPageSize(pageSize);
        return queryService.findAll(req);
    }

    @GET
    @Path("/{id}")
    @RolesAllowed({"ADMIN", "STAFF"})
    public Uni<ApiResponse<ProductResponse>> findById(@PathParam("id") Long id) {
        return queryService.findById(id);
    }

    @GET
    @Path("/merchant/{merchant_id}")
    @RolesAllowed({"ADMIN", "STAFF"})
    public Uni<ApiResponsePagination<List<ProductResponse>>> findByMerchant(
            @PathParam("merchant_id") Integer merchantId,
            @RestQuery @DefaultValue("") String search,
            @RestQuery @DefaultValue("0") Integer categoryId,
            @RestQuery @DefaultValue("0") Integer minPrice,
            @RestQuery @DefaultValue("100000") Integer maxPrice,
            @RestQuery @DefaultValue("1") Integer page,
            @RestQuery @DefaultValue("10") Integer pageSize) {
        FindAllProductByMerchantRequest req = new FindAllProductByMerchantRequest();
        req.setMerchantId(merchantId);
        req.setSearch(search);
        req.setCategoryId(categoryId);
        req.setMinPrice(minPrice);
        req.setMaxPrice(maxPrice);
        req.setPage(page);
        req.setPageSize(pageSize);
        return queryService.findByMerchant(req);
    }

    @GET
    @Path("/category/{category_name}")
    @RolesAllowed({"ADMIN", "STAFF"})
    public Uni<ApiResponsePagination<List<ProductResponse>>> findByCategory(
            @PathParam("category_name") String categoryName,
            @RestQuery @DefaultValue("") String search,
            @RestQuery @DefaultValue("0") Integer minPrice,
            @RestQuery @DefaultValue("100000") Integer maxPrice,
            @RestQuery @DefaultValue("1") Integer page,
            @RestQuery @DefaultValue("10") Integer pageSize) {
        FindAllProductByCategoryRequest req = new FindAllProductByCategoryRequest();
        req.setCategoryName(categoryName);
        req.setSearch(search);
        req.setMinPrice(minPrice);
        req.setMaxPrice(maxPrice);
        req.setPage(page);
        req.setPageSize(pageSize);
        return queryService.findByCategoryName(req);
    }

    @GET
    @Path("/active")
    @RolesAllowed({"ADMIN", "STAFF"})
    public Uni<ApiResponsePagination<List<ProductResponseDeleteAt>>> findActive(
            @RestQuery @DefaultValue("") String search,
            @RestQuery @DefaultValue("1") Integer page,
            @RestQuery @DefaultValue("10") Integer pageSize) {
        FindAllProductRequest req = new FindAllProductRequest();
        req.setSearch(search);
        req.setPage(page);
        req.setPageSize(pageSize);
        return queryService.findActiveProducts(req);
    }

    @GET
    @Path("/trashed")
    @RolesAllowed({"ADMIN", "STAFF"})
    public Uni<ApiResponsePagination<List<ProductResponseDeleteAt>>> findTrashed(
            @RestQuery @DefaultValue("") String search,
            @RestQuery @DefaultValue("1") Integer page,
            @RestQuery @DefaultValue("10") Integer pageSize) {
        FindAllProductRequest req = new FindAllProductRequest();
        req.setSearch(search);
        req.setPage(page);
        req.setPageSize(pageSize);
        return queryService.findTrashedProducts(req);
    }

    @POST
    @Path("/create")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @RolesAllowed({"ADMIN"})
    public Uni<ApiResponse<ProductResponse>> createProduct(CreateProductRequest req) {
        return commandService.createProduct(req);
    }

    @POST
    @Path("/update/{id}")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @RolesAllowed({"ADMIN"})
    public Uni<ApiResponse<ProductResponse>> updateProduct(
            @PathParam("id") Integer id,
            UpdateProductRequest req) {
        req.setProductId(id);
        return commandService.updateProduct(req);
    }

    @POST
    @Path("/trashed/{id}")
    @RolesAllowed({"ADMIN"})
    public Uni<ApiResponse<ProductResponseDeleteAt>> trashedProduct(@PathParam("id") Integer id) {
        return commandService.trashedProduct(id);
    }

    @POST
    @Path("/restore/{id}")
    @RolesAllowed({"ADMIN"})
    public Uni<ApiResponse<ProductResponseDeleteAt>> restoreProduct(@PathParam("id") Integer id) {
        return commandService.restoreProduct(id);
    }

    @DELETE
    @Path("/permanent/{id}")
    @RolesAllowed({"ADMIN"})
    public Uni<ApiResponse<Boolean>> deleteProductPermanent(@PathParam("id") Integer id) {
        return commandService.deleteProductPermanent(id);
    }

    @POST
    @Path("/restore/all")
    @RolesAllowed({"ADMIN"})
    public Uni<ApiResponse<Boolean>> restoreAllProducts() {
        return commandService.restoreAllProducts();
    }

    @POST
    @Path("/permanent/all")
    @RolesAllowed({"ADMIN"})
    public Uni<ApiResponse<Boolean>> deleteAllProductsPermanent() {
        return commandService.deleteAllProductsPermanent();
    }
}
