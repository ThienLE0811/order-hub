package com.orderhub.product;

import com.orderhub.common.ConflictException;

public class DuplicateSkuException extends ConflictException {
    public DuplicateSkuException(String sku) {
        super("Mã đã tồn tại " + sku);
    }
}
