package com.hirusha.solemate.repository;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.MutableLiveData;

import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Source;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.hirusha.solemate.api.AuthRestApi;
import com.hirusha.solemate.api.FirestoreRestApi;
import com.hirusha.solemate.api.RestApiClient;
import com.hirusha.solemate.model.User;
import com.hirusha.solemate.utils.Constants;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AuthRepository {

    private static final String TAG = "AuthRepository";

    private static final long SDK_AUTH_TIMEOUT_MS = 10_000;   // 10 s
    private static final long SDK_FETCH_TIMEOUT_MS = 5_000;   //  5 s
    private static final long SDK_BACKGROUND_AUTH_TIMEOUT_MS = 15_000; // 15 s — wait longer for background auth

    private final FirebaseAuth auth;
    private final FirebaseFirestore db;

    private static AuthRepository instance;

    public static AuthRepository getInstance() {
        if (instance == null) instance = new AuthRepository();
        return instance;
    }

    private AuthRepository() {
        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  LOGIN — SDK-first with REST API fallback
    // ═══════════════════════════════════════════════════════════════════════

    public void login(String email, String password,
                      MutableLiveData<User> userLiveData,
                      MutableLiveData<String> errorLiveData,
                      MutableLiveData<Boolean> loadingLiveData) {

        final boolean[] done = {false};
        Handler handler = new Handler(Looper.getMainLooper());

        Runnable sdkTimeout = () -> {
            if (!done[0]) {
                done[0] = true;
                Log.w(TAG, "SDK auth timed out — switching to REST API");
                loginViaRestApi(email, password, userLiveData, errorLiveData, loadingLiveData);
            }
        };
        handler.postDelayed(sdkTimeout, SDK_AUTH_TIMEOUT_MS);

        auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> {
                    if (done[0]) return;
                    done[0] = true;
                    handler.removeCallbacks(sdkTimeout);

                    FirebaseUser fbUser = result.getUser();
                    if (fbUser == null) {
                        loadingLiveData.postValue(false);
                        errorLiveData.postValue("Login failed.");
                        return;
                    }
                    Log.d(TAG, "SDK auth succeeded — Firebase user is set");
                    fetchUserWithFallback(fbUser.getUid(), null,
                            userLiveData, errorLiveData, loadingLiveData);
                })
                .addOnFailureListener(e -> {
                    if (done[0]) return;
                    done[0] = true;
                    handler.removeCallbacks(sdkTimeout);
                    loadingLiveData.postValue(false);
                    errorLiveData.postValue(e.getMessage());
                });
    }

    // ─── REST API login ─────────────────────────────────────────────────

    private void loginViaRestApi(String email, String password,
                                 MutableLiveData<User> userLiveData,
                                 MutableLiveData<String> errorLiveData,
                                 MutableLiveData<Boolean> loadingLiveData) {

        String apiKey = FirebaseApp.getInstance().getOptions().getApiKey();

        RestApiClient.getAuthApi()
                .signInWithPassword(apiKey, new AuthRestApi.SignInRequest(email, password))
                .enqueue(new Callback<AuthRestApi.SignInResponse>() {
                    @Override
                    public void onResponse(@NonNull Call<AuthRestApi.SignInResponse> call,
                                           @NonNull Response<AuthRestApi.SignInResponse> response) {
                        if (!response.isSuccessful() || response.body() == null) {
                            loadingLiveData.postValue(false);
                            errorLiveData.postValue("Login failed. Please check your credentials.");
                            return;
                        }

                        AuthRestApi.SignInResponse body = response.body();
                        Log.d(TAG, "REST auth succeeded for uid=" + body.localId);

                        // CRITICAL: Sign into SDK and WAIT for it before navigating.
                        // This ensures Firestore SDK has an authenticated user.
                        signIntoSdkAndWait(email, password, () -> {
                            // SDK auth done — now fetch user
                            fetchUserViaRestApi(body.localId, body.idToken,
                                    userLiveData, errorLiveData, loadingLiveData);
                        }, () -> {
                            // SDK auth failed — still fetch user via REST, but warn
                            Log.w(TAG, "SDK auth failed after REST login — Firestore queries may fail");
                            fetchUserViaRestApi(body.localId, body.idToken,
                                    userLiveData, errorLiveData, loadingLiveData);
                        });
                    }

                    @Override
                    public void onFailure(@NonNull Call<AuthRestApi.SignInResponse> call,
                                          @NonNull Throwable t) {
                        Log.e(TAG, "REST auth failed", t);
                        loadingLiveData.postValue(false);
                        errorLiveData.postValue(
                                "Unable to log in. Please check your connection and try again.");
                    }
                });
    }

    /**
     * Sign into Firebase SDK and WAIT for completion (with timeout).
     * This is critical — without it, Firestore queries fail because the SDK has no user.
     */
    private void signIntoSdkAndWait(String email, String password,
                                     Runnable onSuccess, Runnable onFailure) {
        final boolean[] resolved = {false};
        Handler handler = new Handler(Looper.getMainLooper());

        Runnable timeout = () -> {
            if (!resolved[0]) {
                resolved[0] = true;
                Log.w(TAG, "SDK background auth timed out after " + SDK_BACKGROUND_AUTH_TIMEOUT_MS + "ms");
                onFailure.run();
            }
        };
        handler.postDelayed(timeout, SDK_BACKGROUND_AUTH_TIMEOUT_MS);

        auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> {
                    if (resolved[0]) return;
                    resolved[0] = true;
                    handler.removeCallbacks(timeout);
                    Log.d(TAG, "SDK background auth completed — Firebase user is now set");
                    onSuccess.run();
                })
                .addOnFailureListener(e -> {
                    if (resolved[0]) return;
                    resolved[0] = true;
                    handler.removeCallbacks(timeout);
                    Log.w(TAG, "SDK background auth failed: " + e.getMessage());
                    onFailure.run();
                });
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  RE-AUTHENTICATE — called from SplashActivity when session exists
    //  but FirebaseAuth.getCurrentUser() is null
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * Re-authenticate using stored credentials.
     * Called when the app restarts and SessionManager says logged in
     * but FirebaseAuth has no current user.
     */
    public void reAuthenticate(String email, String password,
                               MutableLiveData<User> userLiveData,
                               MutableLiveData<String> errorLiveData,
                               MutableLiveData<Boolean> loadingLiveData) {
        Log.d(TAG, "reAuthenticate: trying to restore Firebase session for " + email);
        loadingLiveData.postValue(true);

        auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> {
                    FirebaseUser fbUser = result.getUser();
                    if (fbUser != null) {
                        Log.d(TAG, "reAuthenticate: SDK auth restored for uid=" + fbUser.getUid());
                        fetchUserWithFallback(fbUser.getUid(), null,
                                userLiveData, errorLiveData, loadingLiveData);
                    } else {
                        loadingLiveData.postValue(false);
                        errorLiveData.postValue("Re-authentication failed.");
                    }
                })
                .addOnFailureListener(e -> {
                    Log.w(TAG, "reAuthenticate: SDK failed, trying REST", e);
                    // Fallback to REST
                    loginViaRestApi(email, password, userLiveData, errorLiveData, loadingLiveData);
                });
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  FETCH USER — Firestore SDK → Cache → REST API
    // ═══════════════════════════════════════════════════════════════════════

    public void fetchUser(String uid,
                          MutableLiveData<User> userLiveData,
                          MutableLiveData<String> errorLiveData) {
        fetchUserWithFallback(uid, null, userLiveData, errorLiveData, null);
    }

    private void fetchUserWithFallback(String uid, String idToken,
                                       MutableLiveData<User> userLiveData,
                                       MutableLiveData<String> errorLiveData,
                                       MutableLiveData<Boolean> loadingLiveData) {

        final boolean[] resolved = {false};
        Handler handler = new Handler(Looper.getMainLooper());

        Runnable timeout = () -> {
            if (!resolved[0]) {
                resolved[0] = true;
                Log.w(TAG, "Firestore SDK timed out — trying cache then REST");
                fetchUserFromCacheThenRest(uid, idToken,
                        userLiveData, errorLiveData, loadingLiveData);
            }
        };
        handler.postDelayed(timeout, SDK_FETCH_TIMEOUT_MS);

        db.collection(Constants.COLLECTION_USERS).document(uid)
                .get(Source.SERVER)
                .addOnSuccessListener(snapshot -> {
                    if (resolved[0]) return;
                    resolved[0] = true;
                    handler.removeCallbacks(timeout);
                    handleSnapshot(uid, snapshot, userLiveData, errorLiveData, loadingLiveData);
                })
                .addOnFailureListener(e -> {
                    if (resolved[0]) return;
                    resolved[0] = true;
                    handler.removeCallbacks(timeout);
                    Log.w(TAG, "Firestore SDK failed, trying cache then REST", e);
                    fetchUserFromCacheThenRest(uid, idToken,
                            userLiveData, errorLiveData, loadingLiveData);
                });
    }

    private void fetchUserFromCacheThenRest(String uid, String idToken,
                                            MutableLiveData<User> userLiveData,
                                            MutableLiveData<String> errorLiveData,
                                            MutableLiveData<Boolean> loadingLiveData) {
        db.collection(Constants.COLLECTION_USERS).document(uid)
                .get(Source.CACHE)
                .addOnSuccessListener(snapshot -> {
                    if (snapshot.exists()) {
                        handleSnapshot(uid, snapshot, userLiveData, errorLiveData, loadingLiveData);
                    } else {
                        fetchUserViaRestApiWithToken(uid, idToken,
                                userLiveData, errorLiveData, loadingLiveData);
                    }
                })
                .addOnFailureListener(e -> {
                    Log.w(TAG, "Cache miss, falling back to REST", e);
                    fetchUserViaRestApiWithToken(uid, idToken,
                            userLiveData, errorLiveData, loadingLiveData);
                });
    }

    // ─── REST API user fetch ────────────────────────────────────────────

    private void fetchUserViaRestApi(String uid, String idToken,
                                     MutableLiveData<User> userLiveData,
                                     MutableLiveData<String> errorLiveData,
                                     MutableLiveData<Boolean> loadingLiveData) {
        String projectId = FirebaseApp.getInstance().getOptions().getProjectId();

        RestApiClient.getFirestoreApi()
                .getDocument(projectId, Constants.COLLECTION_USERS, uid,
                        "Bearer " + idToken)
                .enqueue(new Callback<JsonObject>() {
                    @Override
                    public void onResponse(@NonNull Call<JsonObject> call,
                                           @NonNull Response<JsonObject> resp) {
                        if (!resp.isSuccessful() || resp.body() == null) {
                            if (loadingLiveData != null) loadingLiveData.postValue(false);
                            errorLiveData.postValue("User record not found.");
                            return;
                        }
                        User user = parseUserFromRestResponse(uid, resp.body());
                        if (user != null) {
                            if (loadingLiveData != null) loadingLiveData.postValue(false);
                            userLiveData.postValue(user);
                        } else {
                            if (loadingLiveData != null) loadingLiveData.postValue(false);
                            errorLiveData.postValue("User record not found.");
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<JsonObject> call, @NonNull Throwable t) {
                        Log.e(TAG, "REST fetchUser failed", t);
                        if (loadingLiveData != null) loadingLiveData.postValue(false);
                        errorLiveData.postValue(
                                "Unable to reach the server. Please check your connection.");
                    }
                });
    }

    private void fetchUserViaRestApiWithToken(String uid, String idToken,
                                              MutableLiveData<User> userLiveData,
                                              MutableLiveData<String> errorLiveData,
                                              MutableLiveData<Boolean> loadingLiveData) {
        if (idToken != null && !idToken.isEmpty()) {
            fetchUserViaRestApi(uid, idToken, userLiveData, errorLiveData, loadingLiveData);
            return;
        }

        FirebaseUser currentUser = auth.getCurrentUser();
        if (currentUser == null) {
            if (loadingLiveData != null) loadingLiveData.postValue(false);
            errorLiveData.postValue("Unable to reach the server. Please try again.");
            return;
        }

        currentUser.getIdToken(false)
                .addOnSuccessListener(result -> {
                    String token = result.getToken();
                    if (token != null) {
                        fetchUserViaRestApi(uid, token,
                                userLiveData, errorLiveData, loadingLiveData);
                    } else {
                        if (loadingLiveData != null) loadingLiveData.postValue(false);
                        errorLiveData.postValue("Authentication error. Please try again.");
                    }
                })
                .addOnFailureListener(e -> {
                    if (loadingLiveData != null) loadingLiveData.postValue(false);
                    errorLiveData.postValue("Unable to reach the server. Please try again.");
                });
    }

    // ─── Parse Firestore REST response into User ────────────────────────

    private User parseUserFromRestResponse(String uid, JsonObject doc) {
        try {
            JsonObject fields = doc.getAsJsonObject("fields");
            if (fields == null) return null;

            User user = new User();
            user.setUid(uid);
            user.setFullName(getStringField(fields, "fullName"));
            user.setEmail(getStringField(fields, "email"));
            user.setPhoneNumber(getStringField(fields, "phoneNumber"));
            user.setProfileImageUrl(getStringField(fields, "profileImageUrl"));
            user.setRole(getStringField(fields, "role"));
            user.setActive(getBoolField(fields, "isActive", true));
            user.setEmailVerified(getBoolField(fields, "isEmailVerified", false));

            return user;
        } catch (Exception e) {
            Log.e(TAG, "Failed to parse REST user response", e);
            return null;
        }
    }

    private String getStringField(JsonObject fields, String key) {
        JsonElement el = fields.get(key);
        if (el != null && el.isJsonObject()) {
            JsonElement sv = el.getAsJsonObject().get("stringValue");
            return sv != null ? sv.getAsString() : "";
        }
        return "";
    }

    private boolean getBoolField(JsonObject fields, String key, boolean defaultVal) {
        JsonElement el = fields.get(key);
        if (el != null && el.isJsonObject()) {
            JsonElement bv = el.getAsJsonObject().get("booleanValue");
            return bv != null ? bv.getAsBoolean() : defaultVal;
        }
        return defaultVal;
    }

    private void handleSnapshot(String uid, DocumentSnapshot snapshot,
                                MutableLiveData<User> userLiveData,
                                MutableLiveData<String> errorLiveData,
                                MutableLiveData<Boolean> loadingLiveData) {
        if (snapshot.exists()) {
            User user = snapshot.toObject(User.class);
            if (user != null) {
                user.setUid(uid);
                if (loadingLiveData != null) loadingLiveData.postValue(false);
                userLiveData.postValue(user);
            } else {
                if (loadingLiveData != null) loadingLiveData.postValue(false);
                errorLiveData.postValue("User record not found.");
            }
        } else {
            if (loadingLiveData != null) loadingLiveData.postValue(false);
            errorLiveData.postValue("User record not found.");
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  REGISTER
    // ═══════════════════════════════════════════════════════════════════════

    public void register(String email, String password, String fullName,
                         String phone, String role,
                         MutableLiveData<User> userLiveData,
                         MutableLiveData<String> errorLiveData,
                         MutableLiveData<Boolean> loadingLiveData) {

        auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> {
                    FirebaseUser firebaseUser = result.getUser();
                    if (firebaseUser == null) {
                        errorLiveData.postValue("Registration failed. Please try again.");
                        loadingLiveData.postValue(false);
                        return;
                    }
                    String uid = firebaseUser.getUid();
                    User user = new User(uid, fullName, email, phone, role);

                    db.collection(Constants.COLLECTION_USERS)
                            .document(uid)
                            .set(user)
                            .addOnSuccessListener(v -> {
                                loadingLiveData.postValue(false);
                                userLiveData.postValue(user);
                            })
                            .addOnFailureListener(e -> {
                                loadingLiveData.postValue(false);
                                errorLiveData.postValue(e.getMessage());
                            });
                })
                .addOnFailureListener(e -> {
                    loadingLiveData.postValue(false);
                    errorLiveData.postValue(e.getMessage());
                });
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  PROFILE UPDATE / RESET / SIGN OUT
    // ═══════════════════════════════════════════════════════════════════════

    public void updateProfile(String uid, String fullName, String phone,
                              String profileImageUrl,
                              MutableLiveData<Boolean> successLiveData,
                              MutableLiveData<String> errorLiveData) {

        com.google.firebase.firestore.DocumentReference ref =
                db.collection(Constants.COLLECTION_USERS).document(uid);

        java.util.Map<String, Object> updates = new java.util.HashMap<>();
        updates.put("fullName", fullName);
        updates.put("phoneNumber", phone);
        updates.put("profileImageUrl", profileImageUrl);

        ref.update(updates)
                .addOnSuccessListener(v -> successLiveData.postValue(true))
                .addOnFailureListener(e -> errorLiveData.postValue(e.getMessage()));
    }

    public void sendPasswordReset(String email,
                                  MutableLiveData<Boolean> successLiveData,
                                  MutableLiveData<String> errorLiveData) {
        auth.sendPasswordResetEmail(email)
                .addOnSuccessListener(v -> successLiveData.postValue(true))
                .addOnFailureListener(e -> errorLiveData.postValue(e.getMessage()));
    }

    public void signOut() {
        // Detach listeners before auth is cleared so permission failures do not
        // surface during the transition to the login screen.
        ProductRepository.getInstance().detachAllListeners();
        SellerRepository.getInstance().detachAllListeners();
        OrderRepository.getInstance().detachAllListeners();
        WishlistRepository.getInstance().detachAllListeners();
        auth.signOut();
    }

    public FirebaseUser getCurrentUser() {
        return auth.getCurrentUser();
    }
}
