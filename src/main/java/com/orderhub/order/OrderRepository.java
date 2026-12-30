package com.orderhub.order;

import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class OrderRepository {

    private final List<Order> orders = new ArrayList<>();

    private final AtomicLong idGenerator = new AtomicLong();

    private List<Order> getAllOrders() {
        return orders;
    }

    public List<Order> getAll() {
        return this.getAllOrders();
    }

    public Optional<Order> getOne(Long id) {
        return orders.stream().filter(product -> product.getId().equals(id)).findFirst();
    }

    public Order create(CreateOrderRequest order, List<OrderItem> orderItems, BigDecimal totalPrice) {
        long id = idGenerator.incrementAndGet();
        Order newOrder = order.toOrder(id, orderItems, totalPrice, Instant.now());
        orders.add(newOrder);
        return newOrder;
    }

    public Optional<Order> update(Long id, UpdateOrderRequest order) {
        Optional<Order> oldOrder = this.getOne(id);
        if (oldOrder.isPresent()) {
            oldOrder.get().setRecipientName(order.recipientName());
            oldOrder.get().setRecipientEmail(order.recipientEmail());
            return oldOrder;
        }
        return Optional.empty();
    }

    public boolean delete(Long id) {
        Optional<Order> oldOrder = this.getOne(id);
        if (oldOrder.isPresent()) {
            oldOrder.get().setStatus(OrderStatus.CANCELLED);
            return true;
        }
        return false;
    }
}
