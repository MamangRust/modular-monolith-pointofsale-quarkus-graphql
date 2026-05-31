package com.sanedge.controller;

import java.util.List;

import com.sanedge.domain.requests.transactions.CreateTransactionRequest;
import com.sanedge.domain.requests.transactions.FindAllTransactionByMerchantRequest;
import com.sanedge.domain.requests.transactions.FindAllTransactionRequest;
import com.sanedge.domain.requests.transactions.MonthAmountTransactionMerchant;
import com.sanedge.domain.requests.transactions.MonthAmountTransactionRequest;
import com.sanedge.domain.requests.transactions.MonthMethodTransactionMerchantRequest;
import com.sanedge.domain.requests.transactions.MonthMethodTransactionRequest;
import com.sanedge.domain.requests.transactions.UpdateTransactionRequest;
import com.sanedge.domain.requests.transactions.YearAmountTransactionMerchant;
import com.sanedge.domain.requests.transactions.YearMethodTransactionMerchantRequest;
import com.sanedge.domain.response.api.ApiResponse;
import com.sanedge.domain.response.api.ApiResponsePagination;
import com.sanedge.domain.response.transaction.TransactionMonthlyAmountFailedResponse;
import com.sanedge.domain.response.transaction.TransactionMonthlyAmountSuccessResponse;
import com.sanedge.domain.response.transaction.TransactionMonthlyMethodResponse;
import com.sanedge.domain.response.transaction.TransactionResponse;
import com.sanedge.domain.response.transaction.TransactionResponseDeleteAt;
import com.sanedge.domain.response.transaction.TransactionYearlyAmountFailedResponse;
import com.sanedge.domain.response.transaction.TransactionYearlyAmountSuccessResponse;
import com.sanedge.domain.response.transaction.TransactionYearlyMethodResponse;
import com.sanedge.service.transaction.TransactionCommandService;
import com.sanedge.service.transaction.TransactionQueryService;
import com.sanedge.service.transaction.stats.TransactionAmountService;
import com.sanedge.service.transaction.stats.TransactionMethodService;
import com.sanedge.service.transaction.statsbymerchant.TransactionAmountByMerchantService;
import com.sanedge.service.transaction.statsbymerchant.TransactionMethodByMerchantService;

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
@Path("/api/transaction")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class TransactionController {

    @Inject
    TransactionQueryService transactionQueryService;

    @Inject
    TransactionCommandService transactionCommandService;

    @Inject
    TransactionAmountService transactionAmountService;

    @Inject
    TransactionMethodService transactionMethodService;

    @Inject
    TransactionAmountByMerchantService transactionAmountByMerchantService;

    @Inject
    TransactionMethodByMerchantService transactionMethodByMerchantService;

    @GET
    @RolesAllowed({"ADMIN", "STAFF"})
    public Uni<ApiResponsePagination<List<TransactionResponse>>> findAllTransactions(
            @RestQuery @DefaultValue("") String search,
            @RestQuery @DefaultValue("1") Integer page,
            @RestQuery @DefaultValue("10") Integer pageSize) {
        FindAllTransactionRequest req = new FindAllTransactionRequest();
        req.setSearch(search);
        req.setPage(page);
        req.setPageSize(pageSize);
        return transactionQueryService.findAllTransactions(req);
    }

    @GET
    @Path("/active")
    @RolesAllowed({"ADMIN", "STAFF"})
    public Uni<ApiResponsePagination<List<TransactionResponseDeleteAt>>> findActiveTransactions(
            @RestQuery @DefaultValue("") String search,
            @RestQuery @DefaultValue("1") Integer page,
            @RestQuery @DefaultValue("10") Integer pageSize) {
        FindAllTransactionRequest req = new FindAllTransactionRequest();
        req.setSearch(search);
        req.setPage(page);
        req.setPageSize(pageSize);
        return transactionQueryService.findByActive(req);
    }

    @GET
    @Path("/trashed")
    @RolesAllowed({"ADMIN", "STAFF"})
    public Uni<ApiResponsePagination<List<TransactionResponseDeleteAt>>> findTrashedTransactions(
            @RestQuery @DefaultValue("") String search,
            @RestQuery @DefaultValue("1") Integer page,
            @RestQuery @DefaultValue("10") Integer pageSize) {
        FindAllTransactionRequest req = new FindAllTransactionRequest();
        req.setSearch(search);
        req.setPage(page);
        req.setPageSize(pageSize);
        return transactionQueryService.findByTrashed(req);
    }

    @GET
    @Path("/{id}")
    @RolesAllowed({"ADMIN", "STAFF"})
    public Uni<ApiResponse<TransactionResponse>> findTransactionById(@PathParam("id") Integer id) {
        return transactionQueryService.findById(id);
    }

    @GET
    @Path("/merchant/{merchantId}")
    @RolesAllowed({"ADMIN", "STAFF"})
    public Uni<ApiResponsePagination<List<TransactionResponse>>> findByMerchant(
            @PathParam("merchantId") Integer merchantId,
            @RestQuery @DefaultValue("") String search,
            @RestQuery @DefaultValue("1") Integer page,
            @RestQuery @DefaultValue("10") Integer pageSize) {
        FindAllTransactionByMerchantRequest req = new FindAllTransactionByMerchantRequest();
        req.setMerchantId(merchantId);
        req.setSearch(search);
        req.setPage(page);
        req.setPageSize(pageSize);
        return transactionQueryService.findByMerchant(req);
    }

    @GET
    @Path("/monthly-success")
    @RolesAllowed({"ADMIN", "STAFF"})
    public Uni<ApiResponse<List<TransactionMonthlyAmountSuccessResponse>>> getMonthlyAmountSuccess(
            @RestQuery Integer year,
            @RestQuery Integer month) {
        MonthAmountTransactionRequest req = new MonthAmountTransactionRequest();
        req.setYear(year);
        req.setMonth(month);
        return transactionAmountService.findMonthlyAmountSuccess(req);
    }

    @GET
    @Path("/yearly-success")
    @RolesAllowed({"ADMIN", "STAFF"})
    public Uni<ApiResponse<List<TransactionYearlyAmountSuccessResponse>>> getYearlyAmountSuccess(
            @RestQuery Integer year) {
        return transactionAmountService.findYearlyAmountSuccess(year);
    }

    @GET
    @Path("/monthly-failed")
    @RolesAllowed({"ADMIN", "STAFF"})
    public Uni<ApiResponse<List<TransactionMonthlyAmountFailedResponse>>> getMonthlyAmountFailed(
            @RestQuery Integer year,
            @RestQuery Integer month) {
        MonthAmountTransactionRequest req = new MonthAmountTransactionRequest();
        req.setYear(year);
        req.setMonth(month);
        return transactionAmountService.findMonthlyAmountFailed(req);
    }

    @GET
    @Path("/yearly-failed")
    @RolesAllowed({"ADMIN", "STAFF"})
    public Uni<ApiResponse<List<TransactionYearlyAmountFailedResponse>>> getYearlyAmountFailed(
            @RestQuery Integer year) {
        return transactionAmountService.findYearlyAmountFailed(year);
    }

    @GET
    @Path("/merchant/monthly-success")
    @RolesAllowed({"ADMIN", "STAFF"})
    public Uni<ApiResponse<List<TransactionMonthlyAmountSuccessResponse>>> getMonthlyAmountSuccessByMerchant(
            @RestQuery Integer merchantId,
            @RestQuery Integer year,
            @RestQuery Integer month) {
        MonthAmountTransactionMerchant req = new MonthAmountTransactionMerchant();
        req.setMerchantId(merchantId);
        req.setYear(year);
        req.setMonth(month);
        return transactionAmountByMerchantService.findMonthlyAmountSuccessByMerchant(req);
    }

    @GET
    @Path("/merchant/yearly-success")
    @RolesAllowed({"ADMIN", "STAFF"})
    public Uni<ApiResponse<List<TransactionYearlyAmountSuccessResponse>>> getYearlyAmountSuccessByMerchant(
            @RestQuery Integer merchantId,
            @RestQuery Integer year) {
        YearAmountTransactionMerchant req = new YearAmountTransactionMerchant();
        req.setMerchantId(merchantId);
        req.setYear(year);
        return transactionAmountByMerchantService.findYearlyAmountSuccessByMerchant(req);
    }

    @GET
    @Path("/merchant/monthly-failed")
    @RolesAllowed({"ADMIN", "STAFF"})
    public Uni<ApiResponse<List<TransactionMonthlyAmountFailedResponse>>> getMonthlyAmountFailedByMerchant(
            @RestQuery Integer merchantId,
            @RestQuery Integer year,
            @RestQuery Integer month) {
        MonthAmountTransactionMerchant req = new MonthAmountTransactionMerchant();
        req.setMerchantId(merchantId);
        req.setYear(year);
        req.setMonth(month);
        return transactionAmountByMerchantService.findMonthlyAmountFailedByMerchant(req);
    }

    @GET
    @Path("/merchant/yearly-failed")
    @RolesAllowed({"ADMIN", "STAFF"})
    public Uni<ApiResponse<List<TransactionYearlyAmountFailedResponse>>> getYearlyAmountFailedByMerchant(
            @RestQuery Integer merchantId,
            @RestQuery Integer year) {
        YearAmountTransactionMerchant req = new YearAmountTransactionMerchant();
        req.setMerchantId(merchantId);
        req.setYear(year);
        return transactionAmountByMerchantService.findYearlyAmountFailedByMerchant(req);
    }

    @GET
    @Path("/monthly-method-success")
    @RolesAllowed({"ADMIN", "STAFF"})
    public Uni<ApiResponse<List<TransactionMonthlyMethodResponse>>> getMonthlyMethodSuccess(
            @RestQuery Integer year,
            @RestQuery Integer month) {
        MonthMethodTransactionRequest req = new MonthMethodTransactionRequest();
        req.setYear(year);
        req.setMonth(month);
        return transactionMethodService.findMonthlyMethodSuccess(req);
    }

    @GET
    @Path("/yearly-method-success")
    @RolesAllowed({"ADMIN", "STAFF"})
    public Uni<ApiResponse<List<TransactionYearlyMethodResponse>>> getYearlyMethodSuccess(
            @RestQuery Integer year) {
        return transactionMethodService.findYearlyMethodSuccess(year);
    }

    @GET
    @Path("/monthly-method-failed")
    @RolesAllowed({"ADMIN", "STAFF"})
    public Uni<ApiResponse<List<TransactionMonthlyMethodResponse>>> getMonthlyMethodFailed(
            @RestQuery Integer year,
            @RestQuery Integer month) {
        MonthMethodTransactionRequest req = new MonthMethodTransactionRequest();
        req.setYear(year);
        req.setMonth(month);
        return transactionMethodService.findMonthlyMethodFailed(req);
    }

    @GET
    @Path("/yearly-method-failed")
    @RolesAllowed({"ADMIN", "STAFF"})
    public Uni<ApiResponse<List<TransactionYearlyMethodResponse>>> getYearlyMethodFailed(
            @RestQuery Integer year) {
        return transactionMethodService.findYearlyMethodFailed(year);
    }

    @GET
    @Path("/merchant/monthly-method-success")
    @RolesAllowed({"ADMIN", "STAFF"})
    public Uni<ApiResponse<List<TransactionMonthlyMethodResponse>>> getMonthlyMethodByMerchantSuccess(
            @RestQuery Integer merchantId,
            @RestQuery Integer year,
            @RestQuery Integer month) {
        MonthMethodTransactionMerchantRequest req = new MonthMethodTransactionMerchantRequest();
        req.setMerchantId(merchantId);
        req.setYear(year);
        req.setMonth(month);
        return transactionMethodByMerchantService.findMonthlyMethodByMerchantSuccess(req);
    }

    @GET
    @Path("/merchant/yearly-method-success")
    @RolesAllowed({"ADMIN", "STAFF"})
    public Uni<ApiResponse<List<TransactionYearlyMethodResponse>>> getYearlyMethodByMerchantSuccess(
            @RestQuery Integer merchantId,
            @RestQuery Integer year) {
        YearMethodTransactionMerchantRequest req = new YearMethodTransactionMerchantRequest();
        req.setMerchantId(merchantId);
        req.setYear(year);
        return transactionMethodByMerchantService.findYearlyMethodByMerchantSuccess(req);
    }

    @GET
    @Path("/merchant/monthly-method-failed")
    @RolesAllowed({"ADMIN", "STAFF"})
    public Uni<ApiResponse<List<TransactionMonthlyMethodResponse>>> getMonthlyMethodByMerchantFailed(
            @RestQuery Integer merchantId,
            @RestQuery Integer year,
            @RestQuery Integer month) {
        MonthMethodTransactionMerchantRequest req = new MonthMethodTransactionMerchantRequest();
        req.setMerchantId(merchantId);
        req.setYear(year);
        req.setMonth(month);
        return transactionMethodByMerchantService.findMonthlyMethodByMerchantFailed(req);
    }

    @GET
    @Path("/merchant/yearly-method-failed")
    @RolesAllowed({"ADMIN", "STAFF"})
    public Uni<ApiResponse<List<TransactionYearlyMethodResponse>>> getYearlyMethodByMerchantFailed(
            @RestQuery Integer merchantId,
            @RestQuery Integer year) {
        YearMethodTransactionMerchantRequest req = new YearMethodTransactionMerchantRequest();
        req.setMerchantId(merchantId);
        req.setYear(year);
        return transactionMethodByMerchantService.findYearlyMethodByMerchantFailed(req);
    }

    @POST
    @Path("/create")
    @RolesAllowed({"ADMIN"})
    public Uni<ApiResponse<TransactionResponse>> createTransaction(CreateTransactionRequest request) {
        return transactionCommandService.create(request);
    }

    @POST
    @Path("/update/{id}")
    @RolesAllowed({"ADMIN"})
    public Uni<ApiResponse<TransactionResponse>> updateTransaction(
            @PathParam("id") Integer id,
            UpdateTransactionRequest request) {
        request.setTransactionID(id);
        return transactionCommandService.update(request);
    }

    @POST
    @Path("/trashed/{id}")
    @RolesAllowed({"ADMIN"})
    public Uni<ApiResponse<TransactionResponseDeleteAt>> trashTransaction(@PathParam("id") Integer id) {
        return transactionCommandService.trash(id);
    }

    @POST
    @Path("/restore/{id}")
    @RolesAllowed({"ADMIN"})
    public Uni<ApiResponse<TransactionResponseDeleteAt>> restoreTransaction(@PathParam("id") Integer id) {
        return transactionCommandService.restore(id);
    }

    @DELETE
    @Path("/permanent/{id}")
    @RolesAllowed({"ADMIN"})
    public Uni<ApiResponse<Boolean>> deleteTransaction(@PathParam("id") Integer id) {
        return transactionCommandService.delete(id);
    }

    @POST
    @Path("/restore/all")
    @RolesAllowed({"ADMIN"})
    public Uni<ApiResponse<Boolean>> restoreAllTrashedTransactions() {
        return transactionCommandService.restoreAll();
    }

    @POST
    @Path("/permanent/all")
    @RolesAllowed({"ADMIN"})
    public Uni<ApiResponse<Boolean>> deleteAllTrashedTransactions() {
        return transactionCommandService.deleteAll();
    }
}
