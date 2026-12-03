package com.hirusha.solemate.model;

import com.google.firebase.firestore.IgnoreExtraProperties;
import com.google.firebase.firestore.ServerTimestamp;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@IgnoreExtraProperties
public class Product {

    public static final String GENDER_MEN = "Men";
    public static final String GENDER_WOMEN = "Women";
    public static final String GENDER_UNISEX = "Unisex";

    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_ACTIVE = "ACTIVE";
    public static final String STATUS_REJECTED = "REJECTED";
    public static final String STATUS_INACTIVE = "INACTIVE";

    private String productId;
    private String sellerId;
    private String storeName;
    private String productName;
    private String brand;
    private String category;
    private String targetGender;
    private String description;
    private double price;
    private double discountedPrice;
    private boolean hasDiscount;
    private int stockQuantity;
    private List<String> availableSizes;
    private List<String> availableColors;
    private List<String> imageUrls;
    private String thumbnailUrl;
    private String videoUrl;
    private double rating;
    private int totalReviews;
    private String approvalStatus;
    private boolean isActive;
    private boolean isFeatured;

    @ServerTimestamp
    private Date createdAt;

    @ServerTimestamp
    private Date updatedAt;

    // Required no-arg constructor
    public Product() {
        availableSizes = new ArrayList<>();
        availableColors = new ArrayList<>();
        imageUrls = new ArrayList<>();
    }

    public Product(String productId, String sellerId, String storeName,
                   String productName, String brand, String category,
                   String targetGender, String description,
                   double price, int stockQuantity) {
        this();
        this.productId = productId;
        this.sellerId = sellerId;
        this.storeName = storeName;
        this.productName = productName;
        this.brand = brand;
        this.category = category;
        this.targetGender = targetGender;
        this.description = description;
        this.price = price;
        this.discountedPrice = price;
        this.hasDiscount = false;
        this.stockQuantity = stockQuantity;
        this.rating = 0.0;
        this.totalReviews = 0;
        this.approvalStatus = STATUS_PENDING;
        this.isActive = false;
        this.isFeatured = false;
    }

    // ── Getters ──────────────────────────────────────────────────────────────

    public String getProductId() {
        return productId;
    }

    public String getSellerId() {
        return sellerId;
    }

    public String getStoreName() {
        return storeName;
    }

    public String getProductName() {
        return productName;
    }

    public String getBrand() {
        return brand;
    }

    public String getCategory() {
        return category;
    }

    public String getTargetGender() {
        return targetGender;
    }

    public String getDescription() {
        return description;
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

    public int getStockQuantity() {
        return stockQuantity;
    }

    public List<String> getAvailableSizes() {
        return availableSizes;
    }

    public List<String> getAvailableColors() {
        return availableColors;
    }

    public List<String> getImageUrls() {
        return imageUrls;
    }

    public String getThumbnailUrl() {
        return thumbnailUrl;
    }

    public String getVideoUrl() {
        return videoUrl;
    }

    public double getRating() {
        return rating;
    }

    public int getTotalReviews() {
        return totalReviews;
    }

    public String getApprovalStatus() {
        return approvalStatus;
    }

    public boolean isActive() {
        return isActive;
    }

    public boolean isFeatured() {
        return isFeatured;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    // ── Setters ──────────────────────────────────────────────────────────────

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public void setSellerId(String sellerId) {
        this.sellerId = sellerId;
    }

    public void setStoreName(String storeName) {
        this.storeName = storeName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setTargetGender(String targetGender) {
        this.targetGender = targetGender;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public void setDiscountedPrice(double discountedPrice) {
        this.discountedPrice = discountedPrice;
    }

    public void setHasDiscount(boolean hasDiscount) {
        this.hasDiscount = hasDiscount;
    }

    public void setStockQuantity(int stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    public void setAvailableSizes(List<String> sizes) {
        this.availableSizes = sizes;
    }

    public void setAvailableColors(List<String> colors) {
        this.availableColors = colors;
    }

    public void setImageUrls(List<String> imageUrls) {
        this.imageUrls = imageUrls;
    }

    public void setThumbnailUrl(String thumbnailUrl) {
        this.thumbnailUrl = thumbnailUrl;
    }

    public void setVideoUrl(String videoUrl) {
        this.videoUrl = videoUrl;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }

    public void setTotalReviews(int totalReviews) {
        this.totalReviews = totalReviews;
    }

    public void setApprovalStatus(String approvalStatus) {
        this.approvalStatus = approvalStatus;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public void setFeatured(boolean featured) {
        isFeatured = featured;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    public double getEffectivePrice() {
        return hasDiscount ? discountedPrice : price;
    }

    public boolean isInStock() {
        return stockQuantity > 0;
    }

    public String getFirstImageUrl() {
        if (imageUrls != null && !imageUrls.isEmpty()) {
            return imageUrls.get(0);
        }
        return thumbnailUrl != null ? thumbnailUrl : "";
    }
}
