package com.hirusha.solemate.repository;

import android.util.Log;
import android.net.Uri;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.hirusha.solemate.callbacks.OnSuccessList;
import com.hirusha.solemate.callbacks.OnSuccess;
import com.hirusha.solemate.callbacks.OnComplete;
import com.hirusha.solemate.callbacks.OnError;
import com.hirusha.solemate.model.Product;
import com.hirusha.solemate.utils.Constants;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProductRepository {

    private static final String TAG = "ProductRepository";

    private final FirebaseFirestore db;
    private final FirebaseStorage storage;

    private static ProductRepository instance;

    // Store active listeners so they can be detached
    private ListenerRegistration activeProductsListener;
    private ListenerRegistration pendingProductsListener;
    private ListenerRegistration sellerProductsListener;
    private ListenerRegistration productsByGenderListener;
    private ListenerRegistration allProductsListener;
    private ListenerRegistration productByIdListener;

    public static ProductRepository getInstance() {
        if (instance == null) instance = new ProductRepository();
        return instance;
    }

    private ProductRepository() {
        db = FirebaseFirestore.getInstance();
        storage = FirebaseStorage.getInstance();
    }

    // ───────────────────────────────────────────────────────────────
    // ACTIVE PRODUCTS - REAL-TIME LISTENER
    // ───────────────────────────────────────────────────────────────
    public ListenerRegistration getActiveProducts(OnSuccessList<Product> callback, OnError error) {
        Log.d(TAG, "getActiveProducts: starting real-time listener...");

        // Detach previous listener if exists
        if (activeProductsListener != null) {
            activeProductsListener.remove();
        }

        activeProductsListener = db.collection(Constants.COLLECTION_PRODUCTS)
                .whereEqualTo("approvalStatus", Product.STATUS_ACTIVE)
                .addSnapshotListener((snap, e) -> {
                    if (e != null) {
                        Log.e(TAG, "getActiveProducts listener FAILED: " + e.getMessage(), e);
                        error.onError(e.getMessage());
                        return;
                    }

                    if (snap != null) {
                        Log.d(TAG, "getActiveProducts: got " + snap.size() + " docs from Firestore");
                        List<Product> list = new ArrayList<>();
                        for (var doc : snap.getDocuments()) {
                            Product p = doc.toObject(Product.class);
                            if (p != null) {
                                p.setProductId(doc.getId());
                                // Filter isActive client-side
                                if (p.isActive()) {
                                    list.add(p);
                                }
                            }
                        }
                        Log.d(TAG, "getActiveProducts: " + list.size() + " active products after filter");
                        sortByCreatedAtDesc(list);
                        callback.onSuccess(list);
                    }
                });

        return activeProductsListener;
    }

    // ───────────────────────────────────────────────────────────────
    // PRODUCTS BY GENDER - REAL-TIME LISTENER
    // ───────────────────────────────────────────────────────────────
    public ListenerRegistration getProductsByGender(String gender, OnSuccessList<Product> callback, OnError error) {
        Log.d(TAG, "getProductsByGender: gender=" + gender);

        // Detach previous listener if exists
        if (productsByGenderListener != null) {
            productsByGenderListener.remove();
        }

        productsByGenderListener = db.collection(Constants.COLLECTION_PRODUCTS)
                .whereEqualTo("approvalStatus", Product.STATUS_ACTIVE)
                .addSnapshotListener((snap, e) -> {
                    if (e != null) {
                        Log.e(TAG, "getProductsByGender listener FAILED: " + e.getMessage(), e);
                        error.onError(e.getMessage());
                        return;
                    }

                    if (snap != null) {
                        List<Product> list = new ArrayList<>();
                        for (var doc : snap.getDocuments()) {
                            Product p = doc.toObject(Product.class);
                            if (p != null) {
                                p.setProductId(doc.getId());
                                if (p.isActive() && (gender == null || gender.isEmpty()
                                        || gender.equals(p.getTargetGender()))) {
                                    list.add(p);
                                }
                            }
                        }
                        sortByCreatedAtDesc(list);
                        callback.onSuccess(list);
                    }
                });

        return productsByGenderListener;
    }

    // ───────────────────────────────────────────────────────────────
    // PRODUCTS BY SELLER - REAL-TIME LISTENER
    // ───────────────────────────────────────────────────────────────
    public ListenerRegistration getProductsBySeller(String sellerId, OnSuccessList<Product> callback, OnError error) {
        Log.d(TAG, "getProductsBySeller: sellerId=" + sellerId);

        // Detach previous listener if exists
        if (sellerProductsListener != null) {
            sellerProductsListener.remove();
        }

        sellerProductsListener = db.collection(Constants.COLLECTION_PRODUCTS)
                .whereEqualTo("sellerId", sellerId)
                .addSnapshotListener((snap, e) -> {
                    if (e != null) {
                        Log.e(TAG, "getProductsBySeller listener FAILED: " + e.getMessage(), e);
                        error.onError(e.getMessage());
                        return;
                    }

                    if (snap != null) {
                        Log.d(TAG, "getProductsBySeller: got " + snap.size() + " docs");
                        List<Product> list = new ArrayList<>();
                        for (var doc : snap.getDocuments()) {
                            Product p = doc.toObject(Product.class);
                            if (p != null) {
                                p.setProductId(doc.getId());
                                list.add(p);
                            }
                        }
                        sortByCreatedAtDesc(list);
                        callback.onSuccess(list);
                    }
                });

        return sellerProductsListener;
    }

    // ───────────────────────────────────────────────────────────────
    // PENDING PRODUCTS - REAL-TIME LISTENER (for Admin)
    // ───────────────────────────────────────────────────────────────
    public ListenerRegistration getPendingProducts(OnSuccessList<Product> callback, OnError error) {
        Log.d(TAG, "getPendingProducts: starting real-time listener...");

        // Detach previous listener if exists
        if (pendingProductsListener != null) {
            pendingProductsListener.remove();
        }

        pendingProductsListener = db.collection(Constants.COLLECTION_PRODUCTS)
                .whereEqualTo("approvalStatus", Product.STATUS_PENDING)
                .addSnapshotListener((snap, e) -> {
                    if (e != null) {
                        Log.e(TAG, "getPendingProducts listener FAILED: " + e.getMessage(), e);
                        error.onError(e.getMessage());
                        return;
                    }

                    if (snap != null) {
                        Log.d(TAG, "getPendingProducts: got " + snap.size() + " docs");
                        List<Product> list = new ArrayList<>();
                        for (var doc : snap.getDocuments()) {
                            Product p = doc.toObject(Product.class);
                            if (p != null) {
                                p.setProductId(doc.getId());
                                list.add(p);
                            }
                        }
                        sortByCreatedAtAsc(list);
                        callback.onSuccess(list);
                    }
                });

        return pendingProductsListener;
    }

    // ───────────────────────────────────────────────────────────────
    // GET ALL PRODUCTS - REAL-TIME LISTENER (fallback)
    // ───────────────────────────────────────────────────────────────
    public ListenerRegistration getAllProducts(OnSuccessList<Product> callback, OnError error) {
        Log.d(TAG, "getAllProducts: starting real-time listener...");

        // Detach previous listener if exists
        if (allProductsListener != null) {
            allProductsListener.remove();
        }

        allProductsListener = db.collection(Constants.COLLECTION_PRODUCTS)
                .addSnapshotListener((snap, e) -> {
                    if (e != null) {
                        Log.e(TAG, "getAllProducts listener FAILED: " + e.getMessage(), e);
                        error.onError(e.getMessage());
                        return;
                    }

                    if (snap != null) {
                        Log.d(TAG, "getAllProducts: got " + snap.size() + " total docs");
                        List<Product> list = new ArrayList<>();
                        for (var doc : snap.getDocuments()) {
                            Product p = doc.toObject(Product.class);
                            if (p != null) {
                                p.setProductId(doc.getId());
                                list.add(p);
                            }
                        }
                        sortByCreatedAtDesc(list);
                        callback.onSuccess(list);
                    }
                });

        return allProductsListener;
    }

    // ───────────────────────────────────────────────────────────────
    // GET PRODUCT BY ID - REAL-TIME LISTENER
    // ───────────────────────────────────────────────────────────────
    public ListenerRegistration getProductById(String productId, OnSuccess<Product> callback, OnError error) {
        // Detach previous listener if exists
        if (productByIdListener != null) {
            productByIdListener.remove();
        }

        productByIdListener = db.collection(Constants.COLLECTION_PRODUCTS)
                .document(productId)
                .addSnapshotListener((snap, e) -> {
                    if (e != null) {
                        Log.e(TAG, "getProductById listener FAILED", e);
                        error.onError(e.getMessage());
                        return;
                    }

                    if (snap != null && snap.exists()) {
                        Product p = snap.toObject(Product.class);
                        if (p != null) {
                            p.setProductId(snap.getId());
                            callback.onSuccess(p);
                        } else {
                            error.onError("Product not found.");
                        }
                    } else {
                        error.onError("Product not found.");
                    }
                });

        return productByIdListener;
    }

    // ───────────────────────────────────────────────────────────────
    // DETACH ALL LISTENERS - Call this when Activity/Fragment is destroyed
    // ───────────────────────────────────────────────────────────────
    public void detachAllListeners() {
        if (activeProductsListener != null) {
            activeProductsListener.remove();
            activeProductsListener = null;
        }
        if (pendingProductsListener != null) {
            pendingProductsListener.remove();
            pendingProductsListener = null;
        }
        if (sellerProductsListener != null) {
            sellerProductsListener.remove();
            sellerProductsListener = null;
        }
        if (productsByGenderListener != null) {
            productsByGenderListener.remove();
            productsByGenderListener = null;
        }
        if (allProductsListener != null) {
            allProductsListener.remove();
            allProductsListener = null;
        }
        if (productByIdListener != null) {
            productByIdListener.remove();
            productByIdListener = null;
        }
        Log.d(TAG, "All listeners detached");
    }

    // ───────────────────────────────────────────────────────────────
    // ADD PRODUCT
    // ───────────────────────────────────────────────────────────────
    public void addProduct(Product product, OnSuccess<Product> callback, OnError error) {
        var ref = db.collection(Constants.COLLECTION_PRODUCTS).document();
        product.setProductId(ref.getId());
        ref.set(product)
                .addOnSuccessListener(v -> callback.onSuccess(product))
                .addOnFailureListener(e -> error.onError(e.getMessage()));
    }

    // ───────────────────────────────────────────────────────────────
    // UPDATE PRODUCT
    // ───────────────────────────────────────────────────────────────
    public void updateProduct(Product product, OnComplete callback, OnError error) {
        db.collection(Constants.COLLECTION_PRODUCTS)
                .document(product.getProductId())
                .set(product)
                .addOnSuccessListener(v -> callback.onComplete(true))
                .addOnFailureListener(e -> error.onError(e.getMessage()));
    }

    // ───────────────────────────────────────────────────────────────
    // DELETE PRODUCT
    // ───────────────────────────────────────────────────────────────
    public void deleteProduct(String productId, OnComplete callback, OnError error) {
        db.collection(Constants.COLLECTION_PRODUCTS)
                .document(productId)
                .delete()
                .addOnSuccessListener(v -> callback.onComplete(true))
                .addOnFailureListener(e -> error.onError(e.getMessage()));
    }

    // ───────────────────────────────────────────────────────────────
    // APPROVE PRODUCT
    // ───────────────────────────────────────────────────────────────
    public void approveProduct(String productId, OnComplete callback, OnError error) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("approvalStatus", Product.STATUS_ACTIVE);
        updates.put("active", true);
        updates.put("isActive", true);
        db.collection(Constants.COLLECTION_PRODUCTS)
                .document(productId)
                .update(updates)
                .addOnSuccessListener(v -> callback.onComplete(true))
                .addOnFailureListener(e -> error.onError(e.getMessage()));
    }

    // ───────────────────────────────────────────────────────────────
    // REJECT PRODUCT
    // ───────────────────────────────────────────────────────────────
    public void rejectProduct(String productId, OnComplete callback, OnError error) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("approvalStatus", Product.STATUS_REJECTED);
        updates.put("isActive", false);
        db.collection(Constants.COLLECTION_PRODUCTS)
                .document(productId)
                .update(updates)
                .addOnSuccessListener(v -> callback.onComplete(true))
                .addOnFailureListener(e -> error.onError(e.getMessage()));
    }

    // ───────────────────────────────────────────────────────────────
    // UPLOAD PRODUCT IMAGE
    // ───────────────────────────────────────────────────────────────
    public void uploadProductImage(String sellerId, String fileName, byte[] data,
                                   OnSuccess<String> callback, OnError error) {
        StorageReference ref = storage.getReference()
                .child(Constants.STORAGE_PRODUCTS + sellerId + "/" + fileName);
        ref.putBytes(data)
                .continueWithTask(task -> {
                    if (!task.isSuccessful() && task.getException() != null)
                        throw task.getException();
                    return ref.getDownloadUrl();
                })
                .addOnSuccessListener(uri -> callback.onSuccess(uri.toString()))
                .addOnFailureListener(e -> error.onError(e.getMessage()));
    }

    public void uploadProductVideo(String sellerId, String fileName, Uri videoUri,
                                   OnSuccess<String> callback, OnError error) {
        StorageReference ref = storage.getReference()
                .child(Constants.STORAGE_PRODUCTS + sellerId + "/" + fileName);
        ref.putFile(videoUri)
                .continueWithTask(task -> {
                    if (!task.isSuccessful() && task.getException() != null)
                        throw task.getException();
                    return ref.getDownloadUrl();
                })
                .addOnSuccessListener(uri -> callback.onSuccess(uri.toString()))
                .addOnFailureListener(e -> error.onError(e.getMessage()));
    }

    // ───────────────────────────────────────────────────────────────
    // CLIENT-SIDE SORTING
    // ───────────────────────────────────────────────────────────────
    private void sortByCreatedAtDesc(List<Product> list) {
        Collections.sort(list, (a, b) -> {
            if (a.getCreatedAt() == null && b.getCreatedAt() == null) return 0;
            if (a.getCreatedAt() == null) return 1;
            if (b.getCreatedAt() == null) return -1;
            return b.getCreatedAt().compareTo(a.getCreatedAt());
        });
    }

    private void sortByCreatedAtAsc(List<Product> list) {
        Collections.sort(list, (a, b) -> {
            if (a.getCreatedAt() == null && b.getCreatedAt() == null) return 0;
            if (a.getCreatedAt() == null) return 1;
            if (b.getCreatedAt() == null) return -1;
            return a.getCreatedAt().compareTo(b.getCreatedAt());
        });
    }
}
