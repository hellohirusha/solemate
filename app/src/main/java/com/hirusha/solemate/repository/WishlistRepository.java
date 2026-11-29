package com.hirusha.solemate.repository;

import android.util.Log;

import androidx.lifecycle.MutableLiveData;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.hirusha.solemate.model.Product;
import com.hirusha.solemate.model.WishlistItem;
import com.hirusha.solemate.utils.Constants;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class WishlistRepository {

    private static final String TAG = "WishlistRepository";

    private final FirebaseFirestore db;
    private static WishlistRepository instance;
    private ListenerRegistration wishlistListener;

    public static WishlistRepository getInstance() {
        if (instance == null) instance = new WishlistRepository();
        return instance;
    }

    private WishlistRepository() {
        db = FirebaseFirestore.getInstance();
    }

    // No orderBy — sort client-side to avoid composite index
    public void getWishlistItems(String userId,
                                  MutableLiveData<List<WishlistItem>> liveData,
                                  MutableLiveData<String> errorLiveData) {
        if (wishlistListener != null) {
            wishlistListener.remove();
        }
        wishlistListener = db.collection(Constants.COLLECTION_WISHLIST)
                .whereEqualTo("userId", userId)
                .addSnapshotListener((snap, e) -> {
                    if (e != null) {
                        Log.e(TAG, "getWishlistItems failed", e);
                        errorLiveData.postValue(e.getMessage());
                        return;
                    }
                    List<WishlistItem> list = new ArrayList<>();
                    if (snap != null) {
                        for (var doc : snap) {
                            WishlistItem item = doc.toObject(WishlistItem.class);
                            if (item != null) {
                                item.setWishlistItemId(doc.getId());
                                list.add(item);
                            }
                        }
                    }
                    // Sort newest first client-side
                    Collections.sort(list, (a, b) -> {
                        if (a.getAddedAt() == null && b.getAddedAt() == null) return 0;
                        if (a.getAddedAt() == null) return 1;
                        if (b.getAddedAt() == null) return -1;
                        return b.getAddedAt().compareTo(a.getAddedAt());
                    });
                    liveData.postValue(list);
                });
    }

    public void detachAllListeners() {
        if (wishlistListener != null) {
            wishlistListener.remove();
            wishlistListener = null;
        }
    }

    public void addToWishlist(String userId, Product product,
                               MutableLiveData<Boolean> successLiveData,
                               MutableLiveData<String> errorLiveData) {
        // Check if already in wishlist
        db.collection(Constants.COLLECTION_WISHLIST)
                .whereEqualTo("userId", userId)
                .whereEqualTo("productId", product.getProductId())
                .get()
                .addOnSuccessListener(snap -> {
                    if (!snap.isEmpty()) {
                        // Already exists — remove it (toggle behavior)
                        for (var doc : snap) {
                            doc.getReference().delete();
                        }
                        successLiveData.postValue(false); // false = removed
                        return;
                    }
                    // Add new wishlist item
                    var ref = db.collection(Constants.COLLECTION_WISHLIST).document();
                    WishlistItem item = new WishlistItem(
                            ref.getId(), userId, product.getProductId(),
                            product.getProductName(), product.getBrand(),
                            product.getThumbnailUrl(), product.getPrice(),
                            product.getDiscountedPrice(), product.isHasDiscount()
                    );
                    ref.set(item)
                            .addOnSuccessListener(v -> successLiveData.postValue(true)) // true = added
                            .addOnFailureListener(e -> errorLiveData.postValue(e.getMessage()));
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "addToWishlist check failed", e);
                    errorLiveData.postValue(e.getMessage());
                });
    }

    public void removeFromWishlist(String wishlistItemId,
                                    MutableLiveData<Boolean> successLiveData,
                                    MutableLiveData<String> errorLiveData) {
        db.collection(Constants.COLLECTION_WISHLIST)
                .document(wishlistItemId)
                .delete()
                .addOnSuccessListener(v -> successLiveData.postValue(true))
                .addOnFailureListener(e -> errorLiveData.postValue(e.getMessage()));
    }

    public void isInWishlist(String userId, String productId,
                              MutableLiveData<Boolean> resultLiveData) {
        db.collection(Constants.COLLECTION_WISHLIST)
                .whereEqualTo("userId", userId)
                .whereEqualTo("productId", productId)
                .get()
                .addOnSuccessListener(snap -> resultLiveData.postValue(!snap.isEmpty()))
                .addOnFailureListener(e -> {
                    Log.e(TAG, "isInWishlist failed", e);
                    resultLiveData.postValue(false);
                });
    }
}
