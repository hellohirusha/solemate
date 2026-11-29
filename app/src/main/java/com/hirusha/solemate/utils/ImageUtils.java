package com.hirusha.solemate.utils;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.widget.ImageView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.RequestOptions;
import com.hirusha.solemate.R;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

public final class ImageUtils {

    private ImageUtils() {
    }

    public static void loadImage(Context context, String url, ImageView view) {
        Glide.with(context)
                .load(url)
                .apply(new RequestOptions()
                        .placeholder(R.drawable.ic_image_placeholder)
                        .error(R.drawable.ic_image_placeholder)
                        .diskCacheStrategy(DiskCacheStrategy.ALL))
                .into(view);
    }

    public static void loadCircleImage(Context context, String url, ImageView view) {
        Glide.with(context)
                .load(url)
                .apply(RequestOptions.circleCropTransform()
                        .placeholder(R.drawable.ic_profile_placeholder)
                        .error(R.drawable.ic_profile_placeholder))
                .into(view);
    }

    public static byte[] compressImage(Context context, Uri imageUri) {
        try {
            InputStream is = context.getContentResolver().openInputStream(imageUri);
            Bitmap bitmap = BitmapFactory.decodeStream(is);
            // Scale down if too large
            int maxDim = 1080;
            if (bitmap.getWidth() > maxDim || bitmap.getHeight() > maxDim) {
                float scale = Math.min((float) maxDim / bitmap.getWidth(),
                        (float) maxDim / bitmap.getHeight());
                int w = Math.round(bitmap.getWidth() * scale);
                int h = Math.round(bitmap.getHeight() * scale);
                bitmap = Bitmap.createScaledBitmap(bitmap, w, h, true);
            }
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 80, baos);
            return baos.toByteArray();
        } catch (Exception e) {
            return null;
        }
    }
}
