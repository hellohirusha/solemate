package com.hirusha.solemate.adapter;

import android.content.Context;
import android.view.*;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.hirusha.solemate.R;
import com.hirusha.solemate.listener.OnProductApprovalListener;
import com.hirusha.solemate.model.Product;
import com.hirusha.solemate.utils.FormatUtils;

import java.util.*;

public class ProductApprovalAdapter extends RecyclerView.Adapter<ProductApprovalAdapter.ViewHolder> {

    private final Context context;
    private List<Product> products;
    private final OnProductApprovalListener listener;

    public ProductApprovalAdapter(Context context, List<Product> products, OnProductApprovalListener listener) {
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
        View view = LayoutInflater.from(context).inflate(R.layout.item_product_approval, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        Product product = products.get(position);
        h.tvProductName.setText(product.getProductName());
        h.tvBrand.setText(product.getBrand());
        h.tvCategory.setText(product.getCategory() + " · " + product.getTargetGender());
        h.tvPrice.setText(FormatUtils.formatPrice(product.getPrice()));
        h.tvStoreName.setText("by " + product.getStoreName());
        h.tvStock.setText("Stock: " + product.getStockQuantity());
        h.tvStatus.setText(product.getApprovalStatus());

        // Status color
        if (Product.STATUS_PENDING.equals(product.getApprovalStatus())) {
            h.tvStatus.setTextColor(context.getColor(R.color.colorWarning));
        } else if (Product.STATUS_ACTIVE.equals(product.getApprovalStatus())) {
            h.tvStatus.setTextColor(context.getColor(R.color.colorSuccess));
        } else {
            h.tvStatus.setTextColor(context.getColor(R.color.colorError));
        }

        Glide.with(context).load(product.getThumbnailUrl())
                .placeholder(R.drawable.ic_image_placeholder)
                .into(h.ivProduct);

        h.btnApprove.setOnClickListener(v -> listener.onApproveProduct(product));
        h.btnReject.setOnClickListener(v -> listener.onRejectProduct(product));
        h.itemView.setOnClickListener(v -> listener.onViewProductDetail(product));

        // Hide approve/reject for already processed products
        boolean isPending = Product.STATUS_PENDING.equals(product.getApprovalStatus());
        h.btnApprove.setVisibility(isPending ? View.VISIBLE : View.GONE);
        h.btnReject.setVisibility(isPending ? View.VISIBLE : View.GONE);
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivProduct;
        TextView tvProductName, tvBrand, tvCategory, tvPrice, tvStoreName, tvStock, tvStatus;
        Button btnApprove, btnReject;

        ViewHolder(View v) {
            super(v);
            ivProduct = v.findViewById(R.id.ivProduct);
            tvProductName = v.findViewById(R.id.tvProductName);
            tvBrand = v.findViewById(R.id.tvBrand);
            tvCategory = v.findViewById(R.id.tvCategory);
            tvPrice = v.findViewById(R.id.tvPrice);
            tvStoreName = v.findViewById(R.id.tvStoreName);
            tvStock = v.findViewById(R.id.tvStock);
            tvStatus = v.findViewById(R.id.tvStatus);
            btnApprove = v.findViewById(R.id.btnApprove);
            btnReject = v.findViewById(R.id.btnReject);
        }
    }
}
