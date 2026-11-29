package com.hirusha.solemate.repository;

import android.util.Log;

import androidx.lifecycle.MutableLiveData;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.hirusha.solemate.model.Order;
import com.hirusha.solemate.utils.Constants;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OrderRepository {

    private static final String TAG = "OrderRepository";

    private final FirebaseFirestore db;
    private static OrderRepository instance;

    // Store active listeners so they can be detached
    private ListenerRegistration buyerOrdersListener;
    private ListenerRegistration sellerOrdersListener;
    private ListenerRegistration allOrdersListener;
    private ListenerRegistration orderByIdListener;

    public static OrderRepository getInstance() {
        if (instance == null) instance = new OrderRepository();
        return instance;
    }

    private OrderRepository() {
        db = FirebaseFirestore.getInstance();
    }

    // ── Place order ───────────────────────────────────────────────────────────

    public void placeOrder(Order order,
                           MutableLiveData<Order> orderLiveData,
                           MutableLiveData<String> errorLiveData,
                           MutableLiveData<Boolean> loadingLiveData) {

        DocumentReference ref =
                db.collection(Constants.COLLECTION_ORDERS).document();

        order.setOrderId(ref.getId());

        ref.set(order)
                .addOnSuccessListener(v -> {
                    loadingLiveData.postValue(false);
                    orderLiveData.postValue(order);
                })
                .addOnFailureListener(e -> {
                    loadingLiveData.postValue(false);
                    Log.e(TAG, "placeOrder failed", e);
                    errorLiveData.postValue(e.getMessage());
                });
    }

    public ListenerRegistration getBuyerOrders(String buyerId,
                                               MutableLiveData<List<Order>> ordersLiveData,
                                               MutableLiveData<String> errorLiveData) {
        // Detach previous listener if exists
        if (buyerOrdersListener != null) {
            buyerOrdersListener.remove();
        }

        buyerOrdersListener = db.collection(Constants.COLLECTION_ORDERS)
                .whereEqualTo("buyerId", buyerId)
                .addSnapshotListener((snap, e) -> {
                    if (e != null) {
                        Log.e(TAG, "getBuyerOrders listener failed", e);
                        errorLiveData.postValue(e.getMessage());
                        return;
                    }

                    if (snap != null) {
                        List<Order> list = new ArrayList<>();
                        for (var doc : snap) {
                            Order o = doc.toObject(Order.class);
                            if (o != null) {
                                o.setOrderId(doc.getId());
                                list.add(o);
                            }
                        }
                        sortByPlacedAtDesc(list);
                        ordersLiveData.postValue(list);
                    }
                });

        return buyerOrdersListener;
    }

    // ── Get seller orders - REAL-TIME LISTENER ────────────────────────────────

    public ListenerRegistration getSellerOrders(String sellerId,
                                                MutableLiveData<List<Order>> ordersLiveData,
                                                MutableLiveData<String> errorLiveData) {
        // Detach previous listener if exists
        if (sellerOrdersListener != null) {
            sellerOrdersListener.remove();
        }

        sellerOrdersListener = db.collection(Constants.COLLECTION_ORDERS)
                .whereEqualTo("sellerId", sellerId)
                .addSnapshotListener((snap, e) -> {
                    if (e != null) {
                        Log.e(TAG, "getSellerOrders listener failed", e);
                        errorLiveData.postValue(e.getMessage());
                        return;
                    }

                    if (snap != null) {
                        List<Order> list = new ArrayList<>();
                        for (var doc : snap) {
                            Order o = doc.toObject(Order.class);
                            if (o != null) {
                                o.setOrderId(doc.getId());
                                list.add(o);
                            }
                        }
                        sortByPlacedAtDesc(list);
                        ordersLiveData.postValue(list);
                    }
                });

        return sellerOrdersListener;
    }

    // ── Get single order - REAL-TIME LISTENER (already correct) ───────────────

    public ListenerRegistration getOrderById(String orderId,
                                             MutableLiveData<Order> orderLiveData,
                                             MutableLiveData<String> errorLiveData) {
        // Detach previous listener if exists
        if (orderByIdListener != null) {
            orderByIdListener.remove();
        }

        orderByIdListener = db.collection(Constants.COLLECTION_ORDERS)
                .document(orderId)
                .addSnapshotListener((snapshot, e) -> {
                    if (e != null) {
                        Log.e(TAG, "getOrderById listener failed", e);
                        errorLiveData.postValue(e.getMessage());
                        return;
                    }
                    if (snapshot != null && snapshot.exists()) {
                        Order o = snapshot.toObject(Order.class);
                        if (o != null) {
                            o.setOrderId(snapshot.getId());
                            orderLiveData.postValue(o);
                        }
                    }
                });

        return orderByIdListener;
    }

    // ── Admin: get all orders - REAL-TIME LISTENER ────────────────────────────

    public ListenerRegistration getAllOrders(MutableLiveData<List<Order>> ordersLiveData,
                                             MutableLiveData<String> errorLiveData) {
        // Detach previous listener if exists
        if (allOrdersListener != null) {
            allOrdersListener.remove();
        }

        allOrdersListener = db.collection(Constants.COLLECTION_ORDERS)
                .limit(100)
                .addSnapshotListener((snap, e) -> {
                    if (e != null) {
                        Log.e(TAG, "getAllOrders listener failed", e);
                        errorLiveData.postValue(e.getMessage());
                        return;
                    }

                    if (snap != null) {
                        List<Order> list = new ArrayList<>();
                        for (var doc : snap) {
                            Order o = doc.toObject(Order.class);
                            if (o != null) {
                                o.setOrderId(doc.getId());
                                list.add(o);
                            }
                        }
                        sortByPlacedAtDesc(list);
                        ordersLiveData.postValue(list);
                    }
                });

        return allOrdersListener;
    }

    // ── Detach all listeners ──────────────────────────────────────────────────

    public void detachAllListeners() {
        if (buyerOrdersListener != null) {
            buyerOrdersListener.remove();
            buyerOrdersListener = null;
        }
        if (sellerOrdersListener != null) {
            sellerOrdersListener.remove();
            sellerOrdersListener = null;
        }
        if (allOrdersListener != null) {
            allOrdersListener.remove();
            allOrdersListener = null;
        }
        if (orderByIdListener != null) {
            orderByIdListener.remove();
            orderByIdListener = null;
        }
        Log.d(TAG, "All listeners detached");
    }

    // ── Update order status ───────────────────────────────────────────────────

    public void updateOrderStatus(String orderId, String newStatus,
                                  MutableLiveData<Boolean> successLiveData,
                                  MutableLiveData<String> errorLiveData) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("orderStatus", newStatus);
        updates.put("updatedAt", com.google.firebase.firestore.FieldValue.serverTimestamp());

        if (Order.STATUS_ACCEPTED.equals(newStatus)) {
            updates.put("acceptedAt", com.google.firebase.firestore.FieldValue.serverTimestamp());
        } else if (Order.STATUS_SHIPPED.equals(newStatus)) {
            updates.put("shippedAt", com.google.firebase.firestore.FieldValue.serverTimestamp());
        } else if (Order.STATUS_DELIVERED.equals(newStatus)) {
            updates.put("deliveredAt", com.google.firebase.firestore.FieldValue.serverTimestamp());
        }

        db.collection(Constants.COLLECTION_ORDERS)
                .document(orderId)
                .update(updates)
                .addOnSuccessListener(v -> successLiveData.postValue(true))
                .addOnFailureListener(ex -> errorLiveData.postValue(ex.getMessage()));
    }

    // ── Update payment status ─────────────────────────────────────────────────

    public void updatePaymentStatus(String orderId, String paymentStatus,
                                    String payHereOrderId,
                                    MutableLiveData<Boolean> successLiveData,
                                    MutableLiveData<String> errorLiveData) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("paymentStatus", paymentStatus);
        updates.put("payHereOrderId", payHereOrderId);
        db.collection(Constants.COLLECTION_ORDERS)
                .document(orderId)
                .update(updates)
                .addOnSuccessListener(v -> successLiveData.postValue(true))
                .addOnFailureListener(e -> errorLiveData.postValue(e.getMessage()));
    }

    // ── Update rider tracking info ────────────────────────────────────────────

    public void updateRiderLocation(String orderId, double lat, double lng,
                                    MutableLiveData<Boolean> successLiveData,
                                    MutableLiveData<String> errorLiveData) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("riderLatitude", lat);
        updates.put("riderLongitude", lng);
        db.collection(Constants.COLLECTION_ORDERS)
                .document(orderId)
                .update(updates)
                .addOnSuccessListener(v -> successLiveData.postValue(true))
                .addOnFailureListener(e -> errorLiveData.postValue(e.getMessage()));
    }

    // ── Client-side sort helper ───────────────────────────────────────────────

    private void sortByPlacedAtDesc(List<Order> list) {
        Collections.sort(list, (a, b) -> {
            if (a.getPlacedAt() == null && b.getPlacedAt() == null) return 0;
            if (a.getPlacedAt() == null) return 1;
            if (b.getPlacedAt() == null) return -1;
            return b.getPlacedAt().compareTo(a.getPlacedAt());
        });
    }
}