package com.hirusha.solemate.adapter;

import android.content.Context;
import android.view.*;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.hirusha.solemate.R;
import com.hirusha.solemate.listener.OnNotificationClickListener;
import com.hirusha.solemate.model.Notification;
import com.hirusha.solemate.utils.FormatUtils;

import java.util.*;

public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.ViewHolder> {

    private final Context context;
    private List<Notification> notifications;
    private final OnNotificationClickListener listener;

    public NotificationAdapter(Context context, List<Notification> notifications,
                               OnNotificationClickListener listener) {
        this.context = context;
        this.notifications = notifications != null ? notifications : new ArrayList<>();
        this.listener = listener;
    }

    public void updateNotifications(List<Notification> newList) {
        this.notifications = newList != null ? newList : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_notification, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        Notification n = notifications.get(position);
        h.tvTitle.setText(n.getTitle());
        h.tvBody.setText(n.getBody());
        h.tvTime.setText(FormatUtils.formatRelativeTime(n.getCreatedAt()));
        h.viewUnread.setVisibility(n.isRead() ? View.INVISIBLE : View.VISIBLE);
        h.itemView.setOnClickListener(v -> listener.onNotificationClick(n));
    }

    @Override
    public int getItemCount() {
        return notifications.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvBody, tvTime;
        View viewUnread;

        ViewHolder(View v) {
            super(v);
            tvTitle = v.findViewById(R.id.tvTitle);
            tvBody = v.findViewById(R.id.tvBody);
            tvTime = v.findViewById(R.id.tvTime);
            viewUnread = v.findViewById(R.id.viewUnread);
        }
    }
}
