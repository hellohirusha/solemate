package com.hirusha.solemate.utils;

import android.content.Context;

import androidx.work.ExistingWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;
import androidx.work.Data;

import com.hirusha.solemate.worker.CartReminderWorker;

import java.util.concurrent.TimeUnit;

public final class CartReminderScheduler {

    private static final long REMINDER_DELAY_HOURS = 6;

    private CartReminderScheduler() { }

    public static void schedule(Context context, String userId) {
        if (userId == null || userId.isEmpty()
                || !SessionManager.getInstance(context).areCartRemindersEnabled()) return;

        OneTimeWorkRequest request = new OneTimeWorkRequest.Builder(CartReminderWorker.class)
                .setInitialDelay(REMINDER_DELAY_HOURS, TimeUnit.HOURS)
                .setInputData(new Data.Builder()
                        .putString(CartReminderWorker.KEY_USER_ID, userId)
                        .build())
                .build();

        WorkManager.getInstance(context).enqueueUniqueWork(
                workName(userId), ExistingWorkPolicy.REPLACE, request);
    }

    public static void cancel(Context context, String userId) {
        if (userId == null || userId.isEmpty()) return;
        WorkManager.getInstance(context).cancelUniqueWork(workName(userId));
    }

    public static void restoreAfterBoot(Context context) {
        SessionManager session = SessionManager.getInstance(context);
        if (session.areCartRemindersEnabled() && !session.getUid().isEmpty()) {
            schedule(context, session.getUid());
        }
    }

    private static String workName(String userId) {
        return "cart-reminder-" + Integer.toHexString(userId.hashCode());
    }
}
