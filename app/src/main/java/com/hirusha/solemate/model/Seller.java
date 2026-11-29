package com.hirusha.solemate.model;

import com.google.firebase.firestore.IgnoreExtraProperties;
import com.google.firebase.firestore.ServerTimestamp;

import java.util.Date;

@IgnoreExtraProperties
public class Seller {

    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_APPROVED = "APPROVED";
    public static final String STATUS_REJECTED = "REJECTED";
    public static final String STATUS_SUSPENDED = "SUSPENDED";

    private String sellerId;          // same as User uid
    private String storeName;
    private String storeDescription;
    private String storeBannerUrl;
    private String storeLogoUrl;
    private String ownerName;
    private String email;
    private String phoneNumber;
    private String businessRegNumber;
    private String nicNumber;
    private String bankAccountName;
    private String bankAccountNumber;
    private String bankName;
    private String bankBranch;
    private String storeAddress;
    private String approvalStatus;
    private String rejectionReason;
    private double rating;
    private int totalReviews;
    private int totalProducts;
    private int followerCount;
    private double totalRevenue;
    private boolean isActive;

    // Google Maps store location
    private double storeLatitude;
    private double storeLongitude;
    private String storeCity;
    private String storeDistrict;

    @ServerTimestamp
    private Date registeredAt;

    @ServerTimestamp
    private Date approvedAt;

    // Required no-arg constructor
    public Seller() {
    }

    public Seller(String sellerId, String storeName, String ownerName,
                  String email, String phoneNumber) {
        this.sellerId = sellerId;
        this.storeName = storeName;
        this.ownerName = ownerName;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.approvalStatus = STATUS_PENDING;
        this.rating = 0.0;
        this.totalReviews = 0;
        this.totalProducts = 0;
        this.followerCount = 0;
        this.totalRevenue = 0.0;
        this.isActive = false;
        this.storeLatitude = 0.0;
        this.storeLongitude = 0.0;
    }

    // ── Getters ──────────────────────────────────────────────────────────────

    public String getSellerId() { return sellerId; }
    public String getStoreName() { return storeName; }
    public String getStoreDescription() { return storeDescription; }
    public String getStoreBannerUrl() { return storeBannerUrl; }
    public String getStoreLogoUrl() { return storeLogoUrl; }
    public String getOwnerName() { return ownerName; }
    public String getEmail() { return email; }
    public String getPhoneNumber() { return phoneNumber; }
    public String getBusinessRegNumber() { return businessRegNumber; }
    public String getNicNumber() { return nicNumber; }
    public String getBankAccountName() { return bankAccountName; }
    public String getBankAccountNumber() { return bankAccountNumber; }
    public String getBankName() { return bankName; }
    public String getBankBranch() { return bankBranch; }
    public String getStoreAddress() { return storeAddress; }
    public String getApprovalStatus() { return approvalStatus; }
    public String getRejectionReason() { return rejectionReason; }
    public double getRating() { return rating; }
    public int getTotalReviews() { return totalReviews; }
    public int getTotalProducts() { return totalProducts; }
    public int getFollowerCount() { return followerCount; }
    public double getTotalRevenue() { return totalRevenue; }
    public boolean isActive() { return isActive; }
    public double getStoreLatitude() { return storeLatitude; }
    public double getStoreLongitude() { return storeLongitude; }
    public String getStoreCity() { return storeCity; }
    public String getStoreDistrict() { return storeDistrict; }
    public Date getRegisteredAt() { return registeredAt; }
    public Date getApprovedAt() { return approvedAt; }

    // ── Setters ──────────────────────────────────────────────────────────────

    public void setSellerId(String sellerId) { this.sellerId = sellerId; }
    public void setStoreName(String storeName) { this.storeName = storeName; }
    public void setStoreDescription(String storeDescription) { this.storeDescription = storeDescription; }
    public void setStoreBannerUrl(String storeBannerUrl) { this.storeBannerUrl = storeBannerUrl; }
    public void setStoreLogoUrl(String storeLogoUrl) { this.storeLogoUrl = storeLogoUrl; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }
    public void setEmail(String email) { this.email = email; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public void setBusinessRegNumber(String businessRegNumber) { this.businessRegNumber = businessRegNumber; }
    public void setNicNumber(String nicNumber) { this.nicNumber = nicNumber; }
    public void setBankAccountName(String bankAccountName) { this.bankAccountName = bankAccountName; }
    public void setBankAccountNumber(String bankAccountNumber) { this.bankAccountNumber = bankAccountNumber; }
    public void setBankName(String bankName) { this.bankName = bankName; }
    public void setBankBranch(String bankBranch) { this.bankBranch = bankBranch; }
    public void setStoreAddress(String storeAddress) { this.storeAddress = storeAddress; }
    public void setApprovalStatus(String approvalStatus) { this.approvalStatus = approvalStatus; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }
    public void setRating(double rating) { this.rating = rating; }
    public void setTotalReviews(int totalReviews) { this.totalReviews = totalReviews; }
    public void setTotalProducts(int totalProducts) { this.totalProducts = totalProducts; }
    public void setFollowerCount(int followerCount) { this.followerCount = followerCount; }
    public void setTotalRevenue(double totalRevenue) { this.totalRevenue = totalRevenue; }
    public void setActive(boolean active) { isActive = active; }
    public void setStoreLatitude(double storeLatitude) { this.storeLatitude = storeLatitude; }
    public void setStoreLongitude(double storeLongitude) { this.storeLongitude = storeLongitude; }
    public void setStoreCity(String storeCity) { this.storeCity = storeCity; }
    public void setStoreDistrict(String storeDistrict) { this.storeDistrict = storeDistrict; }
    public void setRegisteredAt(Date registeredAt) { this.registeredAt = registeredAt; }
    public void setApprovedAt(Date approvedAt) { this.approvedAt = approvedAt; }

    // ── Helpers ──────────────────────────────────────────────────────────────

    public boolean isPending() { return STATUS_PENDING.equals(approvalStatus); }
    public boolean isApproved() { return STATUS_APPROVED.equals(approvalStatus); }
    public boolean isRejected() { return STATUS_REJECTED.equals(approvalStatus); }
    public boolean isSuspended() { return STATUS_SUSPENDED.equals(approvalStatus); }
    public boolean hasLocation() { return storeLatitude != 0.0 && storeLongitude != 0.0; }
}
