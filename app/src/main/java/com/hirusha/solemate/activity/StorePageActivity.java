package com.hirusha.solemate.activity;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.hirusha.solemate.R;
import com.hirusha.solemate.adapter.ProductGridAdapter;
import com.hirusha.solemate.listener.OnProductClickListener;
import com.hirusha.solemate.model.Product;
import com.hirusha.solemate.model.Seller;
import com.hirusha.solemate.utils.Constants;
import com.hirusha.solemate.utils.FormatUtils;
import com.hirusha.solemate.utils.ImageUtils;
import com.hirusha.solemate.utils.PhoneActionLauncher;
import com.hirusha.solemate.utils.SessionManager;
import com.hirusha.solemate.utils.ToastUtils;
import com.hirusha.solemate.viewmodel.CartViewModel;
import com.hirusha.solemate.viewmodel.ProductViewModel;
import com.hirusha.solemate.viewmodel.SellerViewModel;
import com.hirusha.solemate.viewmodel.WishlistViewModel;
import com.hirusha.solemate.databinding.ActivityStorePageBinding;

import java.util.ArrayList;

public class StorePageActivity extends BaseActivity
        implements OnProductClickListener, OnMapReadyCallback {

    private ActivityStorePageBinding binding;
    private ProductGridAdapter adapter;
    private SellerViewModel sellerViewModel;
    private ProductViewModel productViewModel;
    private CartViewModel cartViewModel;
    private WishlistViewModel wishlistViewModel;
    private SessionManager session;
    private GoogleMap googleMap;
    private Seller currentSeller;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityStorePageBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        sellerViewModel = new ViewModelProvider(this).get(SellerViewModel.class);
        productViewModel = new ViewModelProvider(this).get(ProductViewModel.class);
        cartViewModel = new ViewModelProvider(this).get(CartViewModel.class);
        wishlistViewModel = new ViewModelProvider(this).get(WishlistViewModel.class);
        session = SessionManager.getInstance(this);

        String sellerId = getIntent().getStringExtra(Constants.KEY_SELLER_ID);

        adapter = new ProductGridAdapter(this, new ArrayList<>(), this);
        binding.rvProducts.setLayoutManager(new GridLayoutManager(this, 2));
        binding.rvProducts.setAdapter(adapter);

        // Initialize map
        SupportMapFragment mapFragment = (SupportMapFragment)
                getSupportFragmentManager().findFragmentById(R.id.mapStore);
        if (mapFragment != null) mapFragment.getMapAsync(this);

        binding.btnBack.setOnClickListener(v -> finish());

        binding.btnCallStore.setOnClickListener(v -> PhoneActionLauncher.openDialer(
                this, currentSeller != null ? currentSeller.getPhoneNumber() : null));

        binding.btnMessageStore.setOnClickListener(v -> PhoneActionLauncher.openSmsComposer(
                this, currentSeller != null ? currentSeller.getPhoneNumber() : null, null));

        // Navigate to store
        binding.btnNavigate.setOnClickListener(v -> {
            if (currentSeller != null && currentSeller.hasLocation()) {
                Uri gmmUri = Uri.parse("google.navigation:q=" +
                        currentSeller.getStoreLatitude() + "," + currentSeller.getStoreLongitude());
                Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmUri);
                mapIntent.setPackage("com.google.android.apps.maps");
                if (mapIntent.resolveActivity(getPackageManager()) != null) {
                    startActivity(mapIntent);
                }
            } else {
                ToastUtils.show(this, "Store location not available");
            }
        });

        sellerViewModel.sellerLiveData.observe(this, this::bindSeller);
        productViewModel.productsLiveData.observe(this, products -> {
            if (products != null) {
                // Only show active/approved products on buyer side
                var approved = new ArrayList<Product>();
                for (Product p : products) {
                    if (Product.STATUS_ACTIVE.equals(p.getApprovalStatus()) && p.isActive()) {
                        approved.add(p);
                    }
                }
                adapter.updateProducts(approved);
                binding.tvProductCount.setText(String.valueOf(approved.size()));
            }
        });

        cartViewModel.resultLiveData.observe(this, ok -> {
            if (Boolean.TRUE.equals(ok)) ToastUtils.show(this, getString(R.string.added_to_cart));
        });

        if (sellerId != null) {
            sellerViewModel.loadSeller(sellerId);
            productViewModel.loadProductsBySeller(sellerId);
        }
    }

    private void bindSeller(Seller seller) {
        if (seller == null) return;
        currentSeller = seller;
        binding.tvStoreName.setText(seller.getStoreName());
        binding.tvRating.setText(FormatUtils.formatRating(seller.getRating()));
        binding.tvFollowers.setText(FormatUtils.formatCount(seller.getFollowerCount()));
        binding.tvProductCount.setText(String.valueOf(seller.getTotalProducts()));
        binding.tvDescription.setText(seller.getStoreDescription());
        boolean hasPhoneNumber = seller.getPhoneNumber() != null
                && !seller.getPhoneNumber().trim().isEmpty();
        binding.btnCallStore.setVisibility(hasPhoneNumber ? View.VISIBLE : View.GONE);
        binding.btnMessageStore.setVisibility(hasPhoneNumber ? View.VISIBLE : View.GONE);
        ImageUtils.loadImage(this, seller.getStoreBannerUrl(), binding.ivBanner);
        ImageUtils.loadCircleImage(this, seller.getStoreLogoUrl(), binding.ivLogo);

        // Location info
        if (seller.hasLocation()) {
            binding.layoutStoreMap.setVisibility(View.VISIBLE);
            binding.btnNavigate.setVisibility(View.VISIBLE);
            String locationText = seller.getStoreCity() != null && !seller.getStoreCity().isEmpty()
                    ? seller.getStoreCity()
                    + (seller.getStoreDistrict() != null ? ", " + seller.getStoreDistrict() : "")
                    : "View on map";
            binding.tvStoreLocation.setText(locationText);
            binding.tvStoreLocation.setVisibility(View.VISIBLE);

            // Update map
            if (googleMap != null) {
                LatLng pos = new LatLng(seller.getStoreLatitude(), seller.getStoreLongitude());
                googleMap.clear();
                googleMap.addMarker(new MarkerOptions().position(pos).title(seller.getStoreName()));
                googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(pos, 15f));
            }
        } else {
            binding.layoutStoreMap.setVisibility(View.GONE);
            binding.btnNavigate.setVisibility(View.GONE);
        }
    }

    @Override
    public void onMapReady(GoogleMap map) {
        googleMap = map;
        googleMap.getUiSettings().setZoomControlsEnabled(false);
        googleMap.getUiSettings().setScrollGesturesEnabled(false);
        // Default to Colombo
        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(
                new LatLng(6.9271, 79.8612), 10f));

        if (currentSeller != null && currentSeller.hasLocation()) {
            LatLng pos = new LatLng(currentSeller.getStoreLatitude(), currentSeller.getStoreLongitude());
            googleMap.addMarker(new MarkerOptions().position(pos).title(currentSeller.getStoreName()));
            googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(pos, 15f));
        }
    }

    @Override
    public void onProductClick(Product product) {
        Intent i = new Intent(this, ProductDetailActivity.class);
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
}
