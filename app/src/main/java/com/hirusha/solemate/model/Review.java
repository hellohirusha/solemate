package com.hirusha.solemate.model;

import com.google.firebase.firestore.IgnoreExtraProperties;
import com.google.firebase.firestore.ServerTimestamp;

import java.util.Date;

@IgnoreExtraProperties
public class Review {

    private String reviewId;
    private String productId;
    private String sellerId;
    private String buyerId;
    private String buyerName;
    private String buyerProfileImageUrl;
    private String orderId;
    private float rating;         // 1.0 – 5.0
    private String comment;
    private boolean isVerifiedPurchase;

    @ServerTimestamp
    private Date createdAt;

    // Required no-arg constructor
    public Review() {
    }

    public Review(String reviewId, String productId, String sellerId,
                  String buyerId, String buyerName, String orderId,
                  float rating, String comment) {
        this.reviewId = reviewId;
        this.productId = productId;
        this.sellerId = sellerId;
        this.buyerId = buyerId;
        this.buyerName = buyerName;
        this.orderId = orderId;
        this.rating = rating;
        this.comment = comment;
        this.isVerifiedPurchase = true;
    }

    // ── Getters ──────────────────────────────────────────────────────────────

    public String getReviewId() {
        return reviewId;
    }

    public String getProductId() {
        return productId;
    }

    public String getSellerId() {
        return sellerId;
    }

    public String getBuyerId() {
        return buyerId;
    }

    public String getBuyerName() {
        return buyerName;
    }

    public String getBuyerProfileImageUrl() {
        return buyerProfileImageUrl;
    }

    public String getOrderId() {
        return orderId;
    }

    public float getRating() {
        return rating;
    }

    public String getComment() {
        return comment;
    }

    public boolean isVerifiedPurchase() {
        return isVerifiedPurchase;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    // ── Setters ──────────────────────────────────────────────────────────────

    public void setReviewId(String reviewId) {
        this.reviewId = reviewId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public void setSellerId(String sellerId) {
        this.sellerId = sellerId;
    }

    public void setBuyerId(String buyerId) {
        this.buyerId = buyerId;
    }

    public void setBuyerName(String buyerName) {
        this.buyerName = buyerName;
    }

    public void setBuyerProfileImageUrl(String buyerProfileImageUrl) {
        this.buyerProfileImageUrl = buyerProfileImageUrl;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public void setRating(float rating) {
        this.rating = rating;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public void setVerifiedPurchase(boolean verifiedPurchase) {
        isVerifiedPurchase = verifiedPurchase;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }
}
