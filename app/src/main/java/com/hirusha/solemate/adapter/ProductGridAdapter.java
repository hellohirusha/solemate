package com.hirusha.solemate.adapter;

import android.content.Context;
import android.view.*;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.hirusha.solemate.R;
import com.hirusha.solemate.listener.OnProductClickListener;
import com.hirusha.solemate.model.Product;
import com.hirusha.solemate.utils.FormatUtils;

import java.util.*;

public class ProductGridAdapter extends RecyclerView.Adapter<ProductGridAdapter.ViewHolder> {

    private final Context context;
    private List<Product> products;
    private final OnProductClickListener listener;

    public ProductGridAdapter(Context context, List<Product> products, OnProductClickListener listener) {
        this.context = context;
        this.products = products != null ? products : new ArrayList<>();
        this.listener = listener;
    }

    public void updateProducts(List<Product> newProducts) {
        this.products = newProducts != null ? newProducts : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_product_grid, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Product p = products.get(position);
        holder.tvName.setText(p.getProductName());
        holder.tvBrand.setText(p.getBrand());
        holder.tvPrice.setText(FormatUtils.formatPrice(p.getEffectivePrice()));
        holder.tvRating.setText(FormatUtils.formatRating(p.getRating()));

        Glide.with(context).load(p.getThumbnailUrl())
                .placeholder(R.drawable.ic_image_placeholder)
                .into(holder.ivProduct);

        if (p.isHasDiscount()) {
            holder.tvOriginalPrice.setVisibility(View.VISIBLE);
            holder.tvOriginalPrice.setText(FormatUtils.formatPrice(p.getPrice()));
        } else {
            holder.tvOriginalPrice.setVisibility(View.GONE);
        }

        holder.itemView.setOnClickListener(v -> listener.onProductClick(p));
        holder.btnWishlist.setOnClickListener(v -> listener.onWishlistToggle(p, false));
        holder.btnCart.setOnClickListener(v -> listener.onAddToCart(p));
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivProduct;
        TextView tvName, tvBrand, tvPrice, tvRating, tvOriginalPrice;
        ImageButton btnWishlist, btnCart;

        ViewHolder(View v) {
            super(v);
            ivProduct = v.findViewById(R.id.ivProduct);
            tvName = v.findViewById(R.id.tvName);
            tvBrand = v.findViewById(R.id.tvBrand);
            tvPrice = v.findViewById(R.id.tvPrice);
            tvRating = v.findViewById(R.id.tvRating);
            tvOriginalPrice = v.findViewById(R.id.tvOriginalPrice);
            btnWishlist = v.findViewById(R.id.btnWishlist);
            btnCart = v.findViewById(R.id.btnCart);
        }
    }
}
