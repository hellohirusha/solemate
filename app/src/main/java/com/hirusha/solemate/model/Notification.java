package com.hirusha.solemate.model;

import com.google.firebase.firestore.IgnoreExtraProperties;
import com.google.firebase.firestore.ServerTimestamp;

import java.util.Date;

@IgnoreExtraProperties
public class Notification {

    public static final String TYPE_ORDER_UPDATE = "ORDER_UPDATE";
    public static final String TYPE_PROMOTIONAL = "PROMOTIONAL";
    public static final String TYPE_SELLER_ALERT = "SELLER_ALERT";
    public static final String TYPE_ADMIN_BROADCAST = "ADMIN_BROADCAST";
    public static final String TYPE_APPROVAL = "APPROVAL";

    private String notificationId;
    private String recipientId;       // userId this belongs to
    private String title;
    private String body;
    private String type;
    private String referenceId;       // orderId / productId / etc.
    private boolean isRead;

    @ServerTimestamp
    private Date createdAt;

    // Required no-arg constructor
    public Notification() {
    }

    public Notification(String notificationId, String recipientId,
                        String title, String body, String type,
                        String referenceId) {
        this.notificationId = notificationId;
        this.recipientId = recipientId;
        this.title = title;
        this.body = body;
        this.type = type;
        this.referenceId = referenceId;
        this.isRead = false;
    }

    // ── Getters ──────────────────────────────────────────────────────────────

    public String getNotificationId() {
        return notificationId;
    }

    public String getRecipientId() {
        return recipientId;
    }

    public String getTitle() {
        return title;
    }

    public String getBody() {
        return body;
    }

    public String getType() {
        return type;
    }

    public String getReferenceId() {
        return referenceId;
    }

    public boolean isRead() {
        return isRead;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    // ── Setters ──────────────────────────────────────────────────────────────

    public void setNotificationId(String notificationId) {
        this.notificationId = notificationId;
    }

    public void setRecipientId(String recipientId) {
        this.recipientId = recipientId;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public void setType(String type) {
        this.type = type;
    }

    public void setReferenceId(String referenceId) {
        this.referenceId = referenceId;
    }

    public void setRead(boolean read) {
        isRead = read;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }
}
