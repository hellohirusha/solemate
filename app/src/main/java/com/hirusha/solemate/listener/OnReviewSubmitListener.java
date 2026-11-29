package com.hirusha.solemate.listener;

public interface OnReviewSubmitListener {
    void onReviewSubmitted(float rating, String comment);

    void onReviewCancelled();
}
