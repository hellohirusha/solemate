package com.hirusha.solemate.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.*;

import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.*;

import com.hirusha.solemate.R;
import com.hirusha.solemate.activity.ProductDetailActivity;
import com.hirusha.solemate.adapter.WishlistItemAdapter;
import com.hirusha.solemate.model.WishlistItem;
import com.hirusha.solemate.utils.*;
import com.hirusha.solemate.viewmodel.CartViewModel;
import com.hirusha.solemate.viewmodel.ProductViewModel;
import com.hirusha.solemate.viewmodel.WishlistViewModel;
import com.hirusha.solemate.databinding.FragmentWishlistBinding;

import java.util.ArrayList;

public class WishlistFragment extends Fragment implements WishlistItemAdapter.OnWishlistItemListener {

    private FragmentWishlistBinding binding;
    public static final String TAG = "WishlistFragment";

    private WishlistViewModel wishlistViewModel;
    private CartViewModel cartViewModel;
    private ProductViewModel productViewModel;
    private WishlistItemAdapter adapter;
    private SessionManager session;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentWishlistBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        session = SessionManager.getInstance(requireContext());
        wishlistViewModel = new ViewModelProvider(this).get(WishlistViewModel.class);
        cartViewModel = new ViewModelProvider(requireActivity()).get(CartViewModel.class);
        productViewModel = new ViewModelProvider(this).get(ProductViewModel.class);

        adapter = new WishlistItemAdapter(requireContext(), new ArrayList<>(), this);
        binding.rvWishlist.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvWishlist.setAdapter(adapter);

        wishlistViewModel.wishlistItemsLiveData.observe(getViewLifecycleOwner(), items -> {
            boolean empty = items == null || items.isEmpty();
            binding.rvWishlist.setVisibility(empty ? View.GONE : View.VISIBLE);
            if (!empty) adapter.updateItems(items);
        });

        wishlistViewModel.removeResultLiveData.observe(getViewLifecycleOwner(), ok -> {
            if (Boolean.TRUE.equals(ok)) {
                ToastUtils.show(requireContext(), "Removed from wishlist");
            }
        });

        wishlistViewModel.errorLiveData.observe(getViewLifecycleOwner(), error ->
                ToastUtils.show(requireContext(), error));

        wishlistViewModel.loadWishlist(session.getUid());
    }

    @Override
    public void onItemClick(WishlistItem item) {
        Intent i = new Intent(requireContext(), ProductDetailActivity.class);
        i.putExtra(Constants.KEY_PRODUCT_ID, item.getProductId());
        startActivity(i);
    }

    @Override
    public void onRemove(WishlistItem item) {
        wishlistViewModel.removeFromWishlist(item.getWishlistItemId());
    }

    @Override
    public void onAddToCart(WishlistItem item) {
        // Load the product first, then add to cart
        productViewModel.loadProductById(item.getProductId());
        productViewModel.productLiveData.observe(getViewLifecycleOwner(), product -> {
            if (product != null) {
                cartViewModel.addToCart(session.getUid(), product, "", "", 1);
                ToastUtils.show(requireContext(), getString(R.string.added_to_cart));
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
