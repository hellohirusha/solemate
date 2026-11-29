package com.hirusha.solemate.adapter;

import android.content.Context;
import android.view.*;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.hirusha.solemate.R;
import com.hirusha.solemate.listener.OnCartItemChangeListener;
import com.hirusha.solemate.model.CartItem;
import com.hirusha.solemate.utils.FormatUtils;

import java.util.*;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.ViewHolder> {

    private final Context context;
    private List<CartItem> items;
    private final OnCartItemChangeListener listener;

    public CartAdapter(Context context, List<CartItem> items, OnCartItemChangeListener listener) {
        this.context = context;
        this.items = items != null ? items : new ArrayList<>();
        this.listener = listener;
    }

    public void updateItems(List<CartItem> newItems) {
        this.items = newItems != null ? newItems : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_cart, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        CartItem item = items.get(position);
        h.tvName.setText(item.getProductName());
        h.tvBrand.setText(item.getBrand());
        h.tvSize.setText(context.getString(R.string.size_label, item.getSelectedSize()));
        h.tvColor.setText(context.getString(R.string.color_label, item.getSelectedColor()));
        h.tvPrice.setText(FormatUtils.formatPrice(item.getSubtotal()));
        h.tvQuantity.setText(String.valueOf(item.getQuantity()));

        Glide.with(context).load(item.getThumbnailUrl())
                .placeholder(R.drawable.ic_image_placeholder).into(h.ivProduct);

        h.btnIncrease.setOnClickListener(v -> listener.onQuantityIncreased(item));
        h.btnDecrease.setOnClickListener(v -> listener.onQuantityDecreased(item));
        h.btnRemove.setOnClickListener(v -> listener.onItemRemoved(item));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivProduct;
        TextView tvName, tvBrand, tvSize, tvColor, tvPrice, tvQuantity;
        ImageButton btnIncrease, btnDecrease, btnRemove;

        ViewHolder(View v) {
            super(v);
            ivProduct = v.findViewById(R.id.ivProduct);
            tvName = v.findViewById(R.id.tvName);
            tvBrand = v.findViewById(R.id.tvBrand);
            tvSize = v.findViewById(R.id.tvSize);
            tvColor = v.findViewById(R.id.tvColor);
            tvPrice = v.findViewById(R.id.tvPrice);
            tvQuantity = v.findViewById(R.id.tvQuantity);
            btnIncrease = v.findViewById(R.id.btnIncrease);
            btnDecrease = v.findViewById(R.id.btnDecrease);
            btnRemove = v.findViewById(R.id.btnRemove);
        }
    }
}
