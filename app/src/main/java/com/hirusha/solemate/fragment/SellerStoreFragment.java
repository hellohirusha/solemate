package com.hirusha.solemate.fragment;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.*;
import android.widget.*;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.hirusha.solemate.R;
import com.hirusha.solemate.activity.LoginActivity;
import com.hirusha.solemate.activity.StoreLocationPickerActivity;
import com.hirusha.solemate.model.Seller;
import com.hirusha.solemate.utils.*;
import com.hirusha.solemate.viewmodel.SellerViewModel;
import com.hirusha.solemate.databinding.FragmentSellerStoreBinding;

import java.util.HashMap;
import java.util.Map;

public class SellerStoreFragment extends Fragment {

    private static final String TAG = "SellerStoreFragment";
    private FragmentSellerStoreBinding binding;
    private SellerViewModel sellerViewModel;
    private SessionManager session;
    private Seller currentSeller;
    private Uri selectedBannerUri;

    private static final int LOCATION_PICKER_REQUEST = 2001;

    private final ActivityResultLauncher<Intent> bannerPickerLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == android.app.Activity.RESULT_OK && result.getData() != null) {
                    Uri uri = result.getData().getData();
                    if (uri != null) {
                        selectedBannerUri = uri;
                        binding.ivStoreBanner.setImageURI(uri);
                    }
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentSellerStoreBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        session = SessionManager.getInstance(requireContext());
        sellerViewModel = new ViewModelProvider(this).get(SellerViewModel.class);

        sellerViewModel.sellerLiveData.observe(getViewLifecycleOwner(), seller -> {
            if (seller == null) return;
            currentSeller = seller;
            bindSellerInfo(seller);
        });

        sellerViewModel.successLiveData.observe(getViewLifecycleOwner(), ok -> {
            if (Boolean.TRUE.equals(ok)) {
                ToastUtils.show(requireContext(), "Store info updated!");
                sellerViewModel.loadSeller(session.getUid());
            }
        });

        sellerViewModel.errorLiveData.observe(getViewLifecycleOwner(), error -> {
            if (session.isLoggedIn()) {
                ToastUtils.show(requireContext(), error);
            }
        });

        sellerViewModel.loadSeller(session.getUid());

        binding.btnSaveStore.setOnClickListener(v -> saveStoreInfo());

        binding.btnChangeBanner.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            bannerPickerLauncher.launch(intent);
        });

        binding.btnSetLocation.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), StoreLocationPickerActivity.class);
            if (currentSeller != null && currentSeller.hasLocation()) {
                intent.putExtra("latitude", currentSeller.getStoreLatitude());
                intent.putExtra("longitude", currentSeller.getStoreLongitude());
            }
            startActivityForResult(intent, LOCATION_PICKER_REQUEST);
        });

        binding.btnLogout.setOnClickListener(v -> {
            com.hirusha.solemate.repository.AuthRepository.getInstance().signOut();
            session.clearSession();
            Intent intent = new Intent(requireContext(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }

    private void bindSellerInfo(Seller seller) {
        binding.tvStoreName.setText(seller.getStoreName());
        binding.etStoreName.setText(seller.getStoreName());
        binding.etStoreDescription.setText(seller.getStoreDescription());
        binding.etStoreAddress.setText(seller.getStoreAddress());
        binding.etPhoneNumber.setText(seller.getPhoneNumber());
        binding.etBankName.setText(seller.getBankName());
        binding.etBankBranch.setText(seller.getBankBranch());
        binding.etBankAccountName.setText(seller.getBankAccountName());
        binding.etBankAccountNumber.setText(seller.getBankAccountNumber());

        // Load banner image
        if (seller.getStoreBannerUrl() != null && !seller.getStoreBannerUrl().isEmpty()) {
            ImageUtils.loadImage(requireContext(), seller.getStoreBannerUrl(), binding.ivStoreBanner);
        }

        // Status badge
        String statusText = seller.getApprovalStatus();
        binding.tvStatus.setText(statusText);
        if (seller.isApproved()) {
            binding.tvStatus.setTextColor(requireContext().getColor(R.color.colorSuccess));
        } else if (seller.isPending()) {
            binding.tvStatus.setTextColor(requireContext().getColor(R.color.colorWarning));
        } else {
            binding.tvStatus.setTextColor(requireContext().getColor(R.color.colorError));
        }

        // Location status
        if (seller.hasLocation()) {
            String locationText = "";
            if (seller.getStoreCity() != null && !seller.getStoreCity().isEmpty()) {
                locationText = seller.getStoreCity();
                if (seller.getStoreDistrict() != null && !seller.getStoreDistrict().isEmpty()) {
                    locationText += ", " + seller.getStoreDistrict();
                }
            } else {
                locationText = String.format("%.4f, %.4f",
                        seller.getStoreLatitude(), seller.getStoreLongitude());
            }
            binding.tvLocationStatus.setText("Location: " + locationText);
            binding.tvLocationStatus.setTextColor(requireContext().getColor(R.color.colorSuccess));
        } else {
            binding.tvLocationStatus.setText("Location not set");
            binding.tvLocationStatus.setTextColor(requireContext().getColor(R.color.colorWarning));
        }

        // Stats
        binding.tvRating.setText(FormatUtils.formatRating(seller.getRating()));
        binding.tvProducts.setText(String.valueOf(seller.getTotalProducts()));
        binding.tvRevenue.setText(FormatUtils.formatPriceShort(seller.getTotalRevenue()));
    }

    private void saveStoreInfo() {
        binding.btnSaveStore.setEnabled(false);

        if (selectedBannerUri != null) {
            uploadBannerThenSave();
        } else {
            doSave(currentSeller != null ? currentSeller.getStoreBannerUrl() : "");
        }
    }

    private void uploadBannerThenSave() {
        byte[] data = ImageUtils.compressImage(requireContext(), selectedBannerUri);
        if (data == null) {
            binding.btnSaveStore.setEnabled(true);
            ToastUtils.show(requireContext(), "Failed to process image");
            return;
        }

        String fileName = "banner_" + session.getUid() + ".jpg";
        StorageReference ref = FirebaseStorage.getInstance().getReference()
                .child(Constants.STORAGE_STORES + session.getUid() + "/" + fileName);

        ref.putBytes(data)
                .continueWithTask(task -> {
                    if (!task.isSuccessful() && task.getException() != null)
                        throw task.getException();
                    return ref.getDownloadUrl();
                })
                .addOnSuccessListener(uri -> {
                    Log.d(TAG, "Banner uploaded: " + uri);
                    doSave(uri.toString());
                })
                .addOnFailureListener(e -> {
                    binding.btnSaveStore.setEnabled(true);
                    Log.e(TAG, "Banner upload failed", e);
                    ToastUtils.show(requireContext(), "Banner upload failed");
                });
    }

    private void doSave(String bannerUrl) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("sellerId", session.getUid());
        updates.put("storeName", getEditText(binding.etStoreName));
        updates.put("storeDescription", getEditText(binding.etStoreDescription));
        updates.put("storeAddress", getEditText(binding.etStoreAddress));
        updates.put("phoneNumber", getEditText(binding.etPhoneNumber));
        updates.put("bankName", getEditText(binding.etBankName));
        updates.put("bankBranch", getEditText(binding.etBankBranch));
        updates.put("bankAccountName", getEditText(binding.etBankAccountName));
        updates.put("bankAccountNumber", getEditText(binding.etBankAccountNumber));
        if (bannerUrl != null && !bannerUrl.isEmpty()) {
            updates.put("storeBannerUrl", bannerUrl);
        }

        sellerViewModel.updateStoreInfo(session.getUid(), updates);
        binding.btnSaveStore.setEnabled(true);
        selectedBannerUri = null;
    }

    private String getEditText(TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == LOCATION_PICKER_REQUEST && resultCode == android.app.Activity.RESULT_OK) {
            sellerViewModel.loadSeller(session.getUid());
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
