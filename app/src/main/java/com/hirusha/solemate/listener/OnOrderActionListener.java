package com.hirusha.solemate.listener;

import com.hirusha.solemate.model.Order;

public interface OnOrderActionListener {
    void onOrderClick(Order order);

    void onTrackOrder(Order order);

    void onCancelOrder(Order order);

    void onReviewOrder(Order order);
}
