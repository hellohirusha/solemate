package com.hirusha.solemate.activity;

import android.content.Intent;
import android.content.res.AssetFileDescriptor;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.provider.MediaStore;
import android.view.View;
import android.widget.*;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.hirusha.solemate.R;
import com.hirusha.solemate.adapter.ProductImagePickerAdapter;
import com.hirusha.solemate.model.Product;
import com.hirusha.solemate.utils.Constants;
import com.hirusha.solemate.utils.ImageUtils;
import com.hirusha.solemate.utils.ProductDraftStore;
import com.hirusha.solemate.utils.SessionManager;
import com.hirusha.solemate.utils.ToastUtils;
import com.hirusha.solemate.utils.ValidationUtils;
import com.hirusha.solemate.viewmodel.ProductViewModel;

import java.util.*;
import java.io.IOException;
import org.json.JSONObject;

import com.hirusha.solemate.databinding.ActivityAddProductBinding;

public class AddProductActivity extends BaseActivity {

    private ActivityAddProductBinding binding;

    private ProductViewModel productViewModel;
    private ProductImagePickerAdapter imageAdapter;
    private SessionManager session;

    private final List<Uri> selectedImageUris = new ArrayList<>();
    private final List<String> uploadedImageUrls = new ArrayList<>();
    private Uri selectedVideoUri;
    private String uploadedVideoUrl = "";
    private String selectedGender = Product.GENDER_MEN;
    private int completedUploadCount = 0;
    private int totalUploadCount = 0;
    private boolean uploadFailed = false;
    private boolean productSaveStarted = false;
    private boolean productSaved = false;
    private ProductDraftStore draftStore;
    private final Handler draftHandler = new Handler(Looper.getMainLooper());
    private final Runnable saveDraftRunnable = this::saveDraft;
    private static final long MAX_PRODUCT_VIDEO_BYTES = 25L * 1024L * 1024L;

    private final ActivityResultLauncher<Intent> imagePickerLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri uri = result.getData().getData();
                    if (uri != null) {
                        selectedImageUris.add(uri);
                        imageAdapter.notifyItemInserted(selectedImageUris.size() - 1);
                    }
                }
            });

    private final ActivityResultLauncher<String> videoPickerLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), this::onVideoSelected);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddProductBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        productViewModel = new ViewModelProvider(this).get(ProductViewModel.class);
        session = SessionManager.getInstance(this);
        draftStore = new ProductDraftStore(getApplicationContext(), session.getUid());

        imageAdapter = new ProductImagePickerAdapter(this, selectedImageUris);
        binding.rvImages.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        binding.rvImages.setAdapter(imageAdapter);

        binding.toggleGender.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) return;
            if (checkedId == R.id.btnMen) selectedGender = Product.GENDER_MEN;
            else if (checkedId == R.id.btnWomen) selectedGender = Product.GENDER_WOMEN;
            else if (checkedId == R.id.btnUnisex) selectedGender = Product.GENDER_UNISEX;
        });
        binding.toggleGender.check(R.id.btnMen);

        if (savedInstanceState == null) restoreDraft();
        attachDraftSaving();

        binding.btnAddImage.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            imagePickerLauncher.launch(intent);
        });

        binding.btnAddVideo.setOnClickListener(v -> videoPickerLauncher.launch("video/mp4"));
        binding.btnClearVideo.setOnClickListener(v -> clearSelectedVideo());

        binding.btnPublish.setOnClickListener(v -> validate());
        binding.btnBack.setOnClickListener(v -> finish());
        observeViewModel();
    }

    private void validate() {
        String name = getText(binding.etProductName);
        String brand = getText(binding.etBrand);
        String cat = getText(binding.etCategory);
        String price = getText(binding.etPrice);
        String stock = getText(binding.etStock);
        boolean valid = true;
        if (!ValidationUtils.isNotEmpty(name)) {
            binding.tilProductName.setError("Required");
            valid = false;
        }
        if (!ValidationUtils.isNotEmpty(brand)) {
            binding.tilBrand.setError("Required");
            valid = false;
        }
        if (!ValidationUtils.isNotEmpty(cat)) {
            binding.tilCategory.setError("Required");
            valid = false;
        }
        if (!ValidationUtils.isValidPrice(price)) {
            binding.tilPrice.setError("Enter valid price");
            valid = false;
        }
        if (!valid) return;

        binding.progressBar.setVisibility(View.VISIBLE);
        binding.btnPublish.setEnabled(false);
        uploadMedia();
    }

    private void uploadMedia() {
        completedUploadCount = 0;
        totalUploadCount = selectedImageUris.size() + (selectedVideoUri == null ? 0 : 1);
        uploadFailed = false;
        productSaveStarted = false;
        uploadedImageUrls.clear();

        if (totalUploadCount == 0) {
            productSaveStarted = true;
            buildAndSaveProduct(new ArrayList<>(uploadedImageUrls));
            return;
        }

        for (Uri uri : selectedImageUris) {
            byte[] data = ImageUtils.compressImage(this, uri);
            if (data == null) {
                completedUploadCount++;
                continue;
            }
            String fileName = "product_" + System.currentTimeMillis() + ".jpg";
            productViewModel.uploadProductImage(session.getUid(), fileName, data);
        }

        if (selectedVideoUri != null) {
            String fileName = "product_video_" + System.currentTimeMillis() + ".mp4";
            productViewModel.uploadProductVideo(session.getUid(), fileName, selectedVideoUri);
        }
        checkAllUploaded();
    }

    private void checkAllUploaded() {
        if (!uploadFailed && !productSaveStarted && completedUploadCount >= totalUploadCount) {
            productSaveStarted = true;
            buildAndSaveProduct(new ArrayList<>(uploadedImageUrls));
        }
    }

    private void buildAndSaveProduct(List<String> imageUrls) {
        String name = getText(binding.etProductName);
        String brand = getText(binding.etBrand);
        String cat = getText(binding.etCategory);
        double price = Double.parseDouble(getText(binding.etPrice).isEmpty() ? "0" : getText(binding.etPrice));
        int stock = Integer.parseInt(getText(binding.etStock).isEmpty() ? "0" : getText(binding.etStock));
        String desc = getText(binding.etDescription);

        List<String> sizes = parseCommaList(getText(binding.etSizes));
        List<String> colors = parseCommaList(getText(binding.etColors));

        Product product = new Product(null, session.getUid(), "", name, brand, cat,
                selectedGender, desc, price, stock);
        product.setAvailableSizes(sizes);
        product.setAvailableColors(colors);
        product.setImageUrls(imageUrls);
        product.setVideoUrl(uploadedVideoUrl);
        if (!imageUrls.isEmpty()) product.setThumbnailUrl(imageUrls.get(0));

        productViewModel.addProduct(product);
    }

    private void observeViewModel() {
        productViewModel.imageUrlLiveData.observe(this, url -> {
            if (url != null) uploadedImageUrls.add(url);
            completedUploadCount++;
            checkAllUploaded();
        });
        productViewModel.videoUrlLiveData.observe(this, url -> {
            if (url != null) uploadedVideoUrl = url;
            completedUploadCount++;
            checkAllUploaded();
        });
        productViewModel.productLiveData.observe(this, product -> {
            binding.progressBar.setVisibility(View.GONE);
            if (product != null) {
                productSaved = true;
                draftStore.clear();
                ToastUtils.show(this, getString(R.string.product_submitted));
                finish();
            }
        });
        productViewModel.errorLiveData.observe(this, error -> {
            uploadFailed = true;
            binding.progressBar.setVisibility(View.GONE);
            binding.btnPublish.setEnabled(true);
            ToastUtils.show(this, error);
        });
    }

    private void onVideoSelected(Uri uri) {
        if (uri == null) return;
        String mimeType = getContentResolver().getType(uri);
        if (mimeType != null && !"video/mp4".equalsIgnoreCase(mimeType)) {
            ToastUtils.show(this, "Choose an MP4 video");
            return;
        }
        long size = getMediaSize(uri);
        if (size > MAX_PRODUCT_VIDEO_BYTES) {
            ToastUtils.show(this, "Choose an MP4 video smaller than 25 MB");
            return;
        }
        selectedVideoUri = uri;
        uploadedVideoUrl = "";
        binding.tvVideoStatus.setText("Video selected - it will be added to the listing");
        binding.btnClearVideo.setVisibility(View.VISIBLE);
    }

    private long getMediaSize(Uri uri) {
        try (AssetFileDescriptor descriptor = getContentResolver().openAssetFileDescriptor(uri, "r")) {
            return descriptor == null ? -1 : descriptor.getLength();
        } catch (IOException e) {
            return -1;
        }
    }

    private void clearSelectedVideo() {
        selectedVideoUri = null;
        uploadedVideoUrl = "";
        binding.tvVideoStatus.setText("No video selected");
        binding.btnClearVideo.setVisibility(View.GONE);
    }

    private void attachDraftSaving() {
        TextWatcher watcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                draftHandler.removeCallbacks(saveDraftRunnable);
                draftHandler.postDelayed(saveDraftRunnable, 500);
            }
            @Override public void afterTextChanged(Editable s) { }
        };
        binding.etProductName.addTextChangedListener(watcher);
        binding.etBrand.addTextChangedListener(watcher);
        binding.etCategory.addTextChangedListener(watcher);
        binding.etPrice.addTextChangedListener(watcher);
        binding.etStock.addTextChangedListener(watcher);
        binding.etDescription.addTextChangedListener(watcher);
        binding.etSizes.addTextChangedListener(watcher);
        binding.etColors.addTextChangedListener(watcher);
    }

    private void restoreDraft() {
        JSONObject draft = draftStore.load();
        setDraftText(binding.etProductName, draft.optString("name", ""));
        setDraftText(binding.etBrand, draft.optString("brand", ""));
        setDraftText(binding.etCategory, draft.optString("category", ""));
        setDraftText(binding.etPrice, draft.optString("price", ""));
        setDraftText(binding.etStock, draft.optString("stock", ""));
        setDraftText(binding.etDescription, draft.optString("description", ""));
        setDraftText(binding.etSizes, draft.optString("sizes", ""));
        setDraftText(binding.etColors, draft.optString("colors", ""));
        selectedGender = draft.optString("gender", Product.GENDER_MEN);
        if (Product.GENDER_WOMEN.equals(selectedGender)) binding.toggleGender.check(R.id.btnWomen);
        else if (Product.GENDER_UNISEX.equals(selectedGender)) binding.toggleGender.check(R.id.btnUnisex);
        else {
            selectedGender = Product.GENDER_MEN;
            binding.toggleGender.check(R.id.btnMen);
        }
        if (hasDraftContent(draft)) binding.tvDraftStatus.setText("Saved draft restored from this device.");
    }

    private void setDraftText(TextInputEditText field, String value) {
        if (value != null && !value.isEmpty()) field.setText(value);
    }

    private void saveDraft() {
        if (draftStore == null || productSaved) return;
        JSONObject draft = new JSONObject();
        try {
            draft.put("name", getText(binding.etProductName));
            draft.put("brand", getText(binding.etBrand));
            draft.put("category", getText(binding.etCategory));
            draft.put("price", getText(binding.etPrice));
            draft.put("stock", getText(binding.etStock));
            draft.put("description", getText(binding.etDescription));
            draft.put("sizes", getText(binding.etSizes));
            draft.put("colors", getText(binding.etColors));
            draft.put("gender", selectedGender);
            if (hasDraftContent(draft)) draftStore.save(draft);
            else draftStore.clear();
        } catch (Exception ignored) {
            // Keep form entry usable if local storage is temporarily unavailable.
        }
    }

    private boolean hasDraftContent(JSONObject draft) {
        return !draft.optString("name", "").isEmpty()
                || !draft.optString("brand", "").isEmpty()
                || !draft.optString("category", "").isEmpty()
                || !draft.optString("price", "").isEmpty()
                || !draft.optString("stock", "").isEmpty()
                || !draft.optString("description", "").isEmpty()
                || !draft.optString("sizes", "").isEmpty()
                || !draft.optString("colors", "").isEmpty();
    }

    private List<String> parseCommaList(String input) {
        List<String> list = new ArrayList<>();
        for (String s : input.split(",")) {
            String t = s.trim();
            if (!t.isEmpty()) list.add(t);
        }
        return list;
    }

    private String getText(TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }

    @Override
    protected void onPause() {
        draftHandler.removeCallbacks(saveDraftRunnable);
        saveDraft();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        draftHandler.removeCallbacks(saveDraftRunnable);
        super.onDestroy();
    }
}
