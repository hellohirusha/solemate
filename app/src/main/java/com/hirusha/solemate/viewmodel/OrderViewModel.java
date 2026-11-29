package com.hirusha.solemate.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.MutableLiveData;

import com.hirusha.solemate.model.Order;
import com.hirusha.solemate.repository.OrderRepository;

import java.util.List;

public class OrderViewModel extends AndroidViewModel {

    private final OrderRepository orderRepository;

    public final MutableLiveData<List<Order>> ordersLiveData = new MutableLiveData<>();
    public final MutableLiveData<Order> orderLiveData = new MutableLiveData<>();
    public final MutableLiveData<Boolean> successLiveData = new MutableLiveData<>();
    public final MutableLiveData<String> errorLiveData = new MutableLiveData<>();
    public final MutableLiveData<Boolean> loadingLiveData = new MutableLiveData<>();

    public OrderViewModel(@NonNull Application application) {
        super(application);
        orderRepository = OrderRepository.getInstance();
    }

    // ─────────────────────────────────────────────────────────────
    // Place Order
    // ─────────────────────────────────────────────────────────────

    public void placeOrder(Order order) {
        loadingLiveData.setValue(true);

        orderRepository.placeOrder(
                order,
                orderLiveData,
                errorLiveData,
                loadingLiveData
        );

    }

    // ─────────────────────────────────────────────────────────────
    // Load Buyer Orders
    // ─────────────────────────────────────────────────────────────

    public void loadBuyerOrders(String buyerId) {
        loadingLiveData.setValue(true);

        orderRepository.getBuyerOrders(
                buyerId,
                ordersLiveData,
                errorLiveData
        );

        loadingLiveData.postValue(false);
    }


    // ─────────────────────────────────────────────────────────────
    // Load Seller Orders
    // ─────────────────────────────────────────────────────────────

    public void loadSellerOrders(String sellerId) {
        loadingLiveData.setValue(true);

        orderRepository.getSellerOrders(
                sellerId,
                ordersLiveData,
                errorLiveData
        );

        loadingLiveData.postValue(false);
    }

    // ─────────────────────────────────────────────────────────────
    // Other Operations (LiveData‑based)
    // ─────────────────────────────────────────────────────────────

    public void loadAllOrders() {
        orderRepository.getAllOrders(ordersLiveData, errorLiveData);
    }

    public void watchOrder(String orderId) {
        orderRepository.getOrderById(orderId, orderLiveData, errorLiveData);
    }

    public void updateStatus(String orderId, String newStatus) {
        orderRepository.updateOrderStatus(orderId, newStatus, successLiveData, errorLiveData);
    }

    public void updatePayment(String orderId, String paymentStatus, String payHereId) {
        orderRepository.updatePaymentStatus(
                orderId,
                paymentStatus,
                payHereId,
                successLiveData,
                errorLiveData
        );
    }

    public void updateRiderLocation(String orderId, double lat, double lng) {
        orderRepository.updateRiderLocation(
                orderId,
                lat,
                lng,
                successLiveData,
                errorLiveData
        );
    }
}
