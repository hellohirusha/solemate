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

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.hirusha.solemate.R;
import com.hirusha.solemate.activity.LoginActivity;
import com.hirusha.solemate.databinding.FragmentAdminDashboardBinding;
import com.hirusha.solemate.model.Product;
import com.hirusha.solemate.utils.*;
import com.hirusha.solemate.viewmodel.*;

import java.util.HashMap;
import java.util.Map;

public class AdminDashboardFragment extends Fragment {

    private static final String TAG = "AdminDashboard";
    private FragmentAdminDashboardBinding binding;
    private OrderViewModel orderViewModel;
    private SellerViewModel sellerViewModel;
    private ProductViewModel productViewModel;
    private ListenerRegistration bannerListener;

    private final ActivityResultLauncher<Intent> bannerPickerLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == android.app.Activity.RESULT_OK
                        && result.getData() != null && result.getData().getData() != null) {
                    uploadBannerImage(result.getData().getData());
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAdminDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        orderViewModel = new ViewModelProvider(this).get(OrderViewModel.class);
        sellerViewModel = new ViewModelProvider(this).get(SellerViewModel.class);
        productViewModel = new ViewModelProvider(this).get(ProductViewModel.class);

        orderViewModel.ordersLiveData.observe(getViewLifecycleOwner(), orders -> {
            if (orders == null) return;
            double revenue = 0;
            for (var o : orders) revenue += o.getTotal();
            binding.tvTotalRevenue.setText(FormatUtils.formatPriceShort(revenue));
            binding.tvTotalOrders.setText(String.valueOf(orders.size()));
        });

        sellerViewModel.sellersLiveData.observe(getViewLifecycleOwner(), sellers -> {
            if (sellers == null) return;
            long active = sellers.stream()
                    .filter(s -> s.isActive() || s.isApproved())
                    .count();
            long pending = sellers.stream().filter(s -> s.isPending()).count();
            binding.tvActiveSellers.setText(String.valueOf(active));
            binding.tvPendingSellers.setText(String.valueOf(pending));
        });

        productViewModel.productsLiveData.observe(getViewLifecycleOwner(), products -> {
            if (products == null) return;
            binding.tvPendingProducts.setText(String.valueOf(products.size()));
        });

        orderViewModel.loadAllOrders();
        sellerViewModel.loadAllSellers();
        productViewModel.loadPendingProducts();

        // Banner management
        binding.btnAddBanner.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            bannerPickerLauncher.launch(intent);
        });
        loadBannerList();

        binding.btnLogout.setOnClickListener(v -> {
            if (bannerListener != null) {
                bannerListener.remove();
                bannerListener = null;
            }
            com.hirusha.solemate.repository.AuthRepository.getInstance().signOut();
            SessionManager.getInstance(requireContext()).clearSession();
            Intent intent = new Intent(requireContext(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }

    private void uploadBannerImage(Uri imageUri) {
        binding.btnAddBanner.setEnabled(false);
        binding.btnAddBanner.setText("Uploading...");

        byte[] data = ImageUtils.compressImage(requireContext(), imageUri);
        if (data == null) {
            binding.btnAddBanner.setEnabled(true);
            binding.btnAddBanner.setText("+ Upload New Banner");
            ToastUtils.show(requireContext(), "Failed to process image");
            return;
        }

        String fileName = "banner_" + System.currentTimeMillis() + ".jpg";
        StorageReference ref = FirebaseStorage.getInstance().getReference()
                .child("banners/" + fileName);

        ref.putBytes(data)
                .continueWithTask(task -> {
                    if (!task.isSuccessful() && task.getException() != null)
                        throw task.getException();
                    return ref.getDownloadUrl();
                })
                .addOnSuccessListener(uri -> {
                    saveBannerToFirestore(uri.toString());
                })
                .addOnFailureListener(e -> {
                    binding.btnAddBanner.setEnabled(true);
                    binding.btnAddBanner.setText("+ Upload New Banner");
                    Log.e(TAG, "Banner upload failed", e);
                    ToastUtils.show(requireContext(), "Upload failed");
                });
    }

    private void saveBannerToFirestore(String imageUrl) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        DocumentReference ref = db.collection("banners").document();

        Map<String, Object> banner = new HashMap<>();
        banner.put("bannerId", ref.getId());
        banner.put("imageUrl", imageUrl);
        banner.put("active", true);
        banner.put("createdAt", com.google.firebase.firestore.FieldValue.serverTimestamp());

        ref.set(banner)
                .addOnSuccessListener(v -> {
                    binding.btnAddBanner.setEnabled(true);
                    binding.btnAddBanner.setText("+ Upload New Banner");
                    ToastUtils.show(requireContext(), "Banner added!");
                })
                .addOnFailureListener(e -> {
                    binding.btnAddBanner.setEnabled(true);
                    binding.btnAddBanner.setText("+ Upload New Banner");
                    ToastUtils.show(requireContext(), "Failed to save banner");
                });
    }

    private void loadBannerList() {
        if (bannerListener != null) bannerListener.remove();
        bannerListener = FirebaseFirestore.getInstance()
                .collection("banners")
                .addSnapshotListener((snap, e) -> {
                    if (binding == null || e != null || snap == null) return;
                    binding.layoutBannerList.removeAllViews();

                    if (snap.isEmpty()) {
                        TextView tv = new TextView(requireContext());
                        tv.setText("No banners yet");
                        tv.setTextColor(requireContext().getColor(R.color.colorTextHint));
                        tv.setTextSize(13);
                        binding.layoutBannerList.addView(tv);
                        return;
                    }

                    for (var doc : snap.getDocuments()) {
                        String url = doc.getString("imageUrl");
                        boolean active = Boolean.TRUE.equals(doc.getBoolean("active"));
                        String docId = doc.getId();

                        LinearLayout row = new LinearLayout(requireContext());
                        row.setOrientation(LinearLayout.HORIZONTAL);
                        row.setGravity(android.view.Gravity.CENTER_VERTICAL);
                        row.setPadding(0, 8, 0, 8);

                        ImageView iv = new ImageView(requireContext());
                        LinearLayout.LayoutParams imgParams = new LinearLayout.LayoutParams(80, 50);
                        iv.setLayoutParams(imgParams);
                        iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
                        if (url != null) ImageUtils.loadImage(requireContext(), url, iv);
                        row.addView(iv);

                        TextView tvStatus = new TextView(requireContext());
                        tvStatus.setText(active ? "Active" : "Hidden");
                        tvStatus.setTextColor(requireContext().getColor(
                                active ? R.color.colorSuccess : R.color.colorTextHint));
                        tvStatus.setTextSize(12);
                        tvStatus.setPadding(24, 0, 0, 0);
                        LinearLayout.LayoutParams tvParams = new LinearLayout.LayoutParams(
                                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
                        tvStatus.setLayoutParams(tvParams);
                        row.addView(tvStatus);

                        // Delete button
                        TextView btnDel = new TextView(requireContext());
                        btnDel.setText("Remove");
                        btnDel.setTextColor(requireContext().getColor(R.color.colorError));
                        btnDel.setTextSize(12);
                        btnDel.setPadding(16, 8, 16, 8);
                        btnDel.setOnClickListener(v ->
                                FirebaseFirestore.getInstance().collection("banners")
                                        .document(docId).delete());
                        row.addView(btnDel);

                        binding.layoutBannerList.addView(row);
                    }
                });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (bannerListener != null) bannerListener.remove();
        binding = null;
    }
}
