package com.hirusha.solemate.model;

import com.google.firebase.firestore.IgnoreExtraProperties;
import com.google.firebase.firestore.ServerTimestamp;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@IgnoreExtraProperties
public class Order {

    public static final String STATUS_PLACED = "PLACED";
    public static final String STATUS_ACCEPTED = "ACCEPTED";
    public static final String STATUS_PROCESSING = "PROCESSING";
    public static final String STATUS_SHIPPED = "SHIPPED";
    public static final String STATUS_OUT_FOR_DELIVERY = "OUT_FOR_DELIVERY";
    public static final String STATUS_DELIVERED = "DELIVERED";
    public static final String STATUS_REJECTED = "REJECTED";
    public static final String STATUS_CANCELLED = "CANCELLED";
    public static final String STATUS_REFUNDED = "REFUNDED";

    public static final String PAYMENT_PENDING = "PENDING";
    public static final String PAYMENT_PAID = "PAID";
    public static final String PAYMENT_FAILED = "FAILED";
    public static final String PAYMENT_REFUNDED = "REFUNDED";

    private String orderId;
    private String buyerId;
    private String buyerName;
    private String buyerPhone;
    private String sellerId;
    private String storeName;

    private List<OrderItem> items;

    private Address deliveryAddress;
    private String paymentMethod;
    private String paymentStatus;
    private String payHereOrderId;
    private String promoCode;
    private double subtotal;
    private double discount;
    private double deliveryFee;
    private double total;

    private String orderStatus;
    private String rejectionReason;

    // Tracking
    private String riderName;
    private String riderPhone;
    private double riderLatitude;
    private double riderLongitude;
    private String trackingNote;

    @ServerTimestamp
    private Date placedAt;
    private Date acceptedAt;
    private Date shippedAt;
    private Date deliveredAt;

    @ServerTimestamp
    private Date updatedAt;

    // Required no-arg constructor
    public Order() {
        items = new ArrayList<>();
    }

    // ── Getters ──────────────────────────────────────────────────────────────

    public String getOrderId() {
        return orderId;
    }

    public String getBuyerId() {
        return buyerId;
    }

    public String getBuyerName() {
        return buyerName;
    }

    public String getBuyerPhone() {
        return buyerPhone;
    }

    public String getSellerId() {
        return sellerId;
    }

    public String getStoreName() {
        return storeName;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public Address getDeliveryAddress() {
        return deliveryAddress;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public String getPayHereOrderId() {
        return payHereOrderId;
    }

    public String getPromoCode() {
        return promoCode;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public double getDiscount() {
        return discount;
    }

    public double getDeliveryFee() {
        return deliveryFee;
    }

    public double getTotal() {
        return total;
    }

    public String getOrderStatus() {
        return orderStatus;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public String getRiderName() {
        return riderName;
    }

    public String getRiderPhone() {
        return riderPhone;
    }

    public double getRiderLatitude() {
        return riderLatitude;
    }

    public double getRiderLongitude() {
        return riderLongitude;
    }

    public String getTrackingNote() {
        return trackingNote;
    }

    public Date getPlacedAt() {
        return placedAt;
    }

    public Date getAcceptedAt() {
        return acceptedAt;
    }

    public Date getShippedAt() {
        return shippedAt;
    }

    public Date getDeliveredAt() {
        return deliveredAt;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    // ── Setters ──────────────────────────────────────────────────────────────

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public void setBuyerId(String buyerId) {
        this.buyerId = buyerId;
    }

    public void setBuyerName(String buyerName) {
        this.buyerName = buyerName;
    }

    public void setBuyerPhone(String buyerPhone) {
        this.buyerPhone = buyerPhone;
    }

    public void setSellerId(String sellerId) {
        this.sellerId = sellerId;
    }

    public void setStoreName(String storeName) {
        this.storeName = storeName;
    }

    public void setItems(List<OrderItem> items) {
        this.items = items;
    }

    public void setDeliveryAddress(Address address) {
        this.deliveryAddress = address;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public void setPayHereOrderId(String payHereOrderId) {
        this.payHereOrderId = payHereOrderId;
    }

    public void setPromoCode(String promoCode) {
        this.promoCode = promoCode;
    }

    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
    }

    public void setDiscount(double discount) {
        this.discount = discount;
    }

    public void setDeliveryFee(double deliveryFee) {
        this.deliveryFee = deliveryFee;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public void setOrderStatus(String orderStatus) {
        this.orderStatus = orderStatus;
    }

    public void setRejectionReason(String reason) {
        this.rejectionReason = reason;
    }

    public void setRiderName(String riderName) {
        this.riderName = riderName;
    }

    public void setRiderPhone(String riderPhone) {
        this.riderPhone = riderPhone;
    }

    public void setRiderLatitude(double riderLatitude) {
        this.riderLatitude = riderLatitude;
    }

    public void setRiderLongitude(double riderLongitude) {
        this.riderLongitude = riderLongitude;
    }

    public void setTrackingNote(String trackingNote) {
        this.trackingNote = trackingNote;
    }

    public void setPlacedAt(Date placedAt) {
        this.placedAt = placedAt;
    }

    public void setAcceptedAt(Date acceptedAt) {
        this.acceptedAt = acceptedAt;
    }

    public void setShippedAt(Date shippedAt) {
        this.shippedAt = shippedAt;
    }

    public void setDeliveredAt(Date deliveredAt) {
        this.deliveredAt = deliveredAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    public boolean isDelivered() {
        return STATUS_DELIVERED.equals(orderStatus);
    }

    public boolean isCancelled() {
        return STATUS_CANCELLED.equals(orderStatus);
    }

    public boolean isShipped() {
        return STATUS_SHIPPED.equals(orderStatus) || STATUS_OUT_FOR_DELIVERY.equals(orderStatus);
    }

    public boolean isPaid() {
        return PAYMENT_PAID.equals(paymentStatus);
    }

    public int getItemCount() {
        return items == null ? 0 : items.size();
    }
}
