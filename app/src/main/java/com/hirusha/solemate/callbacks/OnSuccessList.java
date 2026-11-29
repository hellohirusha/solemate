package com.hirusha.solemate.callbacks;

import java.util.List;

@FunctionalInterface
public interface OnSuccessList<T> {
    void onSuccess(List<T> data);
}
