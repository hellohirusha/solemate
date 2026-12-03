package com.hirusha.solemate.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import com.hirusha.solemate.databinding.ActivityLoginBinding;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.hirusha.solemate.R;
import com.hirusha.solemate.model.User;
import com.hirusha.solemate.utils.SessionManager;
import com.hirusha.solemate.utils.FcmTokenSyncer;
import com.hirusha.solemate.utils.ValidationUtils;
import com.hirusha.solemate.viewmodel.AuthViewModel;

public class LoginActivity extends BaseActivity {

    private ActivityLoginBinding binding;

    private AuthViewModel authViewModel;
    private SessionManager session;

    // Store temporarily so we can save after successful login
    private String pendingPassword = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);
        session = SessionManager.getInstance(this);

        observeViewModel();
        setupListeners();
    }

    private void setupListeners() {
        binding.btnSignIn.setOnClickListener(v -> attemptLogin());

        binding.tvRegister.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
        });

        binding.tvForgotPassword.setOnClickListener(v -> {
            String email = binding.etEmail.getText() != null ? binding.etEmail.getText().toString().trim() : "";
            if (!ValidationUtils.isValidEmail(email)) {
                binding.tilEmail.setError(getString(R.string.error_invalid_email));
                return;
            }
            authViewModel.sendPasswordReset(email);
        });
    }

    private void attemptLogin() {
        binding.tilEmail.setError(null);
        binding.tilPassword.setError(null);

        String email = binding.etEmail.getText() != null ? binding.etEmail.getText().toString().trim() : "";
        String password = binding.etPassword.getText() != null ? binding.etPassword.getText().toString().trim() : "";

        boolean valid = true;
        if (!ValidationUtils.isValidEmail(email)) {
            binding.tilEmail.setError(getString(R.string.error_invalid_email));
            valid = false;
        }
        if (!ValidationUtils.isValidPassword(password)) {
            binding.tilPassword.setError(getString(R.string.error_invalid_password));
            valid = false;
        }
        if (!valid) return;

        // Store password temporarily — will be saved to session after successful login
        pendingPassword = password;
        authViewModel.login(email, password);
    }

    private void observeViewModel() {
        authViewModel.loadingLiveData.observe(this, loading -> {
            binding.progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
            binding.btnSignIn.setEnabled(!loading);
        });

        authViewModel.userLiveData.observe(this, this::onLoginSuccess);

        authViewModel.errorLiveData.observe(this, error ->
                Toast.makeText(this, error, Toast.LENGTH_LONG).show());

        authViewModel.successLiveData.observe(this, success -> {
            if (Boolean.TRUE.equals(success)) {
                Toast.makeText(this, R.string.password_reset_sent, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void onLoginSuccess(User user) {
        if (user == null) return;

        // Save session with all details
        session.saveSession(user.getUid(), user.getEmail(),
                user.getFullName(), user.getRole(), user.getPhoneNumber(),
                user.getProfileImageUrl());
        FcmTokenSyncer.syncCurrentUser(this);

        // CRITICAL: Store auth token so the app can re-authenticate on cold restart
        // when Firebase SDK loses its auth state (common on some devices/networks)
        if (!pendingPassword.isEmpty()) {
            session.saveAuthToken(pendingPassword);
            pendingPassword = "";
        }

        Intent intent;
        switch (user.getRole()) {
            case User.ROLE_SELLER:
                intent = new Intent(this, SellerMainActivity.class);
                break;
            case User.ROLE_ADMIN:
                intent = new Intent(this, AdminMainActivity.class);
                break;
            default:
                intent = new Intent(this, MainActivity.class);
                break;
        }
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
