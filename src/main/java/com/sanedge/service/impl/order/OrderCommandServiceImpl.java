package com.sanedge.service.impl.order;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.sanedge.config.RedisService;
import com.sanedge.domain.requests.order.CreateOrderItemRequest;
import com.sanedge.domain.requests.order.CreateOrderRequest;
import com.sanedge.domain.requests.order.UpdateOrderItemRequest;
import com.sanedge.domain.requests.order.UpdateOrderRequest;
import com.sanedge.domain.response.api.ApiResponse;
import com.sanedge.domain.response.order.OrderResponse;
import com.sanedge.domain.response.order.OrderResponseDeleteAt;
import com.sanedge.entity.order.Order;
import com.sanedge.entity.order.OrderItem;
import com.sanedge.exception.ResourceNotFoundException;
import com.sanedge.repository.cashier.CashierQueryRepository;
import com.sanedge.repository.merchant.MerchantQueryRepository;
import com.sanedge.repository.order.OrderCommandRepository;
import com.sanedge.repository.order.OrderItemRepository;
import com.sanedge.repository.order.OrderQueryRepository;
import com.sanedge.repository.product.ProductCommandRepository;
import com.sanedge.repository.product.ProductQueryRepository;
import com.sanedge.service.order.OrderCommandService;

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
import io.quarkus.hibernate.reactive.panache.common.WithTransaction;
import io.smallrye.mutiny.Multi;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;

@ApplicationScoped
public class OrderCommandServiceImpl implements OrderCommandService {
    private static final Logger logger = LoggerFactory.getLogger(OrderCommandServiceImpl.class);

    MerchantQueryRepository merchantQueryRepository;
    CashierQueryRepository cashierQueryRepository;
    OrderQueryRepository orderQueryRepository;
    OrderCommandRepository orderCommandRepository;
    OrderItemRepository orderItemRepository;
    ProductQueryRepository productQueryRepository;
    ProductCommandRepository productCommandRepository;
    Validator validator;
    OpenTelemetry openTelemetry;
    RedisService redisService;

    private final Tracer tracer;
    private final LongCounter requestsTotal;
    private final DoubleHistogram requestDurationSeconds;

    @Inject
    public OrderCommandServiceImpl(MerchantQueryRepository merchantQueryRepository,
                                   CashierQueryRepository cashierQueryRepository,
                                   OrderQueryRepository orderQueryRepository,
                                   OrderCommandRepository orderCommandRepository,
                                   OrderItemRepository orderItemRepository,
                                   ProductQueryRepository productQueryRepository,
                                   ProductCommandRepository productCommandRepository,
                                   Validator validator,
                                   OpenTelemetry openTelemetry,
                                   RedisService redisService) {
        this.merchantQueryRepository = merchantQueryRepository;
        this.cashierQueryRepository = cashierQueryRepository;
        this.orderQueryRepository = orderQueryRepository;
        this.orderCommandRepository = orderCommandRepository;
        this.orderItemRepository = orderItemRepository;
        this.productQueryRepository = productQueryRepository;
        this.productCommandRepository = productCommandRepository;
        this.validator = validator;
        this.openTelemetry = openTelemetry;
        this.redisService = redisService;
        this.tracer = openTelemetry.getTracer("order-command-service", "1.0.0");
        Meter meter = openTelemetry.getMeter("order-command-service");

        this.requestsTotal = meter.counterBuilder("requests_total")
                .setDescription("Total number of requests")
                .build();
        this.requestDurationSeconds = meter.histogramBuilder("request_duration_seconds")
                .setDescription("Request duration in seconds")
                .setUnit("s")
                .build();
    }

    private <T> void validateRequest(T req) {
        Set<ConstraintViolation<T>> violations = validator.validate(req);
        if (!violations.isEmpty()) {
            StringBuilder sb = new StringBuilder();
            for (ConstraintViolation<T> violation : violations) {
                sb.append(violation.getPropertyPath()).append(": ").append(violation.getMessage()).append("; ");
            }
            logger.error("Validation failed: {}", sb);
            throw new ConstraintViolationException("Validation failed: " + sb, violations);
        }
    }

    @Override
    @WithTransaction
    public Uni<ApiResponse<OrderResponse>> create(CreateOrderRequest request) {
        long startTime = System.currentTimeMillis();
        Span span = tracer.spanBuilder("createOrder")
                .setSpanKind(SpanKind.SERVER)
                .setAttribute("service.name", "order-service")
                .setAttribute("operation", "create_order")
                .setAttribute("merchant.id", request.getMerchantId() != null ? request.getMerchantId().toString() : "null")
                .setAttribute("cashier.id", request.getCashierId() != null ? request.getCashierId().toString() : "null")
                .startSpan();

        logger.info("🆕 Creating new order for merchantId={} and cashierId={}", request.getMerchantId(), request.getCashierId());

        try {
            validateRequest(request);
        } catch (Exception e) {
            span.recordException(e);
            span.setStatus(StatusCode.ERROR, e.getMessage());
            span.end();
            return Uni.createFrom().item(new ApiResponse<>("error", e.getMessage(), null));
        }

        return merchantQueryRepository.findById(request.getMerchantId().longValue())
                .chain(merchant -> {
                    if (merchant == null) {
                        logger.error("❌ Merchant not found with id={}", request.getMerchantId());
                        throw new ResourceNotFoundException("Merchant not found");
                    }
                    return cashierQueryRepository.findByCashierId(request.getCashierId().longValue());
                })
                .chain(cashier -> {
                    if (cashier == null) {
                        logger.error("❌ Cashier not found with id={}", request.getCashierId());
                        throw new ResourceNotFoundException("Cashier not found");
                    }

                    Order order = new Order();
                    order.setMerchantId(request.getMerchantId().longValue());
                    order.setCashierId(request.getCashierId().longValue());
                    order.setCreatedAt(Timestamp.valueOf(LocalDateTime.now()));
                    order.setUpdatedAt(Timestamp.valueOf(LocalDateTime.now()));
                    order.setTotalPrice(0L);

                    return orderCommandRepository.persist(order).map(v -> order);
                })
                .chain(order -> {
                    return Multi.createFrom().iterable(request.getItems())
                            .onItem().transformToUniAndConcatenate(itemReq -> {
                                return productQueryRepository.findProductById(itemReq.getProductId().longValue())
                                        .chain(product -> {
                                            if (product == null) {
                                                logger.error("❌ Product not found with id={}", itemReq.getProductId());
                                                throw new ResourceNotFoundException("Product not found with id=" + itemReq.getProductId());
                                            }
                                            if (product.getCountInStock() < itemReq.getQuantity()) {
                                                logger.error("❌ Insufficient stock for product id={}", itemReq.getProductId());
                                                throw new IllegalArgumentException("Insufficient stock for product id=" + itemReq.getProductId());
                                            }

                                            OrderItem orderItem = new OrderItem();
                                            orderItem.setOrderId(order.getOrderId());
                                            orderItem.setProductId(itemReq.getProductId().longValue());
                                            orderItem.setQuantity(itemReq.getQuantity());
                                            orderItem.setPrice(itemReq.getPrice());
                                            orderItem.setCreatedAt(Timestamp.valueOf(LocalDateTime.now()));
                                            orderItem.setUpdatedAt(Timestamp.valueOf(LocalDateTime.now()));

                                            product.setCountInStock(product.getCountInStock() - itemReq.getQuantity());

                                            return Uni.combine().all().unis(
                                                    orderItemRepository.persist(orderItem),
                                                    productCommandRepository.persist(product)
                                            ).asTuple().map(t -> itemReq.getQuantity() * itemReq.getPrice());
                                        });
                            })
                            .collect().in(java.util.ArrayList::new, List::add)
                            .map(list -> {
                                long sum = list.stream().mapToLong(val -> ((Number) val).longValue()).sum();
                                order.setTotalPrice(sum);
                                return order;
                            });
                })
                .chain(order -> {
                    return orderCommandRepository.persist(order).map(v -> order);
                })
                .map(savedOrder -> {
                    span.setAttribute("order.id", savedOrder.getOrderId());
                    span.setStatus(StatusCode.OK);

                    requestsTotal.add(1, Attributes.of(
                            AttributeKey.stringKey("operation"), "create_order",
                            AttributeKey.stringKey("status"), "success"));

                    logger.info("✅ Order created successfully with id={}", savedOrder.getOrderId());
                    return ApiResponse.success("Order created successfully", OrderResponse.from(savedOrder));
                })
                .onFailure().recoverWithItem(e -> {
                    logger.error("💥 Failed to create order", e);
                    span.recordException(e);
                    span.setStatus(StatusCode.ERROR, e.getMessage());

                    requestsTotal.add(1, Attributes.of(
                            AttributeKey.stringKey("operation"), "create_order",
                            AttributeKey.stringKey("status"), "failed",
                            AttributeKey.stringKey("error_type"), e.getClass().getSimpleName()));

                    return new ApiResponse<>("error", "Failed to create your order: " + e.getMessage(), null);
                })
                .eventually(() -> {
                    span.end();
                    double duration = (System.currentTimeMillis() - startTime) / 1000.0;
                    requestDurationSeconds.record(duration, Attributes.of(
                            AttributeKey.stringKey("operation"), "create_order"));
                });
    }

    @Override
    @WithTransaction
    public Uni<ApiResponse<OrderResponse>> update(UpdateOrderRequest request) {
        long startTime = System.currentTimeMillis();
        Span span = tracer.spanBuilder("updateOrder")
                .setSpanKind(SpanKind.SERVER)
                .setAttribute("service.name", "order-service")
                .setAttribute("operation", "update_order")
                .setAttribute("order.id", request.getOrderId() != null ? request.getOrderId().toString() : "null")
                .startSpan();

        logger.info("🔄 Updating order id={}", request.getOrderId());

        try {
            validateRequest(request);
        } catch (Exception e) {
            span.recordException(e);
            span.setStatus(StatusCode.ERROR, e.getMessage());
            span.end();
            return Uni.createFrom().item(new ApiResponse<>("error", e.getMessage(), null));
        }

        String cacheKey = "order:" + request.getOrderId();

        return orderQueryRepository.findOrderById(request.getOrderId().longValue())
                .chain(order -> {
                    if (order == null) {
                        logger.error("❌ Order not found with id={}", request.getOrderId());
                        throw new ResourceNotFoundException("Order not found");
                    }

                    return cashierQueryRepository.findById(request.getCashierId().longValue())
                            .chain(cashier -> {
                                if (cashier == null) {
                                    logger.error("❌ Cashier not found with id={}", request.getCashierId());
                                    throw new ResourceNotFoundException("Cashier not found");
                                }
                                return Uni.createFrom().item(order);
                            });
                })
                .chain(order -> {
                    return Multi.createFrom().iterable(request.getItems())
                            .onItem().transformToUniAndConcatenate(itemReq -> {
                                return productQueryRepository.findProductById(itemReq.getProductId().longValue())
                                        .chain(product -> {
                                            if (product == null) {
                                                logger.error("❌ Product not found with id={}", itemReq.getProductId());
                                                throw new ResourceNotFoundException("Product not found with id=" + itemReq.getProductId());
                                            }

                                            if (itemReq.getOrderItemId() != null && itemReq.getOrderItemId() > 0) {
                                                return orderItemRepository.findById(itemReq.getOrderItemId().longValue())
                                                        .chain(existingItem -> {
                                                            if (existingItem == null) {
                                                                logger.error("❌ Order item not found with id={}", itemReq.getOrderItemId());
                                                                throw new ResourceNotFoundException("Order item not found");
                                                            }
                                                            existingItem.setQuantity(itemReq.getQuantity());
                                                            existingItem.setPrice(itemReq.getPrice());
                                                            existingItem.setUpdatedAt(Timestamp.valueOf(LocalDateTime.now()));

                                                            return orderItemRepository.persist(existingItem)
                                                                    .map(v -> itemReq.getQuantity() * itemReq.getPrice());
                                                        });
                                            } else {
                                                if (product.getCountInStock() < itemReq.getQuantity()) {
                                                    logger.error("❌ Insufficient stock for product id={}", itemReq.getProductId());
                                                    throw new IllegalArgumentException("Insufficient stock for product id=" + itemReq.getProductId());
                                                }

                                                OrderItem newItem = new OrderItem();
                                                newItem.setOrderId(order.getOrderId());
                                                newItem.setProductId(itemReq.getProductId().longValue());
                                                newItem.setQuantity(itemReq.getQuantity());
                                                newItem.setPrice(itemReq.getPrice());
                                                newItem.setCreatedAt(Timestamp.valueOf(LocalDateTime.now()));
                                                newItem.setUpdatedAt(Timestamp.valueOf(LocalDateTime.now()));

                                                product.setCountInStock(product.getCountInStock() - itemReq.getQuantity());

                                                return Uni.combine().all().unis(
                                                        orderItemRepository.persist(newItem),
                                                        productCommandRepository.persist(product)
                                                ).asTuple().map(t -> itemReq.getQuantity() * itemReq.getPrice());
                                            }
                                        });
                            })
                            .collect().in(java.util.ArrayList::new, List::add)
                            .map(list -> {
                                long sum = list.stream().mapToLong(val -> ((Number) val).longValue()).sum();
                                order.setTotalPrice(sum);
                                order.setUpdatedAt(Timestamp.valueOf(LocalDateTime.now()));
                                return order;
                            });
                })
                .chain(order -> {
                    return orderCommandRepository.persist(order).map(v -> order);
                })
                .chain(savedOrder -> {
                    return redisService.deleteReactive(cacheKey)
                            .map(v -> savedOrder);
                })
                .map(savedOrder -> {
                    span.setStatus(StatusCode.OK);

                    requestsTotal.add(1, Attributes.of(
                            AttributeKey.stringKey("operation"), "update_order",
                            AttributeKey.stringKey("status"), "success"));

                    logger.info("✅ Order updated successfully with id={}", savedOrder.getOrderId());
                    return ApiResponse.success("Order updated successfully", OrderResponse.from(savedOrder));
                })
                .onFailure().recoverWithItem(e -> {
                    logger.error("💥 Failed to update order id={}", request.getOrderId(), e);
                    span.recordException(e);
                    span.setStatus(StatusCode.ERROR, e.getMessage());

                    requestsTotal.add(1, Attributes.of(
                            AttributeKey.stringKey("operation"), "update_order",
                            AttributeKey.stringKey("status"), "failed",
                            AttributeKey.stringKey("error_type"), e.getClass().getSimpleName()));

                    return new ApiResponse<>("error", "Failed to update your order: " + e.getMessage(), null);
                })
                .eventually(() -> {
                    span.end();
                    double duration = (System.currentTimeMillis() - startTime) / 1000.0;
                    requestDurationSeconds.record(duration, Attributes.of(
                            AttributeKey.stringKey("operation"), "update_order"));
                });
    }

    @Override
    @WithTransaction
    public Uni<ApiResponse<OrderResponseDeleteAt>> trash(Integer id) {
        long startTime = System.currentTimeMillis();
        Span span = tracer.spanBuilder("trashOrder")
                .setSpanKind(SpanKind.SERVER)
                .setAttribute("service.name", "order-service")
                .setAttribute("operation", "trash_order")
                .setAttribute("order.id", id.toString())
                .startSpan();

        logger.info("🗑️ Trashing order id={}", id);

        String cacheKey = "order:" + id;

        return orderCommandRepository.trashed(id.longValue())
                .chain(order -> {
                    if (order == null) {
                        logger.error("❌ Order not found for trashing id={}", id);
                        throw new ResourceNotFoundException("Order not found");
                    }
                    return redisService.deleteReactive(cacheKey).map(v -> order);
                })
                .map(order -> {
                    span.setStatus(StatusCode.OK);

                    requestsTotal.add(1, Attributes.of(
                            AttributeKey.stringKey("operation"), "trash_order",
                            AttributeKey.stringKey("status"), "success"));

                    logger.info("✅ Order trashed successfully with id={}", id);
                    return ApiResponse.success("Order trashed successfully", OrderResponseDeleteAt.from(order));
                })
                .onFailure().recoverWithItem(e -> {
                    logger.error("💥 Failed to trash order id={}", id, e);
                    span.recordException(e);
                    span.setStatus(StatusCode.ERROR, e.getMessage());

                    requestsTotal.add(1, Attributes.of(
                            AttributeKey.stringKey("operation"), "trash_order",
                            AttributeKey.stringKey("status"), "failed",
                            AttributeKey.stringKey("error_type"), e.getClass().getSimpleName()));

                    return new ApiResponse<>("error", "Failed to trash order: " + e.getMessage(), null);
                })
                .eventually(() -> {
                    span.end();
                    double duration = (System.currentTimeMillis() - startTime) / 1000.0;
                    requestDurationSeconds.record(duration, Attributes.of(
                            AttributeKey.stringKey("operation"), "trash_order"));
                });
    }

    @Override
    @WithTransaction
    public Uni<ApiResponse<OrderResponseDeleteAt>> restore(Integer id) {
        long startTime = System.currentTimeMillis();
        Span span = tracer.spanBuilder("restoreOrder")
                .setSpanKind(SpanKind.SERVER)
                .setAttribute("service.name", "order-service")
                .setAttribute("operation", "restore_order")
                .setAttribute("order.id", id.toString())
                .startSpan();

        logger.info("♻️ Restoring order id={}", id);

        String cacheKey = "order:" + id;

        return orderCommandRepository.restore(id.longValue())
                .chain(order -> {
                    if (order == null) {
                        logger.error("❌ Order not found for restoration id={}", id);
                        throw new ResourceNotFoundException("Order not found or not in trash");
                    }
                    return redisService.deleteReactive(cacheKey).map(v -> order);
                })
                .map(order -> {
                    span.setStatus(StatusCode.OK);

                    requestsTotal.add(1, Attributes.of(
                            AttributeKey.stringKey("operation"), "restore_order",
                            AttributeKey.stringKey("status"), "success"));

                    logger.info("✅ Order restored successfully with id={}", id);
                    return ApiResponse.success("Order restored successfully", OrderResponseDeleteAt.from(order));
                })
                .onFailure().recoverWithItem(e -> {
                    logger.error("💥 Failed to restore order id={}", id, e);
                    span.recordException(e);
                    span.setStatus(StatusCode.ERROR, e.getMessage());

                    requestsTotal.add(1, Attributes.of(
                            AttributeKey.stringKey("operation"), "restore_order",
                            AttributeKey.stringKey("status"), "failed",
                            AttributeKey.stringKey("error_type"), e.getClass().getSimpleName()));

                    return new ApiResponse<>("error", "Failed to restore order: " + e.getMessage(), null);
                })
                .eventually(() -> {
                    span.end();
                    double duration = (System.currentTimeMillis() - startTime) / 1000.0;
                    requestDurationSeconds.record(duration, Attributes.of(
                            AttributeKey.stringKey("operation"), "restore_order"));
                });
    }

    @Override
    @WithTransaction
    public Uni<ApiResponse<Boolean>> delete(Integer id) {
        long startTime = System.currentTimeMillis();
        Span span = tracer.spanBuilder("deleteOrderPermanent")
                .setSpanKind(SpanKind.SERVER)
                .setAttribute("service.name", "order-service")
                .setAttribute("operation", "delete_order")
                .setAttribute("order.id", id.toString())
                .startSpan();

        logger.info("🧨 Permanently deleting order id={}", id);

        String cacheKey = "order:" + id;

        return orderCommandRepository.deletePermanent(id.longValue())
                .chain(order -> {
                    if (order == null) {
                        logger.error("❌ Order not found for permanent deletion id={}", id);
                        throw new ResourceNotFoundException("Order not found or not in trash");
                    }
                    return redisService.deleteReactive(cacheKey).map(v -> true);
                })
                .map(deleted -> {
                    span.setStatus(StatusCode.OK);

                    requestsTotal.add(1, Attributes.of(
                            AttributeKey.stringKey("operation"), "delete_order",
                            AttributeKey.stringKey("status"), "success"));

                    logger.info("✅ Order permanently deleted with id={}", id);
                    return ApiResponse.success("Order permanently deleted successfully", true);
                })
                .onFailure().recoverWithItem(e -> {
                    logger.error("💥 Failed to permanently delete order id={}", id, e);
                    span.recordException(e);
                    span.setStatus(StatusCode.ERROR, e.getMessage());

                    requestsTotal.add(1, Attributes.of(
                            AttributeKey.stringKey("operation"), "delete_order",
                            AttributeKey.stringKey("status"), "failed",
                            AttributeKey.stringKey("error_type"), e.getClass().getSimpleName()));

                    return new ApiResponse<>("error", "Failed to permanently delete order: " + e.getMessage(), false);
                })
                .eventually(() -> {
                    span.end();
                    double duration = (System.currentTimeMillis() - startTime) / 1000.0;
                    requestDurationSeconds.record(duration, Attributes.of(
                            AttributeKey.stringKey("operation"), "delete_order"));
                });
    }

    @Override
    @WithTransaction
    public Uni<ApiResponse<Boolean>> restoreAll() {
        long startTime = System.currentTimeMillis();
        Span span = tracer.spanBuilder("restoreAllOrders")
                .setSpanKind(SpanKind.SERVER)
                .setAttribute("service.name", "order-service")
                .setAttribute("operation", "restore_all")
                .startSpan();

        logger.info("🔄 Restoring ALL trashed orders");

        return orderCommandRepository.restoreAllDeleted()
                .map(restored -> {
                    span.setStatus(StatusCode.OK);

                    requestsTotal.add(1, Attributes.of(
                            AttributeKey.stringKey("operation"), "restore_all",
                            AttributeKey.stringKey("status"), "success"));

                    logger.info("✅ All orders restored successfully");
                    return ApiResponse.success("All orders restored successfully", true);
                })
                .onFailure().recoverWithItem(e -> {
                    logger.error("💥 Failed to restore all orders", e);
                    span.recordException(e);
                    span.setStatus(StatusCode.ERROR, e.getMessage());

                    requestsTotal.add(1, Attributes.of(
                            AttributeKey.stringKey("operation"), "restore_all",
                            AttributeKey.stringKey("status"), "failed",
                            AttributeKey.stringKey("error_type"), e.getClass().getSimpleName()));

                    return new ApiResponse<>("error", "Failed to restore all orders: " + e.getMessage(), false);
                })
                .eventually(() -> {
                    span.end();
                    double duration = (System.currentTimeMillis() - startTime) / 1000.0;
                    requestDurationSeconds.record(duration, Attributes.of(
                            AttributeKey.stringKey("operation"), "restore_all"));
                });
    }

    @Override
    @WithTransaction
    public Uni<ApiResponse<Boolean>> deleteAll() {
        long startTime = System.currentTimeMillis();
        Span span = tracer.spanBuilder("deleteAllOrders")
                .setSpanKind(SpanKind.SERVER)
                .setAttribute("service.name", "order-service")
                .setAttribute("operation", "delete_all")
                .startSpan();

        logger.info("💣 Permanently deleting ALL trashed orders");

        return orderCommandRepository.deleteAllDeleted()
                .map(deleted -> {
                    span.setStatus(StatusCode.OK);

                    requestsTotal.add(1, Attributes.of(
                            AttributeKey.stringKey("operation"), "delete_all",
                            AttributeKey.stringKey("status"), "success"));

                    logger.info("✅ All orders permanently deleted successfully");
                    return ApiResponse.success("All orders permanently deleted successfully", true);
                })
                .onFailure().recoverWithItem(e -> {
                    logger.error("💥 Failed to delete all orders", e);
                    span.recordException(e);
                    span.setStatus(StatusCode.ERROR, e.getMessage());

                    requestsTotal.add(1, Attributes.of(
                            AttributeKey.stringKey("operation"), "delete_all",
                            AttributeKey.stringKey("status"), "failed",
                            AttributeKey.stringKey("error_type"), e.getClass().getSimpleName()));

                    return new ApiResponse<>("error", "Failed to delete all orders: " + e.getMessage(), false);
                })
                .eventually(() -> {
                    span.end();
                    double duration = (System.currentTimeMillis() - startTime) / 1000.0;
                    requestDurationSeconds.record(duration, Attributes.of(
                            AttributeKey.stringKey("operation"), "delete_all"));
                });
    }
}
