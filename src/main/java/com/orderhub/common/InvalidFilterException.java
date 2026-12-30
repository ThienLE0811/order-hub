package com.orderhub.common;

public class InvalidFilterException extends BadRequestException {
    public InvalidFilterException(int page, int size) {
        super("Size hoặc page không hợp lệ: size=" + size + ", page=" + page);
    }

    public InvalidFilterException(String message) {
        super(message);
    }
}
