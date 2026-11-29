package com.hirusha.solemate.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.*;
import android.widget.*;

import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.*;

import com.hirusha.solemate.R;
import com.hirusha.solemate.activity.OrderTrackingActivity;
import com.hirusha.solemate.adapter.OrderAdapter;
import com.hirusha.solemate.listener.OnOrderActionListener;
import com.hirusha.solemate.model.Order;
import com.hirusha.solemate.utils.Constants;
import com.hirusha.solemate.viewmodel.OrderViewModel;
import com.hirusha.solemate.databinding.FragmentAdminOrdersBinding;

import java.util.ArrayList;

public class AdminOrdersFragment extends Fragment implements OnOrderActionListener {

    private FragmentAdminOrdersBinding binding;

    private OrderViewModel orderViewModel;
    private OrderAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAdminOrdersBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        orderViewModel = new ViewModelProvider(this).get(OrderViewModel.class);

        adapter = new OrderAdapter(requireContext(), new ArrayList<>(), this, false);
        binding.rvOrders.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvOrders.setAdapter(adapter);

        orderViewModel.loadingLiveData.observe(getViewLifecycleOwner(), l ->
                binding.progressBar.setVisibility(l ? View.VISIBLE : View.GONE));
        orderViewModel.ordersLiveData.observe(getViewLifecycleOwner(), orders -> {
            if (orders != null) adapter.updateOrders(orders);
        });
        orderViewModel.loadAllOrders();
    }

    @Override
    public void onOrderClick(Order order) {
        Intent i = new Intent(requireContext(), OrderTrackingActivity.class);
        i.putExtra(Constants.KEY_ORDER_ID, order.getOrderId());
        startActivity(i);
    }

    @Override
    public void onTrackOrder(Order order) {
        onOrderClick(order);
    }

    @Override
    public void onCancelOrder(Order order) {
    }

    @Override
    public void onReviewOrder(Order order) {
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}