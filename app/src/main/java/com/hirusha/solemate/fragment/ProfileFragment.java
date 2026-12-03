package com.hirusha.solemate.fragment;

import android.content.Intent;
import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.*;
import android.widget.*;

import androidx.annotation.*;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.hirusha.solemate.R;
import com.hirusha.solemate.activity.*;
import com.hirusha.solemate.utils.ImageUtils;
import com.hirusha.solemate.utils.CartReminderScheduler;
import com.hirusha.solemate.utils.SessionManager;
import com.hirusha.solemate.utils.ToastUtils;
import com.hirusha.solemate.viewmodel.AuthViewModel;

import de.hdodenhof.circleimageview.CircleImageView;

import com.hirusha.solemate.databinding.FragmentProfileBinding;

public class ProfileFragment extends Fragment {

    private FragmentProfileBinding binding;
    public static final String TAG = "ProfileFragment";
    private AuthViewModel authViewModel;
    private SessionManager session;
    private final ActivityResultLauncher<String> notificationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (session == null || binding == null) return;
                session.setCartRemindersEnabled(granted);
                binding.switchNotifications.setChecked(granted);
                if (granted) {
                    CartReminderScheduler.schedule(requireContext(), session.getUid());
                } else {
                    CartReminderScheduler.cancel(requireContext(), session.getUid());
                    ToastUtils.show(requireContext(), "Notifications are disabled for SoleMate");
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        session = SessionManager.getInstance(requireContext());
        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);
        loadProfileData(session);

        authViewModel.userLiveData.observe(getViewLifecycleOwner(), user -> {
            if (user == null) return;

            session.saveSession(user.getUid(), user.getEmail(),
                    user.getFullName(), user.getRole(), user.getPhoneNumber(),
                    user.getProfileImageUrl());
            loadProfileData(session);
        });

        binding.rowEditProfile.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), UserProfileActivity.class)));
        binding.rowOrders.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), OrderHistoryActivity.class)));
        binding.rowWishlist.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), WishlistActivity.class)));
        binding.rowAddresses.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), AddressActivity.class)));
        binding.rowNotifications.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), NotificationInboxActivity.class)));

        binding.switchNotifications.setChecked(session.areCartRemindersEnabled());
        binding.switchNotifications.setOnCheckedChangeListener((button, enabled) -> {
            if (!enabled) {
                session.setCartRemindersEnabled(false);
                CartReminderScheduler.cancel(requireContext(), session.getUid());
                return;
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                    && ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
                return;
            }
            session.setCartRemindersEnabled(true);
            CartReminderScheduler.schedule(requireContext(), session.getUid());
        });

        // Dark mode toggle
        binding.switchDarkMode.setChecked(session.isDarkMode());
        binding.switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            session.setDarkMode(isChecked);
            AppCompatDelegate.setDefaultNightMode(
                    isChecked ? AppCompatDelegate.MODE_NIGHT_YES
                              : AppCompatDelegate.MODE_NIGHT_NO);
        });

        // Logout button
        binding.btnLogout.setOnClickListener(v -> {
            CartReminderScheduler.cancel(requireContext(), session.getUid());
            authViewModel.signOut();
            session.clearSession();
            Intent intent = new Intent(requireContext(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            if (getActivity() != null) getActivity().finish();
        });
    }

    private void loadProfileData(SessionManager session) {
        binding.tvName.setText(session.getFullName());
        binding.tvEmail.setText(session.getEmail());
        binding.tvRole.setText(session.getRole());

        // Load profile image
        String profileUrl = session.getProfileImageUrl();
        if (profileUrl != null && !profileUrl.isEmpty()) {
            ImageUtils.loadCircleImage(requireContext(), profileUrl, binding.ivProfile);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (binding != null && session != null) {
            loadProfileData(session);
            if (!session.getUid().isEmpty() && authViewModel != null) {
                authViewModel.fetchCurrentUser(session.getUid());
            }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
