package com.hirusha.solemate.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import com.hirusha.solemate.databinding.ActivityRegisterBinding;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.hirusha.solemate.R;
import com.hirusha.solemate.model.User;
import com.hirusha.solemate.utils.SessionManager;
import com.hirusha.solemate.utils.ValidationUtils;
import com.hirusha.solemate.viewmodel.AuthViewModel;

public class RegisterActivity extends BaseActivity {

    private ActivityRegisterBinding binding;

    private AuthViewModel authViewModel;
    private SessionManager session;
    private String selectedRole = User.ROLE_BUYER;
    private String pendingPassword = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);
        session = SessionManager.getInstance(this);

        observeViewModel();
        setupListeners();
    }

    private void setupListeners() {
        binding.toggleRole.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                selectedRole = (checkedId == R.id.btnBuyer)
                        ? User.ROLE_BUYER : User.ROLE_SELLER;
            }
        });
        binding.toggleRole.check(R.id.btnBuyer);

        binding.btnCreateAccount.setOnClickListener(v -> attemptRegister());
        binding.tvSignIn.setOnClickListener(v -> finish());
    }

    private void attemptRegister() {
        clearErrors();

        String fullName = getText(binding.etFullName);
        String email = getText(binding.etEmail);
        String phone = getText(binding.etPhone);
        String password = getText(binding.etPassword);
        String confirmPassword = getText(binding.etConfirmPassword);

        boolean valid = true;
        if (!ValidationUtils.isNotEmpty(fullName)) {
            binding.tilFullName.setError(getString(R.string.error_field_required));
            valid = false;
        }
        if (!ValidationUtils.isValidEmail(email)) {
            binding.tilEmail.setError(getString(R.string.error_invalid_email));
            valid = false;
        }
        if (!ValidationUtils.isValidPhone(phone)) {
            binding.tilPhone.setError(getString(R.string.error_invalid_phone));
            valid = false;
        }
        if (!ValidationUtils.isValidPassword(password)) {
            binding.tilPassword.setError(getString(R.string.error_invalid_password));
            valid = false;
        }
        if (!ValidationUtils.isNotEmpty(confirmPassword)) {
            binding.tilConfirmPassword.setError(getString(R.string.error_field_required));
            valid = false;
        } else if (!ValidationUtils.isPasswordsMatch(password, confirmPassword)) {
            binding.tilConfirmPassword.setError(getString(R.string.error_password_mismatch));
            valid = false;
        }
        if (!valid) return;

        pendingPassword = password;
        authViewModel.register(email, password, fullName, phone, selectedRole);
    }

    private void observeViewModel() {
        authViewModel.loadingLiveData.observe(this, loading -> {
            binding.progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
            binding.btnCreateAccount.setEnabled(!loading);
        });

        authViewModel.userLiveData.observe(this, user -> {
            if (user == null) return;
            session.saveSession(user.getUid(), user.getEmail(),
                    user.getFullName(), user.getRole(), user.getPhoneNumber(),
                    user.getProfileImageUrl());

            // Store credentials for re-authentication
            if (!pendingPassword.isEmpty()) {
                session.saveAuthToken(pendingPassword);
                pendingPassword = "";
            }

            Intent intent;
            if (User.ROLE_SELLER.equals(user.getRole())) {
                intent = new Intent(this, SellerMainActivity.class);
            } else {
                intent = new Intent(this, MainActivity.class);
            }
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        authViewModel.errorLiveData.observe(this, error ->
                Toast.makeText(this, error, Toast.LENGTH_LONG).show());
    }

    private String getText(com.google.android.material.textfield.TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }

    private void clearErrors() {
        binding.tilFullName.setError(null);
        binding.tilEmail.setError(null);
        binding.tilPhone.setError(null);
        binding.tilPassword.setError(null);
        binding.tilConfirmPassword.setError(null);
    }
}
