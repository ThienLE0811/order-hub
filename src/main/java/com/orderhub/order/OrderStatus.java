package com.orderhub.order;

public enum OrderStatus {
    CREATED,     // vừa tạo, chờ xác nhận
    CONFIRMED,   // đã xác nhận
    SHIPPING,    // đang giao
    DELIVERED,   // đã giao
    CANCELLED    // đã hủy
}
