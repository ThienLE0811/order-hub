package com.orderhub.order;

import com.orderhub.common.ConflictException;

public class OrderAlreadyCancelledException extends ConflictException {
    public OrderAlreadyCancelledException(Long id) {
        super("Đơn hàng đã bị hủy " + id);
    }
}
