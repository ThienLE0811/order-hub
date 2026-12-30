package com.orderhub.product;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CreateProductRequest(
    @Size(max = 500, message = "Mô tả sản phẩm tối đa 500 ký tự")
    String description,

    @NotNull(message = "Giá không được trống")
    @Positive(message = "Giá phải lớn hơn 0")
    @Digits(integer = 200, fraction = 2, message = "Tối đa 2 số thập phân")
    BigDecimal price,

    @NotNull(message = "Số lượng không được trống")
    @PositiveOrZero(message = "Số lượng phải lớn hơn bằng 0")
    Integer quantity,

    String category,

    @NotBlank(message = "Mã không được trống")
    String sku,

    @NotBlank(message = "Tên sản phẩm không được trống")
    @Size(max = 200, message = "Tên sản phẩm tối đa 200 ký tự")
    String name
) {
    public Product toProduct(long id) {
        return new Product(id, sku, name, description, price, quantity, category);
    }
}
