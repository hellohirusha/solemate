package com.hirusha.solemate.activity;

import android.os.Bundle;

import com.hirusha.solemate.databinding.ActivitySellerMainBinding;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.hirusha.solemate.R;
import com.hirusha.solemate.fragment.SellerDashboardFragment;
import com.hirusha.solemate.fragment.SellerOrdersFragment;
import com.hirusha.solemate.fragment.SellerProductsFragment;
import com.hirusha.solemate.fragment.SellerStoreFragment;

public class SellerMainActivity extends BaseActivity {

    private ActivitySellerMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySellerMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        requestNotificationPermissionIfNeeded();

        binding.bottomNavSeller.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_seller_dashboard) {
                loadFragment(new SellerDashboardFragment());
                return true;
            } else if (id == R.id.nav_seller_products) {
                loadFragment(new SellerProductsFragment());
                return true;
            } else if (id == R.id.nav_seller_orders) {
                loadFragment(new SellerOrdersFragment());
                return true;
            } else if (id == R.id.nav_seller_store) {
                loadFragment(new SellerStoreFragment());
                return true;
            }
            return false;
        });

        if (savedInstanceState == null) {
            binding.bottomNavSeller.setSelectedItemId(R.id.nav_seller_dashboard);
        }
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainerSeller, fragment)
                .commit();
    }
}
