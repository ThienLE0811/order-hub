package com.orderhub.product;

import java.math.BigDecimal;

public record CreateProductRequest(
    String description,
    BigDecimal price,
    Integer quantity,
    String category,
    String sku,
    String name
) {
    public Product toProduct(long id) {
        return new Product(id, sku, name, description, price, quantity, category);
    }
}
