package com.hirusha.solemate.utils;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkInfo;
import android.os.Build;
import android.util.Log;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class NetworkUtils {

    private static final String TAG = "NetworkUtils";
    private static final ExecutorService executor = Executors.newSingleThreadExecutor();

    private NetworkUtils() {
    }

    /**
     * Check if device has any network connection
     */
    public static boolean isConnected(Context context) {
        ConnectivityManager cm = (ConnectivityManager)
                context.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) return false;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Network network = cm.getActiveNetwork();
            if (network == null) return false;
            NetworkCapabilities capabilities = cm.getNetworkCapabilities(network);
            return capabilities != null && (
                    capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET));
        } else {
            NetworkInfo info = cm.getActiveNetworkInfo();
            return info != null && info.isConnected();
        }
    }

    /**
     * Check if device is connected via WiFi
     */
    public static boolean isWiFiConnected(Context context) {
        ConnectivityManager cm = (ConnectivityManager)
                context.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) return false;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Network network = cm.getActiveNetwork();
            if (network == null) return false;
            NetworkCapabilities capabilities = cm.getNetworkCapabilities(network);
            return capabilities != null &&
                    capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI);
        } else {
            NetworkInfo info = cm.getActiveNetworkInfo();
            return info != null && info.getType() == ConnectivityManager.TYPE_WIFI;
        }
    }

    /**
     * Check if device is connected via mobile data
     */
    public static boolean isMobileDataConnected(Context context) {
        ConnectivityManager cm = (ConnectivityManager)
                context.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) return false;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Network network = cm.getActiveNetwork();
            if (network == null) return false;
            NetworkCapabilities capabilities = cm.getNetworkCapabilities(network);
            return capabilities != null &&
                    capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR);
        } else {
            NetworkInfo info = cm.getActiveNetworkInfo();
            return info != null && info.getType() == ConnectivityManager.TYPE_MOBILE;
        }
    }

    /**
     * Get network type as string (for debugging/logging)
     */
    public static String getNetworkType(Context context) {
        if (isWiFiConnected(context)) return "WiFi";
        if (isMobileDataConnected(context)) return "Mobile Data";
        if (isConnected(context)) return "Other";
        return "No Connection";
    }

    /**
     * Test if Firestore REST API is accessible
     * This tests HTTPS connectivity which WiFi networks typically allow
     */
    public static void testFirestoreRestConnectivity(Context context,
                                                     OnConnectivityTestResult callback) {
        executor.execute(() -> {
            try {
                // Test connectivity to Firestore REST endpoint
                URL url = new URL("https://firestore.googleapis.com/");
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setConnectTimeout(5000);
                connection.setReadTimeout(5000);
                connection.setRequestMethod("HEAD");
                connection.connect();

                int responseCode = connection.getResponseCode();
                connection.disconnect();

                boolean success = (responseCode >= 200 && responseCode < 500);
                Log.d(TAG, "Firestore REST test: " + responseCode + " - " +
                        (success ? "SUCCESS" : "FAILED"));

                callback.onResult(success, responseCode);
            } catch (IOException e) {
                Log.e(TAG, "Firestore REST test FAILED: " + e.getMessage());
                callback.onResult(false, -1);
            }
        });
    }

    /**
     * Test if Firestore gRPC is accessible (port 443)
     * Some WiFi networks block gRPC traffic even though HTTPS works
     */
    public static void testFirestoreGrpcConnectivity(Context context,
                                                     OnConnectivityTestResult callback) {
        executor.execute(() -> {
            try {
                // Firestore gRPC uses firestore.googleapis.com on port 443
                // We can test basic connectivity but can't fully test gRPC
                URL url = new URL("https://firestore.googleapis.com/");
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setConnectTimeout(5000);
                connection.setReadTimeout(5000);
                connection.setRequestProperty("Content-Type", "application/grpc");
                connection.setRequestMethod("POST");
                connection.connect();

                int responseCode = connection.getResponseCode();
                connection.disconnect();

                // gRPC endpoint will return specific codes
                // 200-299 = success, 400-499 = reachable but invalid request
                boolean reachable = (responseCode != -1);
                Log.d(TAG, "Firestore gRPC test: " + responseCode + " - " +
                        (reachable ? "REACHABLE" : "BLOCKED"));

                callback.onResult(reachable, responseCode);
            } catch (IOException e) {
                Log.e(TAG, "Firestore gRPC test FAILED (likely blocked): " + e.getMessage());
                callback.onResult(false, -1);
            }
        });
    }

    /**
     * Callback for connectivity test results
     */
    public interface OnConnectivityTestResult {
        void onResult(boolean success, int responseCode);
    }
}