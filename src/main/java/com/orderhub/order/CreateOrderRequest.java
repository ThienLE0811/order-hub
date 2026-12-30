package com.orderhub.order;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record CreateOrderRequest(
    @NotBlank(message = "Email người nhận không được trống")
    @Size(max = 200, message = "Email  người nhận tối đa 200 ký tự")
    @Email(message = "Email  không đúng định dạng")
    String recipientEmail,

    @NotBlank(message = "Tên người nhận không được trống")
    @Size(max = 200, message = "Tên  người nhận tối đa 200 ký tự")
    String recipientName,

    @NotEmpty(message = "Đơn phải có ít nhất một sản phẩm")
    @Valid
    List<@NotNull(message = "Dòng sản phẩm không được trống") OrderItemRequest> items

//    @NotNull(message = "Số lượng không được trống")
//    @Positive(message = "Số lượng phải lớn hơn 0")
//    Integer quantity,
//
//    @NotNull(message = "Mã sản phẩm không được trống")
//    @PositiveOrZero(message = "Mã sản phẩm phải lớn hơn bằng 0")
//    Long productId
) {
    public Order toOrder(long id, List<OrderItem> orderItems, BigDecimal totalPrice, Instant createdAt) {
        return new Order(id, recipientEmail, recipientName, orderItems, totalPrice, OrderStatus.CREATED, createdAt);
    }
}
