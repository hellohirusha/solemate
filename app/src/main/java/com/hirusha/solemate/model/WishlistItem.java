package com.hirusha.solemate.model;

import com.google.firebase.firestore.IgnoreExtraProperties;
import com.google.firebase.firestore.ServerTimestamp;

import java.util.Date;

@IgnoreExtraProperties
public class WishlistItem {
    private String wishlistItemId;
    private String userId;
    private String productId;
    private String productName;
    private String brand;
    private String thumbnailUrl;
    private double price;
    private double discountedPrice;
    private boolean hasDiscount;
    @ServerTimestamp
    private Date addedAt;

    public WishlistItem() {
    }

    public WishlistItem(String wishlistItemId, String userId, String productId,
                        String productName, String brand, String thumbnailUrl,
                        double price, double discountedPrice, boolean hasDiscount) {
        this.wishlistItemId = wishlistItemId;
        this.userId = userId;
        this.productId = productId;
        this.productName = productName;
        this.brand = brand;
        this.thumbnailUrl = thumbnailUrl;
        this.price = price;
        this.discountedPrice = discountedPrice;
        this.hasDiscount = hasDiscount;
    }

    public String getWishlistItemId() {
        return wishlistItemId;
    }

    public String getUserId() {
        return userId;
    }

    public String getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public String getBrand() {
        return brand;
    }

    public String getThumbnailUrl() {
        return thumbnailUrl;
    }

    public double getPrice() {
        return price;
    }

    public double getDiscountedPrice() {
        return discountedPrice;
    }

    public boolean isHasDiscount() {
        return hasDiscount;
    }

    public Date getAddedAt() {
        return addedAt;
    }

    public void setWishlistItemId(String wishlistItemId) {
        this.wishlistItemId = wishlistItemId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public void setThumbnailUrl(String thumbnailUrl) {
        this.thumbnailUrl = thumbnailUrl;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public void setDiscountedPrice(double dp) {
        this.discountedPrice = dp;
    }

    public void setHasDiscount(boolean hasDiscount) {
        this.hasDiscount = hasDiscount;
    }

    public void setAddedAt(Date addedAt) {
        this.addedAt = addedAt;
    }

    public double getEffectivePrice() {
        return hasDiscount ? discountedPrice : price;
    }
}
