package com.hirusha.solemate.activity;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.hirusha.solemate.R;
import com.hirusha.solemate.databinding.ActivityPaymentBinding;
import com.hirusha.solemate.model.Order;
import com.hirusha.solemate.utils.Constants;
import com.hirusha.solemate.utils.SessionManager;
import com.hirusha.solemate.utils.ToastUtils;
import com.hirusha.solemate.viewmodel.OrderViewModel;

import lk.payhere.androidsdk.PHConstants;
import lk.payhere.androidsdk.PHMainActivity;
import lk.payhere.androidsdk.PHResponse;
import lk.payhere.androidsdk.PHConfigs;
import lk.payhere.androidsdk.model.InitRequest;
import lk.payhere.androidsdk.model.StatusResponse;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Locale;

public class PaymentActivity extends BaseActivity {

    private static final String TAG = "PaymentActivity";
    private static final int PAYHERE_REQUEST = 11010;

    private ActivityPaymentBinding binding;
    private OrderViewModel orderViewModel;
    private SessionManager session;

    private String orderId;
    private double orderTotal;
    private boolean paymentLaunched = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityPaymentBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        orderViewModel = new ViewModelProvider(this).get(OrderViewModel.class);
        session = SessionManager.getInstance(this);

        orderId = getIntent().getStringExtra(Constants.KEY_ORDER_ID);
        orderTotal = getIntent().getDoubleExtra("order_total", 0);

        if (orderId == null) {
            ToastUtils.show(this, "Invalid order");
            finish();
            return;
        }

        setupUI();

        if (orderTotal <= 0) {
            showLoading(true);
            orderViewModel.watchOrder(orderId);
            orderViewModel.orderLiveData.observe(this, order -> {
                if (order != null && !paymentLaunched) {
                    orderTotal = order.getTotal();
                    showLoading(false);
                    initializePayment();
                }
            });
        } else {
            initializePayment();
        }
    }

    private void setupUI() {
        binding.btnBack.setOnClickListener(v -> handlePaymentCancelled());
        binding.btnPayNow.setOnClickListener(v -> launchPayHereSDK());
    }

    private void initializePayment() {
        updatePaymentSummary();
    }

    @SuppressLint("SetTextI18n")
    private void updatePaymentSummary() {
        binding.tvOrderId.setText("Order #" + orderId.substring(0, Math.min(8, orderId.length())).toUpperCase());
        binding.tvAmount.setText(String.format(Locale.getDefault(), "LKR %.2f", orderTotal));
        binding.tvBuyerName.setText(session.getFullName());
    }

    private void launchPayHereSDK() {
        if (paymentLaunched) return;
        paymentLaunched = true;

        showLoading(true);

        try {
            InitRequest req = createPaymentRequest();

            // CRITICAL: Set sandbox URL for testing
            PHConfigs.setBaseUrl(PHConfigs.SANDBOX_URL);

            Intent intent = new Intent(this, PHMainActivity.class);
            intent.putExtra(PHConstants.INTENT_EXTRA_DATA, req);
            startActivityForResult(intent, PAYHERE_REQUEST);
        } catch (Exception e) {
            paymentLaunched = false;
            showLoading(false);
            Log.e(TAG, "PayHere launch failed", e);
            ToastUtils.show(this, "Payment initialization failed: " + e.getMessage());
        }
    }

    private InitRequest createPaymentRequest() {
        InitRequest req = new InitRequest();

        // Merchant credentials
        req.setMerchantId(Constants.PAYHERE_MERCHANT_ID);
        req.setMerchantSecret(Constants.PAYHERE_MERCHANT_SECRET);

        // Payment details
        req.setCurrency("LKR");
        req.setAmount(orderTotal);
        req.setOrderId(orderId);
        req.setItemsDescription("SoleMate Order #" + orderId.substring(0, Math.min(8, orderId.length())));

        // Customer details
        req.getCustomer().setFirstName(session.getFullName());
        req.getCustomer().setLastName(""); // Required by PayHere
        req.getCustomer().setEmail(session.getEmail());
        req.getCustomer().setPhone(session.getPhone());

        // Address details (required)
        req.getCustomer().getAddress().setAddress("SoleMate Customer");
        req.getCustomer().getAddress().setCity("Colombo");
        req.getCustomer().getAddress().setCountry("Sri Lanka");

        Log.d(TAG, "PayHere request: Order=" + orderId + " Amount=" + orderTotal);

        return req;
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        showLoading(false);

        if (requestCode == PAYHERE_REQUEST && data != null) {
            PHResponse<StatusResponse> response =
                    (PHResponse<StatusResponse>) data.getSerializableExtra(PHConstants.INTENT_EXTRA_RESULT);

            if (response != null && response.isSuccess()) {
                handlePaymentSuccess(String.valueOf(response.getData().getPaymentNo()));
            } else {
                handlePaymentError("Payment failed");
            }
        }
    }

    private void handlePaymentSuccess(String paymentNo) {
        orderViewModel.updatePayment(orderId, Order.PAYMENT_PAID, paymentNo);
        orderViewModel.updateStatus(orderId, Order.STATUS_ACCEPTED);
        ToastUtils.show(this, "Payment successful");
        navigateToOrderTracking();
    }

    private void handlePaymentError(String msg) {
        orderViewModel.updatePayment(orderId, Order.PAYMENT_FAILED, "");
        ToastUtils.show(this, msg);
        finish();
    }

    private void handlePaymentCancelled() {
        orderViewModel.updatePayment(orderId, Order.PAYMENT_PENDING, "");
        ToastUtils.show(this, "Payment cancelled");
        finish();
    }

    private void navigateToOrderTracking() {
        Intent intent = new Intent(this, OrderTrackingActivity.class);
        intent.putExtra(Constants.KEY_ORDER_ID, orderId);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }

    private void showLoading(boolean show) {
        binding.progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}