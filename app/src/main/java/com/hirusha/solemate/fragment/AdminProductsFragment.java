package com.hirusha.solemate.fragment;

import android.os.Bundle;
import android.view.*;
import android.widget.*;

import androidx.annotation.*;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.*;

import com.hirusha.solemate.R;
import com.hirusha.solemate.adapter.ProductApprovalAdapter;
import com.hirusha.solemate.listener.OnProductApprovalListener;
import com.hirusha.solemate.model.Product;
import com.hirusha.solemate.utils.ToastUtils;
import com.hirusha.solemate.viewmodel.ProductViewModel;
import com.hirusha.solemate.databinding.FragmentAdminProductsBinding;

import java.util.ArrayList;

public class AdminProductsFragment extends Fragment implements OnProductApprovalListener {

    private FragmentAdminProductsBinding binding;
    private ProductViewModel productViewModel;
    private ProductApprovalAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAdminProductsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        productViewModel = new ViewModelProvider(this).get(ProductViewModel.class);

        adapter = new ProductApprovalAdapter(requireContext(), new ArrayList<>(), this);
        binding.rvProducts.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvProducts.setAdapter(adapter);

        binding.swipeRefresh.setColorSchemeResources(R.color.colorPrimary);
        binding.swipeRefresh.setOnRefreshListener(() -> productViewModel.loadPendingProducts());

        productViewModel.loadingLiveData.observe(getViewLifecycleOwner(), loading -> {
            binding.swipeRefresh.setRefreshing(Boolean.TRUE.equals(loading));
        });

        productViewModel.productsLiveData.observe(getViewLifecycleOwner(), products -> {
            boolean empty = products == null || products.isEmpty();
            binding.layoutEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
            binding.rvProducts.setVisibility(empty ? View.GONE : View.VISIBLE);
            if (products != null) {
                adapter.updateProducts(products);
                binding.tvPendingCount.setText(getString(R.string.pending_products_count, products.size()));
            }
        });

        productViewModel.successLiveData.observe(getViewLifecycleOwner(), ok -> {
            if (Boolean.TRUE.equals(ok)) {
                ToastUtils.show(requireContext(), getString(R.string.action_successful));
                productViewModel.loadPendingProducts();
            }
        });

        productViewModel.errorLiveData.observe(getViewLifecycleOwner(), error ->
                ToastUtils.show(requireContext(), error));

        productViewModel.loadPendingProducts();
    }

    @Override
    public void onApproveProduct(Product product) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Approve Product")
                .setMessage("Approve \"" + product.getProductName() + "\" by " + product.getStoreName() + "?")
                .setPositiveButton("Approve", (d, w) -> productViewModel.approveProduct(product.getProductId()))
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onRejectProduct(Product product) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Reject Product")
                .setMessage("Reject \"" + product.getProductName() + "\"? This cannot be undone.")
                .setPositiveButton("Reject", (d, w) -> productViewModel.rejectProduct(product.getProductId()))
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onViewProductDetail(Product product) {
        new AlertDialog.Builder(requireContext())
                .setTitle(product.getProductName())
                .setMessage("Brand: " + product.getBrand() + "\n"
                        + "Category: " + product.getCategory() + "\n"
                        + "Gender: " + product.getTargetGender() + "\n"
                        + "Price: LKR " + product.getPrice() + "\n"
                        + "Stock: " + product.getStockQuantity() + "\n"
                        + "Seller: " + product.getStoreName() + "\n\n"
                        + "Description:\n" + product.getDescription())
                .setPositiveButton("OK", null)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
