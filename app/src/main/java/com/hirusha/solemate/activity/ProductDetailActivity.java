package com.hirusha.solemate.activity;

import android.content.Intent;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.MediaController;

import com.hirusha.solemate.databinding.ActivityProductDetailBinding;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.chip.Chip;
import com.hirusha.solemate.R;
import com.hirusha.solemate.adapter.ProductImageAdapter;
import com.hirusha.solemate.model.Product;
import com.hirusha.solemate.utils.Constants;
import com.hirusha.solemate.utils.FormatUtils;
import com.hirusha.solemate.utils.GyroscopeSensorManager;
import com.hirusha.solemate.utils.SessionManager;
import com.hirusha.solemate.utils.ToastUtils;
import com.hirusha.solemate.viewmodel.CartViewModel;
import com.hirusha.solemate.viewmodel.ProductViewModel;
import com.hirusha.solemate.viewmodel.WishlistViewModel;

public class ProductDetailActivity extends BaseActivity {

    private ActivityProductDetailBinding binding;
    private ProductViewModel productViewModel;
    private CartViewModel cartViewModel;
    private WishlistViewModel wishlistViewModel;
    private SessionManager session;
    private GyroscopeSensorManager gyroscopeSensorManager;

    private Product currentProduct;
    private String selectedSize = "";
    private String selectedColor = "";
    private boolean isInWishlist = false;
    private String boundVideoUrl = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProductDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        productViewModel = new ViewModelProvider(this).get(ProductViewModel.class);
        cartViewModel = new ViewModelProvider(this).get(CartViewModel.class);
        wishlistViewModel = new ViewModelProvider(this).get(WishlistViewModel.class);
        session = SessionManager.getInstance(this);

        // Gyroscope for tilt-to-scroll image carousel
        gyroscopeSensorManager = new GyroscopeSensorManager(this);
        if (gyroscopeSensorManager.isAvailable()) {
            gyroscopeSensorManager.setOnTiltListener(new GyroscopeSensorManager.OnTiltListener() {
                @Override
                public void onTiltLeft() {
                    int current = binding.viewPagerImages.getCurrentItem();
                    if (current > 0) {
                        binding.viewPagerImages.setCurrentItem(current - 1, true);
                    }
                }

                @Override
                public void onTiltRight() {
                    int current = binding.viewPagerImages.getCurrentItem();
                    if (currentProduct != null && current < currentProduct.getImageUrls().size() - 1) {
                        binding.viewPagerImages.setCurrentItem(current + 1, true);
                    }
                }

                @Override
                public void onTiltValues(float x, float y, float z) {
                    // Could add parallax effect here
                }
            });
        }

        String productId = getIntent().getStringExtra(Constants.KEY_PRODUCT_ID);
        if (productId != null) {
            productViewModel.loadProductById(productId);
            // Check wishlist state
            wishlistViewModel.checkWishlist(session.getUid(), productId);
        }

        observeViewModel();
        setupListeners();
    }

    private void observeViewModel() {
        productViewModel.productLiveData.observe(this, product -> {
            if (product == null) return;
            currentProduct = product;
            bindProduct(product);
        });

        productViewModel.errorLiveData.observe(this, error ->
                ToastUtils.show(this, error));

        cartViewModel.resultLiveData.observe(this, result -> {
            if (Boolean.TRUE.equals(result)) {
                ToastUtils.show(this, getString(R.string.added_to_cart));
            }
        });

        cartViewModel.errorLiveData.observe(this, error ->
                ToastUtils.show(this, error));

        // Wishlist state
        wishlistViewModel.isInWishlistLiveData.observe(this, inWishlist -> {
            isInWishlist = Boolean.TRUE.equals(inWishlist);
            updateWishlistButton();
        });

        wishlistViewModel.toggleResultLiveData.observe(this, added -> {
            if (added != null) {
                isInWishlist = added;
                updateWishlistButton();
                ToastUtils.show(this, added
                        ? getString(R.string.added_to_wishlist)
                        : "Removed from wishlist");
            }
        });
    }

    private void updateWishlistButton() {
        binding.btnWishlist.setImageResource(isInWishlist
                ? android.R.drawable.btn_star_big_on
                : android.R.drawable.btn_star_big_off);
    }

    private void bindProduct(Product product) {
        // Image carousel
        ProductImageAdapter imgAdapter = new ProductImageAdapter(this, product.getImageUrls());
        binding.viewPagerImages.setAdapter(imgAdapter);
        binding.dotsIndicator.attachTo(binding.viewPagerImages);

        binding.tvProductName.setText(product.getProductName());
        binding.tvBrand.setText(product.getBrand());
        binding.tvPrice.setText(FormatUtils.formatPrice(product.getEffectivePrice()));
        binding.tvRating.setText(FormatUtils.formatRating(product.getRating()));
        binding.tvReviewCount.setText(getString(R.string.review_count, product.getTotalReviews()));
        binding.tvDescription.setText(product.getDescription());
        binding.ratingBar.setRating(product.getRating() > 0 ? (float) product.getRating() : 0f);

        String videoUrl = product.getVideoUrl();
        if (videoUrl != null && !videoUrl.trim().isEmpty()) {
            binding.layoutProductVideo.setVisibility(View.VISIBLE);
            if (!videoUrl.equals(boundVideoUrl)) {
                boundVideoUrl = videoUrl;
                MediaController controller = new MediaController(this);
                controller.setAnchorView(binding.productVideoView);
                binding.productVideoView.setMediaController(controller);
                binding.productVideoView.setOnErrorListener((MediaPlayer player, int what, int extra) -> {
                    ToastUtils.show(this, "Unable to play this product video");
                    return true;
                });
                binding.productVideoView.setVideoURI(Uri.parse(videoUrl));
            }
        } else {
            boundVideoUrl = "";
            binding.layoutProductVideo.setVisibility(View.GONE);
            binding.productVideoView.stopPlayback();
        }

        binding.tvStockStatus.setText(product.isInStock()
                ? getString(R.string.in_stock) : getString(R.string.out_of_stock));
        binding.tvStockStatus.setTextColor(getColor(product.isInStock()
                ? R.color.colorSuccess : R.color.colorError));

        binding.btnAddToCart.setEnabled(product.isInStock());

        // Size chips
        binding.chipGroupSizes.removeAllViews();
        for (String size : product.getAvailableSizes()) {
            Chip chip = new Chip(this);
            chip.setText(size);
            chip.setCheckable(true);
            chip.setChipBackgroundColorResource(R.color.chip_state);
            chip.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isChecked) selectedSize = size;
            });
            binding.chipGroupSizes.addView(chip);
        }

        // Color chips
        binding.chipGroupColors.removeAllViews();
        for (String color : product.getAvailableColors()) {
            Chip chip = new Chip(this);
            chip.setText(color);
            chip.setCheckable(true);
            chip.setChipBackgroundColorResource(R.color.chip_state);
            chip.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isChecked) selectedColor = color;
            });
            binding.chipGroupColors.addView(chip);
        }
    }

    private void setupListeners() {
        binding.btnBack.setOnClickListener(v -> finish());

        binding.btnAddToCart.setOnClickListener(v -> {
            if (currentProduct == null) return;
            if (selectedSize.isEmpty() && !currentProduct.getAvailableSizes().isEmpty()) {
                ToastUtils.show(this, getString(R.string.please_select_size));
                return;
            }
            if (selectedColor.isEmpty() && !currentProduct.getAvailableColors().isEmpty()) {
                ToastUtils.show(this, getString(R.string.please_select_color));
                return;
            }
            cartViewModel.addToCart(session.getUid(), currentProduct,
                    selectedSize, selectedColor, 1);
        });

        binding.btnVisitStore.setOnClickListener(v -> {
            if (currentProduct == null) return;
            Intent intent = new Intent(this, StorePageActivity.class);
            intent.putExtra(Constants.KEY_SELLER_ID, currentProduct.getSellerId());
            startActivity(intent);
        });

        binding.btnShare.setOnClickListener(v -> {
            if (currentProduct == null) return;
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_TEXT,
                    "Check out " + currentProduct.getProductName() + " on SoleMate!");
            startActivity(Intent.createChooser(shareIntent, getString(R.string.share_via)));
        });

        binding.btnWishlist.setOnClickListener(v -> {
            if (currentProduct == null) return;
            wishlistViewModel.toggleWishlist(session.getUid(), currentProduct);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (gyroscopeSensorManager.isAvailable()) {
            gyroscopeSensorManager.start();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        gyroscopeSensorManager.stop();
        if (binding.productVideoView.isPlaying()) binding.productVideoView.pause();
    }

    @Override
    protected void onDestroy() {
        binding.productVideoView.stopPlayback();
        super.onDestroy();
    }
}
