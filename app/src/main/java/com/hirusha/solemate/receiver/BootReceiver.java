package com.hirusha.solemate.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class BootReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            // Re-schedule any WorkManager tasks after device reboot
            // WorkManager tasks are already persistent, but this is a hook
            // for any additional boot-time initialization if needed
        }
    }
}
