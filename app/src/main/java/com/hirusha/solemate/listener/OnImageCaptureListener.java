package com.hirusha.solemate.listener;

import android.net.Uri;

public interface OnImageCaptureListener {
    void onImageCaptured(Uri imageUri, int position);

    void onImageRemoved(int position);

    void onCaptureFailed(String errorMessage);
}
