package com.hirusha.solemate.worker;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.hirusha.solemate.db.DatabaseHelper;
import com.hirusha.solemate.utils.NotificationPreferences;
import com.hirusha.solemate.utils.SessionManager;

public class CartReminderWorker extends Worker {

    public static final String KEY_USER_ID = "user_id";

    public CartReminderWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        String userId = getInputData().getString(KEY_USER_ID);
        if (userId == null || userId.isEmpty()) return Result.success();

        SessionManager session = SessionManager.getInstance(getApplicationContext());
        if (!userId.equals(session.getUid())
                || !session.areCartRemindersEnabled()
                || !NotificationPreferences.canPostNotifications(getApplicationContext())) {
            return Result.success();
        }

        int itemCount = DatabaseHelper.getInstance(getApplicationContext()).getCartItemCount(userId);
        if (itemCount > 0) {
            CartReminderNotification.show(getApplicationContext(), itemCount);
        }
        return Result.success();
    }
}
