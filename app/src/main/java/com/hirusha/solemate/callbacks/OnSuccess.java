package com.hirusha.solemate.callbacks;

@FunctionalInterface
public interface OnSuccess<T> {
    void onSuccess(T data);
}
