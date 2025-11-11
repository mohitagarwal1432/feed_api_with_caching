package com.enbraun.assignment.emums;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

public enum SegmentEnum {
    TOP10,
    HOT,
    POPULAR,
    PERSONALIZED,
    SPORTS,
    CURRENT_AFFAIRS;

    public List<CategoryEnum> getCategories() {
        return switch (this) {
            case TOP10, HOT, POPULAR -> CategoryEnum.allCategories();
            case PERSONALIZED -> List.of(); //For personalized, categories will be fetched based on user preference
            case SPORTS -> List.of(CategoryEnum.SPORTS);
            case CURRENT_AFFAIRS -> List.of(CategoryEnum.CURRENT_AFFAIRS);
            default -> List.of();
        };
    }

    public Instant getCreateTsGreaterThan() {
        return switch (this) {
            case HOT -> Instant.now().minus(24, ChronoUnit.HOURS); // 24 hours ago
            case POPULAR -> Instant.now().minus(7, ChronoUnit.DAYS); // 1 week ago
            case PERSONALIZED, SPORTS, CURRENT_AFFAIRS, TOP10 -> Instant.now().minus(30, ChronoUnit.DAYS); // 1 month ago
            default -> Instant.now();
        };
    }
}
