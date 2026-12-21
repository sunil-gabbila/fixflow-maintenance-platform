package com.fixflow.complaint.constant;

public final class ComplaintConstants {

    private ComplaintConstants() {
    }

    public static final int MIN_TITLE_LENGTH = 3;
    public static final int MAX_TITLE_LENGTH = 255;
    public static final int MIN_DESCRIPTION_LENGTH = 10;
    public static final int MAX_DESCRIPTION_LENGTH = 5000;
    public static final int MAX_LOCATION_LENGTH = 255;

    public static final int MAX_PAGE_SIZE = 100;
    public static final int DEFAULT_PAGE = 0;
    public static final int DEFAULT_PAGE_SIZE = 10;

    public static final int MAX_REFERENCE_NUMBER_ATTEMPTS = 10;
    public static final int REFERENCE_NUMBER_BOUND = 100_000;
    public static final String REFERENCE_NUMBER_FORMAT = "FX-%04d-%05d";

    public static final String CREATED_SORT_FIELD = "createdAt";
    public static final String ID_SORT_FIELD = "complaintId";
    public static final String DELETED_AT_FIELD = "deletedAt";
    public static final String STATUS_FIELD = "status";
    public static final String CATEGORY_FIELD = "category";
    public static final String PRIORITY_FIELD = "priority";
}
