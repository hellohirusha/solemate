package com.hirusha.solemate.activity;

import android.os.Bundle;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.hirusha.solemate.R;
import com.hirusha.solemate.adapter.ProductGridAdapter;
import com.hirusha.solemate.listener.OnProductClickListener;
import com.hirusha.solemate.model.Product;

import java.util.ArrayList;

import com.hirusha.solemate.databinding.ActivityWishlistBinding;

public class WishlistActivity extends BaseActivity implements OnProductClickListener {

    private ActivityWishlistBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityWishlistBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.btnBack.setOnClickListener(v -> finish());
        ProductGridAdapter adapter = new ProductGridAdapter(this, new ArrayList<>(), this);
        binding.rvWishlist.setLayoutManager(new GridLayoutManager(this, 2));
        binding.rvWishlist.setAdapter(adapter);
    }

    @Override
    public void onProductClick(Product product) {
    }

    @Override
    public void onWishlistToggle(Product product, boolean isWishlisted) {
    }

    @Override
    public void onAddToCart(Product product) {
    }
}
