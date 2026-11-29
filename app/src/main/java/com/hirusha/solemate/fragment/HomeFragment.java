package com.hirusha.solemate.fragment;

import android.content.Intent;
import android.content.res.Configuration;
import android.os.Bundle;
import android.util.Log;
import android.view.*;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.*;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.hirusha.solemate.R;
import com.hirusha.solemate.activity.*;
import com.hirusha.solemate.adapter.*;
import com.hirusha.solemate.listener.OnProductClickListener;
import com.hirusha.solemate.model.Product;
import com.hirusha.solemate.utils.*;
import com.hirusha.solemate.viewmodel.*;

import java.util.ArrayList;
import java.util.List;

import com.hirusha.solemate.databinding.FragmentHomeBinding;

public class HomeFragment extends Fragment implements OnProductClickListener {

    private FragmentHomeBinding binding;
    public static final String TAG = "HomeFragment";

    private ProductViewModel productViewModel;
    private CartViewModel cartViewModel;
    private WishlistViewModel wishlistViewModel;
    private SessionManager session;
    private ProductGridAdapter featuredAdapter;
    private BannerAdapter bannerAdapter;
    private AmbientLightSensorManager lightSensorManager;
    private boolean darkModeToastShown = false;
    private ListenerRegistration notifCountListener;
    private ListenerRegistration bannerListener;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        session = SessionManager.getInstance(requireContext());
        productViewModel = new ViewModelProvider(this).get(ProductViewModel.class);
        cartViewModel = new ViewModelProvider(requireActivity()).get(CartViewModel.class);
        wishlistViewModel = new ViewModelProvider(this).get(WishlistViewModel.class);

        String fullName = session.getFullName();
        String firstName = (fullName != null && !fullName.isEmpty())
                ? fullName.split(" ")[0] : "";
        binding.tvGreeting.setText(getString(R.string.greeting, firstName));

        featuredAdapter = new ProductGridAdapter(requireContext(), new ArrayList<>(), this);
        binding.rvFeatured.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        binding.rvFeatured.setAdapter(featuredAdapter);

        // Banner ViewPager
        bannerAdapter = new BannerAdapter(requireContext(), new ArrayList<>());
        binding.viewPagerBanner.setAdapter(bannerAdapter);
        loadBanners();

        binding.swipeRefresh.setColorSchemeResources(R.color.colorPrimary);
        binding.swipeRefresh.setOnRefreshListener(this::refresh);
        binding.btnNotification.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), NotificationInboxActivity.class)));

        // Ambient light sensor for dark mode hint
        lightSensorManager = new AmbientLightSensorManager(requireContext());
        if (lightSensorManager.isAvailable()) {
            lightSensorManager.setOnLightChangeListener((lux, isDark) -> {
                if (isDark && !darkModeToastShown) {
                    // Check both: app preference AND system night mode
                    boolean systemNightMode = (requireContext().getResources().getConfiguration().uiMode
                            & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
                    boolean appDarkMode = session.isDarkMode();

                    if (!systemNightMode && !appDarkMode) {
                        darkModeToastShown = true;
                        requireActivity().runOnUiThread(() ->
                                ToastUtils.show(requireContext(), "Tip: Enable dark mode in settings for low-light browsing"));
                    }
                }
            });
        }

        observeViewModel();
        Log.d(TAG, "onViewCreated: loading active products...");
        productViewModel.loadActiveProducts();
        listenForUnreadNotifications();
    }

    private void listenForUnreadNotifications() {
        if (notifCountListener != null) notifCountListener.remove();
        String uid = session.getUid();
        if (uid == null || uid.isEmpty()) return;

        notifCountListener = FirebaseFirestore.getInstance()
                .collection(Constants.COLLECTION_NOTIFICATIONS)
                .whereEqualTo("recipientId", uid)
                .whereEqualTo("isRead", false)
                .addSnapshotListener((snap, e) -> {
                    if (binding == null) return;
                    if (e != null || snap == null) {
                        binding.tvNotifBadge.setVisibility(View.GONE);
                        return;
                    }
                    int count = snap.size();
                    if (count > 0) {
                        binding.tvNotifBadge.setText(count > 99 ? "99+" : String.valueOf(count));
                        binding.tvNotifBadge.setVisibility(View.VISIBLE);
                    } else {
                        binding.tvNotifBadge.setVisibility(View.GONE);
                    }
                });
    }

    private void loadBanners() {
        if (bannerListener != null) bannerListener.remove();
        bannerListener = FirebaseFirestore.getInstance()
                .collection("banners")
                .whereEqualTo("active", true)
                .addSnapshotListener((snap, e) -> {
                    if (binding == null || e != null || snap == null) return;
                    List<String> urls = new ArrayList<>();
                    for (var doc : snap.getDocuments()) {
                        String url = doc.getString("imageUrl");
                        if (url != null && !url.isEmpty()) urls.add(url);
                    }
                    bannerAdapter.updateBanners(urls);
                    binding.viewPagerBanner.setVisibility(
                            urls.isEmpty() ? View.GONE : View.VISIBLE);
                });
    }

    private void observeViewModel() {
        productViewModel.loadingLiveData.observe(getViewLifecycleOwner(), loading -> {
            binding.swipeRefresh.setRefreshing(Boolean.TRUE.equals(loading));
        });

        productViewModel.productsLiveData.observe(getViewLifecycleOwner(), products -> {
            Log.d(TAG, "productsLiveData changed: " + (products != null ? products.size() : "null") + " products");
            if (products != null && !products.isEmpty()) {
                featuredAdapter.updateProducts(products);
            } else {
                Log.w(TAG, "Products list is empty or null!");
            }
        });

        productViewModel.errorLiveData.observe(getViewLifecycleOwner(), error -> {
            Log.e(TAG, "Error from ViewModel: " + error);
            // Show error as toast so user can see what's happening
            ToastUtils.showLong(requireContext(), "Error: " + error);
        });

        // Wishlist toggle result
        wishlistViewModel.toggleResultLiveData.observe(getViewLifecycleOwner(), added -> {
            if (added != null) {
                ToastUtils.show(requireContext(), added
                        ? getString(R.string.added_to_wishlist)
                        : "Removed from wishlist");
            }
        });

        // Cart result
        cartViewModel.resultLiveData.observe(getViewLifecycleOwner(), ok -> {
            if (Boolean.TRUE.equals(ok)) {
                ToastUtils.show(requireContext(), getString(R.string.added_to_cart));
            }
        });
    }

    public void refresh() {
        Log.d(TAG, "refresh called");
        // Don't reload — the real-time listener is already active and auto-updates.
        // Just show the refresh indicator briefly to give visual feedback.
        binding.swipeRefresh.setRefreshing(true);
        new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
            if (binding != null) {
                binding.swipeRefresh.setRefreshing(false);
            }
        }, 800);
    }

    @Override
    public void onProductClick(Product product) {
        Intent i = new Intent(requireContext(), ProductDetailActivity.class);
        i.putExtra(Constants.KEY_PRODUCT_ID, product.getProductId());
        startActivity(i);
    }

    @Override
    public void onWishlistToggle(Product product, boolean isWishlisted) {
        wishlistViewModel.toggleWishlist(session.getUid(), product);
    }

    @Override
    public void onAddToCart(Product product) {
        cartViewModel.addToCart(session.getUid(), product, "", "", 1);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (lightSensorManager != null && lightSensorManager.isAvailable()) {
            lightSensorManager.start();
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        if (lightSensorManager != null) {
            lightSensorManager.stop();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (notifCountListener != null) {
            notifCountListener.remove();
            notifCountListener = null;
        }
        if (bannerListener != null) {
            bannerListener.remove();
            bannerListener = null;
        }
        binding = null;
    }
}
