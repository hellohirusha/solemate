package com.hirusha.solemate.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.*;
import android.widget.*;

import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.hirusha.solemate.R;
import com.hirusha.solemate.activity.AddProductActivity;
import com.hirusha.solemate.model.Seller;
import com.hirusha.solemate.utils.*;
import com.hirusha.solemate.viewmodel.*;
import com.hirusha.solemate.databinding.FragmentSellerDashboardBinding;

public class SellerDashboardFragment extends Fragment {

    private FragmentSellerDashboardBinding binding;

    private SellerViewModel sellerViewModel;
    private OrderViewModel orderViewModel;
    private SessionManager session;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentSellerDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        session = SessionManager.getInstance(requireContext());
        sellerViewModel = new ViewModelProvider(this).get(SellerViewModel.class);
        orderViewModel = new ViewModelProvider(this).get(OrderViewModel.class);

        sellerViewModel.sellerLiveData.observe(getViewLifecycleOwner(), this::bindSeller);
        sellerViewModel.loadSeller(session.getUid());

        orderViewModel.ordersLiveData.observe(getViewLifecycleOwner(), orders ->
                binding.tvOrders.setText(String.valueOf(orders != null ? orders.size() : 0)));
        orderViewModel.loadSellerOrders(session.getUid());

        binding.btnAddProduct.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), AddProductActivity.class)));
    }

    private void bindSeller(Seller seller) {
        if (seller == null) return;
        binding.tvStoreName.setText(seller.getStoreName());
        binding.tvTotalSales.setText(FormatUtils.formatPriceShort(seller.getTotalRevenue()));
        binding.tvProducts.setText(String.valueOf(seller.getTotalProducts()));
        binding.tvRating.setText(FormatUtils.formatRating(seller.getRating()));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}