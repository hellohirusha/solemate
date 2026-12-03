package com.hirusha.solemate.activity;

import android.os.Bundle;

import com.hirusha.solemate.databinding.ActivityAdminMainBinding;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.hirusha.solemate.R;
import com.hirusha.solemate.fragment.AdminDashboardFragment;
import com.hirusha.solemate.fragment.AdminDisputesFragment;
import com.hirusha.solemate.fragment.AdminOrdersFragment;
import com.hirusha.solemate.fragment.AdminProductsFragment;
import com.hirusha.solemate.fragment.AdminSellersFragment;
import com.hirusha.solemate.fragment.AdminBroadcastFragment;

public class AdminMainActivity extends BaseActivity {

    private ActivityAdminMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAdminMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        requestNotificationPermissionIfNeeded();

        binding.bottomNavAdmin.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_admin_dashboard) {
                loadFragment(new AdminDashboardFragment());
                return true;
            } else if (id == R.id.nav_admin_products) {
                loadFragment(new AdminProductsFragment());
                return true;
            } else if (id == R.id.nav_admin_sellers) {
                loadFragment(new AdminSellersFragment());
                return true;
            } else if (id == R.id.nav_admin_orders) {
                loadFragment(new AdminOrdersFragment());
                return true;
            } else if (id == R.id.nav_admin_broadcast) {
                loadFragment(new AdminBroadcastFragment());
                return true;
            }
            return false;
        });

        if (savedInstanceState == null) {
            binding.bottomNavAdmin.setSelectedItemId(R.id.nav_admin_dashboard);
        }
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainerAdmin, fragment)
                .commit();
    }
}
