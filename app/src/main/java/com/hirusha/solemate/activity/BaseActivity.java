package com.hirusha.solemate.activity;

import android.os.Bundle;
import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.hirusha.solemate.R;
import com.hirusha.solemate.utils.NotificationPreferences;

public class BaseActivity extends AppCompatActivity {

    private static final int NOTIFICATION_PERMISSION_REQUEST = 7401;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Do NOT draw behind system bars
        WindowCompat.setDecorFitsSystemWindows(getWindow(), true);

        // Status bar color and icon tint
        getWindow().setStatusBarColor(getResources().getColor(R.color.colorPrimary, getTheme()));
        WindowInsetsControllerCompat controller =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        // false = light icons on dark status bar (our primary is dark brown)
        controller.setAppearanceLightStatusBars(false);

        // Navigation bar
        getWindow().setNavigationBarColor(
                getResources().getColor(R.color.colorSurface, getTheme()));
    }

    protected void requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
                || ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED
                || NotificationPreferences.hasShownPermissionPrompt(this)) {
            return;
        }

        NotificationPreferences.markPermissionPromptShown(this);
        new AlertDialog.Builder(this)
                .setTitle(R.string.notification_permission_title)
                .setMessage(R.string.notification_permission_message)
                .setNegativeButton(R.string.not_now, (dialog, which) -> dialog.dismiss())
                .setPositiveButton(R.string.enable, (dialog, which) ->
                        ActivityCompat.requestPermissions(this,
                                new String[]{Manifest.permission.POST_NOTIFICATIONS},
                                NOTIFICATION_PERMISSION_REQUEST))
                .show();
    }

    /**
     * Dismiss keyboard when user taps outside any EditText field.
     */
    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        if (ev.getAction() == MotionEvent.ACTION_DOWN) {
            View currentFocus = getCurrentFocus();
            if (currentFocus instanceof EditText) {
                int[] location = new int[2];
                currentFocus.getLocationOnScreen(location);
                float x = ev.getRawX();
                float y = ev.getRawY();
                if (x < location[0] || x > location[0] + currentFocus.getWidth()
                        || y < location[1] || y > location[1] + currentFocus.getHeight()) {
                    currentFocus.clearFocus();
                    InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
                    if (imm != null) {
                        imm.hideSoftInputFromWindow(currentFocus.getWindowToken(), 0);
                    }
                }
            }
        }
        return super.dispatchTouchEvent(ev);
    }
}
