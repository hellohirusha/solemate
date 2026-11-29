package com.hirusha.solemate.activity;

import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.hirusha.solemate.R;
import com.hirusha.solemate.adapter.NotificationAdapter;
import com.hirusha.solemate.databinding.ActivityNotificationInboxBinding;
import com.hirusha.solemate.listener.OnNotificationClickListener;
import com.hirusha.solemate.model.Notification;
import com.hirusha.solemate.utils.Constants;
import com.hirusha.solemate.utils.SessionManager;
import com.hirusha.solemate.utils.ToastUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class NotificationInboxActivity extends BaseActivity implements OnNotificationClickListener {

    private static final String TAG = "NotificationInbox";
    private ActivityNotificationInboxBinding binding;
    private NotificationAdapter adapter;
    private ListenerRegistration notifListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityNotificationInboxBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.btnBack.setOnClickListener(v -> finish());

        adapter = new NotificationAdapter(this, new ArrayList<>(), this);
        binding.rvNotifications.setLayoutManager(new LinearLayoutManager(this));
        binding.rvNotifications.setAdapter(adapter);

        loadNotifications();
    }

    private void loadNotifications() {
        String userId = SessionManager.getInstance(this).getUid();
        if (userId.isEmpty()) return;

        FirebaseFirestore db = FirebaseFirestore.getInstance();

        // Listen for notifications addressed to this user
        notifListener = db.collection(Constants.COLLECTION_NOTIFICATIONS)
                .whereEqualTo("recipientId", userId)
                .addSnapshotListener((snap, e) -> {
                    if (e != null) {
                        Log.e(TAG, "Notification listener failed", e);
                        return;
                    }
                    if (snap != null) {
                        List<Notification> list = new ArrayList<>();
                        for (var doc : snap.getDocuments()) {
                            Notification n = doc.toObject(Notification.class);
                            if (n != null) {
                                n.setNotificationId(doc.getId());
                                list.add(n);
                            }
                        }
                        // Sort newest first
                        Collections.sort(list, (a, b) -> {
                            if (a.getCreatedAt() == null && b.getCreatedAt() == null) return 0;
                            if (a.getCreatedAt() == null) return 1;
                            if (b.getCreatedAt() == null) return -1;
                            return b.getCreatedAt().compareTo(a.getCreatedAt());
                        });
                        adapter.updateNotifications(list);
                        Log.d(TAG, "Loaded " + list.size() + " notifications for " + userId);
                    }
                });
    }

    @Override
    public void onNotificationClick(Notification notification) {
        // Mark as read on tap
        if (!notification.isRead()) {
            FirebaseFirestore.getInstance()
                    .collection(Constants.COLLECTION_NOTIFICATIONS)
                    .document(notification.getNotificationId())
                    .update("isRead", true);
        }
    }

    @Override
    public void onMarkAsRead(Notification notification) {
        FirebaseFirestore.getInstance()
                .collection(Constants.COLLECTION_NOTIFICATIONS)
                .document(notification.getNotificationId())
                .update("isRead", true);
    }

    @Override
    public void onDeleteNotification(Notification notification) {
        FirebaseFirestore.getInstance()
                .collection(Constants.COLLECTION_NOTIFICATIONS)
                .document(notification.getNotificationId())
                .delete()
                .addOnSuccessListener(v -> ToastUtils.show(this, "Notification deleted"))
                .addOnFailureListener(e -> ToastUtils.show(this, "Delete failed"));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (notifListener != null) {
            notifListener.remove();
        }
        binding = null;
    }
}
