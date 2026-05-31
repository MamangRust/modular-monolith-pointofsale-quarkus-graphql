package com.sanedge.repository.order;

import java.util.List;

import com.sanedge.entity.order.OrderItem;

import io.quarkus.hibernate.reactive.panache.PanacheRepository;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class OrderItemRepository implements PanacheRepository<OrderItem> {

    public Uni<List<OrderItem>> findOrderItemByOrder(Long orderId) {
        return list("orderId = ?1 AND deletedAt IS NULL", orderId);
    }
}
