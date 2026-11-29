package com.hirusha.solemate.utils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public final class FormatUtils {

    private FormatUtils() {
    }

    public static String formatPrice(double price) {
        return String.format(Locale.getDefault(), "LKR %.2f", price);
    }

    public static String formatPriceShort(double price) {
        return String.format(Locale.getDefault(), "LKR %,.0f", price);
    }

    public static String formatDate(Date date) {
        if (date == null) return "";
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
        return sdf.format(date);
    }

    public static String formatDateTime(Date date) {
        if (date == null) return "";
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault());
        return sdf.format(date);
    }

    public static String formatRelativeTime(Date date) {
        if (date == null) return "";
        long diff = System.currentTimeMillis() - date.getTime();
        if (diff < 60_000) return "Just now";
        if (diff < 3_600_000) return (diff / 60_000) + "m ago";
        if (diff < 86_400_000) return (diff / 3_600_000) + "h ago";
        if (diff < 7 * 86_400_000) return (diff / 86_400_000) + "d ago";
        return formatDate(date);
    }

    public static String formatRating(double rating) {
        return String.format(Locale.getDefault(), "%.1f", rating);
    }

    public static String formatCount(int count) {
        if (count >= 1_000_000)
            return String.format(Locale.getDefault(), "%.1fM", count / 1_000_000.0);
        if (count >= 1_000) return String.format(Locale.getDefault(), "%.1fk", count / 1_000.0);
        return String.valueOf(count);
    }
}
