package com.sanedge.controller;

import java.util.List;

import com.sanedge.domain.requests.cashier.CreateCashierRequest;
import com.sanedge.domain.requests.cashier.FindAllCashierMerchant;
import com.sanedge.domain.requests.cashier.FindAllCashiers;
import com.sanedge.domain.requests.cashier.MonthCashierIdRequest;
import com.sanedge.domain.requests.cashier.MonthCashierMerchantRequest;
import com.sanedge.domain.requests.cashier.MonthTotalSales;
import com.sanedge.domain.requests.cashier.MonthTotalSalesCashier;
import com.sanedge.domain.requests.cashier.MonthTotalSalesMerchant;
import com.sanedge.domain.requests.cashier.UpdateCashierRequest;
import com.sanedge.domain.requests.cashier.YearCashierIdRequest;
import com.sanedge.domain.requests.cashier.YearCashierMerchantRequest;
import com.sanedge.domain.requests.cashier.YearTotalSalesCashier;
import com.sanedge.domain.requests.cashier.YearTotalSalesMerchant;
import com.sanedge.domain.response.api.ApiResponse;
import com.sanedge.domain.response.api.ApiResponsePagination;
import com.sanedge.domain.response.cashier.CashierResponse;
import com.sanedge.domain.response.cashier.CashierResponseDeleteAt;
import com.sanedge.domain.response.cashier.CashierResponseMonthSales;
import com.sanedge.domain.response.cashier.CashierResponseMonthTotalSales;
import com.sanedge.domain.response.cashier.CashierResponseYearSales;
import com.sanedge.domain.response.cashier.CashierResponseYearTotalSales;
import com.sanedge.service.cashier.CashierCommandService;
import com.sanedge.service.cashier.CashierQueryService;
import com.sanedge.service.cashier.stats.CashierSalesService;
import com.sanedge.service.cashier.stats.CashierTotalSalesService;
import com.sanedge.service.cashier.statsbyid.CashierSalesByIdService;
import com.sanedge.service.cashier.statsbyid.CashierTotalSalesByIdService;
import com.sanedge.service.cashier.statsbymerchant.CashierSalesByMerchantService;
import com.sanedge.service.cashier.statsbymerchant.CashierTotalSalesByMerchantService;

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
@Path("/api/cashier")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CashierController {

    @Inject
    CashierQueryService cashierQueryService;

    @Inject
    CashierCommandService cashierCommandService;

    @Inject
    CashierSalesService cashierSalesService;

    @Inject
    CashierTotalSalesService cashierTotalSalesService;

    @Inject
    CashierSalesByIdService cashierSalesByIdService;

    @Inject
    CashierTotalSalesByIdService cashierTotalSalesByIdService;

    @Inject
    CashierSalesByMerchantService cashierSalesByMerchantService;

    @Inject
    CashierTotalSalesByMerchantService cashierTotalSalesByMerchantService;

    @GET
    @RolesAllowed({"ADMIN", "STAFF"})
    public Uni<ApiResponsePagination<List<CashierResponse>>> findAll(
            @RestQuery @DefaultValue("") String search,
            @RestQuery @DefaultValue("1") Integer page,
            @RestQuery @DefaultValue("10") Integer pageSize) {
        FindAllCashiers req = new FindAllCashiers();
        req.setSearch(search);
        req.setPage(page);
        req.setPageSize(pageSize);
        return cashierQueryService.findAll(req);
    }

    @GET
    @Path("/{id}")
    @RolesAllowed({"ADMIN", "STAFF"})
    public Uni<ApiResponse<CashierResponse>> findById(@PathParam("id") Long id) {
        return cashierQueryService.findById(id);
    }

    @GET
    @Path("/active")
    @RolesAllowed({"ADMIN", "STAFF"})
    public Uni<ApiResponsePagination<List<CashierResponseDeleteAt>>> findByActive(
            @RestQuery @DefaultValue("") String search,
            @RestQuery @DefaultValue("1") Integer page,
            @RestQuery @DefaultValue("10") Integer pageSize) {
        FindAllCashiers req = new FindAllCashiers();
        req.setSearch(search);
        req.setPage(page);
        req.setPageSize(pageSize);
        return cashierQueryService.findByActive(req);
    }

    @GET
    @Path("/trashed")
    @RolesAllowed({"ADMIN", "STAFF"})
    public Uni<ApiResponsePagination<List<CashierResponseDeleteAt>>> findByTrashed(
            @RestQuery @DefaultValue("") String search,
            @RestQuery @DefaultValue("1") Integer page,
            @RestQuery @DefaultValue("10") Integer pageSize) {
        FindAllCashiers req = new FindAllCashiers();
        req.setSearch(search);
        req.setPage(page);
        req.setPageSize(pageSize);
        return cashierQueryService.findByTrashed(req);
    }

    @GET
    @Path("/merchant")
    @RolesAllowed({"ADMIN", "STAFF"})
    public Uni<ApiResponsePagination<List<CashierResponse>>> findByMerchant(
            @RestQuery Integer merchantId,
            @RestQuery @DefaultValue("") String search,
            @RestQuery @DefaultValue("1") Integer page,
            @RestQuery @DefaultValue("10") Integer pageSize) {
        FindAllCashierMerchant req = new FindAllCashierMerchant();
        req.setMerchantId(merchantId);
        req.setSearch(search);
        req.setPage(page);
        req.setPageSize(pageSize);
        return cashierQueryService.findByMerchant(req);
    }

    @GET
    @Path("/monthly-sales")
    @RolesAllowed({"ADMIN", "STAFF"})
    public Uni<ApiResponse<List<CashierResponseMonthSales>>> findMonthSales(@RestQuery Integer year) {
        return cashierSalesService.findMonthlySales(year);
    }

    @GET
    @Path("/yearly-sales")
    @RolesAllowed({"ADMIN", "STAFF"})
    public Uni<ApiResponse<List<CashierResponseYearSales>>> findYearSales(@RestQuery Integer year) {
        return cashierSalesService.findYearlySales(year);
    }

    @GET
    @Path("/monthly-total-sales")
    @RolesAllowed({"ADMIN", "STAFF"})
    public Uni<ApiResponse<List<CashierResponseMonthTotalSales>>> findMonthlyTotalSales(
            @RestQuery Integer year,
            @RestQuery Integer month) {
        MonthTotalSales req = new MonthTotalSales();
        req.setYear(year);
        req.setMonth(month);
        return cashierTotalSalesService.findMonthlyTotalSales(req);
    }

    @GET
    @Path("/yearly-total-sales")
    @RolesAllowed({"ADMIN", "STAFF"})
    public Uni<ApiResponse<List<CashierResponseYearTotalSales>>> findYearTotalSales(@RestQuery Integer year) {
        return cashierTotalSalesService.findYearlyTotalSales(year);
    }

    @GET
    @Path("/mycashier/monthly-sales")
    @RolesAllowed({"ADMIN", "STAFF"})
    public Uni<ApiResponse<List<CashierResponseMonthSales>>> findMonthSalesById(
            @RestQuery Integer cashierId,
            @RestQuery Integer year) {
        MonthCashierIdRequest req = new MonthCashierIdRequest();
        req.setCashierId(cashierId);
        req.setYear(year);
        return cashierSalesByIdService.findMonthlyCashierById(req);
    }

    @GET
    @Path("/mycashier/yearly-sales")
    @RolesAllowed({"ADMIN", "STAFF"})
    public Uni<ApiResponse<List<CashierResponseYearSales>>> findYearSalesById(
            @RestQuery Integer cashierId,
            @RestQuery Integer year) {
        YearCashierIdRequest req = new YearCashierIdRequest();
        req.setCashierId(cashierId);
        req.setYear(year);
        return cashierSalesByIdService.findYearlyCashierById(req);
    }

    @GET
    @Path("/mycashier/monthly-total-sales")
    @RolesAllowed({"ADMIN", "STAFF"})
    public Uni<ApiResponse<List<CashierResponseMonthTotalSales>>> findMonthlyTotalSalesById(
            @RestQuery Integer cashierId,
            @RestQuery Integer year,
            @RestQuery Integer month) {
        MonthTotalSalesCashier req = new MonthTotalSalesCashier();
        req.setCashierId(cashierId);
        req.setYear(year);
        req.setMonth(month);
        return cashierTotalSalesByIdService.findMonthlyTotalSalesById(req);
    }

    @GET
    @Path("/mycashier/yearly-total-sales")
    @RolesAllowed({"ADMIN", "STAFF"})
    public Uni<ApiResponse<List<CashierResponseYearTotalSales>>> findYearlyTotalSalesById(
            @RestQuery Integer cashierId,
            @RestQuery Integer year) {
        YearTotalSalesCashier req = new YearTotalSalesCashier();
        req.setCashierId(cashierId);
        req.setYear(year);
        return cashierTotalSalesByIdService.findYearlyTotalSalesById(req);
    }

    @GET
    @Path("/merchant/monthly-sales")
    @RolesAllowed({"ADMIN", "STAFF"})
    public Uni<ApiResponse<List<CashierResponseMonthSales>>> findMonthSalesByMerchant(
            @RestQuery Integer merchantId,
            @RestQuery Integer year) {
        MonthCashierMerchantRequest req = new MonthCashierMerchantRequest();
        req.setMerchantId(merchantId);
        req.setYear(year);
        return cashierSalesByMerchantService.findMonthlyCashierByMerchant(req);
    }

    @GET
    @Path("/merchant/yearly-sales")
    @RolesAllowed({"ADMIN", "STAFF"})
    public Uni<ApiResponse<List<CashierResponseYearSales>>> findYearSalesByMerchant(
            @RestQuery Integer merchantId,
            @RestQuery Integer year) {
        YearCashierMerchantRequest req = new YearCashierMerchantRequest();
        req.setMerchantId(merchantId);
        req.setYear(year);
        return cashierSalesByMerchantService.findYearlyCashierByMerchant(req);
    }

    @GET
    @Path("/merchant/monthly-total-sales")
    @RolesAllowed({"ADMIN", "STAFF"})
    public Uni<ApiResponse<List<CashierResponseMonthTotalSales>>> findMonthlyTotalSalesByMerchant(
            @RestQuery Integer merchantId,
            @RestQuery Integer year,
            @RestQuery Integer month) {
        MonthTotalSalesMerchant req = new MonthTotalSalesMerchant();
        req.setMerchantId(merchantId);
        req.setYear(year);
        req.setMonth(month);
        return cashierTotalSalesByMerchantService.findMonthlyTotalSalesByMerchant(req);
    }

    @GET
    @Path("/merchant/yearly-total-sales")
    @RolesAllowed({"ADMIN", "STAFF"})
    public Uni<ApiResponse<List<CashierResponseYearTotalSales>>> findYearlyTotalSalesByMerchant(
            @RestQuery Integer merchantId,
            @RestQuery Integer year) {
        YearTotalSalesMerchant req = new YearTotalSalesMerchant();
        req.setMerchantId(merchantId);
        req.setYear(year);
        return cashierTotalSalesByMerchantService.findYearlyTotalSalesByMerchant(req);
    }

    @POST
    @Path("/create")
    @RolesAllowed({"ADMIN"})
    public Uni<ApiResponse<CashierResponse>> createCashier(CreateCashierRequest req) {
        return cashierCommandService.createCashier(req);
    }

    @POST
    @Path("/update/{id}")
    @RolesAllowed({"ADMIN"})
    public Uni<ApiResponse<CashierResponse>> updateCashier(@PathParam("id") Integer id, UpdateCashierRequest req) {
        req.setCashierId(id);
        return cashierCommandService.updateCashier(req);
    }

    @POST
    @Path("/trashed/{id}")
    @RolesAllowed({"ADMIN"})
    public Uni<ApiResponse<CashierResponseDeleteAt>> trashedCashier(@PathParam("id") Long id) {
        return cashierCommandService.trashedCashier(id);
    }

    @POST
    @Path("/restore/{id}")
    @RolesAllowed({"ADMIN"})
    public Uni<ApiResponse<CashierResponseDeleteAt>> restoreCashier(@PathParam("id") Long id) {
        return cashierCommandService.restoreCashier(id);
    }

    @DELETE
    @Path("/permanent/{id}")
    @RolesAllowed({"ADMIN"})
    public Uni<ApiResponse<Boolean>> deleteCashierPermanent(@PathParam("id") Long id) {
        return cashierCommandService.deleteCashierPermanent(id);
    }

    @POST
    @Path("/restore/all")
    @RolesAllowed({"ADMIN"})
    public Uni<ApiResponse<Boolean>> restoreAllCashier() {
        return cashierCommandService.restoreAllCashier();
    }

    @POST
    @Path("/permanent/all")
    @RolesAllowed({"ADMIN"})
    public Uni<ApiResponse<Boolean>> deleteAllCashierPermanent() {
        return cashierCommandService.deleteAllCashierPermanent();
    }
}
