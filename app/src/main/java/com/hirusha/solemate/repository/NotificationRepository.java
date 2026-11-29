package com.hirusha.solemate.repository;

import android.util.Log;

import androidx.lifecycle.MutableLiveData;

import com.google.firebase.firestore.FirebaseFirestore;
import com.hirusha.solemate.model.Notification;
import com.hirusha.solemate.utils.Constants;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// ── NotificationRepository ───────────────────────────────────────────────────

class NotificationRepository {

    private static final String TAG = "NotificationRepository";

    private final FirebaseFirestore db;
    private static NotificationRepository instance;

    static NotificationRepository getInstance() {
        if (instance == null) instance = new NotificationRepository();
        return instance;
    }

    private NotificationRepository() {
        db = FirebaseFirestore.getInstance();
    }

    // No orderBy — sort client-side to avoid composite index requirement
    void getNotificationsForUser(String userId,
                                 MutableLiveData<List<Notification>> liveData,
                                 MutableLiveData<String> errorLiveData) {
        db.collection(Constants.COLLECTION_NOTIFICATIONS)
                .whereEqualTo("recipientId", userId)
                .limit(50)
                .addSnapshotListener((snap, e) -> {
                    if (e != null) {
                        Log.e(TAG, "getNotificationsForUser failed", e);
                        errorLiveData.postValue(e.getMessage());
                        return;
                    }
                    List<Notification> list = new ArrayList<>();
                    if (snap != null) {
                        for (var doc : snap) {
                            Notification n = doc.toObject(Notification.class);
                            if (n != null) {
                                n.setNotificationId(doc.getId());
                                list.add(n);
                            }
                        }
                    }
                    // Sort newest first client-side
                    Collections.sort(list, (a, b) -> {
                        if (a.getCreatedAt() == null && b.getCreatedAt() == null) return 0;
                        if (a.getCreatedAt() == null) return 1;
                        if (b.getCreatedAt() == null) return -1;
                        return b.getCreatedAt().compareTo(a.getCreatedAt());
                    });
                    liveData.postValue(list);
                });
    }

    void markAsRead(String notificationId,
                    MutableLiveData<Boolean> successLiveData,
                    MutableLiveData<String> errorLiveData) {
        db.collection(Constants.COLLECTION_NOTIFICATIONS)
                .document(notificationId)
                .update("isRead", true)
                .addOnSuccessListener(v -> successLiveData.postValue(true))
                .addOnFailureListener(ex -> errorLiveData.postValue(ex.getMessage()));
    }

    void markAllAsRead(String userId,
                       MutableLiveData<Boolean> successLiveData,
                       MutableLiveData<String> errorLiveData) {
        db.collection(Constants.COLLECTION_NOTIFICATIONS)
                .whereEqualTo("recipientId", userId)
                .whereEqualTo("isRead", false)
                .get()
                .addOnSuccessListener(snap -> {
                    if (snap.isEmpty()) {
                        successLiveData.postValue(true);
                        return;
                    }
                    com.google.firebase.firestore.WriteBatch batch = db.batch();
                    for (var doc : snap) batch.update(doc.getReference(), "isRead", true);
                    batch.commit()
                            .addOnSuccessListener(v -> successLiveData.postValue(true))
                            .addOnFailureListener(ex -> errorLiveData.postValue(ex.getMessage()));
                })
                .addOnFailureListener(ex -> errorLiveData.postValue(ex.getMessage()));
    }

    void deleteNotification(String notificationId,
                            MutableLiveData<Boolean> successLiveData,
                            MutableLiveData<String> errorLiveData) {
        db.collection(Constants.COLLECTION_NOTIFICATIONS)
                .document(notificationId)
                .delete()
                .addOnSuccessListener(v -> successLiveData.postValue(true))
                .addOnFailureListener(ex -> errorLiveData.postValue(ex.getMessage()));
    }

    void saveNotification(Notification notification,
                          MutableLiveData<Boolean> successLiveData,
                          MutableLiveData<String> errorLiveData) {
        com.google.firebase.firestore.DocumentReference ref =
                db.collection(Constants.COLLECTION_NOTIFICATIONS).document();
        notification.setNotificationId(ref.getId());
        ref.set(notification)
                .addOnSuccessListener(v -> successLiveData.postValue(true))
                .addOnFailureListener(ex -> errorLiveData.postValue(ex.getMessage()));
    }
}
