package com.orderhub.product;

import com.orderhub.common.NotFoundException;

public class ProductNotFoundException extends NotFoundException {
    public ProductNotFoundException(Long id) {
        super("Không tìm thấy sản phẩm có id " + id);
    }
}
