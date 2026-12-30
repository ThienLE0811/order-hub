package com.orderhub.order;

import com.orderhub.common.NotFoundException;

public class OrderNotFoundException extends NotFoundException {
    public OrderNotFoundException(Long id) {
        super("Không tìm thấy đơn hàng có id " + id);
    }
}
