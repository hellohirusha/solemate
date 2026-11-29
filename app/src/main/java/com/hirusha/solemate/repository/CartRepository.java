package com.hirusha.solemate.repository;

import android.content.Context;

import androidx.lifecycle.MutableLiveData;

import com.hirusha.solemate.db.DatabaseHelper;
import com.hirusha.solemate.model.CartItem;
import com.hirusha.solemate.model.Product;

import java.util.List;

public class CartRepository {

    private final DatabaseHelper dbHelper;
    private static CartRepository instance;

    public static CartRepository getInstance(Context context) {
        if (instance == null) instance = new CartRepository(context);
        return instance;
    }

    private CartRepository(Context context) {
        dbHelper = DatabaseHelper.getInstance(context);
    }

    /**
     * Add to cart. If product+variant already exists, increment quantity instead.
     */
    public void addToCart(String userId, Product product,
                          String selectedSize, String selectedColor,
                          int quantity,
                          MutableLiveData<Boolean> resultLiveData,
                          MutableLiveData<String> errorLiveData) {
        try {
            CartItem existing = dbHelper.getCartItemByProductAndVariant(
                    userId, product.getProductId(), selectedSize, selectedColor);
            if (existing != null) {
                int newQty = existing.getQuantity() + quantity;
                dbHelper.updateCartItemQuantity(existing.getId(), newQty);
            } else {
                CartItem item = new CartItem(
                        userId,
                        product.getProductId(),
                        product.getProductName(),
                        product.getBrand(),
                        product.getThumbnailUrl(),
                        product.getEffectivePrice(),
                        quantity,
                        selectedSize,
                        selectedColor,
                        product.getSellerId(),
                        product.getStoreName()
                );
                dbHelper.addCartItem(item);
            }
            resultLiveData.postValue(true);
        } catch (Exception e) {
            errorLiveData.postValue(e.getMessage());
        }
    }

    public List<CartItem> getCartItems(String userId) {
        return dbHelper.getCartItems(userId);
    }

    public void updateQuantity(long itemId, int newQty,
                               MutableLiveData<Boolean> resultLiveData) {
        if (newQty <= 0) {
            dbHelper.deleteCartItem(itemId);
        } else {
            dbHelper.updateCartItemQuantity(itemId, newQty);
        }
        resultLiveData.postValue(true);
    }

    public void removeItem(long itemId, MutableLiveData<Boolean> resultLiveData) {
        dbHelper.deleteCartItem(itemId);
        resultLiveData.postValue(true);
    }

    public void clearCart(String userId) {
        dbHelper.clearCart(userId);
    }

    public int getCartCount(String userId) {
        return dbHelper.getCartItemCount(userId);
    }

    public double getCartTotal(String userId) {
        return dbHelper.getCartTotal(userId);
    }
}
