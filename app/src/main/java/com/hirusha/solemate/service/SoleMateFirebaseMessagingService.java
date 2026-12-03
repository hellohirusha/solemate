package com.hirusha.solemate.service;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;

import androidx.core.app.NotificationCompat;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;
import com.hirusha.solemate.R;
import com.hirusha.solemate.activity.NotificationInboxActivity;
import com.hirusha.solemate.utils.Constants;
import com.hirusha.solemate.utils.FcmTokenSyncer;
import com.hirusha.solemate.utils.NotificationPreferences;

import java.util.Map;

public class SoleMateFirebaseMessagingService extends FirebaseMessagingService {

    @Override
    public void onNewToken(String token) {
        super.onNewToken(token);
        FcmTokenSyncer.saveAndSync(getApplicationContext(),
                com.hirusha.solemate.utils.SessionManager.getInstance(this).getUid(), token);
    }

    @Override
    public void onMessageReceived(RemoteMessage remoteMessage) {
        super.onMessageReceived(remoteMessage);

        String title = "";
        String body = "";
        String type = "";
        String refId = "";

        // Notification payload
        if (remoteMessage.getNotification() != null) {
            title = remoteMessage.getNotification().getTitle() != null
                    ? remoteMessage.getNotification().getTitle() : "";
            body = remoteMessage.getNotification().getBody() != null
                    ? remoteMessage.getNotification().getBody() : "";
        }

        // Data payload
        Map<String, String> data = remoteMessage.getData();
        if (!data.isEmpty()) {
            if (data.containsKey("title")) title = data.get("title");
            if (data.containsKey("body")) body = data.get("body");
            if (data.containsKey("type")) type = data.get("type");
            if (data.containsKey("refId")) refId = data.get("refId");
        }

        String channelId = resolveChannelId(type);
        showNotification(title, body, channelId, type, refId);
    }

    private String resolveChannelId(String type) {
        if (Constants.Notification.TYPE_ORDER_UPDATE.equals(type)) {
            return Constants.CHANNEL_ID_ORDERS;
        } else if (Constants.Notification.TYPE_SELLER_ALERT.equals(type) ||
                Constants.Notification.TYPE_APPROVAL.equals(type)) {
            return Constants.CHANNEL_ID_SELLER_ALERTS;
        } else {
            return Constants.CHANNEL_ID_PROMOTIONS;
        }
    }

    private void showNotification(String title, String body, String channelId,
                                  String type, String refId) {
        if (!NotificationPreferences.canPostNotifications(this)) return;

        Intent intent = new Intent(this, NotificationInboxActivity.class);
        intent.putExtra(Constants.KEY_NOTIFICATION_TYPE, type);
        if (refId != null && !refId.isEmpty()) {
            intent.putExtra(Constants.KEY_ORDER_ID, refId);
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                this, 0, intent,
                PendingIntent.FLAG_ONE_SHOT | PendingIntent.FLAG_IMMUTABLE);

        Uri soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);

        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(this, channelId)
                        .setSmallIcon(R.drawable.ic_notification)
                        .setContentTitle(title)
                        .setContentText(body)
                        .setStyle(new NotificationCompat.BigTextStyle().bigText(body))
                        .setAutoCancel(true)
                        .setSound(soundUri)
                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                        .setContentIntent(pendingIntent);

        NotificationManager manager =
                (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            createChannels(manager);
        }

        manager.notify((int) System.currentTimeMillis(), builder.build());
    }

    private void createChannels(NotificationManager manager) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return;

        NotificationChannel ordersChannel = new NotificationChannel(
                Constants.CHANNEL_ID_ORDERS,
                Constants.CHANNEL_NAME_ORDERS,
                NotificationManager.IMPORTANCE_HIGH);

        NotificationChannel promoChannel = new NotificationChannel(
                Constants.CHANNEL_ID_PROMOTIONS,
                Constants.CHANNEL_NAME_PROMOTIONS,
                NotificationManager.IMPORTANCE_DEFAULT);

        NotificationChannel sellerChannel = new NotificationChannel(
                Constants.CHANNEL_ID_SELLER_ALERTS,
                Constants.CHANNEL_NAME_SELLER,
                NotificationManager.IMPORTANCE_HIGH);

        manager.createNotificationChannel(ordersChannel);
        manager.createNotificationChannel(promoChannel);
        manager.createNotificationChannel(sellerChannel);
    }
}
