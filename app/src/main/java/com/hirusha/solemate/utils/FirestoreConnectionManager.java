package com.hirusha.solemate.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;

/**
 * Manages Firestore connectivity and automatically handles WiFi networks
 * that block gRPC traffic.
 *
 * Problem: Many WiFi networks (corporate, school, restrictive routers) block
 * Firestore's gRPC protocol while allowing normal HTTPS traffic.
 *
 * Solution: Detect gRPC failures and provide fallback mechanisms.
 */
public class FirestoreConnectionManager {

    private static final String TAG = "FirestoreConnMgr";
    private static final String PREFS_NAME = "firestore_connection";
    private static final String KEY_GRPC_BLOCKED = "grpc_blocked";
    private static final String KEY_LAST_NETWORK_TYPE = "last_network_type";
    private static final String KEY_CONSECUTIVE_FAILURES = "consecutive_failures";

    private static FirestoreConnectionManager instance;
    private final Context context;
    private final SharedPreferences prefs;

    private int consecutiveFailures = 0;
    private boolean grpcLikelyBlocked = false;
    private String currentNetworkType = "";

    public static synchronized FirestoreConnectionManager getInstance(Context context) {
        if (instance == null) {
            instance = new FirestoreConnectionManager(context.getApplicationContext());
        }
        return instance;
    }

    private FirestoreConnectionManager(Context context) {
        this.context = context;
        this.prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        loadState();
    }

    private void loadState() {
        grpcLikelyBlocked = prefs.getBoolean(KEY_GRPC_BLOCKED, false);
        consecutiveFailures = prefs.getInt(KEY_CONSECUTIVE_FAILURES, 0);
        currentNetworkType = prefs.getString(KEY_LAST_NETWORK_TYPE, "");

        Log.d(TAG, "Loaded state: gRPC blocked=" + grpcLikelyBlocked +
                ", failures=" + consecutiveFailures +
                ", network=" + currentNetworkType);
    }

    private void saveState() {
        prefs.edit()
                .putBoolean(KEY_GRPC_BLOCKED, grpcLikelyBlocked)
                .putInt(KEY_CONSECUTIVE_FAILURES, consecutiveFailures)
                .putString(KEY_LAST_NETWORK_TYPE, currentNetworkType)
                .apply();
    }

    /**
     * Check if current network likely blocks gRPC
     */
    public boolean isGrpcLikelyBlocked() {
        String networkType = NetworkUtils.getNetworkType(context);

        // Reset if network changed
        if (!networkType.equals(currentNetworkType)) {
            Log.d(TAG, "Network changed: " + currentNetworkType + " -> " + networkType);
            currentNetworkType = networkType;
            consecutiveFailures = 0;
            grpcLikelyBlocked = false;
            saveState();
        }

        return grpcLikelyBlocked;
    }

    /**
     * Report a successful Firestore operation
     */
    public void reportSuccess() {
        if (consecutiveFailures > 0 || grpcLikelyBlocked) {
            Log.i(TAG, "✅ Firestore operation succeeded - clearing failure state");
            consecutiveFailures = 0;
            grpcLikelyBlocked = false;
            saveState();
        }
    }

    /**
     * Report a failed Firestore operation
     */
    public void reportFailure(Exception exception) {
        consecutiveFailures++;

        String errorMsg = exception != null ? exception.getMessage() : "unknown";
        Log.w(TAG, "❌ Firestore operation failed (attempt " + consecutiveFailures + "): " + errorMsg);

        // Check if this looks like a gRPC/network issue
        boolean networkIssue = isNetworkRelatedError(exception);

        if (networkIssue && consecutiveFailures >= 2) {
            grpcLikelyBlocked = true;
            Log.e(TAG, "⚠️ Multiple failures detected - marking gRPC as likely blocked");

            if (NetworkUtils.isWiFiConnected(context)) {
                Log.e(TAG, "🔥 WiFi network may be blocking Firestore gRPC traffic");
                Log.e(TAG, "Recommendations:");
                Log.e(TAG, "  1. Try switching to mobile data");
                Log.e(TAG, "  2. Try a different WiFi network");
                Log.e(TAG, "  3. Check router/firewall settings");
                Log.e(TAG, "  4. App will use cached data when available");
            }
        }

        saveState();
    }

    /**
     * Reset failure tracking (call when user manually retries)
     */
    public void resetFailureTracking() {
        Log.d(TAG, "Resetting failure tracking");
        consecutiveFailures = 0;
        grpcLikelyBlocked = false;
        saveState();
    }

    /**
     * Check if an exception is network-related
     */
    private boolean isNetworkRelatedError(Exception exception) {
        if (exception == null) return false;

        String message = exception.getMessage();
        if (message == null) return false;

        message = message.toLowerCase();

        // Common gRPC/network error patterns
        return message.contains("unavailable") ||
                message.contains("deadline exceeded") ||
                message.contains("failed to connect") ||
                message.contains("network") ||
                message.contains("timeout") ||
                message.contains("grpc") ||
                message.contains("connection") ||
                (exception instanceof FirebaseFirestoreException &&
                        ((FirebaseFirestoreException) exception).getCode() ==
                                FirebaseFirestoreException.Code.UNAVAILABLE);
    }

    /**
     * Get recommended timeout for current network conditions
     */
    public long getRecommendedTimeout() {
        if (grpcLikelyBlocked || consecutiveFailures > 0) {
            return 15000; // 15 seconds for problematic networks
        }
        return 10000; // 10 seconds for normal networks
    }

    /**
     * Should we show a warning to the user about network issues?
     */
    public boolean shouldShowNetworkWarning() {
        return grpcLikelyBlocked && NetworkUtils.isWiFiConnected(context);
    }

    /**
     * Get a user-friendly network status message
     */
    public String getNetworkStatusMessage() {
        if (!NetworkUtils.isConnected(context)) {
            return "No internet connection";
        }

        if (shouldShowNetworkWarning()) {
            return "WiFi network may be blocking Firestore. Try switching to mobile data or a different WiFi network.";
        }

        if (NetworkUtils.isWiFiConnected(context)) {
            return "Connected via WiFi";
        }

        if (NetworkUtils.isMobileDataConnected(context)) {
            return "Connected via mobile data";
        }

        return "Connected";
    }
}