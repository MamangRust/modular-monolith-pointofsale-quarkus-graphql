package com.sanedge.controller;

import java.util.List;

import com.sanedge.domain.requests.order.CreateOrderRequest;
import com.sanedge.domain.requests.order.FindAllOrderByMerchantRequest;
import com.sanedge.domain.requests.order.FindAllOrderRequest;
import com.sanedge.domain.requests.order.MonthOrderMerchantRequest;
import com.sanedge.domain.requests.order.MonthTotalRevenue;
import com.sanedge.domain.requests.order.MonthTotalRevenueMerchantRequest;
import com.sanedge.domain.requests.order.UpdateOrderRequest;
import com.sanedge.domain.requests.order.YearOrderMerchantRequest;
import com.sanedge.domain.requests.order.YearTotalRevenueMerchantRequest;
import com.sanedge.domain.response.api.ApiResponse;
import com.sanedge.domain.response.api.ApiResponsePagination;
import com.sanedge.domain.response.order.OrderMonthlyResponse;
import com.sanedge.domain.response.order.OrderMonthlyTotalRevenueResponse;
import com.sanedge.domain.response.order.OrderResponse;
import com.sanedge.domain.response.order.OrderResponseDeleteAt;
import com.sanedge.domain.response.order.OrderYearlyResponse;
import com.sanedge.domain.response.order.OrderYearlyTotalRevenueResponse;
import com.sanedge.service.order.OrderCommandService;
import com.sanedge.service.order.OrderQueryService;
import com.sanedge.service.order.stats.OrderSoldoutService;
import com.sanedge.service.order.stats.OrderTotalRevenueService;
import com.sanedge.service.order.statsbymerchant.OrderSoldOutByMerchantService;
import com.sanedge.service.order.statsbymerchant.OrderTotalRevenueByMerchantService;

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
@Path("/api/order")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class OrderController {

    @Inject
    OrderQueryService orderQueryService;

    @Inject
    OrderCommandService orderCommandService;

    @Inject
    OrderSoldoutService orderSoldoutService;

    @Inject
    OrderTotalRevenueService orderTotalRevenueService;

    @Inject
    OrderSoldOutByMerchantService orderSoldOutByMerchantService;

    @Inject
    OrderTotalRevenueByMerchantService orderTotalRevenueByMerchantService;

    @GET
    @RolesAllowed({"ADMIN", "STAFF"})
    public Uni<ApiResponsePagination<List<OrderResponse>>> findAll(
            @RestQuery @DefaultValue("") String search,
            @RestQuery @DefaultValue("1") Integer page,
            @RestQuery @DefaultValue("10") Integer pageSize) {
        FindAllOrderRequest req = new FindAllOrderRequest();
        req.setSearch(search);
        req.setPage(page);
        req.setPageSize(pageSize);
        return orderQueryService.findAll(req);
    }

    @GET
    @Path("/{id}")
    @RolesAllowed({"ADMIN", "STAFF"})
    public Uni<ApiResponse<OrderResponse>> findById(@PathParam("id") Integer id) {
        return orderQueryService.findById(id);
    }

    @GET
    @Path("/active")
    @RolesAllowed({"ADMIN", "STAFF"})
    public Uni<ApiResponsePagination<List<OrderResponseDeleteAt>>> findByActive(
            @RestQuery @DefaultValue("") String search,
            @RestQuery @DefaultValue("1") Integer page,
            @RestQuery @DefaultValue("10") Integer pageSize) {
        FindAllOrderRequest req = new FindAllOrderRequest();
        req.setSearch(search);
        req.setPage(page);
        req.setPageSize(pageSize);
        return orderQueryService.findByActive(req);
    }

    @GET
    @Path("/trashed")
    @RolesAllowed({"ADMIN", "STAFF"})
    public Uni<ApiResponsePagination<List<OrderResponseDeleteAt>>> findByTrashed(
            @RestQuery @DefaultValue("") String search,
            @RestQuery @DefaultValue("1") Integer page,
            @RestQuery @DefaultValue("10") Integer pageSize) {
        FindAllOrderRequest req = new FindAllOrderRequest();
        req.setSearch(search);
        req.setPage(page);
        req.setPageSize(pageSize);
        return orderQueryService.findByTrashed(req);
    }

    @GET
    @Path("/merchant/{merchant_id}")
    @RolesAllowed({"ADMIN", "STAFF"})
    public Uni<ApiResponsePagination<List<OrderResponse>>> findByMerchant(
            @PathParam("merchant_id") Integer merchantId,
            @RestQuery @DefaultValue("") String search,
            @RestQuery @DefaultValue("1") Integer page,
            @RestQuery @DefaultValue("10") Integer pageSize) {
        FindAllOrderByMerchantRequest req = new FindAllOrderByMerchantRequest();
        req.setMerchantId(merchantId);
        req.setSearch(search);
        req.setPage(page);
        req.setPageSize(pageSize);
        return orderQueryService.findByMerchantId(req);
    }

    @GET
    @Path("/monthly-revenue")
    @RolesAllowed({"ADMIN", "STAFF"})
    public Uni<ApiResponse<List<OrderMonthlyResponse>>> findMonthlyRevenue(
            @RestQuery Integer yearMonth) {
        return orderSoldoutService.findMonthlyOrders(yearMonth);
    }

    @GET
    @Path("/yearly-revenue")
    @RolesAllowed({"ADMIN", "STAFF"})
    public Uni<ApiResponse<List<OrderYearlyResponse>>> findYearlyRevenue(
            @RestQuery Integer year) {
        return orderSoldoutService.findYearlyOrders(year);
    }

    @GET
    @Path("/monthly-total-revenue")
    @RolesAllowed({"ADMIN", "STAFF"})
    public Uni<ApiResponse<List<OrderMonthlyTotalRevenueResponse>>> findMonthlyTotalRevenue(
            @RestQuery Integer year,
            @RestQuery Integer month) {
        MonthTotalRevenue req = new MonthTotalRevenue();
        req.setYear(year);
        req.setMonth(month);
        return orderTotalRevenueService.findMonthlyStats(req);
    }

    @GET
    @Path("/yearly-total-revenue")
    @RolesAllowed({"ADMIN", "STAFF"})
    public Uni<ApiResponse<List<OrderYearlyTotalRevenueResponse>>> findYearlyTotalRevenue(
            @RestQuery Integer year) {
        return orderTotalRevenueService.findYearlyStats(year);
    }

    @GET
    @Path("/merchant/monthly-revenue")
    @RolesAllowed({"ADMIN", "STAFF"})
    public Uni<ApiResponse<List<OrderMonthlyResponse>>> findMonthlyRevenueByMerchant(
            @RestQuery Integer merchantId,
            @RestQuery Integer year) {
        MonthOrderMerchantRequest req = new MonthOrderMerchantRequest();
        req.setMerchantId(merchantId);
        req.setYear(year);
        return orderSoldOutByMerchantService.findMonthlyOrdersByMerchant(req);
    }

    @GET
    @Path("/merchant/yearly-revenue")
    @RolesAllowed({"ADMIN", "STAFF"})
    public Uni<ApiResponse<List<OrderYearlyResponse>>> findYearlyRevenueByMerchant(
            @RestQuery Integer merchantId,
            @RestQuery Integer year) {
        YearOrderMerchantRequest req = new YearOrderMerchantRequest();
        req.setMerchantId(merchantId);
        req.setYear(year);
        return orderSoldOutByMerchantService.findYearlyOrdersByMerchant(req);
    }

    @GET
    @Path("/merchant/monthly-total-revenue")
    @RolesAllowed({"ADMIN", "STAFF"})
    public Uni<ApiResponse<List<OrderMonthlyTotalRevenueResponse>>> findMonthlyTotalRevenueByMerchant(
            @RestQuery Integer merchantId,
            @RestQuery Integer year,
            @RestQuery Integer month) {
        MonthTotalRevenueMerchantRequest req = new MonthTotalRevenueMerchantRequest();
        req.setMerchantId(merchantId);
        req.setYear(year);
        req.setMonth(month);
        return orderTotalRevenueByMerchantService.findMonthlyStatsByMerchant(req);
    }

    @GET
    @Path("/merchant/yearly-total-revenue")
    @RolesAllowed({"ADMIN", "STAFF"})
    public Uni<ApiResponse<List<OrderYearlyTotalRevenueResponse>>> findYearlyTotalRevenueByMerchant(
            @RestQuery Integer merchantId,
            @RestQuery Integer year) {
        YearTotalRevenueMerchantRequest req = new YearTotalRevenueMerchantRequest();
        req.setMerchantId(merchantId);
        req.setYear(year);
        return orderTotalRevenueByMerchantService.findYearlyStatsByMerchant(req);
    }

    @POST
    @Path("/create")
    @RolesAllowed({"ADMIN"})
    public Uni<ApiResponse<OrderResponse>> create(CreateOrderRequest req) {
        return orderCommandService.create(req);
    }

    @POST
    @Path("/update/{id}")
    @RolesAllowed({"ADMIN"})
    public Uni<ApiResponse<OrderResponse>> update(
            @PathParam("id") Integer id,
            UpdateOrderRequest req) {
        req.setOrderId(id);
        return orderCommandService.update(req);
    }

    @POST
    @Path("/trashed/{id}")
    @RolesAllowed({"ADMIN"})
    public Uni<ApiResponse<OrderResponseDeleteAt>> trashedOrder(@PathParam("id") Integer id) {
        return orderCommandService.trash(id);
    }

    @POST
    @Path("/restore/{id}")
    @RolesAllowed({"ADMIN"})
    public Uni<ApiResponse<OrderResponseDeleteAt>> restoreOrder(@PathParam("id") Integer id) {
        return orderCommandService.restore(id);
    }

    @DELETE
    @Path("/permanent/{id}")
    @RolesAllowed({"ADMIN"})
    public Uni<ApiResponse<Boolean>> deleteOrderPermanent(@PathParam("id") Integer id) {
        return orderCommandService.delete(id);
    }

    @POST
    @Path("/restore/all")
    @RolesAllowed({"ADMIN"})
    public Uni<ApiResponse<Boolean>> restoreAllOrders() {
        return orderCommandService.restoreAll();
    }

    @POST
    @Path("/permanent/all")
    @RolesAllowed({"ADMIN"})
    public Uni<ApiResponse<Boolean>> deleteAllOrdersPermanent() {
        return orderCommandService.deleteAll();
    }
}
