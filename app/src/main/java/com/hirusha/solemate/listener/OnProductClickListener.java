package com.hirusha.solemate.listener;

import com.hirusha.solemate.model.Product;

public interface OnProductClickListener {
    void onProductClick(Product product);

    void onWishlistToggle(Product product, boolean isWishlisted);

    void onAddToCart(Product product);
}
