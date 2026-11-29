package com.hirusha.solemate.activity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.hirusha.solemate.R;
import com.hirusha.solemate.databinding.ActivityAddressBinding;
import com.hirusha.solemate.model.Address;
import com.hirusha.solemate.utils.Constants;
import com.hirusha.solemate.utils.SessionManager;
import com.hirusha.solemate.utils.ToastUtils;

import java.util.ArrayList;
import java.util.List;

public class AddressActivity extends BaseActivity {

    private static final String TAG = "AddressActivity";
    private ActivityAddressBinding binding;
    private SessionManager session;
    private ListenerRegistration addressListener;
    private List<Address> savedAddresses = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddressBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        session = SessionManager.getInstance(this);

        binding.btnBack.setOnClickListener(v -> finish());

        binding.btnSave.setOnClickListener(v -> saveAddress());

        loadSavedAddresses();
    }

    private void loadSavedAddresses() {
        String uid = session.getUid();
        if (uid.isEmpty()) return;

        addressListener = FirebaseFirestore.getInstance()
                .collection(Constants.COLLECTION_ADDRESSES)
                .whereEqualTo("userId", uid)
                .addSnapshotListener((snap, e) -> {
                    if (e != null) {
                        Log.e(TAG, "Failed to load addresses", e);
                        return;
                    }
                    savedAddresses.clear();
                    if (snap != null) {
                        for (var doc : snap.getDocuments()) {
                            Address addr = doc.toObject(Address.class);
                            if (addr != null) {
                                addr.setAddressId(doc.getId());
                                savedAddresses.add(addr);
                            }
                        }
                    }
                    displaySavedAddresses();
                });
    }

    private void displaySavedAddresses() {
        binding.layoutSavedAddresses.removeAllViews();

        if (savedAddresses.isEmpty()) {
            binding.tvSavedLabel.setVisibility(View.GONE);
            return;
        }

        binding.tvSavedLabel.setVisibility(View.VISIBLE);

        for (Address addr : savedAddresses) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.VERTICAL);
            row.setPadding(32, 24, 32, 24);
            row.setBackgroundResource(R.drawable.bg_card_rounded);

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            params.bottomMargin = 16;
            row.setLayoutParams(params);

            TextView tvLabel = new TextView(this);
            tvLabel.setText(addr.getLabel() != null ? addr.getLabel() : "Address");
            tvLabel.setTextSize(15);
            tvLabel.setTextColor(getColor(R.color.colorTextPrimary));
            tvLabel.setTypeface(null, android.graphics.Typeface.BOLD);
            row.addView(tvLabel);

            TextView tvAddr = new TextView(this);
            tvAddr.setText(addr.getFormattedAddress());
            tvAddr.setTextSize(13);
            tvAddr.setTextColor(getColor(R.color.colorTextSecondary));
            tvAddr.setPadding(0, 8, 0, 0);
            row.addView(tvAddr);

            TextView tvPhone = new TextView(this);
            tvPhone.setText(addr.getPhoneNumber());
            tvPhone.setTextSize(12);
            tvPhone.setTextColor(getColor(R.color.colorTextHint));
            tvPhone.setPadding(0, 4, 0, 0);
            row.addView(tvPhone);

            // Tap to select this address (return to checkout)
            row.setOnClickListener(v -> {
                Intent result = new Intent();
                result.putExtra(Constants.KEY_ADDRESS, addr);
                setResult(RESULT_OK, result);
                finish();
            });

            row.setClickable(true);
            row.setFocusable(true);
            row.setBackground(getDrawable(R.drawable.bg_card_rounded));

            binding.layoutSavedAddresses.addView(row);
        }
    }

    private void saveAddress() {
        String fullName = getText(binding.etFullName);
        String phone = getText(binding.etPhone);
        String line1 = getText(binding.etLine1);
        String city = getText(binding.etCity);

        if (fullName.isEmpty() || line1.isEmpty() || city.isEmpty()) {
            ToastUtils.show(this, getString(R.string.fill_all_fields));
            return;
        }

        binding.btnSave.setEnabled(false);

        String uid = session.getUid();
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        DocumentReference ref = db.collection(Constants.COLLECTION_ADDRESSES).document();

        Address address = new Address(
                ref.getId(), uid, "Home",
                fullName, phone,
                line1, city,
                getText(binding.etDistrict), getText(binding.etPostal));
        address.setAddressLine2(getText(binding.etLine2));

        ref.set(address)
                .addOnSuccessListener(v -> {
                    binding.btnSave.setEnabled(true);
                    ToastUtils.show(this, "Address saved!");

                    // Clear the form
                    binding.etFullName.setText("");
                    binding.etPhone.setText("");
                    binding.etLine1.setText("");
                    binding.etLine2.setText("");
                    binding.etCity.setText("");
                    binding.etDistrict.setText("");
                    binding.etPostal.setText("");

                    // Also return this address to caller (for checkout flow)
                    Intent result = new Intent();
                    result.putExtra(Constants.KEY_ADDRESS, address);
                    setResult(RESULT_OK, result);
                })
                .addOnFailureListener(e -> {
                    binding.btnSave.setEnabled(true);
                    Log.e(TAG, "Failed to save address", e);
                    ToastUtils.show(this, "Failed to save: " + e.getMessage());
                });
    }

    private String getText(com.google.android.material.textfield.TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (addressListener != null) addressListener.remove();
    }
}
