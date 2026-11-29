package com.hirusha.solemate.activity;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.hirusha.solemate.R;
import com.hirusha.solemate.utils.SessionManager;
import com.hirusha.solemate.utils.ToastUtils;
import com.hirusha.solemate.viewmodel.SellerViewModel;
import com.hirusha.solemate.databinding.ActivityStoreLocationPickerBinding;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class StoreLocationPickerActivity extends BaseActivity implements OnMapReadyCallback {

    private ActivityStoreLocationPickerBinding binding;
    private GoogleMap googleMap;
    private SellerViewModel sellerViewModel;
    private SessionManager session;
    private FusedLocationProviderClient fusedLocationClient;

    private LatLng selectedLocation;
    private String selectedCity = "";
    private String selectedDistrict = "";

    private static final int LOCATION_PERMISSION_CODE = 1001;
    // Default: Colombo, Sri Lanka
    private static final LatLng DEFAULT_LOCATION = new LatLng(6.9271, 79.8612);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityStoreLocationPickerBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        sellerViewModel = new ViewModelProvider(this).get(SellerViewModel.class);
        session = SessionManager.getInstance(this);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        // Get existing location from intent
        double existingLat = getIntent().getDoubleExtra("latitude", 0);
        double existingLng = getIntent().getDoubleExtra("longitude", 0);
        if (existingLat != 0 && existingLng != 0) {
            selectedLocation = new LatLng(existingLat, existingLng);
        }

        SupportMapFragment mapFragment = (SupportMapFragment)
                getSupportFragmentManager().findFragmentById(R.id.map);
        if (mapFragment == null) {
            mapFragment = SupportMapFragment.newInstance();
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.map, mapFragment)
                    .commit();
        }
        mapFragment.getMapAsync(this);

        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnMyLocation.setOnClickListener(v -> goToMyLocation());
        binding.btnConfirmLocation.setOnClickListener(v -> confirmLocation());

        sellerViewModel.successLiveData.observe(this, ok -> {
            if (Boolean.TRUE.equals(ok)) {
                ToastUtils.show(this, "Store location updated!");
                Intent resultIntent = new Intent();
                resultIntent.putExtra("latitude", selectedLocation.latitude);
                resultIntent.putExtra("longitude", selectedLocation.longitude);
                setResult(RESULT_OK, resultIntent);
                finish();
            }
        });

        sellerViewModel.errorLiveData.observe(this, error ->
                ToastUtils.show(this, error));
    }

    @Override
    public void onMapReady(@NonNull GoogleMap map) {
        googleMap = map;
        googleMap.getUiSettings().setZoomControlsEnabled(true);
        googleMap.getUiSettings().setMyLocationButtonEnabled(false);
        googleMap.getUiSettings().setCompassEnabled(true);

        // Set initial position
        LatLng initialPos = selectedLocation != null ? selectedLocation : DEFAULT_LOCATION;
        float zoom = selectedLocation != null ? 16f : 12f;
        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(initialPos, zoom));

        if (selectedLocation != null) {
            googleMap.addMarker(new MarkerOptions()
                    .position(selectedLocation)
                    .title("Store Location"));
            reverseGeocode(selectedLocation);
        }

        // Allow tapping to set location
        googleMap.setOnMapClickListener(latLng -> {
            selectedLocation = latLng;
            googleMap.clear();
            googleMap.addMarker(new MarkerOptions()
                    .position(latLng)
                    .title("Store Location")
                    .draggable(true));
            googleMap.animateCamera(CameraUpdateFactory.newLatLng(latLng));
            reverseGeocode(latLng);
            binding.btnConfirmLocation.setEnabled(true);
        });

        // Enable my location layer if permission granted
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            googleMap.setMyLocationEnabled(true);
        } else {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_CODE);
        }
    }

    private void goToMyLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_CODE);
            return;
        }

        fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
            if (location != null && googleMap != null) {
                LatLng myPos = new LatLng(location.getLatitude(), location.getLongitude());
                selectedLocation = myPos;
                googleMap.clear();
                googleMap.addMarker(new MarkerOptions()
                        .position(myPos).title("Store Location"));
                googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(myPos, 16f));
                reverseGeocode(myPos);
                binding.btnConfirmLocation.setEnabled(true);
            } else {
                ToastUtils.show(this, "Unable to get current location");
            }
        });
    }

    private void reverseGeocode(LatLng latLng) {
        Geocoder geocoder = new Geocoder(this, Locale.getDefault());
        try {
            List<Address> addresses = geocoder.getFromLocation(latLng.latitude, latLng.longitude, 1);
            if (addresses != null && !addresses.isEmpty()) {
                Address addr = addresses.get(0);
                selectedCity = addr.getLocality() != null ? addr.getLocality() : "";
                selectedDistrict = addr.getSubAdminArea() != null ? addr.getSubAdminArea() : "";
                String fullAddress = addr.getAddressLine(0) != null ? addr.getAddressLine(0) : "";
                binding.tvSelectedAddress.setText(fullAddress);
                binding.tvSelectedAddress.setVisibility(View.VISIBLE);
            }
        } catch (IOException e) {
            binding.tvSelectedAddress.setText(
                    String.format(Locale.getDefault(), "%.5f, %.5f", latLng.latitude, latLng.longitude));
            binding.tvSelectedAddress.setVisibility(View.VISIBLE);
        }
    }

    private void confirmLocation() {
        if (selectedLocation == null) {
            ToastUtils.show(this, "Please tap the map to select your store location");
            return;
        }

        Map<String, Object> updates = new HashMap<>();
        updates.put("storeLatitude", selectedLocation.latitude);
        updates.put("storeLongitude", selectedLocation.longitude);
        updates.put("storeCity", selectedCity);
        updates.put("storeDistrict", selectedDistrict);

        sellerViewModel.updateStoreInfo(session.getUid(), updates);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_CODE && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            if (googleMap != null) {
                try {
                    googleMap.setMyLocationEnabled(true);
                } catch (SecurityException ignored) {}
            }
        }
    }
}
