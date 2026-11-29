package com.hirusha.solemate.adapter;

import android.content.Context;
import android.view.*;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.hirusha.solemate.R;
import com.hirusha.solemate.listener.OnOrderActionListener;
import com.hirusha.solemate.model.Order;
import com.hirusha.solemate.utils.FormatUtils;

import java.util.*;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.ViewHolder> {

    private final Context context;
    private List<Order> orders;
    private final OnOrderActionListener listener;
    private final boolean isSellerView;

    public OrderAdapter(Context context, List<Order> orders,
                        OnOrderActionListener listener, boolean isSellerView) {
        this.context = context;
        this.orders = orders != null ? orders : new ArrayList<>();
        this.listener = listener;
        this.isSellerView = isSellerView;
    }

    public void updateOrders(List<Order> newOrders) {
        this.orders = newOrders != null ? newOrders : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_order, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        Order order = orders.get(position);
        h.tvOrderId.setText(order.getOrderId().substring(0, Math.min(8, order.getOrderId().length())).toUpperCase());
        h.tvStoreName.setText(isSellerView ? order.getBuyerName() : order.getStoreName());
        h.tvTotal.setText(FormatUtils.formatPrice(order.getTotal()));
        h.tvStatus.setText(order.getOrderStatus().replace("_", " "));
        h.tvDate.setText(FormatUtils.formatDate(order.getPlacedAt()));
        h.tvItemCount.setText(context.getString(R.string.item_count, order.getItemCount()));

        int statusColor;
        switch (order.getOrderStatus()) {
            case Order.STATUS_DELIVERED:
                statusColor = R.color.colorSuccess;
                break;
            case Order.STATUS_CANCELLED:
            case Order.STATUS_REJECTED:
                statusColor = R.color.colorError;
                break;
            case Order.STATUS_SHIPPED:
            case Order.STATUS_OUT_FOR_DELIVERY:
                statusColor = R.color.colorPrimary;
                break;
            default:
                statusColor = R.color.colorWarning;
                break;
        }
        h.tvStatus.setTextColor(context.getColor(statusColor));

        h.itemView.setOnClickListener(v -> listener.onOrderClick(order));
        h.btnTrack.setOnClickListener(v -> listener.onTrackOrder(order));
    }

    @Override
    public int getItemCount() {
        return orders.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvOrderId, tvStoreName, tvTotal, tvStatus, tvDate, tvItemCount;
        Button btnTrack;

        ViewHolder(View v) {
            super(v);
            tvOrderId = v.findViewById(R.id.tvOrderId);
            tvStoreName = v.findViewById(R.id.tvStoreName);
            tvTotal = v.findViewById(R.id.tvTotal);
            tvStatus = v.findViewById(R.id.tvStatus);
            tvDate = v.findViewById(R.id.tvDate);
            tvItemCount = v.findViewById(R.id.tvItemCount);
            btnTrack = v.findViewById(R.id.btnTrack);
        }
    }
}
