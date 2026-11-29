package com.hirusha.solemate.activity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.ImageView;

import com.bumptech.glide.Glide;
import com.hirusha.solemate.databinding.ActivitySplashBinding;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.MutableLiveData;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.hirusha.solemate.R;
import com.hirusha.solemate.model.User;
import com.hirusha.solemate.repository.AuthRepository;
import com.hirusha.solemate.utils.SessionManager;

public class SplashActivity extends AppCompatActivity {

    private static final String TAG = "SplashActivity";
    private ActivitySplashBinding binding;

    private static final long SPLASH_DELAY = 2000L;
    private static final long RE_AUTH_TIMEOUT = 15_000L; // 15s max wait for re-auth

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySplashBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        new Handler(Looper.getMainLooper()).postDelayed(this::navigate, SPLASH_DELAY);

        ImageView imageView = findViewById(R.id.splashLogo);

        Glide.with(this)
                .asBitmap()
                .load(R.drawable.ic_shoe)
                .override(200)
                .into(imageView);
    }

    private void navigate() {
        SessionManager session = SessionManager.getInstance(this);
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();

        Log.d(TAG, "navigate: isLoggedIn=" + session.isLoggedIn()
                + " firebaseUser=" + (currentUser != null ? currentUser.getUid() : "null")
                + " hasStoredCreds=" + session.hasStoredCredentials());

        if (!session.isLoggedIn()) {
            // Not logged in at all — go to onboarding or login
            goToLoginOrOnboarding(session);
            return;
        }

        if (currentUser != null) {
            // Firebase SDK has the user — everything is fine
            Log.d(TAG, "Firebase user exists — routing by role");
            routeByRole(session.getRole());
            return;
        }

        // Session says logged in, but Firebase SDK has no user.
        // This is the problem case — need to re-authenticate.
        if (session.hasStoredCredentials()) {
            Log.d(TAG, "Attempting re-authentication with stored credentials...");
            reAuthenticateAndNavigate(session);
        } else {
            Log.w(TAG, "No stored credentials — sending to login");
            goToLogin();
        }
    }

    /**
     * Re-authenticate using stored email + password.
     * This restores the Firebase SDK session so Firestore queries work.
     */
    private void reAuthenticateAndNavigate(SessionManager session) {
        String email = session.getEmail();
        String password = session.getAuthToken();

        MutableLiveData<User> userLiveData = new MutableLiveData<>();
        MutableLiveData<String> errorLiveData = new MutableLiveData<>();
        MutableLiveData<Boolean> loadingLiveData = new MutableLiveData<>();

        // Safety timeout — don't get stuck on splash forever
        Handler handler = new Handler(Looper.getMainLooper());
        final boolean[] navigated = {false};

        Runnable timeout = () -> {
            if (!navigated[0]) {
                navigated[0] = true;
                Log.w(TAG, "Re-auth timeout — navigating with session role anyway");
                // Navigate anyway using stored role — data may not load but at least
                // the user isn't stuck on splash
                routeByRole(session.getRole());
            }
        };
        handler.postDelayed(timeout, RE_AUTH_TIMEOUT);

        // Listen for success
        userLiveData.observe(this, user -> {
            if (user != null && !navigated[0]) {
                navigated[0] = true;
                handler.removeCallbacks(timeout);
                Log.d(TAG, "Re-auth success — Firebase session restored for " + user.getEmail());

                // Update session in case role changed
                session.saveSession(user.getUid(), user.getEmail(),
                        user.getFullName(), user.getRole(), user.getPhoneNumber(),
                        user.getProfileImageUrl());
                routeByRole(user.getRole());
            }
        });

        // Listen for error
        errorLiveData.observe(this, error -> {
            if (!navigated[0]) {
                navigated[0] = true;
                handler.removeCallbacks(timeout);
                Log.e(TAG, "Re-auth failed: " + error + " — clearing session, going to login");
                session.clearSession();
                goToLogin();
            }
        });

        AuthRepository.getInstance().reAuthenticate(email, password,
                userLiveData, errorLiveData, loadingLiveData);
    }

    private void goToLoginOrOnboarding(SessionManager session) {
        boolean onboardingShown = getSharedPreferences("solemate_prefs", MODE_PRIVATE)
                .getBoolean("onboarding_shown", false);
        if (!onboardingShown) {
            startActivity(new Intent(this, OnboardingActivity.class));
        } else {
            startActivity(new Intent(this, LoginActivity.class));
        }
        finish();
    }

    private void goToLogin() {
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }

    private void routeByRole(String role) {
        Intent intent;
        switch (role != null ? role : "") {
            case "SELLER":
                intent = new Intent(this, SellerMainActivity.class);
                break;
            case "ADMIN":
                intent = new Intent(this, AdminMainActivity.class);
                break;
            default:
                intent = new Intent(this, MainActivity.class);
                break;
        }
        startActivity(intent);
        finish();
    }
}
