package com.hirusha.solemate.utils;

import com.hirusha.solemate.model.Product;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class ProductSearchUtils {

    private ProductSearchUtils() {
    }

    public static List<Product> filterProducts(List<Product> products,
                                                String query,
                                                String gender) {
        List<Product> filtered = new ArrayList<>();
        if (products == null) return filtered;

        String normalizedQuery = normalize(query);
        String normalizedGender = normalize(gender);

        for (Product product : products) {
            if (product == null) continue;

            boolean matchesText = normalizedQuery.isEmpty()
                    || contains(product.getProductName(), normalizedQuery)
                    || contains(product.getBrand(), normalizedQuery);
            boolean matchesGender = normalizedGender.isEmpty()
                    || normalizedGender.equals(normalize(product.getTargetGender()));

            if (matchesText && matchesGender) {
                filtered.add(product);
            }
        }
        return filtered;
    }

    private static boolean contains(String value, String normalizedQuery) {
        return normalize(value).contains(normalizedQuery);
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }
}
