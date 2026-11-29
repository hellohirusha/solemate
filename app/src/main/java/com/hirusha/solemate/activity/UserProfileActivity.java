package com.hirusha.solemate.activity;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.lifecycle.ViewModelProvider;

import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.hirusha.solemate.R;
import com.hirusha.solemate.databinding.ActivityUserProfileBinding;
import com.hirusha.solemate.utils.Constants;
import com.hirusha.solemate.utils.ImageUtils;
import com.hirusha.solemate.utils.SessionManager;
import com.hirusha.solemate.utils.ToastUtils;
import com.hirusha.solemate.viewmodel.AuthViewModel;

public class UserProfileActivity extends BaseActivity {

    private static final String TAG = "UserProfileActivity";
    private ActivityUserProfileBinding binding;
    private AuthViewModel authViewModel;
    private SessionManager session;
    private Uri selectedImageUri;
    private String pendingFullName;
    private String pendingProfileImageUrl;

    private final ActivityResultLauncher<Intent> imagePickerLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri uri = result.getData().getData();
                    if (uri != null) {
                        selectedImageUri = uri;
                        binding.ivProfile.setImageURI(uri);
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityUserProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);
        session = SessionManager.getInstance(this);

        binding.etFullName.setText(session.getFullName());
        binding.etEmail.setText(session.getEmail());
        binding.etPhone.setText(session.getPhone());
        binding.etEmail.setEnabled(false);

        // Load existing profile image
        String profileUrl = session.getProfileImageUrl();
        if (profileUrl != null && !profileUrl.isEmpty()) {
            ImageUtils.loadCircleImage(this, profileUrl, binding.ivProfile);
        }

        binding.btnBack.setOnClickListener(v -> finish());

        binding.btnChangePhoto.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            imagePickerLauncher.launch(intent);
        });

        binding.btnSave.setOnClickListener(v -> saveProfile());

        authViewModel.successLiveData.observe(this, ok -> {
            binding.progressBar.setVisibility(View.GONE);
            binding.btnSave.setEnabled(true);
            if (Boolean.TRUE.equals(ok)) {
                session.updateFullName(pendingFullName);
                session.updateProfileImage(pendingProfileImageUrl != null
                        ? pendingProfileImageUrl : "");
                ToastUtils.show(this, getString(R.string.profile_updated));
                setResult(RESULT_OK);
                finish();
            }
        });

        authViewModel.errorLiveData.observe(this, error -> {
            binding.progressBar.setVisibility(View.GONE);
            binding.btnSave.setEnabled(true);
            ToastUtils.show(this, error);
        });
    }

    private void saveProfile() {
        String fullName = binding.etFullName.getText() != null
                ? binding.etFullName.getText().toString().trim() : "";
        String phone = binding.etPhone.getText() != null
                ? binding.etPhone.getText().toString().trim() : "";

        if (fullName.isEmpty()) {
            ToastUtils.show(this, "Name is required");
            return;
        }

        binding.progressBar.setVisibility(View.VISIBLE);
        binding.btnSave.setEnabled(false);

        if (selectedImageUri != null) {
            uploadImageThenSave(fullName, phone);
        } else {
            // Save with existing image URL
            doSave(fullName, phone, session.getProfileImageUrl());
        }
    }

    private void uploadImageThenSave(String fullName, String phone) {
        byte[] data = ImageUtils.compressImage(this, selectedImageUri);
        if (data == null) {
            ToastUtils.show(this, "Failed to process image");
            binding.progressBar.setVisibility(View.GONE);
            binding.btnSave.setEnabled(true);
            return;
        }

        // Use a versioned path so image loaders cannot reuse a cached old photo.
        String fileName = "profile_" + session.getUid() + "_"
                + System.currentTimeMillis() + ".jpg";
        StorageReference ref = FirebaseStorage.getInstance().getReference()
                .child(Constants.STORAGE_PROFILES + session.getUid() + "/" + fileName);

        ref.putBytes(data)
                .continueWithTask(task -> {
                    if (!task.isSuccessful() && task.getException() != null)
                        throw task.getException();
                    return ref.getDownloadUrl();
                })
                .addOnSuccessListener(uri -> {
                    Log.d(TAG, "Profile image uploaded: " + uri);
                    doSave(fullName, phone, uri.toString());
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Image upload failed", e);
                    binding.progressBar.setVisibility(View.GONE);
                    binding.btnSave.setEnabled(true);
                    ToastUtils.show(this, "Image upload failed: " + e.getMessage());
                });
    }

    private void doSave(String fullName, String phone, String imageUrl) {
        pendingFullName = fullName;
        pendingProfileImageUrl = imageUrl;
        authViewModel.updateProfile(session.getUid(), fullName, phone,
                imageUrl != null ? imageUrl : "");
    }
}
