package com.hirusha.solemate.fragment;

import android.os.Bundle;
import android.view.*;
import android.widget.*;

import com.hirusha.solemate.databinding.FragmentAdminSellersBinding;

import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.*;

import com.hirusha.solemate.R;
import com.hirusha.solemate.adapter.SellerApprovalAdapter;
import com.hirusha.solemate.listener.OnSellerActionListener;
import com.hirusha.solemate.model.Seller;
import com.hirusha.solemate.utils.ToastUtils;
import com.hirusha.solemate.viewmodel.SellerViewModel;

import java.util.ArrayList;

public class AdminSellersFragment extends Fragment implements OnSellerActionListener {

    private FragmentAdminSellersBinding binding;
    private SellerViewModel sellerViewModel;
    private SellerApprovalAdapter adapter;
    private boolean showingAll = true;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAdminSellersBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        sellerViewModel = new ViewModelProvider(this).get(SellerViewModel.class);

        adapter = new SellerApprovalAdapter(requireContext(), new ArrayList<>(), this);
        binding.rvSellers.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvSellers.setAdapter(adapter);

        sellerViewModel.loadingLiveData.observe(getViewLifecycleOwner(), l ->
                binding.progressBar.setVisibility(l ? View.VISIBLE : View.GONE));

        sellerViewModel.sellersLiveData.observe(getViewLifecycleOwner(), sellers -> {
            if (sellers != null) {
                adapter.updateSellers(sellers);
                binding.tvSellerCount.setText(sellers.size() + " seller(s)");
                binding.tvSellerCount.setVisibility(View.VISIBLE);
            }
        });

        sellerViewModel.successLiveData.observe(getViewLifecycleOwner(), ok -> {
            if (Boolean.TRUE.equals(ok)) {
                ToastUtils.show(requireContext(), getString(R.string.action_successful));
                loadSellers();
            }
        });

        sellerViewModel.errorLiveData.observe(getViewLifecycleOwner(), error ->
                ToastUtils.show(requireContext(), error));

        // Toggle button for pending/all — defaults to showing all
        binding.btnToggleView.setText("Show Pending Only");
        binding.btnToggleView.setOnClickListener(v -> {
            showingAll = !showingAll;
            binding.btnToggleView.setText(showingAll ? "Show Pending Only" : "Show All Stores");
            loadSellers();
        });

        loadSellers();
    }

    private void loadSellers() {
        if (showingAll) {
            sellerViewModel.loadAllSellers();
        } else {
            sellerViewModel.loadPendingSellers();
        }
    }

    @Override
    public void onSellerClick(Seller seller) {
        // Show store details dialog
        new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle(seller.getStoreName())
                .setMessage("Owner: " + seller.getOwnerName() + "\n"
                        + "Email: " + seller.getEmail() + "\n"
                        + "Phone: " + seller.getPhoneNumber() + "\n"
                        + "NIC: " + (seller.getNicNumber() != null ? seller.getNicNumber() : "N/A") + "\n"
                        + "Business Reg: " + (seller.getBusinessRegNumber() != null ? seller.getBusinessRegNumber() : "N/A") + "\n"
                        + "Status: " + seller.getApprovalStatus() + "\n"
                        + "Products: " + seller.getTotalProducts() + "\n"
                        + "Rating: " + seller.getRating() + "\n"
                        + "Location: " + (seller.hasLocation()
                            ? (seller.getStoreCity() != null ? seller.getStoreCity() : "Set")
                            : "Not set"))
                .setPositiveButton("OK", null)
                .show();
    }

    @Override
    public void onApprove(Seller seller) {
        sellerViewModel.approveSeller(seller.getSellerId());
    }

    @Override
    public void onReject(Seller seller) {
        sellerViewModel.rejectSeller(seller.getSellerId(), "Does not meet requirements");
    }

    @Override
    public void onSuspend(Seller seller) {
        new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle("Suspend Seller")
                .setMessage("Suspend " + seller.getStoreName() + "? Their products will be hidden.")
                .setPositiveButton("Suspend", (d, w) -> sellerViewModel.suspendSeller(seller.getSellerId()))
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
