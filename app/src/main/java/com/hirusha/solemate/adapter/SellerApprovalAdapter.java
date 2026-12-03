package com.hirusha.solemate.adapter;

import android.content.Context;
import android.view.*;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.hirusha.solemate.R;
import com.hirusha.solemate.listener.OnSellerActionListener;
import com.hirusha.solemate.model.Seller;

import java.util.*;

public class SellerApprovalAdapter extends RecyclerView.Adapter<SellerApprovalAdapter.ViewHolder> {

    private final Context context;
    private List<Seller> sellers;
    private final OnSellerActionListener listener;

    public SellerApprovalAdapter(Context context, List<Seller> sellers, OnSellerActionListener listener) {
        this.context = context;
        this.sellers = sellers != null ? sellers : new ArrayList<>();
        this.listener = listener;
    }

    public void updateSellers(List<Seller> newSellers) {
        this.sellers = newSellers != null ? newSellers : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_seller_approval, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        Seller seller = sellers.get(position);
        h.tvStoreName.setText(seller.getStoreName());
        h.tvOwnerName.setText(seller.getOwnerName());
        h.tvEmail.setText(seller.getEmail());
        h.tvStatus.setText(seller.getApprovalStatus());
        h.tvNic.setText(seller.getNicNumber() != null ? "NIC: " + seller.getNicNumber() : "");
        h.btnApprove.setOnClickListener(v -> listener.onApprove(seller));
        h.btnReject.setOnClickListener(v -> listener.onReject(seller));

        boolean isApproved = seller.isApproved();
        boolean isPending = seller.isPending();
        h.tvOwnerName.setVisibility(isApproved ? View.GONE : View.VISIBLE);
        h.tvEmail.setVisibility(isApproved ? View.GONE : View.VISIBLE);
        h.layoutSellerNic.setVisibility(isApproved ? View.GONE : View.VISIBLE);
        h.layoutSellerActions.setVisibility(isPending ? View.VISIBLE : View.GONE);
    }

    @Override
    public int getItemCount() {
        return sellers.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvStoreName, tvOwnerName, tvEmail, tvStatus, tvNic;
        Button btnApprove, btnReject;
        View layoutSellerNic, layoutSellerActions;

        ViewHolder(View v) {
            super(v);
            tvStoreName = v.findViewById(R.id.tvStoreName);
            tvOwnerName = v.findViewById(R.id.tvOwnerName);
            tvEmail = v.findViewById(R.id.tvEmail);
            tvStatus = v.findViewById(R.id.tvStatus);
            tvNic = v.findViewById(R.id.tvNic);
            btnApprove = v.findViewById(R.id.btnApprove);
            btnReject = v.findViewById(R.id.btnReject);
            layoutSellerNic = v.findViewById(R.id.layoutSellerNic);
            layoutSellerActions = v.findViewById(R.id.layoutSellerActions);
        }
    }
}
