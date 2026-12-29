package com.orderhub.product;

import java.math.BigDecimal;

public record UpdateProductRequest(String description, BigDecimal price, Integer quantity, String category) {
}
