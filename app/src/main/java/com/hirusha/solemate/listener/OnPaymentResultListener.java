package com.hirusha.solemate.listener;

public interface OnPaymentResultListener {
    void onPaymentSuccess(String orderId, String paymentId);

    void onPaymentFailed(String orderId, String errorMessage);

    void onPaymentDismissed();
}
