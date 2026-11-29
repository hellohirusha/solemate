package com.hirusha.solemate.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.hirusha.solemate.databinding.ActivityCartBinding;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.textfield.TextInputEditText;
import com.hirusha.solemate.R;
import com.hirusha.solemate.adapter.CartAdapter;
import com.hirusha.solemate.listener.OnCartItemChangeListener;
import com.hirusha.solemate.model.CartItem;
import com.hirusha.solemate.utils.Constants;
import com.hirusha.solemate.utils.FormatUtils;
import com.hirusha.solemate.utils.SessionManager;
import com.hirusha.solemate.utils.ToastUtils;
import com.hirusha.solemate.viewmodel.CartViewModel;

import java.util.ArrayList;
import java.util.List;

public class CartActivity extends BaseActivity implements OnCartItemChangeListener {

    private ActivityCartBinding binding;

    private CartViewModel cartViewModel;
    private CartAdapter cartAdapter;
    private SessionManager session;

    private double discount = 0.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCartBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        cartViewModel = new ViewModelProvider(this).get(CartViewModel.class);
        session = SessionManager.getInstance(this);

        setupRecyclerView();
        observeViewModel();
        setupListeners();

        cartViewModel.loadCart(session.getUid());
    }

    private void setupRecyclerView() {
        cartAdapter = new CartAdapter(this, new ArrayList<>(), this);
        binding.rvCartItems.setLayoutManager(new LinearLayoutManager(this));
        binding.rvCartItems.setAdapter(cartAdapter);
    }

    private void observeViewModel() {
        cartViewModel.cartItemsLiveData.observe(this, items -> {
            boolean isEmpty = items == null || items.isEmpty();
            binding.layoutCartContent.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
            binding.layoutEmpty.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
            binding.btnCheckout.setEnabled(!isEmpty);

            if (!isEmpty) {
                cartAdapter.updateItems(items);
                binding.tvItemCount.setText(getString(R.string.item_count, items.size()));
            }
        });

        cartViewModel.cartTotalLiveData.observe(this, total -> {
            if (total == null) return;
            double subtotal = total;
            double delivery = subtotal > 0 ? Constants.DELIVERY_FEE : 0;
            double orderTotal = subtotal - discount + delivery;

            binding.tvSubtotal.setText(FormatUtils.formatPrice(subtotal));
            binding.tvDelivery.setText(FormatUtils.formatPrice(delivery));
            binding.tvTotal.setText(FormatUtils.formatPrice(orderTotal));

            binding.btnCheckout.setText(getString(R.string.proceed_to_checkout_amount,
                    FormatUtils.formatPrice(orderTotal)));
        });
    }

    private void setupListeners() {
        binding.btnBack.setOnClickListener(v -> finish());

        binding.btnCheckout.setOnClickListener(v -> {
            Intent intent = new Intent(this, CheckoutActivity.class);
            startActivity(intent);
        });

        binding.btnApplyPromo.setOnClickListener(v -> {
            String code = binding.etPromoCode.getText() != null
                    ? binding.etPromoCode.getText().toString().trim() : "";
            if (code.isEmpty()) {
                ToastUtils.show(this, getString(R.string.enter_promo_code));
                return;
            }
            // Validate promo code against Firestore — simplified here
            ToastUtils.show(this, getString(R.string.promo_validating));
        });
    }

    // ── OnCartItemChangeListener ─────────────────────────────────────────────

    @Override
    public void onQuantityIncreased(CartItem item) {
        cartViewModel.updateQuantity(session.getUid(), item.getId(), item.getQuantity() + 1);
    }

    @Override
    public void onQuantityDecreased(CartItem item) {
        int newQty = item.getQuantity() - 1;
        if (newQty <= 0) {
            cartViewModel.removeItem(session.getUid(), item.getId());
        } else {
            cartViewModel.updateQuantity(session.getUid(), item.getId(), newQty);
        }
    }

    @Override
    public void onItemRemoved(CartItem item) {
        cartViewModel.removeItem(session.getUid(), item.getId());
    }

    @Override
    public void onCartUpdated(double newTotal) {
        cartViewModel.loadCart(session.getUid());
    }

    @Override
    protected void onResume() {
        super.onResume();
        cartViewModel.loadCart(session.getUid());
    }
}
