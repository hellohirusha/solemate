package com.hirusha.solemate.fragment;

import android.os.Bundle;
import android.util.Log;
import android.view.*;
import android.widget.*;

import androidx.annotation.*;
import androidx.fragment.app.Fragment;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.DocumentReference;
import com.hirusha.solemate.R;
import com.hirusha.solemate.model.Broadcast;
import com.hirusha.solemate.model.Notification;
import com.hirusha.solemate.utils.*;
import com.hirusha.solemate.databinding.FragmentAdminBroadcastBinding;

import java.util.ArrayList;
import java.util.List;

public class AdminBroadcastFragment extends Fragment {

    private static final String TAG = "AdminBroadcastFragment";
    private FragmentAdminBroadcastBinding binding;
    private String selectedAudience = Broadcast.TARGET_ALL;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAdminBroadcastBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {

        binding.toggleAudience.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) return;
            if (checkedId == R.id.btnAllUsers) selectedAudience = Broadcast.TARGET_ALL;
            else if (checkedId == R.id.btnBuyers) selectedAudience = Broadcast.TARGET_BUYERS;
            else if (checkedId == R.id.btnSellers) selectedAudience = Broadcast.TARGET_SELLERS;
        });
        binding.toggleAudience.check(R.id.btnAllUsers);

        binding.btnSend.setOnClickListener(v -> sendBroadcast());
    }

    private void sendBroadcast() {
        String title = binding.etTitle.getText() != null ? binding.etTitle.getText().toString().trim() : "";
        String msg = binding.etMessage.getText() != null ? binding.etMessage.getText().toString().trim() : "";
        if (title.isEmpty() || msg.isEmpty()) {
            ToastUtils.show(requireContext(), getString(R.string.fill_all_fields));
            return;
        }

        binding.btnSend.setEnabled(false);
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        SessionManager session = SessionManager.getInstance(requireContext());

        // 1. Save broadcast record
        DocumentReference broadcastRef = db.collection(Constants.COLLECTION_BROADCASTS).document();
        Broadcast broadcast = new Broadcast(
                broadcastRef.getId(), session.getUid(), title, msg, selectedAudience);
        broadcast.setSent(true);

        broadcastRef.set(broadcast)
                .addOnSuccessListener(v -> {
                    Log.d(TAG, "Broadcast saved: " + broadcastRef.getId());
                    // 2. Query target users and create notifications
                    createNotificationsForAudience(db, title, msg, session.getUid());
                })
                .addOnFailureListener(e -> {
                    binding.btnSend.setEnabled(true);
                    Log.e(TAG, "Failed to save broadcast", e);
                    ToastUtils.show(requireContext(), "Failed to send: " + e.getMessage());
                });
    }

    private void createNotificationsForAudience(FirebaseFirestore db, String title,
                                                 String message, String adminId) {
        // Build the query based on target audience
        com.google.firebase.firestore.Query query = db.collection(Constants.COLLECTION_USERS);

        if (Broadcast.TARGET_BUYERS.equals(selectedAudience)) {
            query = query.whereEqualTo("role", "BUYER");
        } else if (Broadcast.TARGET_SELLERS.equals(selectedAudience)) {
            query = query.whereEqualTo("role", "SELLER");
        }
        // TARGET_ALL → no filter, get all users

        query.get().addOnSuccessListener(snap -> {
            if (snap == null || snap.isEmpty()) {
                binding.btnSend.setEnabled(true);
                ToastUtils.show(requireContext(), "No recipients found.");
                return;
            }

            com.google.firebase.firestore.WriteBatch batch = db.batch();
            int count = 0;

            for (var doc : snap.getDocuments()) {
                String recipientId = doc.getId();
                // Don't send to the admin themselves
                if (recipientId.equals(adminId)) continue;

                DocumentReference notifRef =
                        db.collection(Constants.COLLECTION_NOTIFICATIONS).document();
                Notification notif = new Notification(
                        notifRef.getId(), recipientId, title, message,
                        Notification.TYPE_ADMIN_BROADCAST, "");
                batch.set(notifRef, notif);
                count++;
            }

            if (count == 0) {
                binding.btnSend.setEnabled(true);
                ToastUtils.show(requireContext(), "No recipients found.");
                return;
            }

            int finalCount = count;
            batch.commit()
                    .addOnSuccessListener(v -> {
                        binding.btnSend.setEnabled(true);
                        binding.etTitle.setText("");
                        binding.etMessage.setText("");
                        ToastUtils.show(requireContext(),
                                "Notification sent to " + finalCount + " user(s)!");
                        Log.d(TAG, "Created " + finalCount + " notification docs");
                    })
                    .addOnFailureListener(e -> {
                        binding.btnSend.setEnabled(true);
                        Log.e(TAG, "Failed to create notifications", e);
                        ToastUtils.show(requireContext(),
                                "Broadcast saved but notification delivery failed.");
                    });
        }).addOnFailureListener(e -> {
            binding.btnSend.setEnabled(true);
            Log.e(TAG, "Failed to query users", e);
            ToastUtils.show(requireContext(), "Failed to query recipients.");
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}