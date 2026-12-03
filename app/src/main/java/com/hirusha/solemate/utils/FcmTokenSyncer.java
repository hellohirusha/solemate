package com.hirusha.solemate.utils;

import android.content.Context;
import android.util.Log;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;
import com.google.firebase.messaging.FirebaseMessaging;

import java.util.Collections;

/** Keeps the signed-in user's current device token available to the push sender. */
public final class FcmTokenSyncer {

    private static final String TAG = "FcmTokenSyncer";

    private FcmTokenSyncer() { }

    public static void syncCurrentUser(Context context) {
        Context appContext = context.getApplicationContext();
        SessionManager session = SessionManager.getInstance(appContext);
        String userId = session.getUid();
        if (userId.isEmpty()) return;

        String savedToken = session.getFcmToken();
        if (!savedToken.isEmpty()) {
            saveAndSync(appContext, userId, savedToken);
            return;
        }

        FirebaseMessaging.getInstance().getToken()
                .addOnSuccessListener(token -> saveAndSync(appContext, userId, token))
                .addOnFailureListener(error -> Log.w(TAG, "Unable to retrieve the FCM token", error));
    }

    public static void saveAndSync(Context context, String userId, String token) {
        if (userId == null || userId.isEmpty() || token == null || token.isEmpty()) return;

        SessionManager.getInstance(context).saveFcmToken(token);
        FirebaseFirestore.getInstance()
                .collection(Constants.COLLECTION_USERS)
                .document(userId)
                .set(Collections.singletonMap("fcmToken", token), SetOptions.merge())
                .addOnFailureListener(error -> Log.w(TAG, "Unable to sync the FCM token", error));
    }
}
