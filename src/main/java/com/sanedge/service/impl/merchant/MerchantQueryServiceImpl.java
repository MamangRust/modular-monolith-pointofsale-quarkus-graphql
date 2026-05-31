package com.sanedge.service.impl.merchant;

import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sanedge.config.RedisService;
import com.sanedge.domain.requests.merchant.FindAllMerchants;
import com.sanedge.domain.response.api.ApiResponse;
import com.sanedge.domain.response.api.ApiResponsePagination;
import com.sanedge.domain.response.api.PagedResult;
import com.sanedge.domain.response.api.PaginationMeta;
import com.sanedge.domain.response.merchant.MerchantResponse;
import com.sanedge.domain.response.merchant.MerchantResponseDeleteAt;
import com.sanedge.repository.merchant.MerchantQueryRepository;
import com.sanedge.service.merchant.MerchantQueryService;

import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.api.common.AttributeKey;
import io.opentelemetry.api.common.Attributes;
import io.opentelemetry.api.metrics.DoubleHistogram;
import io.opentelemetry.api.metrics.LongCounter;
import io.opentelemetry.api.metrics.Meter;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.SpanKind;
import io.opentelemetry.api.trace.StatusCode;
import io.opentelemetry.api.trace.Tracer;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class MerchantQueryServiceImpl implements MerchantQueryService {
    private static final Logger logger = LoggerFactory.getLogger(MerchantQueryServiceImpl.class);

    MerchantQueryRepository merchantQueryRepository;
    OpenTelemetry openTelemetry;
    RedisService redisService;
    ObjectMapper objectMapper;

    private final Tracer tracer;
    private final LongCounter requestsTotal;
    private final DoubleHistogram requestDurationSeconds;

    private static final long LIST_CACHE_TTL_SECONDS = 300; // 5 minutes

    @Inject
    public MerchantQueryServiceImpl(MerchantQueryRepository merchantQueryRepository,
                                    OpenTelemetry openTelemetry,
                                    RedisService redisService,
                                    ObjectMapper objectMapper) {
        this.merchantQueryRepository = merchantQueryRepository;
        this.openTelemetry = openTelemetry;
        this.redisService = redisService;
        this.objectMapper = objectMapper;
        this.tracer = openTelemetry.getTracer("merchant-query-service", "1.0.0");
        Meter meter = openTelemetry.getMeter("merchant-query-service");

        this.requestsTotal = meter.counterBuilder("requests_total")
                .setDescription("Total number of requests")
                .build();
        this.requestDurationSeconds = meter.histogramBuilder("request_duration_seconds")
                .setDescription("Request duration in seconds")
                .setUnit("s")
                .build();
    }

    private String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            logger.error("Error serializing object to JSON", e);
            throw new RuntimeException("Failed to serialize object", e);
        }
    }

    private <T> T fromJson(String json, TypeReference<T> typeReference) {
        try {
            return objectMapper.readValue(json, typeReference);
        } catch (JsonProcessingException e) {
            logger.error("Error deserializing JSON with TypeReference", e);
            throw new RuntimeException("Failed to deserialize JSON", e);
        }
    }

    @Override
    public Uni<ApiResponsePagination<List<MerchantResponse>>> findAll(FindAllMerchants req) {
        String cacheKey = String.format("merchants:all:%d:%d:%s", req.getPage(), req.getPageSize(),
                req.getSearch() != null ? req.getSearch() : "");

        return redisService.getReactive(cacheKey)
                .chain(cachedJson -> {
                    if (cachedJson != null) {
                        logger.info("Cache HIT for key: {}", cacheKey);
                        ApiResponsePagination<List<MerchantResponse>> response = fromJson(cachedJson,
                                new TypeReference<ApiResponsePagination<List<MerchantResponse>>>() {});
                        return Uni.createFrom().item(response);
                    }

                    logger.info("Cache MISS for key: {}. Fetching from DB.", cacheKey);
                    long startTime = System.currentTimeMillis();
                    Span span = tracer.spanBuilder("findAllMerchants")
                            .setSpanKind(SpanKind.SERVER)
                            .setAttribute("service.name", "merchant-service")
                            .setAttribute("operation", "find_all_merchants")
                            .startSpan();

                    return merchantQueryRepository.findMerchants(req)
                            .chain(pagedResult -> {
                                ApiResponsePagination<List<MerchantResponse>> response = buildPaginatedResponse(
                                        pagedResult, req, "Merchants retrieved successfully", MerchantResponse::from);

                                return redisService.setWithExpirationReactive(cacheKey, toJson(response), LIST_CACHE_TTL_SECONDS)
                                        .map(v -> {
                                            span.setStatus(StatusCode.OK);
                                            requestsTotal.add(1, Attributes.of(
                                                    AttributeKey.stringKey("operation"), "find_all_merchants",
                                                    AttributeKey.stringKey("status"), "success"));
                                            logger.info("✅ Found {} merchants", pagedResult.getData().size());
                                            return response;
                                        });
                            })
                            .onFailure().recoverWithItem(e -> {
                                logger.error("💥 Failed to fetch merchants: {}", e.getMessage(), e);
                                span.recordException(e);
                                span.setStatus(StatusCode.ERROR, e.getMessage());

                                requestsTotal.add(1, Attributes.of(
                                        AttributeKey.stringKey("operation"), "find_all_merchants",
                                        AttributeKey.stringKey("status"), "failed",
                                        AttributeKey.stringKey("error_type"), e.getClass().getSimpleName()));

                                return new ApiResponsePagination<>("error", "Failed to retrieve merchants: " + e.getMessage(),
                                        Collections.emptyList(), null);
                            })
                            .eventually(() -> {
                                span.end();
                                double duration = (System.currentTimeMillis() - startTime) / 1000.0;
                                requestDurationSeconds.record(duration, Attributes.of(
                                        AttributeKey.stringKey("operation"), "find_all_merchants"));
                            });
                });
    }

    @Override
    public Uni<ApiResponsePagination<List<MerchantResponseDeleteAt>>> findByActive(FindAllMerchants req) {
        String cacheKey = String.format("merchants:active:%d:%d:%s", req.getPage(), req.getPageSize(),
                req.getSearch() != null ? req.getSearch() : "");

        return redisService.getReactive(cacheKey)
                .chain(cachedJson -> {
                    if (cachedJson != null) {
                        logger.info("Cache HIT for key: {}", cacheKey);
                        ApiResponsePagination<List<MerchantResponseDeleteAt>> response = fromJson(cachedJson,
                                new TypeReference<ApiResponsePagination<List<MerchantResponseDeleteAt>>>() {});
                        return Uni.createFrom().item(response);
                    }

                    logger.info("Cache MISS for key: {}. Fetching from DB.", cacheKey);
                    long startTime = System.currentTimeMillis();
                    Span span = tracer.spanBuilder("findActiveMerchants")
                            .setSpanKind(SpanKind.SERVER)
                            .setAttribute("service.name", "merchant-service")
                            .setAttribute("operation", "find_active_merchants")
                            .startSpan();

                    return merchantQueryRepository.findActiveMerchants(req)
                            .chain(pagedResult -> {
                                ApiResponsePagination<List<MerchantResponseDeleteAt>> response = buildPaginatedResponse(
                                        pagedResult, req, "Active merchants retrieved successfully", MerchantResponseDeleteAt::from);

                                return redisService.setWithExpirationReactive(cacheKey, toJson(response), LIST_CACHE_TTL_SECONDS)
                                        .map(v -> {
                                            span.setStatus(StatusCode.OK);
                                            requestsTotal.add(1, Attributes.of(
                                                    AttributeKey.stringKey("operation"), "find_active_merchants",
                                                    AttributeKey.stringKey("status"), "success"));
                                            logger.info("✅ Found {} active merchants", pagedResult.getData().size());
                                            return response;
                                        });
                            })
                            .onFailure().recoverWithItem(e -> {
                                logger.error("💥 Failed to fetch active merchants: {}", e.getMessage(), e);
                                span.recordException(e);
                                span.setStatus(StatusCode.ERROR, e.getMessage());

                                requestsTotal.add(1, Attributes.of(
                                        AttributeKey.stringKey("operation"), "find_active_merchants",
                                        AttributeKey.stringKey("status"), "failed",
                                        AttributeKey.stringKey("error_type"), e.getClass().getSimpleName()));

                                return new ApiResponsePagination<>("error", "Failed to retrieve active merchants: " + e.getMessage(),
                                        Collections.emptyList(), null);
                            })
                            .eventually(() -> {
                                span.end();
                                double duration = (System.currentTimeMillis() - startTime) / 1000.0;
                                requestDurationSeconds.record(duration, Attributes.of(
                                        AttributeKey.stringKey("operation"), "find_active_merchants"));
                            });
                });
    }

    @Override
    public Uni<ApiResponsePagination<List<MerchantResponseDeleteAt>>> findByTrashed(FindAllMerchants req) {
        String cacheKey = String.format("merchants:trashed:%d:%d:%s", req.getPage(), req.getPageSize(),
                req.getSearch() != null ? req.getSearch() : "");

        return redisService.getReactive(cacheKey)
                .chain(cachedJson -> {
                    if (cachedJson != null) {
                        logger.info("Cache HIT for key: {}", cacheKey);
                        ApiResponsePagination<List<MerchantResponseDeleteAt>> response = fromJson(cachedJson,
                                new TypeReference<ApiResponsePagination<List<MerchantResponseDeleteAt>>>() {});
                        return Uni.createFrom().item(response);
                    }

                    logger.info("Cache MISS for key: {}. Fetching from DB.", cacheKey);
                    long startTime = System.currentTimeMillis();
                    Span span = tracer.spanBuilder("findTrashedMerchants")
                            .setSpanKind(SpanKind.SERVER)
                            .setAttribute("service.name", "merchant-service")
                            .setAttribute("operation", "find_trashed_merchants")
                            .startSpan();

                    return merchantQueryRepository.findTrashedMerchants(req)
                            .chain(pagedResult -> {
                                ApiResponsePagination<List<MerchantResponseDeleteAt>> response = buildPaginatedResponse(
                                        pagedResult, req, "Trashed merchants retrieved successfully", MerchantResponseDeleteAt::from);

                                return redisService.setWithExpirationReactive(cacheKey, toJson(response), LIST_CACHE_TTL_SECONDS)
                                        .map(v -> {
                                            span.setStatus(StatusCode.OK);
                                            requestsTotal.add(1, Attributes.of(
                                                    AttributeKey.stringKey("operation"), "find_trashed_merchants",
                                                    AttributeKey.stringKey("status"), "success"));
                                            logger.info("✅ Found {} trashed merchants", pagedResult.getData().size());
                                            return response;
                                        });
                            })
                            .onFailure().recoverWithItem(e -> {
                                logger.error("💥 Failed to fetch trashed merchants: {}", e.getMessage(), e);
                                span.recordException(e);
                                span.setStatus(StatusCode.ERROR, e.getMessage());

                                requestsTotal.add(1, Attributes.of(
                                        AttributeKey.stringKey("operation"), "find_trashed_merchants",
                                        AttributeKey.stringKey("status"), "failed",
                                        AttributeKey.stringKey("error_type"), e.getClass().getSimpleName()));

                                return new ApiResponsePagination<>("error", "Failed to retrieve trashed merchants: " + e.getMessage(),
                                        Collections.emptyList(), null);
                            })
                            .eventually(() -> {
                                span.end();
                                double duration = (System.currentTimeMillis() - startTime) / 1000.0;
                                requestDurationSeconds.record(duration, Attributes.of(
                                        AttributeKey.stringKey("operation"), "find_trashed_merchants"));
                            });
                });
    }

    @Override
    public Uni<ApiResponse<MerchantResponse>> findById(Integer merchantId) {
        logger.info("🔍 Fetching merchant by ID: {}", merchantId);

        if (merchantId == null) {
            return Uni.createFrom().item(new ApiResponse<>("error", "Merchant ID must not be null", (MerchantResponse) null));
        }

        String cacheKey = "merchants:id:" + merchantId;

        return redisService.getReactive(cacheKey)
                .chain(cachedJson -> {
                    if (cachedJson != null) {
                        logger.info("Cache HIT for key: {}", cacheKey);
                        MerchantResponse cachedResponse = fromJson(cachedJson, new TypeReference<MerchantResponse>() {});
                        return Uni.createFrom().item(ApiResponse.success("Merchant retrieved successfully", cachedResponse));
                    }

                    logger.info("Cache MISS for key: {}. Fetching from DB.", cacheKey);
                    long startTime = System.currentTimeMillis();
                    Span span = tracer.spanBuilder("findMerchantById")
                            .setSpanKind(SpanKind.SERVER)
                            .setAttribute("service.name", "merchant-service")
                            .setAttribute("operation", "find_merchant_by_id")
                            .setAttribute("merchantId", merchantId)
                            .startSpan();

                    return merchantQueryRepository.findMerchantById(merchantId.longValue())
                            .chain(merchant -> {
                                if (merchant == null) {
                                    logger.warn("❌ Merchant not found with ID: {}", merchantId);
                                    span.setStatus(StatusCode.ERROR, "Merchant not found");
                                    requestsTotal.add(1, Attributes.of(
                                            AttributeKey.stringKey("operation"), "find_merchant_by_id",
                                            AttributeKey.stringKey("status"), "failed",
                                            AttributeKey.stringKey("error_type"), "not_found"));
                                    return Uni.createFrom().item(new ApiResponse<>("error", "Merchant not found", (MerchantResponse) null));
                                }

                                MerchantResponse merchantResponse = MerchantResponse.from(merchant);

                                return redisService.setReactive(cacheKey, toJson(merchantResponse))
                                        .map(v -> {
                                            span.setStatus(StatusCode.OK);
                                            requestsTotal.add(1, Attributes.of(
                                                    AttributeKey.stringKey("operation"), "find_merchant_by_id",
                                                    AttributeKey.stringKey("status"), "success"));
                                            logger.info("✅ Found merchant with ID: {}", merchantId);
                                            return ApiResponse.success("Merchant retrieved successfully", merchantResponse);
                                        });
                            })
                            .onFailure().recoverWithItem(e -> {
                                logger.error("💥 Failed to fetch merchant by ID: {}", merchantId, e);
                                span.recordException(e);
                                span.setStatus(StatusCode.ERROR, e.getMessage());

                                requestsTotal.add(1, Attributes.of(
                                        AttributeKey.stringKey("operation"), "find_merchant_by_id",
                                        AttributeKey.stringKey("status"), "failed",
                                        AttributeKey.stringKey("error_type"), e.getClass().getSimpleName()));

                                return new ApiResponse<>("error", "Failed to retrieve merchant: " + e.getMessage(), (MerchantResponse) null);
                            })
                            .eventually(() -> {
                                span.end();
                                double duration = (System.currentTimeMillis() - startTime) / 1000.0;
                                requestDurationSeconds.record(duration, Attributes.of(
                                        AttributeKey.stringKey("operation"), "find_merchant_by_id"));
                            });
                });
    }

    private <T, R> ApiResponsePagination<List<R>> buildPaginatedResponse(PagedResult<T> pagedResult,
                                                                         FindAllMerchants request,
                                                                         String successMessage,
                                                                         Function<T, R> mapper) {
        List<R> data = pagedResult.getData().stream()
                .map(mapper)
                .collect(Collectors.toList());

        int totalRecords = pagedResult.getTotalRecords();
        int size = request.getPageSize() > 0 ? request.getPageSize() : 1;
        int totalPages = (int) Math.ceil((double) totalRecords / size);

        PaginationMeta pagination = new PaginationMeta(request.getPage(), size, totalPages, totalRecords);

        return new ApiResponsePagination<>("success", successMessage, data, pagination);
    }
}
