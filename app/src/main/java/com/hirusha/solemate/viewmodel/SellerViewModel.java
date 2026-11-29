package com.hirusha.solemate.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.MutableLiveData;

import com.hirusha.solemate.model.Seller;
import com.hirusha.solemate.repository.SellerRepository;

import java.util.List;
import java.util.Map;

public class SellerViewModel extends AndroidViewModel {

    private final SellerRepository sellerRepository;
    public final MutableLiveData<List<Seller>> sellersLiveData = new MutableLiveData<>();
    public final MutableLiveData<Seller> sellerLiveData = new MutableLiveData<>();
    public final MutableLiveData<Boolean> successLiveData = new MutableLiveData<>();
    public final MutableLiveData<String> errorLiveData = new MutableLiveData<>();
    public final MutableLiveData<Boolean> loadingLiveData = new MutableLiveData<>();

    public SellerViewModel(@NonNull Application application) {
        super(application);
        sellerRepository = SellerRepository.getInstance();
    }

    public void registerSeller(Seller seller) {
        loadingLiveData.setValue(true);

        sellerRepository.registerSeller(
                seller,
                sellerLiveData,
                errorLiveData
        );

        loadingLiveData.postValue(false);
    }

    public void loadSeller(String sellerId) {
        sellerRepository.getSellerById(sellerId, sellerLiveData, errorLiveData);
    }

    public void loadPendingSellers() {
        sellerRepository.getPendingSellers(sellersLiveData, errorLiveData);
    }

    public void loadAllSellers() {
        sellerRepository.getAllSellers(sellersLiveData, errorLiveData);
    }

    public void approveSeller(String sellerId) {
        sellerRepository.approveSeller(sellerId, successLiveData, errorLiveData);
    }

    public void rejectSeller(String sellerId, String reason) {
        sellerRepository.rejectSeller(sellerId, reason, successLiveData, errorLiveData);
    }

    public void suspendSeller(String sellerId) {
        sellerRepository.suspendSeller(sellerId, successLiveData, errorLiveData);
    }

    public void updateStoreInfo(String sellerId, Map<String, Object> updates) {
        sellerRepository.updateStoreInfo(sellerId, updates, successLiveData, errorLiveData);
    }
}
