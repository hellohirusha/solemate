package com.hirusha.solemate.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.MutableLiveData;

import com.hirusha.solemate.model.User;
import com.hirusha.solemate.repository.AuthRepository;

public class AuthViewModel extends AndroidViewModel {

    private final AuthRepository authRepository;
    public final MutableLiveData<User> userLiveData = new MutableLiveData<>();
    public final MutableLiveData<String> errorLiveData = new MutableLiveData<>();
    public final MutableLiveData<Boolean> successLiveData = new MutableLiveData<>();
    public final MutableLiveData<Boolean> loadingLiveData = new MutableLiveData<>();

    public AuthViewModel(@NonNull Application application) {
        super(application);
        authRepository = AuthRepository.getInstance();
    }

    public void register(String email, String password, String fullName,
                         String phone, String role) {
        loadingLiveData.setValue(true);

        // loadingLiveData is passed in so the repository sets it false
        // only after the full Firebase chain completes (not immediately after launch).
        authRepository.register(
                email,
                password,
                fullName,
                phone,
                role,
                userLiveData,
                errorLiveData,
                loadingLiveData
        );
    }

    public void login(String email, String password) {
        loadingLiveData.setValue(true);

        // Login chains into fetchUser internally; loadingLiveData stays true
        // until fetchUser's success or failure callback fires.
        authRepository.login(
                email,
                password,
                userLiveData,
                errorLiveData,
                loadingLiveData
        );
    }

    public void fetchCurrentUser(String uid) {
        authRepository.fetchUser(uid, userLiveData, errorLiveData);
    }

    public void sendPasswordReset(String email) {
        authRepository.sendPasswordReset(email, successLiveData, errorLiveData);
    }

    public void updateProfile(String uid, String fullName, String phone, String profileImageUrl) {
        authRepository.updateProfile(uid, fullName, phone, profileImageUrl,
                successLiveData, errorLiveData);
    }

    public void signOut() {
        authRepository.signOut();
    }

    public boolean isLoggedIn() {
        return authRepository.getCurrentUser() != null;
    }
}