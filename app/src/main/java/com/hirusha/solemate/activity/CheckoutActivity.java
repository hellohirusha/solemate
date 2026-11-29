package com.hirusha.solemate.activity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.hirusha.solemate.R;
import com.hirusha.solemate.databinding.ActivityCheckoutBinding;
import com.hirusha.solemate.model.Address;
import com.hirusha.solemate.model.CartItem;
import com.hirusha.solemate.model.Order;
import com.hirusha.solemate.model.OrderItem;
import com.hirusha.solemate.utils.Constants;
import com.hirusha.solemate.utils.FormatUtils;
import com.hirusha.solemate.utils.SessionManager;
import com.hirusha.solemate.utils.ToastUtils;
import com.hirusha.solemate.viewmodel.CartViewModel;
import com.hirusha.solemate.viewmodel.OrderViewModel;

import java.util.ArrayList;
import java.util.List;

public class CheckoutActivity extends BaseActivity {

    private ActivityCheckoutBinding binding;

    private CartViewModel cartViewModel;
    private OrderViewModel orderViewModel;
    private SessionManager session;

    private Address selectedAddress;
    private String selectedPaymentMethod = "CARD";
    private int currentStep = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCheckoutBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        cartViewModel = new ViewModelProvider(this).get(CartViewModel.class);
        orderViewModel = new ViewModelProvider(this).get(OrderViewModel.class);
        session = SessionManager.getInstance(this);

        // Restore state FIRST
        if (savedInstanceState != null) {
            selectedAddress = savedInstanceState.getParcelable(Constants.KEY_ADDRESS);
            currentStep = savedInstanceState.getInt("current_step", 1);

            if (selectedAddress != null) {
                binding.tvSelectedAddress.setText(selectedAddress.getFormattedAddress());
                binding.tvSelectedAddress.setVisibility(View.VISIBLE);
            }
        }

        setupListeners();
        showStep(currentStep);

        // Attach observers LAST (CRITICAL)
        observeViewModel();

        cartViewModel.loadCart(session.getUid());
    }

    private void showStep(int step) {
        currentStep = step;

        binding.layoutStepAddress.setVisibility(step == 1 ? View.VISIBLE : View.GONE);
        binding.layoutStepPayment.setVisibility(step == 2 ? View.VISIBLE : View.GONE);
        binding.layoutStepReview.setVisibility(step == 3 ? View.VISIBLE : View.GONE);

        binding.tvStepTitle.setText(
                step == 1 ? "Step 1: Delivery Address" :
                        step == 2 ? "Step 2: Payment Method" :
                                "Step 3: Review & Place Order"
        );
    }

    private void setupListeners() {

        binding.btnBack.setOnClickListener(v -> {
            if (currentStep > 1) showStep(currentStep - 1);
            else finish();
        });

        binding.btnSelectAddress.setOnClickListener(v ->
                startActivityForResult(
                        new Intent(this, AddressActivity.class), 101
                )
        );

        binding.btnContinueToPayment.setOnClickListener(v -> {
            if (selectedAddress == null) {
                ToastUtils.show(this, getString(R.string.please_select_address));
                return;
            }
            showStep(2);
        });

        binding.radioGroupPayment.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbCard) selectedPaymentMethod = "CARD";
            else if (checkedId == R.id.rbMobileWallet) selectedPaymentMethod = "MOBILE_WALLET";
            else if (checkedId == R.id.rbBankTransfer) selectedPaymentMethod = "BANK_TRANSFER";
        });

        binding.btnContinueToReview.setOnClickListener(v -> {
            populateReviewStep();
            showStep(3);
        });

        binding.btnPlaceOrder.setOnClickListener(v -> placeOrder());
    }

    private void populateReviewStep() {

        binding.tvReviewBuyer.setText(
                "Name: " + session.getFullName() +
                        "\nPhone: " + session.getPhone()
        );

        if (selectedAddress != null) {
            binding.tvReviewAddress.setText(selectedAddress.getFormattedAddress());
            binding.tvReviewAddress.setVisibility(View.VISIBLE);
        }

        binding.tvReviewPayment.setText(
                "Payment: " + selectedPaymentMethod.replace("_", " ")
        );

        List<CartItem> items = cartViewModel.cartItemsLiveData.getValue();
        if (items != null) {
            StringBuilder sb = new StringBuilder();
            for (CartItem ci : items) {
                sb.append("• ")
                        .append(ci.getProductName())
                        .append(" (x").append(ci.getQuantity()).append(")")
                        .append(" - ")
                        .append(FormatUtils.formatPrice(ci.getSubtotal()))
                        .append("\n");
            }
            binding.tvReviewItems.setText(sb.toString().trim());
        }

        Double subtotal = cartViewModel.cartTotalLiveData.getValue();
        if (subtotal != null) bindReviewTotals(subtotal);
    }

    private void bindReviewTotals(double subtotal) {
        double delivery = Constants.DELIVERY_FEE;
        double total = subtotal + delivery;

        binding.tvOrderSubtotal.setText(FormatUtils.formatPrice(subtotal));
        binding.tvOrderDelivery.setText(FormatUtils.formatPrice(delivery));
        binding.tvOrderDiscount.setText(FormatUtils.formatPrice(0));
        binding.tvOrderTotal.setText(FormatUtils.formatPrice(total));

        binding.btnPlaceOrder.setText(
                getString(R.string.place_order_amount,
                        FormatUtils.formatPrice(total))
        );
    }

    private void placeOrder() {

        List<CartItem> items = cartViewModel.cartItemsLiveData.getValue();
        if (items == null || items.isEmpty()) {
            ToastUtils.show(this, getString(R.string.cart_empty));
            return;
        }

        // Verify Firebase Auth state before writing to Firestore
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            // Auth session lost — try re-authenticating with stored credentials
            String email = session.getEmail();
            String token = session.getAuthToken();
            if (!email.isEmpty() && !token.isEmpty()) {
                binding.progressBar.setVisibility(View.VISIBLE);
                binding.btnPlaceOrder.setEnabled(false);
                FirebaseAuth.getInstance().signInWithEmailAndPassword(email, token)
                        .addOnSuccessListener(result -> {
                            Log.d("CheckoutActivity", "Re-auth succeeded, placing order");
                            executePlaceOrder(items);
                        })
                        .addOnFailureListener(e -> {
                            binding.progressBar.setVisibility(View.GONE);
                            binding.btnPlaceOrder.setEnabled(true);
                            Log.e("CheckoutActivity", "Re-auth failed", e);
                            ToastUtils.show(this, "Session expired. Please log in again.");
                            Intent intent = new Intent(this, LoginActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                            finish();
                        });
                return;
            } else {
                ToastUtils.show(this, "Session expired. Please log in again.");
                Intent intent = new Intent(this, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
                return;
            }
        }

        executePlaceOrder(items);
    }

    private void executePlaceOrder(List<CartItem> items) {

        List<OrderItem> orderItems = new ArrayList<>();
        for (CartItem ci : items) {
            orderItems.add(OrderItem.fromCartItem(ci));
        }

        String sellerId = items.get(0).getSellerId();
        String storeName = items.get(0).getStoreName();

        Double subtotalValue = cartViewModel.cartTotalLiveData.getValue();
        if (subtotalValue == null) {
            ToastUtils.show(this, "Error calculating total");
            return;
        }
        double subtotal = subtotalValue;
        double delivery = Constants.DELIVERY_FEE;
        double total = subtotal + delivery;

        Order order = new Order();
        order.setBuyerId(session.getUid());
        order.setBuyerName(session.getFullName());
        order.setBuyerPhone(session.getPhone());
        order.setSellerId(sellerId);
        order.setStoreName(storeName);
        order.setItems(orderItems);
        order.setDeliveryAddress(selectedAddress);
        order.setPaymentMethod(selectedPaymentMethod);
        order.setPaymentStatus(Order.PAYMENT_PENDING);
        order.setOrderStatus(Order.STATUS_PLACED);
        order.setSubtotal(subtotal);
        order.setDeliveryFee(delivery);
        order.setDiscount(0.0);
        order.setTotal(total);

        orderViewModel.placeOrder(order);
    }

    private void observeViewModel() {

        orderViewModel.loadingLiveData.observe(this, loading -> {
            binding.progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
            binding.btnPlaceOrder.setEnabled(!loading);
        });

        orderViewModel.orderLiveData.observe(this, new androidx.lifecycle.Observer<Order>() {
            @Override
            public void onChanged(Order order) {
                if (order == null) return;

                // Remove observer immediately to prevent re-triggering
                orderViewModel.orderLiveData.removeObserver(this);

                // Clear cart
                cartViewModel.clearCart(session.getUid());

                // Navigate to payment
                Intent intent = new Intent(CheckoutActivity.this, PaymentActivity.class);
                intent.putExtra(Constants.KEY_ORDER_ID, order.getOrderId());
                intent.putExtra("order_total", order.getTotal());
                startActivity(intent);
                finish();
            }
        });

        orderViewModel.errorLiveData.observe(this, error -> {
            binding.progressBar.setVisibility(View.GONE);
            binding.btnPlaceOrder.setEnabled(true);
            ToastUtils.show(this, error);
        });
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putParcelable(Constants.KEY_ADDRESS, selectedAddress);
        outState.putInt("current_step", currentStep);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 101 && resultCode == RESULT_OK && data != null) {

            selectedAddress = data.getParcelableExtra(Constants.KEY_ADDRESS);

            if (selectedAddress == null) {
                Object obj = data.getSerializableExtra(Constants.KEY_ADDRESS);
                if (obj instanceof Address) selectedAddress = (Address) obj;
            }

            if (selectedAddress != null) {
                binding.tvSelectedAddress.setText(selectedAddress.getFormattedAddress());
                binding.tvSelectedAddress.setVisibility(View.VISIBLE);
            } else {
                ToastUtils.show(this, "Address not received. Please try again.");
            }
        }
    }

}