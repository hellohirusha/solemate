package com.hirusha.solemate.model;

import com.google.firebase.firestore.IgnoreExtraProperties;
import com.google.firebase.firestore.ServerTimestamp;

import java.util.Date;

@IgnoreExtraProperties
public class Broadcast {

    public static final String TARGET_ALL = "ALL";
    public static final String TARGET_BUYERS = "BUYERS";
    public static final String TARGET_SELLERS = "SELLERS";

    private String broadcastId;
    private String sentBy;           // adminId
    private String title;
    private String message;
    private String targetAudience;
    private int recipientCount;
    private boolean isSent;

    @ServerTimestamp
    private Date sentAt;

    public Broadcast() {
    }

    public Broadcast(String broadcastId, String sentBy, String title,
                     String message, String targetAudience) {
        this.broadcastId = broadcastId;
        this.sentBy = sentBy;
        this.title = title;
        this.message = message;
        this.targetAudience = targetAudience;
        this.recipientCount = 0;
        this.isSent = false;
    }

    public String getBroadcastId() {
        return broadcastId;
    }

    public String getSentBy() {
        return sentBy;
    }

    public String getTitle() {
        return title;
    }

    public String getMessage() {
        return message;
    }

    public String getTargetAudience() {
        return targetAudience;
    }

    public int getRecipientCount() {
        return recipientCount;
    }

    public boolean isSent() {
        return isSent;
    }

    public Date getSentAt() {
        return sentAt;
    }

    public void setBroadcastId(String broadcastId) {
        this.broadcastId = broadcastId;
    }

    public void setSentBy(String sentBy) {
        this.sentBy = sentBy;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void setTargetAudience(String targetAudience) {
        this.targetAudience = targetAudience;
    }

    public void setRecipientCount(int recipientCount) {
        this.recipientCount = recipientCount;
    }

    public void setSent(boolean sent) {
        isSent = sent;
    }

    public void setSentAt(Date sentAt) {
        this.sentAt = sentAt;
    }
}
