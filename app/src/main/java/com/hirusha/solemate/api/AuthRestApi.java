package com.hirusha.solemate.api;

import com.google.gson.annotations.SerializedName;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;
import retrofit2.http.Query;

/**
 * Firebase Auth REST API.
 * Uses plain HTTPS — works reliably on networks where the Firebase SDK
 * (which uses gRPC / HTTP2 long-polling) is blocked or throttled.
 * <p>
 * Docs: https://firebase.google.com/docs/reference/rest/auth
 */
public interface AuthRestApi {

    @POST("v1/accounts:signInWithPassword")
    Call<SignInResponse> signInWithPassword(
            @Query("key") String apiKey,
            @Body SignInRequest request
    );

    /**
     * Request body for email/password sign-in.
     */
    class SignInRequest {
        @SerializedName("email")
        public String email;

        @SerializedName("password")
        public String password;

        @SerializedName("returnSecureToken")
        public boolean returnSecureToken = true;

        public SignInRequest(String email, String password) {
            this.email = email;
            this.password = password;
        }
    }

    /**
     * Response from email/password sign-in.
     */
    class SignInResponse {
        @SerializedName("localId")
        public String localId;          // This is the UID

        @SerializedName("email")
        public String email;

        @SerializedName("idToken")
        public String idToken;          // Firebase ID token

        @SerializedName("refreshToken")
        public String refreshToken;

        @SerializedName("expiresIn")
        public String expiresIn;
    }
}