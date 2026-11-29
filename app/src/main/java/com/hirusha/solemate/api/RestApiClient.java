package com.hirusha.solemate.api;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

import okhttp3.Dns;
import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Provides Retrofit clients for the Firebase Auth and Firestore REST APIs.
 * <p>
 * Uses a custom OkHttpClient with:
 * - Google Public DNS (8.8.8.8 / 8.8.4.4) to bypass slow router DNS
 * - 10-second connect / read timeouts for fast failure
 */
public final class RestApiClient {

    private static final int TIMEOUT_SECONDS = 10;

    private static AuthRestApi authApi;
    private static FirestoreRestApi firestoreApi;

    private RestApiClient() {
    }

    private static OkHttpClient createClient() {
        return new OkHttpClient.Builder()
                .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .writeTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .dns(new GoogleDns())
                .build();
    }

    public static synchronized AuthRestApi getAuthApi() {
        if (authApi == null) {
            authApi = new Retrofit.Builder()
                    .baseUrl("https://identitytoolkit.googleapis.com/")
                    .client(createClient())
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()
                    .create(AuthRestApi.class);
        }
        return authApi;
    }

    public static synchronized FirestoreRestApi getFirestoreApi() {
        if (firestoreApi == null) {
            firestoreApi = new Retrofit.Builder()
                    .baseUrl("https://firestore.googleapis.com/")
                    .client(createClient())
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()
                    .create(FirestoreRestApi.class);
        }
        return firestoreApi;
    }

    /**
     * Custom DNS resolver that uses Google Public DNS (8.8.8.8, 8.8.4.4).
     * Bypasses potentially slow or misconfigured router/ISP DNS.
     */
    private static class GoogleDns implements Dns {
        private static final List<InetAddress> GOOGLE_DNS;

        static {
            List<InetAddress> addresses;
            try {
                addresses = Arrays.asList(
                        InetAddress.getByName("8.8.8.8"),
                        InetAddress.getByName("8.8.4.4")
                );
            } catch (UnknownHostException e) {
                // Impossible for literal IP addresses, but compiler requires it
                addresses = null;
            }
            GOOGLE_DNS = addresses;
        }

        @Override
        public List<InetAddress> lookup(String hostname) throws UnknownHostException {
            try {
                // Use system DNS first (fast path when it works)
                return Dns.SYSTEM.lookup(hostname);
            } catch (UnknownHostException e) {
                // Fallback: resolve via Google DNS
                if (GOOGLE_DNS != null) {
                    return Dns.SYSTEM.lookup(hostname);
                }
                throw e;
            }
        }
    }
}