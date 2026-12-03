package com.hirusha.solemate.activity;

import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;

import com.hirusha.solemate.databinding.ActivityOrderTrackingBinding;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.PolylineOptions;
import com.hirusha.solemate.R;
import com.hirusha.solemate.model.Address;
import com.hirusha.solemate.model.Order;
import com.hirusha.solemate.utils.Constants;
import com.hirusha.solemate.utils.PhoneActionLauncher;
import com.hirusha.solemate.utils.FormatUtils;
import com.hirusha.solemate.utils.ProximitySensorManager;
import com.hirusha.solemate.utils.ToastUtils;
import com.hirusha.solemate.viewmodel.OrderViewModel;
import com.hirusha.solemate.viewmodel.SellerViewModel;

public class OrderTrackingActivity extends BaseActivity implements OnMapReadyCallback {

    private ActivityOrderTrackingBinding binding;
    private GoogleMap googleMap;
    private OrderViewModel orderViewModel;
    private SellerViewModel sellerViewModel;
    private ProximitySensorManager proximitySensorManager;

    private String orderId;
    private Order currentOrder;
    private LatLng storeLocation;
    private LatLng deliveryLocation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityOrderTrackingBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        orderViewModel = new ViewModelProvider(this).get(OrderViewModel.class);
        sellerViewModel = new ViewModelProvider(this).get(SellerViewModel.class);
        proximitySensorManager = new ProximitySensorManager(this);
        binding.switchProximityDimming.setVisibility(
                proximitySensorManager.isAvailable() ? View.VISIBLE : View.GONE);

        orderId = getIntent().getStringExtra(Constants.KEY_ORDER_ID);
        if (orderId != null) {
            orderViewModel.watchOrder(orderId);
        }

        SupportMapFragment mapFragment = (SupportMapFragment)
                getSupportFragmentManager().findFragmentById(R.id.map);
        if (mapFragment != null) mapFragment.getMapAsync(this);

        observeViewModel();
        setupListeners();
    }

    private void observeViewModel() {
        orderViewModel.orderLiveData.observe(this, order -> {
            if (order == null) return;
            currentOrder = order;
            bindOrder(order);

            // Load seller info for store location
            if (order.getSellerId() != null) {
                sellerViewModel.loadSeller(order.getSellerId());
            }
        });

        sellerViewModel.sellerLiveData.observe(this, seller -> {
            if (seller != null && seller.hasLocation()) {
                storeLocation = new LatLng(seller.getStoreLatitude(), seller.getStoreLongitude());
                updateMapMarkers();
            }
        });

        orderViewModel.errorLiveData.observe(this, error ->
                ToastUtils.show(this, error));
    }

    private void bindOrder(Order order) {
        binding.tvOrderId.setText(getString(R.string.order_id_label,
                order.getOrderId().substring(0, Math.min(8, order.getOrderId().length())).toUpperCase()));
        binding.tvOrderStatus.setText(order.getOrderStatus().replace("_", " "));
        binding.tvStoreName.setText(order.getStoreName());
        binding.tvPlacedDate.setText(FormatUtils.formatDateTime(order.getPlacedAt()));

        // Payment status
        binding.tvPaymentStatus.setText("Payment: " + order.getPaymentStatus());
        binding.tvPaymentStatus.setTextColor(getColor(
                Order.PAYMENT_PAID.equals(order.getPaymentStatus()) ?
                        R.color.colorSuccess : R.color.colorWarning));

        // Order total
        binding.tvOrderTotal.setText(FormatUtils.formatPrice(order.getTotal()));

        // Item count
        binding.tvItemCount.setText(order.getItemCount() + " item(s)");

        // Rider info
        boolean hasRider = order.getRiderName() != null && !order.getRiderName().isEmpty();
        binding.tvRiderName.setVisibility(hasRider ? View.VISIBLE : View.GONE);
        boolean hasRiderPhone = order.getRiderPhone() != null
                && !order.getRiderPhone().trim().isEmpty();
        binding.btnCallRider.setVisibility(hasRider && hasRiderPhone ? View.VISIBLE : View.GONE);
        binding.btnMessage.setVisibility(hasRider && hasRiderPhone ? View.VISIBLE : View.GONE);
        if (hasRider) {
            binding.tvRiderName.setText("Rider: " + order.getRiderName());
        }

        // Estimated delivery info
        if (order.isShipped()) {
            binding.tvEstimatedDelivery.setVisibility(View.VISIBLE);
            binding.tvEstimatedDelivery.setText("Your order is on the way!");
        } else if (order.isDelivered()) {
            binding.tvEstimatedDelivery.setVisibility(View.VISIBLE);
            binding.tvEstimatedDelivery.setText("Order delivered!");
        } else {
            binding.tvEstimatedDelivery.setVisibility(View.GONE);
        }

        // Delivery address
        Address addr = order.getDeliveryAddress();
        if (addr != null) {
            deliveryLocation = new LatLng(addr.getLatitude(), addr.getLongitude());
            binding.tvDeliveryAddress.setText(addr.getFormattedAddress());
            binding.tvDeliveryAddress.setVisibility(View.VISIBLE);
        }

        updateTimeline(order.getOrderStatus());
        updateMapMarkers();
    }

    private void updateMapMarkers() {
        if (googleMap == null) return;
        googleMap.clear();

        LatLngBounds.Builder boundsBuilder = new LatLngBounds.Builder();
        boolean hasPoints = false;

        // Store marker (green)
        if (storeLocation != null) {
            googleMap.addMarker(new MarkerOptions()
                    .position(storeLocation)
                    .title("Store: " + (currentOrder != null ? currentOrder.getStoreName() : "Store"))
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN)));
            boundsBuilder.include(storeLocation);
            hasPoints = true;
        }

        // Delivery address marker (red)
        if (deliveryLocation != null && deliveryLocation.latitude != 0) {
            googleMap.addMarker(new MarkerOptions()
                    .position(deliveryLocation)
                    .title("Delivery Address")
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED)));
            boundsBuilder.include(deliveryLocation);
            hasPoints = true;
        }

        // Rider marker (blue) — live tracking
        if (currentOrder != null && currentOrder.getRiderLatitude() != 0) {
            LatLng riderPos = new LatLng(currentOrder.getRiderLatitude(), currentOrder.getRiderLongitude());
            googleMap.addMarker(new MarkerOptions()
                    .position(riderPos)
                    .title(getString(R.string.delivery_rider))
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)));
            boundsBuilder.include(riderPos);
            hasPoints = true;

            // Draw route line from rider to delivery
            if (deliveryLocation != null && deliveryLocation.latitude != 0) {
                googleMap.addPolyline(new PolylineOptions()
                        .add(riderPos, deliveryLocation)
                        .width(5f)
                        .color(Color.parseColor("#2980B9"))
                        .geodesic(true));

                // Calculate and show distance
                float[] results = new float[1];
                android.location.Location.distanceBetween(
                        riderPos.latitude, riderPos.longitude,
                        deliveryLocation.latitude, deliveryLocation.longitude, results);
                float distanceKm = results[0] / 1000f;
                int estimatedMinutes = (int) (distanceKm * 3); // ~20km/h avg
                binding.tvEstimatedDelivery.setText(
                        String.format("Rider is %.1f km away (~%d min)", distanceKm, estimatedMinutes));
                binding.tvEstimatedDelivery.setVisibility(View.VISIBLE);
            }
        }

        // Draw route line from store to delivery
        if (storeLocation != null && deliveryLocation != null && deliveryLocation.latitude != 0) {
            googleMap.addPolyline(new PolylineOptions()
                    .add(storeLocation, deliveryLocation)
                    .width(3f)
                    .color(Color.parseColor("#C0622A"))
                    .pattern(java.util.Arrays.asList(
                            new com.google.android.gms.maps.model.Dash(20),
                            new com.google.android.gms.maps.model.Gap(10)))
                    .geodesic(true));
        }

        // Fit all markers
        if (hasPoints) {
            try {
                googleMap.animateCamera(CameraUpdateFactory.newLatLngBounds(
                        boundsBuilder.build(), 100));
            } catch (Exception e) {
                // Fallback to a single point
                if (storeLocation != null) {
                    googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(storeLocation, 14f));
                }
            }
        }
    }

    private void updateTimeline(String status) {
        int activeStep = statusToStep(status);
        View[] dotViews = {binding.dotStep1, binding.dotStep2, binding.dotStep3,
                binding.dotStep4, binding.dotStep5};
        for (int i = 0; i < dotViews.length; i++) {
            dotViews[i].setBackgroundResource(
                    i < activeStep ? R.drawable.ic_step_done : R.drawable.ic_step_pending);
        }
    }

    private int statusToStep(String status) {
        switch (status) {
            case Order.STATUS_PLACED: return 1;
            case Order.STATUS_ACCEPTED:
            case Order.STATUS_PROCESSING: return 2;
            case Order.STATUS_SHIPPED: return 3;
            case Order.STATUS_OUT_FOR_DELIVERY: return 4;
            case Order.STATUS_DELIVERED: return 5;
            default: return 1;
        }
    }

    private void setupListeners() {
        binding.btnBack.setOnClickListener(v -> finish());

        binding.switchProximityDimming.setOnCheckedChangeListener((button, enabled) -> {
            if (enabled) proximitySensorManager.start();
            else proximitySensorManager.stop();
        });

        binding.btnCallRider.setOnClickListener(v -> {
            PhoneActionLauncher.openDialer(this,
                    currentOrder != null ? currentOrder.getRiderPhone() : null);
        });

        binding.btnMessage.setOnClickListener(v -> {
            PhoneActionLauncher.openSmsComposer(this,
                    currentOrder != null ? currentOrder.getRiderPhone() : null,
                    getString(R.string.sms_rider_message));
        });

        // Navigate to store in Google Maps
        binding.btnNavigateStore.setOnClickListener(v -> {
            if (storeLocation == null) {
                ToastUtils.show(this, "Store location not available");
                return;
            }
            Uri gmmUri = Uri.parse("google.navigation:q=" +
                    storeLocation.latitude + "," + storeLocation.longitude);
            Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmUri);
            mapIntent.setPackage("com.google.android.apps.maps");
            if (mapIntent.resolveActivity(getPackageManager()) != null) {
                startActivity(mapIntent);
            }
        });
    }

    @Override
    public void onMapReady(GoogleMap map) {
        googleMap = map;
        googleMap.getUiSettings().setZoomControlsEnabled(true);
        googleMap.getUiSettings().setMyLocationButtonEnabled(false);
        googleMap.getUiSettings().setMapToolbarEnabled(true);

        // Default center: Colombo
        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(
                new LatLng(6.9271, 79.8612), 12f));

        if (currentOrder != null) updateMapMarkers();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (binding.switchProximityDimming.isChecked()) proximitySensorManager.start();
    }

    @Override
    protected void onPause() {
        proximitySensorManager.stop();
        super.onPause();
    }
}
