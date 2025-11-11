package com.enbraun.assignment.emums;

import java.util.List;

public enum CategoryEnum {
    SPORTS,
    CURRENT_AFFAIRS;

    public static List<CategoryEnum> allCategories() {
        return List.of(CategoryEnum.values());
    }
}
