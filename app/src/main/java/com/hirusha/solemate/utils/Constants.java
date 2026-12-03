package com.hirusha.solemate.utils;

public final class Constants {

    private Constants() {
    }

    // Firestore Collections
    public static final String COLLECTION_USERS = "users";
    public static final String COLLECTION_SELLERS = "sellers";
    public static final String COLLECTION_PRODUCTS = "products";
    public static final String COLLECTION_ORDERS = "orders";
    public static final String COLLECTION_REVIEWS = "reviews";
    public static final String COLLECTION_NOTIFICATIONS = "notifications";
    public static final String COLLECTION_ADDRESSES = "addresses";
    public static final String COLLECTION_WISHLIST = "wishlist";
    public static final String COLLECTION_CATEGORIES = "categories";
    public static final String COLLECTION_BRANDS = "brands";
    public static final String COLLECTION_PROMO_CODES = "promo_codes";
    public static final String COLLECTION_DISPUTES = "disputes";
    public static final String COLLECTION_BROADCASTS = "broadcasts";

    // Firebase Storage Paths
    public static final String STORAGE_PRODUCTS = "products/";
    public static final String STORAGE_PROFILES = "profiles/";
    public static final String STORAGE_STORES = "stores/";

    // Intent Keys
    public static final String KEY_PRODUCT_ID = "product_id";
    public static final String KEY_SELLER_ID = "seller_id";
    public static final String KEY_ORDER_ID = "order_id";
    public static final String KEY_USER_ID = "user_id";
    public static final String KEY_ADDRESS = "address";
    public static final String KEY_NOTIFICATION_TYPE = "notification_type";

    // PayHere
    public static final String PAYHERE_MERCHANT_ID = "1224025";
    public static final String PAYHERE_MERCHANT_SECRET = "NDA3MzUxNzA5ODM3NzkyOTY2MzUxNTQwMzgwNDUyMTUzNjU2NDIw";
    public static final String PAYHERE_SANDBOX_URL = "https://sandbox.payhere.lk/pay/checkout";
    public static final String PAYHERE_LIVE_URL = "https://www.payhere.lk/pay/checkout";

    // Order
    public static final double DELIVERY_FEE = 350.0; // LKR

    // Notification Channels
    public static final String CHANNEL_ID_ORDERS = "orders_channel";
    public static final String CHANNEL_ID_PROMOTIONS = "promotions_channel";
    public static final String CHANNEL_ID_SELLER_ALERTS = "seller_alerts_channel";
    public static final String CHANNEL_ID_CART_REMINDERS = "cart_reminders_channel";
    public static final String CHANNEL_NAME_ORDERS = "Order Updates";
    public static final String CHANNEL_NAME_PROMOTIONS = "Promotions";
    public static final String CHANNEL_NAME_SELLER = "Seller Alerts";
    public static final String CHANNEL_NAME_CART_REMINDERS = "Cart Reminders";

    // Sensor thresholds
    public static final float SHAKE_THRESHOLD = 12.0f;
    public static final int SHAKE_SLOP_TIME = 500;

    // Notification type constants (used by FCM service)
    public static final class Notification {
        public static final String TYPE_ORDER_UPDATE = "ORDER_UPDATE";
        public static final String TYPE_PROMOTIONAL = "PROMOTIONAL";
        public static final String TYPE_SELLER_ALERT = "SELLER_ALERT";
        public static final String TYPE_ADMIN_BROADCAST = "ADMIN_BROADCAST";
        public static final String TYPE_APPROVAL = "APPROVAL";
    }
}
