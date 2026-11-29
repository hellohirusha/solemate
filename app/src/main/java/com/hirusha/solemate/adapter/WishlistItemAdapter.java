package com.hirusha.solemate.adapter;

import android.content.Context;
import android.view.*;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.hirusha.solemate.R;
import com.hirusha.solemate.model.WishlistItem;
import com.hirusha.solemate.utils.FormatUtils;

import java.util.*;

public class WishlistItemAdapter extends RecyclerView.Adapter<WishlistItemAdapter.ViewHolder> {

    public interface OnWishlistItemListener {
        void onItemClick(WishlistItem item);
        void onRemove(WishlistItem item);
        void onAddToCart(WishlistItem item);
    }

    private final Context context;
    private List<WishlistItem> items;
    private final OnWishlistItemListener listener;

    public WishlistItemAdapter(Context context, List<WishlistItem> items, OnWishlistItemListener listener) {
        this.context = context;
        this.items = items != null ? items : new ArrayList<>();
        this.listener = listener;
    }

    public void updateItems(List<WishlistItem> newItems) {
        this.items = newItems != null ? newItems : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_wishlist, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        WishlistItem item = items.get(position);
        h.tvName.setText(item.getProductName());
        h.tvBrand.setText(item.getBrand());
        h.tvPrice.setText(FormatUtils.formatPrice(item.getEffectivePrice()));

        if (item.isHasDiscount()) {
            h.tvOriginalPrice.setVisibility(View.VISIBLE);
            h.tvOriginalPrice.setText(FormatUtils.formatPrice(item.getPrice()));
        } else {
            h.tvOriginalPrice.setVisibility(View.GONE);
        }

        Glide.with(context).load(item.getThumbnailUrl())
                .placeholder(R.drawable.ic_image_placeholder)
                .into(h.ivProduct);

        h.btnRemove.setOnClickListener(v -> listener.onRemove(item));
        h.btnAddToCart.setOnClickListener(v -> listener.onAddToCart(item));
        h.itemView.setOnClickListener(v -> listener.onItemClick(item));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivProduct;
        TextView tvName, tvBrand, tvPrice, tvOriginalPrice;
        ImageButton btnRemove;
        Button btnAddToCart;

        ViewHolder(View v) {
            super(v);
            ivProduct = v.findViewById(R.id.ivProduct);
            tvName = v.findViewById(R.id.tvName);
            tvBrand = v.findViewById(R.id.tvBrand);
            tvPrice = v.findViewById(R.id.tvPrice);
            tvOriginalPrice = v.findViewById(R.id.tvOriginalPrice);
            btnRemove = v.findViewById(R.id.btnRemove);
            btnAddToCart = v.findViewById(R.id.btnAddToCart);
        }
    }
}
