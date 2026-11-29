package com.hirusha.solemate.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.hirusha.solemate.R;
import com.hirusha.solemate.utils.ImageUtils;

import java.util.ArrayList;
import java.util.List;

public class BannerAdapter extends RecyclerView.Adapter<BannerAdapter.ViewHolder> {

    private final Context context;
    private List<String> bannerUrls;

    public BannerAdapter(Context context, List<String> bannerUrls) {
        this.context = context;
        this.bannerUrls = bannerUrls != null ? bannerUrls : new ArrayList<>();
    }

    public void updateBanners(List<String> urls) {
        this.bannerUrls = urls != null ? urls : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_product_image, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        ImageUtils.loadImage(context, bannerUrls.get(position), h.ivImage);
    }

    @Override
    public int getItemCount() {
        return bannerUrls.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivImage;

        ViewHolder(View v) {
            super(v);
            ivImage = v.findViewById(R.id.ivImage);
        }
    }
}
