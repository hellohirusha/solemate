package com.hirusha.solemate.listener;

import java.util.List;

public interface OnFilterApplyListener {
    void onFiltersApplied(String gender, String category, String brand,
                          List<String> sizes, double minPrice, double maxPrice);

    void onFiltersCleared();
}
