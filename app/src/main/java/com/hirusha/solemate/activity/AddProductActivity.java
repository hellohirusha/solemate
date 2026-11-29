package com.hirusha.solemate.activity;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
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
import com.hirusha.solemate.utils.SessionManager;
import com.hirusha.solemate.utils.ToastUtils;
import com.hirusha.solemate.utils.ValidationUtils;
import com.hirusha.solemate.viewmodel.ProductViewModel;

import java.util.*;

import com.hirusha.solemate.databinding.ActivityAddProductBinding;

public class AddProductActivity extends BaseActivity {

    private ActivityAddProductBinding binding;

    private ProductViewModel productViewModel;
    private ProductImagePickerAdapter imageAdapter;
    private SessionManager session;

    private final List<Uri> selectedImageUris = new ArrayList<>();
    private final List<String> uploadedImageUrls = new ArrayList<>();
    private String selectedGender = Product.GENDER_MEN;
    private int uploadCount = 0;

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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddProductBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        productViewModel = new ViewModelProvider(this).get(ProductViewModel.class);
        session = SessionManager.getInstance(this);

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

        binding.btnAddImage.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            imagePickerLauncher.launch(intent);
        });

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

        if (selectedImageUris.isEmpty()) {
            buildAndSaveProduct(new ArrayList<>());
        } else {
            uploadImages();
        }
    }

    private void uploadImages() {
        uploadCount = 0;
        uploadedImageUrls.clear();
        for (Uri uri : selectedImageUris) {
            byte[] data = ImageUtils.compressImage(this, uri);
            if (data == null) {
                uploadCount++;
                checkAllUploaded();
                continue;
            }
            String fileName = "product_" + System.currentTimeMillis() + ".jpg";
            productViewModel.uploadProductImage(session.getUid(), fileName, data);
        }
    }

    private void checkAllUploaded() {
        if (uploadCount >= selectedImageUris.size()) {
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
        if (!imageUrls.isEmpty()) product.setThumbnailUrl(imageUrls.get(0));

        productViewModel.addProduct(product);
    }

    private void observeViewModel() {
        productViewModel.imageUrlLiveData.observe(this, url -> {
            if (url != null) uploadedImageUrls.add(url);
            uploadCount++;
            checkAllUploaded();
        });
        productViewModel.productLiveData.observe(this, product -> {
            binding.progressBar.setVisibility(View.GONE);
            if (product != null) {
                ToastUtils.show(this, getString(R.string.product_submitted));
                finish();
            }
        });
        productViewModel.errorLiveData.observe(this, error -> {
            binding.progressBar.setVisibility(View.GONE);
            binding.btnPublish.setEnabled(true);
            ToastUtils.show(this, error);
        });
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
}
