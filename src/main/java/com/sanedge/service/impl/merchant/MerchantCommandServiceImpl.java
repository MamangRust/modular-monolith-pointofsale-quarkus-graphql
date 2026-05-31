package com.sanedge.service.impl.merchant;

import java.sql.Timestamp;
import java.time.LocalDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.sanedge.config.RedisService;
import com.sanedge.domain.requests.merchant.CreateMerchantRequest;
import com.sanedge.domain.requests.merchant.UpdateMerchantRequest;
import com.sanedge.domain.response.api.ApiResponse;
import com.sanedge.domain.response.merchant.MerchantResponse;
import com.sanedge.domain.response.merchant.MerchantResponseDeleteAt;
import com.sanedge.entity.Merchant;
import com.sanedge.entity.User;
import com.sanedge.exception.ResourceNotFoundException;
import com.sanedge.repository.UserRepository;
import com.sanedge.repository.merchant.MerchantCommandRepository;
import com.sanedge.repository.merchant.MerchantQueryRepository;
import com.sanedge.service.merchant.MerchantCommandService;

import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.api.common.AttributeKey;
import io.opentelemetry.api.common.Attributes;
import io.opentelemetry.api.metrics.DoubleHistogram;
import io.opentelemetry.api.metrics.LongCounter;
import io.opentelemetry.api.metrics.Meter;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.SpanKind;
import io.opentelemetry.api.trace.StatusCode;
import io.quarkus.hibernate.reactive.panache.common.WithTransaction;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class MerchantCommandServiceImpl implements MerchantCommandService {
    private static final Logger logger = LoggerFactory.getLogger(MerchantCommandServiceImpl.class);

    MerchantCommandRepository merchantCommandRepository;
    MerchantQueryRepository merchantQueryRepository;
    UserRepository userRepository;
    OpenTelemetry openTelemetry;
    RedisService redisService;

    private final Tracer tracer;
    private final LongCounter requestsTotal;
    private final DoubleHistogram requestDurationSeconds;

    @Inject
    public MerchantCommandServiceImpl(MerchantCommandRepository merchantCommandRepository,
                                     MerchantQueryRepository merchantQueryRepository,
                                     UserRepository userRepository,
                                     OpenTelemetry openTelemetry,
                                     RedisService redisService) {
        this.merchantCommandRepository = merchantCommandRepository;
        this.merchantQueryRepository = merchantQueryRepository;
        this.userRepository = userRepository;
        this.openTelemetry = openTelemetry;
        this.redisService = redisService;
        this.tracer = openTelemetry.getTracer("merchant-command-service", "1.0.0");
        Meter meter = openTelemetry.getMeter("merchant-command-service");

        this.requestsTotal = meter.counterBuilder("requests_total")
                .setDescription("Total number of requests")
                .build();
        this.requestDurationSeconds = meter.histogramBuilder("request_duration_seconds")
                .setDescription("Request duration in seconds")
                .setUnit("s")
                .build();
    }

    @Override
    @WithTransaction
    public Uni<ApiResponse<MerchantResponse>> createMerchant(CreateMerchantRequest req) {
        long startTime = System.currentTimeMillis();
        Span span = tracer.spanBuilder("createMerchant")
                .setSpanKind(SpanKind.SERVER)
                .setAttribute("service.name", "merchant-service")
                .setAttribute("operation", "create_merchant")
                .setAttribute("merchant.name", req.getName())
                .startSpan();

        logger.info("🆕 Creating merchant: {}", req.getName());

        Uni<User> userCheckUni = req.getUserId() != null ?
                userRepository.findById(req.getUserId())
                        .onItem().ifNull().failWith(() -> new ResourceNotFoundException("User not found with id " + req.getUserId()))
                : Uni.createFrom().nullItem();

        return userCheckUni
                .chain(user -> {
                    Merchant merchant = Merchant.fromCreateRequest(req);
                    merchant.setCreatedAt(Timestamp.valueOf(LocalDateTime.now()));
                    merchant.setUpdatedAt(Timestamp.valueOf(LocalDateTime.now()));
                    return merchantCommandRepository.persist(merchant);
                })
                .map(saved -> {
                    span.setStatus(StatusCode.OK);
                    requestsTotal.add(1, Attributes.of(
                            AttributeKey.stringKey("operation"), "create_merchant",
                            AttributeKey.stringKey("status"), "success"));

                    logger.info("✅ Merchant created successfully with name={}", saved.getName());
                    return ApiResponse.success("Merchant created successfully", MerchantResponse.from(saved));
                })
                .onFailure().recoverWithItem(e -> {
                    logger.error("💥 Failed to create merchant: {}", req.getName(), e);
                    span.recordException(e);
                    span.setStatus(StatusCode.ERROR, e.getMessage());

                    requestsTotal.add(1, Attributes.of(
                            AttributeKey.stringKey("operation"), "create_merchant",
                            AttributeKey.stringKey("status"), "failed",
                            AttributeKey.stringKey("error_type"), e.getClass().getSimpleName()));

                    String errorMsg = e instanceof ResourceNotFoundException ? "Resource not found" : "Failed to create merchant";
                    return new ApiResponse<>("error", errorMsg, (MerchantResponse) null);
                })
                .eventually(() -> {
                    span.end();
                    double duration = (System.currentTimeMillis() - startTime) / 1000.0;
                    requestDurationSeconds.record(duration, Attributes.of(
                            AttributeKey.stringKey("operation"), "create_merchant"));
                });
    }

    @Override
    @WithTransaction
    public Uni<ApiResponse<MerchantResponse>> updateMerchant(UpdateMerchantRequest req) {
        long startTime = System.currentTimeMillis();
        Span span = tracer.spanBuilder("updateMerchant")
                .setSpanKind(SpanKind.SERVER)
                .setAttribute("service.name", "merchant-service")
                .setAttribute("operation", "update_merchant")
                .setAttribute("merchantId", req.getMerchantId())
                .startSpan();

        logger.info("✏️ Updating merchant ID: {}", req.getMerchantId());

        return merchantQueryRepository.findById(req.getMerchantId().longValue())
                .onItem().ifNull().failWith(() -> new ResourceNotFoundException("Merchant not found"))
                .chain(merchant -> {
                    merchant.updateFromRequest(req);
                    merchant.setUpdatedAt(Timestamp.valueOf(LocalDateTime.now()));
                    return merchantCommandRepository.persist(merchant);
                })
                .chain(updated -> {
                    String cacheKey = "merchants:id:" + req.getMerchantId();
                    return redisService.deleteReactive(cacheKey)
                            .replaceWith(updated);
                })
                .map(updated -> {
                    span.setStatus(StatusCode.OK);
                    requestsTotal.add(1, Attributes.of(
                            AttributeKey.stringKey("operation"), "update_merchant",
                            AttributeKey.stringKey("status"), "success"));

                    logger.info("✅ Merchant updated successfully for ID={}", updated.getMerchantId());
                    return ApiResponse.success("Merchant updated successfully", MerchantResponse.from(updated));
                })
                .onFailure().recoverWithItem(e -> {
                    logger.error("💥 Failed to update merchant ID: {}", req.getMerchantId(), e);
                    span.recordException(e);
                    span.setStatus(StatusCode.ERROR, e.getMessage());

                    requestsTotal.add(1, Attributes.of(
                            AttributeKey.stringKey("operation"), "update_merchant",
                            AttributeKey.stringKey("status"), "failed",
                            AttributeKey.stringKey("error_type"), e.getClass().getSimpleName()));

                    String errorMsg = e instanceof ResourceNotFoundException ? "Resource not found" : "Failed to update merchant";
                    return new ApiResponse<>("error", errorMsg, (MerchantResponse) null);
                })
                .eventually(() -> {
                    span.end();
                    double duration = (System.currentTimeMillis() - startTime) / 1000.0;
                    requestDurationSeconds.record(duration, Attributes.of(
                            AttributeKey.stringKey("operation"), "update_merchant"));
                });
    }

    @Override
    @WithTransaction
    public Uni<ApiResponse<MerchantResponseDeleteAt>> trashedMerchant(Integer merchantId) {
        long startTime = System.currentTimeMillis();
        Span span = tracer.spanBuilder("trashedMerchant")
                .setSpanKind(SpanKind.SERVER)
                .setAttribute("service.name", "merchant-service")
                .setAttribute("operation", "trashed_merchant")
                .setAttribute("merchantId", merchantId)
                .startSpan();

        logger.info("🗑️ Soft deleting merchant ID: {}", merchantId);

        if (merchantId == null) {
            return Uni.createFrom().item(new ApiResponse<>("error", "Merchant ID must not be null", (MerchantResponseDeleteAt) null));
        }

        return merchantCommandRepository.trashed(merchantId.longValue())
                .onItem().ifNull().failWith(() -> new ResourceNotFoundException("Merchant not found"))
                .chain(trashed -> {
                    String cacheKey = "merchants:id:" + merchantId;
                    return redisService.deleteReactive(cacheKey)
                            .replaceWith(trashed);
                })
                .map(trashed -> {
                    span.setStatus(StatusCode.OK);
                    requestsTotal.add(1, Attributes.of(
                            AttributeKey.stringKey("operation"), "trashed_merchant",
                            AttributeKey.stringKey("status"), "success"));

                    logger.info("✅ Merchant soft deleted successfully for ID={}", trashed.getMerchantId());
                    return ApiResponse.success("Merchant trashed successfully", MerchantResponseDeleteAt.from(trashed));
                })
                .onFailure().recoverWithItem(e -> {
                    logger.error("💥 Failed to trash merchant ID: {}", merchantId, e);
                    span.recordException(e);
                    span.setStatus(StatusCode.ERROR, e.getMessage());

                    requestsTotal.add(1, Attributes.of(
                            AttributeKey.stringKey("operation"), "trashed_merchant",
                            AttributeKey.stringKey("status"), "failed",
                            AttributeKey.stringKey("error_type"), e.getClass().getSimpleName()));

                    return new ApiResponse<>("error", "Failed to trash merchant", (MerchantResponseDeleteAt) null);
                })
                .eventually(() -> {
                    span.end();
                    double duration = (System.currentTimeMillis() - startTime) / 1000.0;
                    requestDurationSeconds.record(duration, Attributes.of(
                            AttributeKey.stringKey("operation"), "trashed_merchant"));
                });
    }

    @Override
    @WithTransaction
    public Uni<ApiResponse<MerchantResponseDeleteAt>> restoreMerchant(Integer merchantId) {
        long startTime = System.currentTimeMillis();
        Span span = tracer.spanBuilder("restoreMerchant")
                .setSpanKind(SpanKind.SERVER)
                .setAttribute("service.name", "merchant-service")
                .setAttribute("operation", "restore_merchant")
                .setAttribute("merchantId", merchantId)
                .startSpan();

        logger.info("♻️ Restoring merchant ID: {}", merchantId);

        if (merchantId == null) {
            return Uni.createFrom().item(new ApiResponse<>("error", "Merchant ID must not be null", (MerchantResponseDeleteAt) null));
        }

        return merchantCommandRepository.restore(merchantId.longValue())
                .onItem().ifNull().failWith(() -> new ResourceNotFoundException("Merchant not found or not deleted"))
                .chain(restored -> {
                    String cacheKey = "merchants:id:" + merchantId;
                    return redisService.deleteReactive(cacheKey)
                            .replaceWith(restored);
                })
                .map(restored -> {
                    span.setStatus(StatusCode.OK);
                    requestsTotal.add(1, Attributes.of(
                            AttributeKey.stringKey("operation"), "restore_merchant",
                            AttributeKey.stringKey("status"), "success"));

                    logger.info("✅ Merchant restored successfully for ID={}", restored.getMerchantId());
                    return ApiResponse.success("Merchant restored successfully", MerchantResponseDeleteAt.from(restored));
                })
                .onFailure().recoverWithItem(e -> {
                    logger.error("💥 Failed to restore merchant ID: {}", merchantId, e);
                    span.recordException(e);
                    span.setStatus(StatusCode.ERROR, e.getMessage());

                    requestsTotal.add(1, Attributes.of(
                            AttributeKey.stringKey("operation"), "restore_merchant",
                            AttributeKey.stringKey("status"), "failed",
                            AttributeKey.stringKey("error_type"), e.getClass().getSimpleName()));

                    return new ApiResponse<>("error", "Failed to restore merchant", (MerchantResponseDeleteAt) null);
                })
                .eventually(() -> {
                    span.end();
                    double duration = (System.currentTimeMillis() - startTime) / 1000.0;
                    requestDurationSeconds.record(duration, Attributes.of(
                            AttributeKey.stringKey("operation"), "restore_merchant"));
                });
    }

    @Override
    @WithTransaction
    public Uni<ApiResponse<Boolean>> deleteMerchantPermanent(Integer merchantId) {
        long startTime = System.currentTimeMillis();
        Span span = tracer.spanBuilder("deleteMerchantPermanent")
                .setSpanKind(SpanKind.SERVER)
                .setAttribute("service.name", "merchant-service")
                .setAttribute("operation", "delete_merchant_permanent")
                .setAttribute("merchantId", merchantId)
                .startSpan();

        logger.warn("❌ Permanently deleting merchant ID: {}", merchantId);

        if (merchantId == null) {
            return Uni.createFrom().item(new ApiResponse<>("error", "Merchant ID must not be null", false));
        }

        return merchantCommandRepository.deletePermanent(merchantId.longValue())
                .chain(deleted -> {
                    if (Boolean.TRUE.equals(deleted)) {
                        String cacheKey = "merchants:id:" + merchantId;
                        return redisService.deleteReactive(cacheKey)
                                .replaceWith(true);
                    }
                    return Uni.createFrom().item(false);
                })
                .map(deleted -> {
                    span.setStatus(StatusCode.OK);
                    requestsTotal.add(1, Attributes.of(
                            AttributeKey.stringKey("operation"), "delete_merchant_permanent",
                            AttributeKey.stringKey("status"), "success"));

                    logger.info("✅ Merchant permanently deleted for ID={}: {}", merchantId, deleted);
                    return ApiResponse.success("Merchant permanently deleted", deleted);
                })
                .onFailure().recoverWithItem(e -> {
                    logger.error("💥 Failed to permanently delete merchant ID: {}", merchantId, e);
                    span.recordException(e);
                    span.setStatus(StatusCode.ERROR, e.getMessage());

                    requestsTotal.add(1, Attributes.of(
                            AttributeKey.stringKey("operation"), "delete_merchant_permanent",
                            AttributeKey.stringKey("status"), "failed",
                            AttributeKey.stringKey("error_type"), e.getClass().getSimpleName()));

                    return new ApiResponse<>("error", "Failed to permanently delete merchant", false);
                })
                .eventually(() -> {
                    span.end();
                    double duration = (System.currentTimeMillis() - startTime) / 1000.0;
                    requestDurationSeconds.record(duration, Attributes.of(
                            AttributeKey.stringKey("operation"), "delete_merchant_permanent"));
                });
    }

    @Override
    @WithTransaction
    public Uni<ApiResponse<Boolean>> restoreAllMerchant() {
        long startTime = System.currentTimeMillis();
        Span span = tracer.spanBuilder("restoreAllMerchant")
                .setSpanKind(SpanKind.SERVER)
                .setAttribute("service.name", "merchant-service")
                .setAttribute("operation", "restore_all_merchant")
                .startSpan();

        logger.info("♻️ Restoring all trashed merchants");

        return merchantCommandRepository.restoreAllDeleted()
                .map(restored -> {
                    span.setStatus(StatusCode.OK);
                    requestsTotal.add(1, Attributes.of(
                            AttributeKey.stringKey("operation"), "restore_all_merchant",
                            AttributeKey.stringKey("status"), "success"));

                    logger.info("✅ All trashed merchants restored: {}", restored);
                    return ApiResponse.success("All trashed merchants restored", restored);
                })
                .onFailure().recoverWithItem(e -> {
                    logger.error("💥 Failed to restore all trashed merchants", e);
                    span.recordException(e);
                    span.setStatus(StatusCode.ERROR, e.getMessage());

                    requestsTotal.add(1, Attributes.of(
                            AttributeKey.stringKey("operation"), "restore_all_merchant",
                            AttributeKey.stringKey("status"), "failed",
                            AttributeKey.stringKey("error_type"), e.getClass().getSimpleName()));

                    return new ApiResponse<>("error", "Failed to restore all trashed merchants", false);
                })
                .eventually(() -> {
                    span.end();
                    double duration = (System.currentTimeMillis() - startTime) / 1000.0;
                    requestDurationSeconds.record(duration, Attributes.of(
                            AttributeKey.stringKey("operation"), "restore_all_merchant"));
                });
    }

    @Override
    @WithTransaction
    public Uni<ApiResponse<Boolean>> deleteAllMerchantPermanent() {
        long startTime = System.currentTimeMillis();
        Span span = tracer.spanBuilder("deleteAllMerchantPermanent")
                .setSpanKind(SpanKind.SERVER)
                .setAttribute("service.name", "merchant-service")
                .setAttribute("operation", "delete_all_merchant_permanent")
                .startSpan();

        logger.warn("❌ Permanently deleting all trashed merchants");

        return merchantCommandRepository.deleteAllDeleted()
                .map(deleted -> {
                    span.setStatus(StatusCode.OK);
                    requestsTotal.add(1, Attributes.of(
                            AttributeKey.stringKey("operation"), "delete_all_merchant_permanent",
                            AttributeKey.stringKey("status"), "success"));

                    logger.info("✅ All trashed merchants permanently deleted: {}", deleted);
                    return ApiResponse.success("All trashed merchants permanently deleted", deleted);
                })
                .onFailure().recoverWithItem(e -> {
                    logger.error("💥 Failed to permanently delete all trashed merchants", e);
                    span.recordException(e);
                    span.setStatus(StatusCode.ERROR, e.getMessage());

                    requestsTotal.add(1, Attributes.of(
                            AttributeKey.stringKey("operation"), "delete_all_merchant_permanent",
                            AttributeKey.stringKey("status"), "failed",
                            AttributeKey.stringKey("error_type"), e.getClass().getSimpleName()));

                    return new ApiResponse<>("error", "Failed to permanently delete all trashed merchants", false);
                })
                .eventually(() -> {
                    span.end();
                    double duration = (System.currentTimeMillis() - startTime) / 1000.0;
                    requestDurationSeconds.record(duration, Attributes.of(
                            AttributeKey.stringKey("operation"), "delete_all_merchant_permanent"));
                });
    }
}
