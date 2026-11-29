package com.hirusha.solemate.adapter;

import android.content.Context;
import android.view.*;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.hirusha.solemate.R;

import java.util.*;

public class ProductImageAdapter extends RecyclerView.Adapter<ProductImageAdapter.ViewHolder> {

    private final Context context;
    private final List<String> imageUrls;

    public ProductImageAdapter(Context context, List<String> imageUrls) {
        this.context = context;
        this.imageUrls = imageUrls != null ? imageUrls : new ArrayList<>();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_product_image, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        Glide.with(context).load(imageUrls.get(position))
                .placeholder(R.drawable.ic_image_placeholder).into(h.ivImage);
    }

    @Override
    public int getItemCount() {
        return imageUrls.size() == 0 ? 1 : imageUrls.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivImage;

        ViewHolder(View v) {
            super(v);
            ivImage = v.findViewById(R.id.ivImage);
        }
    }
}
