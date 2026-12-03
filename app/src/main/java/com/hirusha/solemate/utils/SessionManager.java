package com.hirusha.solemate.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;

public class SessionManager {

    private static final String PREF_NAME = "SoleMateSession";
    private static final String KEY_UID = "uid";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_FULL_NAME = "full_name";
    private static final String KEY_ROLE = "role";
    private static final String KEY_PHONE = "phone";
    private static final String KEY_PROFILE_IMG = "profile_image_url";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_FCM_TOKEN = "fcm_token";
    private static final String KEY_DARK_MODE = "dark_mode";
    private static final String KEY_CART_REMINDERS_ENABLED = "cart_reminders_enabled";
    // Stored for re-authentication when Firebase SDK loses the session
    private static final String KEY_AUTH_TOKEN = "auth_token";

    private final SharedPreferences prefs;
    private final SharedPreferences.Editor editor;

    private static SessionManager instance;

    public static synchronized SessionManager getInstance(Context context) {
        if (instance == null) {
            instance = new SessionManager(context.getApplicationContext());
        }
        return instance;
    }

    private SessionManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = prefs.edit();
    }

    // ── Session Write ────────────────────────────────────────────────────────

    public void saveSession(String uid, String email, String fullName,
                            String role, String phone) {
        saveSession(uid, email, fullName, role, phone, getProfileImageUrl());
    }

    public void saveSession(String uid, String email, String fullName,
                            String role, String phone, String profileImageUrl) {
        editor.putString(KEY_UID, uid);
        editor.putString(KEY_EMAIL, email);
        editor.putString(KEY_FULL_NAME, fullName);
        editor.putString(KEY_ROLE, role);
        editor.putString(KEY_PHONE, phone);
        editor.putString(KEY_PROFILE_IMG, profileImageUrl != null ? profileImageUrl : "");
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.apply();
    }

    /**
     * Store auth token for re-authentication.
     * Called after successful login so the app can restore the Firebase session
     * on cold restart when the SDK loses its auth state.
     */
    public void saveAuthToken(String token) {
        // Simple base64 encoding — not true encryption, but prevents plain-text storage
        String encoded = Base64.encodeToString(token.getBytes(), Base64.NO_WRAP);
        editor.putString(KEY_AUTH_TOKEN, encoded).apply();
    }

    public String getAuthToken() {
        String encoded = prefs.getString(KEY_AUTH_TOKEN, "");
        if (encoded.isEmpty()) return "";
        try {
            return new String(Base64.decode(encoded, Base64.NO_WRAP));
        } catch (Exception e) {
            return "";
        }
    }

    public void updateProfileImage(String imageUrl) {
        editor.putString(KEY_PROFILE_IMG, imageUrl).apply();
    }

    public void updateFullName(String fullName) {
        editor.putString(KEY_FULL_NAME, fullName).apply();
    }

    public void saveFcmToken(String token) {
        editor.putString(KEY_FCM_TOKEN, token).apply();
    }

    public void setDarkMode(boolean enabled) {
        editor.putBoolean(KEY_DARK_MODE, enabled).apply();
    }

    public void setCartRemindersEnabled(boolean enabled) {
        editor.putBoolean(KEY_CART_REMINDERS_ENABLED, enabled).apply();
    }

    // ── Session Read ─────────────────────────────────────────────────────────

    public boolean isLoggedIn() {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public String getUid() {
        return prefs.getString(KEY_UID, "");
    }

    public String getEmail() {
        return prefs.getString(KEY_EMAIL, "");
    }

    public String getFullName() {
        return prefs.getString(KEY_FULL_NAME, "");
    }

    public String getRole() {
        return prefs.getString(KEY_ROLE, "");
    }

    public String getPhone() {
        return prefs.getString(KEY_PHONE, "");
    }

    public String getProfileImageUrl() {
        return prefs.getString(KEY_PROFILE_IMG, "");
    }

    public String getFcmToken() {
        return prefs.getString(KEY_FCM_TOKEN, "");
    }

    public boolean isDarkMode() {
        return prefs.getBoolean(KEY_DARK_MODE, false);
    }

    public boolean areCartRemindersEnabled() {
        return prefs.getBoolean(KEY_CART_REMINDERS_ENABLED, false);
    }

    public boolean isBuyer() {
        return "BUYER".equals(getRole());
    }

    public boolean isSeller() {
        return "SELLER".equals(getRole());
    }

    public boolean isAdmin() {
        return "ADMIN".equals(getRole());
    }

    /**
     * Check if we have stored credentials for re-authentication.
     */
    public boolean hasStoredCredentials() {
        return !getEmail().isEmpty() && !getAuthToken().isEmpty();
    }

    // ── Session Clear ────────────────────────────────────────────────────────

    public void clearSession() {
        editor.clear().apply();
    }
}
