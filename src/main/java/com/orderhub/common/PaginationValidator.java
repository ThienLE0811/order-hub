package com.orderhub.common;

public final class PaginationValidator {

    private static final int MAX_SIZE = 100;

    private PaginationValidator() {
    }

    public static void validatePagination(int page, int size) {
        if (page < 0 || size <= 0 || size > MAX_SIZE) {
            throw new InvalidFilterException(page, size);
        }
    }
}
