package com.hirusha.solemate.repository;

import android.content.Context;

import androidx.lifecycle.MutableLiveData;

import com.hirusha.solemate.db.DatabaseHelper;
import com.hirusha.solemate.model.CartItem;
import com.hirusha.solemate.model.Product;
import com.hirusha.solemate.utils.CartReminderScheduler;
import com.hirusha.solemate.utils.SessionManager;

import java.util.List;

public class CartRepository {

    private final DatabaseHelper dbHelper;
    private final Context context;
    private static CartRepository instance;

    public static CartRepository getInstance(Context context) {
        if (instance == null) instance = new CartRepository(context);
        return instance;
    }

    private CartRepository(Context context) {
        this.context = context.getApplicationContext();
        dbHelper = DatabaseHelper.getInstance(this.context);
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
            refreshReminder(userId);
            resultLiveData.postValue(true);
        } catch (Exception e) {
            errorLiveData.postValue(e.getMessage());
        }
    }

    public List<CartItem> getCartItems(String userId) {
        return dbHelper.getCartItems(userId);
    }

    public void updateQuantity(String userId, long itemId, int newQty,
                               MutableLiveData<Boolean> resultLiveData) {
        if (newQty <= 0) {
            dbHelper.deleteCartItem(itemId);
        } else {
            dbHelper.updateCartItemQuantity(itemId, newQty);
        }
        refreshReminder(userId);
        resultLiveData.postValue(true);
    }

    public void removeItem(String userId, long itemId, MutableLiveData<Boolean> resultLiveData) {
        dbHelper.deleteCartItem(itemId);
        refreshReminder(userId);
        resultLiveData.postValue(true);
    }

    public void clearCart(String userId) {
        dbHelper.clearCart(userId);
        CartReminderScheduler.cancel(context, userId);
    }

    public int getCartCount(String userId) {
        return dbHelper.getCartItemCount(userId);
    }

    public double getCartTotal(String userId) {
        return dbHelper.getCartTotal(userId);
    }

    private void refreshReminder(String userId) {
        if (userId == null || userId.isEmpty()) return;
        if (dbHelper.getCartItemCount(userId) > 0
                && SessionManager.getInstance(context).areCartRemindersEnabled()) {
            CartReminderScheduler.schedule(context, userId);
        } else {
            CartReminderScheduler.cancel(context, userId);
        }
    }
}
