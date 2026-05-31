package com.sanedge.controller;

import java.util.List;

import com.sanedge.domain.requests.category.CreateCategoryRequest;
import com.sanedge.domain.requests.category.FindAllCategory;
import com.sanedge.domain.requests.category.MonthPriceId;
import com.sanedge.domain.requests.category.MonthPriceMerchant;
import com.sanedge.domain.requests.category.MonthTotalPrice;
import com.sanedge.domain.requests.category.MonthTotalPriceCategory;
import com.sanedge.domain.requests.category.MonthTotalPriceMerchant;
import com.sanedge.domain.requests.category.UpdateCategoryRequest;
import com.sanedge.domain.requests.category.YearPriceId;
import com.sanedge.domain.requests.category.YearPriceMerchant;
import com.sanedge.domain.requests.category.YearTotalPriceCategory;
import com.sanedge.domain.requests.category.YearTotalPriceMerchant;
import com.sanedge.domain.response.api.ApiResponse;
import com.sanedge.domain.response.api.ApiResponsePagination;
import com.sanedge.domain.response.category.CategoriesMonthPriceResponse;
import com.sanedge.domain.response.category.CategoriesMonthlyTotalPriceResponse;
import com.sanedge.domain.response.category.CategoriesYearPriceResponse;
import com.sanedge.domain.response.category.CategoriesYearlyTotalPriceResponse;
import com.sanedge.domain.response.category.CategoryResponse;
import com.sanedge.domain.response.category.CategoryResponseDeleteAt;
import com.sanedge.service.category.CategoryCommandService;
import com.sanedge.service.category.CategoryQueryService;
import com.sanedge.service.category.stats.CategoryPriceService;
import com.sanedge.service.category.stats.CategoryTotalPriceService;
import com.sanedge.service.category.statsbyid.CategoryPriceByIdService;
import com.sanedge.service.category.statsbyid.CategoryTotalPriceByIdService;
import com.sanedge.service.category.statsbymerchant.CategoryPriceByMerchantService;
import com.sanedge.service.category.statsbymerchant.CategoryTotalPriceByMerchantService;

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
@Path("/api/category")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CategoryController {

    @Inject
    CategoryQueryService categoryQueryService;

    @Inject
    CategoryCommandService categoryCommandService;

    @Inject
    CategoryTotalPriceService categoryTotalPriceService;

    @Inject
    CategoryTotalPriceByMerchantService categoryTotalPriceByMerchantService;

    @Inject
    CategoryTotalPriceByIdService categoryTotalPriceByIdService;

    @Inject
    CategoryPriceService categoryPriceService;

    @Inject
    CategoryPriceByMerchantService categoryPriceByMerchantService;

    @Inject
    CategoryPriceByIdService categoryPriceByIdService;

    @GET
    public Uni<ApiResponsePagination<List<CategoryResponse>>> findAll(
            @RestQuery @DefaultValue("") String search,
            @RestQuery @DefaultValue("1") Integer page,
            @RestQuery @DefaultValue("10") Integer pageSize) {
        FindAllCategory req = new FindAllCategory();
        req.setSearch(search);
        req.setPage(page);
        req.setPageSize(pageSize);
        return categoryQueryService.findAll(req);
    }

    @GET
    @Path("/active")
    public Uni<ApiResponsePagination<List<CategoryResponseDeleteAt>>> findByActive(
            @RestQuery @DefaultValue("") String search,
            @RestQuery @DefaultValue("1") Integer page,
            @RestQuery @DefaultValue("10") Integer pageSize) {
        FindAllCategory req = new FindAllCategory();
        req.setSearch(search);
        req.setPage(page);
        req.setPageSize(pageSize);
        return categoryQueryService.findByActive(req);
    }

    @GET
    @Path("/trashed")
    public Uni<ApiResponsePagination<List<CategoryResponseDeleteAt>>> findByTrashed(
            @RestQuery @DefaultValue("") String search,
            @RestQuery @DefaultValue("1") Integer page,
            @RestQuery @DefaultValue("10") Integer pageSize) {
        FindAllCategory req = new FindAllCategory();
        req.setSearch(search);
        req.setPage(page);
        req.setPageSize(pageSize);
        return categoryQueryService.findByTrashed(req);
    }

    @GET
    @Path("/{id}")
    public Uni<ApiResponse<CategoryResponse>> findById(@PathParam("id") Integer id) {
        return categoryQueryService.findById(id);
    }

    @GET
    @Path("/monthly-total-pricing")
    public Uni<ApiResponse<List<CategoriesMonthlyTotalPriceResponse>>> findMonthTotalPrice(
            @RestQuery Integer year,
            @RestQuery Integer month) {
        MonthTotalPrice req = new MonthTotalPrice();
        req.setYear(year);
        req.setMonth(month);
        return categoryTotalPriceService.findMonthlyTotalPrice(req);
    }

    @GET
    @Path("/yearly-total-pricing")
    public Uni<ApiResponse<List<CategoriesYearlyTotalPriceResponse>>> findYearTotalPrice(
            @RestQuery Integer year) {
        return categoryTotalPriceService.findYearlyTotalPrice(year);
    }

    @GET
    @Path("/merchant/monthly-total-pricing")
    public Uni<ApiResponse<List<CategoriesMonthlyTotalPriceResponse>>> findMonthTotalPriceByMerchant(
            @RestQuery Integer merchantId,
            @RestQuery Integer year,
            @RestQuery Integer month) {
        MonthTotalPriceMerchant req = new MonthTotalPriceMerchant();
        req.setMerchantId(merchantId);
        req.setYear(year);
        req.setMonth(month);
        return categoryTotalPriceByMerchantService.findMonthlyTotalPriceByMerchant(req);
    }

    @GET
    @Path("/merchant/yearly-total-pricing")
    public Uni<ApiResponse<List<CategoriesYearlyTotalPriceResponse>>> findYearTotalPriceByMerchant(
            @RestQuery Integer merchantId,
            @RestQuery Integer year) {
        YearTotalPriceMerchant req = new YearTotalPriceMerchant();
        req.setMerchantId(merchantId);
        req.setYear(year);
        return categoryTotalPriceByMerchantService.findYearlyTotalPriceByMerchant(req);
    }

    @GET
    @Path("/mycategory/monthly-total-pricing")
    public Uni<ApiResponse<List<CategoriesMonthlyTotalPriceResponse>>> findMonthTotalPriceById(
            @RestQuery Integer categoryId,
            @RestQuery Integer year,
            @RestQuery Integer month) {
        MonthTotalPriceCategory req = new MonthTotalPriceCategory();
        req.setCategoryId(categoryId);
        req.setYear(year);
        req.setMonth(month);
        return categoryTotalPriceByIdService.findMonthlyTotalPriceById(req);
    }

    @GET
    @Path("/mycategory/yearly-total-pricing")
    public Uni<ApiResponse<List<CategoriesYearlyTotalPriceResponse>>> findYearTotalPriceById(
            @RestQuery Integer categoryId,
            @RestQuery Integer year) {
        YearTotalPriceCategory req = new YearTotalPriceCategory();
        req.setCategoryId(categoryId);
        req.setYear(year);
        return categoryTotalPriceByIdService.findYearlyTotalPriceById(req);
    }

    @GET
    @Path("/monthly-pricing")
    public Uni<ApiResponse<List<CategoriesMonthPriceResponse>>> findMonthPrice(
            @RestQuery Integer year) {
        return categoryPriceService.findMonthPrice(year);
    }

    @GET
    @Path("/yearly-pricing")
    public Uni<ApiResponse<List<CategoriesYearPriceResponse>>> findYearPrice(
            @RestQuery Integer year) {
        return categoryPriceService.findYearPrice(year);
    }

    @GET
    @Path("/merchant/monthly-pricing")
    public Uni<ApiResponse<List<CategoriesMonthPriceResponse>>> findMonthPriceByMerchant(
            @RestQuery Integer merchantId,
            @RestQuery Integer year) {
        MonthPriceMerchant req = new MonthPriceMerchant();
        req.setMerchantId(merchantId);
        req.setYear(year);
        return categoryPriceByMerchantService.findMonthPriceByMerchant(req);
    }

    @GET
    @Path("/merchant/yearly-pricing")
    public Uni<ApiResponse<List<CategoriesYearPriceResponse>>> findYearPriceByMerchant(
            @RestQuery Integer merchantId,
            @RestQuery Integer year) {
        YearPriceMerchant req = new YearPriceMerchant();
        req.setMerchantId(merchantId);
        req.setYear(year);
        return categoryPriceByMerchantService.findYearPriceByMerchant(req);
    }

    @GET
    @Path("/mycategory/monthly-pricing")
    public Uni<ApiResponse<List<CategoriesMonthPriceResponse>>> findMonthPriceById(
            @RestQuery Integer categoryId,
            @RestQuery Integer year) {
        MonthPriceId req = new MonthPriceId();
        req.setCategoryId(categoryId);
        req.setYear(year);
        return categoryPriceByIdService.findMonthPriceById(req);
    }

    @GET
    @Path("/mycategory/yearly-pricing")
    public Uni<ApiResponse<List<CategoriesYearPriceResponse>>> findYearPriceById(
            @RestQuery Integer categoryId,
            @RestQuery Integer year) {
        YearPriceId req = new YearPriceId();
        req.setCategoryId(categoryId);
        req.setYear(year);
        return categoryPriceByIdService.findYearPriceById(req);
    }

    @POST
    @Path("/create")
    @RolesAllowed({"ADMIN"})
    public Uni<ApiResponse<CategoryResponse>> createCategory(CreateCategoryRequest req) {
        return categoryCommandService.createCategory(req);
    }

    @POST
    @Path("/update/{id}")
    @RolesAllowed({"ADMIN"})
    public Uni<ApiResponse<CategoryResponse>> updateCategory(
            @PathParam("id") Integer id,
            UpdateCategoryRequest req) {
        req.setCategoryId(id);
        return categoryCommandService.updateCategory(req);
    }

    @POST
    @Path("/trashed/{id}")
    @RolesAllowed({"ADMIN"})
    public Uni<ApiResponse<CategoryResponseDeleteAt>> trashedCategory(@PathParam("id") Integer id) {
        return categoryCommandService.trashedCategory(id);
    }

    @POST
    @Path("/restore/{id}")
    @RolesAllowed({"ADMIN"})
    public Uni<ApiResponse<CategoryResponseDeleteAt>> restoreCategory(@PathParam("id") Integer id) {
        return categoryCommandService.restoreCategory(id);
    }

    @DELETE
    @Path("/permanent/{id}")
    @RolesAllowed({"ADMIN"})
    public Uni<ApiResponse<Boolean>> deleteCategoryPermanent(@PathParam("id") Integer id) {
        return categoryCommandService.deleteCategoryPermanent(id);
    }

    @POST
    @Path("/restore/all")
    @RolesAllowed({"ADMIN"})
    public Uni<ApiResponse<Boolean>> restoreAllCategories() {
        return categoryCommandService.restoreAllCategories();
    }

    @POST
    @Path("/permanent/all")
    @RolesAllowed({"ADMIN"})
    public Uni<ApiResponse<Boolean>> deleteAllCategoriesPermanent() {
        return categoryCommandService.deleteAllCategoriesPermanent();
    }
}
