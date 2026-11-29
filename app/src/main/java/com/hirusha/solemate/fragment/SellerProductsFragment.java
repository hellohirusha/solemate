package com.hirusha.solemate.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.*;
import android.widget.*;

import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.*;

import com.google.android.material.chip.Chip;
import com.hirusha.solemate.R;
import com.hirusha.solemate.activity.*;
import com.hirusha.solemate.adapter.ProductGridAdapter;
import com.hirusha.solemate.listener.OnProductClickListener;
import com.hirusha.solemate.model.Product;
import com.hirusha.solemate.utils.*;
import com.hirusha.solemate.viewmodel.ProductViewModel;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import com.hirusha.solemate.databinding.FragmentSellerProductsBinding;

public class SellerProductsFragment extends Fragment implements OnProductClickListener {

    private FragmentSellerProductsBinding binding;
    private ProductViewModel productViewModel;
    private ProductGridAdapter adapter;
    private SessionManager session;
    private List<Product> allProducts = new ArrayList<>();
    private String currentFilter = "ALL";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentSellerProductsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        session = SessionManager.getInstance(requireContext());
        productViewModel = new ViewModelProvider(this).get(ProductViewModel.class);

        adapter = new ProductGridAdapter(requireContext(), new ArrayList<>(), this);
        binding.rvProducts.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        binding.rvProducts.setAdapter(adapter);

        // Add product button
        binding.btnAddProduct.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), AddProductActivity.class)));

        // Filter chips
        binding.chipAll.setOnCheckedChangeListener((b, checked) -> { if (checked) { currentFilter = "ALL"; filterProducts(); } });
        binding.chipActive.setOnCheckedChangeListener((b, checked) -> { if (checked) { currentFilter = Product.STATUS_ACTIVE; filterProducts(); } });
        binding.chipPending.setOnCheckedChangeListener((b, checked) -> { if (checked) { currentFilter = Product.STATUS_PENDING; filterProducts(); } });
        binding.chipRejected.setOnCheckedChangeListener((b, checked) -> { if (checked) { currentFilter = Product.STATUS_REJECTED; filterProducts(); } });

        productViewModel.loadingLiveData.observe(getViewLifecycleOwner(), l ->
                binding.progressBar.setVisibility(l ? View.VISIBLE : View.GONE));

        productViewModel.productsLiveData.observe(getViewLifecycleOwner(), products -> {
            allProducts = products != null ? products : new ArrayList<>();
            // Show stats
            long active = allProducts.stream().filter(p -> Product.STATUS_ACTIVE.equals(p.getApprovalStatus())).count();
            long pending = allProducts.stream().filter(p -> Product.STATUS_PENDING.equals(p.getApprovalStatus())).count();
            binding.tvProductStats.setText(allProducts.size() + " total · " + active + " active · " + pending + " pending");
            binding.tvProductStats.setVisibility(View.VISIBLE);
            filterProducts();
        });

        productViewModel.loadProductsBySeller(session.getUid());
    }

    private void filterProducts() {
        List<Product> filtered;
        if ("ALL".equals(currentFilter)) {
            filtered = allProducts;
        } else {
            filtered = allProducts.stream()
                    .filter(p -> currentFilter.equals(p.getApprovalStatus()))
                    .collect(Collectors.toList());
        }
        adapter.updateProducts(filtered);

        boolean empty = filtered.isEmpty();
        binding.layoutEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        binding.rvProducts.setVisibility(empty ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onProductClick(Product product) {
        Intent i = new Intent(requireContext(), EditProductActivity.class);
        i.putExtra(Constants.KEY_PRODUCT_ID, product.getProductId());
        startActivity(i);
    }

    @Override
    public void onWishlistToggle(Product product, boolean isWishlisted) { }

    @Override
    public void onAddToCart(Product product) { }

    @Override
    public void onResume() {
        super.onResume();
        productViewModel.loadProductsBySeller(session.getUid());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
