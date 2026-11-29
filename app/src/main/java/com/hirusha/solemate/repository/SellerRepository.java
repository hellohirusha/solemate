package com.hirusha.solemate.repository;

import android.util.Log;

import androidx.lifecycle.MutableLiveData;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.SetOptions;
import com.hirusha.solemate.model.Seller;
import com.hirusha.solemate.utils.Constants;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SellerRepository {

    private static final String TAG = "SellerRepository";

    private final FirebaseFirestore db;
    private static SellerRepository instance;

    // Store active listeners so they can be detached
    private ListenerRegistration pendingSellersListener;
    private ListenerRegistration allSellersListener;
    private ListenerRegistration sellerByIdListener;

    public static SellerRepository getInstance() {
        if (instance == null) instance = new SellerRepository();
        return instance;
    }

    private SellerRepository() {
        db = FirebaseFirestore.getInstance();
    }

    // ── Register seller ───────────────────────────────────────────────────────

    public void registerSeller(Seller seller,
                               MutableLiveData<Seller> sellerLiveData,
                               MutableLiveData<String> errorLiveData) {
        db.collection(Constants.COLLECTION_SELLERS)
                .document(seller.getSellerId())
                .set(seller)
                .addOnSuccessListener(v -> sellerLiveData.postValue(seller))
                .addOnFailureListener(e -> errorLiveData.postValue(e.getMessage()));
    }

    // ── Get seller by id - REAL-TIME LISTENER ─────────────────────────────────

    public ListenerRegistration getSellerById(String sellerId,
                                              MutableLiveData<Seller> sellerLiveData,
                                              MutableLiveData<String> errorLiveData) {
        // Detach previous listener if exists
        if (sellerByIdListener != null) {
            sellerByIdListener.remove();
        }

        sellerByIdListener = db.collection(Constants.COLLECTION_SELLERS)
                .document(sellerId)
                .addSnapshotListener((snap, e) -> {
                    if (e != null) {
                        Log.e(TAG, "getSellerById listener failed", e);
                        errorLiveData.postValue(e.getMessage());
                        return;
                    }

                    if (snap != null && snap.exists()) {
                        Seller s = toSeller(snap);
                        if (s != null) {
                            sellerLiveData.postValue(s);
                        } else {
                            errorLiveData.postValue("Seller not found.");
                        }
                    } else {
                        errorLiveData.postValue("Seller not found.");
                    }
                });

        return sellerByIdListener;
    }

    // ── Get pending seller applications (admin) - REAL-TIME LISTENER ──────────

    public ListenerRegistration getPendingSellers(MutableLiveData<List<Seller>> sellersLiveData,
                                                  MutableLiveData<String> errorLiveData) {
        // Detach previous listener if exists
        if (pendingSellersListener != null) {
            pendingSellersListener.remove();
        }

        pendingSellersListener = db.collection(Constants.COLLECTION_SELLERS)
                .whereEqualTo("approvalStatus", Seller.STATUS_PENDING)
                .addSnapshotListener((snap, e) -> {
                    if (e != null) {
                        Log.e(TAG, "getPendingSellers listener failed", e);
                        errorLiveData.postValue(e.getMessage());
                        return;
                    }

                    if (snap != null) {
                        List<Seller> list = new ArrayList<>();
                        for (var doc : snap) {
                            Seller s = toSeller(doc);
                            if (s != null) list.add(s);
                        }
                        // Oldest first (FIFO)
                        sortByRegisteredAtAsc(list);
                        sellersLiveData.postValue(list);
                    }
                });

        return pendingSellersListener;
    }

    // ── Get all sellers (admin) - REAL-TIME LISTENER ──────────────────────────

    public ListenerRegistration getAllSellers(MutableLiveData<List<Seller>> sellersLiveData,
                                              MutableLiveData<String> errorLiveData) {
        // Detach previous listener if exists
        if (allSellersListener != null) {
            allSellersListener.remove();
        }

        allSellersListener = db.collection(Constants.COLLECTION_SELLERS)
                .addSnapshotListener((snap, e) -> {
                    if (e != null) {
                        Log.e(TAG, "getAllSellers listener failed", e);
                        errorLiveData.postValue(e.getMessage());
                        return;
                    }

                    if (snap != null) {
                        List<Seller> list = new ArrayList<>();
                        for (var doc : snap) {
                            Seller s = toSeller(doc);
                            if (s != null) list.add(s);
                        }
                        // Newest first
                        sortByRegisteredAtDesc(list);
                        sellersLiveData.postValue(list);
                    }
                });

        return allSellersListener;
    }

    // ── Detach all listeners ──────────────────────────────────────────────────

    public void detachAllListeners() {
        if (pendingSellersListener != null) {
            pendingSellersListener.remove();
            pendingSellersListener = null;
        }
        if (allSellersListener != null) {
            allSellersListener.remove();
            allSellersListener = null;
        }
        if (sellerByIdListener != null) {
            sellerByIdListener.remove();
            sellerByIdListener = null;
        }
        Log.d(TAG, "All listeners detached");
    }

    // ── Approve seller ────────────────────────────────────────────────────────

    public void approveSeller(String sellerId,
                              MutableLiveData<Boolean> successLiveData,
                              MutableLiveData<String> errorLiveData) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("approvalStatus", Seller.STATUS_APPROVED);
        updates.put("active", true);
        updates.put("isActive", true);
        updates.put("approvedAt", com.google.firebase.firestore.FieldValue.serverTimestamp());

        db.collection(Constants.COLLECTION_SELLERS)
                .document(sellerId)
                .update(updates)
                .addOnSuccessListener(v -> {
                    // Also update user role to SELLER
                    db.collection(Constants.COLLECTION_USERS)
                            .document(sellerId)
                            .update("role", "SELLER")
                            .addOnSuccessListener(x -> successLiveData.postValue(true))
                            .addOnFailureListener(e -> errorLiveData.postValue(e.getMessage()));
                })
                .addOnFailureListener(e -> errorLiveData.postValue(e.getMessage()));
    }

    // ── Reject seller ─────────────────────────────────────────────────────────

    public void rejectSeller(String sellerId, String reason,
                             MutableLiveData<Boolean> successLiveData,
                             MutableLiveData<String> errorLiveData) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("approvalStatus", Seller.STATUS_REJECTED);
        updates.put("rejectionReason", reason);
        updates.put("active", false);
        updates.put("isActive", false);

        db.collection(Constants.COLLECTION_SELLERS)
                .document(sellerId)
                .update(updates)
                .addOnSuccessListener(v -> successLiveData.postValue(true))
                .addOnFailureListener(e -> errorLiveData.postValue(e.getMessage()));
    }

    // ── Suspend seller ────────────────────────────────────────────────────────

    public void suspendSeller(String sellerId,
                              MutableLiveData<Boolean> successLiveData,
                              MutableLiveData<String> errorLiveData) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("approvalStatus", Seller.STATUS_SUSPENDED);
        updates.put("active", false);
        updates.put("isActive", false);

        db.collection(Constants.COLLECTION_SELLERS)
                .document(sellerId)
                .update(updates)
                .addOnSuccessListener(v -> successLiveData.postValue(true))
                .addOnFailureListener(e -> errorLiveData.postValue(e.getMessage()));
    }

    // ── Update seller store info ──────────────────────────────────────────────

    public void updateStoreInfo(String sellerId, Map<String, Object> updates,
                                MutableLiveData<Boolean> successLiveData,
                                MutableLiveData<String> errorLiveData) {
        db.collection(Constants.COLLECTION_SELLERS)
                .document(sellerId)
                .set(updates, SetOptions.merge())
                .addOnSuccessListener(v -> successLiveData.postValue(true))
                .addOnFailureListener(e -> errorLiveData.postValue(e.getMessage()));
    }

    // ── Client-side sort helpers ──────────────────────────────────────────────

    private Seller toSeller(com.google.firebase.firestore.DocumentSnapshot doc) {
        Seller seller = doc.toObject(Seller.class);
        if (seller == null) return null;

        Boolean active = doc.getBoolean("isActive");
        if (active == null) active = doc.getBoolean("active");
        if (active != null) seller.setActive(active);
        return seller;
    }

    private void sortByRegisteredAtAsc(List<Seller> list) {
        Collections.sort(list, (a, b) -> {
            if (a.getRegisteredAt() == null && b.getRegisteredAt() == null) return 0;
            if (a.getRegisteredAt() == null) return 1;
            if (b.getRegisteredAt() == null) return -1;
            return a.getRegisteredAt().compareTo(b.getRegisteredAt());
        });
    }

    private void sortByRegisteredAtDesc(List<Seller> list) {
        Collections.sort(list, (a, b) -> {
            if (a.getRegisteredAt() == null && b.getRegisteredAt() == null) return 0;
            if (a.getRegisteredAt() == null) return 1;
            if (b.getRegisteredAt() == null) return -1;
            return b.getRegisteredAt().compareTo(a.getRegisteredAt());
        });
    }
}
