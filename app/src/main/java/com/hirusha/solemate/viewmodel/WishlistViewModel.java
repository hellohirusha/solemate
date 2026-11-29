package com.hirusha.solemate.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.MutableLiveData;

import com.hirusha.solemate.model.Product;
import com.hirusha.solemate.model.WishlistItem;
import com.hirusha.solemate.repository.WishlistRepository;

import java.util.List;

public class WishlistViewModel extends AndroidViewModel {

    private final WishlistRepository wishlistRepository;
    public final MutableLiveData<List<WishlistItem>> wishlistItemsLiveData = new MutableLiveData<>();
    public final MutableLiveData<Boolean> toggleResultLiveData = new MutableLiveData<>();
    public final MutableLiveData<Boolean> isInWishlistLiveData = new MutableLiveData<>();
    public final MutableLiveData<Boolean> removeResultLiveData = new MutableLiveData<>();
    public final MutableLiveData<String> errorLiveData = new MutableLiveData<>();

    public WishlistViewModel(@NonNull Application application) {
        super(application);
        wishlistRepository = WishlistRepository.getInstance();
    }

    public void loadWishlist(String userId) {
        wishlistRepository.getWishlistItems(userId, wishlistItemsLiveData, errorLiveData);
    }

    public void toggleWishlist(String userId, Product product) {
        wishlistRepository.addToWishlist(userId, product, toggleResultLiveData, errorLiveData);
    }

    public void removeFromWishlist(String wishlistItemId) {
        wishlistRepository.removeFromWishlist(wishlistItemId, removeResultLiveData, errorLiveData);
    }

    public void checkWishlist(String userId, String productId) {
        wishlistRepository.isInWishlist(userId, productId, isInWishlistLiveData);
    }
}
