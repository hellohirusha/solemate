package com.hirusha.solemate.activity;

import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;

import com.hirusha.solemate.databinding.ActivityMainBinding;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.badge.BadgeDrawable;
import com.hirusha.solemate.R;
import com.hirusha.solemate.fragment.HomeFragment;
import com.hirusha.solemate.fragment.ProfileFragment;
import com.hirusha.solemate.fragment.SearchFragment;
import com.hirusha.solemate.fragment.WishlistFragment;
import com.hirusha.solemate.receiver.NetworkChangeReceiver;
import com.hirusha.solemate.utils.SessionManager;
import com.hirusha.solemate.utils.ShakeSensorManager;
import com.hirusha.solemate.utils.ToastUtils;
import com.hirusha.solemate.viewmodel.CartViewModel;

public class MainActivity extends BaseActivity
        implements NetworkChangeReceiver.NetworkChangeListener {

    private ActivityMainBinding binding;

    private ShakeSensorManager shakeSensorManager;
    private NetworkChangeReceiver networkReceiver;
    private CartViewModel cartViewModel;
    private SessionManager session;

    // Currently active fragment tag
    private String currentFragmentTag = HomeFragment.TAG;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        requestNotificationPermissionIfNeeded();

        session = SessionManager.getInstance(this);
        cartViewModel = new ViewModelProvider(this).get(CartViewModel.class);

        setupBottomNavigation();
        setupShakeSensor();
        setupNetworkReceiver();
        observeCartCount();

        if (savedInstanceState == null) {
            loadFragment(new HomeFragment(), HomeFragment.TAG);
        }
    }

    private void setupBottomNavigation() {
        binding.bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                loadFragment(new HomeFragment(), HomeFragment.TAG);
                return true;
            } else if (id == R.id.nav_search) {
                loadFragment(new SearchFragment(), SearchFragment.TAG);
                return true;
            } else if (id == R.id.nav_cart) {
                // Cart is an Activity, not a fragment — open it without switching
                // the nav selection so the current tab stays highlighted on return.
                openCart();
                return false;
            } else if (id == R.id.nav_wishlist) {
                loadFragment(new WishlistFragment(), WishlistFragment.TAG);
                return true;
            } else if (id == R.id.nav_profile) {
                loadFragment(new ProfileFragment(), ProfileFragment.TAG);
                return true;
            }
            return false;
        });
    }

    private void loadFragment(Fragment fragment, String tag) {
        currentFragmentTag = tag;
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment, tag)
                .commit();
    }

    private void setupShakeSensor() {
        shakeSensorManager = new ShakeSensorManager(this);
        shakeSensorManager.setOnShakeListener(() -> {
            // Refresh whatever fragment is currently shown
            Fragment current = getSupportFragmentManager()
                    .findFragmentByTag(currentFragmentTag);
            if (current instanceof HomeFragment) {
                ((HomeFragment) current).refresh();
            }
            ToastUtils.show(this, getString(R.string.refreshing));
        });
    }

    private void setupNetworkReceiver() {
        networkReceiver = new NetworkChangeReceiver();
        NetworkChangeReceiver.setListener(this);
        IntentFilter filter = new IntentFilter(android.net.ConnectivityManager.CONNECTIVITY_ACTION);
        registerReceiver(networkReceiver, filter);
    }

    private void observeCartCount() {
        cartViewModel.loadCart(session.getUid());
        cartViewModel.cartCountLiveData.observe(this, count -> {
            BadgeDrawable badge = binding.bottomNav.getOrCreateBadge(R.id.nav_cart);
            if (count != null && count > 0) {
                badge.setVisible(true);
                badge.setNumber(count);
            } else {
                badge.setVisible(false);
            }
        });
    }

    public void openCart() {
        startActivity(new Intent(this, CartActivity.class));
    }

    @Override
    public void onNetworkChanged(boolean isConnected) {
        runOnUiThread(() -> {
            if (!isConnected) {
                ToastUtils.show(this, getString(R.string.no_internet));
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        shakeSensorManager.start();
        cartViewModel.loadCart(session.getUid());
    }

    @Override
    protected void onPause() {
        super.onPause();
        shakeSensorManager.stop();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        unregisterReceiver(networkReceiver);
        NetworkChangeReceiver.setListener(null);
    }
}
