package com.hirusha.solemate.utils;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import static android.content.Context.MODE_PRIVATE;

public final class NotificationPreferences {

    private static final String PREFS_NAME = "SoleMateNotificationSettings";
    private static final String KEY_PERMISSION_PROMPTED = "permission_prompted";

    private NotificationPreferences() { }

    public static boolean canPostNotifications(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            return false;
        }
        return NotificationManagerCompat.from(context).areNotificationsEnabled();
    }

    public static boolean hasShownPermissionPrompt(Context context) {
        return context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                .getBoolean(KEY_PERMISSION_PROMPTED, false);
    }

    public static void markPermissionPromptShown(Context context) {
        context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                .edit().putBoolean(KEY_PERMISSION_PROMPTED, true).apply();
    }
}
