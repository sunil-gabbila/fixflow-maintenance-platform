package com.fixflow.identity.constant;

public final class PaginationConstants {

    private PaginationConstants() {
    }

    public static final String PAGE_PARAM = "page";
    public static final String SIZE_PARAM = "size";
    public static final String DEFAULT_PAGE = "0";
    public static final String DEFAULT_SIZE = "10";
    public static final int MIN_PAGE = 0;
    public static final int MIN_SIZE = 1;
    public static final int MAX_SIZE = 100;

    public static final String PAGE_NEGATIVE_MESSAGE = "Page index must be non-negative";
    public static final String SIZE_INVALID_MESSAGE = "Size must be between 1 and 100";
}
