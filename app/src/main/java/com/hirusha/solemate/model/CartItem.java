package com.hirusha.solemate.model;

public class CartItem {

    private long id;              // SQLite rowId
    private String userId;        // owner of the cart
    private String productId;
    private String productName;
    private String brand;
    private String thumbnailUrl;
    private double unitPrice;     // effective price at time of add
    private int quantity;
    private String selectedSize;
    private String selectedColor;
    private String sellerId;
    private String storeName;

    // Required no-arg constructor
    public CartItem() {
    }

    public CartItem(String userId, String productId, String productName,
                    String brand, String thumbnailUrl, double unitPrice,
                    int quantity, String selectedSize, String selectedColor,
                    String sellerId, String storeName) {
        this.userId = userId;
        this.productId = productId;
        this.productName = productName;
        this.brand = brand;
        this.thumbnailUrl = thumbnailUrl;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
        this.selectedSize = selectedSize;
        this.selectedColor = selectedColor;
        this.sellerId = sellerId;
        this.storeName = storeName;
    }

    // ── Getters ──────────────────────────────────────────────────────────────

    public long getId() {
        return id;
    }

    public String getUserId() {
        return userId;
    }

    public String getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public String getBrand() {
        return brand;
    }

    public String getThumbnailUrl() {
        return thumbnailUrl;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getSelectedSize() {
        return selectedSize;
    }

    public String getSelectedColor() {
        return selectedColor;
    }

    public String getSellerId() {
        return sellerId;
    }

    public String getStoreName() {
        return storeName;
    }

    // ── Setters ──────────────────────────────────────────────────────────────

    public void setId(long id) {
        this.id = id;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public void setThumbnailUrl(String thumbnailUrl) {
        this.thumbnailUrl = thumbnailUrl;
    }

    public void setUnitPrice(double unitPrice) {
        this.unitPrice = unitPrice;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public void setSelectedSize(String selectedSize) {
        this.selectedSize = selectedSize;
    }

    public void setSelectedColor(String selectedColor) {
        this.selectedColor = selectedColor;
    }

    public void setSellerId(String sellerId) {
        this.sellerId = sellerId;
    }

    public void setStoreName(String storeName) {
        this.storeName = storeName;
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    public double getSubtotal() {
        return unitPrice * quantity;
    }

    public void incrementQuantity() {
        this.quantity++;
    }

    public void decrementQuantity() {
        if (this.quantity > 1) this.quantity--;
    }
}
