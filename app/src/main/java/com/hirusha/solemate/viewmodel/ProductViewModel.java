package com.hirusha.solemate.viewmodel;

import android.app.Application;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.MutableLiveData;
import android.net.Uri;

import com.google.firebase.firestore.ListenerRegistration;
import com.hirusha.solemate.model.Product;
import com.hirusha.solemate.repository.ProductRepository;

import java.util.List;

public class ProductViewModel extends AndroidViewModel {

    private static final String TAG = "ProductViewModel";

    private final ProductRepository productRepository;

    public final MutableLiveData<List<Product>> productsLiveData = new MutableLiveData<>();
    public final MutableLiveData<Product> productLiveData = new MutableLiveData<>();
    public final MutableLiveData<String> errorLiveData = new MutableLiveData<>();
    public final MutableLiveData<Boolean> successLiveData = new MutableLiveData<>();
    public final MutableLiveData<Boolean> loadingLiveData = new MutableLiveData<>();
    public final MutableLiveData<String> imageUrlLiveData = new MutableLiveData<>();
    public final MutableLiveData<String> videoUrlLiveData = new MutableLiveData<>();

    // Store listener registrations so we can detach them
    private ListenerRegistration activeProductsListener;
    private ListenerRegistration productsByGenderListener;
    private ListenerRegistration productsBySellerListener;
    private ListenerRegistration pendingProductsListener;
    private ListenerRegistration productByIdListener;
    private ListenerRegistration allProductsListener;

    public ProductViewModel(@NonNull Application application) {
        super(application);
        productRepository = ProductRepository.getInstance();
    }

    // ───────────────────────────────────────────────────────────────
    // ACTIVE PRODUCTS — with fallback to getAllProducts
    // Real-time listener version
    // ───────────────────────────────────────────────────────────────
    public void loadActiveProducts() {
        loadingLiveData.setValue(true);
        Log.d(TAG, "loadActiveProducts called");

        // Detach previous listener if exists
        if (activeProductsListener != null) {
            activeProductsListener.remove();
        }

        activeProductsListener = productRepository.getActiveProducts(
                result -> {
                    loadingLiveData.postValue(false);
                    Log.d(TAG, "loadActiveProducts success: " + result.size() + " products");
                    if (result.isEmpty()) {
                        // Fallback: maybe the whereEqualTo query failed silently
                        // Try fetching ALL products and filter client-side
                        Log.w(TAG, "Active query returned 0 — trying fallback getAllProducts");
                        loadAllProductsAndFilterActive();
                    } else {
                        productsLiveData.postValue(result);
                    }
                },
                err -> {
                    Log.e(TAG, "loadActiveProducts error: " + err);
                    // Fallback on error too
                    loadAllProductsAndFilterActive();
                }
        );
    }

    /**
     * Fallback: fetch ALL products with NO filter, then filter in Java.
     * This works even if Firestore indexes or rules block filtered queries.
     */
    private void loadAllProductsAndFilterActive() {
        Log.d(TAG, "loadAllProductsAndFilterActive: fallback query");

        // Detach previous listener if exists
        if (allProductsListener != null) {
            allProductsListener.remove();
        }

        allProductsListener = productRepository.getAllProducts(
                result -> {
                    loadingLiveData.postValue(false);
                    Log.d(TAG, "getAllProducts returned " + result.size() + " total products");

                    // Filter active products client-side
                    java.util.List<Product> active = new java.util.ArrayList<>();
                    for (Product p : result) {
                        Log.d(TAG, "  Product: " + p.getProductName()
                                + " | status=" + p.getApprovalStatus()
                                + " | isActive=" + p.isActive());
                        if (Product.STATUS_ACTIVE.equals(p.getApprovalStatus()) && p.isActive()) {
                            active.add(p);
                        }
                    }
                    Log.d(TAG, "Filtered to " + active.size() + " active products");

                    // If still empty, show ALL products (for debugging)
                    if (active.isEmpty() && !result.isEmpty()) {
                        Log.w(TAG, "No ACTIVE products found — showing all " + result.size() + " products for now");
                        productsLiveData.postValue(result);
                    } else {
                        productsLiveData.postValue(active);
                    }
                },
                err -> {
                    loadingLiveData.postValue(false);
                    Log.e(TAG, "FALLBACK getAllProducts also FAILED: " + err);
                    errorLiveData.postValue("Could not load products: " + err);
                }
        );
    }

    // ───────────────────────────────────────────────────────────────
    // PRODUCTS BY GENDER - Real-time listener
    // ───────────────────────────────────────────────────────────────
    public void loadProductsByGender(String gender) {
        loadingLiveData.setValue(true);

        // Detach previous listener if exists
        if (productsByGenderListener != null) {
            productsByGenderListener.remove();
        }

        productsByGenderListener = productRepository.getProductsByGender(
                gender,
                result -> {
                    loadingLiveData.postValue(false);
                    productsLiveData.postValue(result);
                },
                err -> {
                    loadingLiveData.postValue(false);
                    errorLiveData.postValue(err);
                }
        );
    }

    // ───────────────────────────────────────────────────────────────
    // PRODUCTS BY SELLER - Real-time listener
    // ───────────────────────────────────────────────────────────────
    public void loadProductsBySeller(String sellerId) {
        loadingLiveData.setValue(true);

        // Detach previous listener if exists
        if (productsBySellerListener != null) {
            productsBySellerListener.remove();
        }

        productsBySellerListener = productRepository.getProductsBySeller(
                sellerId,
                result -> {
                    loadingLiveData.postValue(false);
                    productsLiveData.postValue(result);
                },
                err -> {
                    loadingLiveData.postValue(false);
                    errorLiveData.postValue(err);
                }
        );
    }

    // ───────────────────────────────────────────────────────────────
    // PENDING PRODUCTS - Real-time listener
    // ───────────────────────────────────────────────────────────────
    public void loadPendingProducts() {
        loadingLiveData.setValue(true);

        // Detach previous listener if exists
        if (pendingProductsListener != null) {
            pendingProductsListener.remove();
        }

        pendingProductsListener = productRepository.getPendingProducts(
                result -> {
                    loadingLiveData.postValue(false);
                    productsLiveData.postValue(result);
                },
                err -> {
                    loadingLiveData.postValue(false);
                    errorLiveData.postValue(err);
                }
        );
    }

    // ───────────────────────────────────────────────────────────────
    // PRODUCT BY ID - Real-time listener
    // ───────────────────────────────────────────────────────────────
    public void loadProductById(String productId) {
        loadingLiveData.setValue(true);

        // Detach previous listener if exists
        if (productByIdListener != null) {
            productByIdListener.remove();
        }

        productByIdListener = productRepository.getProductById(
                productId,
                result -> {
                    loadingLiveData.postValue(false);
                    productLiveData.postValue(result);
                },
                err -> {
                    loadingLiveData.postValue(false);
                    errorLiveData.postValue(err);
                }
        );
    }

    // ───────────────────────────────────────────────────────────────
    // ADD PRODUCT
    // ───────────────────────────────────────────────────────────────
    public void addProduct(Product product) {
        loadingLiveData.setValue(true);
        productRepository.addProduct(
                product,
                result -> {
                    loadingLiveData.postValue(false);
                    productLiveData.postValue(result);
                },
                err -> {
                    loadingLiveData.postValue(false);
                    errorLiveData.postValue(err);
                }
        );
    }

    // ───────────────────────────────────────────────────────────────
    // UPDATE PRODUCT
    // ───────────────────────────────────────────────────────────────
    public void updateProduct(Product product) {
        loadingLiveData.setValue(true);
        productRepository.updateProduct(
                product,
                success -> {
                    loadingLiveData.postValue(false);
                    successLiveData.postValue(success);
                },
                err -> {
                    loadingLiveData.postValue(false);
                    errorLiveData.postValue(err);
                }
        );
    }

    // ───────────────────────────────────────────────────────────────
    // DELETE PRODUCT
    // ───────────────────────────────────────────────────────────────
    public void deleteProduct(String productId) {
        loadingLiveData.setValue(true);
        productRepository.deleteProduct(
                productId,
                success -> {
                    loadingLiveData.postValue(false);
                    successLiveData.postValue(success);
                },
                err -> {
                    loadingLiveData.postValue(false);
                    errorLiveData.postValue(err);
                }
        );
    }

    // ───────────────────────────────────────────────────────────────
    // APPROVE PRODUCT
    // ───────────────────────────────────────────────────────────────
    public void approveProduct(String productId) {
        loadingLiveData.setValue(true);
        productRepository.approveProduct(
                productId,
                success -> {
                    loadingLiveData.postValue(false);
                    successLiveData.postValue(success);
                },
                err -> {
                    loadingLiveData.postValue(false);
                    errorLiveData.postValue(err);
                }
        );
    }

    // ───────────────────────────────────────────────────────────────
    // REJECT PRODUCT
    // ───────────────────────────────────────────────────────────────
    public void rejectProduct(String productId) {
        loadingLiveData.setValue(true);
        productRepository.rejectProduct(
                productId,
                success -> {
                    loadingLiveData.postValue(false);
                    successLiveData.postValue(success);
                },
                err -> {
                    loadingLiveData.postValue(false);
                    errorLiveData.postValue(err);
                }
        );
    }

    // ───────────────────────────────────────────────────────────────
    // UPLOAD PRODUCT IMAGE
    // ───────────────────────────────────────────────────────────────
    public void uploadProductImage(String sellerId, String fileName, byte[] data) {
        loadingLiveData.setValue(true);
        productRepository.uploadProductImage(
                sellerId,
                fileName,
                data,
                url -> {
                    loadingLiveData.postValue(false);
                    imageUrlLiveData.postValue(url);
                },
                err -> {
                    loadingLiveData.postValue(false);
                    errorLiveData.postValue(err);
                }
        );
    }

    public void uploadProductVideo(String sellerId, String fileName, Uri videoUri) {
        loadingLiveData.setValue(true);
        productRepository.uploadProductVideo(
                sellerId,
                fileName,
                videoUri,
                url -> {
                    loadingLiveData.postValue(false);
                    videoUrlLiveData.postValue(url);
                },
                err -> {
                    loadingLiveData.postValue(false);
                    errorLiveData.postValue(err);
                }
        );
    }

    // ───────────────────────────────────────────────────────────────
    // CLEANUP - Detach all listeners when ViewModel is destroyed
    // ───────────────────────────────────────────────────────────────
    @Override
    protected void onCleared() {
        super.onCleared();
        Log.d(TAG, "ProductViewModel onCleared - detaching owned listeners");

        // Detach all individual listeners
        if (activeProductsListener != null) {
            activeProductsListener.remove();
        }
        if (productsByGenderListener != null) {
            productsByGenderListener.remove();
        }
        if (productsBySellerListener != null) {
            productsBySellerListener.remove();
        }
        if (pendingProductsListener != null) {
            pendingProductsListener.remove();
        }
        if (productByIdListener != null) {
            productByIdListener.remove();
        }
        if (allProductsListener != null) {
            allProductsListener.remove();
        }

        // Do not detach repository-level listeners here. The repository is a
        // shared singleton, so another fragment may already own a newer
        // listener by the time this ViewModel is cleared.
    }
}
