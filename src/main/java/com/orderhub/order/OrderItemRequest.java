package com.orderhub.order;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public record OrderItemRequest(
    @NotNull(message = "Số lượng không được trống")
    @Positive(message = "Số lượng phải lớn hơn 0")
    Integer quantity,

    @NotNull(message = "Mã sản phẩm không được trống")
    @PositiveOrZero(message = "Mã sản phẩm phải lớn hơn bằng 0")
    Long productId
) {
}
