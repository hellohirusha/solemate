package com.hirusha.solemate.listener;

import com.hirusha.solemate.model.CartItem;

public interface OnCartItemChangeListener {
    void onQuantityIncreased(CartItem item);

    void onQuantityDecreased(CartItem item);

    void onItemRemoved(CartItem item);

    void onCartUpdated(double newTotal);
}
