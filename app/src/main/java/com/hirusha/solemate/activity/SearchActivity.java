package com.hirusha.solemate.activity;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;

import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.hirusha.solemate.R;
import com.hirusha.solemate.adapter.ProductGridAdapter;
import com.hirusha.solemate.listener.OnProductClickListener;
import com.hirusha.solemate.model.Product;
import com.hirusha.solemate.utils.Constants;
import com.hirusha.solemate.utils.ProductSearchUtils;
import com.hirusha.solemate.viewmodel.ProductViewModel;

import java.util.ArrayList;
import java.util.List;
import com.hirusha.solemate.databinding.ActivitySearchBinding;

public class SearchActivity extends BaseActivity implements OnProductClickListener {

    private ActivitySearchBinding binding;

    private ProductViewModel productViewModel;
    private ProductGridAdapter adapter;
    private List<Product> allProducts = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySearchBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        productViewModel = new ViewModelProvider(this).get(ProductViewModel.class);

        adapter = new ProductGridAdapter(this, new ArrayList<>(), this);
        binding.rvResults.setLayoutManager(new GridLayoutManager(this, 2));
        binding.rvResults.setAdapter(adapter);

        binding.btnBack.setOnClickListener(v -> finish());

        productViewModel.productsLiveData.observe(this, products -> {
            allProducts = products != null ? products : new ArrayList<>();
            filterAndDisplay();
        });

        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterAndDisplay();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        binding.chipGroupGender.setOnCheckedStateChangeListener((group, ids) -> filterAndDisplay());
        productViewModel.loadActiveProducts();
    }

    private void filterAndDisplay() {
        String query = binding.etSearch.getText() != null
                ? binding.etSearch.getText().toString() : "";
        adapter.updateProducts(ProductSearchUtils.filterProducts(
                allProducts, query, getSelectedGender()));
    }

    private String getSelectedGender() {
        List<Integer> checkedIds = binding.chipGroupGender.getCheckedChipIds();
        if (checkedIds.isEmpty()) return "";

        View checkedChip = binding.chipGroupGender.findViewById(checkedIds.get(0));
        return checkedChip instanceof Chip
                ? ((Chip) checkedChip).getText().toString() : "";
    }

    @Override
    public void onProductClick(Product product) {
        Intent i = new Intent(this, ProductDetailActivity.class);
        i.putExtra(Constants.KEY_PRODUCT_ID, product.getProductId());
        startActivity(i);
    }

    @Override
    public void onWishlistToggle(Product product, boolean isWishlisted) {
    }

    @Override
    public void onAddToCart(Product product) {
    }
}
