package com.hirusha.solemate.model;

import com.google.firebase.firestore.IgnoreExtraProperties;
import com.google.firebase.firestore.ServerTimestamp;

import java.util.Date;

@IgnoreExtraProperties
public class Dispute {

    public static final String STATUS_OPEN = "OPEN";
    public static final String STATUS_UNDER_REVIEW = "UNDER_REVIEW";
    public static final String STATUS_RESOLVED = "RESOLVED";
    public static final String STATUS_CLOSED = "CLOSED";

    private String disputeId;
    private String orderId;
    private String buyerId;
    private String buyerName;
    private String sellerId;
    private String storeName;
    private String subject;
    private String description;
    private String status;
    private String adminNote;
    private String resolution;

    @ServerTimestamp
    private Date openedAt;
    private Date resolvedAt;

    public Dispute() {
    }

    public Dispute(String disputeId, String orderId, String buyerId,
                   String buyerName, String sellerId, String storeName,
                   String subject, String description) {
        this.disputeId = disputeId;
        this.orderId = orderId;
        this.buyerId = buyerId;
        this.buyerName = buyerName;
        this.sellerId = sellerId;
        this.storeName = storeName;
        this.subject = subject;
        this.description = description;
        this.status = STATUS_OPEN;
    }

    public String getDisputeId() {
        return disputeId;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getBuyerId() {
        return buyerId;
    }

    public String getBuyerName() {
        return buyerName;
    }

    public String getSellerId() {
        return sellerId;
    }

    public String getStoreName() {
        return storeName;
    }

    public String getSubject() {
        return subject;
    }

    public String getDescription() {
        return description;
    }

    public String getStatus() {
        return status;
    }

    public String getAdminNote() {
        return adminNote;
    }

    public String getResolution() {
        return resolution;
    }

    public Date getOpenedAt() {
        return openedAt;
    }

    public Date getResolvedAt() {
        return resolvedAt;
    }

    public void setDisputeId(String disputeId) {
        this.disputeId = disputeId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public void setBuyerId(String buyerId) {
        this.buyerId = buyerId;
    }

    public void setBuyerName(String buyerName) {
        this.buyerName = buyerName;
    }

    public void setSellerId(String sellerId) {
        this.sellerId = sellerId;
    }

    public void setStoreName(String storeName) {
        this.storeName = storeName;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setAdminNote(String adminNote) {
        this.adminNote = adminNote;
    }

    public void setResolution(String resolution) {
        this.resolution = resolution;
    }

    public void setOpenedAt(Date openedAt) {
        this.openedAt = openedAt;
    }

    public void setResolvedAt(Date resolvedAt) {
        this.resolvedAt = resolvedAt;
    }

    public boolean isOpen() {
        return STATUS_OPEN.equals(status);
    }

    public boolean isResolved() {
        return STATUS_RESOLVED.equals(status);
    }
}
