package com.hirusha.solemate.activity;

import android.os.Bundle;
import android.view.View;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.hirusha.solemate.R;
import com.hirusha.solemate.model.Product;
import com.hirusha.solemate.utils.Constants;
import com.hirusha.solemate.utils.ToastUtils;
import com.hirusha.solemate.viewmodel.ProductViewModel;
import com.hirusha.solemate.databinding.ActivityEditProductBinding;

public class EditProductActivity extends BaseActivity {

    private ActivityEditProductBinding binding;

    private ProductViewModel productViewModel;
    private Product currentProduct;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityEditProductBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        productViewModel = new ViewModelProvider(this).get(ProductViewModel.class);
        String productId = getIntent().getStringExtra(Constants.KEY_PRODUCT_ID);
        if (productId != null) productViewModel.loadProductById(productId);

        productViewModel.productLiveData.observe(this, product -> {
            if (product == null) return;
            currentProduct = product;
            binding.etProductName.setText(product.getProductName());
            binding.etBrand.setText(product.getBrand());
            binding.etCategory.setText(product.getCategory());
            binding.etPrice.setText(String.valueOf(product.getPrice()));
            binding.etStock.setText(String.valueOf(product.getStockQuantity()));
            binding.etDescription.setText(product.getDescription());
        });

        productViewModel.successLiveData.observe(this, ok -> {
            binding.progressBar.setVisibility(View.GONE);
            if (Boolean.TRUE.equals(ok)) {
                ToastUtils.show(this, getString(R.string.product_updated));
                finish();
            }
        });

        productViewModel.errorLiveData.observe(this, err -> {
            binding.progressBar.setVisibility(View.GONE);
            ToastUtils.show(this, err);
        });

        binding.btnUpdate.setOnClickListener(v -> {
            if (currentProduct == null) return;
            currentProduct.setProductName(binding.etProductName.getText() != null ? binding.etProductName.getText().toString() : "");
            currentProduct.setBrand(binding.etBrand.getText() != null ? binding.etBrand.getText().toString() : "");
            currentProduct.setCategory(binding.etCategory.getText() != null ? binding.etCategory.getText().toString() : "");
            try {
                String priceStr = binding.etPrice.getText() != null ? binding.etPrice.getText().toString() : "0";
                currentProduct.setPrice(Double.parseDouble(priceStr));
            } catch (Exception ignored) {
            }
            try {
                String stockStr = binding.etStock.getText() != null ? binding.etStock.getText().toString() : "0";
                currentProduct.setStockQuantity(Integer.parseInt(stockStr));
            } catch (Exception ignored) {
            }
            currentProduct.setDescription(binding.etDescription.getText() != null ? binding.etDescription.getText().toString() : "");
            binding.progressBar.setVisibility(View.VISIBLE);
            productViewModel.updateProduct(currentProduct);
        });
        binding.btnBack.setOnClickListener(v -> finish());
    }
}
