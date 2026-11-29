package com.hirusha.solemate.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.*;

import androidx.annotation.*;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.*;

import com.hirusha.solemate.R;
import com.hirusha.solemate.activity.OrderTrackingActivity;
import com.hirusha.solemate.adapter.OrderAdapter;
import com.hirusha.solemate.listener.OnOrderActionListener;
import com.hirusha.solemate.model.Order;
import com.hirusha.solemate.utils.*;
import com.hirusha.solemate.viewmodel.OrderViewModel;
import com.hirusha.solemate.databinding.FragmentSellerOrdersBinding;

import java.util.ArrayList;

public class SellerOrdersFragment extends Fragment implements OnOrderActionListener {

    private FragmentSellerOrdersBinding binding;
    private OrderViewModel orderViewModel;
    private OrderAdapter orderAdapter;
    private SessionManager session;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentSellerOrdersBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        session = SessionManager.getInstance(requireContext());
        orderViewModel = new ViewModelProvider(this).get(OrderViewModel.class);

        orderAdapter = new OrderAdapter(requireContext(), new ArrayList<>(), this, true);
        binding.rvOrders.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvOrders.setAdapter(orderAdapter);

        orderViewModel.loadingLiveData.observe(getViewLifecycleOwner(), l ->
                binding.progressBar.setVisibility(l ? View.VISIBLE : View.GONE));

        orderViewModel.ordersLiveData.observe(getViewLifecycleOwner(), orders -> {
            if (orders != null) {
                orderAdapter.updateOrders(orders);
                binding.tvOrderCount.setText(orders.size() + " order(s)");
                binding.tvOrderCount.setVisibility(View.VISIBLE);
            }
        });

        orderViewModel.successLiveData.observe(getViewLifecycleOwner(), ok -> {
            if (Boolean.TRUE.equals(ok)) {
                ToastUtils.show(requireContext(), getString(R.string.action_successful));
                orderViewModel.loadSellerOrders(session.getUid());
            }
        });

        orderViewModel.errorLiveData.observe(getViewLifecycleOwner(), error ->
                ToastUtils.show(requireContext(), error));

        orderViewModel.loadSellerOrders(session.getUid());
    }

    @Override
    public void onOrderClick(Order order) {
        // Show action dialog for seller
        String[] options;
        switch (order.getOrderStatus()) {
            case Order.STATUS_PLACED:
                options = new String[]{"Accept Order", "Reject Order", "View Details"};
                break;
            case Order.STATUS_ACCEPTED:
            case Order.STATUS_PROCESSING:
                options = new String[]{"Mark as Shipped", "View Details"};
                break;
            case Order.STATUS_SHIPPED:
                options = new String[]{"Mark as Delivered", "View Details"};
                break;
            default:
                options = new String[]{"View Details"};
        }

        new AlertDialog.Builder(requireContext())
                .setTitle("Order #" + order.getOrderId().substring(0, Math.min(8, order.getOrderId().length())).toUpperCase())
                .setItems(options, (d, which) -> {
                    String selected = options[which];
                    if ("Accept Order".equals(selected)) {
                        orderViewModel.updateStatus(order.getOrderId(), Order.STATUS_ACCEPTED);
                    } else if ("Reject Order".equals(selected)) {
                        orderViewModel.updateStatus(order.getOrderId(), Order.STATUS_REJECTED);
                    } else if ("Mark as Shipped".equals(selected)) {
                        orderViewModel.updateStatus(order.getOrderId(), Order.STATUS_SHIPPED);
                    } else if ("Mark as Delivered".equals(selected)) {
                        orderViewModel.updateStatus(order.getOrderId(), Order.STATUS_DELIVERED);
                    } else {
                        Intent i = new Intent(requireContext(), OrderTrackingActivity.class);
                        i.putExtra(Constants.KEY_ORDER_ID, order.getOrderId());
                        startActivity(i);
                    }
                })
                .show();
    }

    @Override
    public void onTrackOrder(Order order) {
        Intent i = new Intent(requireContext(), OrderTrackingActivity.class);
        i.putExtra(Constants.KEY_ORDER_ID, order.getOrderId());
        startActivity(i);
    }

    @Override
    public void onCancelOrder(Order order) {
        orderViewModel.updateStatus(order.getOrderId(), Order.STATUS_CANCELLED);
    }

    @Override
    public void onReviewOrder(Order order) { }

    @Override
    public void onResume() {
        super.onResume();
        orderViewModel.loadSellerOrders(session.getUid());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
