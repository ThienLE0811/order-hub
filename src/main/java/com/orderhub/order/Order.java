package com.orderhub.order;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public class Order {
    private Long id;
    private String recipientEmail;
    private String recipientName;
    private final BigDecimal totalPrice;
    private OrderStatus status;
    private final Instant createdAt;
    private final List<OrderItem> orderItems;

    public Order(Long id, String recipientEmail, String recipientName, List<OrderItem> orderItems, BigDecimal totalPrice, OrderStatus status, Instant createdAt) {
        this.id = id;
        this.recipientEmail = recipientEmail;
        this.recipientName = recipientName;
        this.totalPrice = totalPrice;
        this.status = status;
        this.createdAt = createdAt;
        this.orderItems = List.copyOf(orderItems);
    }

    public Long getId() {
        return id;
    }

    public String getRecipientEmail() {
        return recipientEmail;
    }

    public String getRecipientName() {
        return recipientName;
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public List<OrderItem> getOrderItems() {
        return orderItems;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setRecipientEmail(String recipientEmail) {
        this.recipientEmail = recipientEmail;
    }

    public void setRecipientName(String recipientName) {
        this.recipientName = recipientName;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }
}
