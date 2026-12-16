package com.adobe.aem.guides.demo.core.dto;

import org.apache.commons.lang3.StringUtils;

public final class ProductSearchCriteria {
    public static final int MAX_LIMIT = 100;

    private final String category;   // empty = any category
    private final long minPrice;
    private final long maxPrice;
    private final int offset;
    private final int limit;

    private ProductSearchCriteria(String category, long min, long max, int offset, int limit) {
        this.category = category; this.minPrice = min; this.maxPrice = max;
        this.offset = offset; this.limit = limit;
    }

    /** Parses raw request strings. Throws IllegalArgumentException with a safe message. */
    public static ProductSearchCriteria of(String category, String min, String max,
                                           String offset, String limit) {
        long minPrice = parseLong(min, 0L, "minPrice");
        long maxPrice = parseLong(max, Long.MAX_VALUE, "maxPrice");
        if (minPrice < 0 || maxPrice < 0) {
            throw new IllegalArgumentException("Prices must not be negative");
        }
        if (minPrice > maxPrice) {
            throw new IllegalArgumentException("minPrice must be less than or equal to maxPrice");
        }
        int off = (int) parseLong(offset, 0L, "offset");
        int lim = (int) parseLong(limit, 20L, "limit");
        if (off < 0 || lim < 1) {
            throw new IllegalArgumentException("offset must be >= 0 and limit >= 1");
        }
        return new ProductSearchCriteria(StringUtils.trimToEmpty(category), minPrice, maxPrice,
                                         off, Math.min(lim, MAX_LIMIT));
    }

    private static long parseLong(String raw, long fallback, String name) {
        if (StringUtils.isBlank(raw)) {
            return fallback;
        }
        try {
            return Long.parseLong(raw.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(name + " must be a whole number");
        }
    }

    public String getCategory() { return category; }
    public long getMinPrice() { return minPrice; }
    public long getMaxPrice() { return maxPrice; }
    public int getOffset() { return offset; }
    public int getLimit() { return limit; }
}