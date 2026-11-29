package com.hirusha.solemate.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ProgressBar;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.hirusha.solemate.R;
import com.hirusha.solemate.adapter.OrderAdapter;
import com.hirusha.solemate.listener.OnOrderActionListener;
import com.hirusha.solemate.model.Order;
import com.hirusha.solemate.utils.Constants;
import com.hirusha.solemate.utils.SessionManager;
import com.hirusha.solemate.viewmodel.OrderViewModel;
import com.hirusha.solemate.databinding.ActivityOrderHistoryBinding;

import java.util.ArrayList;

public class OrderHistoryActivity extends BaseActivity implements OnOrderActionListener {

    private ActivityOrderHistoryBinding binding;

    private OrderViewModel orderViewModel;
    private OrderAdapter orderAdapter;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityOrderHistoryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        orderViewModel = new ViewModelProvider(this).get(OrderViewModel.class);
        session = SessionManager.getInstance(this);

        orderAdapter = new OrderAdapter(this, new ArrayList<>(), this, false);
        binding.rvOrders.setLayoutManager(new LinearLayoutManager(this));
        binding.rvOrders.setAdapter(orderAdapter);

        binding.btnBack.setOnClickListener(v -> finish());
        observeViewModel();
        orderViewModel.loadBuyerOrders(session.getUid());
    }

    private void observeViewModel() {
        orderViewModel.loadingLiveData.observe(this, l ->
                binding.progressBar.setVisibility(l ? View.VISIBLE : View.GONE));
        orderViewModel.ordersLiveData.observe(this, orders -> {
            boolean empty = orders == null || orders.isEmpty();
            binding.layoutEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
            binding.rvOrders.setVisibility(empty ? View.GONE : View.VISIBLE);
            if (!empty) orderAdapter.updateOrders(orders);
        });
    }

    @Override
    public void onOrderClick(Order order) {
        Intent i = new Intent(this, OrderTrackingActivity.class);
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
}
