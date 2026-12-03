package com.hirusha.solemate.worker;

import android.Manifest;
import android.app.PendingIntent;
import android.content.Context;
import android.content.pm.PackageManager;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.hirusha.solemate.R;
import com.hirusha.solemate.activity.CartActivity;
import com.hirusha.solemate.utils.Constants;

public final class CartReminderNotification {

    private static final int NOTIFICATION_ID = 8301;

    private CartReminderNotification() { }

    public static void show(Context context, int itemCount) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(
                        context, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(context);
        if (!notificationManager.areNotificationsEnabled()) return;

        Intent intent = new Intent(context, CartActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context, NOTIFICATION_ID, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder notification = new NotificationCompat.Builder(
                context, Constants.CHANNEL_ID_CART_REMINDERS)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(context.getString(R.string.cart_reminder_title))
                .setContentText(context.getResources().getQuantityString(
                        R.plurals.cart_reminder_body, itemCount, itemCount))
                .setStyle(new NotificationCompat.BigTextStyle().bigText(
                        context.getResources().getQuantityString(
                                R.plurals.cart_reminder_body, itemCount, itemCount)))
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT);

        try {
            notificationManager.notify(NOTIFICATION_ID, notification.build());
        } catch (SecurityException ignored) {
            // Permission can be revoked after the check and before posting.
        }
    }
}
