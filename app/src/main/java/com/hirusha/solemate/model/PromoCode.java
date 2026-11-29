package com.hirusha.solemate.model;

import com.google.firebase.firestore.IgnoreExtraProperties;

import java.util.Date;

@IgnoreExtraProperties
public class PromoCode {

    public static final String TYPE_PERCENTAGE = "PERCENTAGE";
    public static final String TYPE_FIXED = "FIXED";

    private String promoCodeId;
    private String code;
    private String discountType;   // PERCENTAGE or FIXED
    private double discountValue;  // e.g. 10 (%), 500 (LKR)
    private double minimumOrderValue;
    private double maximumDiscount;
    private int usageLimit;
    private int usedCount;
    private boolean isActive;
    private Date expiryDate;

    public PromoCode() {
    }

    public PromoCode(String promoCodeId, String code, String discountType,
                     double discountValue, double minimumOrderValue,
                     int usageLimit, Date expiryDate) {
        this.promoCodeId = promoCodeId;
        this.code = code;
        this.discountType = discountType;
        this.discountValue = discountValue;
        this.minimumOrderValue = minimumOrderValue;
        this.usageLimit = usageLimit;
        this.usedCount = 0;
        this.isActive = true;
        this.expiryDate = expiryDate;
    }

    public String getPromoCodeId() {
        return promoCodeId;
    }

    public String getCode() {
        return code;
    }

    public String getDiscountType() {
        return discountType;
    }

    public double getDiscountValue() {
        return discountValue;
    }

    public double getMinimumOrderValue() {
        return minimumOrderValue;
    }

    public double getMaximumDiscount() {
        return maximumDiscount;
    }

    public int getUsageLimit() {
        return usageLimit;
    }

    public int getUsedCount() {
        return usedCount;
    }

    public boolean isActive() {
        return isActive;
    }

    public Date getExpiryDate() {
        return expiryDate;
    }

    public void setPromoCodeId(String promoCodeId) {
        this.promoCodeId = promoCodeId;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public void setDiscountType(String discountType) {
        this.discountType = discountType;
    }

    public void setDiscountValue(double discountValue) {
        this.discountValue = discountValue;
    }

    public void setMinimumOrderValue(double minimumOrder) {
        this.minimumOrderValue = minimumOrder;
    }

    public void setMaximumDiscount(double maximumDiscount) {
        this.maximumDiscount = maximumDiscount;
    }

    public void setUsageLimit(int usageLimit) {
        this.usageLimit = usageLimit;
    }

    public void setUsedCount(int usedCount) {
        this.usedCount = usedCount;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public void setExpiryDate(Date expiryDate) {
        this.expiryDate = expiryDate;
    }

    public boolean isValid() {
        if (!isActive) return false;
        if (usedCount >= usageLimit) return false;
        if (expiryDate != null && new Date().after(expiryDate)) return false;
        return true;
    }

    public double calculateDiscount(double orderTotal) {
        if (!isValid() || orderTotal < minimumOrderValue) return 0.0;
        if (TYPE_PERCENTAGE.equals(discountType)) {
            double discount = orderTotal * (discountValue / 100.0);
            return (maximumDiscount > 0) ? Math.min(discount, maximumDiscount) : discount;
        } else {
            return Math.min(discountValue, orderTotal);
        }
    }
}
