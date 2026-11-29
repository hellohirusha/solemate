package com.hirusha.solemate.listener;

import com.hirusha.solemate.model.Seller;

public interface OnSellerActionListener {
    void onSellerClick(Seller seller);

    void onApprove(Seller seller);

    void onReject(Seller seller);

    void onSuspend(Seller seller);
}
