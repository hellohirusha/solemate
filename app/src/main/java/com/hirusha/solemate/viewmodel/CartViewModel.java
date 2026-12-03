package com.hirusha.solemate.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.MutableLiveData;

import com.hirusha.solemate.model.CartItem;
import com.hirusha.solemate.model.Product;
import com.hirusha.solemate.repository.CartRepository;

import java.util.List;

public class CartViewModel extends AndroidViewModel {

    private final CartRepository cartRepository;
    public final MutableLiveData<List<CartItem>> cartItemsLiveData = new MutableLiveData<>();
    public final MutableLiveData<Integer> cartCountLiveData = new MutableLiveData<>();
    public final MutableLiveData<Double> cartTotalLiveData = new MutableLiveData<>();
    public final MutableLiveData<Boolean> resultLiveData = new MutableLiveData<>();
    public final MutableLiveData<String> errorLiveData = new MutableLiveData<>();

    public CartViewModel(@NonNull Application application) {
        super(application);
        cartRepository = CartRepository.getInstance(application);
    }

    public void loadCart(String userId) {
        List<CartItem> items = cartRepository.getCartItems(userId);
        cartItemsLiveData.setValue(items);
        cartCountLiveData.setValue(cartRepository.getCartCount(userId));
        cartTotalLiveData.setValue(cartRepository.getCartTotal(userId));
    }

    public void addToCart(String userId, Product product,
                          String size, String color, int qty) {
        cartRepository.addToCart(userId, product, size, color, qty, resultLiveData, errorLiveData);
        loadCart(userId);
    }

    public void updateQuantity(String userId, long itemId, int newQty) {
        cartRepository.updateQuantity(userId, itemId, newQty, resultLiveData);
        loadCart(userId);
    }

    public void removeItem(String userId, long itemId) {
        cartRepository.removeItem(userId, itemId, resultLiveData);
        loadCart(userId);
    }

    public void clearCart(String userId) {
        cartRepository.clearCart(userId);
        loadCart(userId);
    }
}
