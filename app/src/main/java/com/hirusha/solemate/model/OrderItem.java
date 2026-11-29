package com.hirusha.solemate.model;

import com.google.firebase.firestore.IgnoreExtraProperties;

@IgnoreExtraProperties
public class OrderItem {

    private String productId;
    private String productName;
    private String brand;
    private String thumbnailUrl;
    private String selectedSize;
    private String selectedColor;
    private double unitPrice;
    private int quantity;
    private double subtotal;

    // Required no-arg constructor
    public OrderItem() {
    }

    public OrderItem(String productId, String productName, String brand,
                     String thumbnailUrl, String selectedSize,
                     String selectedColor, double unitPrice, int quantity) {
        this.productId = productId;
        this.productName = productName;
        this.brand = brand;
        this.thumbnailUrl = thumbnailUrl;
        this.selectedSize = selectedSize;
        this.selectedColor = selectedColor;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
        this.subtotal = unitPrice * quantity;
    }

    // Static factory from CartItem
    public static OrderItem fromCartItem(CartItem cartItem) {
        return new OrderItem(
                cartItem.getProductId(),
                cartItem.getProductName(),
                cartItem.getBrand(),
                cartItem.getThumbnailUrl(),
                cartItem.getSelectedSize(),
                cartItem.getSelectedColor(),
                cartItem.getUnitPrice(),
                cartItem.getQuantity()
        );
    }

    // ── Getters ──────────────────────────────────────────────────────────────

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

    public String getSelectedSize() {
        return selectedSize;
    }

    public String getSelectedColor() {
        return selectedColor;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getSubtotal() {
        return subtotal;
    }

    // ── Setters ──────────────────────────────────────────────────────────────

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

    public void setSelectedSize(String selectedSize) {
        this.selectedSize = selectedSize;
    }

    public void setSelectedColor(String selectedColor) {
        this.selectedColor = selectedColor;
    }

    public void setUnitPrice(double unitPrice) {
        this.unitPrice = unitPrice;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
    }
}
