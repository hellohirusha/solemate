package com.hirusha.solemate.listener;

import com.hirusha.solemate.model.Notification;

public interface OnNotificationClickListener {
    void onNotificationClick(Notification notification);

    void onMarkAsRead(Notification notification);

    void onDeleteNotification(Notification notification);
}
