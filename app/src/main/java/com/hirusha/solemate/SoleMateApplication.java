package com.hirusha.solemate;

import android.app.Application;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.os.Build;
import android.util.Log;

import androidx.appcompat.app.AppCompatDelegate;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreSettings;
import com.hirusha.solemate.utils.Constants;
import com.hirusha.solemate.utils.FcmTokenSyncer;
import com.hirusha.solemate.utils.NetworkUtils;
import com.hirusha.solemate.utils.SessionManager;

public class SoleMateApplication extends Application {

    private static final String TAG = "SoleMateApplication";

    @Override
    public void onCreate() {
        super.onCreate();

        // Restore dark mode preference before any activity renders
        SessionManager session = SessionManager.getInstance(this);
        if (session.isLoggedIn()) FcmTokenSyncer.syncCurrentUser(this);
        AppCompatDelegate.setDefaultNightMode(
                session.isDarkMode() ? AppCompatDelegate.MODE_NIGHT_YES
                                     : AppCompatDelegate.MODE_NIGHT_NO);

        createNotificationChannels();
        configureFirestore();
        testNetworkConnectivity();
    }

    /**
     * Configure Firestore with settings optimized for restrictive WiFi networks.
     *
     * Key changes:
     * 1. Persistence enabled (offline support)
     * 2. Unlimited cache (better offline experience)
     * 3. Host set explicitly (helps with some network issues)
     *
     * Note: Some WiFi networks block Firestore's gRPC traffic on port 443.
     * If queries consistently fail on WiFi but work on mobile data, the network
     * is blocking gRPC. The app will automatically retry and fall back as needed.
     */
    private void configureFirestore() {
        try {
            FirebaseFirestoreSettings.Builder settingsBuilder =
                    new FirebaseFirestoreSettings.Builder()
                            .setPersistenceEnabled(true)
                            .setCacheSizeBytes(FirebaseFirestoreSettings.CACHE_SIZE_UNLIMITED);

            // Apply settings — do NOT set host explicitly as it can interfere
            // with gRPC connection handling on restrictive WiFi networks
            FirebaseFirestoreSettings settings = settingsBuilder.build();
            FirebaseFirestore.getInstance().setFirestoreSettings(settings);

            Log.d(TAG, "Firestore configured successfully");
            Log.d(TAG, "Persistence: enabled");
            Log.d(TAG, "Cache: unlimited");

        } catch (Exception e) {
            Log.e(TAG, "Failed to configure Firestore: " + e.getMessage(), e);
        }
    }

    /**
     * Test network connectivity on app start.
     * This helps diagnose WiFi vs mobile data issues.
     */
    private void testNetworkConnectivity() {
        String networkType = NetworkUtils.getNetworkType(this);
        Log.d(TAG, "Network type: " + networkType);

        // Test Firestore REST connectivity (HTTPS)
        NetworkUtils.testFirestoreRestConnectivity(this, (success, code) -> {
            if (success) {
                Log.i(TAG, "✅ Firestore REST API is accessible (code: " + code + ")");
            } else {
                Log.e(TAG, "❌ Firestore REST API is NOT accessible (code: " + code + ")");
                Log.e(TAG, "This suggests a severe network restriction or no internet");
            }
        });

        // Test gRPC connectivity (what Firestore SDK uses)
        NetworkUtils.testFirestoreGrpcConnectivity(this, (success, code) -> {
            if (success) {
                Log.i(TAG, "✅ Firestore gRPC endpoint is reachable (code: " + code + ")");
            } else {
                Log.e(TAG, "❌ Firestore gRPC endpoint is BLOCKED (code: " + code + ")");
                if (NetworkUtils.isWiFiConnected(this)) {
                    Log.e(TAG, "⚠️ WiFi network is blocking Firestore gRPC traffic!");
                    Log.e(TAG, "Possible causes:");
                    Log.e(TAG, "  - Corporate/School WiFi with gRPC filtering");
                    Log.e(TAG, "  - Firewall blocking port 443 gRPC traffic");
                    Log.e(TAG, "  - Router configuration issue");
                    Log.e(TAG, "Solutions:");
                    Log.e(TAG, "  - Try different WiFi network");
                    Log.e(TAG, "  - Use mobile data");
                    Log.e(TAG, "  - Contact network administrator");
                    Log.e(TAG, "  - App will use cached data when available");
                } else {
                    Log.e(TAG, "Network connectivity issue detected");
                }
            }
        });
    }

    private void createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager manager = getSystemService(NotificationManager.class);

            manager.createNotificationChannel(new NotificationChannel(
                    Constants.CHANNEL_ID_ORDERS,
                    Constants.CHANNEL_NAME_ORDERS,
                    NotificationManager.IMPORTANCE_HIGH));

            manager.createNotificationChannel(new NotificationChannel(
                    Constants.CHANNEL_ID_PROMOTIONS,
                    Constants.CHANNEL_NAME_PROMOTIONS,
                    NotificationManager.IMPORTANCE_DEFAULT));

            manager.createNotificationChannel(new NotificationChannel(
                    Constants.CHANNEL_ID_SELLER_ALERTS,
                    Constants.CHANNEL_NAME_SELLER,
                    NotificationManager.IMPORTANCE_HIGH));

            manager.createNotificationChannel(new NotificationChannel(
                    Constants.CHANNEL_ID_CART_REMINDERS,
                    Constants.CHANNEL_NAME_CART_REMINDERS,
                    NotificationManager.IMPORTANCE_DEFAULT));
        }
    }
}
