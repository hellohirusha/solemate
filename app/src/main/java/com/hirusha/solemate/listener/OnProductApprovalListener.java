package com.hirusha.solemate.listener;

import com.hirusha.solemate.model.Product;

public interface OnProductApprovalListener {
    void onApproveProduct(Product product);
    void onRejectProduct(Product product);
    void onViewProductDetail(Product product);
}
