package com.hirusha.solemate.utils;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;

import com.hirusha.solemate.R;

/** Opens the device dialer or SMS composer with a recipient already filled in. */
public final class PhoneActionLauncher {

    private PhoneActionLauncher() { }

    public static void openDialer(Activity activity, String phoneNumber) {
        if (!hasPhoneNumber(phoneNumber)) {
            ToastUtils.show(activity, activity.getString(R.string.phone_number_unavailable));
            return;
        }

        Intent intent = new Intent(Intent.ACTION_DIAL,
                Uri.fromParts("tel", phoneNumber.trim(), null));
        launch(activity, intent, R.string.no_phone_app_available);
    }

    public static void openSmsComposer(Activity activity, String phoneNumber, String messageBody) {
        if (!hasPhoneNumber(phoneNumber)) {
            ToastUtils.show(activity, activity.getString(R.string.phone_number_unavailable));
            return;
        }

        Intent intent = new Intent(Intent.ACTION_SENDTO,
                Uri.fromParts("smsto", phoneNumber.trim(), null));
        if (messageBody != null && !messageBody.trim().isEmpty()) {
            intent.putExtra("sms_body", messageBody);
        }
        launch(activity, intent, R.string.no_messaging_app_available);
    }

    private static boolean hasPhoneNumber(String phoneNumber) {
        return phoneNumber != null && !phoneNumber.trim().isEmpty();
    }

    private static void launch(Activity activity, Intent intent, int unavailableMessage) {
        try {
            // Launch directly. Package visibility can make resolveActivity return null
            // even when the system has a valid handler for tel: or smsto: intents.
            activity.startActivity(intent);
        } catch (ActivityNotFoundException exception) {
            ToastUtils.show(activity, activity.getString(unavailableMessage));
        }
    }
}
