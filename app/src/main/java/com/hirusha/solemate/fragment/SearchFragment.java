package com.hirusha.solemate.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.text.*;
import android.view.*;
import android.widget.*;

import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.*;

import com.google.android.material.chip.*;
import com.hirusha.solemate.R;
import com.hirusha.solemate.activity.ProductDetailActivity;
import com.hirusha.solemate.adapter.ProductGridAdapter;
import com.hirusha.solemate.listener.OnProductClickListener;
import com.hirusha.solemate.model.Product;
import com.hirusha.solemate.utils.Constants;
import com.hirusha.solemate.utils.ProductSearchUtils;
import com.hirusha.solemate.viewmodel.ProductViewModel;

import java.util.*;
import com.hirusha.solemate.databinding.FragmentSearchBinding;

public class SearchFragment extends Fragment implements OnProductClickListener {

    private FragmentSearchBinding binding;
    public static final String TAG = "SearchFragment";
    private ProductViewModel productViewModel;
    private ProductGridAdapter adapter;
    private List<Product> allProducts = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentSearchBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        productViewModel = new ViewModelProvider(this).get(ProductViewModel.class);
        adapter = new ProductGridAdapter(requireContext(), new ArrayList<>(), this);
        binding.rvResults.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        binding.rvResults.setAdapter(adapter);
        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int st, int c, int a) {
            }

            @Override
            public void onTextChanged(CharSequence s, int st, int b, int c) {
                filter();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
        binding.chipGender.setOnCheckedStateChangeListener((g, ids) -> filter());
        productViewModel.productsLiveData.observe(getViewLifecycleOwner(), products -> {
            allProducts = products != null ? products : new ArrayList<>();
            filter();
        });
        productViewModel.loadActiveProducts();
    }

    private void filter() {
        String query = binding.etSearch.getText() != null
                ? binding.etSearch.getText().toString() : "";
        adapter.updateProducts(ProductSearchUtils.filterProducts(
                allProducts, query, getSelectedGender()));
    }

    private String getSelectedGender() {
        List<Integer> checkedIds = binding.chipGender.getCheckedChipIds();
        if (checkedIds.isEmpty()) return "";

        View checkedChip = binding.chipGender.findViewById(checkedIds.get(0));
        return checkedChip instanceof Chip
                ? ((Chip) checkedChip).getText().toString() : "";
    }

    @Override
    public void onProductClick(Product product) {
        Intent i = new Intent(requireContext(), ProductDetailActivity.class);
        i.putExtra(Constants.KEY_PRODUCT_ID, product.getProductId());
        startActivity(i);
    }

    @Override
    public void onWishlistToggle(Product product, boolean isWishlisted) {
    }

    @Override
    public void onAddToCart(Product product) {
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
