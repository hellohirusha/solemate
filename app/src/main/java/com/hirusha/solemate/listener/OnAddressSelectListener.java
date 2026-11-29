package com.hirusha.solemate.listener;

import com.hirusha.solemate.model.Address;

public interface OnAddressSelectListener {
    void onAddressSelected(Address address);

    void onAddressEdit(Address address);

    void onAddressDelete(Address address);
}
